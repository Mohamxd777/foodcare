
public class GrainFood extends FoodItem implements Donatable {

    public GrainFood(String name, double quantity) {
        super(name, quantity);
    }

    public GrainFood() {
        super();
    }

    @Override
    public double calculateMeals() {
        return getQuantity() * 4;
    }

    public String getCategory() { return "Grain"; }

    // interface

    @Override
    public String getStorageTip() {
        return "Keep in a sealed container.";
    }
}
