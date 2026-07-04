# How to add real product photos

This app shows a real photo for any product where one is found here — and automatically
falls back to the emoji icon for any product that doesn't have one yet. So you can add
photos gradually; nothing breaks if some are missing.

## How it works

Each product in the database has an `image_path` like `images/iphone_16_pro.jpg`.
When the app runs, it looks for that exact file **relative to the project's root folder**
(the same folder as `build.xml` and `gadgetcart.db`). If the file exists, it's shown
(cropped into a circle, like the product cards already look). If not, you see the emoji.

## What to do

1. Find or take a photo for a product (see "Where to get photos" below).
2. Save/rename it to match the **exact filename** listed below for that product.
3. Put it inside this `images` folder.
4. Run the app again — no code changes needed.

## Exact filenames the app is looking for

| Product | Filename to use |
|---|---|
| iPhone 16 Pro | `iphone_16_pro.jpg` |
| Samsung Galaxy S25 Ultra | `galaxy_s25_ultra.jpg` |
| OnePlus 13 | `oneplus_13.jpg` |
| MacBook Air M4 | `macbook_air_m4.jpg` |
| Dell XPS 14 | `dell_xps_14.jpg` |
| ASUS ROG Zephyrus G16 | `asus_rog_zephyrus_g16.jpg` |
| Apple Watch Series 10 | `apple_watch_series_10.jpg` |
| Samsung Galaxy Watch 7 | `galaxy_watch_7.jpg` |
| Garmin Venu 4 | `garmin_venu_4.jpg` |
| Sony WH-1000XM6 | `sony_wh1000xm6.jpg` |
| AirPods Pro 3 | `airpods_pro_3.jpg` |
| JBL Flip 7 | `jbl_flip_7.jpg` |
| Sony PlayStation 5 Pro | `ps5_pro.jpg` |
| Xbox Series X | `xbox_series_x.jpg` |
| Nintendo Switch 2 | `nintendo_switch_2.jpg` |
| Canon EOS R8 | `canon_eos_r8.jpg` |
| GoPro HERO13 Black | `gopro_hero13.jpg` |
| Amazon Echo Dot 6 | `echo_dot_6.jpg` |
| Philips Hue Starter Kit | `philips_hue_kit.jpg` |
| Ring Video Doorbell Pro | `ring_doorbell_pro.jpg` |
| Anker 20000mAh Power Bank | `anker_power_bank.jpg` |
| Logitech MX Master 4 | `logitech_mx_master_4.jpg` |

`.png` also works — just make sure the filename (including extension) matches exactly
what's stored in the database, or update it via the Admin Panel's "Photo file path" field
if you want to use a different name or format.

## Where to get photos

- **Free stock photos** (safe to use in a college project): Unsplash (unsplash.com),
  Pexels (pexels.com), Pixabay (pixabay.com) — search the product/category name
- **Manufacturer press/media pages**: many brands (Apple, Samsung, Sony, etc.) have a
  "Newsroom" or "Press" section with downloadable product images meant for this kind
  of use — check the specific site's usage terms
- **Your own photos**: if you actually own any of these gadgets, a photo you take
  yourself has no copyright restriction at all

Since actual manufacturer marketing photos are usually copyrighted, avoid grabbing
random images straight off Google Images for anything you plan to submit or publish —
stick to the free-to-use sources above, or your own photos.

## Tip for consistent-looking cards

Square-ish photos (roughly 1:1) with the product centered and not too much empty
background look best, since the app crops them into a circle. Anywhere from 300x300 to
800x800 pixels is plenty — no need for huge files.

## Adding a photo for a product you add yourself

If you use the Admin Panel to **add a new product**, there's a "Photo file path" field —
just type e.g. `images/my_new_gadget.jpg`, and put a matching file in this folder.
Leave it blank to just use the emoji icon.
