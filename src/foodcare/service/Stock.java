package foodcare.service;

import foodcare.domain.*;
import java.math.BigDecimal;
import java.time.LocalDate;

public final class Stock {
  private Stock() {}

  public static BigDecimal allocated(BankState s, String batchId, DistributionStatus status) {
    BigDecimal total = BigDecimal.ZERO;
    for (Distribution d : s.distributions)
      if (d.getStatus() == status)
        for (Allocation a : d.getAllocations())
          if (a.getBatchId().equals(batchId)) total = total.add(a.getQuantity());
    return total;
  }

  public static BigDecimal writtenOff(BankState s, String batchId) {
    BigDecimal total = BigDecimal.ZERO;
    for (WriteOff w : s.writeOffs)
      if (w.getBatchId().equals(batchId)) total = total.add(w.getQuantity());
    return total;
  }

  public static BigDecimal free(BankState s, InventoryBatch batch) {
    return batch
        .getReceived()
        .subtract(writtenOff(s, batch.getId()))
        .subtract(allocated(s, batch.getId(), DistributionStatus.PREPARED))
        .subtract(allocated(s, batch.getId(), DistributionStatus.DELIVERED));
  }

  public static BigDecimal available(BankState s, String productId, LocalDate date) {
    BigDecimal total = BigDecimal.ZERO;
    for (InventoryBatch b : s.batches)
      if (b.getProductId().equals(productId)
          && !b.isExpired(date)
          && !b.getReceivedDate().isAfter(date)) total = total.add(free(s, b));
    return total;
  }

  public static String status(BankState s, InventoryBatch b, LocalDate date) {
    if (free(s, b).signum() == 0
        && allocated(s, b.getId(), DistributionStatus.PREPARED).signum() == 0)
      return "Used / written off";
    if (b.isExpired(date)) return "Expired";
    if (free(s, b).signum() == 0)
      return allocated(s, b.getId(), DistributionStatus.PREPARED).signum() > 0
          ? "Reserved"
          : "Used";
    return b.getExpiry().isAfter(date.plusDays(7)) ? "Usable" : "Expiring soon";
  }
}
