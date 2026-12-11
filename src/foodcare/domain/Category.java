package foodcare.domain;

public enum Category {
  GRAINS("Grains"),
  CANNED("Canned food"),
  FRESH("Fresh produce"),
  DAIRY("Dairy"),
  OTHER("Other");
  private final String label;

  Category(String label) {
    this.label = label;
  }

  public String toString() {
    return label;
  }
}
