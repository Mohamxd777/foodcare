package foodcare.domain;

public final class Beneficiary extends Person {
  private final int householdSize;
  private final String area;

  public Beneficiary(
      String id, String name, String contact, int householdSize, String area, boolean active) {
    super(id, name, contact, active);
    if (householdSize < 1 || householdSize > 10000)
      throw new IllegalArgumentException("Household size must be between 1 and 10,000.");
    this.householdSize = householdSize;
    this.area = Validation.text(area, "Area / destination");
  }

  public int getHouseholdSize() {
    return householdSize;
  }

  public String getArea() {
    return area;
  }

  public String getRole() {
    return "Beneficiary";
  }
}
