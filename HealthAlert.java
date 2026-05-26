public class HealthAlert {
    public enum AlertType { INFO, WARNING, SUCCESS, CONCERN }
    
    public AlertType type;
    public String title;
    public String message;
    public long timestamp;
    
    public HealthAlert(AlertType type, String title, String message) {
        this.type = type;
        this.title = title;
        this.message = message;
        this.timestamp = System.currentTimeMillis();
    }
    
    public String getIcon() {
        return switch(type) {
            case INFO -> "ℹ️";
            case WARNING -> "⚠️";
            case SUCCESS -> "✅";
            case CONCERN -> "🚨";
        };
    }
}
