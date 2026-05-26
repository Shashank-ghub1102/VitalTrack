public class Challenge {
    private String type;
    private double target;
    private int daysRequired;
    private String startDate;
    private String endDate;
    private int daysCompleted;
    
    public Challenge(String type, double target, int daysReq, String start, String end) {
        this.type = type;
        this.target = target;
        this.daysRequired = daysReq;
        this.startDate = start;
        this.endDate = end;
        this.daysCompleted = 0;
    }
    
    public String getType() { return type; }
    public double getTarget() { return target; }
    public int getDaysRequired() { return daysRequired; }
    public int getDaysCompleted() { return daysCompleted; }
    public int getProgress() { return (int) Math.min(100, (daysCompleted * 100.0) / daysRequired); }
    
    public void updateProgress(HealthRecord record) {
        if (checkMetric(record)) {
            daysCompleted++;
        }
    }
    
    private boolean checkMetric(HealthRecord record) {
        return switch(type) {
            case "Water" -> record.getWater() >= target;
            case "Sleep" -> record.getSleep() >= target;
            case "Exercise" -> record.getExercise() >= target;
            case "Calories" -> record.getCalories() >= target && record.getCalories() <= target + 300;
            default -> false;
        };
    }
    
    public String getDescription() {
        return String.format("Complete %d days with %s: %.0f %s", 
            daysRequired, type, target, getUnit());
    }
    
    public String getProgressText() {
        return String.format("%d/%d days completed (%d%%)", 
            daysCompleted, daysRequired, getProgress());
    }
    
    private String getUnit() {
        return switch(type) {
            case "Water" -> "L";
            case "Sleep" -> "hrs";
            case "Exercise" -> "min";
            case "Calories" -> "kcal";
            default -> "";
        };
    }
    
    public String getIcon() {
        return switch(type) {
            case "Water" -> "💧";
            case "Sleep" -> "😴";
            case "Exercise" -> "⚡";
            case "Calories" -> "🔥";
            default -> "🎯";
        };
    }
}
