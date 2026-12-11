# Architecture and persistence

## Mutation sequence
A Swing event calls the service. The service validates domain data and cross-record rules, creates a new snapshot and activity record, and calls the repository. SQLite verifies the expected revision, writes all related records inside one transaction, then commits. Only then does the service replace its published snapshot and the frame refresh its views.

If validation, a foreign key, a lock, a trigger or another write fails, the transaction rolls back. The service retains its previous snapshot. If another window has committed first, the revision check rejects the stale save; Refresh loads the new state before another attempt.

## Inventory arithmetic
For a batch:

`free = received − prepared allocations − delivered allocations − write-offs`

Cancelled allocations remain in the historical distribution but do not reduce free stock. Product availability includes only free stock received by the relevant date and not expired on that date. Delivery does not subtract again: it moves the same allocation from prepared to delivered. Decimal arithmetic uses BigDecimal.

## Database tables
- `meta`: one workspace revision.
- `donors`, `beneficiaries`: person profiles and active flags.
- `products`: category, unit, low-stock threshold and storage instructions.
- `batches`: donation receipt with donor/product foreign keys, receipt date and expiry.
- `distributions`: beneficiary, dates, state and notes.
- `package_items`: requested quantities by distribution/product.
- `allocations`: selected batch quantities by distribution.
- `write_offs`: quantity, reason and date against a batch.
- `activity`: user-readable operation history.

Schema version 2 is stored in SQLite's `user_version`; version 1 workspaces acquire the write-off table on opening. Databases from a newer schema are rejected without a reset. SQL values use prepared statements. Foreign keys and a busy timeout are enabled on every connection. Connections, statements and result sets are closed using try-with-resources.

## Storage choices
Quantities are stored as decimal text to preserve precision. Dates use ISO LocalDate strings. Primary IDs are UUIDs (short references are displayed in tables; full IDs remain in storage and exports). Schema tables use foreign keys; allocation feasibility and unit rules are enforced by the application service.

Backups use SQLite `VACUUM INTO` instead of copying an open file. Existing backup files are not overwritten. The live and demo databases are separate files, ignored by Git.

## UI behavior
The UI uses Java Swing throughout: CardLayout navigation, forms, JTable models and sorters, tabs, scroll panes and a small custom-painted category chart. Search is a literal case-insensitive substring, including punctuation. Tables map sorted/filtered selections back to the original domain record. Form errors are shown in the persistent bottom status area, with the full text available on hover.

Startup database work runs on a background thread. Small local mutations run synchronously on Swing's event thread; large imports and bulk operations are outside this version's scope. A timer refreshes date-sensitive views when the day changes. Refresh is available for changes made in another window.

## Legacy boundary
The original calculator branches are preserved in Git. The new system does not infer units from old `donations.txt` quantities or convert them automatically. No legacy file is deleted or overwritten.
