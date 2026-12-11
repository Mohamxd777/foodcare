# OOP walkthrough

## Responsibilities
| Layer | Classes | Responsibility |
|---|---|---|
| Domain | Donor, Destination, FoodItem and its subclasses, MilkDonation, RamadanDonation, RamadanBox | Donation data, validation and calculations |
| Application | DonationService | Add/edit/delete, profile changes, dirty state, loading, saving and reports |
| Storage | DonationRepository, FileDonationRepository | Persistence contract and local file implementation |
| Presentation | DonationGUI, DonationManagerPanel, DonationTableModel | Navigation, dialogs, search/filter/sort and display |
| Compatibility | FileHandler | Keeps the baseline static save/load API available |

## Core concepts to explain
- **Encapsulation:** `Donor` owns its collections and exposes unmodifiable views. Changes go through model methods. Domain fields are private; quantity and profile setters validate input. Donation objects themselves are still mutable, so callers should use the service for edits and dirty-state tracking.
- **Abstraction:** `FoodItem` contains shared name/quantity behavior but leaves meal calculations and categories to concrete classes. `DonationRepository` describes saving/loading without fixing a storage mechanism.
- **Inheritance:** GrainFood, FreshFood and CannedFood extend FoodItem. Common validation is inherited instead of repeated.
- **Polymorphism:** The table and report iterate `Donation` objects, calling `getImpact()` and `getStorageTip()` without switching on concrete food classes. Grain, fresh and canned food use their own `calculateMeals()` implementations.
- **Interfaces:** `Donation` extends `Donatable`; each donation provides a common presentation contract and storage advice. `DonationRepository` can be implemented by file storage, a database, or an in-memory test double.
- **Composition:** A Donor contains a Destination and lists of donation objects. DonationService contains a Donor and a repository. The manager contains its table model and sorter.
- **Dependency injection:** DonationService receives a DonationRepository in its constructor. Tests use an in-memory implementation without touching the application's saved file.
- **Single responsibility:** The repository parses files; the service coordinates application operations; Swing classes display and collect input. DonationGUI still owns the original add dialogs and can be split further as the project grows.

## Relationships
```mermaid
classDiagram
    Donatable <|-- Donation
    Donation <|.. FoodItem
    FoodItem <|-- GrainFood
    FoodItem <|-- FreshFood
    FoodItem <|-- CannedFood
    Donation <|.. MilkDonation
    Donation <|.. RamadanDonation
    Donor o-- Destination
    Donor o-- FoodItem
    Donor o-- MilkDonation
    DonationService --> Donor
    DonationService --> DonationRepository
    DonationRepository <|.. FileDonationRepository
    DonationGUI --> DonationService
    DonationManagerPanel --> DonationService
    DonationManagerPanel --> DonationTableModel
    DonationTableModel --> Donation
```

## Suggested demonstration
1. Add grain, fresh and canned food with the same quantity. Explain why their meal totals differ through overriding.
2. Add milk and Ramadan meals, then open Donation Manager. Explain how one table displays different domain types through the Donation interface.
3. Search for a food name, filter by category, sort quantities and edit a record. Show totals updating automatically.
4. Show the unmodifiable collection API and constructor-injected repository in code.
5. Run FoodCareTests. Point out the in-memory repository and the test proving malformed files do not replace current donations.

## Boundaries
There is one donor profile per saved collection. Ramadan meals are aggregated. File storage is backward-compatible, line based and local. Storage tips are educational and should be checked against food packaging instructions. The service is intended for use on Swing's event thread; concurrent multi-user storage is outside this version's scope.
