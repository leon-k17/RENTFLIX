import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class MatchingEngine {
    // Weights (Sum to 1.0 for clarity)
    private static final double WEIGHT_BUDGET = 0.25;
    private static final double WEIGHT_FOOD = 0.10;
    private static final double WEIGHT_LIFESTYLE = 0.20;
    private static final double WEIGHT_SLEEP = 0.15;
    private static final double WEIGHT_CLEANLINESS = 0.15;
    private static final double WEIGHT_SMOKING = 0.10;
    private static final double WEIGHT_PETS = 0.05;

    /**
     * Calculates compatibility score between two preferences (0-100).
     */
    public static double calculateCompatibility(UserPreferences userPref, UserPreferences otherPref) {
        double budgetScore = calculateBudgetScore(userPref, otherPref);
        double foodScore = calculateFoodScore(userPref, otherPref);
        double lifestyleScore = calculateLifestyleScore(userPref, otherPref);
        double sleepScore = calculateSleepScore(userPref, otherPref);
        double cleanlinessScore = calculateCleanlinessScore(userPref, otherPref);
        double smokingScore = calculateSmokingScore(userPref, otherPref);
        double petsScore = calculatePetsScore(userPref, otherPref);

        double totalScore = (budgetScore * WEIGHT_BUDGET) +
                            (foodScore * WEIGHT_FOOD) +
                            (lifestyleScore * WEIGHT_LIFESTYLE) +
                            (sleepScore * WEIGHT_SLEEP) +
                            (cleanlinessScore * WEIGHT_CLEANLINESS) +
                            (smokingScore * WEIGHT_SMOKING) +
                            (petsScore * WEIGHT_PETS);

        // Convert to percentage
        return totalScore * 100;
    }

    // Budget overlap score: 0-1 scale
    private static double calculateBudgetScore(UserPreferences u1, UserPreferences u2) {
        double overlapMin = Math.max(u1.getBudgetMin(), u2.getBudgetMin());
        double overlapMax = Math.min(u1.getBudgetMax(), u2.getBudgetMax());
        double overlap = Math.max(0, overlapMax - overlapMin);
        double range1 = u1.getBudgetMax() - u1.getBudgetMin();
        double range2 = u2.getBudgetMax() - u2.getBudgetMin();

        double avgRange = (range1 + range2) / 2.0;
        if (avgRange == 0) {
            // If both ranges are zero, they match only if exact overlap
            return overlap > 0 ? 1.0 : 0.0;
        }
        return Math.min(overlap / avgRange, 1.0);
    }

    // Food score: 1 if same, 0.5 if one is 'BOTH'
    private static double calculateFoodScore(UserPreferences u1, UserPreferences u2) {
        String f1 = u1.getFoodType().toUpperCase();
        String f2 = u2.getFoodType().toUpperCase();
        if (f1.equals(f2)) return 1.0;
        if (f1.equals("BOTH") || f2.equals("BOTH")) return 0.5;
        return 0.0;
    }

    // Lifestyle score: 1 if same, 0.5 if 'BALANCED' involved
    private static double calculateLifestyleScore(UserPreferences u1, UserPreferences u2) {
        String l1 = u1.getLifestyle().toUpperCase();
        String l2 = u2.getLifestyle().toUpperCase();
        if (l1.equals(l2)) return 1.0;
        if (l1.equals("BALANCED") || l2.equals("BALANCED")) return 0.5;
        return 0.0;
    }

    // Sleep time score: 1 if same, 0.5 if 'FLEXIBLE'
    private static double calculateSleepScore(UserPreferences u1, UserPreferences u2) {
        String s1 = u1.getSleepTime().toUpperCase();
        String s2 = u2.getSleepTime().toUpperCase();
        if (s1.equals(s2)) return 1.0;
        if (s1.equals("FLEXIBLE") || s2.equals("FLEXIBLE")) return 0.5;
        return 0.0;
    }

    // Cleanliness level: 1-5 scale, score based on difference
    private static double calculateCleanlinessScore(UserPreferences u1, UserPreferences u2) {
        int c1 = u1.getCleanlinessLevel();
        int c2 = u2.getCleanlinessLevel();
        if (c1 == c2) return 1.0;
        int diff = Math.abs(c1 - c2);
        if (diff == 1) return 0.5;
        return 0.0;
    }

    // Smoking: match or not
    private static double calculateSmokingScore(UserPreferences u1, UserPreferences u2) {
        return u1.isSmoking() == u2.isSmoking() ? 1.0 : 0.0;
    }

    // Pets: match or not
    private static double calculatePetsScore(UserPreferences u1, UserPreferences u2) {
        return u1.isPets() == u2.isPets() ? 1.0 : 0.0;
    }

    // Sort success: by compatibility descending
    public static List<CompatibilityResult> sortMatches(List<CompatibilityResult> matches) {
        Collections.sort(matches);
        return matches;
    }

    // Filter by minimum score
    public static List<CompatibilityResult> filterByScore(List<CompatibilityResult> matches, double minScore) {
        List<CompatibilityResult> filtered = new ArrayList<>();
        for (CompatibilityResult match : matches) {
            if (match.getCompatibilityScore() >= minScore) {
                filtered.add(match);
            }
        }
        return filtered;
    }
}
