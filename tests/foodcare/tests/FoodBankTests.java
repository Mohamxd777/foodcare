package foodcare.tests;

import foodcare.domain.*;
import foodcare.repository.*;
import foodcare.service.*;
import foodcare.ui.*;
import java.math.BigDecimal;
import java.nio.file.*;
import java.sql.*;
import java.time.*;
import java.util.*;
import javax.swing.*;

public final class FoodBankTests {
  private static int checks;

  private static void check(boolean value, String description) {
    checks++;
    if (!value) throw new AssertionError(description);
  }

  private static void rejects(Runnable action, String description) {
    try {
      action.run();
      throw new AssertionError(description);
    } catch (IllegalArgumentException | StorageException expected) {
      checks++;
    }
  }

  private static BigDecimal q(String value) {
    return new BigDecimal(value);
  }

  private static final LocalDate DAY = LocalDate.of(2026, 12, 11);
  private static final Clock CLOCK =
      Clock.fixed(DAY.atStartOfDay(ZoneOffset.UTC).toInstant(), ZoneOffset.UTC);

  private static FoodBankService open(Path file) {
    return new FoodBankService(
        new SqliteFoodBankRepository(file), new FirstExpiryFirstOut(), CLOCK);
  }

  private static void equal(BigDecimal actual, String expected, String description) {
    check(actual.compareTo(q(expected)) == 0, description + ": " + actual);
  }

  public static void main(String[] args) throws Exception {
    Path directory = Files.createTempDirectory("foodcare-suite-");
    try {
      FoodBankRepository failingStore =
          new FoodBankRepository() {
            public BankState load() {
              return BankState.empty();
            }

            public BankState save(BankState state) {
              throw new StorageException("Simulated storage failure", null);
            }

            public void backup(Path destination) {
              throw new UnsupportedOperationException();
            }

            public String getLocation() {
              return "in-memory test double";
            }
          };
      FoodBankService isolated =
          new FoodBankService(failingStore, new FirstExpiryFirstOut(), CLOCK);
      rejects(
          () -> isolated.saveDonor(null, "Not committed", "", "", true),
          "Injected repository failure propagates");
      check(isolated.state().donors.isEmpty(), "Failed repository never publishes a new state");
      Path file = directory.resolve("bank.db");
      FoodBankService service = open(file);
      check(service.state().donors.isEmpty(), "New live database is empty");
      String donor =
          service.saveDonor(null, "Test donor", "person@example.test", "Test organization", true);
      String home = service.saveBeneficiary(null, "Test household", "", 4, "North", true);
      String rice =
          service.saveProduct(null, "Rice", Category.GRAINS, Unit.KG, q("5"), "Dry and sealed");
      String cans =
          service.saveProduct(null, "Beans", Category.CANNED, Unit.CAN, q("5"), "Cool and dry");
      rejects(
          () -> service.saveProduct(null, "rice", Category.GRAINS, Unit.KG, q("2"), "Dry"),
          "Duplicate product rejected");
      rejects(
          () -> service.receive(donor, cans, q("1.5"), DAY, DAY.plusDays(30), ""),
          "Counted units reject fractions");
      rejects(
          () -> service.receive(donor, rice, q("1.2345"), DAY, DAY.plusDays(30), ""),
          "More than 3 decimals rejected");
      rejects(
          () -> service.receive(donor, rice, q("-2"), DAY, DAY.plusDays(30), ""),
          "Negative receipt rejected");
      rejects(
          () -> service.receive(donor, rice, q("2"), DAY.plusDays(1), DAY.plusDays(30), ""),
          "Future receipt rejected");
      rejects(
          () -> service.receive(donor, rice, q("2"), DAY.minusDays(5), DAY.minusDays(1), ""),
          "Expired receipt rejected");
      String late =
          service.receive(donor, rice, q("10"), DAY.minusDays(2), DAY.plusDays(20), "Later expiry");
      String early =
          service.receive(donor, rice, q("5"), DAY.minusDays(1), DAY.plusDays(2), "Early expiry");
      rejects(
          () -> service.saveProduct(rice, "Rice", Category.GRAINS, Unit.PACK, q("2"), "Dry"),
          "Cannot change historical units");
      List<PackageItem> request = Collections.singletonList(new PackageItem(rice, q("7")));
      List<Allocation> allocation = service.preview(home, request, DAY.plusDays(1));
      check(
          allocation.size() == 2 && allocation.get(0).getBatchId().equals(early),
          "FEFO chooses earliest expiry");
      equal(allocation.get(0).getQuantity(), "5", "FEFO fills early batch");
      equal(allocation.get(1).getQuantity(), "2", "FEFO splits remainder");
      equal(Stock.available(service.state(), rice, DAY), "15", "Preview does not reserve");
      List<Allocation> future =
          service.preview(
              home, Collections.singletonList(new PackageItem(rice, q("8"))), DAY.plusDays(3));
      check(
          future.size() == 1 && future.get(0).getBatchId().equals(late),
          "Planned date excludes stock expiring earlier");
      String prepared = service.prepare(home, request, DAY.plusDays(1), "Test package");
      equal(Stock.available(service.state(), rice, DAY), "8", "Preparing reserves stock");
      rejects(
          () ->
              service.prepare(
                  home, Collections.singletonList(new PackageItem(rice, q("9"))), DAY, ""),
          "Cannot reserve stock twice");
      check(
          service.state().distributions.size() == 1,
          "Failed allocation creates no partial distribution");
      service.cancel(prepared);
      equal(Stock.available(service.state(), rice, DAY), "15", "Cancellation releases reservation");
      rejects(() -> service.deliver(prepared), "Cancelled package cannot be delivered");
      String completed = service.prepare(home, request, DAY, "");
      service.deliver(completed);
      equal(
          Stock.available(service.state(), rice, DAY),
          "8",
          "Delivery consumes exactly reserved amount");
      rejects(() -> service.deliver(completed), "Double delivery rejected");
      rejects(
          () -> service.cancel(completed), "Delivered stock cannot be released by cancellation");
      service.receive(donor, cans, q("12"), DAY, DAY.plusDays(60), "");
      String expiring =
          service.prepare(home, Collections.singletonList(new PackageItem(rice, q("1"))), DAY, "");
      FoodBankService later =
          new FoodBankService(
              new SqliteFoodBankRepository(file),
              new FirstExpiryFirstOut(),
              Clock.fixed(
                  DAY.plusDays(3).atStartOfDay(ZoneOffset.UTC).toInstant(), ZoneOffset.UTC));
      // Remaining early stock was exhausted by the completed delivery; add a boundary case in
      // another database below.
      check(
          later.state().distribution(expiring).getStatus() == DistributionStatus.PREPARED,
          "Prepared package persists");
      service.saveDonor(donor, "Test donor", "", "", false);
      rejects(
          () -> service.receive(donor, rice, q("2"), DAY, DAY.plusDays(10), ""),
          "Archived donor cannot supply new receipts");
      service.saveBeneficiary(home, "Test household", "", 4, "North", false);
      rejects(
          () -> service.preview(home, request, DAY),
          "Archived beneficiary cannot receive a new package");
      check(!service.state().batches.isEmpty(), "Archiving preserves history");
      try {
        service.state().donors.clear();
        throw new AssertionError("Snapshot mutable");
      } catch (UnsupportedOperationException expected) {
        checks++;
      }
      FoodBankService reopened = open(file);
      check(reopened.state().distributions.size() == 3, "Distribution history survives reopen");
      equal(Stock.available(reopened.state(), rice, DAY), "7", "Stock survives reopen");
      FoodBankService stale = open(file);
      reopened.saveDonor(null, "Another donor", "", "", true);
      long revision = stale.state().getRevision();
      rejects(() -> stale.saveDonor(null, "Stale donor", "", "", true), "Stale write rejected");
      check(
          stale.state().getRevision() == revision, "Failed write doesn't mutate service snapshot");
      stale.refresh();
      check(stale.state().donors.size() == 2, "Refresh sees committed records");
      // Trigger failure after parent rows have been rewritten: the complete transaction must roll
      // back.
      try (Connection c = DriverManager.getConnection("jdbc:sqlite:" + file);
          Statement st = c.createStatement()) {
        st.execute(
            "CREATE TRIGGER injected_failure BEFORE INSERT ON batches BEGIN SELECT RAISE(ABORT,"
                + " 'Injected write failure'); END");
      }
      long before = stale.state().getRevision();
      rejects(
          () -> stale.saveDonor(null, "Should roll back", "", "", true),
          "Injected database failure surfaced");
      FoodBankService after = open(file);
      check(
          after.state().donors.size() == 2 && after.state().getRevision() == before,
          "Failed transaction preserves records and revision");
      try (Connection c = DriverManager.getConnection("jdbc:sqlite:" + file);
          Statement st = c.createStatement()) {
        st.execute("DROP TRIGGER injected_failure");
      }
      Path backup = directory.resolve("backup.db");
      after.backup(backup);
      FoodBankService backupService = open(backup);
      check(backupService.state().distributions.size() == 3, "Backup restores full history");
      rejects(() -> after.backup(backup), "Backup never overwrites an existing file");
      try (Connection c = DriverManager.getConnection("jdbc:sqlite:" + file);
          Statement st = c.createStatement();
          ResultSet result = st.executeQuery("PRAGMA foreign_key_check")) {
        check(!result.next(), "Foreign keys valid");
      }
      // Expiry is inclusive on its date; delivering the next day must be rejected.
      Path boundaryFile = directory.resolve("expiry.db");
      FoodBankService boundary = open(boundaryFile);
      String bd = boundary.saveDonor(null, "Donor", "", "", true),
          bh = boundary.saveBeneficiary(null, "Home", "", 2, "Area", true),
          bp = boundary.saveProduct(null, "Fresh", Category.FRESH, Unit.KG, q("1"), "Refrigerate");
      boundary.receive(bd, bp, q("3"), DAY, DAY, "");
      String order =
          boundary.prepare(bh, Collections.singletonList(new PackageItem(bp, q("2"))), DAY, "");
      FoodBankService nextDay =
          new FoodBankService(
              new SqliteFoodBankRepository(boundaryFile),
              new FirstExpiryFirstOut(),
              Clock.offset(CLOCK, Duration.ofDays(1)));
      rejects(() -> nextDay.deliver(order), "Expired reservations cannot be delivered");
      nextDay.cancel(order);
      equal(
          Stock.available(nextDay.state(), bp, DAY.plusDays(1)),
          "0",
          "Cancelled expired stock remains unusable");
      rejects(
          () -> boundary.writeOff(boundary.state().batches.get(0).getId(), q("2"), "Expired"),
          "Reserved quantities cannot be written off");
      nextDay.writeOff(
          nextDay.state().batches.get(0).getId(), q("3"), "Expired; segregated and disposed");
      check(nextDay.state().writeOffs.size() == 1, "Write-off recorded");
      equal(
          Stock.free(nextDay.state(), nextDay.state().batches.get(0)),
          "0",
          "Write-off removes physical free stock");
      FoodBankService lossReopen =
          new FoodBankService(
              new SqliteFoodBankRepository(boundaryFile), new FirstExpiryFirstOut(), CLOCK);
      check(lossReopen.state().writeOffs.size() == 1, "Write-off persists");
      rejects(
          () -> nextDay.writeOff(nextDay.state().batches.get(0).getId(), q("1"), "More"),
          "Cannot write off stock twice");
      check(
          ReportService.build(nextDay.state(), "Write-offs", DAY, DAY.plusDays(1), DAY).rows.size()
              == 1,
          "Write-off report");
      TabularReport report =
          ReportService.build(after.state(), "Donations", DAY.minusDays(10), DAY, DAY);
      check(report.rows.size() == 3, "Date-bounded receipt report");
      rejects(
          () -> ReportService.build(after.state(), "Donations", DAY, DAY.minusDays(1), DAY),
          "Reversed report dates rejected");
      TabularReport escaped =
          new TabularReport(
              "CSV",
              Arrays.asList("Name", "Notes"),
              Collections.singletonList(Arrays.asList("=SUM(1,2)", "Rice, \"brown\"\nline")));
      Path csv = directory.resolve("report.csv");
      ReportService.exportCsv(escaped, csv);
      String csvText = new String(Files.readAllBytes(csv), "UTF-8");
      check(
          csvText.contains("'=SUM") && csvText.contains("\"\"brown\"\""),
          "CSV quotes and formula text escaped");
      FoodBankService demo = open(directory.resolve("demo.db"));
      demo.installDemo();
      int count = demo.state().batches.size();
      demo.installDemo();
      check(count == 8 && demo.state().batches.size() == 8, "Demo seeding is idempotent");
      check(
          demo.state().batches.stream().anyMatch(b -> b.isExpired(DAY)),
          "Demo includes expiry alert scenario");
      SwingUtilities.invokeAndWait(
          () -> {
            UI.install();
            DataTable<FoodProduct> table =
                new DataTable<>(
                    new String[] {"Product", "Threshold"},
                    p -> new Object[] {p.getName(), p.getReorderLevel()});
            table.rows(demo.state().products);
            table.search.setText("MILK");
            check(table.table.getRowCount() == 1, "Case-insensitive table search");
            check(
                table.visibleRows().get(0).getName().equals("Milk"), "Visible rows map correctly");
            table.search.setText("");
            table.predicate(p -> p.getUnit() == Unit.PACK);
            check(table.table.getRowCount() == 2, "Predicate combines with search");
            table.table.getRowSorter().toggleSortOrder(1);
            check(
                ((BigDecimal) table.table.getValueAt(0, 1)).compareTo(q("10")) == 0,
                "Quantities sort numerically");
            table.table.setRowSelectionInterval(0, 0);
            check(
                table.selected().getName().equals("Bread"),
                "Sorted selection maps to domain object");
            javax.swing.JLabel rendered =
                (javax.swing.JLabel)
                    table.table.prepareRenderer(table.table.getCellRenderer(0, 1), 0, 1);
            check(
                rendered.getText().equals("10"), "Quantities display without scientific notation");
            table.search.setText("[");
            check(table.table.getRowCount() == 0, "Search treats regex symbols literally");
          });
      System.out.println(
          "PASS: "
              + checks
              + " checks — FEFO, reservation lifecycle, dates, units, profiles, persistence,"
              + " rollback, stale writes, backups, reports, demo and Swing tables.");
    } finally {
      try (java.util.stream.Stream<Path> paths = Files.walk(directory)) {
        paths
            .sorted(Comparator.reverseOrder())
            .forEach(
                p -> {
                  try {
                    Files.deleteIfExists(p);
                  } catch (Exception e) {
                    throw new RuntimeException(e);
                  }
                });
      }
    }
  }
}
