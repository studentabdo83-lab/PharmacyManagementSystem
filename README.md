# Apotheca - Pharmacy Management System

A desktop pharmacy management system written in Java with Swing, built as a
NetBeans project. Four modules: staff accounts, point of sale, stock
replenishment, and reports. Data is stored in plain text files under `data/`,
so the app needs no database server.

Project 12 of the Java GUI course.

## Run it

1. Open NetBeans (any recent version, JDK 17 or newer).
2. **File > Open Project** and pick this folder. NetBeans recognises it as a
   Java Ant project because of `build.xml` and `nbproject/`.
3. Press **Run** (F6). The build compiles into `build/` and starts `Main`.

From the command line, with Ant installed:

```
ant run
```

The app must start from the project folder: it looks for `data/` and
`assets/` relative to the working directory, which is what NetBeans and
`ant run` both use. If `data/` is empty or missing, the app writes a full set
of demo records on first start.

## Demo accounts

| Role             | Username    | Password | Can do                                                  |
|------------------|-------------|----------|---------------------------------------------------------|
| Administrator    | `admin`     | `admin123` | Everything: accounts, catalogue, suppliers, stock, reports |
| Pharmacist       | `nour.pharm`| `pass123`  | Point of sale, own receipts, read-only catalogue         |
| Inventory officer| `salma.stock`| `pass123` | Deliveries, expiry watch, stock levels, catalogue        |

The login screen lists them too - click a row to fill the form.

## Modules

**Module 1 - Staff accounts.** Admin creates, edits and removes users and
assigns a role. Usernames are unique, passwords need at least four
characters, and the last administrator cannot be deleted.

**Module 2 - Point of sale.** Pick medicines, set quantities, then complete
the sale. Expired stock is refused, and you cannot sell more than is on the
shelf. Completing a sale writes the receipt, drops stock and keeps a record
per cashier. Receipts can be re-opened, copied as text, or printed.

**Module 3 - Stock replenishment.** Record a delivery against a medicine and a
supplier; the shelf count rises immediately and the delivery is logged. The
expiry watch lists what has expired and what expires in the next 30 and 90
days.

**Module 4 - Reports.** A sales report for any date (takings, receipts, units,
the last seven days, and the transactions of the day with their items) and an
inventory report (stock value, low stock, expiry, full stock table).

## Project layout

```
build.xml, manifest.mf      Ant build used by NetBeans
nbproject/                  NetBeans project metadata
src/Main.java               entry point
src/model/                  Role, User, Medicine, Supplier, Sale, SaleItem, Replenishment
src/repository/             text file storage, one class per entity
src/service/                business rules, permissions, reports, demo data
src/gui/                    Swing screens, theme, widgets, dialogs
assets/images/              photographs used by the catalogue and the login screen
assets/fonts/               Lora and Work Sans
assets/CREDITS.txt          where the photographs and fonts come from
data/                       the text files the app reads and writes
```

`Main` starts the login window. `MainFrame` builds the navigation and swaps
screens; each screen is a `Screen` with an `onShow()` hook that reloads its
data.

## Data files

`data/` holds one pipe-delimited text file per table:
`users.txt`, `medicines.txt`, `suppliers.txt`, `sales.txt`,
`sale_items.txt`, `replenishments.txt`. Each line is one record, fields are
separated by `|`, and a backslash escapes a literal `|` or `\`. Deleting the
files and restarting rebuilds the demo set with dates around today.

## Notes

- No database, no external libraries, no build tool beyond Ant.
- Prices are in EGP.
- Photographs are credited in `assets/CREDITS.txt`.
