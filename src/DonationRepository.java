import java.io.IOException;
/** Persistence can be replaced without changing the service or UI. */
public interface DonationRepository {
    void save(Donor donor) throws IOException;
    Donor load() throws IOException;
}
