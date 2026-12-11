package foodcare.domain;

import java.math.BigDecimal;
import java.util.Objects;

public final class FoodProduct {
  private final String id, name, storage;
  private final Category category;
  private final Unit unit;
  private final BigDecimal reorderLevel;

  public FoodProduct(
      String id,
      String name,
      Category category,
      Unit unit,
      BigDecimal reorderLevel,
      String storage) {
    this.id = Validation.text(id, "ID");
    this.name = Validation.text(name, "Product name");
    this.category = Objects.requireNonNull(category);
    this.unit = Objects.requireNonNull(unit);
    this.reorderLevel = unit.validate(reorderLevel, true);
    this.storage = Validation.text(storage, "Storage guidance");
  }

  public String getId() {
    return id;
  }

  public String getName() {
    return name;
  }

  public Category getCategory() {
    return category;
  }

  public Unit getUnit() {
    return unit;
  }

  public BigDecimal getReorderLevel() {
    return reorderLevel;
  }

  public String getStorage() {
    return storage;
  }

  public String toString() {
    return name + " (" + unit + ")";
  }
}
