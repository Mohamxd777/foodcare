package foodcare.domain;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

/** Recorded loss or disposal; the original receipt remains in history. */
public final class WriteOff {
  private final String id, batchId, reason;
  private final BigDecimal quantity;
  private final LocalDate date;

  public WriteOff(String id, String batchId, BigDecimal quantity, LocalDate date, String reason) {
    this.id = Validation.text(id, "ID");
    this.batchId = Validation.text(batchId, "Batch");
    this.quantity = Validation.quantity(quantity, false);
    this.date = Objects.requireNonNull(date);
    this.reason = Validation.text(reason, "Write-off reason");
  }

  public String getId() {
    return id;
  }

  public String getBatchId() {
    return batchId;
  }

  public BigDecimal getQuantity() {
    return quantity;
  }

  public LocalDate getDate() {
    return date;
  }

  public String getReason() {
    return reason;
  }
}
