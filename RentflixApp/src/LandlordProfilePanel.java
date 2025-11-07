import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class LandlordProfilePanel extends JPanel {

    private static final long serialVersionUID = 1L;

    private final int landlordId;
    private final DatabaseManager dbManager;

    private JPanel totalListingsLabel;
private JPanel inquiriesLabel;

    private JLabel verificationBadgeLabel;

    public LandlordProfilePanel(int landlordId, DatabaseManager dbManager) {
        this.landlordId = landlordId;
        this.dbManager = dbManager;

        setOpaque(false);
        setLayout(new BorderLayout());
        initComponents();
        loadLandlordData();
    }

    private void initComponents() {
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBackground(new Color(18, 18, 18));
        mainPanel.setBorder(new EmptyBorder(30, 40, 30, 40));

        JLabel titleLabel = new JLabel("Landlord Profile");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 32));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        mainPanel.add(titleLabel);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 30)));

        JPanel statsPanel = new JPanel(new GridLayout(1, 3, 15, 0));
        statsPanel.setBackground(new Color(18, 18, 18));
        statsPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 120));

        totalListingsLabel = createStatCard("Total Listings", "Loading...", "🏠");
        inquiriesLabel = createStatCard("Total Inquiries", "Loading...", "📧");

        verificationBadgeLabel = new JLabel("🔒 Checking Verification...");
        verificationBadgeLabel.setHorizontalAlignment(SwingConstants.CENTER);
        verificationBadgeLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        verificationBadgeLabel.setForeground(Color.LIGHT_GRAY);

        statsPanel.add(totalListingsLabel);
        statsPanel.add(inquiriesLabel);
        statsPanel.add(verificationBadgeLabel);

        mainPanel.add(statsPanel);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 40)));

        JLabel aboutLabel = new JLabel("Your Landlord Account Overview");
        aboutLabel.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        aboutLabel.setForeground(Color.GRAY);
        aboutLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        mainPanel.add(aboutLabel);

        JScrollPane scrollPane = new JScrollPane(mainPanel);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        add(scrollPane, BorderLayout.CENTER);
    }

    private JLabel createStatLabel(String text, Color color) {
        JLabel label = new JLabel(text, SwingConstants.CENTER);
        label.setFont(new Font("Segoe UI", Font.BOLD, 28));
        label.setForeground(color);
        return label;
    }

    private JPanel createStatCard(String label, String value, String icon) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(new Color(26, 26, 26));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(60, 60, 60), 1),
                new EmptyBorder(20, 20, 20, 20)
        ));

        JLabel iconLabel = new JLabel(icon, SwingConstants.CENTER);
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 40));
        iconLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 32));
        valueLabel.setForeground(new Color(200, 50, 50));
        valueLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel labelComp = new JLabel(label);
        labelComp.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        labelComp.setForeground(Color.GRAY);
        labelComp.setAlignmentX(Component.CENTER_ALIGNMENT);

        card.add(iconLabel);
        card.add(Box.createRigidArea(new Dimension(0, 10)));
        card.add(valueLabel);
        card.add(Box.createRigidArea(new Dimension(0, 5)));
        card.add(labelComp);

        card.putClientProperty("valueLabel", valueLabel);
        return card;
    }

    private void loadLandlordData() {
        SwingWorker<Void, Void> worker = new SwingWorker<>() {
            int totalListings = 0;
            int totalInquiries = 0;
            boolean isVerified = false;
            boolean hasVerificationRow = false;

            @Override
            protected Void doInBackground() throws Exception {
                Connection conn = dbManager.getConnection();

                // Fetch total property listings
                try (PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM properties WHERE landlord_id = ?")) {
                    ps.setInt(1, landlordId);
                    ResultSet rs = ps.executeQuery();
                    if (rs.next()) totalListings = rs.getInt(1);
                }

                // Fetch total tenant inquiries
                try (PreparedStatement ps = conn.prepareStatement(
                        "SELECT COUNT(*) FROM inquiries WHERE property_id IN (SELECT id FROM properties WHERE landlord_id = ?)")) {
                    ps.setInt(1, landlordId);
                    ResultSet rs = ps.executeQuery();
                    if (rs.next()) totalInquiries = rs.getInt(1);
                }

                // Fetch verification status
                try (PreparedStatement ps = conn.prepareStatement(
                        "SELECT verified FROM landlord_verification WHERE landlord_id = ?")) {
                    ps.setInt(1, landlordId);
                    ResultSet rs = ps.executeQuery();
                    if (rs.next()) {
                        hasVerificationRow = true;
                        isVerified = rs.getBoolean("verified");
                    }
                }

                return null;
            }

            @Override
            protected void done() {
                updateStats(totalListings, totalInquiries, isVerified, hasVerificationRow);
            }
        };
        worker.execute();
    }

    private void updateStats(int totalListings, int totalInquiries, boolean isVerified, boolean hasRow) {
        ((JLabel) totalListingsLabel.getComponent(2)).setText(String.valueOf(totalListings));
        ((JLabel) inquiriesLabel.getComponent(2)).setText(String.valueOf(totalInquiries));

        if (!hasRow) {
            verificationBadgeLabel.setText("🕓 Not Submitted");
            verificationBadgeLabel.setForeground(Color.LIGHT_GRAY);
        } else if (isVerified) {
            verificationBadgeLabel.setText("✔️ Verified Landlord");
            verificationBadgeLabel.setForeground(new Color(76, 175, 80));
        } else {
            verificationBadgeLabel.setText("⏳ Pending Verification");
            verificationBadgeLabel.setForeground(new Color(255, 165, 0));
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        GradientPaint gradient = new GradientPaint(
                0, 0, new Color(18, 18, 18),
                0, getHeight(), new Color(45, 25, 25)
        );
        g2d.setPaint(gradient);
        g2d.fillRect(0, 0, getWidth(), getHeight());
    }
}
