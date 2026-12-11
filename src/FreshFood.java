public class FreshFood extends FoodItem implements Donatable {

    public FreshFood(String name, double quantity) {
        super(name, quantity);
    }

    public FreshFood() {
        super();
    }

    @Override
    public double calculateMeals() {
        return getQuantity() * 3;
    }

    public String getCategory() { return "Fresh"; }

    // interface
    @Override
    public String getStorageTip() {
        return "Keep refrigerated.";
    }
}