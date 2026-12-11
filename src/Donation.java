/** Shared contract used by tables and reports through polymorphism. */
public interface Donation extends Donatable {
    String getDisplayName();
    String getCategory();
    double getAmount();
    String getUnit();
    String getImpact();
}
