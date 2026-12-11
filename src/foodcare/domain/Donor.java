package foodcare.domain;

public final class Donor extends Person {
  private final String organization;

  public Donor(String id, String name, String contact, String organization, boolean active) {
    super(id, name, contact, active);
    this.organization = Validation.optional(organization);
  }

  public String getOrganization() {
    return organization;
  }

  public String getRole() {
    return "Donor";
  }
}
