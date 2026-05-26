class Goal {
    private String type;
    private double target;
    
    public Goal(String type, double target) { 
        this.type = type; 
        this.target = target; 
    }
    
    public String getType() { return type; }
    public double getTarget() { return target; }
    
    public int getProgress(double actual) { 
        return (int)Math.min(100, (actual / target) * 100); 
    }
    
    public String getStatus(double actual) {
        int p = getProgress(actual);
        return p >= 100 ? "Achieved" : p >= 70 ? "On Track" : 
               p >= 40 ? "In Progress" : "Needs Effort";
    }
    
    public String getUnit() {
        switch(type) { 
            case "Water": return "L"; 
            case "Sleep": return "hrs"; 
            case "Calories": return "kcal"; 
            case "Exercise": return "min"; 
            default: return ""; 
        }
    }
}
