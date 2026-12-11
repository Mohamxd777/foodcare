package foodcare.service;

import foodcare.domain.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

/** FEFO: deterministic tie-breaks by receipt date, then batch ID. */
public final class FirstExpiryFirstOut implements StockSelectionStrategy {
  public String getName() {
    return "First expiry, first out";
  }

  public List<Allocation> allocate(BankState state, List<PackageItem> request, LocalDate date) {
    if (request.isEmpty()) throw new IllegalArgumentException("Add at least one package item.");
    List<Allocation> result = new ArrayList<>();
    Set<String> seen = new HashSet<>();
    for (PackageItem item : request) {
      FoodProduct product = state.product(item.getProductId());
      product.getUnit().validate(item.getQuantity(), false);
      if (!seen.add(item.getProductId()))
        throw new IllegalArgumentException("Combine duplicate product lines before reserving.");
      BigDecimal remaining = item.getQuantity();
      List<InventoryBatch> eligible = new ArrayList<>();
      for (InventoryBatch b : state.batches)
        if (b.getProductId().equals(item.getProductId())
            && !b.isExpired(date)
            && !b.getReceivedDate().isAfter(date)) eligible.add(b);
      eligible.sort(
          Comparator.comparing(InventoryBatch::getExpiry)
              .thenComparing(InventoryBatch::getReceivedDate)
              .thenComparing(InventoryBatch::getId));
      for (InventoryBatch b : eligible) {
        BigDecimal take = Stock.free(state, b).min(remaining);
        if (take.signum() > 0) {
          result.add(new Allocation(b.getId(), take));
          remaining = remaining.subtract(take);
        }
        if (remaining.signum() == 0) break;
      }
      if (remaining.signum() > 0)
        throw new IllegalArgumentException(
            "Not enough eligible "
                + product.getName()
                + " for "
                + date
                + ". Short by "
                + Validation.number(remaining)
                + " "
                + product.getUnit()
                + ".");
    }
    return Collections.unmodifiableList(result);
  }
}
