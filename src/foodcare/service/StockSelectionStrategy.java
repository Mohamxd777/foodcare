package foodcare.service;

import foodcare.domain.*;
import java.time.LocalDate;
import java.util.List;

public interface StockSelectionStrategy {
  List<Allocation> allocate(BankState state, List<PackageItem> request, LocalDate deliveryDate);

  String getName();
}
