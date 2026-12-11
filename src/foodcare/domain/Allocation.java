package foodcare.domain;

import java.math.BigDecimal;

public final class Allocation {
  private final String batchId;
  private final BigDecimal quantity;

  public Allocation(String batchId, BigDecimal quantity) {
    this.batchId = Validation.text(batchId, "Batch");
    this.quantity = Validation.quantity(quantity, false);
  }

  public String getBatchId() {
    return batchId;
  }

  public BigDecimal getQuantity() {
    return quantity;
  }
}
