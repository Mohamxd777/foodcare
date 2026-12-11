# FoodCare — Food Bank Workspace

A Java Swing desktop system that follows food from a donor's receipt to a beneficiary's delivery. Built for an OOP course, with a complete inventory and distribution workflow rather than disconnected calculators.

## Start here
**Eclipse:** Import this folder as an existing project. Run `DemoMain.java` for a populated fictional workspace, or `Main.java` for an empty live workspace. Shared launch configurations are included. JDK 17 or newer is recommended; Eclipse's bundled JDK 21 works. The three required JARs are included in `lib/` and configured in `.classpath`.

**PowerShell:**
```powershell
./build.ps1 -Test
./build.ps1 -Demo
# Or open your live workspace:
./build.ps1 -Run
```
The command-line build uses `build/classes`, separate from Eclipse's `bin` output. The compiler targets Java 8 bytecode. No Maven, network connection, or separate database server is required to build/run after checkout.

## The workflow
1. Register donors and beneficiaries. Beneficiaries may be households or organizations with a declared number of people served.
2. Create products with an explicit unit, category, low-stock threshold and storage instructions.
3. Receive a donation as an inventory batch: donor, product, quantity, receipt date, expiry and notes.
4. Build a package containing one or more products. Preview which batches will be used.
5. **Reserve & prepare** selects stock by first expiry, first out (FEFO). Already-reserved and delivered stock is unavailable to other packages.
6. Mark the distribution delivered, or cancel it to release the reservation. Status changes are recorded in the activity history.
7. Record write-offs for spoiled or expired unreserved stock. The original donation remains in history.
8. Export inventory, receipt, distribution or write-off reports as CSV. Back up the SQLite database from the Workspace menu.

## Screens
| Screen | What it provides |
|---|---|
| Dashboard | Receipts, in-date product availability, prepared deliveries, people supported, expiry/low-stock alerts, category chart and recent activity |
| Donors | Search, create, edit, archive/restore and donation history |
| Inventory | Searchable batches, status/category filters, available/reserved quantities, products, receiving and write-offs |
| Beneficiaries | Household/organization profiles, area, contact, people served and distribution history |
| Distributions | Multi-product package builder, FEFO preview, reservations, delivery/cancellation and batch traceability |
| Reports | Inclusive date filters, searchable previews, CSV export of visible rows |
| OOP Guide | An in-app explanation of the architecture and core OOP concepts |

## The rules that keep stock correct
- Quantities use `BigDecimal`, with at most three decimal places. Cans, packs and pieces require whole numbers. Units cannot change after a product has receipts.
- Expiry is date-based and inclusive: a batch is eligible on its expiry date, but not the next day. FEFO checks the planned delivery date, then checks again at actual delivery.
- Preparing reserves stock immediately. Cancellation releases it. Delivery changes reserved stock into used stock without subtracting it twice.
- Delivered/cancelled distributions cannot be delivered again or cancelled again. Receipt and delivery history is retained.
- A write-off cannot consume reserved stock. Cancel its distribution before recording the loss.
- Archived people remain in history but cannot be used for new receipts or packages.
- Each action is validated, saved in one transaction, and only then published to the UI. A revision check rejects stale changes from another window.

## Data and demonstration mode
`data/foodcare.db` is the live workspace. `data/demo.db` is a separate, clearly labelled fictional workspace. Demo data is seeded only when its workspace is empty; it then persists like ordinary data. Both databases are excluded from Git.

`Workspace → Open demo workspace` and `Open live workspace` open separate windows. `Back up database` creates a consistent SQLite snapshot at a **new** filename. To use a backup, close the relevant windows and launch `Main --db path/to/backup.db` (this opens that file as a workspace).

The previous donation tracker remains available in Git history on `main` and `feature/donation-management`. Its `donations.txt` is not overwritten or automatically imported: its unspecified quantity units cannot be safely mapped to the new product units without a human decision.

## OOP and project structure
See [docs/OOP.md](docs/OOP.md), [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md), [docs/DEMO.md](docs/DEMO.md), and [docs/TESTING.md](docs/TESTING.md).

```
src/foodcare/domain/       Immutable entities, value objects, validation
src/foodcare/service/      Business operations, stock allocation, reports
src/foodcare/repository/   Storage interface and transactional SQLite implementation
src/foodcare/ui/           Swing panels, table model, theme and navigation
src/Main.java             Live workspace entry point
src/DemoMain.java         Fictional demo entry point
tests/foodcare/tests/      Dependency-free regression suite
lib/                      Pinned JDBC/logging dependencies and licenses
```

## Scope
This is a local, single-operator educational application, with optimistic protection against stale windows. It is not a multi-user server. SQLite currently persists a complete immutable snapshot per action; this favors understandable atomic behavior for course-sized datasets, not very large inventories.

People supported means the sum of the **current profile sizes** of unique beneficiaries with at least one completed delivery. It is not an estimate of meals and does not count repeat deliveries as new people. Quantities in different units are never summed into one misleading total. Expiry dates and physical handling checks must be provided by the operator.

## Dependencies
SQLite JDBC 3.55.0.0 and SLF4J 1.7.36 are vendored for an offline-ready Eclipse setup. Versions, sources, checksums and licenses are documented in [THIRD_PARTY.md](THIRD_PARTY.md).
