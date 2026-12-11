
public class MilkDonation implements Donation {
    public String getDisplayName() { return "Powdered milk"; }
    public String getCategory() { return "Milk"; }
    public double getAmount() { return getPowderQuantity(); }
    public String getUnit() { return "kg"; }
    public String getImpact() { return calculateLiters() + " liters"; }
    public String getStorageTip() { return "Keep sealed, dry and away from heat; follow the package instructions."; }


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
