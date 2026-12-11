package foodcare.ui;

import foodcare.domain.*;
import foodcare.service.*;
import java.awt.*;
import javax.swing.*;

@SuppressWarnings("serial") // Swing views are not serialized; domain records live in SQLite.
public final class ProductsPanel extends JPanel implements Refreshable {
  private final FoodCareFrame app;
  private final DataTable<FoodProduct> table;
  private final JTextField name = UI.field(), threshold = UI.field(), storage = UI.field();
  private final JComboBox<Category> category = new JComboBox<>(Category.values());
  private final JComboBox<Unit> unit = new JComboBox<>(Unit.values());
  private final JLabel title = UI.label("New product", 18, true);
  private String editingId;

  public ProductsPanel(FoodCareFrame app) {
    super(new BorderLayout(16, 0));
    this.app = app;
    setOpaque(false);
    table =
        new DataTable<>(
            new String[] {"Product", "Category", "Unit", "Available", "Alert below"},
            p ->
                new Object[] {
                  p.getName(),
                  p.getCategory().toString(),
                  p.getUnit().toString(),
                  Stock.available(app.service.state(), p.getId(), app.service.today()),
                  p.getReorderLevel()
                });
    JPanel list = UI.card();
    list.add(table, BorderLayout.CENTER);
    JButton add = UI.button("+ New product", true);
    add.addActionListener(e -> clear());
    list.add(UI.row(add), BorderLayout.SOUTH);
    add(list, BorderLayout.CENTER);
    JPanel editor = UI.card();
    editor.setPreferredSize(new Dimension(330, 500));
    JPanel form = UI.column();
    form.add(title);
    form.add(Box.createVerticalStrut(18));
    form.add(UI.formField("Product name", name));
    form.add(UI.formField("Category", category));
    form.add(UI.formField("Quantity unit", unit));
    threshold.setText("10");
    form.add(UI.formField("Low-stock threshold (same unit)", threshold));
    form.add(UI.formField("Storage instructions", storage));
    form.add(
        UI.text(
            "Units stay fixed once stock has been received. Separate products keep quantities"
                + " comparable."));
    form.add(Box.createVerticalStrut(18));
    JButton save = UI.button("Save product", true);
    save.addActionListener(
        e ->
            app.perform(
                () -> {
                  app.service.saveProduct(
                      editingId,
                      name.getText(),
                      (Category) category.getSelectedItem(),
                      (Unit) unit.getSelectedItem(),
                      UI.amount(threshold),
                      storage.getText());
                  clear();
                },
                "Product saved."));
    form.add(UI.row(save));
    editor.add(UI.scroll(form));
    add(editor, BorderLayout.EAST);
    table.onSelection(
        p -> {
          if (p == null) return;
          editingId = p.getId();
          title.setText("Edit product");
          name.setText(p.getName());
          category.setSelectedItem(p.getCategory());
          unit.setSelectedItem(p.getUnit());
          threshold.setText(Validation.number(p.getReorderLevel()));
          storage.setText(p.getStorage());
        });
  }

  private void clear() {
    editingId = null;
    title.setText("New product");
    name.setText("");
    threshold.setText("10");
    storage.setText("");
    table.table.clearSelection();
  }

  public void refresh() {
    table.rows(app.service.state().products);
  }
}
