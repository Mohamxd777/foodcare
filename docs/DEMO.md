# A presentation walkthrough

Run `DemoMain.java` in Eclipse. The amber DEMO WORKSPACE badge confirms that these are fictional records in a separate database. No production data is seeded.

1. **Dashboard:** explain the eight sample receipts, reserved delivery, low milk stock, expiring batches and an expired vegetable batch. The chart counts receipts, not incompatible quantities.
2. **Donors:** select Harvest Market. Show its profile and the receipts linked to it. Explain that archiving keeps history.
3. **Inventory → Stock batches:** search Rice. Compare the early-expiry and later-expiry batches, their free and reserved quantities, units and expiry dates.
4. **Distributions → Prepare a distribution:** choose Sample Family B, planned date today, Rice quantity 3. Add the product, then preview. Show that the earliest eligible rice batch is selected.
5. **Reserve & prepare:** inspect the new record and return to stock. The free quantity has fallen while reserved quantity has increased.
6. **Cancel & release stock:** the quantity becomes available again. Prepare another package and mark it delivered to show the irreversible completed state.
7. **Inventory → Receive donation:** record a new receipt from a donor, then show the updated history and dashboard.
8. **Write-off:** select the expired vegetable batch and record quantity 8 with a disposal reason. Its original receipt remains, but the loss is now traceable in Reports → Write-offs.
9. **Reports:** apply dates to receipts or distributions, search the preview, and export visible rows to CSV.
10. **OOP Guide:** connect the workflow to Person inheritance, immutable entities, repository/strategy interfaces, composition and transaction tests.

For a clean second demonstration, use a new temporary database with `Main --demo --db path/to/new-demo.db`. Existing demo workspaces persist changes and are not silently reseeded.
