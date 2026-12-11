package foodcare.ui;

import foodcare.Application;
import foodcare.service.*;
import java.awt.*;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.*;
import java.util.List;
import javax.swing.*;
import javax.swing.border.*;

@SuppressWarnings("serial") // Swing views are not serialized; domain records live in SQLite.
public final class FoodCareFrame extends JFrame {
  public final FoodBankService service;
  private final JPanel cards = new JPanel(new CardLayout());
  private final JLabel heading = UI.label("Dashboard", 25, true),
      subtitle = UI.muted("Your food bank at a glance"),
      message = UI.muted("All changes are saved automatically to SQLite.");
  private final List<Refreshable> refreshable = new ArrayList<>();
  private final Map<String, JButton> navigation = new LinkedHashMap<>();
  private final InventoryPanel inventory;
  private final DistributionsPanel distributions;
  private LocalDate displayedDate;

  public FoodCareFrame(FoodBankService service, boolean demo) {
    super("FoodCare • " + (demo ? "Demo workspace" : "Food bank management"));
    this.service = service;
    setDefaultCloseOperation(DISPOSE_ON_CLOSE);
    setMinimumSize(new Dimension(1100, 760));
    Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();
    setSize(Math.min(1440, screen.width - 70), Math.min(940, screen.height - 70));
    setLocationRelativeTo(null);
    JPanel root = new JPanel(new BorderLayout());
    root.setBackground(UI.BG);
    setContentPane(root);
    root.add(sidebar(), BorderLayout.WEST);
    JPanel workspace = new JPanel(new BorderLayout(0, 20));
    workspace.setBorder(new EmptyBorder(25, 28, 18, 28));
    workspace.setOpaque(false);
    JPanel top = new JPanel(new BorderLayout());
    top.setOpaque(false);
    JPanel titles = UI.column();
    titles.add(heading);
    titles.add(Box.createVerticalStrut(5));
    titles.add(subtitle);
    top.add(titles);
    JLabel badge =
        UI.label(
            demo ? "DEMO WORKSPACE  •  Fictional data" : "LIVE WORKSPACE  •  Local database",
            12,
            true);
    badge.setForeground(demo ? UI.AMBER : UI.GREEN);
    top.add(badge, BorderLayout.EAST);
    workspace.add(top, BorderLayout.NORTH);
    cards.setOpaque(false);
    workspace.add(cards);
    JPanel bottom = new JPanel(new BorderLayout());
    bottom.setOpaque(false);
    message.setBorder(new EmptyBorder(10, 0, 0, 0));
    bottom.add(message);
    JButton refresh = UI.button("Refresh", false);
    refresh.addActionListener(e -> perform(service::refresh, "Workspace refreshed."));
    bottom.add(refresh, BorderLayout.EAST);
    workspace.add(bottom, BorderLayout.SOUTH);
    root.add(workspace);
    addPage("Dashboard", new DashboardPanel(this));
    addPage("Donors", new PeoplePanel(this, true));
    inventory = new InventoryPanel(this);
    addPage("Inventory", inventory);
    addPage("Beneficiaries", new PeoplePanel(this, false));
    distributions = new DistributionsPanel(this);
    addPage("Distributions", distributions);
    addPage("Reports", new ReportsPanel(this));
    cards.add(oopGuide(), "OOP Guide");
    setJMenuBar(menu());
    refreshAll();
    showPage("Dashboard");
    displayedDate = service.today();
    javax.swing.Timer timer =
        new javax.swing.Timer(
            60000,
            e -> {
              if (!displayedDate.equals(service.today())) {
                displayedDate = service.today();
                refreshAll();
              }
            });
    timer.start();
    addWindowListener(
        new java.awt.event.WindowAdapter() {
          public void windowClosed(java.awt.event.WindowEvent e) {
            timer.stop();
          }
        });
  }

  private JPanel sidebar() {
    JPanel side = new JPanel(new BorderLayout());
    side.setBackground(UI.DARK);
    side.setPreferredSize(new Dimension(212, 100));
    side.setBorder(new EmptyBorder(28, 18, 20, 18));
    JPanel brand = UI.column();
    JLabel logo = UI.label("FoodCare", 29, true);
    logo.setForeground(Color.WHITE);
    brand.add(logo);
    JLabel tagline = UI.muted("FOOD BANK WORKSPACE");
    tagline.setForeground(new Color(159, 191, 178));
    brand.add(Box.createVerticalStrut(5));
    brand.add(tagline);
    side.add(brand, BorderLayout.NORTH);
    JPanel links = UI.column();
    links.setBorder(new EmptyBorder(32, 0, 0, 0));
    int number = 1;
    for (String name :
        new String[] {
          "Dashboard",
          "Donors",
          "Inventory",
          "Beneficiaries",
          "Distributions",
          "Reports",
          "OOP Guide"
        }) {
      JButton b = UI.button(String.format("%02d   %s", number++, name), false);
      b.setHorizontalAlignment(SwingConstants.LEFT);
      b.setMaximumSize(new Dimension(180, 44));
      b.setBorder(new EmptyBorder(12, 13, 12, 8));
      b.addActionListener(e -> showPage(name));
      navigation.put(name, b);
      links.add(b);
      links.add(Box.createVerticalStrut(7));
    }
    side.add(links);
    JPanel footer = UI.column();
    JLabel status = UI.muted("SQLite • auto-saved");
    status.setForeground(new Color(165, 195, 181));
    footer.add(status);
    footer.add(Box.createVerticalStrut(8));
    JLabel version = UI.muted("FoodCare / OOP edition");
    version.setForeground(new Color(126, 160, 145));
    footer.add(version);
    side.add(footer, BorderLayout.SOUTH);
    return side;
  }

  private void addPage(String name, JPanel panel) {
    if (panel instanceof DashboardPanel) {
      JScrollPane scroll = UI.scroll(panel);
      scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
      cards.add(scroll, name);
    } else cards.add(panel, name);
    refreshable.add((Refreshable) panel);
  }

  public void showPage(String name) {
    ((CardLayout) cards.getLayout()).show(cards, name);
    heading.setText(name);
    String description;
    switch (name) {
      case "Donors":
        description = "The people and organizations behind every donation";
        break;
      case "Inventory":
        description = "Trace every batch, monitor expiry, and receive new stock";
        break;
      case "Beneficiaries":
        description = "Manage households and organizations you support";
        break;
      case "Distributions":
        description = "Reserve suitable stock, then record delivery";
        break;
      case "Reports":
        description = "Understand your activity and export clear records";
        break;
      case "OOP Guide":
        description = "The design decisions behind the application";
        break;
      default:
        description = "Your food bank at a glance • " + service.today();
    }
    subtitle.setText(description);
    for (Map.Entry<String, JButton> entry : navigation.entrySet()) {
      entry.getValue().setBackground(entry.getKey().equals(name) ? new Color(43, 85, 69) : UI.DARK);
      entry
          .getValue()
          .setForeground(entry.getKey().equals(name) ? Color.WHITE : new Color(184, 208, 195));
    }
  }

  public void receive() {
    showPage("Inventory");
    inventory.showReceive();
  }

  public void prepare() {
    showPage("Distributions");
    distributions.showBuilder();
  }

  public void message(String text, boolean error) {
    message.setText(text);
    message.setToolTipText(text);
    message.setForeground(error ? UI.RED : UI.GREEN);
  }

  public void local(Runnable action) {
    try {
      action.run();
    } catch (RuntimeException e) {
      message(
          e.getMessage() == null ? "The operation could not be completed." : e.getMessage(), true);
    }
  }

  public void perform(Runnable action, String success) {
    local(
        () -> {
          action.run();
          refreshAll();
          message(success, false);
        });
  }

  public void refreshAll() {
    for (Refreshable panel : refreshable) {
      try {
        panel.refresh();
      } catch (RuntimeException e) {
        message(e.getMessage(), true);
      }
    }
  }

  private JMenuBar menu() {
    JMenuBar bar = new JMenuBar();
    JMenu workspace = new JMenu("Workspace");
    JMenuItem live = new JMenuItem("Open live workspace"),
        sample = new JMenuItem("Open demo workspace"),
        backup = new JMenuItem("Back up database…"),
        location = new JMenuItem("Database location"),
        close = new JMenuItem("Close window");
    live.addActionListener(e -> Application.open(false, null));
    sample.addActionListener(e -> Application.open(true, null));
    backup.addActionListener(
        e ->
            local(
                () -> {
                  JFileChooser chooser = new JFileChooser();
                  chooser.setSelectedFile(
                      new java.io.File("FoodCare-backup-" + service.today() + ".db"));
                  if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
                    Path target = chooser.getSelectedFile().toPath();
                    service.backup(target);
                    message("Backup created: " + target.toAbsolutePath(), false);
                  }
                }));
    location.addActionListener(
        e ->
            JOptionPane.showMessageDialog(
                this, service.location(), "SQLite database", JOptionPane.INFORMATION_MESSAGE));
    close.addActionListener(e -> dispose());
    workspace.add(live);
    workspace.add(sample);
    workspace.addSeparator();
    workspace.add(backup);
    workspace.add(location);
    workspace.addSeparator();
    workspace.add(close);
    bar.add(workspace);
    return bar;
  }

  private JPanel oopGuide() {
    JPanel card = UI.card();
    JEditorPane text =
        new JEditorPane(
            "text/html",
            "<html><body style='font-family:Segoe UI;color:#18302b;margin:18px'><h1>Designed around"
                + " a real workflow</h1><p>Register donor → Receive donation → Allocate stock →"
                + " Deliver → Report impact</p><h2>Encapsulation &amp; immutability</h2><p>Domain"
                + " fields are private and final. BankState exposes unmodifiable lists. Changes"
                + " pass through FoodBankService and are published only after a successful database"
                + " transaction.</p><h2>Inheritance &amp; polymorphism</h2><p>Donor and Beneficiary"
                + " extend the abstract Person class. Their identity and contact behavior is"
                + " shared; getRole() is overridden. The people editor works with Person"
                + " references.</p><h2>Interfaces &amp; dependency injection</h2><p>FoodBankService"
                + " receives a FoodBankRepository, a StockSelectionStrategy, and a Clock. SQLite"
                + " implements the storage contract. FirstExpiryFirstOut implements allocation."
                + " Tests can replace these dependencies.</p><h2>Composition &amp;"
                + " responsibility</h2><p>A Distribution contains PackageItems and Allocations."
                + " InventoryBatch links a donor and product. Domain classes validate data,"
                + " services enforce business rules, repositories persist, and Swing panels"
                + " display.</p><h2>Strategy pattern</h2><p>FEFO sorts eligible batches by expiry,"
                + " then receipt date. An alternative strategy can implement the same interface"
                + " without rewriting the distribution form.</p><h2>Transactional"
                + " persistence</h2><p>SQLite foreign keys preserve relationships. A revision check"
                + " rejects stale saves. Reservations, status changes and activity records commit"
                + " together or roll back together.</p><p><b>Explore:</b> foodcare.domain,"
                + " foodcare.service, foodcare.repository, foodcare.ui. See docs/OOP.md and"
                + " tests/FoodBankTests.java for the detailed walkthrough.</p></body></html>");
    text.setEditable(false);
    text.setCaretPosition(0);
    card.add(UI.scroll(text));
    return card;
  }
}
