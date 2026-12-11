
public class RamadanBox {
    //encapsulation
    // Number of meals included in each Ramadan box.
    private int mealsPerBox = 5;


    public RamadanBox() {
    }


    public int calculateBoxes(int totalMeals) {
        if (totalMeals <= 0) {
            throw new IllegalArgumentException("Invalid meals quantity");
        }

        return totalMeals / mealsPerBox;
    }

    // Calculates the remaining meals after making the boxes.
    public int calculateRemainingMeals(int totalMeals) {
        if (totalMeals <= 0) {
            throw new IllegalArgumentException("Invalid meals quantity");
        }

        return totalMeals % mealsPerBox;
    }
}
