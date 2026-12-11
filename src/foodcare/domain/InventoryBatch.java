package foodcare.domain;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

public final class InventoryBatch {
  private final String id, donorId, productId, notes;
  private final BigDecimal received;
  private final LocalDate receivedDate, expiry;

  public InventoryBatch(
      String id,
      String donorId,
      String productId,
      BigDecimal received,
      LocalDate receivedDate,
      LocalDate expiry,
      String notes) {
    this.id = Validation.text(id, "ID");
    this.donorId = Validation.text(donorId, "Donor");
    this.productId = Validation.text(productId, "Product");
    this.received = Validation.quantity(received, false);
    this.receivedDate = Objects.requireNonNull(receivedDate);
    this.expiry = Objects.requireNonNull(expiry);
    if (expiry.isBefore(receivedDate))
      throw new IllegalArgumentException("Expiry cannot be before receipt date.");
    this.notes = Validation.optional(notes);
  }

  public String getId() {
    return id;
  }

  public String getDonorId() {
    return donorId;
  }

  public String getProductId() {
    return productId;
  }

  public BigDecimal getReceived() {
    return received;
  }

  public LocalDate getReceivedDate() {
    return receivedDate;
  }

  public LocalDate getExpiry() {
    return expiry;
  }

  public String getNotes() {
    return notes;
  }

  public boolean isExpired(LocalDate date) {
    return expiry.isBefore(date);
  }
}
