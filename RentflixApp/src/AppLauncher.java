import javax.swing.*;

public class AppLauncher {
    public static void main(String[] args) {
        System.out.println("🚀 Starting RENTFLIX Application...");

        // ✅ Create shared DatabaseManager once
        DatabaseManager dbManager = new DatabaseManager();

        // ✅ Apply system look and feel
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            System.out.println("✅ Look and feel set successfully");
        } catch (Exception e) {
            System.err.println("⚠️ Error setting look and feel:");
            e.printStackTrace();
        }

        // ✅ Ask which portal to open
        SwingUtilities.invokeLater(() -> {
            String[] options = {"Student Portal", "Landlord Portal"};
            int choice = JOptionPane.showOptionDialog(
                    null,
                    "Welcome to RENTFLIX!\nChoose which portal you want to open:",
                    "Select Portal",
                    JOptionPane.DEFAULT_OPTION,
                    JOptionPane.PLAIN_MESSAGE,
                    null,
                    options,
                    options[0]
            );

            if (choice == 1) {
                // 🏢 Open LandlordAuth
                System.out.println("Opening Landlord Portal...");
                new LandlordAuth(dbManager);
            } else {
                // 👩‍🎓 Open Student Auth
                System.out.println("Opening Student Portal...");
                new RentflixAuth(dbManager);
            }
        });
    }
}
