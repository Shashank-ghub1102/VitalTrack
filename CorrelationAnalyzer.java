import java.util.*;

public class CorrelationAnalyzer {
    private List<HealthRecord> records;
    
    public CorrelationAnalyzer(List<HealthRecord> records) {
        this.records = records;
    }
    
    // Calculate correlation between sleep and next day's exercise
    public double getSleepExerciseCorrelation() {
        if (records.size() < 2) return 0;
        
        List<Double> sleep = new ArrayList<>();
        List<Double> exercise = new ArrayList<>();
        
        for (int i = 0; i < records.size() - 1; i++) {
            sleep.add(records.get(i).getSleep());
            exercise.add((double) records.get(i + 1).getExercise());
        }
        
        return pearsonCorrelation(sleep, exercise);
    }
    
    // Calculate correlation between water intake and daily energy/rating
    public double getWaterEnergyCorrelation() {
        if (records.size() < 2) return 0;
        
        List<Double> water = records.stream()
            .map(HealthRecord::getWater)
            .toList();
        List<Double> ratings = records.stream()
            .map(r -> ratingToScore(r.getRating()))
            .toList();
        
        return pearsonCorrelation(water, ratings);
    }
    
    // Get personalized insight about sleep impact
    public String getSleepInsight() {
        double correlation = getSleepExerciseCorrelation();
        
        if (records.size() < 3) return "Add more data to see sleep impact.";
        
        double avgSleep = records.stream().mapToDouble(HealthRecord::getSleep).average().orElse(0);
        double lowSleepDays = records.stream()
            .filter(r -> r.getSleep() < avgSleep - 1)
            .count();
        
        if (lowSleepDays == 0) return "Great consistent sleep! No major dips detected.";
        
        double exerciseWhenRested = records.stream()
            .filter(r -> r.getSleep() >= avgSleep)
            .mapToInt(HealthRecord::getExercise)
            .average().orElse(0);
        
        double exerciseWhenTired = records.stream()
            .filter(r -> r.getSleep() < avgSleep - 1)
            .mapToInt(HealthRecord::getExercise)
            .average().orElse(0);
        
        double diff = ((exerciseWhenRested - exerciseWhenTired) / exerciseWhenRested) * 100;
        
        if (diff > 10) {
            return String.format("📊 Pattern: You exercise %.0f%% less when sleep deprived. "+
                "Each hour less sleep → ~%.0f min less activity.", diff, diff * 0.5);
        }
        return "Your sleep doesn't strongly affect exercise levels.";
    }
    
    private double pearsonCorrelation(List<Double> x, List<Double> y) {
        if (x.size() < 2 || x.size() != y.size()) return 0;
        
        double meanX = x.stream().mapToDouble(Double::doubleValue).average().orElse(0);
        double meanY = y.stream().mapToDouble(Double::doubleValue).average().orElse(0);
        
        double numerator = 0;
        double sumSqX = 0;
        double sumSqY = 0;
        
        for (int i = 0; i < x.size(); i++) {
            double dx = x.get(i) - meanX;
            double dy = y.get(i) - meanY;
            numerator += dx * dy;
            sumSqX += dx * dx;
            sumSqY += dy * dy;
        }
        
        double denominator = Math.sqrt(sumSqX * sumSqY);
        if (denominator == 0) return 0;
        
        return numerator / denominator;
    }
    
    private double ratingToScore(String rating) {
        return switch(rating) {
            case "Excellent" -> 4.0;
            case "Good" -> 3.0;
            case "Average" -> 2.0;
            default -> 1.0;
        };
    }
}
