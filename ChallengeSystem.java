import java.util.*;

public class ChallengeSystem {
    private List<Challenge> challenges = new ArrayList<>();
    private List<HealthRecord> records;
    
    public ChallengeSystem(List<HealthRecord> records) {
        this.records = records;
        generateChallenges();
    }
    
    private void generateChallenges() {
        // Analyze weak areas
        if (records.size() < 2) return;
        
        double avgWater = records.stream().mapToDouble(HealthRecord::getWater).average().orElse(2);
        double avgSleep = records.stream().mapToDouble(HealthRecord::getSleep).average().orElse(7);
        double avgEx = records.stream().mapToInt(HealthRecord::getExercise).average().orElse(30);
        double avgCal = records.stream().mapToInt(HealthRecord::getCalories).average().orElse(2000);
        
        // Generate challenge for weakest metric
        if (avgWater < 2.5) {
            challenges.add(new Challenge("Water", 2.5, 5, "This Week", "End of Week"));
        }
        
        if (avgSleep < 7) {
            challenges.add(new Challenge("Sleep", 7.0, 4, "This Week", "End of Week"));
        }
        
        if (avgEx < 30) {
            challenges.add(new Challenge("Exercise", 30.0, 5, "This Week", "End of Week"));
        }
        
        // If no weak areas, create ambitious challenges
        if (challenges.isEmpty()) {
            challenges.add(new Challenge("Water", 2.5, 7, "This Week", "End of Week"));
            challenges.add(new Challenge("Sleep", 8.0, 5, "This Week", "End of Week"));
            challenges.add(new Challenge("Exercise", 35.0, 5, "This Week", "End of Week"));
        }
    }
    
    public void updateChallenges(HealthRecord newRecord) {
        for (Challenge c : challenges) {
            c.updateProgress(newRecord);
        }
    }
    
    public List<Challenge> getChallenges() {
        return challenges;
    }
    
    public int getCompletedChallenges() {
        return (int) challenges.stream()
            .filter(c -> c.getProgress() == 100)
            .count();
    }
    
    public String getChallengeStatus() {
        int total = challenges.size();
        int completed = getCompletedChallenges();
        return String.format("%d/%d Challenges - %d%%", 
            completed, total, (completed * 100) / Math.max(1, total));
    }
}
