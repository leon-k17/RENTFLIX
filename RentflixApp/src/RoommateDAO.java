import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RoommateDAO {

    private Connection connection;

    public RoommateDAO(Connection connection) {
        this.connection = connection;
    }

    // Save or update user preferences
    public boolean saveUserPreferences(UserPreferences preferences) {
        try {
            UserPreferences existing = getUserPreferences(preferences.getUserId());

            if (existing != null) {
                return updateUserPreferences(preferences);
            } else {
                return insertUserPreferences(preferences);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Insert new preferences
    private boolean insertUserPreferences(UserPreferences pref) throws SQLException {
        String sql = "INSERT INTO user_preferences (user_id, budget_min, budget_max, " +
                "food_type, lifestyle, sleep_time, cleanliness_level, smoking, pets) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, pref.getUserId());
            stmt.setDouble(2, pref.getBudgetMin());
            stmt.setDouble(3, pref.getBudgetMax());
            stmt.setString(4, pref.getFoodType());
            stmt.setString(5, pref.getLifestyle());
            stmt.setString(6, pref.getSleepTime());
            stmt.setInt(7, pref.getCleanlinessLevel());
            stmt.setBoolean(8, pref.isSmoking());
            stmt.setBoolean(9, pref.isPets());

            return stmt.executeUpdate() > 0;
        }
    }

    // Update existing preferences
    private boolean updateUserPreferences(UserPreferences pref) throws SQLException {
        String sql = "UPDATE user_preferences SET budget_min = ?, budget_max = ?, " +
                "food_type = ?, lifestyle = ?, sleep_time = ?, cleanliness_level = ?, " +
                "smoking = ?, pets = ?, updated_at = CURRENT_TIMESTAMP " +
                "WHERE user_id = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setDouble(1, pref.getBudgetMin());
            stmt.setDouble(2, pref.getBudgetMax());
            stmt.setString(3, pref.getFoodType());
            stmt.setString(4, pref.getLifestyle());
            stmt.setString(5, pref.getSleepTime());
            stmt.setInt(6, pref.getCleanlinessLevel());
            stmt.setBoolean(7, pref.isSmoking());
            stmt.setBoolean(8, pref.isPets());
            stmt.setInt(9, pref.getUserId());

            return stmt.executeUpdate() > 0;
        }
    }

    // Get user preferences by userId
    public UserPreferences getUserPreferences(int userId) throws SQLException {
        String sql = "SELECT * FROM user_preferences WHERE user_id = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return extractUserPreferences(rs);
            }
        }
        return null;
    }

    // Get all user preferences except current user
    public List<UserPreferences> getAllUserPreferences(int excludeUserId) throws SQLException {
        String sql = "SELECT * FROM user_preferences WHERE user_id != ?";
        List<UserPreferences> prefList = new ArrayList<>();

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, excludeUserId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                prefList.add(extractUserPreferences(rs));
            }
        }
        return prefList;
    }

    // Find compatible roommates (returns list of CompatibilityResult)
    public List<CompatibilityResult> findCompatibleRoommates(int userId, double minScore) throws SQLException {
        UserPreferences currentPref = getUserPreferences(userId);
        if (currentPref == null) {
            throw new SQLException("User preferences not found. Please set your preferences first.");
        }

        List<UserPreferences> others = getAllUserPreferences(userId);
        List<CompatibilityResult> results = new ArrayList<>();

        for (UserPreferences otherPref : others) {
            double score = MatchingEngine.calculateCompatibility(currentPref, otherPref);
            if (score >= minScore) {
                String name = getUserName(otherPref.getUserId());
                String email = getUserEmail(otherPref.getUserId());
                results.add(new CompatibilityResult(otherPref.getUserId(), name, email, score, otherPref));
            }
        }

        // Sort descending by score
        results.sort(null);
        return results;
    }

    // Save or update match in matches table
    public void saveMatch(int user1Id, int user2Id, double score) throws SQLException {
        String sql = "INSERT INTO matches (user1_id, user2_id, score, matched_on, is_notified, user1_accepts, user2_accepts) " +
                "VALUES (?, ?, ?, NOW(), FALSE, FALSE, FALSE) " +
                "ON DUPLICATE KEY UPDATE score = VALUES(score), matched_on = VALUES(matched_on), is_notified = FALSE";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, user1Id);
            stmt.setInt(2, user2Id);
            stmt.setDouble(3, score);
            stmt.executeUpdate();
        }
    }

    private UserPreferences extractUserPreferences(ResultSet rs) throws SQLException {
        UserPreferences pref = new UserPreferences();
        pref.setUserId(rs.getInt("user_id"));
        pref.setBudgetMin(rs.getDouble("budget_min"));
        pref.setBudgetMax(rs.getDouble("budget_max"));
        pref.setFoodType(rs.getString("food_type"));
        pref.setLifestyle(rs.getString("lifestyle"));
        pref.setSleepTime(rs.getString("sleep_time"));
        pref.setCleanlinessLevel(rs.getInt("cleanliness_level"));
        pref.setSmoking(rs.getBoolean("smoking"));
        pref.setPets(rs.getBoolean("pets"));
        pref.setCreatedAt(rs.getTimestamp("created_at"));
        pref.setUpdatedAt(rs.getTimestamp("updated_at"));
        return pref;
    }

    private String getUserName(int userId) throws SQLException {
        String sql = "SELECT full_name FROM users WHERE user_id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getString("full_name");
            }
        }
        return "Unknown User";
    }

    private String getUserEmail(int userId) throws SQLException {
        String sql = "SELECT email FROM users WHERE user_id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getString("email");
            }
        }
        return "";
    }

    public boolean hasPreferences(int userId) {
        try {
            return getUserPreferences(userId) != null;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Retrieve matches for a user
    public List<Match> getMatchesForUser(int userId) throws SQLException {
        String sql = "SELECT * FROM matches WHERE user1_id = ? OR user2_id = ? ORDER BY matched_on DESC";
        List<Match> matches = new ArrayList<>();

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            stmt.setInt(2, userId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                matches.add(new Match(
                        rs.getInt("user1_id"),
                        rs.getInt("user2_id"),
                        rs.getDouble("score"),
                        rs.getTimestamp("matched_on"),
                        rs.getBoolean("is_notified"),
                        rs.getBoolean("user1_accepts"),
                        rs.getBoolean("user2_accepts")
                ));
            }
        }
        return matches;
    }

    // Update acceptance status for mutual confirmation
    public void updateAcceptance(int userId, int otherUserId, boolean accepted) throws SQLException {
        String sql;
        if (userId < otherUserId) {
            sql = "UPDATE matches SET user1_accepts = ? WHERE user1_id = ? AND user2_id = ?";
        } else {
            sql = "UPDATE matches SET user2_accepts = ? WHERE user1_id = ? AND user2_id = ?";
        }

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setBoolean(1, accepted);
            if (userId < otherUserId) {
                stmt.setInt(2, userId);
                stmt.setInt(3, otherUserId);
            } else {
                stmt.setInt(2, otherUserId);
                stmt.setInt(3, userId);
            }
            stmt.executeUpdate();
        }
    }
}
