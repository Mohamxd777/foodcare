# Verification

Run `./build.ps1 -Test`. The tests compile and run without JUnit. SQLite test databases, backups and exports are created under a temporary directory and removed at the end. Tests do not use the live or demo database.

The regression suite covers:
- Product names, whole-number units, precision, negative quantities, future receipts and expired donations.
- FEFO ordering, split batches, future delivery eligibility and non-mutating previews.
- Immediate reservations, shortage rejection, cancellation release and delivery consumption.
- Rejection of double delivery and cancellation after delivery.
- Next-day expiry of an already-reserved package.
- Write-offs, reserved-stock protection, repeated losses and persistence.
- Archive restrictions while preserving history; immutable state collections.
- Close/reopen behavior, stale writes, forced SQLite trigger failure and full rollback.
- Consistent database backups and foreign-key integrity.
- Report date boundaries, CSV quoting and spreadsheet formula text handling.
- Idempotent demo seeding and separate empty live databases.
- Swing search, filters, numeric sorting and selection mapping after sorting.

The desktop review additionally checks Eclipse launch, dashboard layout, navigation, profile/history forms, inventory, distribution details, report screens and the OOP guide. Physical food quality, actual delivery and food-handling decisions are outside automated software tests.
