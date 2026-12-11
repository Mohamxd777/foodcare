package foodcare.service;

import foodcare.domain.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

/** Fictional records used exclusively by the isolated demo workspace. */
public final class DemoData {
  private DemoData() {}

  private static BigDecimal q(String x) {
    return new BigDecimal(x);
  }

  public static BankState create(LocalDate t, long revision) {
    List<Donor> donors =
        Arrays.asList(
            new Donor("d1", "Harvest Market", "market@example.test", "Harvest Market", true),
            new Donor(
                "d2", "Community Volunteers", "volunteers@example.test", "Community group", true),
            new Donor("d3", "Green Fields Farm", "farm@example.test", "Green Fields", true),
            new Donor("d4", "Nour Bakery", "bakery@example.test", "Nour Bakery", true));
    List<Beneficiary> homes =
        Arrays.asList(
            new Beneficiary(
                "h1",
                "Hope Community Kitchen",
                "kitchen@example.test",
                30,
                "Central district",
                true),
            new Beneficiary(
                "h2", "Sample Family A", "family-a@example.test", 5, "North district", true),
            new Beneficiary(
                "h3", "Sample Family B", "family-b@example.test", 4, "East district", true),
            new Beneficiary(
                "h4", "Sunrise Shelter", "shelter@example.test", 18, "West district", true));
    List<FoodProduct> products =
        Arrays.asList(
            new FoodProduct(
                "p1",
                "Rice",
                Category.GRAINS,
                Unit.KG,
                q("25"),
                "Keep sealed in a cool, dry place."),
            new FoodProduct(
                "p2",
                "Canned beans",
                Category.CANNED,
                Unit.CAN,
                q("20"),
                "Keep cans dry; reject damaged packaging."),
            new FoodProduct(
                "p3",
                "Fresh vegetables",
                Category.FRESH,
                Unit.KG,
                q("15"),
                "Follow produce-specific temperature and handling instructions."),
            new FoodProduct(
                "p4",
                "Milk",
                Category.DAIRY,
                Unit.LITER,
                q("20"),
                "Follow package refrigeration and use-by instructions."),
            new FoodProduct(
                "p5",
                "Bread",
                Category.OTHER,
                Unit.PACK,
                q("10"),
                "Keep packaged; check for spoilage."),
            new FoodProduct(
                "p6", "Pasta", Category.GRAINS, Unit.PACK, q("15"), "Store sealed, cool and dry."));
    List<InventoryBatch> batches =
        Arrays.asList(
            new InventoryBatch(
                "b1",
                "d1",
                "p1",
                q("80"),
                t.minusDays(12),
                t.plusDays(4),
                "Early-expiry rice batch"),
            new InventoryBatch(
                "b2", "d2", "p1", q("100"), t.minusDays(3), t.plusDays(90), "Longer-life rice"),
            new InventoryBatch(
                "b3", "d1", "p2", q("90"), t.minusDays(10), t.plusDays(180), "Canned food drive"),
            new InventoryBatch(
                "b4", "d3", "p3", q("25"), t.minusDays(2), t.plusDays(2), "Use soon"),
            new InventoryBatch(
                "b5", "d1", "p4", q("12"), t.minusDays(1), t.plusDays(5), "Refrigerated"),
            new InventoryBatch(
                "b6", "d4", "p5", q("24"), t, t.plusDays(1), "Fresh bakery donation"),
            new InventoryBatch(
                "b7", "d2", "p6", q("40"), t.minusDays(4), t.plusDays(120), "Community drive"),
            new InventoryBatch(
                "b8",
                "d3",
                "p3",
                q("8"),
                t.minusDays(8),
                t.minusDays(1),
                "Historical expired batch; excluded from allocation"));
    Distribution delivered =
        new Distribution(
            "s1",
            "h1",
            t.minusDays(5),
            t.minusDays(4),
            t.minusDays(4),
            DistributionStatus.DELIVERED,
            Arrays.asList(new PackageItem("p1", q("20")), new PackageItem("p2", q("15"))),
            Arrays.asList(new Allocation("b1", q("20")), new Allocation("b3", q("15"))),
            "Fictional community delivery");
    Distribution prepared =
        new Distribution(
            "s2",
            "h2",
            t,
            t.plusDays(1),
            null,
            DistributionStatus.PREPARED,
            Arrays.asList(new PackageItem("p1", q("5")), new PackageItem("p2", q("5"))),
            Arrays.asList(new Allocation("b1", q("5")), new Allocation("b3", q("5"))),
            "Ready for dispatch");
    List<Activity> activity =
        Arrays.asList(
            new Activity(
                "a1", t + "T09:30:00", "Distribution prepared", "Sample Family A; 2 product types"),
            new Activity(
                "a2", t + "T08:00:00", "Donation received", "24 packs Bread from Nour Bakery"),
            new Activity(
                "a3",
                t.minusDays(4) + "T12:00:00",
                "Distribution delivered",
                "Hope Community Kitchen"));
    return new BankState(
        revision, donors, homes, products, batches, Arrays.asList(delivered, prepared), activity);
  }
}
