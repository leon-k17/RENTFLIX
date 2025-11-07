import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PropertyDAO {
    private final Connection conn;

    public PropertyDAO(Connection conn) {
        this.conn = conn;
    }

    public List<Property> getPropertiesByLandlord(int landlordId) throws SQLException {
        List<Property> list = new ArrayList<>();
        String sql = "SELECT * FROM properties WHERE landlord_id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, landlordId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Property p = new Property();
                p.setId(rs.getInt("id"));
                p.setTitle(rs.getString("title"));
                p.setAddress(rs.getString("address"));
                p.setCity(rs.getString("city"));
                p.setPrice(rs.getDouble("price"));
                p.setBedrooms(rs.getInt("bedrooms"));
                p.setBathrooms(rs.getInt("bathrooms"));
                p.setDescription(rs.getString("description"));
                p.setImageUrl(rs.getString("image_url"));
                p.setStatus(rs.getString("status"));
                p.setPropertyType(rs.getString("property_type"));
                p.setVerified(rs.getBoolean("verified"));
                list.add(p);
            }
        }
        return list;
    }

    public boolean addProperty(Property p, int landlordId) throws SQLException {
        String sql = "INSERT INTO properties (title, address, city, price, bedrooms, bathrooms, description, image_url, landlord_id, status, property_type) VALUES (?,?,?,?,?,?,?,?,?,?,?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getTitle());
            ps.setString(2, p.getAddress());
            ps.setString(3, p.getCity());
            ps.setDouble(4, p.getPrice());
            ps.setInt(5, p.getBedrooms());
            ps.setInt(6, p.getBathrooms());
            ps.setString(7, p.getDescription());
            ps.setString(8, p.getImageUrl());
            ps.setInt(9, landlordId);
            ps.setString(10, p.getStatus());
            ps.setString(11, p.getPropertyType());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean deleteProperty(int propertyId) throws SQLException {
        String sql = "DELETE FROM properties WHERE id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, propertyId);
            return ps.executeUpdate() > 0;
        }
    }
}
