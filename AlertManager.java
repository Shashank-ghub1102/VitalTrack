import java.util.*;

public class AlertManager {
    private List<HealthRecord> records;
    private List<HealthAlert> alerts = new ArrayList<>();
    private CorrelationAnalyzer analyzer;
    
    public AlertManager(List<HealthRecord> records) {
        this.records = records;
        this.analyzer = new CorrelationAnalyzer(records);
    }
    
    // Generate alerts for a newly added record
    public List<HealthAlert> analyzeNewRecord(HealthRecord newRecord) {
        alerts.clear();
        
        if (records.size() < 2) {
            alerts.add(new HealthAlert(HealthAlert.AlertType.INFO, 
                "Welcome!", "Great start! Keep logging to see patterns."));
            return alerts;
        }
        
        // Alert: Sleep anomaly
        double avgSleep = records.stream()
            .mapToDouble(HealthRecord::getSleep)
            .average().orElse(7);
        
        if (newRecord.getSleep() < avgSleep - 2) {
            alerts.add(new HealthAlert(HealthAlert.AlertType.CONCERN,
                "Sleep Alert", 
                String.format("Only %.1f hrs (your avg: %.1f). Everything okay? 😴", 
                    newRecord.getSleep(), avgSleep)));
        } else if (newRecord.getSleep() >= avgSleep + 1.5) {
            alerts.add(new HealthAlert(HealthAlert.AlertType.INFO,
                "Extra Rest", 
                String.format("Nice! %.1f hrs - above your average of %.1f. 😊", 
                    newRecord.getSleep(), avgSleep)));
        }
        
        // Alert: Water intake
        double avgWater = records.stream()
            .mapToDouble(HealthRecord::getWater)
            .average().orElse(2);
        
        if (newRecord.getWater() >= 2.5) {
            alerts.add(new HealthAlert(HealthAlert.AlertType.SUCCESS,
                "Hydration Goal", 
                "💧 Great water intake! You're staying hydrated."));
        } else if (newRecord.getWater() < avgWater - 0.5) {
            alerts.add(new HealthAlert(HealthAlert.AlertType.WARNING,
                "Low Water", 
                String.format("Only %.1fL today. Target: 2.5L 💧", newRecord.getWater())));
        }
        
        // Alert: Calorie extreme
        double avgCal = records.stream()
            .mapToInt(HealthRecord::getCalories)
            .average().orElse(2000);
        
        if (newRecord.getCalories() < avgCal - 400) {
            alerts.add(new HealthAlert(HealthAlert.AlertType.CONCERN,
                "Low Calorie Intake", 
                String.format("Only %d kcal logged (your avg: %.0f). Eating enough? 🍽️", 
                    newRecord.getCalories(), avgCal)));
        } else if (newRecord.getCalories() > avgCal + 500) {
            alerts.add(new HealthAlert(HealthAlert.AlertType.INFO,
                "High Calorie Day", 
                String.format("Logged %d kcal (usual: %.0f). Active day? 🔥", 
                    newRecord.getCalories(), avgCal)));
        }
        
        // Alert: Perfect day
        if ("Excellent".equals(newRecord.getRating())) {
            alerts.add(new HealthAlert(HealthAlert.AlertType.SUCCESS,
                "Excellent Day!", 
                "🎯 All metrics are hitting goals! Amazing work!"));
        }
        
        // Alert: Streak milestone
        int streak = getConsecutiveGoodDays();
        if (streak == 7) {
            alerts.add(new HealthAlert(HealthAlert.AlertType.SUCCESS,
                "🔥 7-Day Streak!", 
                "You've had 7 consecutive good days. Keep it up!"));
        } else if (streak == 14) {
            alerts.add(new HealthAlert(HealthAlert.AlertType.SUCCESS,
                "🔥 2-Week Streak!", 
                "Incredible! 14 days of consistency. You're a health champion!"));
        }
        
        // Alert: Correlation insight
        if (records.size() >= 5) {
            String insight = analyzer.getSleepInsight();
            if (!insight.startsWith("Add more")) {
                alerts.add(new HealthAlert(HealthAlert.AlertType.INFO,
                    "Pattern Detected", insight));
            }
        }
        
        return alerts;
    }
    
    private int getConsecutiveGoodDays() {
        int streak = 0;
        for (int i = records.size() - 1; i >= 0; i--) {
            if ("Excellent".equals(records.get(i).getRating()) || 
                "Good".equals(records.get(i).getRating())) {
                streak++;
            } else {
                break;
            }
        }
        return streak;
    }
    
    public List<HealthAlert> getAlerts() {
        return alerts;
    }
}
