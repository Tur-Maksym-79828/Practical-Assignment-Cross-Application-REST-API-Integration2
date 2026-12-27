# Deployment: Render + Neon

The application runs on a free Render web service and stores data in a free Neon PostgreSQL database.
Render's own free PostgreSQL is not used because it expires after 30 days.

1. **Neon:** create a project at <https://neon.com> in a region close to Frankfurt. Copy the host, database name, user and password from the connection details.
2. **Render:** at <https://render.com> choose **New → Blueprint** and select this repository. Render reads `render.yaml` and asks for these values:

   | Variable               | Value                                                   |
   |------------------------|---------------------------------------------------------|
   | `DB_URL`               | `jdbc:postgresql://<host>/<database>?sslmode=require`   |
   | `DB_USERNAME`          | Neon user                                               |
   | `DB_PASSWORD`          | Neon password                                           |
   | `PARTNER_NAME`         | `Gadget Hub`                                         |
   | `PARTNER_PRODUCTS_URL` | `https://<Gadget Hub domain>/api/products`           |

   `DB_URL` starts with `jdbc:` and contains no user or password. The partner values can be changed later under **Environment**.
3. Deploy Gadget Hub the same way from its own repository, with **its own Neon project**, so the databases stay separate.
4. When both domains are known, open **Environment** in each Render service and set `PARTNER_PRODUCTS_URL` to the other application's address.

Check that `/api/external-products` returns `"available": true` in both applications.

## Sleeping services

A free Render service stops after 15 minutes without traffic and needs about a minute to start again. Opening one application wakes the other: the supplier section first shows that the API is unavailable, retries every 20 seconds, and fills in once the other application has started.

Do not keep both services awake with an uptime monitor. A workspace gets 750 free hours a month, and two services running all the time need about 1,490. When the hours run out, Render stops the free services until the next month. To avoid the wait during grading, open both applications shortly before it, or use a paid instance.
