package foodcare.ui;

import java.awt.*;
import java.util.*;
import java.util.List;
import java.util.function.*;
import javax.swing.*;
import javax.swing.event.*;
import javax.swing.table.*;

@SuppressWarnings("serial") // Swing views are not serialized; domain records live in SQLite.
public final class DataTable<T> extends JPanel {
  public final JTable table;
  public final JTextField search = UI.field();
  private final JLabel count = UI.muted("");
  private List<T> rows = new ArrayList<>();
  private final Function<T, Object[]> values;
  private final AbstractTableModel model;
  private final TableRowSorter<AbstractTableModel> sorter;
  private Predicate<T> predicate = x -> true;

  public DataTable(String[] columns, Function<T, Object[]> values) {
    super(new BorderLayout(0, 12));
    setOpaque(false);
    this.values = values;
    model =
        new AbstractTableModel() {
          public int getRowCount() {
            return rows.size();
          }

          public int getColumnCount() {
            return columns.length;
          }

          public String getColumnName(int c) {
            return columns[c];
          }

          public Object getValueAt(int r, int c) {
            return values.apply(rows.get(r))[c];
          }

          public Class<?> getColumnClass(int c) {
            for (T row : rows) {
              Object v = values.apply(row)[c];
              if (v != null) return v.getClass();
            }
            return String.class;
          }
        };
    table =
        new JTable(model) {
          public String getToolTipText(java.awt.event.MouseEvent event) {
            int r = rowAtPoint(event.getPoint()), c = columnAtPoint(event.getPoint());
            if (r < 0 || c < 0) return null;
            Object value = getValueAt(r, c);
            return value instanceof java.math.BigDecimal
                ? foodcare.domain.Validation.number((java.math.BigDecimal) value)
                : String.valueOf(value);
          }

          public Component prepareRenderer(TableCellRenderer renderer, int r, int c) {
            Component component = super.prepareRenderer(renderer, r, c);
            if (!isRowSelected(r)) {
              component.setBackground(r % 2 == 0 ? Color.WHITE : new Color(249, 251, 251));
              component.setForeground(UI.INK);
              Object v = getValueAt(r, c);
              String text = String.valueOf(v);
              if (Arrays.asList("Expired", "CANCELLED").contains(text))
                component.setForeground(UI.RED);
              else if (Arrays.asList("Expiring soon", "PREPARED", "Low stock").contains(text))
                component.setForeground(UI.AMBER);
              else if (Arrays.asList("Usable", "DELIVERED", "Active").contains(text))
                component.setForeground(UI.GREEN);
            }
            if (component instanceof JLabel && getValueAt(r, c) instanceof java.math.BigDecimal)
              ((JLabel) component)
                  .setText(
                      foodcare.domain.Validation.number((java.math.BigDecimal) getValueAt(r, c)));
            if (component instanceof JComponent)
              ((JComponent) component).setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
            return component;
          }
        };
    table.setRowHeight(38);
    table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
    table.setShowVerticalLines(false);
    table.setGridColor(UI.LINE);
    table.setFillsViewportHeight(true);
    table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
    table.getTableHeader().setBackground(new Color(240, 245, 243));
    table.getTableHeader().setPreferredSize(new Dimension(100, 36));
    table.getTableHeader().setReorderingAllowed(false);
    sorter = new TableRowSorter<>(model);
    table.setRowSorter(sorter);
    search.setPreferredSize(new Dimension(260, 34));
    search.setToolTipText("Search all displayed columns");
    JPanel toolbar = new JPanel(new BorderLayout(10, 0));
    toolbar.setOpaque(false);
    toolbar.add(UI.muted("Search"), BorderLayout.WEST);
    toolbar.add(search, BorderLayout.CENTER);
    toolbar.add(count, BorderLayout.EAST);
    add(toolbar, BorderLayout.NORTH);
    add(new JScrollPane(table), BorderLayout.CENTER);
    search
        .getDocument()
        .addDocumentListener(
            new DocumentListener() {
              public void insertUpdate(DocumentEvent e) {
                filter();
              }

              public void removeUpdate(DocumentEvent e) {
                filter();
              }

              public void changedUpdate(DocumentEvent e) {
                filter();
              }
            });
  }

  public void rows(List<T> data) {
    rows = new ArrayList<>(data);
    model.fireTableDataChanged();
    filter();
  }

  public List<T> visibleRows() {
    List<T> result = new ArrayList<>();
    for (int i = 0; i < table.getRowCount(); i++)
      result.add(rows.get(table.convertRowIndexToModel(i)));
    return result;
  }

  public T selected() {
    int r = table.getSelectedRow();
    return r < 0 ? null : rows.get(table.convertRowIndexToModel(r));
  }

  public void onSelection(Consumer<T> action) {
    table
        .getSelectionModel()
        .addListSelectionListener(
            e -> {
              if (!e.getValueIsAdjusting()) action.accept(selected());
            });
  }

  public void predicate(Predicate<T> value) {
    predicate = value;
    filter();
  }

  private void filter() {
    final String query = search.getText().trim().toLowerCase(Locale.ROOT);
    sorter.setRowFilter(
        new RowFilter<AbstractTableModel, Integer>() {
          public boolean include(Entry<? extends AbstractTableModel, ? extends Integer> e) {
            T row = rows.get(e.getIdentifier());
            if (!predicate.test(row)) return false;
            for (Object cell : values.apply(row))
              if (String.valueOf(cell).toLowerCase(Locale.ROOT).contains(query)) return true;
            return query.isEmpty();
          }
        });
    count.setText(table.getRowCount() + " of " + rows.size() + " records");
  }
}
