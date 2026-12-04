package LabManagementSystem;

import java.awt.*;
import java.awt.geom.*;
import java.util.*;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

public class Main extends JFrame {

    private static final String USERNAME = "admin";
    private static final String PASSWORD = "admin123";

    private final EquipmentManager equipmentManager = new EquipmentManager();
    private final BorrowingManager borrowingManager = new BorrowingManager(equipmentManager);
    private final TransactionManager transactionManager = borrowingManager.getTransactionManager();
    private final FileManager fileManager = new FileManager();

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel mainPanel = new JPanel(cardLayout);

    private final Color NAVY = new Color(43, 62, 86);
    private final Color BLUE = new Color(126, 153, 184);
    private final Color PALE_BLUE = new Color(194, 222, 233);
    private final Color TEXT = new Color(35, 45, 58);
    private final Color SELECTED_BLUE = new Color(43, 62, 86);

    private String currentStudentName = "";
private String currentStudentID = "";

    // PERSONNEL DASHBOARD DATA
    private DefaultTableModel pendingDashboardModel;
    private DefaultTableModel borrowedDashboardModel;
    private DefaultTableModel recentDashboardModel;

    private JLabel availableUnitsValue;
    private JLabel fullyBorrowedValue;
    private JLabel lowStockValue;

    public Main() {
        UIManager.put("ComboBox.selectionBackground", NAVY);
        UIManager.put("ComboBox.selectionForeground", Color.WHITE);
        UIManager.put("Table.selectionBackground", NAVY);
        UIManager.put("Table.selectionForeground", Color.WHITE);
        loadData();

        setTitle("Chemistry Laboratory Equipment Management System");
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setSize(1180, 760);
        setMinimumSize(new Dimension(950, 620));
        setLocationRelativeTo(null);

        mainPanel.add(createWelcomeScreen(), "WELCOME");
        mainPanel.add(createRoleScreen(), "ROLE");
        mainPanel.add(createStudentDashboard(), "STUDENT");
        mainPanel.add(createPersonnelDashboard(), "PERSONNEL");

        setContentPane(mainPanel);
        showScreen("WELCOME");

        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                int answer = JOptionPane.showConfirmDialog(
                        Main.this,
                        "Are you sure you want to exit the system?",
                        "Exit System",
                        JOptionPane.YES_NO_OPTION);
                if (answer == JOptionPane.YES_OPTION) {
                    saveData();
                    dispose();
                    System.exit(0);
                }
            }
        });
    }

    private void loadData() {
        fileManager.loadEquipment(equipmentManager);
        fileManager.loadRequests(borrowingManager);
        fileManager.loadTransactions(borrowingManager);
    }

    private void saveData() {
        fileManager.saveEquipment(equipmentManager);
        fileManager.saveRequests(borrowingManager);
        fileManager.saveTransactions(transactionManager);
    }

    private void showScreen(String name) {
        cardLayout.show(mainPanel, name);

        if ("PERSONNEL".equals(name)) {
            refreshPersonnelDashboard();
        }
    }

    private JPanel pagePanel() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBackground(PALE_BLUE);
        panel.setBorder(new EmptyBorder(22, 25, 22, 25));
        return panel;
    }

    private JLabel heading(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("SansSerif", Font.BOLD, 25));
        label.setForeground(NAVY);
        return label;
    }

    private JButton button(String text) {
        JButton b = new JButton(text);
        b.setFont(new Font("SansSerif", Font.BOLD, 13));
        b.setFocusPainted(false);
        b.setBackground(NAVY);
        b.setForeground(Color.WHITE);
        b.setOpaque(true);
        b.setContentAreaFilled(true);
        b.setBorderPainted(false);
        b.setBorder(new EmptyBorder(10, 16, 10, 16));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    private JButton secondaryButton(String text) {
        JButton b = new JButton(text);
        b.setFont(new Font("SansSerif", Font.PLAIN, 13));
        b.setFocusPainted(false);
        b.setBackground(Color.WHITE);
        b.setForeground(NAVY);
        b.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(190, 207, 221)),
                new EmptyBorder(9, 14, 9, 14)));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    private JLabel fieldLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("SansSerif", Font.BOLD, 12));
        label.setForeground(TEXT);
        return label;
    }

    private JTextField textField(int columns) {
        JTextField field = new JTextField(columns);
        field.setFont(new Font("SansSerif", Font.PLAIN, 13));
        field.setMargin(new Insets(7, 8, 7, 8));
        return field;
    }

    private void styleComboBox(JComboBox<?> combo) {
        combo.setFont(new Font("SansSerif", Font.PLAIN, 13));
        combo.setBackground(Color.WHITE);
        combo.setForeground(TEXT);
        combo.setFocusable(true);
        combo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(
                    JList<?> list, Object value, int index,
                    boolean isSelected, boolean cellHasFocus) {
                JLabel label = (JLabel) super.getListCellRendererComponent(
                        list, value, index, isSelected, cellHasFocus);
                label.setOpaque(true);
                label.setBorder(new EmptyBorder(6, 8, 6, 8));
                if (isSelected) {
                    label.setBackground(SELECTED_BLUE);
                    label.setForeground(Color.WHITE);
                } else {
                    label.setBackground(Color.WHITE);
                    label.setForeground(TEXT);
                }
                return label;
            }
        });
    }

    private DefaultTableModel tableModel(String... columns) {
        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    private JTable styledTable(DefaultTableModel model) {
        JTable table = new JTable(model);
        table.setFont(new Font("SansSerif", Font.PLAIN, 12));
        table.setRowHeight(27);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setSelectionBackground(SELECTED_BLUE);
        table.setSelectionForeground(Color.WHITE);
        table.setGridColor(new Color(190, 202, 214));
        table.setShowGrid(true);
        table.setIntercellSpacing(new Dimension(1, 1));
        table.setBackground(Color.WHITE);
        table.setForeground(TEXT);
        table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
        table.getTableHeader().setBackground(new Color(224, 235, 245));
        table.getTableHeader().setForeground(NAVY);
        table.setFillsViewportHeight(true);
        return table;
    }

    private JScrollPane scroll(JTable table) {
        JScrollPane pane = new JScrollPane(table);
        pane.setBorder(BorderFactory.createLineBorder(new Color(215, 226, 236)));
        return pane;
    }

    private JPanel whiteCard() {
        JPanel panel = new JPanel();
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 230, 238)),
                new EmptyBorder(14, 14, 14, 14)));
        return panel;
    }

    private class WelcomeBackgroundPanel extends JPanel {
        WelcomeBackgroundPanel() {
            setLayout(new BorderLayout());
            setOpaque(true);
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            Graphics2D g = (Graphics2D) graphics.create();
            int w = getWidth();
            int h = getHeight();

            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            g.setPaint(new GradientPaint(0, 0, new Color(218, 233, 241),
                    w, h, new Color(157, 190, 209)));
            g.fillRect(0, 0, w, h);

            g.setColor(new Color(255, 255, 255, 34));
            g.fillOval(w - 390, -150, 520, 520);
            g.fillOval(-180, h - 250, 430, 430);
            g.setColor(new Color(47, 88, 116, 18));
            g.fillOval(w - 250, h - 180, 340, 340);

            g.setStroke(new BasicStroke(1.5f));
            g.setColor(new Color(47, 88, 116, 30));
            double r = 38;
            double hx = Math.sqrt(3) * r;
            double bx = w * 0.04;
            double by = h - 60;
            drawHexagon(g, bx, by, r);
            drawHexagon(g, bx + hx, by, r);
            drawHexagon(g, bx + hx / 2, by - 1.5 * r, r);
            drawHexagon(g, bx + hx * 1.5, by - 1.5 * r, r);

            double[][] atoms = {
                    { w - 270, h - 70 }, { w - 225, h - 98 },
                    { w - 175, h - 72 }, { w - 130, h - 100 }
            };
            g.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.setColor(new Color(47, 88, 116, 45));
            for (int i = 0; i < atoms.length - 1; i++) {
                g.draw(new Line2D.Double(atoms[i][0], atoms[i][1],
                        atoms[i + 1][0], atoms[i + 1][1]));
            }
            for (double[] a : atoms) {
                g.setColor(new Color(255, 255, 255, 90));
                g.fill(new Ellipse2D.Double(a[0] - 7, a[1] - 7, 14, 14));
                g.setColor(new Color(47, 88, 116, 60));
                g.draw(new Ellipse2D.Double(a[0] - 7, a[1] - 7, 14, 14));
            }

            g.dispose();
        }
    }

    private void drawHexagon(Graphics2D g, double cx, double cy, double r) {
        Path2D hex = new Path2D.Double();
        for (int i = 0; i < 6; i++) {
            double angle = Math.toRadians(60 * i - 90);
            double x = cx + r * Math.cos(angle);
            double y = cy + r * Math.sin(angle);
            if (i == 0)
                hex.moveTo(x, y);
            else
                hex.lineTo(x, y);
        }
        hex.closePath();
        g.draw(hex);
    }

    private void drawVessel(Graphics2D g, Shape vessel, double liquidTop,
            double bottom, Color liquidTopColor, Color liquidBottomColor) {
        g.setColor(new Color(255, 255, 255, 95));
        g.fill(vessel);

        Shape oldClip = g.getClip();
        g.clip(vessel);
        g.setPaint(new GradientPaint(0, (float) liquidTop, liquidTopColor,
                0, (float) bottom, liquidBottomColor));
        g.fill(new Rectangle2D.Double(0, liquidTop, 4000, bottom - liquidTop + 50));
        g.setColor(new Color(255, 255, 255, 150));
        g.setStroke(new BasicStroke(1.5f));
        g.draw(new Line2D.Double(0, liquidTop, 4000, liquidTop));
        g.setClip(oldClip);

        g.setColor(new Color(36, 74, 98, 200));
        g.setStroke(new BasicStroke(2.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(vessel);
    }

    private class LabIllustrationPanel extends JPanel {
        LabIllustrationPanel() {
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();
            double u = Math.min(w, h) / 130.0;
            double cx = w / 2.0;
            double cy = h / 2.0 + 6 * u;

            g.setColor(new Color(255, 255, 255, 70));
            g.fill(new Ellipse2D.Double(cx - 45 * u, cy - 45 * u, 90 * u, 90 * u));
            g.setColor(new Color(255, 255, 255, 110));
            g.setStroke(new BasicStroke(1.5f));
            g.draw(new Ellipse2D.Double(cx - 53 * u, cy - 53 * u, 106 * u, 106 * u));

            double top = cy - 38 * u;
            double base = top + 72 * u;

            g.setColor(new Color(36, 74, 98, 90));
            g.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.draw(new Line2D.Double(cx - 50 * u, base + 2 * u, cx + 50 * u, base + 2 * u));

            Path2D flask = new Path2D.Double();
            flask.moveTo(cx - 7 * u, top);
            flask.lineTo(cx - 7 * u, top + 24 * u);
            flask.lineTo(cx - 28 * u, top + 64 * u);
            flask.quadTo(cx - 30 * u, top + 72 * u, cx - 22 * u, top + 72 * u);
            flask.lineTo(cx + 22 * u, top + 72 * u);
            flask.quadTo(cx + 30 * u, top + 72 * u, cx + 28 * u, top + 64 * u);
            flask.lineTo(cx + 7 * u, top + 24 * u);
            flask.lineTo(cx + 7 * u, top);
            flask.closePath();
            drawVessel(g, flask, top + 48 * u, base,
                    new Color(110, 196, 186, 215), new Color(46, 117, 140, 235));

            g.setColor(new Color(255, 255, 255, 200));
            g.fill(new RoundRectangle2D.Double(cx - 9 * u, top - 2 * u, 18 * u, 4 * u, 2 * u, 2 * u));
            g.setColor(new Color(36, 74, 98, 200));
            g.setStroke(new BasicStroke(2.2f));
            g.draw(new RoundRectangle2D.Double(cx - 9 * u, top - 2 * u, 18 * u, 4 * u, 2 * u, 2 * u));

            g.setColor(new Color(255, 255, 255, 140));
            g.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.draw(new Line2D.Double(cx - 4.5 * u, top + 4 * u, cx - 4.5 * u, top + 20 * u));

            bubble(g, cx - 9 * u, top + 62 * u, 2.2 * u);
            bubble(g, cx + 7 * u, top + 57 * u, 1.5 * u);
            bubble(g, cx + 13 * u, top + 65 * u, 1.1 * u);
            bubble(g, cx - 1 * u, top + 67 * u, 1.3 * u);

            bubble(g, cx + 3 * u, top - 8 * u, 1.7 * u);
            bubble(g, cx - 3 * u, top - 15 * u, 1.2 * u);
            bubble(g, cx + 4 * u, top - 22 * u, 0.9 * u);

            double bkx = cx + 26 * u;
            double bkw = 22 * u;
            double bkh = 28 * u;
            double bky = base - bkh;
            Path2D beaker = new Path2D.Double();
            beaker.moveTo(bkx - 1 * u, bky);
            beaker.lineTo(bkx, base - 2 * u);
            beaker.quadTo(bkx, base, bkx + 2 * u, base);
            beaker.lineTo(bkx + bkw - 2 * u, base);
            beaker.quadTo(bkx + bkw, base, bkx + bkw, base - 2 * u);
            beaker.lineTo(bkx + bkw + 1 * u, bky);
            drawVessel(g, beaker, bky + 12 * u, base,
                    new Color(150, 198, 230, 200), new Color(88, 140, 190, 225));
            g.setColor(new Color(36, 74, 98, 150));
            g.setStroke(new BasicStroke(1.5f));
            for (int i = 0; i < 3; i++) {
                double my = bky + (6 + i * 7) * u;
                g.draw(new Line2D.Double(bkx + bkw - 6 * u, my, bkx + bkw - 1.5 * u, my));
            }

            double tw = 6 * u;
            double th = 40 * u;
            double ty = base - th;
            double t1x = cx - 44 * u;
            double t2x = cx - 35 * u;
            drawVessel(g, testTube(t1x, ty, tw, th), ty + 16 * u, base,
                    new Color(240, 196, 110, 215), new Color(212, 150, 70, 235));
            drawVessel(g, testTube(t2x, ty + 6 * u, tw, th - 6 * u), ty + 22 * u, base,
                    new Color(120, 205, 192, 215), new Color(60, 140, 150, 235));

            g.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.setColor(new Color(47, 88, 116, 120));
            drawHexagon(g, cx + 38 * u, cy - 40 * u, 7 * u);
            g.draw(new Ellipse2D.Double(cx + 38 * u - 3.8 * u, cy - 40 * u - 3.8 * u, 7.6 * u, 7.6 * u));
            g.setColor(new Color(47, 88, 116, 85));
            drawHexagon(g, cx - 42 * u, cy - 26 * u, 4.2 * u);

            g.dispose();
        }

        private Shape testTube(double x, double y, double wd, double ht) {
            Area tube = new Area(new Rectangle2D.Double(x, y, wd, ht - wd / 2));
            tube.add(new Area(new Ellipse2D.Double(x, y + ht - wd, wd, wd)));
            return tube;
        }

        private void bubble(Graphics2D g, double x, double y, double r) {
            g.setColor(new Color(255, 255, 255, 120));
            g.fill(new Ellipse2D.Double(x - r, y - r, r * 2, r * 2));
            g.setColor(new Color(36, 74, 98, 90));
            g.setStroke(new BasicStroke(1.2f));
            g.draw(new Ellipse2D.Double(x - r, y - r, r * 2, r * 2));
        }
    }

    private JPanel createWelcomeScreen() {
        WelcomeBackgroundPanel panel = new WelcomeBackgroundPanel();
        panel.setBorder(new EmptyBorder(18, 28, 18, 28));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JPanel brand = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        brand.setOpaque(false);

        JLabel logo = new JLabel("\u2697");
        logo.setFont(new Font("SansSerif", Font.PLAIN, 27));
        logo.setForeground(new Color(31, 68, 94));

        JLabel brandName = new JLabel("CHEM LAB  |  EQUIPMENT MANAGEMENT");
        brandName.setFont(new Font("SansSerif", Font.BOLD, 13));
        brandName.setForeground(new Color(36, 66, 87));

        brand.add(logo);
        brand.add(brandName);
        header.add(brand, BorderLayout.WEST);

        JLabel version = new JLabel("LABORATORY RESOURCE SYSTEM");
        version.setFont(new Font("SansSerif", Font.BOLD, 10));
        version.setForeground(new Color(74, 105, 125));
        header.add(version, BorderLayout.EAST);

        JPanel intro = new JPanel();
        intro.setOpaque(false);
        intro.setLayout(new BoxLayout(intro, BoxLayout.Y_AXIS));
        intro.setPreferredSize(new Dimension(400, 480));
        intro.setMinimumSize(new Dimension(360, 320));

        JLabel eyebrow = new JLabel("WELCOME");
        eyebrow.setFont(new Font("SansSerif", Font.BOLD, 13));
        eyebrow.setForeground(new Color(52, 111, 145));
        eyebrow.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel productName = new JLabel("LabTrack");
        productName.setFont(new Font("Freestyle Script", Font.PLAIN, 75));
        productName.setForeground(new Color(29, 57, 78));
        productName.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel title1 = new JLabel("Chemistry Laboratory");
        JLabel title2 = new JLabel("Equipment");
        JLabel title3 = new JLabel("Management System");
        Font titleFont = new Font("SansSerif", Font.BOLD, 28);
        for (JLabel label : new JLabel[] { title1, title2, title3 }) {
            label.setFont(titleFont);
            label.setForeground(new Color(29, 57, 78));
            label.setAlignmentX(Component.LEFT_ALIGNMENT);
        }

        JLabel description = new JLabel(
                "<html>Manage laboratory equipment, borrowing requests,<br>"
                        + "returns, and inventory records in one place.</html>");
        description.setFont(new Font("SansSerif", Font.PLAIN, 14));
        description.setForeground(new Color(69, 96, 114));
        description.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel accent = new JPanel();
        accent.setBackground(new Color(52, 111, 145));
        accent.setPreferredSize(new Dimension(56, 4));
        accent.setMaximumSize(new Dimension(56, 4));
        accent.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel featureLine = new JLabel("INVENTORY  \u2022  BORROWING  \u2022  TRANSACTIONS");
        featureLine.setFont(new Font("SansSerif", Font.BOLD, 10));
        featureLine.setForeground(new Color(63, 112, 139));
        featureLine.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton continueButton = button("GET STARTED   \u2192");
        continueButton.setFont(new Font("SansSerif", Font.BOLD, 14));
        continueButton.setBackground(new Color(35, 76, 105));
        continueButton.setForeground(Color.WHITE);
        continueButton.setBorder(new EmptyBorder(14, 27, 14, 27));
        continueButton.setFocusPainted(false);
        continueButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        continueButton.addActionListener(e -> showScreen("ROLE"));

        intro.add(Box.createVerticalGlue());
        intro.add(eyebrow);
        intro.add(Box.createVerticalStrut(16));
        intro.add(productName);
        intro.add(Box.createVerticalStrut(2));
        intro.add(title1);
        intro.add(title2);
        intro.add(title3);
        intro.add(Box.createVerticalStrut(20));
        intro.add(description);
        intro.add(Box.createVerticalStrut(22));
        intro.add(accent);
        intro.add(Box.createVerticalStrut(16));
        intro.add(featureLine);
        intro.add(Box.createVerticalStrut(28));
        intro.add(continueButton);
        intro.add(Box.createVerticalGlue());

        LabIllustrationPanel illustration = new LabIllustrationPanel();
        illustration.setPreferredSize(new Dimension(480, 480));
        illustration.setMinimumSize(new Dimension(320, 320));

        JPanel cluster = new JPanel(new GridBagLayout());
        cluster.setOpaque(false);

        GridBagConstraints c = new GridBagConstraints();
        c.gridy = 0;
        c.weightx = 0;
        c.weighty = 1;
        c.fill = GridBagConstraints.BOTH;

        c.gridx = 0;
        c.insets = new Insets(0, 0, 0, 40);
        cluster.add(intro, c);

        c.gridx = 1;
        c.insets = new Insets(0, 0, 0, 0);
        cluster.add(illustration, c);

        JPanel main = new JPanel(new GridBagLayout());
        main.setOpaque(false);
        main.add(cluster, new GridBagConstraints());

        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        JLabel footerText = new JLabel(
                "CHEMISTRY LABORATORY EQUIPMENT MANAGEMENT SYSTEM",
                SwingConstants.CENTER);
        footerText.setFont(new Font("SansSerif", Font.BOLD, 9));
        footerText.setForeground(new Color(73, 103, 121));
        footer.add(footerText, BorderLayout.CENTER);

        panel.add(header, BorderLayout.NORTH);
        panel.add(main, BorderLayout.CENTER);
        panel.add(footer, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel createRoleScreen() {
        WelcomeBackgroundPanel panel = new WelcomeBackgroundPanel();
        panel.setLayout(new GridBagLayout());

        JPanel card = whiteCard();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setPreferredSize(new Dimension(650, 390));

        JLabel title = heading("CONTINUE AS");
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitle = new JLabel("Select how you want to access the system.");
        subtitle.setForeground(Color.GRAY);
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel choices = new JPanel(new GridLayout(1, 2, 18, 0));
        choices.setOpaque(false);
        choices.setBorder(new EmptyBorder(25, 5, 20, 5));

        JPanel studentCard = roleCard("STUDENT",
                "Browse available equipment and submit borrowing requests.");
        JPanel personnelCard = roleCard("LABORATORY PERSONNEL",
                "Manage equipment, borrowing requests, and returns.");

        JButton studentButton = button("Continue");
        studentButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        studentButton.addActionListener(e -> showScreen("STUDENT"));

        JButton personnelButton = button("Continue");
        personnelButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        personnelButton.addActionListener(e -> personnelLogin());

        studentCard.add(studentButton);
        personnelCard.add(personnelButton);
        choices.add(studentCard);
        choices.add(personnelCard);

        JButton back = secondaryButton("Back");
        back.setAlignmentX(Component.CENTER_ALIGNMENT);
        back.addActionListener(e -> showScreen("WELCOME"));

        card.add(Box.createVerticalGlue());
        card.add(title);
        card.add(Box.createVerticalStrut(8));
        card.add(subtitle);
        card.add(choices);
        card.add(back);
        card.add(Box.createVerticalGlue());

        panel.add(card);
        return panel;
    }

    private JPanel roleCard(String title, String description) {
        JPanel card = whiteCard();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

        JLabel role = new JLabel(title);
        role.setFont(new Font("SansSerif", Font.BOLD, 16));
        role.setForeground(NAVY);
        role.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel desc = new JLabel("<html><div style='text-align:center;width:210px'>"
                + description + "</div></html>");
        desc.setFont(new Font("SansSerif", Font.PLAIN, 12));
        desc.setForeground(Color.GRAY);
        desc.setAlignmentX(Component.CENTER_ALIGNMENT);

        card.add(Box.createVerticalGlue());
        card.add(role);
        card.add(Box.createVerticalStrut(12));
        card.add(desc);
        card.add(Box.createVerticalStrut(20));
        return card;
    }

    private JPanel createStudentDashboard() {
        JPanel page = pagePanel();

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(heading("Student Dashboard"), BorderLayout.WEST);
        JButton switchRole = secondaryButton("Switch Role");
        switchRole.addActionListener(e -> showScreen("ROLE"));
        top.add(switchRole, BorderLayout.EAST);
        page.add(top, BorderLayout.NORTH);

        JPanel content = new JPanel(new GridLayout(1, 2, 15, 0));
        content.setOpaque(false);

        JPanel inventoryPanel = whiteCard();
        inventoryPanel.setLayout(new BorderLayout(8, 8));
        JLabel inventoryTitle = heading("Available Equipment");
        inventoryTitle.setFont(new Font("SansSerif", Font.BOLD, 19));

        JTextField search = textField(20);
        search.setToolTipText("Search equipment ID or name");
        DefaultTableModel inventoryModel = tableModel(
                "Equipment ID", "Equipment Name", "Category", "Available");
        JTable inventoryTable = styledTable(inventoryModel);
        inventoryTable.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
<<<<<<< HEAD
                if (e.getClickCount() != 1)
                    return;
=======
                if (e.getClickCount() != 1) return;
>>>>>>> f77c48cfa120119a427e1dde3cce8464f088e186

                int row = inventoryTable.getSelectedRow();

                if (row >= 0) {
                    int modelRow = inventoryTable.convertRowIndexToModel(row);
                    String equipmentID = inventoryModel.getValueAt(modelRow, 0).toString();

                    Equipment equipment = equipmentManager.searchEquipment(equipmentID);

                    if (equipment != null) {
                        showEquipmentDetails(equipment);
                    }
                }
            }
        });

        JPanel inventoryTop = new JPanel(new BorderLayout(5, 8));
        inventoryTop.setOpaque(false);
        inventoryTop.add(inventoryTitle, BorderLayout.NORTH);
        inventoryTop.add(search, BorderLayout.SOUTH);

        inventoryPanel.add(inventoryTop, BorderLayout.NORTH);
        inventoryPanel.add(scroll(inventoryTable), BorderLayout.CENTER);

        JPanel right = new JPanel();
        right.setOpaque(false);
        right.setLayout(new BoxLayout(right, BoxLayout.Y_AXIS));

        JPanel requestForm = whiteCard();
        requestForm.setLayout(new BoxLayout(requestForm, BoxLayout.Y_AXIS));

        JPanel formContent = new JPanel();
        formContent.setLayout(new BoxLayout(formContent, BoxLayout.Y_AXIS));
        formContent.setOpaque(false);
        formContent.setAlignmentX(Component.CENTER_ALIGNMENT);

        formContent.setMaximumSize(new Dimension(500, Integer.MAX_VALUE));

        JLabel requestTitle = heading("Borrowing Request");
        requestTitle.setFont(new Font("SansSerif", Font.BOLD, 19));
        requestTitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        JTextField studentNameField = textField(20);
        JTextField studentIDField = textField(20);
        JComboBox<String> equipmentChoice = new JComboBox<>();
        styleComboBox(equipmentChoice);
        JTextField otherNameField = textField(20);
        otherNameField.setToolTipText("Enter equipment name if OTHER is selected");
        JTextField quantityField = textField(8);
        quantityField.setToolTipText("Enter requested quantity");
        DefaultTableModel selectedModel = tableModel("Equipment", "Quantity", "Type");
        JTable selectedTable = styledTable(selectedModel);
        selectedTable.setPreferredScrollableViewportSize(new Dimension(450, 180));
        JScrollPane selectedScroll = scroll(selectedTable);
        selectedScroll.setPreferredSize(new Dimension(500, 205));
        selectedScroll.setMinimumSize(new Dimension(100, 160));
        List<BorrowRequestItem> selectedItems = new ArrayList<>();

        requestForm.add(requestTitle);
        requestForm.add(Box.createVerticalStrut(15));

        formContent.add(centeredFieldLabel("Student Name"));
        formContent.add(studentNameField);
        formContent.add(Box.createVerticalStrut(7));

        formContent.add(centeredFieldLabel("Student ID"));
        formContent.add(studentIDField);
        formContent.add(Box.createVerticalStrut(7));

        formContent.add(centeredFieldLabel("Select Equipment"));
        formContent.add(equipmentChoice);
        formContent.add(Box.createVerticalStrut(7));

        formContent.add(centeredFieldLabel("Quantity"));
        formContent.add(quantityField);
        formContent.add(Box.createVerticalStrut(7));

        formContent.add(centeredFieldLabel("Other Equipment"));
        formContent.add(otherNameField);
        formContent.add(Box.createVerticalStrut(10));

        JPanel addRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        addRow.setOpaque(false);
        JButton addItem = button("+ Add to Request");
        addRow.add(addItem);
        formContent.add(addRow);

        formContent.add(Box.createVerticalStrut(12));

        formContent.add(centeredFieldLabel("Selected Equipment"));
        formContent.add(selectedScroll);
        formContent.add(Box.createVerticalStrut(10));

        JPanel actionRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 0));
        actionRow.setOpaque(false);

        JButton removeItem = secondaryButton("Remove Selected");
        JButton submit = button("Submit Request");

        actionRow.add(removeItem);
        actionRow.add(submit);

        formContent.add(actionRow);

        requestForm.add(formContent);

        equipmentChoice.addItem("-- Select Equipment --");
        equipmentChoice.addItem("OTHER");
        refreshEquipmentChoices(equipmentChoice);
        equipmentChoice.addActionListener(e -> {
            boolean other = "OTHER".equals(equipmentChoice.getSelectedItem());
            otherNameField.setEnabled(other);
        });
        otherNameField.setEnabled(false);

        addItem.addActionListener(e -> {
            String selected = (String) equipmentChoice.getSelectedItem();
            if (selected == null || selected.startsWith("--")) {
                message("Please select equipment.");
                return;
            }

            int quantity;
            try {
                quantity = Integer.parseInt(quantityField.getText().trim());
                if (quantity <= 0)
                    throw new NumberFormatException();
            } catch (NumberFormatException ex) {
                message("Enter a valid quantity greater than zero.");
                return;
            }

            BorrowRequestItem newItem;
            if ("OTHER".equals(selected)) {
                String otherName = otherNameField.getText().trim();
                if (otherName.isEmpty()) {
                    message("Please enter the name of the unlisted equipment.");
                    return;
                }
                for (BorrowRequestItem item : selectedItems) {
                    if (item.isOther() && item.getEquipmentName().equalsIgnoreCase(otherName)) {
                        message("That OTHER equipment is already in your request.");
                        return;
                    }
                }
                newItem = new BorrowRequestItem(
                        "OTHER-" + UUID.randomUUID().toString().substring(0, 8),
                        otherName, quantity);
            } else {
                String id = selected.substring(0, selected.indexOf(" - "));
                Equipment equipment = equipmentManager.searchEquipment(id);
                if (equipment == null) {
                    message("Equipment could not be found.");
                    return;
                }
                if (quantity > equipment.getAvailableQuantity()) {
                    message("Requested quantity exceeds available quantity.");
                    return;
                }
                for (BorrowRequestItem item : selectedItems) {
                    if (item.getEquipmentID().equalsIgnoreCase(id)) {
                        message("This equipment is already in your request.");
                        return;
                    }
                }
                newItem = new BorrowRequestItem(id, equipment.getName(), quantity);
            }

            selectedItems.add(newItem);
            selectedModel.addRow(new Object[] {
                    newItem.getEquipmentName() == null
                            ? newItem.getEquipmentID()
                            : newItem.getEquipmentName(),
                    newItem.getQuantity(),
                    newItem.isOther() ? "OTHER" : "Inventory"
            });
            quantityField.setText("");
            otherNameField.setText("");
        });

        removeItem.addActionListener(e -> {
            int row = selectedTable.getSelectedRow();
            if (row < 0) {
                message("Select an item to remove.");
                return;
            }
            selectedItems.remove(row);
            selectedModel.removeRow(row);
        });

        submit.addActionListener(e -> {
            String name = studentNameField.getText().trim();
            String id = studentIDField.getText().trim();

            if (name.isEmpty() || id.isEmpty()) {
                message("Please enter your name and student ID.");
                return;
            }
            if (selectedItems.isEmpty()) {
                message("Add at least one equipment item.");
                return;
            }

            BorrowRequest request = new BorrowRequest(
                    null, id, name,
                    java.time.LocalDate.now().format(
                            java.time.format.DateTimeFormatter.ofPattern("MM/dd/yyyy")));
            for (BorrowRequestItem item : selectedItems) {
                request.addItem(item);
            }

            if (borrowingManager.submitRequest(request)) {
                currentStudentName = name;
                currentStudentID = id;
                saveData();
                message("Borrowing request submitted successfully!\nRequest ID: "
                        + request.getRequestID());
                selectedItems.clear();
                selectedModel.setRowCount(0);
                quantityField.setText("");
            } else {
                message("Unable to submit request. Check quantities and equipment details.");
            }
        });

        right.add(requestForm);
        right.add(Box.createVerticalStrut(12));

        JPanel statusButtonRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        statusButtonRow.setOpaque(false);
        JButton checkStatus = secondaryButton("Check Request Status");
        checkStatus.addActionListener(e -> showStudentRequestStatusDialog());
        statusButtonRow.add(checkStatus);
        right.add(statusButtonRow);

        content.add(inventoryPanel);
        content.add(right);
        page.add(content, BorderLayout.CENTER);

        search.addActionListener(e -> refreshStudentInventory(inventoryModel, search.getText()));
        refreshStudentInventory(inventoryModel, "");
        return page;
    }

    private JLabel centeredFieldLabel(String text) {
        JLabel label = fieldLabel(text);
        label.setHorizontalAlignment(SwingConstants.CENTER);
        label.setAlignmentX(Component.CENTER_ALIGNMENT);
        return label;
    }

    private void showEquipmentDetails(Equipment equipment) {
        JDialog dialog = new JDialog(this, "Equipment Details", true);
        dialog.setLayout(new BorderLayout(10, 10));

        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBackground(Color.WHITE);
        content.setBorder(new EmptyBorder(18, 20, 18, 20));

        JLabel title = heading(equipment.getName());
        title.setFont(new Font("SansSerif", Font.BOLD, 20));
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel id = new JLabel("Equipment ID: " + equipment.getEquipmentID());
        id.setFont(new Font("SansSerif", Font.PLAIN, 12));
        id.setForeground(Color.GRAY);
        id.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel category = new JLabel("Category: " + equipment.getCategory());
        category.setFont(new Font("SansSerif", Font.PLAIN, 13));
        category.setForeground(TEXT);
        category.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel available = new JLabel(
<<<<<<< HEAD
                "Available Quantity: " + equipment.getAvailableQuantity());
=======
                "Available Quantity: " + equipment.getAvailableQuantity()
        );
>>>>>>> f77c48cfa120119a427e1dde3cce8464f088e186
        available.setFont(new Font("SansSerif", Font.BOLD, 13));
        available.setForeground(NAVY);
        available.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel descriptionLabel = fieldLabel("Description");
        descriptionLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        String equipmentDescription = equipment.getDescription();

        JTextArea description = new JTextArea(
                equipmentDescription == null || equipmentDescription.trim().isEmpty()
                        ? "No description available."
<<<<<<< HEAD
                        : equipmentDescription);
=======
                        : equipmentDescription
        );
>>>>>>> f77c48cfa120119a427e1dde3cce8464f088e186

        description.setFont(new Font("SansSerif", Font.PLAIN, 13));
        description.setForeground(TEXT);
        description.setLineWrap(true);
        description.setWrapStyleWord(true);
        description.setEditable(false);
        description.setOpaque(false);
        description.setFocusable(false);
        description.setBorder(null);

        JScrollPane descriptionScroll = new JScrollPane(description);
        descriptionScroll.setBorder(BorderFactory.createEmptyBorder());
        descriptionScroll.setPreferredSize(new Dimension(330, 90));
        descriptionScroll.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel descriptionPanel = new JPanel(new BorderLayout());
        descriptionPanel.setBackground(new Color(242, 247, 250));
        descriptionPanel.setBorder(new EmptyBorder(10, 12, 10, 12));
        descriptionPanel.add(descriptionScroll, BorderLayout.CENTER);
        descriptionPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton close = secondaryButton("Close");
        close.setAlignmentX(Component.CENTER_ALIGNMENT);
        close.addActionListener(e -> dialog.dispose());

        content.add(title);
        content.add(Box.createVerticalStrut(5));
        content.add(id);
        content.add(Box.createVerticalStrut(15));
        content.add(category);
        content.add(Box.createVerticalStrut(7));
        content.add(available);
        content.add(Box.createVerticalStrut(18));
        content.add(descriptionLabel);
        content.add(Box.createVerticalStrut(7));
        content.add(descriptionPanel);
        content.add(Box.createVerticalStrut(18));
        content.add(close);

        dialog.setContentPane(content);
        dialog.setSize(390, 340);
        dialog.setResizable(false);
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private void showStudentRequestStatusDialog() {
        JDialog dialog = new JDialog(this, "My Request Status", true);
        dialog.setLayout(new BorderLayout(10, 10));

        JPanel content = new JPanel(new BorderLayout(8, 8));
        content.setBorder(new EmptyBorder(16, 16, 16, 16));
        content.setBackground(Color.WHITE);

        JLabel title = heading("My Request Status");
        title.setFont(new Font("SansSerif", Font.BOLD, 20));

        JPanel searchRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        searchRow.setOpaque(false);
        JLabel idLabel = fieldLabel("Student ID");
        studentIDSearch = textField(16);
        studentIDSearch.setText("");
        statusModel.setRowCount(0);
        JButton searchButton = button("Search");
        searchRow.add(idLabel);
        searchRow.add(studentIDSearch);
        searchRow.add(searchButton);

        JPanel top = new JPanel();
        top.setOpaque(false);
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        searchRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        top.add(title);
        top.add(Box.createVerticalStrut(12));
        top.add(searchRow);

        content.add(top, BorderLayout.NORTH);
        content.add(scroll(statusTable), BorderLayout.CENTER);

        JButton close = secondaryButton("Close");
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottom.setOpaque(false);
        bottom.add(close);
        content.add(bottom, BorderLayout.SOUTH);

        searchButton.addActionListener(e -> refreshStudentStatus(statusModel, studentIDSearch.getText().trim()));
        studentIDSearch.addActionListener(e -> refreshStudentStatus(statusModel, studentIDSearch.getText().trim()));
        close.addActionListener(e -> dialog.dispose());

        dialog.setContentPane(content);
        dialog.setSize(680, 390);
        dialog.setMinimumSize(new Dimension(560, 320));
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);

        studentIDSearch.setText("");
        statusModel.setRowCount(0);
    }

    private DefaultTableModel statusModel = tableModel(
            "Request ID", "Date", "Items", "Status");
    private JTable statusTable = styledTable(statusModel);
    private JTextField studentIDSearch = textField(13);

    private void refreshEquipmentChoices(JComboBox<String> combo) {
        Object selected = combo.getSelectedItem();
        combo.removeAllItems();
        combo.addItem("-- Select Equipment --");
        List<Equipment> list = new ArrayList<>(equipmentManager.getAllEquipment());
        list.sort(Comparator.comparing(Equipment::getEquipmentID));
        for (Equipment equipment : list) {
            combo.addItem(equipment.getEquipmentID() + " - " + equipment.getName());
        }
        combo.addItem("OTHER");
        if (selected != null)
            combo.setSelectedItem(selected);
    }

    private void refreshStudentInventory(DefaultTableModel model, String keyword) {
        model.setRowCount(0);
        String search = keyword == null ? "" : keyword.trim().toLowerCase();
        List<Equipment> list = new ArrayList<>(equipmentManager.getAllEquipment());
        list.sort(Comparator.comparing(Equipment::getEquipmentID));
        for (Equipment equipment : list) {
            if (equipment.getEquipmentID().toLowerCase().contains(search)
                    || equipment.getName().toLowerCase().contains(search)) {
                model.addRow(new Object[] {
                        equipment.getEquipmentID(), equipment.getName(),
                        equipment.getCategory(), equipment.getAvailableQuantity()
                });
            }
        }
    }

    private void refreshStudentStatus(DefaultTableModel model, String studentID) {
        model.setRowCount(0);
        if (studentID == null || studentID.trim().isEmpty())
            return;

        for (BorrowRequest request : borrowingManager.getAllRequests()) {
            if (request.getStudentID().equalsIgnoreCase(studentID.trim())) {
                model.addRow(new Object[] {
                        request.getRequestID(), request.getRequestDate(),
                        request.getItems().size(), request.getStatus()
                });
            }
        }
    }

    private JPanel createPersonnelDashboard() {
        JPanel page = pagePanel();
        page.setLayout(new BorderLayout(0, 0));

<<<<<<< HEAD
        // MAIN SIDEBAR
=======
>>>>>>> f77c48cfa120119a427e1dde3cce8464f088e186
        JPanel sidebar = new JPanel();
        sidebar.setBackground(new Color(25, 42, 75));
        sidebar.setPreferredSize(new Dimension(215, 0));
        sidebar.setBorder(new EmptyBorder(25, 15, 20, 15));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));

        JLabel systemName = new JLabel("<html>CHEMISTRY<br>LABORATORY<br>SYSTEM</html>");
        systemName.setFont(new Font("SansSerif", Font.BOLD, 17));
        systemName.setForeground(Color.WHITE);
        systemName.setAlignmentX(Component.LEFT_ALIGNMENT);

        sidebar.add(systemName);
        sidebar.add(Box.createVerticalStrut(40));

        JLabel menuLabel = new JLabel("MAIN MENU");
        menuLabel.setFont(new Font("SansSerif", Font.BOLD, 11));
        menuLabel.setForeground(new Color(170, 185, 210));
        menuLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebar.add(menuLabel);
        sidebar.add(Box.createVerticalStrut(15));

        JButton dashboardBtn = personnelNavButton("Dashboard");
        JButton equipmentBtn = personnelNavButton("Manage Equipment");
        JButton requestsBtn = personnelNavButton("Borrowing Requests");
        JButton returnsBtn = personnelNavButton("Record Returns");
        JButton historyBtn = personnelNavButton("Transaction History");

        sidebar.add(dashboardBtn);
        sidebar.add(Box.createVerticalStrut(8));
        sidebar.add(equipmentBtn);
        sidebar.add(Box.createVerticalStrut(8));
        sidebar.add(requestsBtn);
        sidebar.add(Box.createVerticalStrut(8));
        sidebar.add(returnsBtn);
        sidebar.add(Box.createVerticalStrut(8));
        sidebar.add(historyBtn);

        sidebar.add(Box.createVerticalGlue());

        JButton logout = personnelNavButton("Logout");
        logout.addActionListener(e -> {
            saveData();
            showScreen("ROLE");
        });
        sidebar.add(logout);

<<<<<<< HEAD
        // DASHBOARD CONTENT
=======
>>>>>>> f77c48cfa120119a427e1dde3cce8464f088e186
        JPanel mainContent = new JPanel(new BorderLayout(0, 18));
        mainContent.setOpaque(false);
        mainContent.setBorder(new EmptyBorder(25, 25, 25, 25));

<<<<<<< HEAD
        // HEADER
=======
>>>>>>> f77c48cfa120119a427e1dde3cce8464f088e186
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JPanel headingPanel = new JPanel();
        headingPanel.setOpaque(false);
        headingPanel.setLayout(new BoxLayout(headingPanel, BoxLayout.Y_AXIS));

        JLabel title = heading("Dashboard Overview");
        title.setFont(new Font("SansSerif", Font.BOLD, 25));
        title.setForeground(NAVY);

        JLabel subtitle = new JLabel("Welcome to the Laboratory Personnel Portal");
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 13));
        subtitle.setForeground(Color.GRAY);

        headingPanel.add(title);
        headingPanel.add(Box.createVerticalStrut(5));
        headingPanel.add(subtitle);

        header.add(headingPanel, BorderLayout.WEST);
        mainContent.add(header, BorderLayout.NORTH);

<<<<<<< HEAD
        // STATISTICS
=======
>>>>>>> f77c48cfa120119a427e1dde3cce8464f088e186
        int equipmentCount = equipmentManager.getAllEquipment().size();

        int pendingCount = 0;
        for (BorrowRequest request : borrowingManager.getAllRequests()) {
            boolean hasPending = false;

            for (BorrowRequestItem item : request.getItems()) {
                if ("Pending".equalsIgnoreCase(item.getApprovalStatus())) {
                    hasPending = true;
                    break;
                }
            }

<<<<<<< HEAD
            if (hasPending)
                pendingCount++;
=======
            if (hasPending) pendingCount++;
>>>>>>> f77c48cfa120119a427e1dde3cce8464f088e186
        }

        int activeCount = 0;
        for (Transaction transaction : transactionManager.getAllTransactions()) {
            if ("Borrowed".equalsIgnoreCase(transaction.getStatus())) {
                activeCount++;
            }
        }

        JPanel statsPanel = new JPanel(new GridLayout(1, 3, 15, 0));
        statsPanel.setOpaque(false);

        statsPanel.add(personnelStatCard(
                "Equipment Records",
                String.valueOf(equipmentCount),
<<<<<<< HEAD
                "Total registered equipment"));
=======
                "Total registered equipment"
        ));
>>>>>>> f77c48cfa120119a427e1dde3cce8464f088e186

        statsPanel.add(personnelStatCard(
                "Pending Requests",
                String.valueOf(pendingCount),
<<<<<<< HEAD
                "Requests awaiting review"));
=======
                "Requests awaiting review"
        ));
>>>>>>> f77c48cfa120119a427e1dde3cce8464f088e186

        statsPanel.add(personnelStatCard(
                "Active Transactions",
                String.valueOf(activeCount),
<<<<<<< HEAD
                "Currently borrowed transactions"));

        // CENTER CONTENT
=======
                "Currently borrowed transactions"
        ));

>>>>>>> f77c48cfa120119a427e1dde3cce8464f088e186
        JPanel center = new JPanel(new BorderLayout(0, 18));
        center.setOpaque(false);
        center.add(statsPanel, BorderLayout.NORTH);

<<<<<<< HEAD
        // ACTION CENTER

        // ACTION CENTER
        JPanel actionCenter = new JPanel(new GridLayout(2, 2, 15, 15));
        actionCenter.setOpaque(false);

        // 1. PENDING REQUESTS
        pendingDashboardModel = tableModel(
                "Request ID", "Student", "Pending Items", "Date");
=======
        JPanel actionCenter = new JPanel(new GridLayout(2, 2, 15, 15));
        actionCenter.setOpaque(false);

        pendingDashboardModel = tableModel(
                "Request ID", "Student", "Pending Items", "Date"
        );
>>>>>>> f77c48cfa120119a427e1dde3cce8464f088e186

        JTable pendingTable = styledTable(pendingDashboardModel);

        JPanel pendingPanel = dashboardTablePanel(
                "Pending Requests",
<<<<<<< HEAD
                pendingTable);

        // 2. EQUIPMENT AVAILABILITY
=======
                pendingTable
        );

>>>>>>> f77c48cfa120119a427e1dde3cce8464f088e186
        JPanel inventoryPanel = whiteCard();
        inventoryPanel.setLayout(new BorderLayout(8, 12));

        JLabel inventoryHeading = heading("Equipment Availability");
        inventoryHeading.setFont(new Font("SansSerif", Font.BOLD, 18));

        GridLayout inventoryMetrics = new GridLayout(3, 1, 0, 8);
        JPanel metricContainer = new JPanel(inventoryMetrics);
        metricContainer.setOpaque(false);

        availableUnitsValue = new JLabel("0");
        fullyBorrowedValue = new JLabel("0");
        lowStockValue = new JLabel("0");

        metricContainer.add(dashboardMetric(
                "Available Units",
<<<<<<< HEAD
                availableUnitsValue));

        metricContainer.add(dashboardMetric(
                "Fully Borrowed Equipment",
                fullyBorrowedValue));

        metricContainer.add(dashboardMetric(
                "Low Stock (1-2 units)",
                lowStockValue));
=======
                availableUnitsValue
        ));

        metricContainer.add(dashboardMetric(
                "Fully Borrowed Equipment",
                fullyBorrowedValue
        ));

        metricContainer.add(dashboardMetric(
                "Low Stock (1-2 units)",
                lowStockValue
        ));
>>>>>>> f77c48cfa120119a427e1dde3cce8464f088e186

        inventoryPanel.add(inventoryHeading, BorderLayout.NORTH);
        inventoryPanel.add(metricContainer, BorderLayout.CENTER);

<<<<<<< HEAD
        // 3. CURRENTLY BORROWED
        borrowedDashboardModel = tableModel(
                "Transaction ID", "Student", "Equipment", "Quantity");
=======
        borrowedDashboardModel = tableModel(
                "Transaction ID", "Student", "Equipment", "Quantity"
        );
>>>>>>> f77c48cfa120119a427e1dde3cce8464f088e186

        JTable borrowedTable = styledTable(borrowedDashboardModel);

        JPanel borrowedPanel = dashboardTablePanel(
                "Currently Borrowed",
<<<<<<< HEAD
                borrowedTable);

        // 4. RECENT TRANSACTIONS
        recentDashboardModel = tableModel(
                "Transaction ID", "Student", "Borrow Date", "Return Date", "Status");
=======
                borrowedTable
        );

        recentDashboardModel = tableModel(
                "Transaction ID", "Student", "Borrow Date", "Return Date", "Status"
        );
>>>>>>> f77c48cfa120119a427e1dde3cce8464f088e186

        JTable recentTable = styledTable(recentDashboardModel);

        JPanel recentPanel = dashboardTablePanel(
                "Recent Transactions",
<<<<<<< HEAD
                recentTable);
=======
                recentTable
        );
>>>>>>> f77c48cfa120119a427e1dde3cce8464f088e186

        actionCenter.add(pendingPanel);
        actionCenter.add(inventoryPanel);
        actionCenter.add(borrowedPanel);
        actionCenter.add(recentPanel);

        center.add(actionCenter, BorderLayout.CENTER);

        mainContent.add(center, BorderLayout.CENTER);

        page.add(sidebar, BorderLayout.WEST);
        page.add(mainContent, BorderLayout.CENTER);

<<<<<<< HEAD
        // SIDEBAR ACTIONS
=======
>>>>>>> f77c48cfa120119a427e1dde3cce8464f088e186
        equipmentBtn.addActionListener(e -> manageEquipment());
        requestsBtn.addActionListener(e -> reviewRequests());
        returnsBtn.addActionListener(e -> recordReturns());
        historyBtn.addActionListener(e -> transactionHistory());

        return page;
    }

<<<<<<< HEAD
    // SIDEBAR BUTTON
=======
>>>>>>> f77c48cfa120119a427e1dde3cce8464f088e186
    private JButton personnelNavButton(String text) {
        JButton btn = new JButton(text);

        btn.setFont(new Font("SansSerif", Font.PLAIN, 13));
        btn.setForeground(Color.WHITE);
        btn.setBackground(new Color(25, 42, 75));

        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setBorder(BorderFactory.createEmptyBorder(11, 12, 11, 8));

        btn.setFocusPainted(false);
        btn.setOpaque(true);
        btn.setContentAreaFilled(true);
        btn.setBorderPainted(false);

        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 43));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        return btn;
    }

<<<<<<< HEAD
    // STATISTICS CARD
=======
>>>>>>> f77c48cfa120119a427e1dde3cce8464f088e186
    private JPanel personnelStatCard(String title, String value, String description) {
        JPanel card = whiteCard();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(18, 18, 18, 18));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("SansSerif", Font.PLAIN, 13));
        titleLabel.setForeground(Color.GRAY);

        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(new Font("SansSerif", Font.BOLD, 29));
        valueLabel.setForeground(NAVY);

        JLabel descLabel = new JLabel(description);
        descLabel.setFont(new Font("SansSerif", Font.PLAIN, 11));
        descLabel.setForeground(Color.GRAY);

        card.add(titleLabel);
        card.add(Box.createVerticalStrut(9));
        card.add(valueLabel);
        card.add(Box.createVerticalStrut(5));
        card.add(descLabel);

        return card;
    }

<<<<<<< HEAD
    // DASHBOARD TABLE PANEL
=======
>>>>>>> f77c48cfa120119a427e1dde3cce8464f088e186
    private JPanel dashboardTablePanel(String title, JTable table) {
        JPanel panel = whiteCard();
        panel.setLayout(new BorderLayout(0, 10));

        JLabel headingLabel = heading(title);
        headingLabel.setFont(new Font("SansSerif", Font.BOLD, 18));

        panel.add(headingLabel, BorderLayout.NORTH);
        panel.add(scroll(table), BorderLayout.CENTER);

        return panel;
    }

<<<<<<< HEAD
    // DASHBOARD INVENTORY METRIC
=======
>>>>>>> f77c48cfa120119a427e1dde3cce8464f088e186
    private JPanel dashboardMetric(String title, JLabel value) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(242, 247, 250));
        panel.setBorder(new EmptyBorder(9, 12, 9, 12));

        JLabel name = new JLabel(title);
        name.setFont(new Font("SansSerif", Font.PLAIN, 12));
        name.setForeground(Color.GRAY);

        value.setFont(new Font("SansSerif", Font.BOLD, 21));
        value.setForeground(NAVY);

        panel.add(name, BorderLayout.WEST);
        panel.add(value, BorderLayout.EAST);

        return panel;
    }

<<<<<<< HEAD
    // REFRESH PERSONNEL DASHBOARD
    private void refreshPersonnelDashboard() {

        if (pendingDashboardModel == null)
            return;
=======
    private void refreshPersonnelDashboard() {

        if (pendingDashboardModel == null) return;
>>>>>>> f77c48cfa120119a427e1dde3cce8464f088e186

        pendingDashboardModel.setRowCount(0);
        borrowedDashboardModel.setRowCount(0);
        recentDashboardModel.setRowCount(0);

        int availableUnits = 0;
        int fullyBorrowed = 0;
        int lowStock = 0;

<<<<<<< HEAD
        // EQUIPMENT AVAILABILITY
=======
>>>>>>> f77c48cfa120119a427e1dde3cce8464f088e186
        for (Equipment eq : equipmentManager.getAllEquipment()) {

            int available = eq.getAvailableQuantity();

            availableUnits += available;

            if (available == 0 && eq.getBorrowedQuantity() > 0) {
                fullyBorrowed++;
            }

            if (available > 0 && available <= 2) {
                lowStock++;
            }
        }

        availableUnitsValue.setText(String.valueOf(availableUnits));
        fullyBorrowedValue.setText(String.valueOf(fullyBorrowed));
        lowStockValue.setText(String.valueOf(lowStock));

<<<<<<< HEAD
        // PENDING REQUESTS
=======
>>>>>>> f77c48cfa120119a427e1dde3cce8464f088e186
        for (BorrowRequest request : borrowingManager.getAllRequests()) {

            int pendingItems = 0;

            for (BorrowRequestItem item : request.getItems()) {
                if ("Pending".equalsIgnoreCase(item.getApprovalStatus())) {
                    pendingItems++;
                }
            }

            if (pendingItems > 0) {
<<<<<<< HEAD
                pendingDashboardModel.addRow(new Object[] {
=======
                pendingDashboardModel.addRow(new Object[]{
>>>>>>> f77c48cfa120119a427e1dde3cce8464f088e186
                        request.getRequestID(),
                        request.getStudentName(),
                        pendingItems,
                        request.getRequestDate()
                });
            }
        }
<<<<<<< HEAD

        // CURRENTLY BORROWED EQUIPMENT
        for (Transaction transaction : transactionManager.getAllTransactions()) {

            if (!"Borrowed".equalsIgnoreCase(transaction.getStatus())) {
                continue;
            }

            BorrowRequest request = transaction.getRequest();

            for (BorrowRequestItem item : request.getItems()) {

                if ("Approved".equalsIgnoreCase(item.getApprovalStatus())
                        && item.getReturnCondition() == null) {

                    borrowedDashboardModel.addRow(new Object[] {
                            transaction.getTransactionID(),
                            request.getStudentName(),
                            requestItemName(item),
                            item.getQuantity()
                    });
                }
            }
        }

        // RECENT TRANSACTIONS
        List<Transaction> recentTransactions = new ArrayList<>(transactionManager.getAllTransactions());

        recentTransactions.sort(
                Comparator.comparing(
                        (Transaction t) -> parseDashboardDate(t.getTransactionDate())).reversed());

        int displayed = 0;

        for (Transaction transaction : recentTransactions) {

            if (displayed >= 8)
                break;

            BorrowRequest request = transaction.getRequest();

            recentDashboardModel.addRow(new Object[] {
                    transaction.getTransactionID(),
                    request.getStudentName(),
                    transaction.getTransactionDate(),
                    transaction.getReturnDate() == null
                            ? "—"
                            : transaction.getReturnDate(),
                    transaction.getStatus()
            });

            displayed++;
        }
    }

    // PARSE TRANSACTION DATE
    private java.time.LocalDate parseDashboardDate(String date) {
        try {
            return java.time.LocalDate.parse(
                    date,
                    java.time.format.DateTimeFormatter.ofPattern("MM/dd/yyyy"));
        } catch (Exception e) {
            return java.time.LocalDate.MIN;
        }
    }

    // ACTION CENTER CARD
    private JPanel personnelActionCard(
            String title,
            String value,
            String description,
            String buttonText,
            Runnable action) {

        JPanel card = whiteCard();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(17, 18, 17, 18));

        JLabel name = new JLabel(title);
        name.setFont(new Font("SansSerif", Font.BOLD, 15));
        name.setForeground(NAVY);
        name.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel count = new JLabel(value);
        count.setFont(new Font("SansSerif", Font.BOLD, 25));
        count.setForeground(NAVY);
        count.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel desc = new JLabel(
                "<html><div style='width:230px'>"
                        + description + "</div></html>");
        desc.setFont(new Font("SansSerif", Font.PLAIN, 12));
        desc.setForeground(Color.GRAY);
        desc.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton open = secondaryButton(buttonText);
        open.setAlignmentX(Component.LEFT_ALIGNMENT);
        open.addActionListener(e -> action.run());

        card.add(name);
        card.add(Box.createVerticalStrut(8));
        card.add(count);
        card.add(Box.createVerticalStrut(5));
        card.add(desc);
        card.add(Box.createVerticalGlue());
        card.add(open);

        return card;
    }
=======
        for (Transaction transaction : transactionManager.getAllTransactions()) {

            if (!"Borrowed".equalsIgnoreCase(transaction.getStatus())) {
                continue;
            }

            BorrowRequest request = transaction.getRequest();

            for (BorrowRequestItem item : request.getItems()) {

                if ("Approved".equalsIgnoreCase(item.getApprovalStatus())
                        && item.getReturnCondition() == null) {

                    borrowedDashboardModel.addRow(new Object[]{
                            transaction.getTransactionID(),
                            request.getStudentName(),
                            requestItemName(item),
                            item.getQuantity()
                    });
                }
            }
        }

        List<Transaction> recentTransactions =
                new ArrayList<>(transactionManager.getAllTransactions());

        recentTransactions.sort(
                Comparator.comparing(
                        (Transaction t) -> parseDashboardDate(t.getTransactionDate())
                ).reversed()
        );

        int displayed = 0;

        for (Transaction transaction : recentTransactions) {

            if (displayed >= 8) break;

            BorrowRequest request = transaction.getRequest();

            recentDashboardModel.addRow(new Object[]{
                    transaction.getTransactionID(),
                    request.getStudentName(),
                    transaction.getTransactionDate(),
                    transaction.getReturnDate() == null
                            ? "—" : transaction.getReturnDate(),
                    transaction.getStatus()
            });

            displayed++;
        }
    }

    private java.time.LocalDate parseDashboardDate(String date) {
        try {
            return java.time.LocalDate.parse(
                    date,
                    java.time.format.DateTimeFormatter.ofPattern("MM/dd/yyyy")
            );
        } catch (Exception e) {
            return java.time.LocalDate.MIN;
        }
    }

    private JPanel personnelActionCard(
            String title,
            String value,
            String description,
            String buttonText,
            Runnable action) {

        JPanel card = whiteCard();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(17, 18, 17, 18));

        JLabel name = new JLabel(title);
        name.setFont(new Font("SansSerif", Font.BOLD, 15));
        name.setForeground(NAVY);
        name.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel count = new JLabel(value);
        count.setFont(new Font("SansSerif", Font.BOLD, 25));
        count.setForeground(NAVY);
        count.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel desc = new JLabel(
                "<html><div style='width:230px'>"
                        + description + "</div></html>"
        );
        desc.setFont(new Font("SansSerif", Font.PLAIN, 12));
        desc.setForeground(Color.GRAY);
        desc.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton open = secondaryButton(buttonText);
        open.setAlignmentX(Component.LEFT_ALIGNMENT);
        open.addActionListener(e -> action.run());

        card.add(name);
        card.add(Box.createVerticalStrut(8));
        card.add(count);
        card.add(Box.createVerticalStrut(5));
        card.add(desc);
        card.add(Box.createVerticalGlue());
        card.add(open);

        return card;
    }
>>>>>>> f77c48cfa120119a427e1dde3cce8464f088e186

    private void personnelLogin() {
        JTextField username = textField(16);
        JPasswordField password = new JPasswordField(16);
        password.setMargin(new Insets(7, 8, 7, 8));

        JPanel form = new JPanel(new GridLayout(2, 2, 8, 8));
        form.add(fieldLabel("Username"));
        form.add(username);
        form.add(fieldLabel("Password"));
        form.add(password);

        int result = JOptionPane.showConfirmDialog(
                this, form, "Laboratory Personnel Login",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result == JOptionPane.OK_OPTION) {
            String pass = new String(password.getPassword());
            if (USERNAME.equals(username.getText().trim()) && PASSWORD.equals(pass)) {
                showScreen("PERSONNEL");
            } else {
                message("Invalid username or password.");
            }
        }
    }

    private void manageEquipment() {
        DefaultTableModel model = tableModel(
                "Equipment ID", "Name", "Category", "Total",
                "Available", "Borrowed", "Damaged");
        JTable table = styledTable(model);
        JTextField search = textField(18);

        Runnable refresh = () -> {
            model.setRowCount(0);
            String key = search.getText().trim().toLowerCase();
            List<Equipment> list = new ArrayList<>(equipmentManager.getAllEquipment());
            list.sort(Comparator.comparing(Equipment::getEquipmentID));
            for (Equipment eq : list) {
                if (eq.getEquipmentID().toLowerCase().contains(key)
                        || eq.getName().toLowerCase().contains(key)) {
                    model.addRow(new Object[] {
                            eq.getEquipmentID(), eq.getName(), eq.getCategory(),
                            eq.getTotalQuantity(), eq.getAvailableQuantity(),
                            eq.getBorrowedQuantity(), eq.getDamagedQuantity()
                    });
                }
            }
        };

        JButton add = button("Add Equipment");
        JButton edit = secondaryButton("Edit Selected");
        JButton delete = secondaryButton("Delete Selected");
        JButton find = secondaryButton("Search");
        JButton back = secondaryButton("Back");

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("Search ID or name:"));
        top.add(search);
        top.add(find);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        actions.add(add);
        actions.add(edit);
        actions.add(delete);
        actions.add(back);

        JPanel content = new JPanel(new BorderLayout(8, 8));
        content.add(top, BorderLayout.NORTH);
        content.add(scroll(table), BorderLayout.CENTER);
        content.add(actions, BorderLayout.SOUTH);

        JDialog dialog = new JDialog(this, "Manage Equipment", true);
        dialog.setContentPane(content);
        dialog.setSize(950, 500);
        dialog.setLocationRelativeTo(this);

        find.addActionListener(e -> refresh.run());
        search.addActionListener(e -> refresh.run());
        add.addActionListener(e -> {
            equipmentForm(null);
            refresh.run();
        });
        edit.addActionListener(e -> {
            Equipment eq = selectedEquipment(table);
            if (eq != null) {
                equipmentForm(eq);
                refresh.run();
            }
        });
        delete.addActionListener(e -> {
            Equipment eq = selectedEquipment(table);
            if (eq == null)
                return;
            if (eq.hasActiveBorrowing()) {
                message("This equipment cannot be deleted while it has active borrowed items.");
                return;
            }
            int confirm = JOptionPane.showConfirmDialog(
                    dialog, "Delete " + eq.getName() + "?",
                    "Confirm Delete", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                if (equipmentManager.deleteEquipment(eq.getEquipmentID())) {
                    saveData();
                    refresh.run();
                    message("Equipment deleted successfully.");
                } else {
                    message("Unable to delete equipment.");
                }
            }
        });
        back.addActionListener(e -> dialog.dispose());

        refresh.run();
        dialog.setVisible(true);
    }

    private Equipment selectedEquipment(JTable table) {
        int row = table.getSelectedRow();
        if (row < 0) {
            message("Please select an equipment record first.");
            return null;
        }
        String id = table.getValueAt(row, 0).toString();
        return equipmentManager.searchEquipment(id);
    }

    private void equipmentForm(Equipment existing) {
        boolean editing = existing != null;

        JTextField name = textField(22);
        JTextField category = textField(22);
        JTextField description = textField(22);
        JTextField total = textField(10);

        if (editing) {
            name.setText(existing.getName());
            category.setText(existing.getCategory());
            description.setText(existing.getDescription());
            total.setText(String.valueOf(existing.getTotalQuantity()));
        }

        JPanel form = new JPanel(new GridLayout(4, 2, 8, 8));
        form.add(fieldLabel("Equipment Name"));
        form.add(name);
        form.add(fieldLabel("Category"));
        form.add(category);
        form.add(fieldLabel("Description"));
        form.add(description);
        form.add(fieldLabel("Total Quantity"));
        form.add(total);

        int result = JOptionPane.showConfirmDialog(
                this, form, editing ? "Edit Equipment" : "Add Equipment",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result != JOptionPane.OK_OPTION)
            return;

        String equipmentName = name.getText().trim();
        String equipmentCategory = category.getText().trim();
        String equipmentDescription = description.getText().trim();
        int quantity;

        if (equipmentName.isEmpty() || equipmentCategory.isEmpty()) {
            message("Equipment name and category are required.");
            return;
        }
        try {
            quantity = Integer.parseInt(total.getText().trim());
            if (quantity < 0)
                throw new NumberFormatException();
        } catch (NumberFormatException ex) {
            message("Enter a valid non-negative total quantity.");
            return;
        }

        if (editing) {
            Equipment updated = new Equipment(
                    existing.getEquipmentID(), equipmentName,
                    equipmentCategory, equipmentDescription, quantity);
            if (!equipmentManager.updateEquipment(existing.getEquipmentID(), updated)) {
                message("Cannot set total quantity below the combined borrowed and damaged quantities.");
                return;
            }
        } else {
            String id = equipmentManager.generateEquipmentID();
            Equipment equipment = new Equipment(
                    id, equipmentName, equipmentCategory, equipmentDescription, quantity);
            if (!equipmentManager.addEquipment(equipment)) {
                message("Unable to add equipment.");
                return;
            }
        }

        saveData();
        message(editing ? "Equipment updated successfully." : "Equipment added successfully.");
    }

    private void reviewRequests() {
        DefaultTableModel model = tableModel(
                "Request ID", "Student Name", "Student ID", "Date", "Items", "Status");
        JTable table = styledTable(model);
        Runnable refresh = () -> {
            model.setRowCount(0);
            List<BorrowRequest> requests = new ArrayList<>(borrowingManager.getAllRequests());
            requests.sort(Comparator.comparing(BorrowRequest::getRequestID));
            for (BorrowRequest request : requests) {
                model.addRow(new Object[] {
                        request.getRequestID(), request.getStudentName(),
                        request.getStudentID(), request.getRequestDate(),
                        request.getItems().size(), request.getStatus()
                });
            }
        };

        JButton view = button("View Request");
        JButton back = secondaryButton("Back");
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        actions.add(view);
        actions.add(back);

        JPanel content = new JPanel(new BorderLayout(8, 8));
        content.add(scroll(table), BorderLayout.CENTER);
        content.add(actions, BorderLayout.SOUTH);

        JDialog dialog = new JDialog(this, "Review Borrowing Requests", true);
        dialog.setContentPane(content);
        dialog.setSize(850, 480);
        dialog.setLocationRelativeTo(this);

        view.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) {
                message("Select a request first.");
                return;
            }
            BorrowRequest request = borrowingManager.searchRequest(
                    table.getValueAt(row, 0).toString());
            if (request != null)
                requestDetails(request);
            refresh.run();
        });
        back.addActionListener(e -> dialog.dispose());

        refresh.run();
        dialog.setVisible(true);
    }

    private void requestDetails(BorrowRequest request) {
        DefaultTableModel model = tableModel(
                "Equipment ID", "Equipment Name", "Quantity", "Item Status");
        JTable table = styledTable(model);

        Runnable refresh = () -> {
            model.setRowCount(0);
            for (BorrowRequestItem item : request.getItems()) {
                model.addRow(new Object[] {
                        item.getEquipmentID(), requestItemName(item),
                        item.getQuantity(), item.getApprovalStatus()
                });
            }
        };

        JLabel info = new JLabel("<html><b>Request:</b> " + request.getRequestID()
                + " &nbsp;&nbsp; <b>Student:</b> " + request.getStudentName()
                + " (" + request.getStudentID() + ")"
                + " &nbsp;&nbsp; <b>Status:</b> " + request.getStatus() + "</html>");

        JButton approve = button("Approve Selected Item");
        JButton reject = secondaryButton("Reject Selected Item");
        JButton back = secondaryButton("Close");

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        actions.add(approve);
        actions.add(reject);
        actions.add(back);

        JPanel content = new JPanel(new BorderLayout(8, 8));
        content.setBorder(new EmptyBorder(12, 12, 12, 12));
        content.add(info, BorderLayout.NORTH);
        content.add(scroll(table), BorderLayout.CENTER);
        content.add(actions, BorderLayout.SOUTH);

        JDialog dialog = new JDialog(this, "Request Details", true);
        dialog.setContentPane(content);
        dialog.setSize(800, 420);
        dialog.setLocationRelativeTo(this);

        approve.addActionListener(e -> {
            BorrowRequestItem item = selectedRequestItem(table, request);
            if (item == null)
                return;
            if (!item.getApprovalStatus().equals("Pending")) {
                message("This item has already been processed.");
                return;
            }

            String equipmentID = item.getEquipmentID();
            Equipment equipment;

            if (item.isOther()) {
                equipment = findEquipmentByExactName(item.getEquipmentName());
                if (equipment == null) {
                    message("This OTHER equipment is not yet registered.\n"
                            + "Verify it, add it through Manage Equipment, then approve it.");
                    return;
                }
                if (!borrowingManager.linkOtherItem(
                        request.getRequestID(), equipmentID, equipment.getEquipmentID())) {
                    message("Unable to link the OTHER item to inventory.");
                    return;
                }
                equipmentID = equipment.getEquipmentID();
            } else {
                equipment = equipmentManager.searchEquipment(equipmentID);
            }

            if (equipment == null) {
                message("Equipment was not found in inventory.");
                return;
            }

            if (borrowingManager.approveItem(request.getRequestID(), equipmentID)) {
                saveData();
                refresh.run();
                message("Item approved successfully.");
            } else {
                message("Unable to approve. Check the available quantity.");
            }
        });

        reject.addActionListener(e -> {
            BorrowRequestItem item = selectedRequestItem(table, request);
            if (item == null)
                return;
            if (!item.getApprovalStatus().equals("Pending")) {
                message("This item has already been processed.");
                return;
            }

            String[] reasons = {
                    "Unverified Equipment",
                    "Equipment Unavailable",
                    "Invalid Request Information"
            };
            String reason = (String) JOptionPane.showInputDialog(
                    dialog, "Select a rejection reason:",
                    "Reject Request Item", JOptionPane.QUESTION_MESSAGE,
                    null, reasons, reasons[0]);
            if (reason == null)
                return;

            if (borrowingManager.rejectItem(request.getRequestID(), item.getEquipmentID())) {
                item.setRejectionReason(reason);
                saveData();
                refresh.run();
                message("Item rejected.\nReason: " + reason);
            } else {
                message("Unable to reject this item.");
            }
        });

        back.addActionListener(e -> dialog.dispose());

        refresh.run();
        dialog.setVisible(true);
    }

    private BorrowRequestItem selectedRequestItem(JTable table, BorrowRequest request) {
        int row = table.getSelectedRow();
        if (row < 0) {
            message("Select a requested item first.");
            return null;
        }
        return request.getItems().get(row);
    }

    private String requestItemName(BorrowRequestItem item) {
        if (item.getEquipmentName() != null && !item.getEquipmentName().trim().isEmpty()) {
            return item.getEquipmentName();
        }
        Equipment equipment = equipmentManager.searchEquipment(item.getEquipmentID());
        return equipment == null ? item.getEquipmentID() : equipment.getName();
    }

    private Equipment findEquipmentByExactName(String name) {
        if (name == null)
            return null;
        for (Equipment equipment : equipmentManager.getAllEquipment()) {
            if (equipment.getName().equalsIgnoreCase(name.trim()))
                return equipment;
        }
        return null;
    }

    private void recordReturns() {
        DefaultTableModel model = tableModel(
                "Transaction ID", "Student Name", "Student ID", "Borrow Date", "Status");
        JTable table = styledTable(model);

        Runnable refresh = () -> {
            model.setRowCount(0);
            for (Transaction transaction : transactionManager.getAllTransactions()) {
                if ("Borrowed".equals(transaction.getStatus())) {
                    BorrowRequest request = transaction.getRequest();
                    model.addRow(new Object[] {
                            transaction.getTransactionID(), request.getStudentName(),
                            request.getStudentID(), transaction.getTransactionDate(),
                            transaction.getStatus()
                    });
                }
            }
        };

        JButton open = button("View / Record Return");
        JButton back = secondaryButton("Back");
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        actions.add(open);
        actions.add(back);

        JPanel content = new JPanel(new BorderLayout(8, 8));
        content.add(scroll(table), BorderLayout.CENTER);
        content.add(actions, BorderLayout.SOUTH);

        JDialog dialog = new JDialog(this, "Record Equipment Return", true);
        dialog.setContentPane(content);
        dialog.setSize(850, 450);
        dialog.setLocationRelativeTo(this);

        open.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) {
                message("Select a borrowed transaction.");
                return;
            }
            String id = table.getValueAt(row, 0).toString();
            Transaction transaction = transactionManager.searchTransaction(id);
            if (transaction != null)
                returnTransactionDetails(transaction);
            refresh.run();
        });
        back.addActionListener(e -> dialog.dispose());

        refresh.run();
        dialog.setVisible(true);
    }

    private void returnTransactionDetails(Transaction transaction) {
        BorrowRequest request = transaction.getRequest();

        for (BorrowRequestItem item : request.getItems()) {
            if (!"Approved".equals(item.getApprovalStatus())
                    || item.getReturnCondition() != null) {
                continue;
            }

            String name = requestItemName(item);
            JPanel form = new JPanel(new GridLayout(3, 2, 8, 8));
            JTextField goodField = textField(8);
            JTextField damagedField = textField(8);

            form.add(fieldLabel("Equipment"));
            form.add(new JLabel(name));
            form.add(fieldLabel("Returned in good condition"));
            form.add(goodField);
            form.add(fieldLabel("Returned damaged"));
            form.add(damagedField);

            int result = JOptionPane.showConfirmDialog(
                    this,
                    form,
                    "Record Return - Borrowed Quantity: " + item.getQuantity(),
                    JOptionPane.OK_CANCEL_OPTION,
                    JOptionPane.PLAIN_MESSAGE);
            if (result != JOptionPane.OK_OPTION)
                return;

            int good;
            int damaged;
            try {
                good = Integer.parseInt(goodField.getText().trim());
                damaged = Integer.parseInt(damagedField.getText().trim());
            } catch (NumberFormatException ex) {
                message("Enter valid whole numbers for both quantities.");
                return;
            }

            if (good < 0 || damaged < 0 || good + damaged != item.getQuantity()) {
                message("Good and damaged quantities must be non-negative and add up to "
                        + item.getQuantity() + ".");
                return;
            }

            boolean saved = transactionManager.recordItemReturn(
                    transaction.getTransactionID(), item.getEquipmentID(),
                    good, damaged, equipmentManager);
            if (!saved) {
                message("Unable to record this return.");
                return;
            }
            saveData();
        }

        if ("Returned".equals(transaction.getStatus())) {
            message("All equipment items have been returned.\nTransaction status: Returned");
        } else {
            message("Return progress saved. Some equipment items may still need to be returned.");
        }
    }

    private void transactionHistory() {
        DefaultTableModel model = tableModel(
                "Transaction ID", "Request ID", "Student Name",
                "Student ID", "Borrow Date", "Return Date", "Status");
        JTable table = styledTable(model);

        JTextField search = textField(18);
        JComboBox<String> filter = new JComboBox<>(
                new String[] { "All", "Borrowed", "Returned" });
        styleComboBox(filter);

        Runnable refresh = () -> {
            model.setRowCount(0);
            String key = search.getText().trim().toLowerCase();
            String status = filter.getSelectedItem().toString();

            List<Transaction> list = new ArrayList<>(transactionManager.getAllTransactions());
            list.sort(Comparator.comparing(Transaction::getTransactionID));

            for (Transaction transaction : list) {
                BorrowRequest request = transaction.getRequest();
                boolean matchesSearch = transaction.getTransactionID().toLowerCase().contains(key)
                        || request.getStudentName().toLowerCase().contains(key)
                        || request.getStudentID().toLowerCase().contains(key);
                boolean matchesStatus = "All".equals(status)
                        || status.equals(transaction.getStatus());

                if (matchesSearch && matchesStatus) {
                    model.addRow(new Object[] {
                            transaction.getTransactionID(),
                            request.getRequestID(),
                            request.getStudentName(),
                            request.getStudentID(),
                            transaction.getTransactionDate(),
                            transaction.getReturnDate(),
                            transaction.getStatus()
                    });
                }
            }
        };

        JPanel filters = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filters.add(new JLabel("Search ID / student:"));
        filters.add(search);
        filters.add(new JLabel("Status:"));
        filters.add(filter);
        JButton searchButton = secondaryButton("Search");
        filters.add(searchButton);

        JButton details = button("View Details");
        JButton back = secondaryButton("Back");
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        actions.add(details);
        actions.add(back);

        JPanel content = new JPanel(new BorderLayout(8, 8));
        content.add(filters, BorderLayout.NORTH);
        content.add(scroll(table), BorderLayout.CENTER);
        content.add(actions, BorderLayout.SOUTH);

        JDialog dialog = new JDialog(this, "Transaction History", true);
        dialog.setContentPane(content);
        dialog.setSize(1050, 500);
        dialog.setLocationRelativeTo(this);

        searchButton.addActionListener(e -> refresh.run());
        search.addActionListener(e -> refresh.run());
        filter.addActionListener(e -> refresh.run());

        details.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) {
                message("Select a transaction first.");
                return;
            }
            String id = table.getValueAt(row, 0).toString();
            Transaction transaction = transactionManager.searchTransaction(id);
            if (transaction != null)
                showTransactionDetails(transaction);
        });
        back.addActionListener(e -> dialog.dispose());

        refresh.run();
        dialog.setVisible(true);
    }

    private void showTransactionDetails(Transaction transaction) {
        BorrowRequest request = transaction.getRequest();

        StringBuilder details = new StringBuilder();
        details.append("Transaction ID: ").append(transaction.getTransactionID()).append("\n");
        details.append("Request ID: ").append(request.getRequestID()).append("\n");
        details.append("Student Name: ").append(request.getStudentName()).append("\n");
        details.append("Student ID: ").append(request.getStudentID()).append("\n");
        details.append("Borrow Date: ").append(transaction.getTransactionDate()).append("\n");
        details.append("Return Date: ").append(transaction.getReturnDate()).append("\n");
        details.append("Status: ").append(transaction.getStatus()).append("\n\n");
        details.append(String.format("%-12s %-25s %10s %10s %10s%n",
                "ID", "EQUIPMENT", "BORROWED", "GOOD", "DAMAGED"));
        details.append("--------------------------------------------------------------------\n");

        for (BorrowRequestItem item : request.getItems()) {
            if (!"Approved".equals(item.getApprovalStatus()))
                continue;

            int good = extractQuantity(item.getReturnCondition(), "Good");
            int damaged = extractQuantity(item.getReturnCondition(), "Damaged");

            details.append(String.format("%-12s %-25s %10d %10d %10d%n",
                    item.getEquipmentID(), requestItemName(item),
                    item.getQuantity(), good, damaged));
        }

        JTextArea area = new JTextArea(details.toString(), 18, 75);
        area.setEditable(false);
        area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        area.setCaretPosition(0);

        JOptionPane.showMessageDialog(
                this, new JScrollPane(area), "Transaction Details",
                JOptionPane.INFORMATION_MESSAGE);
    }

    private int extractQuantity(String condition, String type) {
        if (condition == null)
            return 0;
        try {
            String[] parts = condition.split(",");
            for (String part : parts) {
                if (part.trim().startsWith(type + ":")) {
                    return Integer.parseInt(
                            part.substring(part.indexOf(":") + 1).trim());
                }
            }
        } catch (NumberFormatException ignored) {
            return 0;
        }
        return 0;
    }

    private void message(String text) {
        JOptionPane.showMessageDialog(this, text, "Chemistry Laboratory System",
                JOptionPane.INFORMATION_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
            }
            new Main().setVisible(true);
        });
    }
}
