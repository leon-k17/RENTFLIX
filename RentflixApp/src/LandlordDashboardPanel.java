import javax.swing.*;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class LandlordDashboardPanel extends JPanel {

    private final int landlordId;
    private final DatabaseManager dbManager;

    private JLabel totalPropertiesLabel;
    private JLabel verificationStatusLabel;
    private JLabel tenantInquiriesLabel;

    public LandlordDashboardPanel(int landlordId, DatabaseManager dbManager) {
        this.landlordId = landlordId;
        this.dbManager = dbManager;

        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBackground(new Color(30, 0, 0));

        totalPropertiesLabel = createStatLabel("Total Properties: Loading...");
        verificationStatusLabel = createStatLabel("Verification Status: Loading...");
        tenantInquiriesLabel = createStatLabel("Tenant Inquiries: Loading...");

        add(Box.createRigidArea(new Dimension(0, 30)));
        add(totalPropertiesLabel);
        add(Box.createRigidArea(new Dimension(0, 20)));
        add(verificationStatusLabel);
        add(Box.createRigidArea(new Dimension(0, 20)));
        add(tenantInquiriesLabel);

        loadStats();
    }

    private JLabel createStatLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 28));
        label.setForeground(Color.WHITE);
        label.setAlignmentX(Component.CENTER_ALIGNMENT);
        return label;
    }

    private void loadStats() {
        SwingWorker<Void, Void> worker = new SwingWorker<>() {

            int totalProperties = 0;
            String verificationStatus = "Unknown";
            int tenantInquiries = 0;

            @Override
            protected Void doInBackground() throws Exception {
                Connection conn = dbManager.getConnection();

                try (PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM properties WHERE landlord_id = ?")) {
                    ps.setInt(1, landlordId);
                    ResultSet rs = ps.executeQuery();
                    if (rs.next()) totalProperties = rs.getInt(1);
                }

                try (PreparedStatement ps = conn.prepareStatement("SELECT verified FROM landlord_verification WHERE landlord_id = ?")) {
                    ps.setInt(1, landlordId);
                    ResultSet rs = ps.executeQuery();
                    if (rs.next()) {
                        verificationStatus = rs.getBoolean("verified") ? "Verified" : "Pending Verification";
                    } else {
                        verificationStatus = "Not Submitted";
                    }
                }

                try (PreparedStatement ps = conn.prepareStatement(
                        "SELECT COUNT(*) FROM inquiries WHERE property_id IN (SELECT id FROM properties WHERE landlord_id = ?)")) {
                    ps.setInt(1, landlordId);
                    ResultSet rs = ps.executeQuery();
                    if (rs.next()) tenantInquiries = rs.getInt(1);
                }

                return null;
            }

            @Override
            protected void done() {
                totalPropertiesLabel.setText("Total Properties: " + totalProperties);
                verificationStatusLabel.setText("Verification Status: " + verificationStatus);
                tenantInquiriesLabel.setText("Tenant Inquiries: " + tenantInquiries);
            }
        };

        worker.execute();
    }
}
