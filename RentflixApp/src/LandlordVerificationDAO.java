import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class LandlordVerificationDAO {

    private final Connection conn;

    public LandlordVerificationDAO(Connection conn) {
        this.conn = conn;
    }

    /**
     * Save landlord verification info.
     * If record exists, it updates instead of inserting a new one.
     */
    public boolean saveLandlordVerification(int landlordId, String propertyDocPath, String licenseDocPath) {
        String sql = "INSERT INTO landlord_verification (landlord_id, property_doc_path, license_doc_path, verified, submitted_at) " +
                     "VALUES (?, ?, ?, FALSE, NOW()) " +
                     "ON DUPLICATE KEY UPDATE property_doc_path=?, license_doc_path=?, submitted_at=NOW(), verified=FALSE";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, landlordId);
            ps.setString(2, propertyDocPath);
            ps.setString(3, licenseDocPath);
            // For ON DUPLICATE KEY UPDATE part
            ps.setString(4, propertyDocPath);
            ps.setString(5, licenseDocPath);

            int affectedRows = ps.executeUpdate();
            return affectedRows > 0;
        } catch (SQLException e) {
            System.err.println("Error saving landlord verification: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Check if landlord is verified.
     */
    public boolean isVerified(int landlordId) {
        String sql = "SELECT verified FROM landlord_verification WHERE landlord_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, landlordId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getBoolean("verified");
            }
        } catch (SQLException e) {
            System.err.println("Error checking verification: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }
}
