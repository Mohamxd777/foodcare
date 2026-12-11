import java.io.IOException;
import java.nio.file.*;
import javax.swing.*;
import java.awt.*;

public class FoodCareTests {
    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
    private static final class MemoryRepository implements DonationRepository {
        Donor saved;
        boolean fail;
        public void save(Donor donor) throws IOException {
            if (fail) throw new IOException("Simulated write failure");
            saved = new Donor(); saved.replaceWith(donor);
        }
        public Donor load() throws IOException {
            if (fail || saved == null) throw new IOException("Simulated load failure");
            return saved;
        }
    }
    private static <T> T find(Container parent, Class<T> type) {
        for (Component child : parent.getComponents()) {
            if (type.isInstance(child)) return type.cast(child);
            if (child instanceof Container) {
                T found = find((Container) child, type);
                if (found != null) return found;
            }
        }
        return null;
    }
    public static void main(String[] args) throws Exception {
        Donor donor = new Donor("Test", new Destination("Orphanage"));
        MemoryRepository memory = new MemoryRepository();
        DonationService service = new DonationService(donor, memory);
        FoodItem rice = new GrainFood("Rice, brown", 2);
        service.addFood(rice); service.addMilk(new MilkDonation(3)); service.addRamadan(12);
        check(donor.calculateTotalMeals() == 8 && donor.calculateTotalMilk() == 6, "Impact totals");
        check(service.hasUnsavedChanges() && service.getDonations().size() == 3, "Added records");
        try { donor.getDonations().clear(); throw new AssertionError("Mutable collection"); }
        catch (UnsupportedOperationException expected) {}
        try { service.update(rice,"Rice",-1); throw new AssertionError("Invalid edit accepted"); }
        catch (IllegalArgumentException expected) {}
        check(donor.getDonations().get(0) == rice, "Invalid edit changed record");
        service.update(rice,"Rice, white",4);
        check(donor.calculateTotalMeals() == 16, "Edit did not update totals");
        service.save(); check(!service.hasUnsavedChanges(), "Saved flag");
        service.updateProfile("New Donor","Community Kitchen");
        memory.fail = true;
        try {service.save();throw new AssertionError("Failed save hidden");} catch(IOException expected){}
        check(service.hasUnsavedChanges(), "Failed save cleared dirty flag");
        try {service.load();throw new AssertionError("Failed load hidden");} catch(IOException expected){}
        check(donor.getDonorName().equals("New Donor"), "Failed load changed profile");
        memory.fail = false; service.load();
        check(donor.getDonorName().equals("Test") && !service.hasUnsavedChanges(), "Load state");
        SwingUtilities.invokeAndWait(() -> {
            DonationManagerPanel panel = new DonationManagerPanel(service, () -> {});
            JTable table = find(panel,JTable.class);
            JTextField search = find(panel,JTextField.class);
            JComboBox<?> categories = find(panel,JComboBox.class);
            check(table.getRowCount() == 3,"Initial table");
            search.setText("WHITE"); check(table.getRowCount() == 1,"Case-insensitive search");
            check(table.getValueAt(0,1).equals("Rice, white"),"Wrong search result");
            categories.setSelectedItem("Milk"); check(table.getRowCount() == 0,"Combined filters");
            search.setText(""); check(table.getRowCount() == 1,"Category filter");
            check(table.getValueAt(0,0).equals("Milk"),"Filtered row mapping");
            service.addMilk(new MilkDonation(1)); panel.refresh();
            check(table.getRowCount() == 2,"Refresh loses filter or record");
            table.getRowSorter().toggleSortOrder(2);
            check(((Double)table.getValueAt(0,2)) == 1.0,"Numeric quantity sorting");
        });
        Donation ramadan = service.getDonations().stream().filter(x -> x instanceof RamadanDonation).findFirst().get();
        try {service.update(ramadan,"",2.5);throw new AssertionError("Fractional meals accepted");}catch(IllegalArgumentException expected){}
        service.update(ramadan,"",17); check(donor.getRamadanMeals() == 17,"Ramadan edit");
        service.remove(ramadan); check(donor.getRamadanMeals() == 0,"Ramadan delete");
        service.remove(donor.getDonations().get(0)); check(donor.calculateTotalMeals() == 0,"Food delete");
        check(service.report().contains("Prepared milk liters:"),"Report totals");

        Path dir = Files.createTempDirectory("foodcare-tests-");
        Path file = dir.resolve("donations.txt");
        DonationRepository disk = new FileDonationRepository(file);
        try {
            Donor roundTrip = new Donor("Donor",new Destination());
            roundTrip.addDonation(new CannedFood("Beans, red",2)); roundTrip.addMilkDonation(new MilkDonation(3)); roundTrip.addRamadanDonation(12);
            disk.save(roundTrip); Donor loaded = disk.load();
            check(loaded.getDonations().get(0).getName().equals("Beans, red") && loaded.calculateTotalMilk() == 6 && loaded.getRamadanMeals() == 12,"Disk round trip");
            DonationService diskService = new DonationService(loaded,disk);
            Files.write(file,"Other\nHospital\n1\nGrain,Rice,1\n1\nbad\n0\n".getBytes("UTF-8"));
            try {diskService.load();throw new AssertionError("Corrupt file accepted");}catch(IOException expected){}
            check(loaded.getDonorName().equals("Donor") && loaded.calculateTotalMeals() == 4,"Corrupt load changed current state");
            Files.write(file,"Truncated\n".getBytes("UTF-8"));
            try {disk.load();throw new AssertionError("Truncated file accepted");}catch(IOException expected){}
            Files.delete(file);
            try {disk.load();throw new AssertionError("Missing file accepted");}catch(IOException expected){}
            Files.createDirectory(file);
            try {disk.save(roundTrip);throw new AssertionError("Write failure hidden");}catch(IOException expected){}
            Files.delete(file);
        } finally {
            Files.deleteIfExists(file); Files.deleteIfExists(dir);
        }
        System.out.println("PASS: CRUD, validation, profile, dirty state, repository failures, search/filter/sort, reports and disk persistence");
    }
}
