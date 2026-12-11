import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/** Application operations, independent of Swing and storage implementation. */
public final class DonationService {
    private final Donor donor;
    private final DonationRepository repository;
    private boolean dirty;
    public DonationService(Donor donor, DonationRepository repository) {
        this.donor = Objects.requireNonNull(donor);
        this.repository = Objects.requireNonNull(repository);
    }
    public boolean hasUnsavedChanges() { return dirty; }
    public List<Donation> getDonations() {
        List<Donation> result = new ArrayList<>();
        result.addAll(donor.getDonations()); result.addAll(donor.getMilkDonations());
        if (donor.getRamadanMeals() > 0) result.add(new RamadanDonation(donor.getRamadanMeals()));
        return Collections.unmodifiableList(result);
    }
    public static FoodItem createFood(String category, String name, double quantity) {
        switch (category) {
            case "Grain": return new GrainFood(name, quantity);
            case "Fresh": return new FreshFood(name, quantity);
            case "Canned": return new CannedFood(name, quantity);
            default: throw new IllegalArgumentException("Choose a food category.");
        }
    }
    public void addFood(FoodItem item) { donor.addDonation(item); dirty = true; }
    public void addMilk(MilkDonation item) { donor.addMilkDonation(item); dirty = true; }
    public void addRamadan(int meals) {
        if (meals <= 0) throw new IllegalArgumentException("Meals must be positive.");
        donor.addRamadanDonation(meals); dirty = true;
    }
    public void update(Donation original, String name, double amount) {
        if (original instanceof FoodItem) {
            donor.updateFood((FoodItem) original, createFood(original.getCategory(), name, amount));
        } else if (original instanceof MilkDonation) {
            donor.updateMilk((MilkDonation) original, new MilkDonation(amount));
        } else if (original instanceof RamadanDonation) {
            if (!Double.isFinite(amount) || amount <= 0 || amount != Math.rint(amount) || amount > Integer.MAX_VALUE)
                throw new IllegalArgumentException("Enter a positive whole number of meals.");
            donor.setRamadanMeals((int) amount);
        } else throw new IllegalArgumentException("Unsupported donation.");
        dirty = true;
    }
    public void remove(Donation donation) {
        if (donation instanceof FoodItem) donor.removeFood((FoodItem) donation);
        else if (donation instanceof MilkDonation) donor.removeMilk((MilkDonation) donation);
        else if (donation instanceof RamadanDonation) donor.setRamadanMeals(0);
        else throw new IllegalArgumentException("Unsupported donation.");
        dirty = true;
    }
    public void updateProfile(String name, String destination) {
        Donor validated = new Donor(name, new Destination(destination));
        donor.setDonorName(validated.getDonorName()); donor.setDestination(validated.getDestination()); dirty = true;
    }
    public void save() throws IOException { repository.save(donor); dirty = false; }
    public void load() throws IOException { donor.replaceWith(repository.load()); dirty = false; }
    public String report() {
        StringBuilder text = new StringBuilder("FOODCARE DONATION REPORT\n");
        text.append("Donor: ").append(donor.getDonorName()).append("\nDestination: ").append(donor.getDestination()).append("\n\n");
        for (Donation item : getDonations()) {
            text.append(item.getCategory()).append(" | ").append(item.getDisplayName()).append(" | ")
                .append(item.getAmount()).append(" ").append(item.getUnit()).append(" | ").append(item.getImpact()).append("\n");
        }
        text.append("\nEstimated food meals: ").append(donor.calculateTotalMeals());
        text.append("\nPrepared milk liters: ").append(donor.calculateTotalMilk());
        text.append("\nRamadan meals (separate): ").append(donor.getRamadanMeals());
        return text.append("\n\nConversion rates are educational estimates; food quantity units are unspecified.\n").toString();
    }
}
