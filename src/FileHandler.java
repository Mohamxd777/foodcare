import java.io.IOException;
import java.nio.file.Paths;
/** Backward-compatible facade for the original project's API. */
public final class FileHandler {
    private static final DonationRepository REPOSITORY = new FileDonationRepository(Paths.get("donations.txt"));
    private FileHandler() {}
    public static void saveDonations(Donor donor) throws IOException { REPOSITORY.save(donor); }
    public static void loadDonations(Donor donor) throws IOException { donor.replaceWith(REPOSITORY.load()); }
}
