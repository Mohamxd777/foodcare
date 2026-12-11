public class CannedFood extends FoodItem implements Donatable {

    public CannedFood(String name, double quantity) {
        super(name, quantity);
    }

    public CannedFood() {
        super();
    }

    @Override
    public double calculateMeals() {
        return getQuantity() * 2;
    }

    public String getCategory() { return "Canned"; }

    // interface
    @Override
    public String getStorageTip() {
        return "Store in a cool, dry place.";
    }
}