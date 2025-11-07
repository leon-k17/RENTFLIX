import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;

public class LandlordAuth extends JFrame {
    
    private DatabaseManager dbManager;
    public LandlordAuth() {
    this(new DatabaseManager());
}
    private JPanel mainPanel;
    private CardLayout cardLayout;
    private JPanel cardContainer;

    // Login fields
    private JTextField loginEmailField;
    private JPasswordField loginPasswordField;
    private JButton loginButton;
    private JButton switchToSignupButton;
    private JCheckBox showLoginPasswordCheckBox;

    // Signup fields
    private JTextField fullNameField;
    private JTextField signupEmailField;
    private JTextField phoneField;
    private JTextField aadharField;
    private JTextField addressField;
    private JPasswordField signupPasswordField;
    private JButton signupButton;
    private JButton switchToLoginButton;
    private JCheckBox showPasswordCheckBox;


    private final Color PRIMARY_RED = new Color(229, 62, 48); // Dark red for landlord
    private final Color HOVER_RED = new Color(165, 42, 42); // Brown-red hover
    private final Color BACKGROUND = new Color(18, 18, 18);
    private final Color CARD_BG = new Color(26, 26, 26);
    private final Color TEXT_PRIMARY = new Color(242, 242, 242);
    private final Color TEXT_SECONDARY = new Color(156, 163, 175);
    private final Color BORDER_COLOR = new Color(46, 46, 46);
    private final Color INPUT_BG = new Color(30, 30, 30);

   public LandlordAuth(DatabaseManager sharedDbManager) {
    this.dbManager = sharedDbManager;

    setTitle("RENTFLIX - Landlord Portal");
    setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    setSize(550, 750);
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
        mainPanel = new JPanel();
        mainPanel.setLayout(new GridBagLayout());
        mainPanel.setBackground(BACKGROUND);
        mainPanel.setBorder(new EmptyBorder(30, 30, 30, 30));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 0, 0);
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weightx = 1.0;

        JPanel cardPanel = createCardPanel();
        mainPanel.add(cardPanel, gbc);

        add(mainPanel);
    }

    private JPanel createCardPanel() {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(CARD_BG);
        card.setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(20, BORDER_COLOR),
                new EmptyBorder(40, 40, 40, 40)
        ));

        // Header
        JPanel headerPanel = new JPanel();
        headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));
        headerPanel.setBackground(CARD_BG);
        headerPanel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel iconLabel = new JLabel(" 🏢 ");
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 48));
        iconLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel titleLabel = new JLabel("RENTFLIX");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 36));
        titleLabel.setForeground(PRIMARY_RED);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitleLabel = new JLabel("Landlord Portal - Manage Your Properties");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitleLabel.setForeground(TEXT_SECONDARY);
        subtitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        headerPanel.add(iconLabel);
        headerPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        headerPanel.add(titleLabel);
        headerPanel.add(Box.createRigidArea(new Dimension(0, 8)));
        headerPanel.add(subtitleLabel);

        card.add(headerPanel);
        card.add(Box.createRigidArea(new Dimension(0, 35)));

        // CardLayout for login/signup switching
        cardLayout = new CardLayout();
        cardContainer = new JPanel(cardLayout);
        cardContainer.setBackground(CARD_BG);
        cardContainer.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel loginPanel = createLoginPanel();
        JPanel signupPanel = createSignupPanel();

        // Wrap signup panel in scroll pane
        JScrollPane signupScrollPane = new JScrollPane(signupPanel);
        signupScrollPane.setBorder(null);
        signupScrollPane.setBackground(CARD_BG);
        signupScrollPane.getVerticalScrollBar().setUnitIncrement(16);
        signupScrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);

        cardContainer.add(loginPanel, "LOGIN");
        cardContainer.add(signupScrollPane, "SIGNUP");

        card.add(cardContainer);

        return card;
    }

    private JPanel createLoginPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(CARD_BG);

        JLabel welcomeLabel = new JLabel("Welcome Back, Landlord");
        welcomeLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        welcomeLabel.setForeground(TEXT_PRIMARY);
        welcomeLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel instructionLabel = new JLabel("Sign in to manage your properties");
        instructionLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        instructionLabel.setForeground(TEXT_SECONDARY);
        instructionLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        panel.add(welcomeLabel);
        panel.add(Box.createRigidArea(new Dimension(0, 5)));
        panel.add(instructionLabel);
        panel.add(Box.createRigidArea(new Dimension(0, 25)));

        panel.add(createLabel("Email Address"));
        panel.add(Box.createRigidArea(new Dimension(0, 8)));
        loginEmailField = createStyledTextField("Enter your email", false);
        panel.add(loginEmailField);
        panel.add(Box.createRigidArea(new Dimension(0, 18)));

        panel.add(createLabel("Password"));
        panel.add(Box.createRigidArea(new Dimension(0, 8)));
        loginPasswordField = createStyledPasswordField("Enter your password");
        panel.add(loginPasswordField);
        panel.add(Box.createRigidArea(new Dimension(0, 10)));

        showLoginPasswordCheckBox = new JCheckBox("Show password");
        showLoginPasswordCheckBox.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        showLoginPasswordCheckBox.setBackground(CARD_BG);
        showLoginPasswordCheckBox.setForeground(TEXT_SECONDARY);
        showLoginPasswordCheckBox.setAlignmentX(Component.LEFT_ALIGNMENT);
        showLoginPasswordCheckBox.addActionListener(e -> {
            if (showLoginPasswordCheckBox.isSelected()) {
                loginPasswordField.setEchoChar((char) 0);
            } else {
                loginPasswordField.setEchoChar('\u2022');
            }
        });
        panel.add(showLoginPasswordCheckBox);
        panel.add(Box.createRigidArea(new Dimension(0, 25)));

        loginButton = createPrimaryButton("Sign In");
        loginButton.addActionListener(e -> handleLogin());
        panel.add(loginButton);
        panel.add(Box.createRigidArea(new Dimension(0, 15)));

        panel.add(createDividerPanel("or"));
        panel.add(Box.createRigidArea(new Dimension(0, 15)));

        switchToSignupButton = createSecondaryButton("Create Landlord Account");
        switchToSignupButton.addActionListener(e -> cardLayout.show(cardContainer, "SIGNUP"));
        panel.add(switchToSignupButton);

        return panel;
    }

    private JPanel createSignupPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(CARD_BG);

        JLabel createLabel = new JLabel("Create Landlord Account");
        createLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        createLabel.setForeground(TEXT_PRIMARY);
        createLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel instructionLabel = new JLabel("Register to list your properties on RENTFLIX");
        instructionLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        instructionLabel.setForeground(TEXT_SECONDARY);
        instructionLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        panel.add(createLabel);
        panel.add(Box.createRigidArea(new Dimension(0, 5)));
        panel.add(instructionLabel);
        panel.add(Box.createRigidArea(new Dimension(0, 20)));

        // Full Name
        panel.add(createLabel("Full Name"));
        panel.add(Box.createRigidArea(new Dimension(0, 8)));
        fullNameField = createStyledTextField("Enter your full name", false);
        panel.add(fullNameField);
        panel.add(Box.createRigidArea(new Dimension(0, 15)));

        // Email
        panel.add(createLabel("Email Address"));
        panel.add(Box.createRigidArea(new Dimension(0, 8)));
        signupEmailField = createStyledTextField("you@example.com", false);
        panel.add(signupEmailField);
        panel.add(Box.createRigidArea(new Dimension(0, 15)));

        // Phone
        panel.add(createLabel("Phone Number"));
        panel.add(Box.createRigidArea(new Dimension(0, 8)));
        phoneField = createStyledTextField("+91 XXXXX XXXXX", false);
        panel.add(phoneField);
        panel.add(Box.createRigidArea(new Dimension(0, 15)));

        // Aadhar Number
        panel.add(createLabel("Aadhar Number"));
        panel.add(Box.createRigidArea(new Dimension(0, 8)));
        aadharField = createStyledTextField("XXXX XXXX XXXX", false);
        panel.add(aadharField);
        panel.add(Box.createRigidArea(new Dimension(0, 15)));

        // Address
        panel.add(createLabel("Property Address"));
        panel.add(Box.createRigidArea(new Dimension(0, 8)));
        addressField = createStyledTextField("Enter your property address", false);
        panel.add(addressField);
        panel.add(Box.createRigidArea(new Dimension(0, 15)));

        // Password
        panel.add(createLabel("Password"));
        panel.add(Box.createRigidArea(new Dimension(0, 8)));
        signupPasswordField = createStyledPasswordField("Minimum 6 characters");
        panel.add(signupPasswordField);
        panel.add(Box.createRigidArea(new Dimension(0, 10)));

        // Show password checkbox
        showPasswordCheckBox = new JCheckBox("Show password");
        showPasswordCheckBox.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        showPasswordCheckBox.setBackground(CARD_BG);
        showPasswordCheckBox.setForeground(TEXT_SECONDARY);
        showPasswordCheckBox.setAlignmentX(Component.LEFT_ALIGNMENT);
        showPasswordCheckBox.addActionListener(e -> {
            if (showPasswordCheckBox.isSelected()) {
                signupPasswordField.setEchoChar((char) 0);
            } else {
                signupPasswordField.setEchoChar('\u2022');
            }
        });
        panel.add(showPasswordCheckBox);
        panel.add(Box.createRigidArea(new Dimension(0, 20)));

        // CREATE ACCOUNT BUTTON
        signupButton = createPrimaryButton("Create Landlord Account");
        signupButton.addActionListener(e -> handleSignup());
        panel.add(signupButton);
        panel.add(Box.createRigidArea(new Dimension(0, 15)));

        // Divider
        panel.add(createDividerPanel("or"));
        panel.add(Box.createRigidArea(new Dimension(0, 15)));

        // BACK TO LOGIN BUTTON
        switchToLoginButton = createSecondaryButton("Already have an account? Sign In");
        switchToLoginButton.addActionListener(e -> cardLayout.show(cardContainer, "LOGIN"));
        panel.add(switchToLoginButton);

        return panel;
    }

    private JLabel createLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 13));
        label.setForeground(TEXT_PRIMARY);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        return label;
    }

    private JTextField createStyledTextField(String placeholder, boolean isPassword) {
        JTextField field = new JTextField();
        field.setText(placeholder);
        field.setForeground(new Color(156, 163, 175));
        styleTextField(field);

        field.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                if (field.getText().equals(placeholder)) {
                    field.setText("");
                    field.setForeground(TEXT_PRIMARY);
                }
                field.setBorder(BorderFactory.createCompoundBorder(
                        new RoundedBorder(8, PRIMARY_RED),
                        new EmptyBorder(12, 16, 12, 16)
                ));
            }

            @Override
            public void focusLost(FocusEvent e) {
                if (field.getText().isEmpty()) {
                    field.setText(placeholder);
                    field.setForeground(new Color(156, 163, 175));
                }
                field.setBorder(BorderFactory.createCompoundBorder(
                        new RoundedBorder(8, BORDER_COLOR),
                        new EmptyBorder(12, 16, 12, 16)
                ));
            }
        });

        return field;
    }

    private JPasswordField createStyledPasswordField(String placeholder) {
        JPasswordField field = new JPasswordField();
        field.setEchoChar('\u2022');
        field.setText(placeholder);
        field.setForeground(new Color(156, 163, 175));
        styleTextField(field);

        field.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                if (new String(field.getPassword()).equals(placeholder)) {
                    field.setText("");
                    field.setForeground(TEXT_PRIMARY);
                }
                field.setBorder(BorderFactory.createCompoundBorder(
                        new RoundedBorder(8, PRIMARY_RED),
                        new EmptyBorder(12, 16, 12, 16)
                ));
            }

            @Override
            public void focusLost(FocusEvent e) {
                if (new String(field.getPassword()).isEmpty()) {
                    field.setText(placeholder);
                    field.setForeground(new Color(156, 163, 175));
                }
                field.setBorder(BorderFactory.createCompoundBorder(
                        new RoundedBorder(8, BORDER_COLOR),
                        new EmptyBorder(12, 16, 12, 16)
                ));
            }
        });

        return field;
    }

    private void styleTextField(JTextField field) {
        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        field.setBackground(INPUT_BG);
        field.setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(8, BORDER_COLOR),
                new EmptyBorder(12, 16, 12, 16)
        ));
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
        field.setAlignmentX(Component.LEFT_ALIGNMENT);
        field.setCaretColor(TEXT_PRIMARY);
    }

    private JButton createPrimaryButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setBackground(PRIMARY_RED);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setOpaque(true);

        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(HOVER_RED);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(PRIMARY_RED);
            }
        });

        return button;
    }

    private JButton createSecondaryButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        button.setBackground(INPUT_BG);
        button.setForeground(TEXT_PRIMARY);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(new Color(46, 46, 46));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(INPUT_BG);
            }
        });

        return button;
    }

    private JPanel createDividerPanel(String text) {
        JPanel dividerPanel = new JPanel();
        dividerPanel.setLayout(new BoxLayout(dividerPanel, BoxLayout.X_AXIS));
        dividerPanel.setBackground(CARD_BG);
        dividerPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        dividerPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 20));

        JSeparator leftSep = new JSeparator();
        leftSep.setForeground(BORDER_COLOR);

        JLabel orLabel = new JLabel(" " + text + " ");
        orLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        orLabel.setForeground(TEXT_SECONDARY);

        JSeparator rightSep = new JSeparator();
        rightSep.setForeground(BORDER_COLOR);

        dividerPanel.add(leftSep);
        dividerPanel.add(orLabel);
        dividerPanel.add(rightSep);

        return dividerPanel;
    }

    private boolean isPlaceholder(JTextField field, String placeholder) {
        return field.getText().equals(placeholder) || field.getText().isEmpty();
    }

    private boolean isPlaceholder(JPasswordField field, String placeholder) {
        String password = new String(field.getPassword());
        return password.equals(placeholder) || password.isEmpty();
    }

    private void handleLogin() {
        String email = loginEmailField.getText();
        String password = new String(loginPasswordField.getPassword());

        if (isPlaceholder(loginEmailField, "Enter your email") ||
            isPlaceholder(loginPasswordField, "Enter your password") ||
            email.isEmpty() || password.isEmpty()) {
            showErrorDialog("Please fill in all required fields");
            return;
        }

        loginButton.setEnabled(false);
        loginButton.setText("Signing in...");

        SwingWorker<Void, Void> worker = new SwingWorker<Void, Void>() {
            int landlordId = -1;
            String fullName = "";

            @Override
            protected Void doInBackground() throws Exception {
                // Check if user is landlord
                landlordId = dbManager.loginLandlord(email, password);
                if (landlordId != -1) {
                    fullName = dbManager.getLandlordName(landlordId);
                }
                System.out.println("Landlord login attempt for: " + email + ", Result: " + landlordId);
                return null;
            }

            @Override
            protected void done() {
                loginButton.setEnabled(true);
                loginButton.setText("Sign In");
                if (landlordId != -1) {
                    dispose();
                    SwingUtilities.invokeLater(() -> {
                        new LandlordApp(landlordId, fullName, dbManager);

                    });
                } else {
                    showErrorDialog("Invalid email or password!");
                }
            }
        };
        worker.execute();
    }

    private void handleSignup() {
        String fullName = fullNameField.getText();
        String email = signupEmailField.getText();
        String phone = phoneField.getText();
        String aadhar = aadharField.getText();
        String address = addressField.getText();
        String password = new String(signupPasswordField.getPassword());

        if (isPlaceholder(fullNameField, "Enter your full name") ||
            isPlaceholder(signupEmailField, "you@example.com") ||
            isPlaceholder(phoneField, "+91 XXXXX XXXXX") ||
            isPlaceholder(aadharField, "XXXX XXXX XXXX") ||
            isPlaceholder(addressField, "Enter your property address") ||
            isPlaceholder(signupPasswordField, "Minimum 6 characters") ||
            fullName.isEmpty() || email.isEmpty() || phone.isEmpty() ||
            aadhar.isEmpty() || address.isEmpty() ||
            password.isEmpty() || password.length() < 6) {
            showErrorDialog("Please enter valid details.\nPassword must be at least 6 characters.");
            return;
        }

        signupButton.setEnabled(false);
        signupButton.setText("Creating account...");

        SwingWorker<Void, Void> worker = new SwingWorker<Void, Void>() {
            boolean success = false;

            @Override
            protected Void doInBackground() throws Exception {
                success = dbManager.registerLandlord(email, password, fullName, phone, aadhar, address);
                return null;
            }

            @Override
            protected void done() {
                signupButton.setEnabled(true);
                signupButton.setText("Create Landlord Account");
                if (success) {
                    int landlordId = dbManager.loginLandlord(email, password);
                    dispose();
                    SwingUtilities.invokeLater(() -> {
                       new LandlordApp(landlordId, fullName, dbManager);

                    });
                } else {
                    showErrorDialog("Registration failed. Email may already exist.");
                }
            }
        };
        worker.execute();
    }

    private void showErrorDialog(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new LandlordAuth();
        });
    }
}

// RoundedBorder class (same as student auth)
class RoundedBorder extends AbstractBorder {
    private int radius;
    private Color color;

    RoundedBorder(int radius, Color color) {
        this.radius = radius;
        this.color = color;
    }

    @Override
    public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
        Graphics2D g2d = (Graphics2D) g.create();
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setColor(color);
        g2d.drawRoundRect(x, y, width - 1, height - 1, radius, radius);
        g2d.dispose();
    }

    @Override
    public Insets getBorderInsets(Component c) {
        return new Insets(1, 1, 1, 1);
    }

    @Override
    public Insets getBorderInsets(Component c, Insets insets) {
        insets.left = insets.top = insets.right = insets.bottom = 1;
        return insets;
    }
}
