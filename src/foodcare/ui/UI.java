package foodcare.ui;

import java.awt.*;
import java.math.BigDecimal;
import java.time.*;
import javax.swing.*;
import javax.swing.border.*;

public final class UI {
  public static final Color BG = new Color(245, 247, 249),
      INK = new Color(24, 45, 42),
      MUTED = new Color(103, 120, 123),
      GREEN = new Color(30, 119, 88),
      DARK = new Color(17, 49, 43),
      LINE = new Color(225, 232, 233),
      AMBER = new Color(163, 99, 26),
      RED = new Color(164, 54, 54);

  private UI() {}

  public static void install() {
    try {
      UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
    } catch (Exception ignored) {
    }
    Font font = new Font("Segoe UI", Font.PLAIN, 13);
    for (Object key : java.util.Collections.list(UIManager.getDefaults().keys()))
      if (UIManager.get(key) instanceof javax.swing.plaf.FontUIResource)
        UIManager.put(key, new javax.swing.plaf.FontUIResource(font));
    UIManager.put("Panel.background", BG);
    UIManager.put("Table.background", Color.WHITE);
    UIManager.put("Table.selectionBackground", new Color(224, 241, 233));
    UIManager.put("Table.selectionForeground", INK);
    UIManager.put("TextField.background", Color.WHITE);
    UIManager.put("ComboBox.background", Color.WHITE);
    UIManager.put("TabbedPane.selected", Color.WHITE);
    UIManager.put("ScrollPane.border", BorderFactory.createLineBorder(LINE));
  }

  public static JLabel label(String text, int size, boolean bold) {
    JLabel l = new JLabel(text);
    l.setFont(new Font("Segoe UI", bold ? Font.BOLD : Font.PLAIN, size));
    l.setForeground(INK);
    return l;
  }

  public static JLabel muted(String text) {
    JLabel l = label(text, 12, false);
    l.setForeground(MUTED);
    return l;
  }

  public static JButton button(String text, boolean primary) {
    JButton b = new JButton(text);
    b.setFont(new Font("Segoe UI", Font.BOLD, 12));
    b.setFocusPainted(false);
    b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    b.setBackground(primary ? GREEN : Color.WHITE);
    b.setForeground(primary ? Color.WHITE : INK);
    b.setOpaque(true);
    b.setBorder(
        new CompoundBorder(new LineBorder(primary ? GREEN : LINE), new EmptyBorder(9, 14, 9, 14)));
    return b;
  }

  public static JPanel card() {
    JPanel p = new JPanel(new BorderLayout(12, 12));
    p.setBackground(Color.WHITE);
    p.setBorder(new CompoundBorder(new LineBorder(LINE), new EmptyBorder(18, 18, 18, 18)));
    return p;
  }

  public static JPanel column() {
    JPanel p = new JPanel();
    p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
    p.setOpaque(false);
    return p;
  }

  public static JPanel row(Component... items) {
    JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
    p.setOpaque(false);
    for (Component c : items) p.add(c);
    return p;
  }

  public static JTextField field() {
    JTextField f = new JTextField();
    f.setPreferredSize(new Dimension(180, 34));
    f.setBorder(new CompoundBorder(new LineBorder(LINE), new EmptyBorder(6, 8, 6, 8)));
    return f;
  }

  public static JPanel formField(String title, JComponent input) {
    JPanel p = new JPanel(new BorderLayout(0, 6));
    p.setOpaque(false);
    p.setBorder(new EmptyBorder(0, 0, 13, 0));
    p.add(muted(title), BorderLayout.NORTH);
    p.add(input, BorderLayout.CENTER);
    p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 75));
    return p;
  }

  public static JTextArea text(String value) {
    JTextArea a = new JTextArea(value);
    a.setFont(new Font("Segoe UI", Font.PLAIN, 13));
    a.setForeground(INK);
    a.setEditable(false);
    ((javax.swing.text.DefaultCaret) a.getCaret())
        .setUpdatePolicy(javax.swing.text.DefaultCaret.NEVER_UPDATE);
    a.setLineWrap(true);
    a.setWrapStyleWord(true);
    a.setOpaque(false);
    return a;
  }

  public static LocalDate date(JTextField field) {
    try {
      return LocalDate.parse(field.getText().trim());
    } catch (Exception e) {
      throw new IllegalArgumentException(
          "Enter dates as YYYY-MM-DD, for example " + LocalDate.now() + ".");
    }
  }

  public static BigDecimal amount(JTextField field) {
    try {
      return new BigDecimal(field.getText().trim());
    } catch (Exception e) {
      throw new IllegalArgumentException("Enter a valid quantity, for example 5 or 2.5.");
    }
  }

  public static String shortId(String id) {
    return id.length() > 8 ? id.substring(0, 8) : id;
  }

  public static JPanel page(String title, String description, JComponent body) {
    JPanel p = new JPanel(new BorderLayout(0, 16));
    p.setOpaque(false);
    JPanel h = column();
    h.add(label(title, 24, true));
    h.add(Box.createVerticalStrut(5));
    h.add(muted(description));
    p.add(h, BorderLayout.NORTH);
    p.add(body, BorderLayout.CENTER);
    return p;
  }

  public static JScrollPane scroll(JComponent component) {
    JScrollPane s = new JScrollPane(component);
    s.setBorder(null);
    s.getViewport().setBackground(Color.WHITE);
    s.getVerticalScrollBar().setUnitIncrement(18);
    return s;
  }
}
