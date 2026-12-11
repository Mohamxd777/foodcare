package foodcare.repository;

import foodcare.domain.*;
import java.math.BigDecimal;
import java.nio.file.*;
import java.sql.*;
import java.time.LocalDate;
import java.util.*;

/** Local SQLite persistence with foreign keys, atomic commits and optimistic revision checks. */
public final class SqliteFoodBankRepository implements FoodBankRepository {
  private final Path file;

  public SqliteFoodBankRepository(Path file) {
    this.file = file.toAbsolutePath().normalize();
    try {
      Class.forName("org.sqlite.JDBC");
      Files.createDirectories(this.file.getParent());
      try (Connection c = open();
          Statement s = c.createStatement()) {
        int version;
        try (ResultSet rs = s.executeQuery("PRAGMA user_version")) {
          version = rs.getInt(1);
        }
        if (version > 2) throw new SQLException("This database requires a newer FoodCare version.");
        s.execute(
            "CREATE TABLE IF NOT EXISTS meta (id INTEGER PRIMARY KEY CHECK(id=1), revision INTEGER"
                + " NOT NULL)");
        s.execute("INSERT OR IGNORE INTO meta VALUES(1,0)");
        s.execute(
            "CREATE TABLE IF NOT EXISTS donors (id TEXT PRIMARY KEY,name TEXT NOT NULL,contact TEXT"
                + " NOT NULL,organization TEXT NOT NULL,active INTEGER NOT NULL CHECK(active IN"
                + " (0,1)))");
        s.execute(
            "CREATE TABLE IF NOT EXISTS beneficiaries (id TEXT PRIMARY KEY,name TEXT NOT"
                + " NULL,contact TEXT NOT NULL,household INTEGER NOT NULL CHECK(household>0),area"
                + " TEXT NOT NULL,active INTEGER NOT NULL CHECK(active IN (0,1)))");
        s.execute(
            "CREATE TABLE IF NOT EXISTS products (id TEXT PRIMARY KEY,name TEXT NOT NULL UNIQUE"
                + " COLLATE NOCASE,category TEXT NOT NULL,unit TEXT NOT NULL,reorder_level TEXT NOT"
                + " NULL,storage TEXT NOT NULL)");
        s.execute(
            "CREATE TABLE IF NOT EXISTS batches (id TEXT PRIMARY KEY,donor_id TEXT NOT NULL"
                + " REFERENCES donors(id),product_id TEXT NOT NULL REFERENCES products(id),quantity"
                + " TEXT NOT NULL,received TEXT NOT NULL,expiry TEXT NOT NULL,notes TEXT NOT"
                + " NULL)");
        s.execute(
            "CREATE TABLE IF NOT EXISTS distributions (id TEXT PRIMARY KEY,beneficiary_id TEXT NOT"
                + " NULL REFERENCES beneficiaries(id),created TEXT NOT NULL,scheduled TEXT NOT"
                + " NULL,delivered TEXT,status TEXT NOT NULL CHECK(status IN"
                + " ('PREPARED','DELIVERED','CANCELLED')),notes TEXT NOT NULL)");
        s.execute(
            "CREATE TABLE IF NOT EXISTS package_items (distribution_id TEXT NOT NULL REFERENCES"
                + " distributions(id),product_id TEXT NOT NULL REFERENCES products(id),quantity"
                + " TEXT NOT NULL,PRIMARY KEY(distribution_id,product_id))");
        s.execute(
            "CREATE TABLE IF NOT EXISTS allocations (distribution_id TEXT NOT NULL REFERENCES"
                + " distributions(id),batch_id TEXT NOT NULL REFERENCES batches(id),quantity TEXT"
                + " NOT NULL,PRIMARY KEY(distribution_id,batch_id))");
        s.execute(
            "CREATE TABLE IF NOT EXISTS activity (id TEXT PRIMARY KEY,time TEXT NOT NULL,action"
                + " TEXT NOT NULL,detail TEXT NOT NULL)");
        s.execute("CREATE INDEX IF NOT EXISTS batch_expiry ON batches(product_id,expiry)");
        s.execute(
            "CREATE TABLE IF NOT EXISTS write_offs (id TEXT PRIMARY KEY,batch_id TEXT NOT NULL"
                + " REFERENCES batches(id),quantity TEXT NOT NULL,date TEXT NOT NULL,reason TEXT"
                + " NOT NULL)");
        s.execute("PRAGMA user_version=2");
      }
    } catch (Exception e) {
      throw error("Cannot open the FoodCare database", e);
    }
  }

  private Connection open() throws SQLException {
    Connection c = DriverManager.getConnection("jdbc:sqlite:" + file);
    try (Statement s = c.createStatement()) {
      s.execute("PRAGMA foreign_keys=ON");
      s.execute("PRAGMA busy_timeout=5000");
    }
    return c;
  }

  private StorageException error(String message, Exception e) {
    return new StorageException(message + ": " + e.getMessage(), e);
  }

  private interface Mapper<T> {
    T map(ResultSet r) throws SQLException;
  }

  private static <T> List<T> query(Connection c, String sql, Mapper<T> mapper, Object... args)
      throws SQLException {
    List<T> rows = new ArrayList<>();
    try (PreparedStatement p = c.prepareStatement(sql)) {
      bind(p, args);
      try (ResultSet r = p.executeQuery()) {
        while (r.next()) rows.add(mapper.map(r));
      }
    }
    return rows;
  }

  private static void bind(PreparedStatement p, Object... args) throws SQLException {
    for (int i = 0; i < args.length; i++) {
      Object v = args[i];
      if (v instanceof Enum<?>) v = ((Enum<?>) v).name();
      else if (v instanceof BigDecimal) v = ((BigDecimal) v).toPlainString();
      else if (v instanceof LocalDate) v = v.toString();
      else if (v instanceof Boolean) v = (Boolean) v ? 1 : 0;
      p.setObject(i + 1, v);
    }
  }

  private static int execute(Connection c, String sql, Object... args) throws SQLException {
    try (PreparedStatement p = c.prepareStatement(sql)) {
      bind(p, args);
      return p.executeUpdate();
    }
  }

  private static BigDecimal amount(ResultSet r, String name) throws SQLException {
    return new BigDecimal(r.getString(name));
  }

  public synchronized BankState load() {
    try (Connection c = open()) {
      c.setAutoCommit(false);
      long revision = query(c, "SELECT revision FROM meta WHERE id=1", r -> r.getLong(1)).get(0);
      List<Donor> donors =
          query(
              c,
              "SELECT * FROM donors ORDER BY name COLLATE NOCASE",
              r ->
                  new Donor(
                      r.getString("id"),
                      r.getString("name"),
                      r.getString("contact"),
                      r.getString("organization"),
                      r.getInt("active") == 1));
      List<Beneficiary> beneficiaries =
          query(
              c,
              "SELECT * FROM beneficiaries ORDER BY name COLLATE NOCASE",
              r ->
                  new Beneficiary(
                      r.getString("id"),
                      r.getString("name"),
                      r.getString("contact"),
                      r.getInt("household"),
                      r.getString("area"),
                      r.getInt("active") == 1));
      List<FoodProduct> products =
          query(
              c,
              "SELECT * FROM products ORDER BY name COLLATE NOCASE",
              r ->
                  new FoodProduct(
                      r.getString("id"),
                      r.getString("name"),
                      Category.valueOf(r.getString("category")),
                      Unit.valueOf(r.getString("unit")),
                      amount(r, "reorder_level"),
                      r.getString("storage")));
      List<InventoryBatch> batches =
          query(
              c,
              "SELECT * FROM batches ORDER BY received DESC,id",
              r ->
                  new InventoryBatch(
                      r.getString("id"),
                      r.getString("donor_id"),
                      r.getString("product_id"),
                      amount(r, "quantity"),
                      LocalDate.parse(r.getString("received")),
                      LocalDate.parse(r.getString("expiry")),
                      r.getString("notes")));
      List<Distribution> distributions =
          query(
              c,
              "SELECT * FROM distributions ORDER BY created DESC,id",
              r -> {
                String id = r.getString("id");
                List<PackageItem> items =
                    query(
                        c,
                        "SELECT * FROM package_items WHERE distribution_id=? ORDER BY product_id",
                        x -> new PackageItem(x.getString("product_id"), amount(x, "quantity")),
                        id);
                List<Allocation> allocations =
                    query(
                        c,
                        "SELECT * FROM allocations WHERE distribution_id=? ORDER BY batch_id",
                        x -> new Allocation(x.getString("batch_id"), amount(x, "quantity")),
                        id);
                String delivered = r.getString("delivered");
                return new Distribution(
                    id,
                    r.getString("beneficiary_id"),
                    LocalDate.parse(r.getString("created")),
                    LocalDate.parse(r.getString("scheduled")),
                    delivered == null ? null : LocalDate.parse(delivered),
                    DistributionStatus.valueOf(r.getString("status")),
                    items,
                    allocations,
                    r.getString("notes"));
              });
      List<Activity> activities =
          query(
              c,
              "SELECT * FROM activity ORDER BY time DESC,id",
              r ->
                  new Activity(
                      r.getString("id"),
                      r.getString("time"),
                      r.getString("action"),
                      r.getString("detail")));
      List<WriteOff> writeOffs =
          query(
              c,
              "SELECT * FROM write_offs ORDER BY date DESC,id",
              r ->
                  new WriteOff(
                      r.getString("id"),
                      r.getString("batch_id"),
                      amount(r, "quantity"),
                      LocalDate.parse(r.getString("date")),
                      r.getString("reason")));
      c.commit();
      return new BankState(
          revision, donors, beneficiaries, products, batches, distributions, activities, writeOffs);
    } catch (Exception e) {
      throw error("Cannot read FoodCare records", e);
    }
  }

  public synchronized BankState save(BankState state) {
    try (Connection c = open()) {
      c.setAutoCommit(false);
      try {
        if (execute(
                c,
                "UPDATE meta SET revision=revision+1 WHERE id=1 AND revision=?",
                state.getRevision())
            != 1)
          throw new SQLException("Workspace changed in another window. Refresh and try again.");
        for (String table :
            new String[] {
              "write_offs",
              "allocations",
              "package_items",
              "distributions",
              "batches",
              "products",
              "donors",
              "beneficiaries",
              "activity"
            }) execute(c, "DELETE FROM " + table);
        for (Donor d : state.donors)
          execute(
              c,
              "INSERT INTO donors VALUES(?,?,?,?,?)",
              d.getId(),
              d.getName(),
              d.getContact(),
              d.getOrganization(),
              d.isActive());
        for (Beneficiary b : state.beneficiaries)
          execute(
              c,
              "INSERT INTO beneficiaries VALUES(?,?,?,?,?,?)",
              b.getId(),
              b.getName(),
              b.getContact(),
              b.getHouseholdSize(),
              b.getArea(),
              b.isActive());
        for (FoodProduct p : state.products)
          execute(
              c,
              "INSERT INTO products VALUES(?,?,?,?,?,?)",
              p.getId(),
              p.getName(),
              p.getCategory(),
              p.getUnit(),
              p.getReorderLevel(),
              p.getStorage());
        for (InventoryBatch b : state.batches)
          execute(
              c,
              "INSERT INTO batches VALUES(?,?,?,?,?,?,?)",
              b.getId(),
              b.getDonorId(),
              b.getProductId(),
              b.getReceived(),
              b.getReceivedDate(),
              b.getExpiry(),
              b.getNotes());
        for (Distribution d : state.distributions) {
          execute(
              c,
              "INSERT INTO distributions VALUES(?,?,?,?,?,?,?)",
              d.getId(),
              d.getBeneficiaryId(),
              d.getCreated(),
              d.getScheduled(),
              d.getDelivered(),
              d.getStatus(),
              d.getNotes());
          for (PackageItem i : d.getItems())
            execute(
                c,
                "INSERT INTO package_items VALUES(?,?,?)",
                d.getId(),
                i.getProductId(),
                i.getQuantity());
          for (Allocation a : d.getAllocations())
            execute(
                c,
                "INSERT INTO allocations VALUES(?,?,?)",
                d.getId(),
                a.getBatchId(),
                a.getQuantity());
        }
        for (WriteOff w : state.writeOffs)
          execute(
              c,
              "INSERT INTO write_offs VALUES(?,?,?,?,?)",
              w.getId(),
              w.getBatchId(),
              w.getQuantity(),
              w.getDate(),
              w.getReason());
        for (Activity a : state.activities)
          execute(
              c,
              "INSERT INTO activity VALUES(?,?,?,?)",
              a.getId(),
              a.getTime(),
              a.getAction(),
              a.getDetail());
        c.commit();
      } catch (Exception e) {
        c.rollback();
        throw e;
      }
      return new BankState(
          state.getRevision() + 1,
          state.donors,
          state.beneficiaries,
          state.products,
          state.batches,
          state.distributions,
          state.activities,
          state.writeOffs);
    } catch (Exception e) {
      throw error("Could not save; no changes were committed", e);
    }
  }

  public synchronized void backup(Path destination) {
    Path target = destination.toAbsolutePath().normalize();
    if (target.equals(file) || Files.exists(target))
      throw new IllegalArgumentException(
          "Choose a new backup filename; existing files are never overwritten.");
    try (Connection c = open();
        PreparedStatement p = c.prepareStatement("VACUUM INTO ?")) {
      p.setString(1, target.toString());
      p.execute();
    } catch (Exception e) {
      throw error("Could not create database backup", e);
    }
  }

  public String getLocation() {
    return file.toString();
  }
}
