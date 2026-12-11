
public abstract class FoodItem implements Donation {
    // Encapsulation
    private String name;
    private double quantity;


    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name == null || name.trim().isEmpty() || name.contains("\n") || name.contains("\r")) {
            throw new IllegalArgumentException("Invalid name");
        } else {
            this.name = name;
        }
    }

    public double getQuantity() {
        return quantity;
    }

    public void setQuantity(double quantity) {
        if (!Double.isFinite(quantity) || quantity <= 0) {
            throw new IllegalArgumentException("Invalid quantity");
        } else {
            this.quantity = quantity;
        }
    }
    public String getDisplayName() { return getName(); }
    public double getAmount() { return getQuantity(); }
    public String getUnit() { return "quantity units"; }
    public String getImpact() { return calculateMeals() + " estimated meals"; }
    public abstract String getCategory();
    // must test the validity
    // constructor
    public FoodItem(String name, double quantity) {
        setName(name);
        setQuantity(quantity);
    }
    // no args constructor
    public FoodItem() {
        this("Unnamed food", 1.0);
    }

    // Abstraction
    public abstract double calculateMeals();

    @Override
    public String toString() {
        return name + " - " + quantity +
                " - Meals: " + calculateMeals();
    }
}
