

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class DonationGUI extends JFrame {

    // Main colors
    private final Color DARK_GREEN = new Color(22, 55, 46);
    private final Color GREEN = new Color(39, 150, 105);
    private final Color LIGHT_BG = new Color(244, 248, 246);
    private final Color WHITE = Color.WHITE;
    private final Color TEXT = new Color(45, 65, 57);

    // Main application data
    private Donor donor;
    private DonationService service;
    private DonationManagerPanel manager;
    private JLabel profileSummary;
    private JTextArea reportPreview;

    // Screen management
    private CardLayout cardLayout;
    private JPanel contentPanel;

    // Dashboard labels
    private JLabel foodMealsValue;
    private JLabel milkValue;
    private JLabel ramadanBoxesValue;
    private JLabel foodItemsValue;

    // Chart
    private DonationChart chart;
    private JTextArea foodReportArea;
    private JTextArea milkReportArea;
    private JLabel ramadanMealsLabel;
    private JLabel ramadanBoxesLabel;
    private JLabel ramadanRemainingLabel;

    public DonationGUI() {

        // Start immediately; the Donor Profile screen is always available for editing.
        donor = new Donor();

        service = new DonationService(donor,
                new FileDonationRepository(java.nio.file.Paths.get("donations.txt")));
        setTitle("FoodCare - Donation Tracker");
        setSize(1050, 700);
        setMinimumSize(new Dimension(850, 600));
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        addWindowListener(new java.awt.event.WindowAdapter() {
            public void windowClosing(java.awt.event.WindowEvent event) {
                if (!service.hasUnsavedChanges()) { dispose(); return; }
                int choice = JOptionPane.showConfirmDialog(DonationGUI.this,
                        "Save your changes before closing?", "Unsaved donations", JOptionPane.YES_NO_CANCEL_OPTION);
                if (choice == JOptionPane.CANCEL_OPTION || choice == JOptionPane.CLOSED_OPTION) return;
                if (choice == JOptionPane.YES_OPTION) {
                    try { service.save(); } catch (java.io.IOException ex) { showError(ex.getMessage()); return; }
                }
                dispose();
            }
        });
        setLocationRelativeTo(null);

        getContentPane().setBackground(LIGHT_BG);
        setLayout(new BorderLayout());

        add(createSidebar(), BorderLayout.WEST);

        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        contentPanel.setBackground(LIGHT_BG);

        contentPanel.add(createDashboard(), "Dashboard");
        contentPanel.add(createFoodScreen(), "Food");
        contentPanel.add(createRamadanScreen(), "Ramadan");
        contentPanel.add(createMilkScreen(), "Milk");
        manager = new DonationManagerPanel(service, this::refreshDashboard);
        contentPanel.add(manager, "Manager");
        contentPanel.add(createProfileScreen(), "Profile");
        contentPanel.add(createReportsScreen(), "Reports");

        add(contentPanel, BorderLayout.CENTER);

        refreshDashboard();

        setVisible(true);
    }


    // ================= SIDEBAR =================

    private JPanel createSidebar() {

        JPanel sidebar = new JPanel();
        sidebar.setBackground(DARK_GREEN);
        sidebar.setPreferredSize(new Dimension(225, 0));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(new EmptyBorder(25, 15, 20, 15));

        JLabel logo = new JLabel("  FoodCare");
        logo.setFont(new Font("Arial", Font.BOLD, 25));
        logo.setForeground(WHITE);

        JLabel subtitle = new JLabel("  DONATION TRACKER");
        subtitle.setFont(new Font("Arial", Font.PLAIN, 10));
        subtitle.setForeground(new Color(175, 210, 192));

        sidebar.add(logo);
        sidebar.add(Box.createVerticalStrut(5));
        sidebar.add(subtitle);
        sidebar.add(Box.createVerticalStrut(20));

        addNavButton(sidebar, "Dashboard", "Dashboard");
        addNavButton(sidebar, "Food Meals", "Food");
        addNavButton(sidebar, "Ramadan Boxes", "Ramadan");
        addNavButton(sidebar, "Milk Donations", "Milk");
        addNavButton(sidebar, "Manage Donations", "Manager");
        addNavButton(sidebar, "Donor Profile", "Profile");
        addNavButton(sidebar, "Reports & Export", "Reports");

        sidebar.add(Box.createVerticalGlue());

        JButton saveButton = createSidebarButton("Save Donations");
        saveButton.addActionListener(e -> saveDonations());
        sidebar.add(saveButton);

        JButton loadButton = createSidebarButton("Load Donations");
        loadButton.addActionListener(e -> loadDonations());
        sidebar.add(loadButton);

        JLabel footer = new JLabel("FoodCare \u00a9 2026");
        footer.setForeground(new Color(175, 210, 192));
        footer.setFont(new Font("Arial", Font.PLAIN, 11));
        footer.setBorder(new EmptyBorder(20, 5, 5, 5));

        sidebar.add(footer);

        return sidebar;
    }


    private void addNavButton(JPanel sidebar, String text, String screen) {

        JButton button = createSidebarButton(text);

        button.addActionListener(e -> {
            refreshDashboard();
            cardLayout.show(contentPanel, screen);
        });

        sidebar.add(button);
    }


    private JButton createSidebarButton(String text) {

        JButton button = new JButton(text);

        button.setFont(new Font("Arial", Font.BOLD, 14));
        button.setForeground(WHITE);
        button.setBackground(DARK_GREEN);
        button.setFocusPainted(false);
        button.setBorder(new EmptyBorder(10, 12, 10, 12));
        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        button.setMaximumSize(new Dimension(200, 42));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        return button;
    }


    // ================= DASHBOARD =================

    private JPanel createDashboard() {

        JPanel panel = new JPanel(new BorderLayout(15, 20));
        panel.setBackground(LIGHT_BG);
        panel.setBorder(new EmptyBorder(30, 30, 25, 30));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JLabel title = new JLabel("Dashboard Overview");
        title.setFont(new Font("Arial", Font.BOLD, 28));
        title.setForeground(DARK_GREEN);

        JLabel description = new JLabel(
                "Track your donations and make a difference.");
        description.setForeground(Color.GRAY);
        description.setFont(new Font("Arial", Font.PLAIN, 13));

        JPanel heading = new JPanel();
        heading.setOpaque(false);
        heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));
        heading.add(title);
        heading.add(Box.createVerticalStrut(7));
        heading.add(description);

        header.add(heading, BorderLayout.WEST);

        panel.add(header, BorderLayout.NORTH);

        JPanel center = new JPanel();
        center.setOpaque(false);
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));

        // Statistics cards
        JPanel stats = new JPanel(new GridLayout(1, 4, 12, 12));
        stats.setOpaque(false);

        foodMealsValue = new JLabel("0");
        milkValue = new JLabel("0");
        ramadanBoxesValue = new JLabel("0");
        foodItemsValue = new JLabel("0");

        stats.add(createStatCard("Total Food Meals",
                foodMealsValue, new Color(39, 150, 105)));

        stats.add(createStatCard("Milk Liters",
                milkValue, new Color(65, 135, 190)));

        stats.add(createStatCard("Ramadan Boxes",
                ramadanBoxesValue, new Color(205, 151, 53)));

        stats.add(createStatCard("Food Items",
                foodItemsValue, new Color(145, 105, 180)));

        center.add(stats);
        center.add(Box.createVerticalStrut(25));

        // Chart section
        JPanel chartCard = new JPanel(new BorderLayout(10, 10));
        chartCard.setBackground(WHITE);
        chartCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(225, 233, 228)),
                new EmptyBorder(20, 20, 20, 20)));

        JLabel chartTitle = new JLabel("Donation Categories");
        chartTitle.setFont(new Font("Arial", Font.BOLD, 19));
        chartTitle.setForeground(DARK_GREEN);

        JLabel chartSubtitle = new JLabel(
                "Food and milk records; Ramadan shows whether meals are recorded");
        chartSubtitle.setFont(new Font("Arial", Font.PLAIN, 12));
        chartSubtitle.setForeground(Color.GRAY);

        JPanel chartHeading = new JPanel();
        chartHeading.setOpaque(false);
        chartHeading.setLayout(new BoxLayout(chartHeading, BoxLayout.Y_AXIS));
        chartHeading.add(chartTitle);
        chartHeading.add(Box.createVerticalStrut(5));
        chartHeading.add(chartSubtitle);

        chartCard.add(chartHeading, BorderLayout.NORTH);

        chart = new DonationChart();
        chartCard.add(chart, BorderLayout.CENTER);

        center.add(chartCard);

        panel.add(center, BorderLayout.CENTER);

        return panel;
    }


    // Create one statistics card
    private JPanel createStatCard(String title,
                                  JLabel value,
                                  Color accent) {

        JPanel card = new JPanel();
        card.setBackground(WHITE);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(225, 233, 228)),
                new EmptyBorder(18, 15, 18, 15)));

        value.setFont(new Font("Arial", Font.BOLD, 27));
        value.setForeground(accent);

        JLabel name = new JLabel(title);
        name.setFont(new Font("Arial", Font.BOLD, 12));
        name.setForeground(TEXT);

        card.add(name);
        card.add(Box.createVerticalStrut(15));
        card.add(value);

        return card;
    }


    // ================= FOOD SCREEN =================

    private JPanel createFoodScreen() {

        JPanel panel = createPage("Food Meals",
                "Manage grain, fresh and canned food donations.");

        JButton addButton = createActionButton("Add Food Donation");

        addButton.addActionListener(e -> addFoodDonation());

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT));
        actions.setOpaque(false);
        actions.add(addButton);
        panel.add(actions, BorderLayout.SOUTH);

        JTextArea area = createTextArea();
        foodReportArea = area;

        panel.add(new JScrollPane(area), BorderLayout.CENTER);

        JButton refreshButton = createActionButton("Refresh");

        refreshButton.addActionListener(e -> {
            area.setText(getFoodReport());
            refreshDashboard();
        });

        actions.add(refreshButton);

        return panel;
    }


    // ================= RAMADAN SCREEN =================

    private JPanel createRamadanScreen() {

        JPanel panel = createPage("Ramadan Boxes",
                "Track Ramadan meals and calculate donation boxes.");

        JPanel center = new JPanel(new GridLayout(3, 1, 10, 10));
        center.setOpaque(false);

        JLabel mealsLabel = new JLabel("Total Ramadan Meals: 0");
        JLabel boxesLabel = new JLabel("Total Boxes: 0");
        JLabel remainingLabel = new JLabel("Remaining Meals: 0");
        ramadanMealsLabel = mealsLabel;
        ramadanBoxesLabel = boxesLabel;
        ramadanRemainingLabel = remainingLabel;

        mealsLabel.setFont(new Font("Arial", Font.BOLD, 20));
        boxesLabel.setFont(new Font("Arial", Font.BOLD, 20));
        remainingLabel.setFont(new Font("Arial", Font.BOLD, 20));

        center.add(mealsLabel);
        center.add(boxesLabel);
        center.add(remainingLabel);

        panel.add(center, BorderLayout.CENTER);

        JButton addButton = createActionButton("Add Ramadan Meals");

        addButton.addActionListener(e -> addRamadanDonation());

        JButton refreshButton = createActionButton("Refresh");

        refreshButton.addActionListener(e -> {
            updateRamadanLabels(mealsLabel, boxesLabel, remainingLabel);
        });

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttons.setOpaque(false);
        buttons.add(addButton);
        buttons.add(refreshButton);

        panel.add(buttons, BorderLayout.SOUTH);

        updateRamadanLabels(mealsLabel, boxesLabel, remainingLabel);

        return panel;
    }


    // Update Ramadan screen values
    private void updateRamadanLabels(JLabel mealsLabel,
                                     JLabel boxesLabel,
                                     JLabel remainingLabel) {

        int meals = donor.getRamadanMeals();

        RamadanBox box = new RamadanBox();

        mealsLabel.setText("Total Ramadan Meals: " + meals);

        boxesLabel.setText("Total Boxes: "
                + (meals == 0 ? 0 : box.calculateBoxes(meals)));

        remainingLabel.setText("Remaining Meals: "
                + (meals == 0 ? 0 : box.calculateRemainingMeals(meals)));
    }


    // ================= MILK SCREEN =================

    private JPanel createMilkScreen() {

        JPanel panel = createPage("Milk Donations",
                "Track powdered milk donations for children.");

        JTextArea area = createTextArea();
        milkReportArea = area;

        panel.add(new JScrollPane(area), BorderLayout.CENTER);

        JButton addButton = createActionButton("Add Milk Donation");

        addButton.addActionListener(e -> addMilkDonation());

        JButton refreshButton = createActionButton("Refresh");

        refreshButton.addActionListener(e -> {
            area.setText(getMilkReport());
        });

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttons.setOpaque(false);
        buttons.add(addButton);
        buttons.add(refreshButton);

        panel.add(buttons, BorderLayout.SOUTH);

        return panel;
    }


    // ================= PAGE DESIGN =================

    private JPanel createPage(String title, String subtitle) {

        JPanel panel = new JPanel(new BorderLayout(20, 20));
        panel.setBackground(LIGHT_BG);
        panel.setBorder(new EmptyBorder(35, 35, 30, 35));

        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 28));
        titleLabel.setForeground(DARK_GREEN);

        JLabel subtitleLabel = new JLabel(subtitle);
        subtitleLabel.setFont(new Font("Arial", Font.PLAIN, 13));
        subtitleLabel.setForeground(Color.GRAY);

        header.add(titleLabel);
        header.add(Box.createVerticalStrut(7));
        header.add(subtitleLabel);

        panel.add(header, BorderLayout.NORTH);

        return panel;
    }


    private JTextArea createTextArea() {

        JTextArea area = new JTextArea();
        area.setEditable(false);
        area.setFont(new Font("Monospaced", Font.PLAIN, 14));
        area.setForeground(TEXT);
        area.setBackground(WHITE);
        area.setBorder(new EmptyBorder(15, 15, 15, 15));

        return area;
    }


    private JButton createActionButton(String text) {

        JButton button = new JButton(text);
        button.setFont(new Font("Arial", Font.BOLD, 13));
        button.setBackground(GREEN);
        button.setForeground(WHITE);
        button.setFocusPainted(false);
        button.setBorder(new EmptyBorder(12, 18, 12, 18));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        return button;
    }


    // ================= ADD DONATIONS =================

    private void addFoodDonation() {

        try {

            String[] types = {
                    "Grain Food",
                    "Fresh Food",
                    "Canned Food"
            };

            String type = (String) JOptionPane.showInputDialog(
                    this,
                    "Select food type:",
                    "Add Food Donation",
                    JOptionPane.QUESTION_MESSAGE,
                    null,
                    types,
                    types[0]);

            if (type == null) return;

            String name = JOptionPane.showInputDialog(
                    this, "Enter food name:");

            if (name == null) return;

            String quantityText = JOptionPane.showInputDialog(
                    this, "Enter quantity:");

            if (quantityText == null) return;

            double quantity = Double.parseDouble(quantityText);

            FoodItem item;

            if (type.equals("Grain Food")) {
                item = new GrainFood(name, quantity);

            } else if (type.equals("Fresh Food")) {
                item = new FreshFood(name, quantity);

            } else {
                item = new CannedFood(name, quantity);
            }

            service.addFood(item);

            JOptionPane.showMessageDialog(this,
                    "Food donation added successfully!");

            refreshDashboard();

        } catch (NumberFormatException e) {

            showError("Please enter a valid number.");

        } catch (IllegalArgumentException e) {

            showError(e.getMessage());
        }
    }


    private void addMilkDonation() {

        try {

            String text = JOptionPane.showInputDialog(
                    this, "Enter powdered milk quantity in kg:");

            if (text == null) return;

            double quantity = Double.parseDouble(text);

            MilkDonation milk = new MilkDonation(quantity);

            service.addMilk(milk);

            JOptionPane.showMessageDialog(this,
                    "Milk donation added successfully!\n"
                            + "Prepared Milk: "
                            + milk.calculateLiters() + " liters");

            refreshDashboard();

        } catch (NumberFormatException e) {

            showError("Please enter a valid number.");

        } catch (IllegalArgumentException e) {

            showError(e.getMessage());
        }
    }


    private void addRamadanDonation() {

        try {

            String text = JOptionPane.showInputDialog(
                    this, "Enter total number of meals:");

            if (text == null) return;

            int meals = Integer.parseInt(text);

            RamadanBox box = new RamadanBox();

            // Validate the number of meals
            int boxes = box.calculateBoxes(meals);
            int remaining = box.calculateRemainingMeals(meals);

            service.addRamadan(meals);

            JOptionPane.showMessageDialog(this,
                    "Ramadan donation added!\n"
                            + "Boxes: " + boxes
                            + "\nRemaining meals: " + remaining);

            refreshDashboard();

        } catch (NumberFormatException e) {

            showError("Please enter a whole number.");

        } catch (IllegalArgumentException e) {

            showError(e.getMessage());
        }
    }


    // ================= REPORTS =================

    private String getFoodReport() {

        StringBuilder report = new StringBuilder();

        report.append("FOOD DONATIONS\n");
        report.append("========================\n\n");

        if (donor.getDonations().isEmpty()) {
            report.append("No food donations yet.");
        } else {

            for (FoodItem item : donor.getDonations()) {
                report.append(item).append("\n\n");
            }

            report.append("Total Meals: ")
                    .append(donor.calculateTotalMeals());
        }

        return report.toString();
    }


    private String getMilkReport() {

        StringBuilder report = new StringBuilder();

        report.append("MILK DONATIONS\n");
        report.append("========================\n\n");

        if (donor.getMilkDonations().isEmpty()) {
            report.append("No milk donations yet.");
        } else {

            for (MilkDonation milk : donor.getMilkDonations()) {
                report.append("Powdered Milk: ")
                        .append(milk.getPowderQuantity())
                        .append(" kg\n");

                report.append("Prepared Milk: ")
                        .append(milk.calculateLiters())
                        .append(" liters\n\n");
            }

            report.append("Total Milk: ")
                    .append(donor.calculateTotalMilk())
                    .append(" liters");
        }

        return report.toString();
    }


    // ================= STATISTICS =================

    private void refreshDashboard() {

        setTitle("FoodCare - Donation Tracker" + (service.hasUnsavedChanges() ? " *" : ""));
        if (reportPreview != null) reportPreview.setText(service.report());
        if (manager != null) manager.refresh();
        if (profileSummary != null) profileSummary.setText("Donor: " + donor.getDonorName() + "  |  Destination: " + donor.getDestination());
        if (foodReportArea != null) foodReportArea.setText(getFoodReport());
        if (milkReportArea != null) milkReportArea.setText(getMilkReport());
        if (ramadanMealsLabel != null) {
            updateRamadanLabels(ramadanMealsLabel, ramadanBoxesLabel, ramadanRemainingLabel);
        }
        if (foodMealsValue == null) return;

        foodMealsValue.setText(
                String.valueOf(donor.calculateTotalMeals()));

        milkValue.setText(
                String.valueOf(donor.calculateTotalMilk()));

        int meals = donor.getRamadanMeals();

        RamadanBox box = new RamadanBox();

        ramadanBoxesValue.setText(
                String.valueOf(meals == 0 ? 0 : box.calculateBoxes(meals)));

        foodItemsValue.setText(
                String.valueOf(donor.getDonations().size()));

        if (chart != null) {
            chart.repaint();
        }
    }


    // ================= SAVE AND LOAD =================

    private void saveDonations() {

        try {
            service.save();
            refreshDashboard();

            JOptionPane.showMessageDialog(this,
                    "Donations saved successfully!");

        } catch (Exception e) {
            showError(e.getMessage());
        }
    }


    private void loadDonations() {

        try {
            if (service.hasUnsavedChanges() && JOptionPane.showConfirmDialog(this,
                    "Loading will replace unsaved changes. Continue?", "Load saved donations",
                    JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
            service.load();

            refreshDashboard();

            JOptionPane.showMessageDialog(this,
                    "Donations loaded. Dashboard updated.");

        } catch (Exception e) {
            showError(e.getMessage());
        }
    }


    private JPanel createProfileScreen() {
        JPanel panel = createPage("Donor Profile", "Update the donor and destination for this collection of donations.");
        profileSummary = new JLabel(); profileSummary.setFont(new Font("Arial", Font.BOLD, 18));
        panel.add(profileSummary, BorderLayout.CENTER);
        JButton edit = createActionButton("Edit Donor Profile");
        edit.addActionListener(e -> {
            JTextField name = new JTextField(donor.getDonorName());
            JTextField destination = new JTextField(donor.getDestination().getDestinationName());
            JPanel form = new JPanel(new GridLayout(0,2,10,10));
            form.add(new JLabel("Donor name")); form.add(name);
            form.add(new JLabel("Destination")); form.add(destination);
            if (JOptionPane.showConfirmDialog(this,form,"Donor Profile",JOptionPane.OK_CANCEL_OPTION,JOptionPane.PLAIN_MESSAGE) == JOptionPane.OK_OPTION) {
                try { service.updateProfile(name.getText(),destination.getText()); refreshDashboard(); }
                catch (IllegalArgumentException ex) { showError(ex.getMessage()); }
            }
        });
        panel.add(edit, BorderLayout.SOUTH); return panel;
    }

    private JPanel createReportsScreen() {
        JPanel panel = createPage("Reports & Export", "Preview a report, then export a UTF-8 text file.");
        JTextArea report = createTextArea();
        reportPreview = report;
        report.setText(service.report());
        panel.add(new JScrollPane(report), BorderLayout.CENTER);
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT)); actions.setOpaque(false);
        JButton preview = createActionButton("Refresh Preview");
        preview.addActionListener(e -> report.setText(service.report()));
        JButton export = createActionButton("Export Report");
        export.addActionListener(e -> {
            JFileChooser chooser = new JFileChooser(); chooser.setSelectedFile(new java.io.File("FoodCare-report.txt"));
            if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
            java.nio.file.Path path = chooser.getSelectedFile().toPath();
            if (java.nio.file.Files.exists(path) && JOptionPane.showConfirmDialog(this,
                    "Replace the existing report?", "Export Report", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
            try {
                java.nio.file.Files.write(path, service.report().getBytes(java.nio.charset.StandardCharsets.UTF_8));
                report.setText(service.report());
                JOptionPane.showMessageDialog(this,"Report exported to " + path.toAbsolutePath());
            } catch (java.io.IOException ex) { showError(ex.getMessage()); }
        });
        actions.add(preview); actions.add(export); panel.add(actions, BorderLayout.SOUTH);
        return panel;
    }

    // ================= ERROR MESSAGE =================

    private void showError(String message) {

        JOptionPane.showMessageDialog(this,
                message,
                "Input Error",
                JOptionPane.ERROR_MESSAGE);
    }


    // ================= DONATION CHART =================

    private class DonationChart extends JPanel {

        public DonationChart() {
            setBackground(WHITE);
            setPreferredSize(new Dimension(500, 300));
        }

        @Override
        protected void paintComponent(Graphics g) {

            super.paintComponent(g);

            Graphics2D g2 = (Graphics2D) g.create();

            g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);

            int[] values = {
                    donor.getDonations().size(),
                    donor.getMilkDonations().size(),
                    donor.getRamadanMeals() > 0 ? 1 : 0
            };

            String[] names = {
                    "Food",
                    "Milk",
                    "Ramadan"
            };

            Color[] colors = {
                    GREEN,
                    new Color(65, 135, 190),
                    new Color(205, 151, 53)
            };

            int max = Math.max(1,
                    Math.max(values[0],
                            Math.max(values[1], values[2])));

            int baseY = getHeight() - 55;
            int chartHeight = getHeight() - 100;
            int barWidth = 75;
            int gap = 65;

            int totalWidth = values.length * barWidth
                    + (values.length - 1) * gap;

            int startX = (getWidth() - totalWidth) / 2;

            g2.setColor(new Color(225, 233, 228));
            g2.drawLine(25, baseY, getWidth() - 25, baseY);

            for (int i = 0; i < values.length; i++) {

                int barHeight = values[i] * chartHeight / max;

                if (values[i] > 0) {
                    barHeight = Math.max(8, barHeight);
                }

                int x = startX + i * (barWidth + gap);
                int y = baseY - barHeight;

                g2.setColor(colors[i]);
                g2.fillRoundRect(x, y, barWidth, barHeight, 15, 15);

                g2.setColor(TEXT);
                g2.setFont(new Font("Arial", Font.BOLD, 15));

                String value = String.valueOf(values[i]);

                FontMetrics fm = g2.getFontMetrics();

                g2.drawString(value,
                        x + (barWidth - fm.stringWidth(value)) / 2,
                        y - 10);

                g2.setFont(new Font("Arial", Font.BOLD, 13));

                g2.drawString(names[i],
                        x + 15,
                        baseY + 25);
            }

            g2.dispose();
        }
    }
}

