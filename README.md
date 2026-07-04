# 🛒 GadgetCart — Shopping Cart in Java

A desktop shopping cart application built with **Java Swing** and **SQLite**, featuring a modern, card-based UI and a catalog of today's popular gadgets — smartphones, laptops, smartwatches, audio gear, gaming consoles, cameras, smart home devices, and accessories.

This project was built as an OOPs (Object-Oriented Programming) mini-project, demonstrating classes, inheritance, encapsulation, and a full CRUD + shopping workflow using JDBC.

![Java](https://img.shields.io/badge/Java-17%2B-orange)
![SQLite](https://img.shields.io/badge/Database-SQLite-blue)
![Swing](https://img.shields.io/badge/UI-Java%20Swing-red)
![Swing](https://img.shields.io/badge/License-MIT-green).
---

## ✨ Features

### For customers
- 🔐 Sign up / log in
- 🛍️ Browse a catalog of modern gadgets across 8 categories
- 🔎 Live search and category filtering
- 🖼️ Product cards with photos (falls back to an emoji icon if no photo is set), ratings, and stock status
- 🛒 Add to cart, adjust quantities, remove items, live cart badge counter
- 💳 Checkout flow — delivery address, payment method selection, order confirmation

### For admins
- 🛠️ Dedicated Admin Panel
- ➕ Add / edit / delete products (including optional product photos)
- 📦 View all customer orders

### UI
- Custom gradient headers, rounded cards and buttons, hover effects — no external UI framework, just custom-painted Java Swing components
- Circular product photo thumbnails with automatic emoji fallback

---

## 🧰 Tech Stack

| Layer | Technology |
|---|---|
| Language | Java (JDK 17+) |
| UI | Java Swing (custom-painted components, no third-party UI libs) |
| Database | SQLite |
| DB Access | JDBC (`sqlite-jdbc`) |
| IDE | Apache NetBeans |
| DB Tooling | DB Browser for SQLite |

---

## 📂 Project Structure

```
GadgetCartJava/
├── gadgetcart.db                  # SQLite database (schema + seed data already loaded)
├── sql/
│   └── schema.sql                 # Table definitions + seed data
├── images/
│   ├── HOW_TO_ADD_PHOTOS.md       # Guide + exact filenames for product photos
│   └── (your product photos go here)
└── src/shoppingcart/
    ├── Main.java                  # Entry point
    ├── DBConnection.java          # JDBC connection helper (SQLite)
    ├── Product.java, User.java, CartItem.java     # Data models
    ├── UITheme.java                # Shared colors & fonts
    ├── RoundedButton.java, RoundedPanel.java, GradientPanel.java   # Custom UI components
    ├── ProductIcon.java            # Renders product photo or emoji fallback
    ├── LoginForm.java, SignupForm.java
    ├── MainDashboard.java          # Top bar, category sidebar, product grid, search
    ├── ProductCard.java            # Individual product card widget
    ├── CartFrame.java              # Cart view with quantity controls
    ├── CheckoutFrame.java          # Address, payment method, order placement
    ├── AdminPanel.java             # Product CRUD + orders table
    └── AddEditProductDialog.java   # Add/edit product form
```

---

## 🚀 Getting Started

### Prerequisites
- [JDK 17+](https://adoptium.net/)
- [Apache NetBeans](https://netbeans.apache.org/)
- [DB Browser for SQLite](https://sqlitebrowser.org/dl/) *(optional — the database already comes pre-built, but useful for inspecting/editing data)*
- [sqlite-jdbc driver jar](https://github.com/xerial/sqlite-jdbc/releases) — download the latest `sqlite-jdbc-x.x.x.jar`

### Setup

1. **Clone this repo**
   ```bash
   git clone https://github.com/<your-username>/GadgetCartJava.git
   ```

2. **Open in Apache NetBeans**
   - `File → Open Project` → select the cloned `GadgetCartJava` folder

3. **Add the SQLite JDBC driver**
   - Right-click the project → `Properties → Libraries → Add JAR/Folder`
   - Select the `sqlite-jdbc-x.x.x.jar` you downloaded

4. **Set the Main Class** (should already be set)
   - `Properties → Run → Main Class` → `shoppingcart.Main`

5. **Run it** ▶️

The database (`gadgetcart.db`) is already included with the schema and 22 sample gadgets pre-loaded — no manual database setup needed.

### Default login

| Role | Email | Password |
|---|---|---|
| Admin | `admin@gadgetcart.com` | `admin123` |

Or click **Create an account** on the login screen to sign up as a regular customer.

---

## 🖼️ Adding real product photos

Product cards show a real photo if one exists, or fall back to an emoji icon automatically. See [`images/HOW_TO_ADD_PHOTOS.md`](images/HOW_TO_ADD_PHOTOS.md) for the exact filename expected for each product and guidance on where to source free-to-use images.

---

## 🗄️ Database Schema

- `users` — customer & admin accounts
- `categories` — product categories
- `products` — gadget catalog (name, price, stock, description, icon, photo path, rating)
- `cart` — per-user cart items
- `orders` / `order_items` — placed orders and their line items

Full definitions and seed data are in [`sql/schema.sql`](sql/schema.sql).

---

## 🔮 Future Improvements

- [ ] Order history screen for customers
- [ ] Wishlist / favorites
- [ ] Coupon codes and discounts
- [ ] Email confirmation on checkout
- [ ] Product reviews

---

## 👥 Contributors

- Devikrishna P S
- Jeslin Giby

---

## 📄 License

This project is open source under the MIT License — free to use, copy,
modify, and build on, for personal, academic, or commercial purposes, as long as the
original copyright notice is kept.
This project was built as part of an OOPs (Object-Oriented Programming) college
mini-project, demonstrating classes, objects, inheritance, encapsulation, and database
connectivity (JDBC + SQLite) through a practical shopping cart application.
