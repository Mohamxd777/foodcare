
public abstract class FoodItem {
    // Encapsulation
    private String name;
    private double quantity;


    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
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
    // must test the validity
    // constructor
    public FoodItem(String name, double quantity) {
        setName(name);
        setQuantity(quantity);
    }
    // no args constructor
    public FoodItem() {
        this.name = "";
        this.quantity = 0.0;
    }

    // Abstraction
    public abstract double calculateMeals();

    @Override
    public String toString() {
        return name + " - " + quantity +
                " - Meals: " + calculateMeals();
    }
}
