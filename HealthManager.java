import java.util.*;

class HealthManager {
    private List<HealthRecord> records = new ArrayList<>();
    private List<Goal> goals = new ArrayList<>();
    private StreakTracker streakTracker;
    private ChallengeSystem challengeSystem;
    private AlertManager alertManager;
    private CorrelationAnalyzer correlationAnalyzer;
    
    public HealthManager() {
        updateAnalyzers();
        NutritionDataLoader.loadFromCSV("C:\\Users\\shash\\Downloads\\archive\\FINAL FOOD DATASET");
    }
    
    private void updateAnalyzers() {
        this.streakTracker = new StreakTracker(records);
        this.challengeSystem = new ChallengeSystem(records);
        this.alertManager = new AlertManager(records);
        this.correlationAnalyzer = new CorrelationAnalyzer(records);
    }
    
    public void addRecord(HealthRecord r) { 
        records.add(r);
        updateAnalyzers();
        challengeSystem.updateChallenges(r);
    }
    
    public void removeRecord(int i) { 
        if (i >= 0 && i < records.size()) {
            records.remove(i);
            updateAnalyzers();
        }
    }
    public List<HealthRecord> getRecords() { return records; }
    
    public void addGoal(Goal g) { 
        goals.removeIf(x -> x.getType().equals(g.getType())); 
        goals.add(g); 
    }
    public void removeGoal(int i) { 
        if (i >= 0 && i < goals.size()) goals.remove(i); 
    }
    public List<Goal> getGoals() { return goals; }
    
    public double getAvg(String f) { 
        return records.isEmpty() ? 0 : new WeeklyReport(records).getAvg(f); 
    }
    public WeeklyReport getReport() { 
        return new WeeklyReport(records); 
    }
    
    public List<String> getInsights() {
        List<String> in = new ArrayList<>();
        if (records.size() < 2) { 
            in.add("Add 2+ records to get insights."); 
            return in; 
        }
        double w = getAvg("water"), s = getAvg("sleep"), c = getAvg("cal"), e = getAvg("ex");
        in.add(w < 2 ? String.format("Low water: %.1fL (target 2.5L)", w) : 
               String.format("Good hydration: %.1fL/day", w));
        if (s < 6) in.add(String.format("Low sleep: %.1f hrs (target 7-9)", s));
        else if (s > 9) in.add(String.format("Too much sleep: %.1f hrs", s));
        else in.add(String.format("Great sleep: %.1f hrs", s));
        in.add(e < 20 ? String.format("Low exercise: %.0f min", e) : 
               String.format("Good activity: %.0f min/day", e));
        return in;
    }
    
    // NEW FEATURES
    
    // Feature 1: Streak Tracking
    public StreakTracker getStreakTracker() { return streakTracker; }
    
    // Feature 2: Challenges
    public ChallengeSystem getChallengeSystem() { return challengeSystem; }
    
    // Feature 3: Alerts
    public List<HealthAlert> getAlertsForNewRecord(HealthRecord r) {
        return alertManager.analyzeNewRecord(r);
    }
    
    // Feature 4: Correlation Analysis
    public String getSleepExerciseInsight() {
        return correlationAnalyzer.getSleepInsight();
    }
    
    public double getSleepExerciseCorrelation() {
        return correlationAnalyzer.getSleepExerciseCorrelation();
    }
    
    // Feature 5: Heatmap
    public HealthHeatmapPanel getHeatmapPanel() {
        return new HealthHeatmapPanel(records);
    }
    
    // Feature 6: Food Suggestions
    public List<FoodItem> suggestFoods(double remainingCalories) {
        return NutritionDataLoader.suggestByCalories(remainingCalories, 10);
    }
}
