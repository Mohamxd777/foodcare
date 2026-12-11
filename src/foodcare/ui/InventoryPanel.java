package foodcare.ui;

import foodcare.domain.*;
import foodcare.service.*;
import java.awt.*;
import java.util.*;
import java.util.List;
import java.util.function.Function;
import javax.swing.*;

@SuppressWarnings("serial") // Swing views are not serialized; domain records live in SQLite.
public final class InventoryPanel extends JPanel implements Refreshable {
  private final FoodCareFrame app;
  private final DataTable<InventoryBatch> batches;
  private final ProductsPanel products;
  private final JTabbedPane tabs = new JTabbedPane();
  private final JComboBox<Donor> donor = new JComboBox<>();
  private final JComboBox<FoodProduct> product = new JComboBox<>();
  private final JComboBox<String> status =
      new JComboBox<>(
          new String[] {
            "All stock", "Usable", "Expiring soon", "Expired", "Reserved", "Used / written off"
          });
  private final JComboBox<String> category =
      new JComboBox<>(
          new String[] {
            "All categories", "Grains", "Canned food", "Fresh produce", "Dairy", "Other"
          });
  private final JTextField quantity = UI.field(),
      received = UI.field(),
      expiry = UI.field(),
      notes = UI.field();
  private final JTextArea detail =
      UI.text("Select a batch to see its donor, receipt and storage instructions.");
  private final JLabel unit = UI.muted("Choose a product");

  public InventoryPanel(FoodCareFrame app) {
    super(new BorderLayout());
    this.app = app;
    setOpaque(false);
    batches =
        new DataTable<>(
            new String[] {
              "Product", "Donor", "Received qty", "Free", "Reserved", "Unit", "Expiry", "Status"
            },
            b -> {
              BankState s = app.service.state();
              FoodProduct p = s.product(b.getProductId());
              return new Object[] {
                p.getName(),
                s.donor(b.getDonorId()).getName(),
                b.getReceived(),
                Stock.free(s, b),
                Stock.allocated(s, b.getId(), DistributionStatus.PREPARED),
                p.getUnit().toString(),
                b.getExpiry(),
                Stock.status(s, b, app.service.today())
              };
            });
    JPanel stock = UI.card();
    stock.add(UI.row(UI.muted("Status"), status, category), BorderLayout.NORTH);
    stock.add(batches, BorderLayout.CENTER);
    detail.setRows(3);
    JPanel bottom = UI.column();
    bottom.add(detail);
    bottom.add(Box.createVerticalStrut(10));
    JTextField loss = UI.field(), reason = UI.field();
    loss.setPreferredSize(new Dimension(100, 34));
    reason.setPreferredSize(new Dimension(250, 34));
    JButton writeOff = UI.button("Record write-off", false);
    writeOff.addActionListener(
        e ->
            app.perform(
                () -> {
                  InventoryBatch selected = batches.selected();
                  if (selected == null)
                    throw new IllegalArgumentException("Select a batch to write off.");
                  app.service.writeOff(selected.getId(), UI.amount(loss), reason.getText());
                  loss.setText("");
                  reason.setText("");
                },
                "Write-off saved; stock updated."));
    bottom.add(UI.row(UI.muted("Write off"), loss, UI.muted("Reason"), reason, writeOff));
    stock.add(bottom, BorderLayout.SOUTH);
    status.addActionListener(e -> filter());
    category.addActionListener(e -> filter());
    batches.onSelection(
        b -> {
          if (b == null) return;
          BankState s = app.service.state();
          FoodProduct p = s.product(b.getProductId());
          detail.setText(
              "Batch "
                  + UI.shortId(b.getId())
                  + " • Received "
                  + b.getReceivedDate()
                  + " from "
                  + s.donor(b.getDonorId()).getName()
                  + "\n"
                  + p.getStorage()
                  + "\n"
                  + b.getNotes());
        });
    tabs.addTab("Stock batches", stock);
    products = new ProductsPanel(app);
    tabs.addTab("Products", products);
    tabs.addTab("Receive donation", receiveForm());
    add(tabs);
  }

  private JPanel receiveForm() {
    JPanel layout = new JPanel(new BorderLayout(20, 0));
    layout.setBorder(BorderFactory.createEmptyBorder(18, 0, 0, 0));
    layout.setOpaque(false);
    JPanel card = UI.card();
    JPanel form = UI.column();
    form.add(UI.label("Receive a donation", 22, true));
    form.add(Box.createVerticalStrut(8));
    form.add(
        UI.text(
            "Record a food batch with a known donor, quantity and expiry. Each receipt is saved"
                + " immediately."));
    form.add(Box.createVerticalStrut(22));
    form.add(UI.formField("Donor", donor));
    form.add(UI.formField("Product", product));
    form.add(unit);
    form.add(Box.createVerticalStrut(10));
    form.add(UI.formField("Quantity", quantity));
    received.setText(app.service.today().toString());
    expiry.setText(app.service.today().plusDays(30).toString());
    form.add(UI.formField("Receipt date • YYYY-MM-DD", received));
    form.add(UI.formField("Expiry date • YYYY-MM-DD", expiry));
    form.add(UI.formField("Batch notes (optional)", notes));
    JButton save = UI.button("Receive & save batch", true);
    save.addActionListener(
        e ->
            app.perform(
                () -> {
                  Donor d = (Donor) donor.getSelectedItem();
                  FoodProduct p = (FoodProduct) product.getSelectedItem();
                  if (d == null || p == null)
                    throw new IllegalArgumentException(
                        "Register a donor and a product before receiving a donation.");
                  app.service.receive(
                      d.getId(),
                      p.getId(),
                      UI.amount(quantity),
                      UI.date(received),
                      UI.date(expiry),
                      notes.getText());
                  quantity.setText("");
                  notes.setText("");
                  tabs.setSelectedIndex(0);
                },
                "Donation received and stock updated."));
    form.add(UI.row(save));
    card.add(UI.scroll(form));
    layout.add(card, BorderLayout.CENTER);
    JPanel guide = UI.card();
    guide.setPreferredSize(new Dimension(300, 400));
    JTextArea text =
        UI.text(
            "RECEIVING CHECKLIST\n\n"
                + "1. Select an active donor.\n\n"
                + "2. Choose a product with a clear unit.\n\n"
                + "3. Check packaging, quantity and expiry before accepting the batch.\n\n"
                + "4. Record the receipt. FoodCare will use the earliest suitable expiry when"
                + " preparing deliveries.\n\n"
                + "Expired stock is excluded from available inventory. Physical food handling still"
                + " requires your own checks.");
    guide.add(text);
    layout.add(guide, BorderLayout.EAST);
    product.addActionListener(
        e -> {
          FoodProduct p = (FoodProduct) product.getSelectedItem();
          unit.setText(
              p == null
                  ? "Choose a product"
                  : "Enter quantity in " + p.getUnit() + " • " + p.getStorage());
        });
    return layout;
  }

  private void filter() {
    String selected = (String) status.getSelectedItem(), cat = (String) category.getSelectedItem();
    batches.predicate(
        b -> {
          BankState s = app.service.state();
          String actual = Stock.status(s, b, app.service.today());
          return ("All stock".equals(selected)
                  || ("Usable".equals(selected)
                      ? (!b.isExpired(app.service.today()) && Stock.free(s, b).signum() > 0)
                      : selected.equals(actual)))
              && ("All categories".equals(cat)
                  || s.product(b.getProductId()).getCategory().toString().equals(cat));
        });
  }

  public void showReceive() {
    tabs.setSelectedIndex(2);
  }

  public static <T> void choices(JComboBox<T> combo, List<T> list, Function<T, String> key) {
    T old = combo.getSelectedIndex() < 0 ? null : combo.getItemAt(combo.getSelectedIndex());
    String id = old == null ? null : key.apply(old);
    combo.removeAllItems();
    for (T item : list) {
      combo.addItem(item);
      if (key.apply(item).equals(id)) combo.setSelectedItem(item);
    }
  }

  public void refresh() {
    BankState s = app.service.state();
    batches.rows(s.batches);
    filter();
    products.refresh();
    List<Donor> active = new ArrayList<>();
    for (Donor d : s.donors) if (d.isActive()) active.add(d);
    choices(donor, active, Donor::getId);
    choices(product, s.products, FoodProduct::getId);
  }
}
