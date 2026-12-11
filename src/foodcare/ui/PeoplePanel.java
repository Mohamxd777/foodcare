package foodcare.ui;

import foodcare.domain.*;
import foodcare.service.*;
import java.awt.*;
import java.util.*;
import java.util.List;
import javax.swing.*;

@SuppressWarnings("serial") // Swing views are not serialized; domain records live in SQLite.
public final class PeoplePanel extends JPanel implements Refreshable {
  private final FoodCareFrame app;
  private final boolean donors;
  private final DataTable<Person> table;
  private final JTextField name = UI.field(),
      contact = UI.field(),
      organization = UI.field(),
      size = UI.field(),
      area = UI.field();
  private final JCheckBox active = new JCheckBox("Active profile", true);
  private final JLabel editorTitle = UI.label("New profile", 18, true);
  private final JTextArea history = UI.text("Select a profile to view its history.");
  private String editingId;

  public PeoplePanel(FoodCareFrame app, boolean donors) {
    super(new BorderLayout(16, 0));
    this.app = app;
    this.donors = donors;
    setOpaque(false);
    table =
        new DataTable<>(
            donors
                ? new String[] {"Donor", "Organization", "Contact", "Status"}
                : new String[] {"Beneficiary", "Household", "Area", "Status"},
            p ->
                donors
                    ? new Object[] {
                      p.getName(),
                      ((Donor) p).getOrganization(),
                      p.getContact(),
                      p.isActive() ? "Active" : "Archived"
                    }
                    : new Object[] {
                      p.getName(),
                      ((Beneficiary) p).getHouseholdSize(),
                      ((Beneficiary) p).getArea(),
                      p.isActive() ? "Active" : "Archived"
                    });
    JPanel list = UI.card();
    list.add(table, BorderLayout.CENTER);
    JButton add = UI.button(donors ? "+ New donor" : "+ New beneficiary", true);
    add.addActionListener(e -> clear());
    list.add(
        UI.row(add, UI.muted("Archive profiles to preserve their history.")), BorderLayout.SOUTH);
    add(list, BorderLayout.CENTER);
    JPanel editor = UI.card();
    editor.setPreferredSize(new Dimension(330, 500));
    JPanel fields = UI.column();
    fields.add(editorTitle);
    fields.add(Box.createVerticalStrut(18));
    fields.add(UI.formField("Name", name));
    fields.add(UI.formField("Contact (optional)", contact));
    if (donors) fields.add(UI.formField("Organization (optional)", organization));
    else {
      size.setText("1");
      fields.add(UI.formField("Household / people served", size));
      fields.add(UI.formField("Area / delivery destination", area));
    }
    active.setOpaque(false);
    fields.add(active);
    fields.add(Box.createVerticalStrut(14));
    JButton save = UI.button("Save profile", true);
    save.addActionListener(
        e ->
            app.perform(
                () -> {
                  if (donors)
                    app.service.saveDonor(
                        editingId,
                        name.getText(),
                        contact.getText(),
                        organization.getText(),
                        active.isSelected());
                  else {
                    int people;
                    try {
                      people = Integer.parseInt(size.getText().trim());
                    } catch (NumberFormatException ex) {
                      throw new IllegalArgumentException("Household size must be a whole number.");
                    }
                    app.service.saveBeneficiary(
                        editingId,
                        name.getText(),
                        contact.getText(),
                        people,
                        area.getText(),
                        active.isSelected());
                  }
                  clear();
                },
                "Profile saved."));
    fields.add(UI.row(save));
    fields.add(Box.createVerticalStrut(22));
    fields.add(UI.label(donors ? "Donation history" : "Distribution history", 15, true));
    fields.add(Box.createVerticalStrut(8));
    history.setRows(10);
    fields.add(history);
    editor.add(UI.scroll(fields), BorderLayout.CENTER);
    add(editor, BorderLayout.EAST);
    table.onSelection(
        p -> {
          if (p != null) select(p);
        });
  }

  private void clear() {
    editingId = null;
    name.setText("");
    contact.setText("");
    organization.setText("");
    size.setText("1");
    area.setText("");
    active.setSelected(true);
    editorTitle.setText(donors ? "New donor" : "New beneficiary");
    history.setText("Save the profile to start its history.");
    table.table.clearSelection();
  }

  private void select(Person p) {
    editingId = p.getId();
    name.setText(p.getName());
    contact.setText(p.getContact());
    active.setSelected(p.isActive());
    editorTitle.setText("Edit " + p.getRole().toLowerCase());
    if (donors) organization.setText(((Donor) p).getOrganization());
    else {
      size.setText(String.valueOf(((Beneficiary) p).getHouseholdSize()));
      area.setText(((Beneficiary) p).getArea());
    }
    BankState s = app.service.state();
    StringBuilder text = new StringBuilder();
    if (donors) {
      for (InventoryBatch b : s.batches)
        if (b.getDonorId().equals(p.getId())) {
          FoodProduct product = s.product(b.getProductId());
          text.append(b.getReceivedDate())
              .append("  ")
              .append(product.getName())
              .append("\n")
              .append(Validation.number(b.getReceived()))
              .append(" ")
              .append(product.getUnit())
              .append(" • expires ")
              .append(b.getExpiry())
              .append("\n\n");
        }
    } else
      for (Distribution d : s.distributions)
        if (d.getBeneficiaryId().equals(p.getId()))
          text.append(d.getScheduled())
              .append("  ")
              .append(d.getStatus())
              .append("\n")
              .append(d.getItems().size())
              .append(" product types • ")
              .append(UI.shortId(d.getId()))
              .append("\n\n");
    history.setText(text.length() == 0 ? "No records yet." : text.toString());
  }

  public void refresh() {
    List<Person> people = new ArrayList<>();
    if (donors) people.addAll(app.service.state().donors);
    else people.addAll(app.service.state().beneficiaries);
    people.sort(Comparator.comparing(Person::getName, String.CASE_INSENSITIVE_ORDER));
    table.rows(people);
  }
}
