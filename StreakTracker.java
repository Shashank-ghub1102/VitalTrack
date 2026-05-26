import java.util.*;

public class StreakTracker {
    private List<HealthRecord> records;
    
    public StreakTracker(List<HealthRecord> records) {
        this.records = records;
    }
    
    // Current streak of "Good" or "Excellent" ratings
    public int getCurrentStreak() {
        if (records.isEmpty()) return 0;
        
        int streak = 0;
        for (int i = records.size() - 1; i >= 0; i--) {
            String rating = records.get(i).getRating();
            if ("Excellent".equals(rating) || "Good".equals(rating)) {
                streak++;
            } else {
                break;
            }
        }
        return streak;
    }
    
    // Longest streak ever achieved
    public int getLongestStreak() {
        if (records.isEmpty()) return 0;
        
        int maxStreak = 0;
        int currentStreak = 0;
        
        for (HealthRecord r : records) {
            String rating = r.getRating();
            if ("Excellent".equals(rating) || "Good".equals(rating)) {
                currentStreak++;
                maxStreak = Math.max(maxStreak, currentStreak);
            } else {
                currentStreak = 0;
            }
        }
        return maxStreak;
    }
    
    // Get streak status with emojis
    public String getStreakStatus() {
        int current = getCurrentStreak();
        
        if (current == 0) {
            return "🔄 Build your first streak!";
        } else if (current < 7) {
            return String.format("🔥 %d-day streak. Almost to 1 week!", current);
        } else if (current < 14) {
            return String.format("🔥🔥 %d-day streak. You're on fire!", current);
        } else if (current < 30) {
            return String.format("🔥🔥🔥 %d-day streak. Unstoppable!", current);
        } else {
            return String.format("👑 %d-day streak. You're a champion!", current);
        }
    }
    
    // Get milestone status
    public String getMilestoneStatus() {
        int current = getCurrentStreak();
        
        if (current < 7) {
            return String.format("Next: 7-day badge (%d more days)", 7 - current);
        } else if (current < 14) {
            return String.format("Next: 2-week badge (%d more days)", 14 - current);
        } else if (current < 30) {
            return String.format("Next: 30-day badge (%d more days)", 30 - current);
        } else {
            return "🏆 All milestones unlocked!";
        }
    }
    
    // Get badges earned
    public List<String> getEarnedBadges() {
        List<String> badges = new ArrayList<>();
        int longest = getLongestStreak();
        
        if (longest >= 7) badges.add("🔥 Week Warrior - 7 day streak");
        if (longest >= 14) badges.add("💪 Fortnight Fighter - 14 day streak");
        if (longest >= 30) badges.add("👑 30-Day Champion - 30 day streak");
        if (records.size() >= 30) badges.add("📊 Data Collector - 30+ entries");
        
        double avgRating = getAverageRating();
        if (avgRating >= 3.5) badges.add("⭐ Excellence Seeker - 3.5+ avg rating");
        
        return badges;
    }
    
    private double getAverageRating() {
        if (records.isEmpty()) return 0;
        return records.stream()
            .mapToDouble(r -> ratingToScore(r.getRating()))
            .average()
            .orElse(0);
    }
    
    private double ratingToScore(String rating) {
        return switch(rating) {
            case "Excellent" -> 4.0;
            case "Good" -> 3.0;
            case "Average" -> 2.0;
            default -> 1.0;
        };
    }
    
    public String getStreakSummary() {
        int current = getCurrentStreak();
        int longest = getLongestStreak();
        
        return String.format("Current: %d | Longest: %d | Records: %d", 
            current, longest, records.size());
    }
}
