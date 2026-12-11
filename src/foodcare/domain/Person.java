package foodcare.domain;

/** Common identity and contact behavior; concrete people define their role. */
public abstract class Person {
  private final String id, name, contact;
  private final boolean active;

  protected Person(String id, String name, String contact, boolean active) {
    this.id = Validation.text(id, "ID");
    this.name = Validation.text(name, "Name");
    this.contact = Validation.optional(contact);
    this.active = active;
  }

  public final String getId() {
    return id;
  }

  public final String getName() {
    return name;
  }

  public final String getContact() {
    return contact;
  }

  public final boolean isActive() {
    return active;
  }

  public abstract String getRole();

  public final String toString() {
    return name + (active ? "" : " [archived]");
  }
}
