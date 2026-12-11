package foodcare.domain;

import java.math.BigDecimal;

public final class PackageItem {
  private final String productId;
  private final BigDecimal quantity;

  public PackageItem(String productId, BigDecimal quantity) {
    this.productId = Validation.text(productId, "Product");
    this.quantity = Validation.quantity(quantity, false);
  }

  public String getProductId() {
    return productId;
  }

  public BigDecimal getQuantity() {
    return quantity;
  }
}
