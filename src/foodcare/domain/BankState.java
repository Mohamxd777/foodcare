package foodcare.domain;

import java.util.*;

/** Immutable snapshot: UI cannot mutate collections or entities behind the service. */
public final class BankState {
  private final long revision;
  public final List<WriteOff> writeOffs;
  public final List<Donor> donors;
  public final List<Beneficiary> beneficiaries;
  public final List<FoodProduct> products;
  public final List<InventoryBatch> batches;
  public final List<Distribution> distributions;
  public final List<Activity> activities;

  public BankState(
      long revision,
      List<Donor> donors,
      List<Beneficiary> beneficiaries,
      List<FoodProduct> products,
      List<InventoryBatch> batches,
      List<Distribution> distributions,
      List<Activity> activities) {
    this(
        revision,
        donors,
        beneficiaries,
        products,
        batches,
        distributions,
        activities,
        Collections.emptyList());
  }

  public BankState(
      long revision,
      List<Donor> donors,
      List<Beneficiary> beneficiaries,
      List<FoodProduct> products,
      List<InventoryBatch> batches,
      List<Distribution> distributions,
      List<Activity> activities,
      List<WriteOff> writeOffs) {
    this.writeOffs = copy(writeOffs);
    this.revision = revision;
    this.donors = copy(donors);
    this.beneficiaries = copy(beneficiaries);
    this.products = copy(products);
    this.batches = copy(batches);
    this.distributions = copy(distributions);
    this.activities = copy(activities);
  }

  private static <T> List<T> copy(List<T> values) {
    return Collections.unmodifiableList(new ArrayList<>(values));
  }

  public long getRevision() {
    return revision;
  }

  public Donor donor(String id) {
    return donors.stream()
        .filter(x -> x.getId().equals(id))
        .findFirst()
        .orElseThrow(
            () -> new IllegalArgumentException("Donor no longer exists. Refresh the workspace."));
  }

  public Beneficiary beneficiary(String id) {
    return beneficiaries.stream()
        .filter(x -> x.getId().equals(id))
        .findFirst()
        .orElseThrow(
            () ->
                new IllegalArgumentException(
                    "Beneficiary no longer exists. Refresh the workspace."));
  }

  public FoodProduct product(String id) {
    return products.stream()
        .filter(x -> x.getId().equals(id))
        .findFirst()
        .orElseThrow(
            () -> new IllegalArgumentException("Product no longer exists. Refresh the workspace."));
  }

  public InventoryBatch batch(String id) {
    return batches.stream()
        .filter(x -> x.getId().equals(id))
        .findFirst()
        .orElseThrow(() -> new IllegalArgumentException("Batch no longer exists."));
  }

  public Distribution distribution(String id) {
    return distributions.stream()
        .filter(x -> x.getId().equals(id))
        .findFirst()
        .orElseThrow(() -> new IllegalArgumentException("Distribution no longer exists."));
  }

  public static BankState empty() {
    return new BankState(
        0,
        Collections.emptyList(),
        Collections.emptyList(),
        Collections.emptyList(),
        Collections.emptyList(),
        Collections.emptyList(),
        Collections.emptyList());
  }
}
