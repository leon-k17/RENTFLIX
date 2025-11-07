import java.sql.Timestamp;

/**
 * Represents user preferences for roommate matching in RentFlix.
 */
public class UserPreferences {

    private int preferenceId;
    private int userId;
    private double budgetMin;
    private double budgetMax;
    private String foodType;
    private String lifestyle;
    private String sleepTime;
    private int cleanlinessLevel;  // Numeric scale, e.g., 1-5
    private boolean smoking;
    private boolean pets;
    private Timestamp createdAt;
    private Timestamp updatedAt;

    public UserPreferences() {
    }

    public UserPreferences(int userId, double budgetMin, double budgetMax,
                           String foodType, String lifestyle, String sleepTime,
                           int cleanlinessLevel, boolean smoking, boolean pets) {
        this.userId = userId;
        this.budgetMin = budgetMin;
        this.budgetMax = budgetMax;
        this.foodType = foodType;
        this.lifestyle = lifestyle;
        this.sleepTime = sleepTime;
        this.cleanlinessLevel = cleanlinessLevel;
        this.smoking = smoking;
        this.pets = pets;
    }

    // Getters and Setters

    public int getPreferenceId() {
        return preferenceId;
    }

    public void setPreferenceId(int preferenceId) {
        this.preferenceId = preferenceId;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public double getBudgetMin() {
        return budgetMin;
    }

    public void setBudgetMin(double budgetMin) {
        this.budgetMin = budgetMin;
    }

    public double getBudgetMax() {
        return budgetMax;
    }

    public void setBudgetMax(double budgetMax) {
        this.budgetMax = budgetMax;
    }

    public String getFoodType() {
        return foodType;
    }

    public void setFoodType(String foodType) {
        this.foodType = foodType;
    }

    public String getLifestyle() {
        return lifestyle;
    }

    public void setLifestyle(String lifestyle) {
        this.lifestyle = lifestyle;
    }

    public String getSleepTime() {
        return sleepTime;
    }

    public void setSleepTime(String sleepTime) {
        this.sleepTime = sleepTime;
    }

    public int getCleanlinessLevel() {
        return cleanlinessLevel;
    }

    public void setCleanlinessLevel(int cleanlinessLevel) {
        this.cleanlinessLevel = cleanlinessLevel;
    }

    public boolean isSmoking() {
        return smoking;
    }

    public void setSmoking(boolean smoking) {
        this.smoking = smoking;
    }

    public boolean isPets() {
        return pets;
    }

    public void setPets(boolean pets) {
        this.pets = pets;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    public Timestamp getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Timestamp updatedAt) {
        this.updatedAt = updatedAt;
    }
}
