abstract class HealthEntry {
    protected String date, notes;
    
    public HealthEntry(String date, String notes) { 
        this.date = date; 
        this.notes = notes; 
    }
    
    public abstract String getSummary();
    public abstract String getRating();
    public String getDate() { return date; }
    public String getNotes() { return notes; }
}
