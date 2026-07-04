# GadgetCart — Shopping Cart in Java (SQLite + Apache NetBeans Edition)

A modern take on the classic "Shopping Cart in Java" mini-project, rebuilt with:
- Today's gadgets (smartphones, laptops, smartwatches, audio, gaming, cameras, smart home, accessories)
- A cleaner, card-based UI with gradients, rounded cards/buttons and a live cart badge
- **SQLite** database (via DB Browser for SQLite) + **Apache NetBeans**, exactly like your
  original reference project — just with a nicer UI and modern products

It keeps the same spirit as the original project (signup/login, browse products, manage a
cart, admin CRUD) but the code is plain `.java` files (no `.form` files), so it is easy to
read, edit, and drop into Apache NetBeans.

---

## 1. Requirements

- JDK 17+ (any recent JDK works)
- **Apache NetBeans**
- **DB Browser for SQLite** — `https://sqlitebrowser.org/dl/`
- **sqlite-jdbc driver jar** — download `sqlite-jdbc-3.4x.x.x.jar` from
  `https://github.com/xerial/sqlite-jdbc/releases` (grab the jar under "Assets" on the
  latest release). This is the JDBC library the Java code needs to talk to the .db file.

## 2. Create the database with DB Browser for SQLite

1. Open **DB Browser for SQLite**.
2. Click **New Database**, name it `gadgetcart.db`, and save it **inside your NetBeans
   project's root folder** (the same folder that will contain `src/`, `build/`, etc.) —
   this is important, because `DBConnection.java` looks for `gadgetcart.db` right next to
   where the program runs.
3. Cancel the "Edit table definition" popup that appears (we'll load the schema via SQL
   instead).
4. Go to the **Execute SQL** tab, open `sql/schema.sql` from this project (or paste its
   contents in), and click the ▶ **Execute all** button.
5. Click **Write Changes** (top toolbar) to save the tables + sample data to the `.db` file.
6. You can browse the `products`, `users`, `orders` etc. tables anytime under the
   **Browse Data** tab in DB Browser — handy for checking what the app is storing.

> If you ever want a completely fresh database, just delete `gadgetcart.db` and repeat
> these steps — don't re-run `schema.sql` on the same file, since it will insert duplicate
> rows (SQLite doesn't dedupe automatically the way the seed script assumes a fresh DB).

## 3. Opening the project in Apache NetBeans

1. **File → New Project → Java with Ant → Java Application** (or "Java Application" in
   newer NetBeans), name it `GadgetCartJava`.
2. Delete the auto-generated `Main.java` NetBeans creates, then copy all files from this
   project's `src/shoppingcart/` folder into your new project's `src/shoppingcart/` folder.
3. Copy `gadgetcart.db` (the file you created in Step 2) into the new project's **root
   folder** (right next to `src`, `nbproject`, `build.xml`).
4. Right-click the project → **Properties → Libraries → Add JAR/Folder** → select the
   `sqlite-jdbc-x.x.x.jar` you downloaded in Step 1.
5. Right-click the project → **Properties → Run** → set Main Class to `shoppingcart.Main`.

## 4. Run it

Press the green **Run** button (▶) or **Shift+F6**. The login screen should pop up.

- **Admin demo account:** `admin@gadgetcart.com` / `admin123` (created by the seed script)
  — gives you an "Admin Panel" button to add/edit/delete products and view orders.
- Or click **Create an account** on the login screen to sign up as a regular customer.

Every change the app makes (signups, cart items, orders) is written straight into
`gadgetcart.db` — reopen it in DB Browser for SQLite anytime (click **Refresh** if it's
already open) to see the live data.

## 5. Project structure

```
gadgetcart.db                  – the SQLite database (create this yourself, see Step 2)
sql/schema.sql                 – table definitions + seed data, run once in DB Browser
src/shoppingcart/
 ├─ Main.java                  – entry point
 ├─ DBConnection.java          – single JDBC connection helper (SQLite)
 ├─ Product.java, User.java, CartItem.java   – data models
 ├─ UITheme.java                – shared colors/fonts
 ├─ RoundedButton.java, RoundedPanel.java, GradientPanel.java – custom UI components
 ├─ LoginForm.java, SignupForm.java
 ├─ MainDashboard.java          – top bar, category sidebar, product grid, search
 ├─ ProductCard.java            – individual product card widget
 ├─ CartFrame.java              – cart view with qty +/- controls
 ├─ CheckoutFrame.java          – address, payment method, places the order
 ├─ AdminPanel.java             – product CRUD table + orders table
 └─ AddEditProductDialog.java   – add/edit product form
```

## 6. Common issues

- **"SQLite JDBC driver not found"** → you didn't add `sqlite-jdbc-x.x.x.jar` to the
  project's Libraries (Step 3.4), or you're running from a different location than expected.
- **"Could not connect to database"** → `gadgetcart.db` isn't in the project's root folder,
  or the filename doesn't match exactly.
- **Tables missing / login fails** → you didn't run `sql/schema.sql` in DB Browser, or you
  forgot to click **Write Changes** after executing it.

## 7. Ideas to extend it further (good for your report's "future scope" section)

- Product image uploads instead of emoji icons
- Order history screen for customers
- Wishlist / favorites
- Coupon codes and discounts
- Email confirmation on checkout
