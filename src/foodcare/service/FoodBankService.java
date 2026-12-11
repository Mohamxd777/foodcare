package foodcare.service;

import foodcare.domain.*;
import foodcare.repository.FoodBankRepository;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.*;
import java.util.*;
import java.util.function.Consumer;

/** Mutations validate and commit before publishing an immutable snapshot to the UI. */
public final class FoodBankService {
  private final FoodBankRepository repository;
  private final StockSelectionStrategy strategy;
  private final Clock clock;
  private BankState state;

  public FoodBankService(
      FoodBankRepository repository, StockSelectionStrategy strategy, Clock clock) {
    this.repository = Objects.requireNonNull(repository);
    this.strategy = Objects.requireNonNull(strategy);
    this.clock = Objects.requireNonNull(clock);
    state = repository.load();
  }

  public BankState state() {
    return state;
  }

  public LocalDate today() {
    return LocalDate.now(clock);
  }

  public String location() {
    return repository.getLocation();
  }

  public String strategyName() {
    return strategy.getName();
  }

  public void refresh() {
    state = repository.load();
  }

  public void backup(Path destination) {
    repository.backup(destination);
  }

  public static String id() {
    return UUID.randomUUID().toString();
  }

  private static final class Draft {
    final List<Donor> donors;
    final List<Beneficiary> beneficiaries;
    final List<FoodProduct> products;
    final List<InventoryBatch> batches;
    final List<Distribution> distributions;
    final List<Activity> activities;
    final List<WriteOff> writeOffs;

    Draft(BankState s) {
      writeOffs = new ArrayList<>(s.writeOffs);
      donors = new ArrayList<>(s.donors);
      beneficiaries = new ArrayList<>(s.beneficiaries);
      products = new ArrayList<>(s.products);
      batches = new ArrayList<>(s.batches);
      distributions = new ArrayList<>(s.distributions);
      activities = new ArrayList<>(s.activities);
    }

    BankState snapshot(long revision) {
      return new BankState(
          revision, donors, beneficiaries, products, batches, distributions, activities, writeOffs);
    }
  }

  private void commit(String action, String detail, Consumer<Draft> change) {
    Draft draft = new Draft(state);
    change.accept(draft);
    draft.activities.add(
        0, new Activity(id(), LocalDateTime.now(clock).toString(), action, detail));
    state = repository.save(draft.snapshot(state.getRevision()));
  }

  public String saveDonor(
      String existingId, String name, String contact, String organization, boolean active) {
    String id = existingId == null ? id() : existingId;
    Donor donor = new Donor(id, name, contact, organization, active);
    if (existingId != null) state.donor(id);
    commit(
        existingId == null ? "Donor registered" : "Donor updated",
        name,
        d -> {
          d.donors.removeIf(x -> x.getId().equals(id));
          d.donors.add(donor);
        });
    return id;
  }

  public String saveBeneficiary(
      String existingId, String name, String contact, int household, String area, boolean active) {
    String id = existingId == null ? id() : existingId;
    Beneficiary beneficiary = new Beneficiary(id, name, contact, household, area, active);
    if (existingId != null) state.beneficiary(id);
    commit(
        existingId == null ? "Beneficiary registered" : "Beneficiary updated",
        name,
        d -> {
          d.beneficiaries.removeIf(x -> x.getId().equals(id));
          d.beneficiaries.add(beneficiary);
        });
    return id;
  }

  public String saveProduct(
      String existingId,
      String name,
      Category category,
      Unit unit,
      BigDecimal threshold,
      String storage) {
    String id = existingId == null ? id() : existingId;
    FoodProduct product = new FoodProduct(id, name, category, unit, threshold, storage);
    for (FoodProduct p : state.products)
      if (!p.getId().equals(id) && p.getName().equalsIgnoreCase(product.getName()))
        throw new IllegalArgumentException("A product with this name already exists.");
    if (existingId != null
        && state.product(id).getUnit() != unit
        && state.batches.stream().anyMatch(b -> b.getProductId().equals(id)))
      throw new IllegalArgumentException(
          "Units cannot change after stock is received. Create a new product instead.");
    commit(
        existingId == null ? "Product created" : "Product updated",
        product.toString(),
        d -> {
          d.products.removeIf(x -> x.getId().equals(id));
          d.products.add(product);
        });
    return id;
  }

  public String receive(
      String donorId,
      String productId,
      BigDecimal quantity,
      LocalDate received,
      LocalDate expiry,
      String notes) {
    if (!state.donor(donorId).isActive())
      throw new IllegalArgumentException("Choose an active donor.");
    FoodProduct product = state.product(productId);
    product.getUnit().validate(quantity, false);
    if (received == null || expiry == null)
      throw new IllegalArgumentException("Receipt and expiry dates are required.");
    if (received.isAfter(today()))
      throw new IllegalArgumentException("Receipt date cannot be in the future.");
    if (expiry.isBefore(today()))
      throw new IllegalArgumentException("Expired donations cannot be received into usable stock.");
    InventoryBatch batch =
        new InventoryBatch(id(), donorId, productId, quantity, received, expiry, notes);
    commit(
        "Donation received",
        Validation.number(quantity)
            + " "
            + product.getUnit()
            + " "
            + product.getName()
            + " from "
            + state.donor(donorId).getName(),
        d -> d.batches.add(batch));
    return batch.getId();
  }

  public List<Allocation> preview(
      String beneficiaryId, List<PackageItem> request, LocalDate scheduled) {
    if (!state.beneficiary(beneficiaryId).isActive())
      throw new IllegalArgumentException("Choose an active beneficiary.");
    if (scheduled == null || scheduled.isBefore(today()))
      throw new IllegalArgumentException("Planned delivery must be today or later.");
    return strategy.allocate(state, request, scheduled);
  }

  public String prepare(
      String beneficiaryId, List<PackageItem> request, LocalDate scheduled, String notes) {
    List<Allocation> allocations = preview(beneficiaryId, request, scheduled);
    Distribution distribution =
        new Distribution(
            id(),
            beneficiaryId,
            today(),
            scheduled,
            null,
            DistributionStatus.PREPARED,
            request,
            allocations,
            notes);
    commit(
        "Distribution prepared",
        state.beneficiary(beneficiaryId).getName()
            + "; "
            + request.size()
            + " product types, planned "
            + scheduled,
        d -> d.distributions.add(distribution));
    return distribution.getId();
  }

  public void deliver(String id) {
    Distribution current = state.distribution(id);
    for (Allocation a : current.getAllocations())
      if (state.batch(a.getBatchId()).isExpired(today()))
        throw new IllegalArgumentException(
            "A reserved batch has expired. Cancel this distribution and prepare a replacement with"
                + " fresh stock.");
    Distribution delivered = current.transition(DistributionStatus.DELIVERED, today());
    commit(
        "Distribution delivered",
        state.beneficiary(current.getBeneficiaryId()).getName(),
        d -> {
          d.distributions.removeIf(x -> x.getId().equals(id));
          d.distributions.add(delivered);
        });
  }

  public void cancel(String id) {
    Distribution current = state.distribution(id);
    Distribution cancelled = current.transition(DistributionStatus.CANCELLED, today());
    commit(
        "Distribution cancelled",
        state.beneficiary(current.getBeneficiaryId()).getName() + "; reserved stock released",
        d -> {
          d.distributions.removeIf(x -> x.getId().equals(id));
          d.distributions.add(cancelled);
        });
  }

  public void writeOff(String batchId, BigDecimal quantity, String reason) {
    InventoryBatch batch = state.batch(batchId);
    FoodProduct product = state.product(batch.getProductId());
    product.getUnit().validate(quantity, false);
    if (quantity.compareTo(Stock.free(state, batch)) > 0)
      throw new IllegalArgumentException(
          "Write-off exceeds unreserved stock. Cancel any reservation first.");
    WriteOff record = new WriteOff(id(), batchId, quantity, today(), reason);
    commit(
        "Stock written off",
        Validation.number(quantity)
            + " "
            + product.getUnit()
            + " "
            + product.getName()
            + "; "
            + record.getReason(),
        d -> d.writeOffs.add(record));
  }

  public void installDemo() {
    if (!state.donors.isEmpty()
        || !state.products.isEmpty()
        || !state.batches.isEmpty()
        || !state.beneficiaries.isEmpty()
        || !state.distributions.isEmpty()) return;
    state = repository.save(DemoData.create(today(), state.getRevision()));
  }
}
