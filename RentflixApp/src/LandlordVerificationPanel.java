import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.io.File;

public class LandlordVerificationPanel extends JPanel {

    private static final long serialVersionUID = 1L;

    private int landlordId;
    private LandlordVerificationDAO verificationDAO;
    private JButton uploadPropertyDocBtn;
    private JButton uploadLicenseDocBtn;
    private JButton submitBtn;
    private JButton resetBtn;
    private JLabel statusLabel;

    private File propertyDocFile = null;
    private File licenseDocFile = null;

    public LandlordVerificationPanel(int landlordId, DatabaseManager dbManager) {
        this.landlordId = landlordId;
        this.verificationDAO = new LandlordVerificationDAO(dbManager.getConnection());

        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBackground(new Color(30, 0, 0));
        setBorder(new EmptyBorder(40, 40, 40, 40));

        // 🔹 Title
        JLabel titleLabel = new JLabel("Property Verification");
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 26));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        // 🔹 Status Label (for showing current verification status)
        statusLabel = new JLabel("Status: Not Submitted");
        statusLabel.setForeground(Color.LIGHT_GRAY);
        statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        statusLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        add(titleLabel);
        add(Box.createRigidArea(new Dimension(0, 10)));
        add(statusLabel);
        add(Box.createRigidArea(new Dimension(0, 25)));

        // 🔹 Upload buttons
        uploadPropertyDocBtn = new JButton("Upload Property Document");
        uploadPropertyDocBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        uploadPropertyDocBtn.addActionListener(e -> selectPropertyDocument());

        uploadLicenseDocBtn = new JButton("Upload License or ID");
        uploadLicenseDocBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        uploadLicenseDocBtn.addActionListener(e -> selectLicenseDocument());

        // 🔹 Submit button
        submitBtn = new JButton("Submit for Verification");
        submitBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        submitBtn.addActionListener(e -> submitVerification());

        // 🔹 Reset button
        resetBtn = new JButton("Reset Documents");
        resetBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        resetBtn.addActionListener(e -> resetForm());

        add(uploadPropertyDocBtn);
        add(Box.createRigidArea(new Dimension(0, 15)));
        add(uploadLicenseDocBtn);
        add(Box.createRigidArea(new Dimension(0, 30)));
        add(submitBtn);
        add(Box.createRigidArea(new Dimension(0, 10)));
        add(resetBtn);
    }

    // 🔸 Select Property Document
    private void selectPropertyDocument() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Select Property Document");
        int result = fileChooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            propertyDocFile = fileChooser.getSelectedFile();
            uploadPropertyDocBtn.setText("Selected: " + propertyDocFile.getName());
        }
    }

    // 🔸 Select License / ID Document
    private void selectLicenseDocument() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Select License / ID Document");
        int result = fileChooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            licenseDocFile = fileChooser.getSelectedFile();
            uploadLicenseDocBtn.setText("Selected: " + licenseDocFile.getName());
        }
    }

    // 🔸 Submit Verification Documents
    private void submitVerification() {
        if (propertyDocFile == null || licenseDocFile == null) {
            JOptionPane.showMessageDialog(this,
                    "Please upload both documents before submitting.",
                    "Missing Documents",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        // 🔹 File validation
        if (!isValidFile(propertyDocFile) || !isValidFile(licenseDocFile)) {
            JOptionPane.showMessageDialog(this,
                    "Only PDF, JPG, and PNG files are allowed.",
                    "Invalid File Type",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        boolean success = verificationDAO.saveLandlordVerification(
                landlordId,
                propertyDocFile.getAbsolutePath(),
                licenseDocFile.getAbsolutePath()
        );

        if (success) {
            JOptionPane.showMessageDialog(this,
                    "Documents submitted successfully! Verification in progress.",
                    "Submitted",
                    JOptionPane.INFORMATION_MESSAGE);
            uploadPropertyDocBtn.setEnabled(false);
            uploadLicenseDocBtn.setEnabled(false);
            submitBtn.setEnabled(false);
            statusLabel.setText("Status: Pending Verification");
            statusLabel.setForeground(Color.ORANGE);
        } else {
            JOptionPane.showMessageDialog(this,
                    "Failed to submit verification. Please try again later.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    // 🔸 Reset Form
    private void resetForm() {
        propertyDocFile = null;
        licenseDocFile = null;
        uploadPropertyDocBtn.setText("Upload Property Document");
        uploadLicenseDocBtn.setText("Upload License or ID");
        uploadPropertyDocBtn.setEnabled(true);
        uploadLicenseDocBtn.setEnabled(true);
        submitBtn.setEnabled(true);
        statusLabel.setText("Status: Not Submitted");
        statusLabel.setForeground(Color.LIGHT_GRAY);
    }

    // 🔸 File type validation
    private boolean isValidFile(File file) {
        String name = file.getName().toLowerCase();
        return name.endsWith(".pdf") || name.endsWith(".jpg") || name.endsWith(".jpeg") || name.endsWith(".png");
    }
}
