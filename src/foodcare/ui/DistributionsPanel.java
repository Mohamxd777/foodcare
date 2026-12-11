package foodcare.ui;

import foodcare.domain.*;
import foodcare.service.*;
import java.awt.*;
import java.math.BigDecimal;
import java.util.*;
import java.util.List;
import javax.swing.*;

@SuppressWarnings("serial") // Swing views are not serialized; domain records live in SQLite.
public final class DistributionsPanel extends JPanel implements Refreshable {
  private final FoodCareFrame app;
  private final JTabbedPane tabs = new JTabbedPane();
  private final DataTable<Distribution> history;
  private final DataTable<PackageItem> items;
  private final List<PackageItem> draft = new ArrayList<>();
  private final JComboBox<Beneficiary> beneficiary = new JComboBox<>();
  private final JComboBox<FoodProduct> product = new JComboBox<>();
  private final JComboBox<String> status =
      new JComboBox<>(new String[] {"All statuses", "PREPARED", "DELIVERED", "CANCELLED"});
  private final JTextField quantity = UI.field(), planned = UI.field(), notes = UI.field();
  private final JLabel available = UI.muted("");
  private final JTextArea preview =
      UI.text(
          "Preview the allocation before preparing. No stock is reserved until you click Reserve &"
              + " prepare.");
  private final JTextArea detail =
      UI.text("Select a distribution to inspect its allocated batches.");
  private final JButton deliver = UI.button("Mark delivered", true),
      cancel = UI.button("Cancel & release stock", false);

  public DistributionsPanel(FoodCareFrame app) {
    super(new BorderLayout());
    this.app = app;
    setOpaque(false);
    history =
        new DataTable<>(
            new String[] {"Reference", "Beneficiary", "Planned", "Status", "Products"},
            d ->
                new Object[] {
                  UI.shortId(d.getId()),
                  app.service.state().beneficiary(d.getBeneficiaryId()).getName(),
                  d.getScheduled(),
                  d.getStatus().toString(),
                  d.getItems().size()
                });
    JPanel list = UI.card();
    list.add(UI.row(UI.muted("Status"), status), BorderLayout.NORTH);
    list.add(history, BorderLayout.CENTER);
    JPanel right = UI.card();
    right.setPreferredSize(new Dimension(345, 500));
    detail.setRows(16);
    right.add(UI.scroll(detail), BorderLayout.CENTER);
    JPanel actions = UI.column();
    actions.add(UI.row(deliver));
    actions.add(Box.createVerticalStrut(10));
    actions.add(UI.row(cancel));
    right.add(actions, BorderLayout.SOUTH);
    JPanel layout = new JPanel(new BorderLayout(16, 0));
    layout.setOpaque(false);
    layout.add(list);
    layout.add(right, BorderLayout.EAST);
    tabs.addTab("Distribution history", layout);
    status.addActionListener(e -> filter());
    history.onSelection(
        d -> {
          deliver.setEnabled(d != null && d.getStatus() == DistributionStatus.PREPARED);
          cancel.setEnabled(deliver.isEnabled());
          if (d != null) detail.setText(description(d));
        });
    deliver.setEnabled(false);
    cancel.setEnabled(false);
    deliver.addActionListener(
        e -> {
          Distribution d = history.selected();
          if (d == null) return;
          if (JOptionPane.showConfirmDialog(
                  this,
                  "Confirm delivery to "
                      + app.service.state().beneficiary(d.getBeneficiaryId()).getName()
                      + "?",
                  "Complete distribution",
                  JOptionPane.YES_NO_OPTION)
              == JOptionPane.YES_OPTION)
            app.perform(
                () -> app.service.deliver(d.getId()),
                "Delivery recorded. Reserved stock is now used.");
        });
    cancel.addActionListener(
        e -> {
          Distribution d = history.selected();
          if (d == null) return;
          if (JOptionPane.showConfirmDialog(
                  this,
                  "Cancel this distribution and release its reserved stock?",
                  "Cancel distribution",
                  JOptionPane.YES_NO_OPTION)
              == JOptionPane.YES_OPTION)
            app.perform(
                () -> app.service.cancel(d.getId()), "Distribution cancelled; stock released.");
        });
    items =
        new DataTable<>(
            new String[] {"Product", "Quantity", "Unit"},
            i -> {
              FoodProduct p = app.service.state().product(i.getProductId());
              return new Object[] {p.getName(), i.getQuantity(), p.getUnit().toString()};
            });
    tabs.addTab("Prepare a distribution", builder());
    add(tabs);
  }

  private JPanel builder() {
    JPanel page = new JPanel(new BorderLayout(16, 0));
    page.setOpaque(false);
    page.setBorder(BorderFactory.createEmptyBorder(16, 0, 0, 0));
    JPanel card = UI.card();
    JPanel top = UI.column();
    top.add(UI.label("Build a food package", 22, true));
    top.add(Box.createVerticalStrut(14));
    planned.setText(app.service.today().toString());
    JPanel fields = new JPanel(new GridLayout(2, 2, 14, 0));
    fields.setOpaque(false);
    fields.add(UI.formField("Beneficiary", beneficiary));
    fields.add(UI.formField("Planned delivery • YYYY-MM-DD", planned));
    fields.add(UI.formField("Product", product));
    fields.add(UI.formField("Quantity (product unit)", quantity));
    top.add(fields);
    JButton add = UI.button("+ Add product", false);
    add.addActionListener(
        e ->
            app.local(
                () -> {
                  FoodProduct p = (FoodProduct) product.getSelectedItem();
                  if (p == null) throw new IllegalArgumentException("Create a product first.");
                  BigDecimal amount = p.getUnit().validate(UI.amount(quantity), false);
                  int existing = -1;
                  for (int i = 0; i < draft.size(); i++)
                    if (draft.get(i).getProductId().equals(p.getId())) existing = i;
                  if (existing >= 0) {
                    amount =
                        p.getUnit().validate(amount.add(draft.get(existing).getQuantity()), false);
                    draft.set(existing, new PackageItem(p.getId(), amount));
                  } else draft.add(new PackageItem(p.getId(), amount));
                  items.rows(draft);
                  quantity.setText("");
                  invalidatePreview();
                }));
    top.add(UI.row(add, available));
    card.add(top, BorderLayout.NORTH);
    card.add(items, BorderLayout.CENTER);
    JPanel bottom = UI.column();
    bottom.add(UI.formField("Delivery notes (optional)", notes));
    JButton remove = UI.button("Remove selected line", false);
    remove.addActionListener(
        e -> {
          PackageItem selected = items.selected();
          if (selected != null) {
            draft.remove(selected);
            items.rows(draft);
            invalidatePreview();
          }
        });
    JButton inspect = UI.button("Preview allocation", false),
        prepare = UI.button("Reserve & prepare", true);
    inspect.addActionListener(
        e ->
            app.local(
                () -> {
                  Beneficiary b = selectedBeneficiary();
                  List<Allocation> allocations =
                      app.service.preview(b.getId(), draft, UI.date(planned));
                  preview.setText(allocationText(allocations));
                }));
    prepare.addActionListener(
        e ->
            app.perform(
                () -> {
                  Beneficiary b = selectedBeneficiary();
                  app.service.prepare(
                      b.getId(), new ArrayList<>(draft), UI.date(planned), notes.getText());
                  draft.clear();
                  items.rows(draft);
                  notes.setText("");
                  invalidatePreview();
                  tabs.setSelectedIndex(0);
                },
                "Distribution prepared. Stock has been reserved."));
    bottom.add(UI.row(remove, inspect, prepare));
    card.add(bottom, BorderLayout.SOUTH);
    page.add(card);
    JPanel allocation = UI.card();
    allocation.setPreferredSize(new Dimension(340, 500));
    allocation.add(UI.label("Expiry-aware allocation", 18, true), BorderLayout.NORTH);
    allocation.add(UI.scroll(preview), BorderLayout.CENTER);
    allocation.add(
        UI.text(
            "FoodCare chooses the earliest batch that is still in date on the planned delivery day."
                + " Availability is checked again when you reserve."),
        BorderLayout.SOUTH);
    page.add(allocation, BorderLayout.EAST);
    product.addActionListener(e -> available());
    planned
        .getDocument()
        .addDocumentListener(
            new javax.swing.event.DocumentListener() {
              public void insertUpdate(javax.swing.event.DocumentEvent e) {
                available();
                invalidatePreview();
              }

              public void removeUpdate(javax.swing.event.DocumentEvent e) {
                available();
                invalidatePreview();
              }

              public void changedUpdate(javax.swing.event.DocumentEvent e) {
                available();
                invalidatePreview();
              }
            });
    return page;
  }

  private Beneficiary selectedBeneficiary() {
    Beneficiary b = (Beneficiary) beneficiary.getSelectedItem();
    if (b == null) throw new IllegalArgumentException("Register an active beneficiary first.");
    return b;
  }

  private void available() {
    FoodProduct p = (FoodProduct) product.getSelectedItem();
    if (p == null) {
      available.setText("Create a product to begin.");
      return;
    }
    try {
      available.setText(
          "Eligible: "
              + Validation.number(Stock.available(app.service.state(), p.getId(), UI.date(planned)))
              + " "
              + p.getUnit());
    } catch (IllegalArgumentException e) {
      available.setText("Enter a valid planned date.");
    }
  }

  private void invalidatePreview() {
    preview.setText(
        "Preview the current request to see its batch allocation. Stock is reserved only when you"
            + " prepare.");
  }

  private String allocationText(List<Allocation> allocations) {
    BankState s = app.service.state();
    StringBuilder text = new StringBuilder(app.service.strategyName() + "\n\n");
    for (Allocation a : allocations) {
      InventoryBatch b = s.batch(a.getBatchId());
      FoodProduct p = s.product(b.getProductId());
      text.append(p.getName())
          .append("\n")
          .append(Validation.number(a.getQuantity()))
          .append(" ")
          .append(p.getUnit())
          .append(" from batch ")
          .append(UI.shortId(b.getId()))
          .append("\nExpires ")
          .append(b.getExpiry())
          .append("\n\n");
    }
    return text.toString();
  }

  private String description(Distribution d) {
    BankState s = app.service.state();
    return "DISTRIBUTION "
        + UI.shortId(d.getId())
        + "\n"
        + s.beneficiary(d.getBeneficiaryId()).getName()
        + "\n"
        + s.beneficiary(d.getBeneficiaryId()).getArea()
        + "\n\nStatus: "
        + d.getStatus()
        + "\nCreated: "
        + d.getCreated()
        + "\nPlanned: "
        + d.getScheduled()
        + "\nDelivered: "
        + (d.getDelivered() == null ? "—" : d.getDelivered())
        + "\n\n"
        + allocationText(d.getAllocations())
        + "Notes: "
        + d.getNotes();
  }

  private void filter() {
    String selected = (String) status.getSelectedItem();
    history.predicate(
        d -> "All statuses".equals(selected) || d.getStatus().name().equals(selected));
  }

  public void showBuilder() {
    tabs.setSelectedIndex(1);
  }

  public void refresh() {
    BankState s = app.service.state();
    history.rows(s.distributions);
    filter();
    List<Beneficiary> active = new ArrayList<>();
    for (Beneficiary b : s.beneficiaries) if (b.isActive()) active.add(b);
    InventoryPanel.choices(beneficiary, active, Beneficiary::getId);
    InventoryPanel.choices(product, s.products, FoodProduct::getId);
    items.rows(draft);
    available();
    invalidatePreview();
  }
}
