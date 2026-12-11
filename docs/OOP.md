# OOP walkthrough

## Encapsulation
Every domain entity uses private final fields. Quantity, date and identity validation is performed during construction. `BankState` copies each list and exposes an unmodifiable view; the contained entities are immutable too. UI code cannot silently change an inventory quantity or remove a reserved batch.

`FoodBankService` is the mutation boundary. It constructs a new state, asks its repository to commit it, and changes its published state only after persistence succeeds. Failed validation or storage leaves the previous state intact.

## Inheritance and polymorphism
`Person` is abstract. `Donor` and `Beneficiary` inherit common ID, name, contact and active-status behavior. Each overrides `getRole()`. `PeoplePanel` works with `Person` references, while the subclass-specific profile fields remain distinct.

This inheritance represents an actual shared concept. Products, receipts and distributions are composed objects rather than forced into the same hierarchy.

## Interfaces and dependency injection
`FoodBankRepository` defines loading, committing and backing up a workspace. `SqliteFoodBankRepository` supplies the JDBC implementation. `FoodBankService` receives the interface in its constructor, so application logic does not depend on a concrete storage API.

`StockSelectionStrategy` defines allocation. `FirstExpiryFirstOut` implements it. The service calls the interface's `allocate()` method. Another stock strategy can be provided without rewriting the package builder.

A `Clock` is injected as well. Tests can move to the next day to prove that a previously reserved batch cannot be delivered after expiry.

## Composition
- A `Distribution` contains `PackageItem` requests and `Allocation` records identifying actual stock batches.
- An `InventoryBatch` references a donor and a product. This keeps receipt history separate from the catalog.
- A `WriteOff` records loss against a batch without erasing its original receipt.
- `FoodBankService` contains a repository, strategy, clock and immutable workspace snapshot.
- Each Swing panel contains a reusable `DataTable` and the controls for one workflow.

## Responsibility boundaries
| Layer | Main responsibility |
|---|---|
| Domain | Valid records, quantities, identities and allowed distribution status transitions |
| Service | Cross-record rules, FEFO, reservations, archive restrictions, write-offs and reports |
| Repository | SQL, relationships, transactions, schema setup, revision checks and backups |
| UI | Forms, navigation, search/filter/sort, feedback and confirmations |

## Relationships
```mermaid
classDiagram
    Person <|-- Donor
    Person <|-- Beneficiary
    FoodBankService --> FoodBankRepository
    FoodBankRepository <|.. SqliteFoodBankRepository
    FoodBankService --> StockSelectionStrategy
    StockSelectionStrategy <|.. FirstExpiryFirstOut
    FoodBankService --> BankState
    BankState o-- Donor
    BankState o-- Beneficiary
    BankState o-- FoodProduct
    BankState o-- InventoryBatch
    BankState o-- Distribution
    BankState o-- WriteOff
    InventoryBatch --> Donor
    InventoryBatch --> FoodProduct
    Distribution --> Beneficiary
    Distribution *-- PackageItem
    Distribution *-- Allocation
    Allocation --> InventoryBatch
    WriteOff --> InventoryBatch
    FoodCareFrame --> FoodBankService
```

## Code to show during a presentation
1. `Person`, `Donor`, `Beneficiary`: inherited common state and overridden roles.
2. `BankState` and `InventoryBatch`: private final fields, copied collections and constructor validation.
3. `FoodBankService.prepare()`: interface-based allocation followed by an atomic commit.
4. `FirstExpiryFirstOut.allocate()`: eligibility, deterministic ordering and splitting a request across batches.
5. `SqliteFoodBankRepository.save()`: revision check, transaction commit/rollback and foreign-key relationships.
6. `FoodBankTests`: forced write failure, stale revision and next-day expiry scenarios.

## Deliberate trade-offs
PeoplePanel uses a small amount of type-specific logic for donor/beneficiary fields instead of adding a large abstraction framework. Repository commits replace a complete snapshot inside one transaction, keeping the course design easy to reason about. Neither approach is intended for a very large multi-user installation; the interfaces leave a path to incremental repositories and more specialized views later.
