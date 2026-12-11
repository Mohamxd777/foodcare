
import java.util.ArrayList;

public class Donor {

    private String donorName;
    private Destination destination;

    private ArrayList<FoodItem> donations = new ArrayList<>();
    private ArrayList<MilkDonation> milkDonations = new ArrayList<>();

    private int ramadanMeals = 0;

    // Default Constructor
    public Donor() {
        donorName = "Guest";
        destination = new Destination();
    }

    // Parameterized Constructor
    public Donor(String donorName, Destination destination) {
        this.donorName = donorName;
        this.destination = destination;
    }

    // Getters
    public String getDonorName() {
        return donorName;
    }

    public Destination getDestination() {
        return destination;
    }

    public ArrayList<FoodItem> getDonations() {
        return donations;
    }

    public ArrayList<MilkDonation> getMilkDonations() {
        return milkDonations;
    }

    public int getRamadanMeals() {
        return ramadanMeals;
    }

    // Setters
    public void setDonorName(String donorName) {
        this.donorName = donorName;
    }

    public void setDestination(Destination destination) {
        this.destination = destination;
    }

    // Add Food Donation
    public void addDonation(FoodItem item) {
        donations.add(item);
    }

    // Add Milk Donation
    public void addMilkDonation(MilkDonation milk) {
        milkDonations.add(milk);
    }

    // Add Ramadan Donation
    public void addRamadanDonation(int meals) {
        ramadanMeals += meals;
    }

    // Calculate Food Meals
    public double calculateTotalMeals() {
        double total = 0;

        for (FoodItem item : donations) {
            total += item.calculateMeals();
        }

        return total;
    }

    // Calculate Milk Liters
    public double calculateTotalMilk() {
        double total = 0;

        for (MilkDonation milk : milkDonations) {
            total += milk.calculateLiters();
        }

        return total;
    }

    // Display Donations
    public void displayAllDonations() {
        System.out.println("Donor: " + donorName);
        System.out.println("Destination: " + destination);
        System.out.println("Total Food Meals: " + calculateTotalMeals());
        System.out.println("Total Milk: " + calculateTotalMilk());
        System.out.println("Ramadan Meals: " + ramadanMeals);
    }

    // Clear Donations
    public void clearAllDonations() {
        donations.clear();
        milkDonations.clear();
        ramadanMeals = 0;
    }
}
