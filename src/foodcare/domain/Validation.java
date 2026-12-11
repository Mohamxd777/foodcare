package foodcare.domain;

import java.math.BigDecimal;

public final class Validation {
  private Validation() {}

  public static String text(String value, String field) {
    if (value == null || value.trim().isEmpty())
      throw new IllegalArgumentException(field + " is required.");
    if (value.length() > 240 || value.contains("\n") || value.contains("\r"))
      throw new IllegalArgumentException(field + " must be one line (240 characters maximum).");
    return value.trim();
  }

  public static String optional(String value) {
    if (value == null) return "";
    if (value.length() > 1000)
      throw new IllegalArgumentException("Notes must be 1,000 characters or fewer.");
    return value.trim();
  }

  public static BigDecimal quantity(BigDecimal value, boolean zeroAllowed) {
    if (value == null
        || value.signum() < 0
        || (!zeroAllowed && value.signum() == 0)
        || value.compareTo(new BigDecimal("1000000")) > 0
        || value.stripTrailingZeros().scale() > 3)
      throw new IllegalArgumentException(
          "Quantity must be "
              + (zeroAllowed ? "zero or positive" : "positive")
              + ", at most 1,000,000, with up to 3 decimal places.");
    return value.stripTrailingZeros();
  }

  public static String number(BigDecimal value) {
    return value.stripTrailingZeros().toPlainString();
  }
}
