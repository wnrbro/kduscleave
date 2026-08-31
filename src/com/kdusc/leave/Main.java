package com.kdusc.leave;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class Main extends JFrame {

    private static final Font FONT = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Color BG = new Color(0xF4, 0xF6, 0xFB);
    private static final Color WHITE = Color.WHITE;
    private static final Color TEXT = new Color(0x0F, 0x17, 0x2A);

    private static final class Theme {
        static final Color PRIMARY = new Color(0x4F, 0x46, 0xE5);
        static final Color PRIMARY_HOVER = new Color(0x43, 0x38, 0xCA);
        static final Color SUCCESS = new Color(0x16, 0xA3, 0x4A);
        static final Color SUCCESS_HOVER = new Color(0x15, 0x80, 0x36);
        static final Color DANGER = new Color(0xDC, 0x26, 0x26);
        static final Color DANGER_HOVER = new Color(0xB9, 0x1C, 0x1C);
        static final Color BORDER = new Color(0xE2, 0xE8, 0xF0);
        static final Color MUTED = new Color(0x64, 0x74, 0x8B);
        static final Color SOFT = new Color(0xF8, 0xFA, 0xFC);
        static final Color SIDEBAR_TOP = new Color(0x11, 0x1B, 0x33);
        static final Color SIDEBAR_BOTTOM = new Color(0x0B, 0x11, 0x20);
        static final Color GREEN_PILL_BG = new Color(0xDC, 0xFC, 0xE7);
        static final Color GREEN_PILL_FG = new Color(0x15, 0x80, 0x3D);
        static final Color AMBER_PILL_BG = new Color(0xFE, 0xF3, 0xC7);
        static final Color AMBER_PILL_FG = new Color(0xB4, 0x53, 0x09);
        static final Color RED_PILL_BG = new Color(0xFE, 0xE2, 0xE2);
        static final Color RED_PILL_FG = new Color(0xB9, 0x1C, 0x1C);
        static final Color AMBER_ACCENT = new Color(0xD9, 0x77, 0x06);
    }

    private final LeaveService leaveService;
    private final CardLayout cards = new CardLayout();
    private final JPanel root = new JPanel(cards);
    private User currentUser;

    public Main() {
        this.leaveService = new LeaveService();
        setTitle("KDUSC · Student Leave Portal");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1280, 800);
        setMinimumSize(new Dimension(1080, 700));
        setLocationRelativeTo(null);
        root.setBackground(BG);
        root.add(authScreen(false), "login");
        root.add(authScreen(true), "register");
        add(root);
        cards.show(root, "login");
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            for (java.util.Enumeration<?> e = UIManager.getDefaults().keys(); e.hasMoreElements(); ) {
                Object key = e.nextElement();
                if (UIManager.get(key) instanceof Font) {
                    UIManager.put(key, FONT);
                }
            }
            UIManager.put("OptionPane.messageFont", FONT);
            UIManager.put("OptionPane.buttonFont", FONT.deriveFont(Font.BOLD));
            UIManager.put("OptionPane.background", BG);
            UIManager.put("Panel.background", BG);
            new Main().setVisible(true);
        });
    }

    private JPanel authScreen(boolean registerMode) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(BG);
        panel.add(buildBrandPanel(), BorderLayout.WEST);

        JPanel right = new JPanel(new GridBagLayout());
        right.setBackground(BG);
        right.add(registerMode ? buildRegisterForm() : buildLoginForm());
        panel.add(right, BorderLayout.CENTER);
        return panel;
    }

    private JComponent buildLoginForm() {
        JTextField usernameField = textField();
        JPasswordField passwordField = passwordField();
        String[] roles = {"Student", "Head of Department", "Troop Commander", "Gate Staff"};
        List<JToggleButton> chips = new java.util.ArrayList<>();
        ButtonGroup roleGroup = new ButtonGroup();
        JPanel roleGrid = new JPanel(new GridLayout(2, 2, 10, 10));
        roleGrid.setOpaque(false);
        roleGrid.setMaximumSize(new Dimension(Integer.MAX_VALUE, 96));
        roleGrid.setAlignmentX(Component.LEFT_ALIGNMENT);
        for (String role : roles) {
            SelectChip chip = new SelectChip(role);
            if ("Student".equals(role)) chip.setSelected(true);
            roleGroup.add(chip);
            chips.add(chip);
            roleGrid.add(chip);
        }
        JButton signIn = primaryButton("Sign in");
        JButton createLink = linkButton("New student? Create an account");

        JPanel card = cardPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

        JLabel heading = new JLabel("Welcome back");
        heading.setFont(FONT.deriveFont(Font.BOLD, 24f));
        heading.setForeground(TEXT);
        heading.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel sub = new JLabel("Sign in to manage leave requests and passes.");
        sub.setFont(FONT);
        sub.setForeground(Theme.MUTED);
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);

        Runnable doLogin = () -> {
            String selectedRole = null;
            for (JToggleButton chip : chips) {
                if (chip.isSelected()) selectedRole = chip.getText();
            }
            User user = leaveService.login(usernameField.getText().trim(), new String(passwordField.getPassword()));
            if (user == null || selectedRole == null || !selectedRole.equals(user.getRole())) {
                errorDialog("Invalid username or password, or the selected role does not match this account.");
                return;
            }
            currentUser = user;
            showDashboard(user);
        };

        signIn.addActionListener(e -> doLogin.run());
        passwordField.addActionListener(e -> doLogin.run());
        createLink.addActionListener(e -> cards.show(root, "register"));

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        form.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.setMaximumSize(new Dimension(Integer.MAX_VALUE, 380));
        GridBagConstraints gbc = grid();
        addLabeledRow(form, gbc, 0, "USERNAME", usernameField);
        addLabeledRow(form, gbc, 1, "PASSWORD", passwordField);
        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(0, 0, 6, 0);
        form.add(smallLabel("SIGN IN AS"), gbc);
        gbc.gridy = 5;
        gbc.insets = new Insets(0, 0, 0, 0);
        form.add(roleGrid, gbc);

        card.add(Box.createVerticalStrut(6));
        card.add(heading);
        card.add(Box.createVerticalStrut(4));
        card.add(sub);
        card.add(Box.createVerticalStrut(22));
        card.add(form);
        card.add(Box.createVerticalStrut(18));
        signIn.setAlignmentX(Component.LEFT_ALIGNMENT);
        signIn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        card.add(signIn);
        card.add(Box.createVerticalStrut(14));
        createLink.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(createLink);
        card.add(Box.createVerticalStrut(16));
        JLabel demo = new JLabel("<html><div style='color:#94A3B8;'>Demo accounts: student &middot; hod &middot; troop &middot; gate&nbsp;&nbsp;|&nbsp;&nbsp;password: <b>1234</b></div></html>");
        demo.setFont(FONT.deriveFont(11f));
        demo.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(demo);
        card.setPreferredSize(new Dimension(440, 560));
        return card;
    }

    private JComponent buildRegisterForm() {
        JTextField nameField = textField();
        JTextField userField = textField();
        JPasswordField passField = passwordField();
        JPasswordField confirmField = passwordField();
        JTextField intakeField = textField();
        JTextField regField = textField();
        JTextField phoneField = textField();

        JButton createBtn = primaryButton("Create account");
        JButton backLink = linkButton("\u2190  Back to sign in");

        JPanel card = cardPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

        JLabel badge = pillLabel(" STUDENT SELF-REGISTRATION ", new Color(0xEE, 0xF2, 0xFF), Theme.PRIMARY);
        badge.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel heading = new JLabel("Create your account");
        heading.setFont(FONT.deriveFont(Font.BOLD, 24f));
        heading.setForeground(TEXT);
        heading.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel sub = new JLabel("Register once, then submit leave requests in seconds.");
        sub.setFont(FONT);
        sub.setForeground(Theme.MUTED);
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);

        createBtn.addActionListener(e -> {
            String password = new String(passField.getPassword());
            if (!password.equals(new String(confirmField.getPassword()))) {
                errorDialog("Passwords do not match.");
                return;
            }
            try {
                leaveService.registerStudent(userField.getText().trim(), password,
                        nameField.getText().trim(), intakeField.getText().trim(),
                        regField.getText().trim(), phoneField.getText().trim());
                toast("Account created. You can sign in now.", Theme.SUCCESS);
                cards.show(root, "login");
            } catch (IllegalArgumentException ex) {
                errorDialog(ex.getMessage());
            }
        });

        backLink.addActionListener(e -> cards.show(root, "login"));

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        form.setAlignmentX(Component.LEFT_ALIGNMENT);
        GridBagConstraints gbc = grid();
        addLabeledPair(form, gbc, 0, "FULL NAME", nameField, "USERNAME", userField);
        addLabeledPair(form, gbc, 1, "PASSWORD", passField, "CONFIRM PASSWORD", confirmField);
        addLabeledPair(form, gbc, 2, "INTAKE NUMBER", intakeField, "REGISTRATION NO.", regField);
        addLabeledRow(form, gbc, 3, "PHONE NUMBER (OPTIONAL)", phoneField);

        card.add(badge);
        card.add(Box.createVerticalStrut(14));
        card.add(heading);
        card.add(Box.createVerticalStrut(4));
        card.add(sub);
        card.add(Box.createVerticalStrut(20));
        card.add(form);
        card.add(Box.createVerticalStrut(18));
        createBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        createBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        card.add(createBtn);
        card.add(Box.createVerticalStrut(12));
        backLink.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(backLink);
        card.add(Box.createVerticalStrut(10));
        JLabel note = new JLabel("<html><div style='color:#94A3B8;'>Staff accounts are issued by the administration.</div></html>");
        note.setFont(FONT.deriveFont(11f));
        note.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(note);
        card.setPreferredSize(new Dimension(560, 600));
        return card;
    }

    private JPanel buildBrandPanel() {
        JPanel brand = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setPaint(new GradientPaint(0, 0, new Color(0x31, 0x2E, 0x81), getWidth(), getHeight(), new Color(0x4F, 0x46, 0xE5)));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setColor(new Color(255, 255, 255, 14));
                g2.fillOval(-120, -140, 420, 420);
                g2.fillOval(getWidth() - 220, getHeight() - 260, 380, 380);
                g2.dispose();
            }
        };
        brand.setPreferredSize(new Dimension(400, 100));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 26));
        top.setOpaque(false);
        JPanel logoBox = logoTile(44);
        JLabel brandName = new JLabel("KDUSC Leave Portal");
        brandName.setForeground(WHITE);
        brandName.setFont(FONT.deriveFont(Font.BOLD, 17f));
        top.add(logoBox);
        top.add(brandName);

        JPanel center = new JPanel();
        center.setOpaque(false);
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));
        center.setBorder(new EmptyBorder(36, 42, 0, 42));
        JLabel headline = new JLabel("<html><div style='width:270px'>Leave requests,<br/>approved without<br/>the paperwork.</div></html>");
        headline.setForeground(WHITE);
        headline.setFont(FONT.deriveFont(Font.BOLD, 30f));
        headline.setAlignmentX(Component.LEFT_ALIGNMENT);
        center.add(headline);
        center.add(Box.createVerticalStrut(22));
        String[] points = {
                "Submit leave requests online",
                "Two-step approval: HoD & Troop Commander",
                "QR pass verification at the gate"
        };
        for (String p : points) {
            center.add(featureRow(p));
            center.add(Box.createVerticalStrut(14));
        }

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.LEFT, 42, 20));
        bottom.setOpaque(false);
        JLabel foot = new JLabel("\u00a9 2026 KDUSC");
        foot.setForeground(new Color(255, 255, 255, 130));
        foot.setFont(FONT.deriveFont(11f));
        bottom.add(foot);

        brand.add(top, BorderLayout.NORTH);
        brand.add(center, BorderLayout.CENTER);
        brand.add(bottom, BorderLayout.SOUTH);
        return brand;
    }

    private JPanel logoTile(int size) {
        JPanel tile = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(255, 255, 255, 30));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
                g2.setColor(WHITE);
                g2.setFont(FONT.deriveFont(Font.BOLD, 19f));
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString("K", (getWidth() - fm.stringWidth("K")) / 2f,
                        (getHeight() + fm.getAscent() - fm.getDescent()) / 2f - 1);
                g2.dispose();
            }
        };
        tile.setOpaque(false);
        tile.setPreferredSize(new Dimension(size, size));
        return tile;
    }

    private JComponent featureRow(String text) {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        row.setOpaque(false);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        JPanel dot = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(0xA5, 0xB4, 0xFC));
                g2.fillOval(4, 6, 8, 8);
                g2.dispose();
            }
        };
        dot.setOpaque(false);
        dot.setPreferredSize(new Dimension(16, 18));
        JLabel label = new JLabel(text);
        label.setForeground(new Color(0xE0, 0xE7, 0xFF));
        label.setFont(FONT);
        row.add(dot);
        row.add(label);
        return row;
    }

    private void showDashboard(User user) {
        for (Component c : root.getComponents()) {
            if ("dash".equals(c.getName())) {
                root.remove(c);
                break;
            }
        }
        JPanel dash = dashboard(user);
        dash.setName("dash");
        root.add(dash, "dash");
        cards.show(root, "dash");
        root.revalidate();
        root.repaint();
    }

    private JPanel dashboard(User user) {
        JPanel shell = new JPanel(new BorderLayout());
        shell.setBackground(BG);

        boolean student = "Student".equals(user.getRole());
        boolean reviewer = "Head of Department".equals(user.getRole()) || "Troop Commander".equals(user.getRole());

        CardLayout pageCards = new CardLayout();
        JPanel pages = new JPanel(pageCards);
        pages.setBackground(BG);
        pages.setBorder(new EmptyBorder(28, 32, 32, 32));

        Runnable logout = () -> {
            currentUser = null;
            cards.show(root, "login");
        };

        JPanel menu = new JPanel();
        menu.setOpaque(false);
        menu.setLayout(new BoxLayout(menu, BoxLayout.Y_AXIS));
        JPanel sidebar = buildSidebar(user, menu, logout);

        Map<String, JButton> nav = new LinkedHashMap<>();
        if (student) {
            pages.add(studentRequestPage(user), "new-request");
            pages.add(myRequestsPage(user), "my-requests");
            nav.put("new-request", sidebarButton("New request"));
            nav.put("my-requests", sidebarButton("My requests"));
        } else if (reviewer) {
            pages.add(reviewPage(user.getRole()), "review");
            nav.put("review", sidebarButton("Review requests"));
        } else {
            pages.add(gatePage(), "gate");
            nav.put("gate", sidebarButton("Approved passes"));
        }

        boolean first = true;
        for (Map.Entry<String, JButton> entry : nav.entrySet()) {
            JButton button = entry.getValue();
            if (first) {
                button.putClientProperty("active", true);
                first = false;
            }
            button.addActionListener(e -> {
                for (JButton b : nav.values()) b.putClientProperty("active", false);
                button.putClientProperty("active", true);
                pageCards.show(pages, entry.getKey());
                button.repaint();
                nav.values().forEach(JComponent::repaint);
            });
            menu.add(button);
            menu.add(Box.createVerticalStrut(6));
        }

        JPanel sideWrap = new JPanel(new BorderLayout());
        sideWrap.setPreferredSize(new Dimension(252, 0));
        sideWrap.add(sidebar, BorderLayout.CENTER);
        shell.add(sideWrap, BorderLayout.WEST);
        shell.add(pages, BorderLayout.CENTER);
        return shell;
    }

    private JPanel buildSidebar(User user, JComponent menuContainer, Runnable onLogout) {
        JPanel sidebar = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setPaint(new GradientPaint(0, 0, Theme.SIDEBAR_TOP, getWidth(), getHeight(), Theme.SIDEBAR_BOTTOM));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        sidebar.setBorder(new EmptyBorder(24, 16, 20, 16));

        JPanel top = new JPanel();
        top.setOpaque(false);
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));

        JPanel logoRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        logoRow.setOpaque(false);
        logoRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        logoRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
        JPanel logoBox = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(99, 102, 241));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                g2.setColor(WHITE);
                g2.setFont(FONT.deriveFont(Font.BOLD, 17f));
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString("K", (getWidth() - fm.stringWidth("K")) / 2f,
                        (getHeight() + fm.getAscent() - fm.getDescent()) / 2f - 1);
                g2.dispose();
            }
        };
        logoBox.setOpaque(false);
        logoBox.setPreferredSize(new Dimension(38, 38));
        JLabel brandName = new JLabel("KDUSC Portal");
        brandName.setForeground(WHITE);
        brandName.setFont(FONT.deriveFont(Font.BOLD, 15f));
        logoRow.add(logoBox);
        logoRow.add(brandName);
        top.add(logoRow);
        top.add(Box.createVerticalStrut(28));

        JLabel menuCaption = new JLabel("   MENU");
        menuCaption.setForeground(new Color(100, 116, 139));
        menuCaption.setFont(FONT.deriveFont(Font.BOLD, 10.5f));
        menuCaption.setAlignmentX(Component.LEFT_ALIGNMENT);
        top.add(menuCaption);
        top.add(Box.createVerticalStrut(12));
        menuContainer.setAlignmentX(Component.LEFT_ALIGNMENT);
        top.add(menuContainer);

        JPanel spacer = new JPanel();
        spacer.setOpaque(false);
        sidebar.add(top, BorderLayout.NORTH);
        sidebar.add(spacer, BorderLayout.CENTER);

        JPanel bottom = new JPanel();
        bottom.setOpaque(false);
        bottom.setLayout(new BoxLayout(bottom, BoxLayout.Y_AXIS));

        JPanel userCard = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 8));
        userCard.setOpaque(false);
        userCard.setAlignmentX(Component.LEFT_ALIGNMENT);
        userCard.setBorder(new EmptyBorder(4, 4, 4, 4));
        userCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));
        Avatar avatar = new Avatar(initialsOf(user.getFullName()));
        avatar.setPreferredSize(new Dimension(38, 38));
        JPanel names = new JPanel();
        names.setOpaque(false);
        names.setLayout(new BoxLayout(names, BoxLayout.Y_AXIS));
        JLabel uname = new JLabel(user.getFullName());
        uname.setForeground(WHITE);
        uname.setFont(FONT.deriveFont(Font.BOLD, 13f));
        JLabel urole = new JLabel(user.getRole());
        urole.setForeground(new Color(148, 163, 184));
        urole.setFont(FONT.deriveFont(11f));
        names.add(uname);
        names.add(urole);
        userCard.add(avatar);
        userCard.add(names);

        JButton logoutBtn = ghostDarkButton("Log out");
        logoutBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        logoutBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        logoutBtn.addActionListener(e -> onLogout.run());

        bottom.add(userCard);
        bottom.add(Box.createVerticalStrut(10));
        bottom.add(logoutBtn);
        sidebar.add(bottom, BorderLayout.SOUTH);
        return sidebar;
    }

    private JPanel studentRequestPage(User user) {
        JPanel page = pageShell("Submit a leave request",
                "Two requests are allowed per week. Both approvals are required before the pass unlocks.");

        StudentUser profile = user instanceof StudentUser su ? su : null;

        JTextField intakeField = textField();
        JTextField initialsField = textField();
        JTextField regField = textField();
        JTextField phoneField = textField();
        JTextArea reasonArea = area(4);
        JTextArea addressArea = area(4);

        Runnable prefill = () -> {
            intakeField.setText(profile != null ? profile.getIntakeNumber() : "");
            regField.setText(profile != null ? profile.getRegistrationNumber() : "");
            phoneField.setText(profile != null ? profile.getPhoneNumber() : "");
            initialsField.setText(user.getFullName());
        };
        prefill.run();

        JPanel card = cardPanel();
        card.setLayout(new GridBagLayout());
        GridBagConstraints gbc = grid();
        addLabeledPair(card, gbc, 0, "INTAKE NUMBER", intakeField, "REGISTRATION NUMBER", regField);
        addLabeledPair(card, gbc, 1, "NAME WITH INITIALS", initialsField, "PHONE NUMBER", phoneField);

        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(0, 0, 6, 0);
        card.add(smallLabel("REASON FOR LEAVE"), gbc);
        gbc.gridy = 5;
        gbc.insets = new Insets(0, 0, 0, 0);
        JScrollPane reasonScroll = scrollableArea(reasonArea);
        reasonScroll.setPreferredSize(new Dimension(10, 110));
        card.add(reasonScroll, gbc);
        gbc.gridy = 6;
        gbc.insets = new Insets(14, 0, 6, 0);
        card.add(smallLabel("LEAVING PERIOD ADDRESS"), gbc);
        gbc.gridy = 7;
        gbc.insets = new Insets(0, 0, 0, 0);
        JScrollPane addressScroll = scrollableArea(addressArea);
        addressScroll.setPreferredSize(new Dimension(10, 110));
        card.add(addressScroll, gbc);

        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        long[] used = {leaveService.countRequestsThisWeek(user.getUsername())};
        JLabel quota = new JLabel("This week: " + used[0] + " of 2 requests submitted");
        quota.setFont(FONT);
        quota.setForeground(Theme.MUTED);
        JButton submit = successButton("Submit request");
        submit.setPreferredSize(new Dimension(190, 46));
        footer.add(quota, BorderLayout.WEST);
        footer.add(submit, BorderLayout.EAST);
        gbc.gridy = 8;
        gbc.insets = new Insets(20, 0, 0, 0);
        card.add(footer, gbc);

        submit.addActionListener(e -> {
            try {
                LeaveRequest request = leaveService.submitRequest(currentUser,
                        intakeField.getText().trim(), initialsField.getText().trim(), regField.getText().trim(),
                        reasonArea.getText().trim(), phoneField.getText().trim(), addressArea.getText().trim());
                toast("Request #" + request.getId() + " submitted successfully.", Theme.SUCCESS);
                reasonArea.setText("");
                addressArea.setText("");
                prefill.run();
                quota.setText("This week: " + leaveService.countRequestsThisWeek(currentUser.getUsername()) + " of 2 requests submitted");
            } catch (IllegalArgumentException ex) {
                errorDialog(ex.getMessage());
            }
        });

        JPanel wrapper = new JPanel(new FlowLayout(FlowLayout.LEADING, 0, 0));
        wrapper.setOpaque(false);
        wrapper.add(card);
        page.add(wrapper, BorderLayout.CENTER);
        return page;
    }

    private JPanel myRequestsPage(User user) {
        JPanel page = pageShell("My leave requests",
                "Track approval progress. Open the pass once both approvals are granted.");

        DefaultTableModel model = nonEditableModel(new Object[]{"ID", "Submitted", "Reason", "Status", ""});
        JTable table = styledTable(model);
        table.getColumnModel().getColumn(0).setMaxWidth(70);
        table.getColumnModel().getColumn(1).setPreferredWidth(120);
        table.getColumnModel().getColumn(2).setPreferredWidth(330);
        table.getColumnModel().getColumn(3).setPreferredWidth(150);
        table.getColumnModel().getColumn(4).setMaxWidth(140);

        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd MMM yyyy");
        for (LeaveRequest r : leaveService.getRequestsForStudent(user.getUsername())) {
            model.addRow(new Object[]{r.getId(), r.getSubmittedDate().format(fmt),
                    r.getReason(), r.getStatus(), "View pass \u2192"});
        }
        table.getColumn("").setCellRenderer(new PillRenderer());
        table.getColumnModel().getColumn(4).setCellRenderer(new LinkRenderer());
        installPassAction(table, model);

        page.add(wrapCard(tableInScroll(table)), BorderLayout.CENTER);
        return page;
    }

    private void installPassAction(JTable table, DefaultTableModel model) {
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int viewRow = table.rowAtPoint(e.getPoint());
                int col = table.columnAtPoint(e.getPoint());
                if (viewRow < 0 || col != 4) return;
                int row = table.convertRowIndexToModel(viewRow);
                int id = Integer.parseInt(model.getValueAt(row, 0).toString());
                String status = model.getValueAt(row, 3).toString();
                if (!"Approved".equals(status)) {
                    toast("The pass unlocks after both approvals.", Theme.AMBER_ACCENT);
                    return;
                }
                openPassDialog(leaveService.getRequestById(id));
            }
        });
    }

    private JPanel reviewPage(String role) {
        JPanel page = pageShell("Pending approvals",
                "Approve or reject student leave requests routed to you.");

        JPanel stats = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 0));
        stats.setOpaque(false);
        JLabel pendingValue = statChip(stats, "Pending with you", "0");
        JLabel totalValue = statChip(stats, "Total requests", "0");

        DefaultTableModel model = nonEditableModel(new Object[]{"ID", "Submitted", "Student", "Registration", "Reason", "Status"});
        JTable table = styledTable(model);
        table.getColumnModel().getColumn(0).setMaxWidth(70);
        table.getColumnModel().getColumn(1).setPreferredWidth(115);
        table.getColumnModel().getColumn(2).setPreferredWidth(170);
        table.getColumnModel().getColumn(3).setPreferredWidth(150);
        table.getColumnModel().getColumn(4).setPreferredWidth(300);
        table.getColumnModel().getColumn(5).setPreferredWidth(140);
        table.getColumnModel().getColumn(5).setCellRenderer(new PillRenderer());

        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd MMM yyyy");
        Runnable reload = () -> {
            model.setRowCount(0);
            List<LeaveRequest> pending = leaveService.getPendingRequestsForReview();
            for (LeaveRequest r : pending) {
                model.addRow(new Object[]{r.getId(), r.getSubmittedDate().format(fmt),
                        r.getNameWithInitials(), r.getRegistrationNumber(), r.getReason(), r.getStatus()});
            }
            pendingValue.setText(String.valueOf(pending.size()));
            totalValue.setText(String.valueOf(leaveService.getAllRequests().size()));
        };
        reload.run();

        JButton approve = successButton("Approve");
        JButton reject = dangerButton("Reject");
        approve.setEnabled(false);
        reject.setEnabled(false);
        table.getSelectionModel().addListSelectionListener(e -> {
            boolean hasSelection = table.getSelectedRow() >= 0;
            approve.setEnabled(hasSelection);
            reject.setEnabled(hasSelection);
        });

        java.util.function.Consumer<Boolean> act = approved -> {
            int row = table.getSelectedRow();
            if (row < 0) return;
            int id = Integer.parseInt(model.getValueAt(table.convertRowIndexToModel(row), 0).toString());
            leaveService.reviewRequest(id, role, approved);
            toast(approved ? "Request #" + id + " approved." : "Request #" + id + " rejected.",
                    approved ? Theme.SUCCESS : Theme.DANGER);
            reload.run();
            approve.setEnabled(false);
            reject.setEnabled(false);
        };
        approve.addActionListener(e -> act.accept(true));
        reject.addActionListener(e -> act.accept(false));

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        actions.setOpaque(false);
        actions.add(reject);
        actions.add(approve);

        JPanel body = new JPanel(new BorderLayout(0, 18));
        body.setOpaque(false);
        body.add(stats, BorderLayout.NORTH);
        body.add(wrapCard(tableInScroll(table)), BorderLayout.CENTER);
        body.add(actions, BorderLayout.SOUTH);
        page.add(body, BorderLayout.CENTER);
        return page;
    }

    private JPanel gatePage() {
        JPanel page = pageShell("Approved passes",
                "Search a student and open the QR pass to verify departure at the gate.");

        JTextField search = textField();
        search.setPreferredSize(new Dimension(340, 46));

        DefaultTableModel model = nonEditableModel(new Object[]{"ID", "Submitted", "Student", "Registration", "Status"});
        JTable table = styledTable(model);
        table.getColumnModel().getColumn(0).setMaxWidth(70);
        table.getColumnModel().getColumn(1).setPreferredWidth(120);
        table.getColumnModel().getColumn(2).setPreferredWidth(210);
        table.getColumnModel().getColumn(3).setPreferredWidth(180);
        table.getColumnModel().getColumn(4).setPreferredWidth(140);
        table.getColumnModel().getColumn(4).setCellRenderer(new PillRenderer());

        TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(model);
        table.setRowSorter(sorter);

        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd MMM yyyy");
        Runnable reload = () -> {
            model.setRowCount(0);
            for (LeaveRequest r : leaveService.getApprovedRequests()) {
                model.addRow(new Object[]{r.getId(), r.getSubmittedDate().format(fmt),
                        r.getNameWithInitials(), r.getRegistrationNumber(), r.getStatus()});
            }
        };
        reload.run();

        search.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) {
                apply();
            }

            public void removeUpdate(javax.swing.event.DocumentEvent e) {
                apply();
            }

            public void changedUpdate(javax.swing.event.DocumentEvent e) {
                apply();
            }

            private void apply() {
                String q = search.getText().trim();
                sorter.setRowFilter(q.isEmpty() ? null
                        : RowFilter.regexFilter("(?i)" + java.util.regex.Pattern.quote(q)));
            }
        });

        JButton open = primaryButton("Open pass");
        open.setEnabled(false);
        table.getSelectionModel().addListSelectionListener(e -> open.setEnabled(table.getSelectedRow() >= 0));
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && table.getSelectedRow() >= 0) open.doClick();
            }
        });
        open.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) return;
            int id = Integer.parseInt(model.getValueAt(table.convertRowIndexToModel(row), 0).toString());
            openPassDialog(leaveService.getRequestById(id));
        });

        JPanel topBar = new JPanel(new BorderLayout(12, 0));
        topBar.setOpaque(false);
        topBar.add(search, BorderLayout.WEST);
        topBar.add(open, BorderLayout.EAST);

        JPanel body = new JPanel(new BorderLayout(0, 18));
        body.setOpaque(false);
        body.add(topBar, BorderLayout.NORTH);
        body.add(wrapCard(tableInScroll(table)), BorderLayout.CENTER);
        page.add(body, BorderLayout.CENTER);
        return page;
    }

    private JLabel statChip(JPanel container, String label, String value) {
        JPanel chip = new JPanel();
        chip.setBackground(WHITE);
        chip.setLayout(new BoxLayout(chip, BoxLayout.Y_AXIS));
        chip.setBorder(BorderFactory.createCompoundBorder(roundBorder(Theme.BORDER, 14), new EmptyBorder(12, 22, 12, 22)));
        JLabel v = new JLabel(value);
        v.setFont(FONT.deriveFont(Font.BOLD, 24f));
        v.setForeground(TEXT);
        v.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel l = new JLabel(label.toUpperCase());
        l.setFont(FONT.deriveFont(Font.BOLD, 10.5f));
        l.setForeground(Theme.MUTED);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        chip.add(v);
        chip.add(l);
        container.add(chip);
        return v;
    }

    private void openPassDialog(LeaveRequest request) {
        if (request == null) return;
        JDialog dialog = new JDialog(this, "Leave pass \u00b7 Request #" + request.getId(), true);
        dialog.setLayout(new BorderLayout());

        JPanel content = new JPanel();
        content.setBackground(WHITE);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBorder(new EmptyBorder(26, 30, 26, 30));

        JLabel title = new JLabel(request.getNameWithInitials());
        title.setFont(FONT.deriveFont(Font.BOLD, 20f));
        title.setForeground(TEXT);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel statusPill = statusBadge(request.getStatus());
        statusPill.setAlignmentX(Component.CENTER_ALIGNMENT);

        QrCanvas qr = new QrCanvas(leaveService.buildQrCode(request) + "|" + request.getNameWithInitials());
        qr.setPreferredSize(new Dimension(230, 230));
        qr.setMaximumSize(new Dimension(230, 230));
        qr.setAlignmentX(Component.CENTER_ALIGNMENT);
        qr.setBackground(WHITE);

        JLabel code = new JLabel("KDUSC-QR-" + String.format("%04d", request.getId()));
        code.setFont(FONT.deriveFont(Font.BOLD, 13f));
        code.setForeground(Theme.PRIMARY);
        code.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel details = new JPanel(new GridLayout(0, 2, 16, 10));
        details.setBackground(WHITE);
        details.setAlignmentX(Component.CENTER_ALIGNMENT);
        details.setMaximumSize(new Dimension(360, 200));
        addDetail(details, "Intake", request.getIntakeNumber());
        addDetail(details, "Registration", request.getRegistrationNumber());
        addDetail(details, "Phone", request.getPhoneNumber());
        addDetail(details, "Submitted", request.getSubmittedDate().toString());
        addDetail(details, "Address", request.getLeavingPeriodAddress());
        addDetail(details, "HoD approval", request.isHodApproved() ? "Granted" : "\u2014");
        addDetail(details, "Troop Cdr approval", request.isTroopApproved() ? "Granted" : "\u2014");

        content.add(title);
        content.add(Box.createVerticalStrut(8));
        content.add(statusPill);
        content.add(Box.createVerticalStrut(18));
        content.add(qr);
        content.add(Box.createVerticalStrut(10));
        content.add(code);
        content.add(Box.createVerticalStrut(18));
        content.add(details);
        content.add(Box.createVerticalStrut(16));
        JLabel note = new JLabel("Present this pass at the gate when leaving campus.");
        note.setFont(FONT.deriveFont(11.5f));
        note.setForeground(Theme.MUTED);
        note.setAlignmentX(Component.CENTER_ALIGNMENT);
        content.add(note);

        dialog.add(content, BorderLayout.CENTER);
        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private void addDetail(JPanel details, String key, String value) {
        JLabel k = new JLabel(key.toUpperCase());
        k.setFont(FONT.deriveFont(Font.BOLD, 10f));
        k.setForeground(Theme.MUTED);
        JLabel v = new JLabel(value == null || value.isBlank() ? "\u2014" : value);
        v.setFont(FONT.deriveFont(Font.PLAIN, 12.5f));
        v.setForeground(TEXT);
        JPanel box = new JPanel(new BorderLayout());
        box.setBackground(WHITE);
        box.add(k, BorderLayout.NORTH);
        box.add(v, BorderLayout.SOUTH);
        details.add(box);
    }

    private JLabel statusBadge(String status) {
        Color bg;
        Color fg;
        switch (status) {
            case "Approved" -> {
                bg = Theme.GREEN_PILL_BG;
                fg = Theme.GREEN_PILL_FG;
            }
            case "Not Approved" -> {
                bg = Theme.RED_PILL_BG;
                fg = Theme.RED_PILL_FG;
            }
            default -> {
                bg = Theme.AMBER_PILL_BG;
                fg = Theme.AMBER_PILL_FG;
            }
        }
        return pillLabel(" " + status.toUpperCase() + " ", bg, fg);
    }

    private JPanel pageShell(String title, String subtitle) {
        JPanel page = new JPanel(new BorderLayout(0, 22));
        page.setBackground(BG);

        JPanel titles = new JPanel();
        titles.setOpaque(false);
        titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));
        JLabel t = new JLabel(title);
        t.setFont(FONT.deriveFont(Font.BOLD, 22f));
        t.setForeground(TEXT);
        t.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel s = new JLabel(subtitle);
        s.setFont(FONT);
        s.setForeground(Theme.MUTED);
        s.setAlignmentX(Component.LEFT_ALIGNMENT);
        titles.add(t);
        titles.add(Box.createVerticalStrut(4));
        titles.add(s);
        page.add(titles, BorderLayout.NORTH);
        return page;
    }

    private JComponent tableInScroll(JTable table) {
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createCompoundBorder(roundBorder(Theme.BORDER, 14), new EmptyBorder(1, 1, 1, 1)));
        scroll.getViewport().setBackground(WHITE);
        styleScrollBar(scroll.getVerticalScrollBar());
        styleScrollBar(scroll.getHorizontalScrollBar());
        scroll.setPreferredSize(new Dimension(950, 470));
        return scroll;
    }

    private JTable styledTable(DefaultTableModel model) {
        JTable table = new JTable(model);
        table.setRowHeight(40);
        table.setFont(FONT);
        table.setForeground(TEXT);
        table.setBackground(WHITE);
        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setSelectionBackground(new Color(0xEE, 0xF2, 0xFF));
        table.setSelectionForeground(TEXT);
        table.setFillsViewportHeight(true);
        table.getTableHeader().setReorderingAllowed(false);

        JTableHeader header = table.getTableHeader();
        header.setPreferredSize(new Dimension(0, 44));
        header.setDefaultRenderer(new HeaderRenderer());
        table.setDefaultRenderer(Object.class, new BodyRenderer());
        return table;
    }

    private static class HeaderRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            setText(value == null ? "" : value.toString().toUpperCase());
            setFont(FONT.deriveFont(Font.BOLD, 11f));
            setForeground(new Color(100, 116, 139));
            setBackground(WHITE);
            setHorizontalAlignment(LEFT);
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER),
                    new EmptyBorder(0, 16, 0, 8)));
            return this;
        }
    }

    private static class BodyRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            setBorder(new EmptyBorder(0, 16, 0, 8));
            setFont(FONT);
            setHorizontalAlignment(LEFT);
            if (isSelected) {
                setBackground(new Color(0xEE, 0xF2, 0xFF));
                setForeground(TEXT);
            } else {
                setBackground(row % 2 == 0 ? WHITE : Theme.SOFT);
                setForeground(TEXT);
            }
            return this;
        }
    }

    private static class LinkRenderer extends BodyRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            c.setForeground(isSelected ? Theme.PRIMARY : new Color(0x43, 0x38, 0xCA));
            c.setFont(FONT.deriveFont(Font.BOLD, 12.5f));
            return c;
        }
    }

    private static class PillRenderer extends BodyRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            super.getTableCellRendererComponent(table, "", isSelected, hasFocus, row, column);
            String status = value == null ? "" : value.toString();
            Color bg;
            if ("Approved".equals(status)) {
                bg = Theme.GREEN_PILL_BG;
            } else if ("Not Approved".equals(status)) {
                bg = Theme.RED_PILL_BG;
            } else if ("Processing".equals(status)) {
                bg = Theme.AMBER_PILL_BG;
            } else {
                bg = new Color(0xF1, 0xF5, 0xF9);
            }
            putClientProperty("pillBg", bg);
            putClientProperty("pillText", status.isBlank() ? "\u2014" : status.toUpperCase());
            return this;
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Color bg = (Color) getClientProperty("pillBg");
            String label = (String) getClientProperty("pillText");
            g2.setFont(FONT.deriveFont(Font.BOLD, 10.5f));
            FontMetrics fm = g2.getFontMetrics();
            int tw = fm.stringWidth(label);
            int pw = Math.max(tw + 26, 78);
            int ph = 25;
            int x = 16;
            int y = (getHeight() - ph) / 2;
            g2.setColor(bg);
            g2.fillRoundRect(x, y, pw, ph, ph, ph);
            g2.setColor(TEXT);
            g2.drawString(label, x + (pw - tw) / 2f, y + (ph + fm.getAscent() - fm.getDescent()) / 2f - 1);
            g2.dispose();
        }
    }

    private DefaultTableModel nonEditableModel(Object[] columns) {
        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    private JComponent wrapCard(JComponent inner) {
        JPanel card = cardPanel();
        card.setLayout(new BorderLayout());
        card.add(inner, BorderLayout.CENTER);
        JPanel wrapper = new JPanel(new FlowLayout(FlowLayout.LEADING, 0, 0));
        wrapper.setOpaque(false);
        wrapper.add(card);
        return wrapper;
    }

    private JPanel cardPanel() {
        JPanel card = new JPanel();
        card.setBackground(WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(roundBorder(Theme.BORDER, 16), new EmptyBorder(24, 24, 24, 24)));
        return card;
    }

    private RoundBorder roundBorder(Color color, int radius) {
        return new RoundBorder(color, radius);
    }

    private GridBagConstraints grid() {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.insets = new Insets(0, 0, 14, 0);
        return gbc;
    }

    private void addLabeledRow(JPanel form, GridBagConstraints gbc, int y, String label, JComponent field) {
        gbc.gridx = 0;
        gbc.gridy = y * 2;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(0, 0, 6, 0);
        form.add(smallLabel(label), gbc);
        gbc.gridy = y * 2 + 1;
        gbc.insets = new Insets(0, 0, 14, 0);
        form.add(field, gbc);
    }

    private void addLabeledPair(JPanel form, GridBagConstraints gbc, int y, String l1, JComponent f1, String l2, JComponent f2) {
        gbc.gridy = y * 2;
        gbc.gridx = 0;
        gbc.gridwidth = 1;
        gbc.insets = new Insets(0, 0, 6, 10);
        form.add(smallLabel(l1), gbc);
        gbc.gridx = 1;
        gbc.insets = new Insets(0, 10, 6, 0);
        form.add(smallLabel(l2), gbc);
        gbc.gridx = 0;
        gbc.gridy = y * 2 + 1;
        gbc.insets = new Insets(0, 0, 14, 10);
        form.add(f1, gbc);
        gbc.gridx = 1;
        gbc.insets = new Insets(0, 10, 14, 0);
        form.add(f2, gbc);
    }

    private JLabel smallLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(FONT.deriveFont(Font.BOLD, 10.5f));
        label.setForeground(Theme.MUTED);
        return label;
    }

    private JLabel pillLabel(String text, Color bg, Color fg) {
        JLabel label = new JLabel(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(bg);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
                g2.dispose();
                super.paintComponent(g);
            }

            @Override
            public Dimension getPreferredSize() {
                FontMetrics fm = getFontMetrics(getFont());
                return new Dimension(fm.stringWidth(getText()) + 20, 24);
            }
        };
        label.setFont(FONT.deriveFont(Font.BOLD, 10.5f));
        label.setForeground(fg);
        label.setBorder(new EmptyBorder(0, 10, 0, 10));
        return label;
    }

    private JTextField textField() {
        JTextField field = new JTextField();
        field.setFont(FONT.deriveFont(13.5f));
        field.setForeground(TEXT);
        field.setBackground(WHITE);
        field.setCaretColor(Theme.PRIMARY);
        field.setColumns(14);
        decorate(field);
        return field;
    }

    private JPasswordField passwordField() {
        JPasswordField field = new JPasswordField();
        field.setFont(FONT.deriveFont(13.5f));
        field.setForeground(TEXT);
        field.setBackground(WHITE);
        field.setCaretColor(Theme.PRIMARY);
        field.setColumns(14);
        decorate(field);
        return field;
    }

    private void decorate(JTextField field) {
        RoundBorder normal = roundBorder(Theme.BORDER, 12);
        RoundBorder focused = roundBorder(Theme.PRIMARY, 12);
        field.setBorder(BorderFactory.createCompoundBorder(normal, new EmptyBorder(10, 14, 10, 14)));
        field.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                field.setBorder(BorderFactory.createCompoundBorder(focused, new EmptyBorder(10, 14, 10, 14)));
            }

            @Override
            public void focusLost(FocusEvent e) {
                field.setBorder(BorderFactory.createCompoundBorder(normal, new EmptyBorder(10, 14, 10, 14)));
            }
        });
    }

    private JTextArea area(int rows) {
        JTextArea ta = new JTextArea(rows, 16);
        ta.setFont(FONT.deriveFont(13.5f));
        ta.setForeground(TEXT);
        ta.setBackground(WHITE);
        ta.setLineWrap(true);
        ta.setWrapStyleWord(true);
        ta.setCaretColor(Theme.PRIMARY);
        return ta;
    }

    private JScrollPane scrollableArea(JTextArea ta) {
        JScrollPane pane = new JScrollPane(ta);
        RoundBorder normal = roundBorder(Theme.BORDER, 12);
        RoundBorder focused = roundBorder(Theme.PRIMARY, 12);
        pane.setBorder(BorderFactory.createCompoundBorder(normal, new EmptyBorder(8, 10, 8, 10)));
        pane.getViewport().setBackground(WHITE);
        styleScrollBar(pane.getVerticalScrollBar());
        ta.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                pane.setBorder(BorderFactory.createCompoundBorder(focused, new EmptyBorder(8, 10, 8, 10)));
            }

            @Override
            public void focusLost(FocusEvent e) {
                pane.setBorder(BorderFactory.createCompoundBorder(normal, new EmptyBorder(8, 10, 8, 10)));
            }
        });
        return pane;
    }

    private JButton primaryButton(String text) {
        return new PillButton(text, Theme.PRIMARY, WHITE, Theme.PRIMARY_HOVER, null);
    }

    private JButton successButton(String text) {
        return new PillButton(text, Theme.SUCCESS, WHITE, Theme.SUCCESS_HOVER, null);
    }

    private JButton dangerButton(String text) {
        return new PillButton(text, Theme.DANGER, WHITE, Theme.DANGER_HOVER, null);
    }

    private JButton ghostDarkButton(String text) {
        return new PillButton(text, new Color(255, 255, 255, 0), new Color(203, 213, 225),
                new Color(255, 255, 255, 24), new Color(255, 255, 255, 45));
    }

    private JButton linkButton(String text) {
        JButton button = new JButton(text);
        button.setFont(FONT.deriveFont(Font.BOLD, 12.5f));
        button.setForeground(Theme.PRIMARY);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setContentAreaFilled(false);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setOpaque(false);
        button.setHorizontalAlignment(SwingConstants.LEFT);
        return button;
    }

    private class PillButton extends JButton {
        private final Color baseBg;
        private final Color baseFg;
        private final Color hoverBg;
        private final Color borderColor;

        PillButton(String text, Color baseBg, Color baseFg, Color hoverBg, Color borderColor) {
            super(text);
            this.baseBg = baseBg;
            this.baseFg = baseFg;
            this.hoverBg = hoverBg;
            this.borderColor = borderColor;
            setFont(FONT.deriveFont(Font.BOLD, 13.5f));
            setForeground(baseFg);
            setContentAreaFilled(false);
            setFocusPainted(false);
            setBorderPainted(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setRolloverEnabled(true);
            setBorder(new EmptyBorder(11, 22, 11, 22));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Color fill = baseBg;
            Color fg = baseFg;
            if (!isEnabled()) {
                fill = mix(baseBg.getAlpha() == 0 ? new Color(148, 163, 184) : baseBg, WHITE, 0.55f);
                fg = mix(baseFg, WHITE, 0.35f);
            } else if (getModel().isPressed()) {
                fill = hoverBg == null ? mix(baseBg, Color.BLACK, 0.15f) : mix(hoverBg, Color.BLACK, 0.15f);
            } else if (getModel().isRollover()) {
                fill = hoverBg == null ? mix(baseBg, Color.BLACK, 0.08f) : hoverBg;
            }
            setForeground(fg);
            g2.setColor(fill);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
            if (borderColor != null && isEnabled()) {
                g2.setColor(borderColor);
                g2.setStroke(new BasicStroke(1.2f));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
            }
            g2.dispose();
            super.paintComponent(g);
        }

        @Override
        public Dimension getPreferredSize() {
            Dimension d = super.getPreferredSize();
            return new Dimension(d.width, Math.max(d.height, 44));
        }
    }

    private class SelectChip extends JToggleButton {
        SelectChip(String text) {
            super(text);
            setFont(FONT.deriveFont(Font.PLAIN, 13f));
            setContentAreaFilled(false);
            setFocusPainted(false);
            setBorderPainted(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(new EmptyBorder(9, 10, 9, 10));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (isSelected()) {
                g2.setColor(new Color(238, 242, 255));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.setColor(Theme.PRIMARY);
                g2.setStroke(new BasicStroke(1.4f));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
            } else {
                g2.setColor(getModel().isRollover() ? Theme.SOFT : WHITE);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.setColor(Theme.BORDER);
                g2.setStroke(new BasicStroke(1.2f));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
            }
            g2.dispose();
            setForeground(isSelected() ? Theme.PRIMARY : TEXT);
            setFont(isSelected() ? FONT.deriveFont(Font.BOLD, 13f) : FONT.deriveFont(Font.PLAIN, 13f));
            super.paintComponent(g);
        }

        @Override
        public Dimension getPreferredSize() {
            return new Dimension(super.getPreferredSize().width, 42);
        }
    }

    private JButton sidebarButton(String text) {
        JButton button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (Boolean.TRUE.equals(getClientProperty("active"))) {
                    g2.setColor(new Color(99, 102, 241, 85));
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                } else if (getModel().isRollover()) {
                    g2.setColor(new Color(255, 255, 255, 18));
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                }
                g2.dispose();
                super.paintComponent(g);
            }
        };
        button.setFont(FONT.deriveFont(Font.BOLD, 13f));
        button.setForeground(new Color(203, 213, 225));
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setContentAreaFilled(false);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setOpaque(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setForeground(WHITE);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                button.setForeground(new Color(203, 213, 225));
            }
        });
        return button;
    }

    private static class Avatar extends JComponent {
        private final String initials;

        Avatar(String initials) {
            this.initials = initials;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(new Color(99, 102, 241));
            g2.fillOval(0, 0, getWidth(), getHeight());
            g2.setColor(WHITE);
            g2.setFont(FONT.deriveFont(Font.BOLD, 13f));
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(initials, (getWidth() - fm.stringWidth(initials)) / 2f,
                    (getHeight() + fm.getAscent() - fm.getDescent()) / 2f);
            g2.dispose();
        }
    }

    private record RoundBorder(Color color, int radius) implements Border {
        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.setStroke(new BasicStroke(1.2f));
            g2.drawRoundRect(x, y, width - 1, height - 1, radius, radius);
            g2.dispose();
        }

        @Override
        public Insets getBorderInsets(Component c) {
            return new Insets(2, 2, 2, 2);
        }

        @Override
        public boolean isBorderOpaque() {
            return false;
        }
    }

    private void styleScrollBar(JScrollBar bar) {
        bar.setUI(new BasicScrollBarUI() {
            @Override
            protected void configureScrollBarColors() {
                this.thumbColor = new Color(203, 213, 225);
                this.trackColor = WHITE;
            }

            @Override
            protected JButton createDecreaseButton(int orientation) {
                return invisibleButton();
            }

            @Override
            protected JButton createIncreaseButton(int orientation) {
                return invisibleButton();
            }

            @Override
            protected void paintThumb(Graphics g, JComponent c, Rectangle thumbBounds) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(thumbColor);
                if (thumbBounds.width > thumbBounds.height) {
                    g2.fillRoundRect(thumbBounds.x + 4, thumbBounds.y + 3, thumbBounds.width - 8, thumbBounds.height - 6, 8, 8);
                } else {
                    g2.fillRoundRect(thumbBounds.x + 3, thumbBounds.y + 4, thumbBounds.width - 6, thumbBounds.height - 8, 8, 8);
                }
                g2.dispose();
            }

            @Override
            protected void paintTrack(Graphics g, JComponent c, Rectangle trackBounds) {
                g.setColor(trackColor);
                g.fillRect(trackBounds.x, trackBounds.y, trackBounds.width, trackBounds.height);
            }

            private JButton invisibleButton() {
                return new JButton() {
                    @Override
                    public Dimension getPreferredSize() {
                        return new Dimension(0, 0);
                    }
                };
            }
        });
        bar.setPreferredSize(new Dimension(9, 9));
        bar.setUnitIncrement(16);
    }

    private void toast(String message, Color accent) {
        Window owner = SwingUtilities.getWindowAncestor(this);
        JDialog dialog = new JDialog(owner);
        dialog.setUndecorated(true);
        try {
            dialog.setOpacity(1f);
        } catch (UnsupportedOperationException ignored) {
        }
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 12)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(TEXT);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
                g2.dispose();
            }
        };
        panel.setOpaque(false);
        JPanel dot = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(accent);
                g2.fillOval(0, 0, 10, 10);
                g2.dispose();
            }
        };
        dot.setOpaque(false);
        dot.setPreferredSize(new Dimension(10, 10));
        JLabel label = new JLabel(message);
        label.setForeground(WHITE);
        label.setFont(FONT.deriveFont(Font.BOLD, 12.5f));
        panel.add(dot);
        panel.add(label);
        dialog.add(panel);
        dialog.setSize(panel.getPreferredSize().width + 32, panel.getPreferredSize().height + 10);
        dialog.setLocation(owner.getX() + (owner.getWidth() - dialog.getWidth()) / 2,
                owner.getY() + owner.getHeight() - dialog.getHeight() - 48);
        dialog.setVisible(true);
        javax.swing.Timer fade = new javax.swing.Timer(24, null);
        fade.addActionListener(ev -> {
            float o = dialog.getOpacity() - 0.06f;
            if (o <= 0f) {
                fade.stop();
                dialog.dispose();
            } else {
                try {
                    dialog.setOpacity(o);
                } catch (Exception ex) {
                    fade.stop();
                    dialog.dispose();
                }
            }
        });
        javax.swing.Timer delay = new javax.swing.Timer(2100, ev -> fade.start());
        delay.setRepeats(false);
        delay.start();
    }

    private void errorDialog(String message) {
        JOptionPane.showMessageDialog(this, message, "Check your details", JOptionPane.ERROR_MESSAGE);
    }

    private String initialsOf(String fullName) {
        StringBuilder sb = new StringBuilder();
        for (String part : fullName.trim().split("\\s+")) {
            if (!part.isEmpty() && Character.isLetter(part.charAt(0))) {
                sb.append(Character.toUpperCase(part.charAt(0)));
            }
            if (sb.length() == 2) break;
        }
        return sb.length() == 0 ? "?" : sb.toString();
    }

    private static Color mix(Color a, Color b, float ratio) {
        int r = Math.round(a.getRed() + (b.getRed() - a.getRed()) * ratio);
        int g = Math.round(a.getGreen() + (b.getGreen() - a.getGreen()) * ratio);
        int bl = Math.round(a.getBlue() + (b.getBlue() - a.getBlue()) * ratio);
        return new Color(r, g, bl);
    }

    private static class QrCanvas extends JComponent {
        private static final int SIZE = 25;
        private final boolean[][] modules;

        QrCanvas(String payload) {
            modules = build(payload);
            setOpaque(true);
        }

        private static boolean[][] build(String payload) {
            boolean[][] m = new boolean[SIZE][SIZE];
            java.util.Random random = new java.util.Random(payload.hashCode());
            for (int y = 0; y < SIZE; y++) {
                for (int x = 0; x < SIZE; x++) {
                    m[y][x] = random.nextDouble() < 0.45;
                }
            }
            stampFinder(m, 0, 0);
            stampFinder(m, SIZE - 7, 0);
            stampFinder(m, 0, SIZE - 7);
            return m;
        }

        private static void stampFinder(boolean[][] m, int ox, int oy) {
            for (int dy = -1; dy <= 7; dy++) {
                for (int dx = -1; dx <= 7; dx++) {
                    int x = ox + dx;
                    int y = oy + dy;
                    if (x < 0 || y < 0 || x >= SIZE || y >= SIZE) continue;
                    if (dx >= 0 && dy >= 0 && dx < 7 && dy < 7) {
                        int d = Math.max(Math.abs(dx - 3), Math.abs(dy - 3));
                        m[y][x] = d == 3 || d <= 1;
                    } else {
                        m[y][x] = false;
                    }
                }
            }
        }

        @Override
        protected void paintComponent(Graphics g) {
            g.setColor(getBackground());
            g.fillRect(0, 0, getWidth(), getHeight());
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(new Color(17, 24, 39));
            int pad = 12;
            int cell = (Math.min(getWidth(), getHeight()) - pad * 2) / SIZE;
            int offset = pad + (Math.min(getWidth(), getHeight()) - pad * 2 - cell * SIZE) / 2;
            for (int y = 0; y < SIZE; y++) {
                for (int x = 0; x < SIZE; x++) {
                    if (modules[y][x]) {
                        g2.fillRoundRect(offset + x * cell, pad + y * cell, cell - 1, cell - 1, cell / 2, cell / 2);
                    }
                }
            }
            g2.dispose();
        }
    }
}
