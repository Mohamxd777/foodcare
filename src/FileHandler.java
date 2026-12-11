import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;

public class FileHandler {
    private static final Path FILE = Paths.get("donations.txt");

    public static void saveDonations(Donor donor) throws IOException {
        Path temporary = Files.createTempFile(FILE.toAbsolutePath().getParent(), "donations-", ".tmp");
        try {
            try (BufferedWriter writer = Files.newBufferedWriter(temporary, StandardCharsets.UTF_8)) {
                line(writer, donor.getDonorName());
                line(writer, donor.getDestination().getDestinationName());
                line(writer, donor.getDonations().size());
                for (FoodItem item : donor.getDonations()) {
                    String type = item instanceof GrainFood ? "Grain" : item instanceof FreshFood ? "Fresh" : "Canned";
                    line(writer, type + "," + item.getName() + "," + item.getQuantity());
                }
                line(writer, donor.getMilkDonations().size());
                for (MilkDonation milk : donor.getMilkDonations()) line(writer, milk.getPowderQuantity());
                line(writer, donor.getRamadanMeals());
            }
            try {
                Files.move(temporary, FILE.toAbsolutePath(), StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(temporary, FILE.toAbsolutePath(), StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(temporary);
        }
    }

    private static void line(BufferedWriter writer, Object value) throws IOException {
        String text = String.valueOf(value);
        if (text.contains("\n") || text.contains("\r")) throw new IOException("Names must not contain line breaks.");
        writer.write(text);
        writer.newLine();
    }

    public static void loadDonations(Donor donor) throws IOException {
        if (!Files.exists(FILE)) throw new IOException("No saved donations found. Save donations first.");
        Donor loaded;
        try (BufferedReader reader = Files.newBufferedReader(FILE, StandardCharsets.UTF_8)) {
            loaded = new Donor(read(reader), new Destination(read(reader)));
            int foodCount = count(reader);
            for (int i = 0; i < foodCount; i++) {
                String record = read(reader);
                // The type and quantity delimit the name, which may itself contain commas.
                int first = record.indexOf(',');
                int last = record.lastIndexOf(',');
                if (first < 0 || last <= first) throw new IllegalArgumentException("Incomplete food record");
                String type = record.substring(0, first);
                String name = record.substring(first + 1, last);
                double quantity = Double.parseDouble(record.substring(last + 1));
                FoodItem item;
                switch (type) {
                    case "Grain": item = new GrainFood(name, quantity); break;
                    case "Fresh": item = new FreshFood(name, quantity); break;
                    case "Canned": item = new CannedFood(name, quantity); break;
                    default: throw new IllegalArgumentException("Unknown food type");
                }
                loaded.addDonation(item);
            }
            int milkCount = count(reader);
            for (int i = 0; i < milkCount; i++) loaded.addMilkDonation(new MilkDonation(Double.parseDouble(read(reader))));
            loaded.addRamadanDonation(count(reader));
            if (reader.readLine() != null) throw new IllegalArgumentException("Unexpected extra records");
        } catch (IllegalArgumentException e) {
            throw new IOException("Invalid donations file: " + e.getMessage(), e);
        }
        // Commit only after the complete file has been validated.
        donor.setDonorName(loaded.getDonorName());
        donor.setDestination(loaded.getDestination());
        donor.clearAllDonations();
        donor.getDonations().addAll(loaded.getDonations());
        donor.getMilkDonations().addAll(loaded.getMilkDonations());
        donor.addRamadanDonation(loaded.getRamadanMeals());
    }

    private static String read(BufferedReader reader) throws IOException {
        String value = reader.readLine();
        if (value == null) throw new IOException("Incomplete donations file. Current donations were kept.");
        return value;
    }

    private static int count(BufferedReader reader) throws IOException {
        int value = Integer.parseInt(read(reader));
        if (value < 0) throw new IllegalArgumentException("Counts cannot be negative");
        return value;
    }
}
