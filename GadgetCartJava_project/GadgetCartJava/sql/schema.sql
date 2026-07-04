-- ============================================================
--  GadgetCart - Database Schema (SQLite)
--  Open this file in DB Browser for SQLite:
--    File -> New Database -> save as "gadgetcart.db"
--    Execute SQL tab -> paste this whole file -> Execute (or F5)
--    Write Changes to save it to disk
--  Make sure the resulting gadgetcart.db sits in your NetBeans
--  project's root folder (same place DBConnection.java expects it).
-- ============================================================

PRAGMA foreign_keys = ON;

-- ---------- USERS ----------
CREATE TABLE IF NOT EXISTS users (
    id         INTEGER PRIMARY KEY AUTOINCREMENT,
    full_name  TEXT NOT NULL,
    email      TEXT NOT NULL UNIQUE,
    password   TEXT NOT NULL,
    phone      TEXT,
    role       TEXT DEFAULT 'CUSTOMER',      -- CUSTOMER or ADMIN
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- ---------- CATEGORIES ----------
CREATE TABLE IF NOT EXISTS categories (
    id   INTEGER PRIMARY KEY AUTOINCREMENT,
    name TEXT NOT NULL UNIQUE,
    icon TEXT
);

-- ---------- PRODUCTS ----------
CREATE TABLE IF NOT EXISTS products (
    id          INTEGER PRIMARY KEY AUTOINCREMENT,
    name        TEXT NOT NULL,
    category_id INTEGER,
    price       REAL NOT NULL,
    stock       INTEGER DEFAULT 0,
    description TEXT,
    icon        TEXT,
    image_path  TEXT,
    rating      REAL DEFAULT 4.5,
    FOREIGN KEY (category_id) REFERENCES categories(id)
);

-- ---------- CART ----------
CREATE TABLE IF NOT EXISTS cart (
    id         INTEGER PRIMARY KEY AUTOINCREMENT,
    user_id    INTEGER NOT NULL,
    product_id INTEGER NOT NULL,
    quantity   INTEGER DEFAULT 1,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (product_id) REFERENCES products(id) ON DELETE CASCADE,
    UNIQUE (user_id, product_id)
);

-- ---------- ORDERS ----------
CREATE TABLE IF NOT EXISTS orders (
    id             INTEGER PRIMARY KEY AUTOINCREMENT,
    user_id        INTEGER NOT NULL,
    total_amount   REAL NOT NULL,
    address        TEXT,
    payment_method TEXT,
    status         TEXT DEFAULT 'Placed',
    order_date     TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id)
);

-- ---------- ORDER ITEMS ----------
CREATE TABLE IF NOT EXISTS order_items (
    id         INTEGER PRIMARY KEY AUTOINCREMENT,
    order_id   INTEGER NOT NULL,
    product_id INTEGER NOT NULL,
    quantity   INTEGER NOT NULL,
    price      REAL NOT NULL,
    FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE CASCADE,
    FOREIGN KEY (product_id) REFERENCES products(id)
);

-- ============================================================
--  SEED DATA  (run once — running twice will create duplicates
--  since SQLite doesn't need "ON DUPLICATE KEY" the way MySQL does;
--  if you re-run this file, delete gadgetcart.db first and start fresh)
-- ============================================================

INSERT INTO categories (name, icon) VALUES
 ('Smartphones', '📱'),
 ('Laptops', '💻'),
 ('Smartwatches', '⌚'),
 ('Audio', '🎧'),
 ('Gaming', '🎮'),
 ('Cameras', '📷'),
 ('Smart Home', '🏠'),
 ('Accessories', '🔌');

-- default admin login -> email: admin@gadgetcart.com | password: admin123
INSERT INTO users (full_name, email, password, phone, role) VALUES
 ('Store Admin', 'admin@gadgetcart.com', 'admin123', '9999999999', 'ADMIN');

INSERT INTO products (name, category_id, price, stock, description, icon, image_path, rating) VALUES
 ('iPhone 16 Pro', 1, 134900.00, 25, 'A18 Pro chip, titanium build, 48MP camera system.', '📱', 'images/iphone_16_pro.jpg', 4.8),
 ('Samsung Galaxy S25 Ultra', 1, 124999.00, 30, 'Snapdragon 8 Elite, S-Pen, 200MP camera.', '📱', 'images/galaxy_s25_ultra.jpg', 4.7),
 ('OnePlus 13', 1, 69999.00, 40, 'Snapdragon 8 Elite, 100W fast charging.', '📱', 'images/oneplus_13.jpg', 4.6),
 ('MacBook Air M4', 2, 119900.00, 18, '13" Liquid Retina display, all-day battery.', '💻', 'images/macbook_air_m4.jpg', 4.9),
 ('Dell XPS 14', 2, 149990.00, 12, 'OLED touch display, Intel Core Ultra 9.', '💻', 'images/dell_xps_14.jpg', 4.6),
 ('ASUS ROG Zephyrus G16', 2, 189990.00, 10, 'RTX 5070 Ti, 240Hz OLED gaming laptop.', '💻', 'images/asus_rog_zephyrus_g16.jpg', 4.7),
 ('Apple Watch Series 10', 3, 42900.00, 35, 'Always-on display, blood oxygen sensor.', '⌚', 'images/apple_watch_series_10.jpg', 4.8),
 ('Samsung Galaxy Watch 7', 3, 29999.00, 28, 'AMOLED display, advanced sleep tracking.', '⌚', 'images/galaxy_watch_7.jpg', 4.5),
 ('Garmin Venu 4', 3, 45990.00, 15, 'GPS multisport smartwatch with AMOLED.', '⌚', 'images/garmin_venu_4.jpg', 4.6),
 ('Sony WH-1000XM6', 4, 34990.00, 20, 'Industry-leading noise cancellation.', '🎧', 'images/sony_wh1000xm6.jpg', 4.9),
 ('AirPods Pro 3', 4, 24900.00, 45, 'Adaptive audio, USB-C, active noise cancelling.', '🎧', 'images/airpods_pro_3.jpg', 4.7),
 ('JBL Flip 7', 4, 12999.00, 32, 'Portable waterproof Bluetooth speaker.', '🔊', 'images/jbl_flip_7.jpg', 4.4),
 ('Sony PlayStation 5 Pro', 5, 69990.00, 14, 'Enhanced GPU, ray tracing, 4K gaming.', '🎮', 'images/ps5_pro.jpg', 4.9),
 ('Xbox Series X', 5, 52990.00, 16, '4K gaming console, 1TB storage.', '🎮', 'images/xbox_series_x.jpg', 4.6),
 ('Nintendo Switch 2', 5, 39990.00, 22, 'Hybrid console with 4K docked mode.', '🎮', 'images/nintendo_switch_2.jpg', 4.8),
 ('Canon EOS R8', 6, 154999.00, 8, 'Full-frame mirrorless, 24.2MP sensor.', '📷', 'images/canon_eos_r8.jpg', 4.7),
 ('GoPro HERO13 Black', 6, 44990.00, 20, '5.3K action camera with HyperSmooth.', '📷', 'images/gopro_hero13.jpg', 4.5),
 ('Amazon Echo Dot 6', 7, 4999.00, 60, 'Smart speaker with Alexa built-in.', '🏠', 'images/echo_dot_6.jpg', 4.3),
 ('Philips Hue Starter Kit', 7, 8999.00, 25, 'Smart LED bulbs with app & voice control.', '🏠', 'images/philips_hue_kit.jpg', 4.6),
 ('Ring Video Doorbell Pro', 7, 15999.00, 18, 'HD video doorbell with motion alerts.', '🏠', 'images/ring_doorbell_pro.jpg', 4.4),
 ('Anker 20000mAh Power Bank', 8, 3499.00, 70, '65W fast charging power bank.', '🔌', 'images/anker_power_bank.jpg', 4.5),
 ('Logitech MX Master 4', 8, 9999.00, 33, 'Ergonomic wireless mouse for productivity.', '🔌', 'images/logitech_mx_master_4.jpg', 4.7);
