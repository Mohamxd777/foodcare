package foodcare.ui;

import foodcare.domain.*;
import foodcare.service.*;
import java.awt.*;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.List;
import javax.swing.*;

@SuppressWarnings("serial") // Swing views are not serialized; domain records live in SQLite.
public final class DashboardPanel extends JPanel implements Refreshable {
  private final FoodCareFrame app;
  private final JLabel[] metric = new JLabel[4];
  private final DataTable<String[]> attention;
  private final JTextArea activity = UI.text("");
  private final CategoryChart chart;

  public DashboardPanel(FoodCareFrame app) {
    super(new BorderLayout(0, 18));
    this.app = app;
    setOpaque(false);
    setPreferredSize(new Dimension(1000, 820));
    JPanel top = UI.column();
    JPanel hero = new JPanel(new BorderLayout(18, 12));
    hero.setBackground(UI.DARK);
    hero.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));
    JPanel heading = UI.column();
    JLabel title = UI.label("Good food. Greater impact.", 28, true);
    title.setForeground(Color.WHITE);
    heading.add(title);
    heading.add(Box.createVerticalStrut(8));
    JLabel sub = UI.muted("Receive thoughtfully. Distribute fairly. Let nothing go to waste.");
    sub.setForeground(new Color(179, 209, 196));
    heading.add(sub);
    hero.add(heading);
    JButton receive = UI.button("+ Receive donation", true),
        prepare = UI.button("Prepare distribution", false);
    receive.addActionListener(e -> app.receive());
    prepare.addActionListener(e -> app.prepare());
    hero.add(UI.row(receive, prepare), BorderLayout.SOUTH);
    top.add(hero);
    top.add(Box.createVerticalStrut(18));
    JPanel stats = new JPanel(new GridLayout(1, 4, 14, 0));
    stats.setOpaque(false);
    String[] labels = {
      "Donation batches", "Available products", "Ready for delivery", "People supported"
    };
    String[] notes = {
      "All recorded receipts",
      "With free, in-date stock",
      "Prepared distributions",
      "In unique households served"
    };
    for (int i = 0; i < 4; i++) {
      JPanel card = UI.card();
      card.add(UI.muted(labels[i]), BorderLayout.NORTH);
      metric[i] = UI.label("0", 32, true);
      metric[i].setForeground(i == 2 ? UI.AMBER : UI.GREEN);
      card.add(metric[i]);
      card.add(UI.muted(notes[i]), BorderLayout.SOUTH);
      stats.add(card);
    }
    top.add(stats);
    add(top, BorderLayout.NORTH);
    JPanel middle = new JPanel(new GridLayout(1, 2, 16, 0));
    middle.setOpaque(false);
    attention = new DataTable<>(new String[] {"Product", "Attention", "Details"}, x -> x);
    JPanel stock = UI.card();
    stock.add(UI.label("Stock that needs attention", 17, true), BorderLayout.NORTH);
    stock.add(attention);
    middle.add(stock);
    JPanel impact = UI.card();
    impact.add(UI.label("Donations by category", 17, true), BorderLayout.NORTH);
    chart = new CategoryChart();
    impact.add(chart);
    impact.add(UI.muted("Receipt batch counts in the last 30 days"), BorderLayout.SOUTH);
    middle.add(impact);
    add(middle);
    JPanel recent = UI.card();
    recent.setPreferredSize(new Dimension(100, 170));
    recent.add(UI.label("Recent activity", 17, true), BorderLayout.NORTH);
    activity.setRows(4);
    recent.add(UI.scroll(activity));
    add(recent, BorderLayout.SOUTH);
  }

  public void refresh() {
    BankState s = app.service.state();
    metric[0].setText(String.valueOf(s.batches.size()));
    metric[1].setText(
        String.valueOf(
            s.products.stream()
                .filter(p -> Stock.available(s, p.getId(), app.service.today()).signum() > 0)
                .count()));
    metric[2].setText(
        String.valueOf(
            s.distributions.stream()
                .filter(d -> d.getStatus() == DistributionStatus.PREPARED)
                .count()));
    Set<String> reached = new HashSet<>();
    for (Distribution d : s.distributions)
      if (d.getStatus() == DistributionStatus.DELIVERED) reached.add(d.getBeneficiaryId());
    int people = 0;
    for (String id : reached) people += s.beneficiary(id).getHouseholdSize();
    metric[3].setText(String.valueOf(people));
    List<String[]> warnings = new ArrayList<>();
    for (InventoryBatch b : s.batches) {
      FoodProduct p = s.product(b.getProductId());
      java.math.BigDecimal physical =
          b.getReceived()
              .subtract(Stock.writtenOff(s, b.getId()))
              .subtract(Stock.allocated(s, b.getId(), DistributionStatus.DELIVERED));
      if (physical.signum() > 0 && b.isExpired(app.service.today()))
        warnings.add(
            new String[] {
              p.getName(),
              "Expired",
              Validation.number(physical) + " " + p.getUnit() + "; segregate from usable stock"
            });
      else if (Stock.free(s, b).signum() > 0
          && !b.getExpiry().isAfter(app.service.today().plusDays(7)))
        warnings.add(
            new String[] {
              p.getName(),
              "Expiring soon",
              ChronoUnit.DAYS.between(app.service.today(), b.getExpiry())
                  + " days; "
                  + Validation.number(Stock.free(s, b))
                  + " "
                  + p.getUnit()
            });
    }
    for (FoodProduct p : s.products) {
      java.math.BigDecimal available = Stock.available(s, p.getId(), app.service.today());
      if (available.compareTo(p.getReorderLevel()) < 0)
        warnings.add(
            new String[] {
              p.getName(),
              "Low stock",
              Validation.number(available)
                  + " / "
                  + Validation.number(p.getReorderLevel())
                  + " "
                  + p.getUnit()
            });
    }
    if (warnings.isEmpty())
      warnings.add(
          new String[] {
            "All clear",
            "No stock alerts",
            s.products.isEmpty()
                ? "Start by adding donors and products"
                : "Stock is within its configured thresholds"
          });
    attention.rows(warnings);
    List<Activity> events = new ArrayList<>(s.activities);
    events.sort(Comparator.comparing(Activity::getTime).reversed());
    StringBuilder text = new StringBuilder();
    for (Activity a : events.subList(0, Math.min(5, events.size())))
      text.append(a.getTime().replace('T', ' '))
          .append("   ")
          .append(a.getAction())
          .append("  —  ")
          .append(a.getDetail())
          .append("\n");
    activity.setText(
        text.length() == 0
            ? "Your activity will appear here. Register a donor, create a product, then receive"
                + " your first donation."
            : text.toString());
    chart.repaint();
  }

  private final class CategoryChart extends JPanel {
    CategoryChart() {
      setBackground(Color.WHITE);
      setPreferredSize(new Dimension(360, 180));
    }

    protected void paintComponent(Graphics graphics) {
      super.paintComponent(graphics);
      Graphics2D g = (Graphics2D) graphics.create();
      g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
      int[] counts = new int[Category.values().length];
      for (InventoryBatch b : app.service.state().batches)
        if (!b.getReceivedDate().isBefore(app.service.today().minusDays(29))
            && !b.getReceivedDate().isAfter(app.service.today()))
          counts[app.service.state().product(b.getProductId()).getCategory().ordinal()]++;
      int max = 1;
      for (int count : counts) max = Math.max(max, count);
      int row = Math.max(27, (getHeight() - 20) / counts.length),
          label = 108,
          width = Math.max(30, getWidth() - label - 38);
      Color[] colors = {
        UI.GREEN,
        new Color(73, 143, 149),
        new Color(105, 155, 101),
        new Color(204, 158, 84),
        new Color(139, 129, 171)
      };
      g.setFont(new Font("Segoe UI", Font.PLAIN, 12));
      for (int i = 0; i < counts.length; i++) {
        int y = 12 + i * row;
        g.setColor(UI.MUTED);
        g.drawString(Category.values()[i].toString(), 0, y + 12);
        g.setColor(new Color(239, 244, 241));
        g.fillRoundRect(label, y, width, 17, 8, 8);
        g.setColor(colors[i]);
        if (counts[i] > 0)
          g.fillRoundRect(label, y, Math.max(5, width * counts[i] / max), 17, 8, 8);
        g.setColor(UI.INK);
        g.drawString(String.valueOf(counts[i]), label + width + 10, y + 13);
      }
      g.dispose();
    }
  }
}
