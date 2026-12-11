package foodcare.domain;

import java.math.BigDecimal;

public enum Unit {
  KG("kg", false),
  LITER("liters", false),
  CAN("cans", true),
  PACK("packs", true),
  PIECE("pieces", true);
  private final String label;
  private final boolean whole;

  Unit(String label, boolean whole) {
    this.label = label;
    this.whole = whole;
  }

  public BigDecimal validate(BigDecimal amount, boolean zero) {
    BigDecimal valid = Validation.quantity(amount, zero);
    if (whole && valid.stripTrailingZeros().scale() > 0)
      throw new IllegalArgumentException(label + " must be a whole number.");
    return valid;
  }

  public String toString() {
    return label;
  }
}
