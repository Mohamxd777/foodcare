import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.util.Locale;

public final class DonationManagerPanel extends JPanel {
    private final DonationService service;
    private final Runnable changed;
    private final DonationTableModel model = new DonationTableModel();
    private final JTable table = new JTable(model);
    private final TableRowSorter<DonationTableModel> sorter = new TableRowSorter<>(model);
    private final JTextField search = new JTextField(20);
    private final JComboBox<String> category = new JComboBox<>(new String[]{"All categories", "Grain", "Fresh", "Canned", "Milk", "Ramadan"});
    private final JLabel count = new JLabel();
    private final JTextArea tip = new JTextArea("Select a donation to see storage advice.");

    public DonationManagerPanel(DonationService service, Runnable changed) {
        super(new BorderLayout(12, 16));
        this.service = service; this.changed = changed;
        setBackground(new Color(244,248,246)); setBorder(new EmptyBorder(25,25,25,25));
        JPanel top = new JPanel(new BorderLayout(10,12)); top.setOpaque(false);
        JLabel title = new JLabel("Donation Manager"); title.setFont(new Font("Arial",Font.BOLD,26));
        top.add(title,BorderLayout.NORTH);
        JPanel filters = new JPanel(new FlowLayout(FlowLayout.LEFT)); filters.setOpaque(false);
        filters.add(new JLabel("Search:")); filters.add(search); filters.add(category); filters.add(count);
        top.add(filters,BorderLayout.CENTER); add(top,BorderLayout.NORTH);
        table.setRowHeight(30); table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowSorter(sorter); table.setFillsViewportHeight(true);
        add(new JScrollPane(table),BorderLayout.CENTER);
        JPanel bottom = new JPanel(new BorderLayout(10,10)); bottom.setOpaque(false);
        tip.setEditable(false); tip.setLineWrap(true); tip.setWrapStyleWord(true); tip.setRows(3);
        tip.setBackground(getBackground()); tip.setBorder(new EmptyBorder(8,0,8,0));
        bottom.add(tip,BorderLayout.CENTER);
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT)); actions.setOpaque(false);
        JButton edit = new JButton("Edit Selected"); edit.addActionListener(e -> editSelected());
        JButton delete = new JButton("Delete Selected"); delete.addActionListener(e -> deleteSelected());
        JButton reset = new JButton("Clear Filters"); reset.addActionListener(e -> {search.setText("");category.setSelectedIndex(0);});
        actions.add(edit); actions.add(delete); actions.add(reset);
        bottom.add(actions,BorderLayout.SOUTH); add(bottom,BorderLayout.SOUTH);
        search.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { filter(); }
            public void removeUpdate(DocumentEvent e) { filter(); }
            public void changedUpdate(DocumentEvent e) { filter(); }
        });
        category.addActionListener(e -> filter());
        table.getSelectionModel().addListSelectionListener(e -> {
            Donation item = selected();
            tip.setText(item == null ? "Select a donation to see storage advice." : item.getStorageTip());
        });
        refresh();
    }
    public void refresh() { model.setDonations(service.getDonations()); filter(); }
    private void filter() {
        final String query = search.getText().trim().toLowerCase(Locale.ROOT);
        final String selected = (String) category.getSelectedItem();
        sorter.setRowFilter(new RowFilter<DonationTableModel,Integer>() {
            public boolean include(Entry<? extends DonationTableModel,? extends Integer> entry) {
                Donation donation = model.getDonation(entry.getIdentifier());
                return ("All categories".equals(selected) || donation.getCategory().equals(selected))
                    && (donation.getDisplayName() + " " + donation.getCategory()).toLowerCase(Locale.ROOT).contains(query);
            }
        });
        count.setText(table.getRowCount() + " / " + model.getRowCount());
    }
    private Donation selected() {
        int row = table.getSelectedRow();
        return row < 0 ? null : model.getDonation(table.convertRowIndexToModel(row));
    }
    private void editSelected() {
        Donation item = selected();
        if (item == null) { JOptionPane.showMessageDialog(this,"Select a donation first."); return; }
        JTextField name = new JTextField(item.getDisplayName()); name.setEditable(item instanceof FoodItem);
        JTextField amount = new JTextField(String.valueOf(item.getAmount()));
        JPanel form = new JPanel(new GridLayout(0,2,10,10));
        form.add(new JLabel("Name")); form.add(name);
        form.add(new JLabel("Quantity (" + item.getUnit() + ")")); form.add(amount);
        if (JOptionPane.showConfirmDialog(this,form,"Edit " + item.getCategory(),JOptionPane.OK_CANCEL_OPTION,JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) return;
        try { service.update(item,name.getText(),Double.parseDouble(amount.getText())); changed.run(); }
        catch (IllegalArgumentException ex) { JOptionPane.showMessageDialog(this,ex.getMessage(),"Invalid donation",JOptionPane.ERROR_MESSAGE); }
    }
    private void deleteSelected() {
        Donation item = selected();
        if (item == null) { JOptionPane.showMessageDialog(this,"Select a donation first."); return; }
        String prompt = item instanceof RamadanDonation ? "Remove the entire Ramadan meal total?" : "Delete " + item.getDisplayName() + "?";
        if (JOptionPane.showConfirmDialog(this,prompt,"Delete donation",JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            service.remove(item); changed.run();
        }
    }
}
