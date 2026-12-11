# FoodCare — Food Bank Workspace

A Java Swing desktop system that follows food from a donor's receipt to a beneficiary's delivery. Built for an OOP course, with a complete inventory and distribution workflow rather than disconnected calculators.

## Start here

The version documented here lives on **`feature/food-bank-system`**. In Eclipse, import the repository folder with **File → Import → General → Existing Projects into Workspace**. If it is already open, switch to this branch and refresh the project.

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

## Step-by-step user walkthrough

### 1. Choose the right workspace

Run **DemoMain.java** to practice with fictional records, or **Main.java** for real records. The badge in the top-right corner identifies the workspace. The Workspace menu can open either in another window.

Demo changes persist: closing and reopening does not reset the sample data. The two modes use separate database files.

### 2. Register a donor

Open **Donors → + New donor**. Enter the name, optional contact and organization, leave **Active profile** checked, then click **Save profile**. Select a saved row to edit the details and view its donation history.

To archive a profile, uncheck **Active profile** and save; recheck and save to restore it. Archiving preserves the history but removes the donor from the receiving dropdown.

### 3. Register a beneficiary

Open **Beneficiaries → + New beneficiary**. Enter a name, optional contact, household/people-served count, and area or delivery destination. Save the active profile.

For a family, the count is its household size. For an organization, it is the declared number of people it serves. Archived beneficiaries retain their history but cannot be selected for a new distribution.

### 4. Define a product

Open **Inventory → Products → + New product**. For example, enter **Rice**, category **Grains**, unit **kg**, low-stock threshold **5**, and appropriate storage instructions. Click **Save product**.

A product is a catalog entry, not stock. Creating Rice does not create any kilograms. Its unit becomes fixed once it has receipt history; create a different product if another unit is required.

### 5. Receive food into stock

Open **Inventory → Receive donation**. Select the donor and Rice, enter **15** as the quantity, today's receipt date and a future expiry date, then click **Receive & save batch**.

Dates use **YYYY-MM-DD**. Receipt dates cannot be in the future; expiry cannot precede receipt or already be in the past. Each receipt creates a separate batch, so food from different donors or with different expiry dates stays traceable.

Return to **Stock batches** to inspect received, free and reserved quantities. Select a row to see the donor, receipt date, notes and storage guidance. The Usable filter includes stock marked Expiring soon, provided it is in date and has free quantity.

### 6. Build a package and preview its stock

Open **Distributions → Prepare a distribution**. Choose the beneficiary and planned delivery date. Select Rice, enter **7**, and click **+ Add product**. Add other products if needed; adding the same product again combines its quantity into the existing line.

Click **Preview allocation**. The right panel shows which batches would supply the package. Previewing does not reserve anything. Use **Remove selected line** to remove a draft item.

Stock must still be in date on the planned delivery day. A later delivery date can therefore make stock ineligible even when it is usable today.

### 7. Reserve the stock

Check the quantities, add optional delivery notes, and click **Reserve & prepare**. FoodCare checks availability again and saves a **PREPARED** distribution. Its allocations are now reserved and unavailable to other packages.

Select the new row in **Distribution history** to inspect its beneficiary, dates, requested products and actual batch allocations.

### 8. Deliver or cancel

After the actual handover, select the prepared package, click **Mark delivered**, and confirm. It becomes **DELIVERED**.

If the package will not be sent, click **Cancel & release stock** and confirm. It becomes **CANCELLED**, and its reservation is released. Both outcomes remain in history; neither can be completed or cancelled again.

If a reserved batch has expired by the actual delivery day, delivery is rejected. Cancel the package and prepare a replacement with suitable stock.

### 9. Record a stock loss

In **Inventory → Stock batches**, select a batch, enter a write-off quantity and reason, and click **Record write-off**. The original receipt remains in history, while the loss appears in **Reports → Write-offs**.

You can write off only unreserved stock. Cancel a related distribution first if its stock must be disposed of. Expired quantities can still appear as physically recorded free stock until written off, but they never contribute to usable availability or eligible allocations.

### 10. Export a report

Open **Reports** and choose Inventory, Donations, Distributions or Write-offs. For dated reports, enter an inclusive range and click **Apply dates**. Inventory is a current snapshot, so its date inputs are disabled.

Search filters the preview, and **Export CSV** exports the visible rows. Distribution reports use actual delivery date for delivered records, and creation date for records not delivered. Exporting never changes stock.

### Reading the stock numbers

For each batch:

```text
Free = Received − Prepared allocations − Delivered allocations − Write-offs
```

Suppose batch A contains **5 kg Rice expiring tomorrow**, and batch B contains **10 kg expiring next month**. A 7 kg package for today uses **5 kg from A and 2 kg from B**: first expiry, first out (FEFO).

| Action | Free | Reserved | Delivered |
|---|---|---|---|
| Before preparing | 15 kg | 0 kg | 0 kg |
| Prepare 7 kg | 8 kg | 7 kg | 0 kg |
| Cancel that package | 15 kg | 0 kg | 0 kg |
| Deliver it instead | 8 kg | 0 kg | 7 kg |

Delivery moves allocations from reserved to delivered; it does not subtract the stock twice. Cancellation leaves its historical allocations recorded but excludes them from stock deductions.

### Saving, search and feedback

Successful record actions commit automatically. Typing into a form, adding a draft package line or previewing an allocation is not a saved distribution. Search is literal and case-insensitive; table headers sort the rows. Sorted/filtered selections still open the correct record.

Errors appear in the bottom status area; hover over a long message to read it fully. Refresh reloads changes from another window. If a stale-write message appears, refresh, review the latest records and retry.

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

## OOP class-by-class walkthrough

### The architecture

The application has four cooperating layers:

```mermaid
flowchart LR
    UI[Swing panels] --> Service[FoodBankService]
    Service --> Domain[Domain objects / BankState]
    Service --> Strategy[StockSelectionStrategy]
    Strategy --> FEFO[FirstExpiryFirstOut]
    Service --> Repository[FoodBankRepository]
    Repository --> SQLite[SqliteFoodBankRepository / SQLite]
```

The UI collects input, the service coordinates business operations, domain objects represent valid records, and the repository persists them. The UI does not execute SQL or independently change stock totals.

### Domain classes — the things the system manages

All are in [`src/foodcare/domain`](src/foodcare/domain).

| Class | Responsibility and connections |
|---|---|
| [Person](src/foodcare/domain/Person.java) | Abstract parent with private final ID, name, contact and active status. Declares `getRole()`. |
| [Donor](src/foodcare/domain/Donor.java) | Extends Person, adds organization and overrides the role. Inventory batches reference donor IDs. |
| [Beneficiary](src/foodcare/domain/Beneficiary.java) | Extends Person, adds household/people count and area. Distributions reference beneficiary IDs. |
| [FoodProduct](src/foodcare/domain/FoodProduct.java) | Catalog definition: name, category, unit, low-stock threshold and storage instructions. Many batches may reference it. |
| [Category](src/foodcare/domain/Category.java) | Enum for grains, canned food, fresh produce, dairy and other. |
| [Unit](src/foodcare/domain/Unit.java) | Enum for kg, liters, cans, packs and pieces. Validates whether a quantity must be whole. |
| [InventoryBatch](src/foodcare/domain/InventoryBatch.java) | One receipt, containing donor/product IDs, original quantity, dates and notes. `isExpired()` checks a given date. |
| [PackageItem](src/foodcare/domain/PackageItem.java) | What a package requests: a product ID and quantity, such as 7 kg Rice. |
| [Allocation](src/foodcare/domain/Allocation.java) | Where that quantity comes from: a batch ID and quantity. A single PackageItem may require several Allocations. |
| [Distribution](src/foodcare/domain/Distribution.java) | A beneficiary's package, dates, notes, requested items and allocations. `transition()` creates its delivered/cancelled replacement. |
| [DistributionStatus](src/foodcare/domain/DistributionStatus.java) | Enum with PREPARED, DELIVERED and CANCELLED. |
| [WriteOff](src/foodcare/domain/WriteOff.java) | Quantity, date and reason for a stock loss against a batch. |
| [Activity](src/foodcare/domain/Activity.java) | Timestamped description of a successful operation for the dashboard. |
| [BankState](src/foodcare/domain/BankState.java) | Immutable workspace snapshot: collections, revision and ID lookups such as `product(id)`. |
| [Validation](src/foodcare/domain/Validation.java) | Shared text and quantity checks and plain-number formatting. Quantities use BigDecimal. |

Remember these distinctions: **FoodProduct is what the food is; InventoryBatch is one donation of it; PackageItem is what is requested; Allocation identifies which batch supplies it.**

### Service and storage classes — the operations

| Class / interface | Responsibility |
|---|---|
| [FoodBankService](src/foodcare/service/FoodBankService.java) | Main coordinator: profile/product changes, receiving, preview, preparation, delivery, cancellation and write-offs. Holds the current BankState. |
| `FoodBankService.Draft` | Private nested helper that copies current collections while assembling a change, then produces an immutable snapshot. |
| [Stock](src/foodcare/service/Stock.java) | Derives free, allocated, written-off and date-eligible stock from recorded receipts and operations. |
| [StockSelectionStrategy](src/foodcare/service/StockSelectionStrategy.java) | Interface defining how requested PackageItems become batch Allocations. |
| [FirstExpiryFirstOut](src/foodcare/service/FirstExpiryFirstOut.java) | Implements that strategy: eligibility checks, expiry/receipt/ID sorting, split batches and shortage rejection. |
| [ReportService](src/foodcare/service/ReportService.java) | Builds reports and exports quoted CSV without modifying stock. |
| [TabularReport](src/foodcare/service/TabularReport.java) | Immutable report title, columns and rows used by both preview and export. |
| [DemoData](src/foodcare/service/DemoData.java) | Constructs fictional records for an empty demo workspace. |
| [FoodBankRepository](src/foodcare/repository/FoodBankRepository.java) | Storage interface: load, save, backup and location. |
| [SqliteFoodBankRepository](src/foodcare/repository/SqliteFoodBankRepository.java) | Implements storage with JDBC, schema setup, prepared statements, foreign keys, revision checks and transactions. |
| [StorageException](src/foodcare/repository/StorageException.java) | Passes storage failures to the UI instead of reporting false success. |

The service receives a repository, strategy and Clock in its constructor. This is **dependency injection**: tests can supply another repository or a fixed clock without changing the application logic.

### Startup and Swing classes — the interface

| Class / interface | Responsibility |
|---|---|
| [Main](src/Main.java) / [DemoMain](src/DemoMain.java) | Entry points for live and demo workspaces. |
| [Application](src/foodcare/Application.java) | Reads startup arguments, constructs the repository/strategy/service, opens storage off the UI thread and opens the frame on Swing's event thread. |
| [FoodCareFrame](src/foodcare/ui/FoodCareFrame.java) | Main window, navigation, menu, status messages and refreshing panels after successful actions. |
| [DashboardPanel](src/foodcare/ui/DashboardPanel.java) | Metrics, alerts, recent activity and its nested custom-painted CategoryChart. |
| [PeoplePanel](src/foodcare/ui/PeoplePanel.java) | Shared donor/beneficiary table and editor, using Person references plus the relevant profile fields. |
| [InventoryPanel](src/foodcare/ui/InventoryPanel.java) | Batch table, filters, receiving and write-offs. Contains ProductsPanel. |
| [ProductsPanel](src/foodcare/ui/ProductsPanel.java) | Product catalog and editor. |
| [DistributionsPanel](src/foodcare/ui/DistributionsPanel.java) | Package draft, allocation preview, history and delivery/cancellation controls. |
| [ReportsPanel](src/foodcare/ui/ReportsPanel.java) | Report type, date inputs, preview and export chooser. |
| [DataTable&lt;T&gt;](src/foodcare/ui/DataTable.java) | Generic reusable JTable wrapper with its table model, search, predicates, numeric sorting and selection mapping. |
| [Refreshable](src/foodcare/ui/Refreshable.java) | Interface letting the frame refresh different panel implementations through the same method. |
| [UI](src/foodcare/ui/UI.java) | Shared styling, forms, buttons and date/number parsing helpers. |

### Follow Reserve & prepare through the code

1. DistributionsPanel collects the beneficiary, date, notes and PackageItems, then calls `FoodBankService.prepare()`.
2. The service's `preview()` checks the active beneficiary and planned date, then calls `StockSelectionStrategy.allocate()`.
3. The runtime strategy is FirstExpiryFirstOut. It checks FoodProduct units, InventoryBatch dates and Stock's existing allocations. It returns Allocations or rejects a shortage before saving anything.
4. The service constructs a PREPARED Distribution and calls its private `commit()` helper.
5. Draft copies the collections, adds the Distribution and an Activity, and creates a new BankState with the expected revision.
6. SqliteFoodBankRepository checks the revision and writes the snapshot in one transaction. Failure rolls the transaction back.
7. Only after success does the service publish the committed BankState. FoodCareFrame refreshes its panels; Stock now includes the new reservation in its calculations.

```mermaid
sequenceDiagram
    participant Panel as DistributionsPanel
    participant Service as FoodBankService
    participant FEFO as FirstExpiryFirstOut
    participant Repo as SqliteFoodBankRepository
    participant DB as SQLite
    Panel->>Service: prepare(beneficiary, items, date, notes)
    Service->>FEFO: allocate(state, items, date)
    FEFO-->>Service: batch allocations or error
    Service->>Repo: save(snapshot with expected revision)
    Repo->>DB: transactional writes
    DB-->>Repo: commit or rollback
    Repo-->>Service: committed state or storage error
    Service-->>Panel: result; refresh or show error
```

### Where the OOP concepts appear

| Concept | Concrete example |
|---|---|
| Encapsulation | Domain fields are private/final; callers read them through getters. BankState's collection references are final and point to unmodifiable copies. |
| Abstraction | Person describes common person behavior; repository and strategy interfaces describe capabilities without SQL or algorithm details. |
| Inheritance | Donor and Beneficiary extend Person and reuse its common state and methods. |
| Overriding / polymorphism | Each subclass overrides `getRole()`. The service calls the strategy/repository through interfaces; the frame calls different panels through Refreshable. |
| Composition | A Distribution contains PackageItems and Allocations; the service contains a repository, strategy, clock and state. |
| Generics | DataTable&lt;T&gt; provides one table implementation for typed people, product, batch and distribution rows. |
| Immutability | Editing creates replacement domain records; an existing distribution's fields are not changed behind the stock calculations. |
| Dependency injection | Constructor-provided repository, strategy and Clock make behavior replaceable and testable. |

For example:

```java
Person person = new Donor("example-id", "Community Group", "", "Volunteers", true);
System.out.println(person.getRole()); // Calls Donor.getRole() and prints Donor
```

This is real runtime polymorphism: the variable's declared type is Person, but the object's implementation is Donor. Products, receipts and distributions have different responsibilities, so they cooperate through composition instead of being forced into that inheritance hierarchy.

### Code-reading and presentation order

Read or present **Person → Donor/Beneficiary → FoodProduct → InventoryBatch → PackageItem/Allocation → Distribution → FoodBankService → strategy → repository → UI**.

[FoodBankTests](tests/foodcare/tests/FoodBankTests.java) shows the interactions under test. It uses temporary databases, a repository test double to demonstrate failed saves, and an injected clock to check next-day expiry. Other checks cover reservations, cancellation, rollback, backups, reports and sorted table selections.

For more detail, see the [OOP class diagram](docs/OOP.md), [architecture/database explanation](docs/ARCHITECTURE.md), [demo presentation script](docs/DEMO.md), and [test coverage](docs/TESTING.md).

## Scope
This is a local, single-operator educational application, with optimistic protection against stale windows. It is not a multi-user server. SQLite currently persists a complete immutable snapshot per action; this favors understandable atomic behavior for course-sized datasets, not very large inventories.

People supported means the sum of the **current profile sizes** of unique beneficiaries with at least one completed delivery. It is not an estimate of meals and does not count repeat deliveries as new people. Quantities in different units are never summed into one misleading total. Expiry dates and physical handling checks must be provided by the operator.

## Dependencies
SQLite JDBC 3.55.0.0 and SLF4J 1.7.36 are vendored for an offline-ready Eclipse setup. Versions, sources, checksums and licenses are documented in [THIRD_PARTY.md](THIRD_PARTY.md).
