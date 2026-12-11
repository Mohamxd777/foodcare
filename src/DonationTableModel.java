import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;
import java.util.List;

/** Adapts polymorphic domain objects to Swing's table API. */
public final class DonationTableModel extends AbstractTableModel {
    private List<Donation> rows = new ArrayList<>();
    private final String[] columns = {"Category", "Name", "Quantity", "Unit", "Impact"};
    public void setDonations(List<Donation> donations) {
        rows = new ArrayList<>(donations); fireTableDataChanged();
    }
    public Donation getDonation(int row) { return rows.get(row); }
    public int getRowCount() { return rows.size(); }
    public int getColumnCount() { return columns.length; }
    public String getColumnName(int column) { return columns[column]; }
    public Class<?> getColumnClass(int column) { return column == 2 ? Double.class : String.class; }
    public Object getValueAt(int row, int column) {
        Donation donation = rows.get(row);
        switch (column) {
            case 0: return donation.getCategory();
            case 1: return donation.getDisplayName();
            case 2: return donation.getAmount();
            case 3: return donation.getUnit();
            default: return donation.getImpact();
        }
    }
}
