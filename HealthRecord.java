class HealthRecord extends HealthEntry {
    private double water, sleep;
    private int calories, exercise;
    private String mood;
    
    public HealthRecord(String date, double water, double sleep, int cal, int ex, String mood, String notes) {
        super(date, notes);
        this.water = water; 
        this.sleep = sleep; 
        this.calories = cal; 
        this.exercise = ex; 
        this.mood = mood;
    }
    
    public double getWater() { return water; }
    public double getSleep() { return sleep; }
    public int getCalories() { return calories; }
    public int getExercise() { return exercise; }
    public String getMood() { return mood; }
    
    public String getSummary() {
        return String.format("Water: %.1fL | Sleep: %.1f hrs | Cal: %d | Ex: %d min", 
            water, sleep, calories, exercise);
    }
    
    public String getRating() {
        int s = 0;
        if (water >= 2.5) s++;
        if (sleep >= 7 && sleep <= 9) s++;
        if (calories >= 1500 && calories <= 2500) s++;
        if (exercise >= 30) s++;
        return s == 4 ? "Excellent" : s == 3 ? "Good" : s == 2 ? "Average" : "Needs Work";
    }
}
