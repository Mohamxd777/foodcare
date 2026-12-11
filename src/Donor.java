
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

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
        setDonorName(donorName);
        setDestination(destination);
    }

    // Getters
    public String getDonorName() {
        return donorName;
    }

    public Destination getDestination() {
        return destination;
    }

    public List<FoodItem> getDonations() {
        return Collections.unmodifiableList(donations);
    }

    public List<MilkDonation> getMilkDonations() {
        return Collections.unmodifiableList(milkDonations);
    }

    public int getRamadanMeals() {
        return ramadanMeals;
    }

    // Setters
    public void setDonorName(String donorName) {
        if (donorName == null || donorName.trim().isEmpty() || donorName.contains("\n") || donorName.contains("\r"))
            throw new IllegalArgumentException("Enter a donor name on one line.");
        this.donorName = donorName.trim();
    }

    public void setDestination(Destination destination) {
        this.destination = Objects.requireNonNull(destination, "Destination is required.");
    }

    // Add Food Donation
    public void addDonation(FoodItem item) {
        donations.add(Objects.requireNonNull(item));
    }

    // Add Milk Donation
    public void addMilkDonation(MilkDonation milk) {
        milkDonations.add(Objects.requireNonNull(milk));
    }

    // Add Ramadan Donation
    public void addRamadanDonation(int meals) {
        if (meals < 0 || meals > Integer.MAX_VALUE - ramadanMeals)
            throw new IllegalArgumentException("Invalid Ramadan meal total.");
        ramadanMeals += meals;
    }

    public void updateFood(FoodItem oldItem, FoodItem replacement) {
        int index = donations.indexOf(oldItem);
        if (index < 0) throw new IllegalArgumentException("Donation no longer exists.");
        donations.set(index, Objects.requireNonNull(replacement));
    }
    public void updateMilk(MilkDonation oldItem, MilkDonation replacement) {
        int index = milkDonations.indexOf(oldItem);
        if (index < 0) throw new IllegalArgumentException("Donation no longer exists.");
        milkDonations.set(index, Objects.requireNonNull(replacement));
    }
    public void removeFood(FoodItem item) { donations.remove(item); }
    public void removeMilk(MilkDonation item) { milkDonations.remove(item); }
    public void setRamadanMeals(int meals) {
        if (meals < 0) throw new IllegalArgumentException("Meals cannot be negative.");
        ramadanMeals = meals;
    }
    public void replaceWith(Donor other) {
        if (other == this) return;
        setDonorName(other.getDonorName());
        setDestination(other.getDestination());
        donations.clear(); donations.addAll(other.getDonations());
        milkDonations.clear(); milkDonations.addAll(other.getMilkDonations());
        ramadanMeals = other.getRamadanMeals();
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
