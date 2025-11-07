import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.util.HashMap;
import java.util.Map;

public class LandlordApp extends JFrame {

    private CardLayout cardLayout;
    private JPanel contentPanel;
    private LandlordNavigationPanel navigationPanel;
    private DatabaseManager dbManager;

    private int landlordId;
    private String landlordName;
    private String currencySymbol = "₹";

    public LandlordApp(int landlordId, String landlordName, DatabaseManager sharedDbManager) {
        System.out.println("✅ LandlordApp launched with landlordId: " + landlordId + ", name: " + landlordName);
        this.landlordId = landlordId;
        this.landlordName = landlordName;
        this.dbManager = sharedDbManager;

        setTitle("RENTFLIX - Landlord Portal");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1280, 800);
        setLocationRelativeTo(null);
        setResizable(true);

        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        initComponents();
        setVisible(true);
    }

    private void initComponents() {
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(ThemeColors.BACKGROUND);

        navigationPanel = new LandlordNavigationPanel(this);
        mainPanel.add(navigationPanel, BorderLayout.WEST);

        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        contentPanel.setBackground(ThemeColors.BACKGROUND);

        // Add panels
        contentPanel.add(new LandlordDashboardPanel(landlordId, dbManager), "DASHBOARD");
        contentPanel.add(new ManagePropertiesPanel(landlordId, dbManager.getConnection()), "MANAGE_PROPERTIES");
        contentPanel.add(new AddListingPanel(landlordId, dbManager), "ADD_LISTING");
        contentPanel.add(new LandlordVerificationPanel(landlordId, dbManager), "VERIFICATION");
        contentPanel.add(new LandlordProfilePanel(landlordId, dbManager), "PROFILE");

        mainPanel.add(contentPanel, BorderLayout.CENTER);

        setContentPane(mainPanel);
        SwingUtilities.invokeLater(() -> { showPanel("DASHBOARD"); });
    }

    public void showPanel(String panelName) {
        System.out.println("Showing panel: " + panelName);
        cardLayout.show(contentPanel, panelName);
        if (navigationPanel != null) {
            navigationPanel.updateSelectedButton(panelName);
        }
    }

    public int getLandlordId() { return landlordId; }
    public String getLandlordName() { return landlordName; }
    public String getCurrencySymbol() { return currencySymbol; }
    public DatabaseManager getDB() { return dbManager; }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            DatabaseManager dbManager = new DatabaseManager();
            new LandlordApp(1, "Test Landlord", dbManager);
        });
    }
}

// ============================================================
// LANDLORD NAVIGATION PANEL - Exact Style as RentflixApp
// ============================================================

class LandlordNavigationPanel extends JPanel {
    private LandlordApp app;
    private JButton selectedButton;
    private Map<String, JButton> buttonMap;

    // Landlord theme colors
    private final Color LANDLORD_PRIMARY = new Color(139, 0, 0); // Dark red

    public LandlordNavigationPanel(LandlordApp app) {
        this.app = app;
        this.buttonMap = new HashMap<>();
        setPreferredSize(new Dimension(250, 0));
        setBackground(ThemeColors.CARD_BG);
        setLayout(new BorderLayout());
        setBorder(new EmptyBorder(20, 0, 20, 0));

        initComponents();
    }

    private void initComponents() {
        // Top panel: logo & subtitle
        JPanel topPanel = new JPanel();
        topPanel.setLayout(new BoxLayout(topPanel, BoxLayout.Y_AXIS));
        topPanel.setBackground(ThemeColors.CARD_BG);
        topPanel.setBorder(new EmptyBorder(0, 20, 30, 20));

        JLabel logoLabel = new JLabel("🏢 RENTFLIX");
        logoLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        logoLabel.setForeground(LANDLORD_PRIMARY);
        logoLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel subtitleLabel = new JLabel("Landlord Portal");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        subtitleLabel.setForeground(ThemeColors.TEXT_SECONDARY);
        subtitleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        topPanel.add(logoLabel);
        topPanel.add(Box.createRigidArea(new Dimension(0, 5)));
        topPanel.add(subtitleLabel);

        // Menu panel: vertical nav buttons
        JPanel menuPanel = new JPanel();
        menuPanel.setLayout(new BoxLayout(menuPanel, BoxLayout.Y_AXIS));
        menuPanel.setBackground(ThemeColors.CARD_BG);
        menuPanel.setBorder(new EmptyBorder(0, 10, 0, 10));

        addMenuItem(menuPanel, "🏠 Dashboard", "DASHBOARD", true);
        addMenuItem(menuPanel, "🏘️ My Properties", "MANAGE_PROPERTIES", false);
        addMenuItem(menuPanel, "➕ Add Listing", "ADD_LISTING", false);
        addMenuItem(menuPanel, "✓ Verification", "VERIFICATION", false);
        addMenuItem(menuPanel, "👤 Profile", "PROFILE", false);

        menuPanel.add(Box.createRigidArea(new Dimension(0, 20)));

        JSeparator separator = new JSeparator();
        separator.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        separator.setForeground(ThemeColors.BORDER);
        separator.setAlignmentX(Component.LEFT_ALIGNMENT);
        menuPanel.add(separator);
        menuPanel.add(Box.createRigidArea(new Dimension(0, 20)));

        // Logout button
        addLogoutButton(menuPanel);

        // Bottom panel: user info
        JPanel bottomPanel = new JPanel();
        bottomPanel.setBackground(ThemeColors.CARD_BG);
        bottomPanel.setBorder(new EmptyBorder(20, 20, 0, 20));
        bottomPanel.setLayout(new BoxLayout(bottomPanel, BoxLayout.Y_AXIS));

        JLabel userLabel = new JLabel(app.getLandlordName());
        userLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        userLabel.setForeground(ThemeColors.TEXT_PRIMARY);
        userLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel roleLabel = new JLabel("Landlord Account");
        roleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        roleLabel.setForeground(ThemeColors.TEXT_SECONDARY);
        roleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        bottomPanel.add(userLabel);
        bottomPanel.add(roleLabel);

        add(topPanel, BorderLayout.NORTH);
        add(new JScrollPane(menuPanel), BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);
    }

    private void addMenuItem(JPanel panel, String text, String panelName, boolean selected) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        button.setForeground(selected ? Color.WHITE : ThemeColors.TEXT_PRIMARY);
        button.setBackground(selected ? LANDLORD_PRIMARY : ThemeColors.CARD_BG);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setOpaque(true);
        buttonMap.put(panelName, button);

        if (selected) selectedButton = button;

        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (button != selectedButton) {
                    button.setBackground(new Color(40, 40, 40));
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                if (button != selectedButton) {
                    button.setBackground(ThemeColors.CARD_BG);
                }
            }
        });

        button.addActionListener(e -> {
            if (selectedButton != null) {
                selectedButton.setBackground(ThemeColors.CARD_BG);
                selectedButton.setForeground(ThemeColors.TEXT_PRIMARY);
            }
            button.setBackground(LANDLORD_PRIMARY);
            button.setForeground(Color.WHITE);
            selectedButton = button;
            app.showPanel(panelName);
        });

        panel.add(button);
        panel.add(Box.createRigidArea(new Dimension(0, 5)));
    }

    private void addLogoutButton(JPanel panel) {
        JButton logoutButton = new JButton("🚪 Logout");
        logoutButton.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        logoutButton.setForeground(ThemeColors.TEXT_PRIMARY);
        logoutButton.setBackground(ThemeColors.CARD_BG);
        logoutButton.setFocusPainted(false);
        logoutButton.setBorderPainted(false);
        logoutButton.setHorizontalAlignment(SwingConstants.LEFT);
        logoutButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
        logoutButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        logoutButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        logoutButton.setOpaque(true);

        logoutButton.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                logoutButton.setBackground(new Color(40, 40, 40));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                logoutButton.setBackground(ThemeColors.CARD_BG);
            }
        });

        logoutButton.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to logout?",
                "Confirm Logout",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
            );
            if (confirm == JOptionPane.YES_OPTION) {
                app.dispose();
                new LandlordAuth();
            }
        });

        panel.add(logoutButton);
        panel.add(Box.createRigidArea(new Dimension(0, 5)));
    }

    public void updateSelectedButton(String panelName) {
        JButton button = buttonMap.get(panelName);
        if (button != null && button != selectedButton) {
            if (selectedButton != null) {
                selectedButton.setBackground(ThemeColors.CARD_BG);
                selectedButton.setForeground(ThemeColors.TEXT_PRIMARY);
            }
            button.setBackground(LANDLORD_PRIMARY);
            button.setForeground(Color.WHITE);
            selectedButton = button;
        }
    }
}

// ============================================================
// THEME COLORS (if not already defined)
// ============================================================

