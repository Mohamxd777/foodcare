/** Read-only view of the donor's accumulated Ramadan meals. */
public final class RamadanDonation implements Donation {
    private final int meals;
    public RamadanDonation(int meals) {
        if (meals <= 0) throw new IllegalArgumentException("Meals must be positive.");
        this.meals = meals;
    }
    public String getDisplayName() { return "Ramadan meal total"; }
    public String getCategory() { return "Ramadan"; }
    public double getAmount() { return meals; }
    public String getUnit() { return "meals"; }
    public String getImpact() {
        RamadanBox box = new RamadanBox();
        return box.calculateBoxes(meals) + " boxes + " + box.calculateRemainingMeals(meals) + " meals";
    }
    public String getStorageTip() { return "Use suitable food-safe packaging and follow storage guidance for each food."; }
}
