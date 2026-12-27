const $ = id => document.getElementById(id);
const form = $('form');
let editingId = null;
let retryTimer;

async function api(path, options) {
  const response = await fetch(path, options);
  if (!response.ok) {
    const problem = await response.json().catch(() => ({}));
    throw new Error(problem.detail || `Request failed (${response.status})`);
  }
  return response.status === 204 ? null : response.json();
}

// textContent everywhere: supplier data is untrusted and must never become HTML.
function element(tag, text, className) {
  const node = document.createElement(tag);
  node.textContent = text;
  if (className) node.className = className;
  return node;
}

function row(product, source) {
  const line = document.createElement('tr');
  const name = document.createElement('td');
  name.append(element('strong', product.name ?? 'Unnamed product'), element('span', product.description ?? '', 'description'));
  const sourceCell = document.createElement('td');
  sourceCell.append(element('span', source, 'source'));
  const price = product.price == null ? '–' : `${Number(product.price).toFixed(2)} ${product.currency ?? ''}`;
  line.append(name, sourceCell, element('td', price, 'number'), element('td', product.quantity ?? '–', 'number'));
  return line;
}

function setStatus(id, text, isError = false) {
  $(id).textContent = text;
  $(id).classList.toggle('error', isError);
}

async function loadLocal() {
  try {
    const products = await api('api/products');
    $('local-list').replaceChildren(...products.map(product => {
      const line = row(product, 'Our product');
      const edit = element('button', 'Edit');
      edit.addEventListener('click', () => openEditor(product));
      const remove = element('button', 'Delete');
      remove.addEventListener('click', () => removeProduct(product));
      const actions = element('div', '', 'actions');
      actions.append(edit, remove);
      const cell = document.createElement('td');
      cell.append(actions);
      line.append(cell);
      return line;
    }));
    setStatus('local-status', products.length ? '' : 'No products yet. Add the first one.');
  } catch (error) {
    setStatus('local-status', `Our products could not be loaded. ${error.message}`, true);
  }
}

async function loadExternal() {
  clearTimeout(retryTimer);
  $('refresh').disabled = true;
  let result;
  try {
    result = await api('api/external-products');
    $('supplier').textContent = result.supplier;
  } catch (error) {
    result = { available: false, message: error.message, products: [] };
  }
  $('refresh').disabled = false;
  $('external-list').replaceChildren(
    ...result.products.map(product => row(product, `Supplier: ${result.supplier}`)));
  if (result.available) {
    setStatus('external-status', result.products.length ? '' : 'The supplier has no products at the moment.');
  } else {
    setStatus('external-status', `${result.message} Our own products still work. Trying again every 20 seconds.`, true);
    retryTimer = setTimeout(loadExternal, 20000);
  }
}

function openEditor(product) {
  editingId = product?.id ?? null;
  form.reset();
  $('form-error').textContent = '';
  $('editor-title').textContent = product ? 'Edit product' : 'Add product';
  const values = product ?? { currency: 'PLN' };
  for (const name of ['name', 'description', 'price', 'currency', 'quantity']) {
    form.elements[name].value = values[name] ?? '';
  }
  $('editor').showModal();
}

async function removeProduct(product) {
  if (!confirm(`Delete "${product.name}"?`)) return;
  try {
    await api(`api/products/${product.id}`, { method: 'DELETE' });
    await loadLocal();
  } catch (error) {
    setStatus('local-status', `The product was not deleted. ${error.message}`, true);
  }
}

form.addEventListener('submit', async event => {
  event.preventDefault();
  const data = Object.fromEntries(new FormData(form));
  data.price = Number(data.price);
  data.quantity = Number(data.quantity);
  const save = form.querySelector('.primary');
  save.disabled = true;
  try {
    await api(editingId === null ? 'api/products' : `api/products/${editingId}`, {
      method: editingId === null ? 'POST' : 'PUT',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(data)
    });
    $('editor').close();
    await loadLocal();
  } catch (error) {
    $('form-error').textContent = `The product was not saved. ${error.message}`;
  } finally {
    save.disabled = false;
  }
});

$('add').addEventListener('click', () => openEditor(null));
$('cancel').addEventListener('click', () => $('editor').close());
$('refresh').addEventListener('click', loadExternal);

api('api/info').then(info => {
  $('app-name').textContent = info.applicationName;
  document.title = info.applicationName;
}).catch(() => {});
loadLocal();
loadExternal();
