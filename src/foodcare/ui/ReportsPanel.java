package foodcare.ui;

import foodcare.domain.*;
import foodcare.service.*;
import java.awt.*;
import java.nio.file.*;
import java.util.*;
import java.util.List;
import javax.swing.*;

@SuppressWarnings("serial") // Swing views are not serialized; domain records live in SQLite.
public final class ReportsPanel extends JPanel implements Refreshable {
  private final FoodCareFrame app;
  private final JComboBox<String> type =
      new JComboBox<>(new String[] {"Inventory", "Donations", "Distributions", "Write-offs"});
  private final JTextField from = UI.field(), to = UI.field();
  private final JPanel content = new JPanel(new BorderLayout());
  private final JLabel title = UI.label("", 17, true);
  private TabularReport current;
  private DataTable<List<String>> table;

  public ReportsPanel(FoodCareFrame app) {
    super(new BorderLayout(0, 16));
    this.app = app;
    setOpaque(false);
    from.setText(app.service.today().minusDays(30).toString());
    to.setText(app.service.today().toString());
    from.setPreferredSize(new Dimension(120, 34));
    to.setPreferredSize(new Dimension(120, 34));
    JButton apply = UI.button("Apply dates", false), export = UI.button("Export CSV", true);
    JPanel tools = UI.row(type, UI.muted("From"), from, UI.muted("To"), to, apply, export);
    add(tools, BorderLayout.NORTH);
    content.setOpaque(false);
    JPanel card = UI.card();
    card.add(title, BorderLayout.NORTH);
    card.add(content, BorderLayout.CENTER);
    card.add(
        UI.text(
            "Inventory is a current snapshot; its date fields are disabled. Distribution dates use"
                + " the actual delivery date when delivered, otherwise the creation date."
                + " Quantities in different units are never added together."),
        BorderLayout.SOUTH);
    add(card);
    apply.addActionListener(e -> app.local(this::refresh));
    type.addActionListener(e -> app.local(this::refresh));
    export.addActionListener(
        e ->
            app.local(
                () -> {
                  if (current == null) throw new IllegalArgumentException("Build a report first.");
                  JFileChooser chooser = new JFileChooser();
                  chooser.setSelectedFile(
                      new java.io.File(
                          "FoodCare-"
                              + type.getSelectedItem()
                              + "-"
                              + app.service.today()
                              + ".csv"));
                  if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
                  Path path = chooser.getSelectedFile().toPath();
                  if (Files.exists(path)
                      && JOptionPane.showConfirmDialog(
                              this,
                              "Replace this export file?",
                              "Export report",
                              JOptionPane.YES_NO_OPTION)
                          != JOptionPane.YES_OPTION) return;
                  try {
                    TabularReport visible =
                        new TabularReport(current.title, current.columns, table.visibleRows());
                    ReportService.exportCsv(visible, path);
                    app.message(
                        "Exported " + visible.rows.size() + " rows to " + path.toAbsolutePath(),
                        false);
                  } catch (java.io.IOException ex) {
                    throw new IllegalArgumentException("Export failed: " + ex.getMessage());
                  }
                }));
  }

  public void refresh() {
    String selected = (String) type.getSelectedItem();
    boolean inventory = selected.equals("Inventory");
    from.setEnabled(!inventory);
    to.setEnabled(!inventory);
    TabularReport report =
        ReportService.build(
            app.service.state(),
            selected,
            inventory ? app.service.today() : UI.date(from),
            inventory ? app.service.today() : UI.date(to),
            app.service.today());
    current = report;
    title.setText(report.title);
    table =
        new DataTable<>(
            report.columns.toArray(new String[0]),
            row -> {
              Object[] cells = row.toArray();
              for (int i = 0; i < cells.length; i++)
                if (java.util.Arrays.asList(
                        "Available", "Quantity", "Low-stock threshold", "Product types")
                    .contains(report.columns.get(i)))
                  cells[i] = new java.math.BigDecimal(row.get(i));
              return cells;
            });
    table.rows(report.rows);
    content.removeAll();
    content.add(table);
    content.revalidate();
    content.repaint();
  }
}
