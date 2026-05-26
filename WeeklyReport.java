import java.text.SimpleDateFormat;
import java.util.*;

class WeeklyReport extends HealthEntry {
    private List<HealthRecord> records;
    
    public WeeklyReport(List<HealthRecord> records) {
        super(new SimpleDateFormat("yyyy-MM-dd").format(new Date()), "Weekly");
        this.records = records;
    }
    
    public int getCount() { return records.size(); }
    
    public double getAvg(String field) {
        if (records.isEmpty()) return 0;
        double sum = 0;
        for (HealthRecord r : records) {
            switch(field) {
                case "water": sum += r.getWater(); break;
                case "sleep": sum += r.getSleep(); break;
                case "cal": sum += r.getCalories(); break;
                case "ex": sum += r.getExercise(); break;
            }
        }
        return sum / records.size();
    }
    
    public String getSummary() {
        return String.format("Water: %.1fL | Sleep: %.1f hrs | Cal: %.0f | Ex: %.0f min", 
            getAvg("water"), getAvg("sleep"), getAvg("cal"), getAvg("ex"));
    }
    
    public String getRating() {
        double s = getAvg("sleep"), w = getAvg("water"), e = getAvg("ex");
        return (s >= 7 && w >= 2.5 && e >= 30) ? "Excellent Week!" : 
               (s >= 6 && w >= 2) ? "Decent Week" : "Needs Improvement";
    }
}
