public class CompatibilityResult implements Comparable<CompatibilityResult> {
    private int userId;
    private String userName;
    private String userEmail;
    private double compatibilityScore;
    private UserPreferences userPreferences;

    public CompatibilityResult(int userId, String userName, String userEmail,
                               double compatibilityScore, UserPreferences userPreferences) {
        this.userId = userId;
        this.userName = userName;
        this.userEmail = userEmail;
        this.compatibilityScore = compatibilityScore;
        this.userPreferences = userPreferences;
    }

    public int getUserId() { return userId; }
    public String getUserName() { return userName; }
    public String getUserEmail() { return userEmail; }
    public double getCompatibilityScore() { return compatibilityScore; }
    public UserPreferences getUserPreferences() { return userPreferences; }

    public String getFormattedScore() {
        return String.format("%.1f%%", compatibilityScore);
    }

    public String getCompatibilityLevel() {
        if (compatibilityScore >= 85) return "Excellent";
        if (compatibilityScore >= 70) return "Good";
        if (compatibilityScore >= 50) return "Fair";
        return "Low";
    }

    public String getCleanliness() {
        int level = userPreferences.getCleanlinessLevel();
        switch (level) {
            case 0: return "VERY_CLEAN";
            case 1: return "MODERATE";
            case 2: return "RELAXED";
            default: return "UNKNOWN";
        }
    }

    public String getSmoking() {
        return userPreferences.isSmoking() ? "YES" : "NO";
    }

    public String getPets() {
        return userPreferences.isPets() ? "YES" : "NO";
    }

    @Override
    public int compareTo(CompatibilityResult other) {
        return Double.compare(other.compatibilityScore, this.compatibilityScore);
    }
}
