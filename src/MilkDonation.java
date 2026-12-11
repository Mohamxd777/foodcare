
public class MilkDonation {

    private double powderQuantity;

    // Constructor that validates the powder quantity using the setter.
    // If the quantity is invalid, an IllegalArgumentException is thrown.
    public MilkDonation(double powderQuantity) {
        setPowderQuantity(powderQuantity);
    }

    public double getPowderQuantity() {
        return powderQuantity;
    }

    public void setPowderQuantity(double powderQuantity) {
        if (!Double.isFinite(powderQuantity) || powderQuantity <= 0) {
            throw new IllegalArgumentException("Invalid quantity");
        } else {
            this.powderQuantity = powderQuantity;
        }
    }

    public double calculateLiters() {
        return powderQuantity * 2;
    }
}
