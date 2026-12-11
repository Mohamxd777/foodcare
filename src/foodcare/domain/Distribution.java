package foodcare.domain;

import java.time.LocalDate;
import java.util.*;

public final class Distribution {
  private final String id, beneficiaryId, notes;
  private final LocalDate created, scheduled, delivered;
  private final DistributionStatus status;
  private final List<PackageItem> items;
  private final List<Allocation> allocations;

  public Distribution(
      String id,
      String beneficiaryId,
      LocalDate created,
      LocalDate scheduled,
      LocalDate delivered,
      DistributionStatus status,
      List<PackageItem> items,
      List<Allocation> allocations,
      String notes) {
    this.id = Validation.text(id, "ID");
    this.beneficiaryId = Validation.text(beneficiaryId, "Beneficiary");
    this.created = Objects.requireNonNull(created);
    this.scheduled = Objects.requireNonNull(scheduled);
    this.delivered = delivered;
    this.status = Objects.requireNonNull(status);
    this.items = Collections.unmodifiableList(new ArrayList<>(items));
    this.allocations = Collections.unmodifiableList(new ArrayList<>(allocations));
    this.notes = Validation.optional(notes);
    if (items.isEmpty() || allocations.isEmpty())
      throw new IllegalArgumentException("A distribution needs stock allocations.");
    if (scheduled.isBefore(created))
      throw new IllegalArgumentException("Planned date cannot be before creation.");
    if ((status == DistributionStatus.DELIVERED) != (delivered != null))
      throw new IllegalArgumentException("Invalid delivery date.");
  }

  public String getId() {
    return id;
  }

  public String getBeneficiaryId() {
    return beneficiaryId;
  }

  public LocalDate getCreated() {
    return created;
  }

  public LocalDate getScheduled() {
    return scheduled;
  }

  public LocalDate getDelivered() {
    return delivered;
  }

  public DistributionStatus getStatus() {
    return status;
  }

  public List<PackageItem> getItems() {
    return items;
  }

  public List<Allocation> getAllocations() {
    return allocations;
  }

  public String getNotes() {
    return notes;
  }

  public Distribution transition(DistributionStatus target, LocalDate date) {
    if (status != DistributionStatus.PREPARED || target == DistributionStatus.PREPARED)
      throw new IllegalArgumentException(
          "Only prepared distributions can be delivered or cancelled.");
    return new Distribution(
        id,
        beneficiaryId,
        created,
        scheduled,
        target == DistributionStatus.DELIVERED ? date : null,
        target,
        items,
        allocations,
        notes);
  }
}
