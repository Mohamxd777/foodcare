package foodcare.repository;

import foodcare.domain.BankState;
import java.nio.file.Path;

public interface FoodBankRepository {
  BankState load();

  BankState save(BankState expected);

  void backup(Path destination);

  String getLocation();
}
