import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.*;
import javax.swing.*;

public class HealthHeatmapPanel extends JPanel {
    private java.util.List<HealthRecord> records;
    private static final int CELL_SIZE = 28;
    private static final int PADDING = 30;
    
    public HealthHeatmapPanel(java.util.List<HealthRecord> records) {
        this.records = records;
        setBackground(new Color(28, 31, 37));
        setPreferredSize(new Dimension(800, 250));
    }
    
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        if (records.isEmpty()) {
            g2d.setColor(new Color(122, 127, 142));
            g2d.setFont(new Font("SansSerif", Font.PLAIN, 13));
            g2d.drawString("No data yet. Start logging to see your health heatmap.", 
                PADDING, getHeight() / 2);
            return;
        }
        
        // Build date -> rating map for last 30 days
        Map<String, String> dateRatingMap = new HashMap<>();
        for (HealthRecord r : records) {
            dateRatingMap.put(r.getDate(), r.getRating());
        }
        
        // Draw title
        g2d.setColor(new Color(240, 240, 240));
        g2d.setFont(new Font("SansSerif", Font.BOLD, 14));
        g2d.drawString("Your Health Timeline - Last 30 Days", PADDING, 25);
        
        // Draw legend
        drawLegend(g2d);
        
        // Draw calendar grid
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DATE, -29); // 30 days back
        
        int x = PADDING;
        int y = 80;
        
        for (int day = 0; day < 30; day++) {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            String dateStr = sdf.format(cal.getTime());
            String rating = dateRatingMap.getOrDefault(dateStr, null);
            
            Color cellColor = getCellColor(rating);
            g2d.setColor(cellColor);
            g2d.fillRoundRect(x, y, CELL_SIZE, CELL_SIZE, 4, 4);
            
            // Border
            g2d.setColor(new Color(45, 48, 55));
            g2d.setStroke(new BasicStroke(1));
            g2d.drawRoundRect(x, y, CELL_SIZE, CELL_SIZE, 4, 4);
            
            // Draw day number
            g2d.setColor(new Color(240, 240, 240));
            g2d.setFont(new Font("SansSerif", Font.BOLD, 9));
            String dayNum = String.valueOf(cal.get(Calendar.DATE));
            FontMetrics fm = g2d.getFontMetrics();
            int dx = (CELL_SIZE - fm.stringWidth(dayNum)) / 2;
            int dy = ((CELL_SIZE - fm.getHeight()) / 2) + fm.getAscent();
            g2d.drawString(dayNum, x + dx, y + dy);
            
            x += CELL_SIZE + 6;
            
            if ((day + 1) % 10 == 0) {
                x = PADDING;
                y += CELL_SIZE + 12;
            }
            
            cal.add(Calendar.DATE, 1);
        }
    }
    
    private Color getCellColor(String rating) {
        if (rating == null) {
            return new Color(40, 44, 52); // No data
        }
        
        return switch(rating) {
            case "Excellent" -> new Color(62, 207, 142); // Green
            case "Good" -> new Color(91, 141, 238); // Blue
            case "Average" -> new Color(245, 166, 35); // Amber
            case "Needs Work" -> new Color(240, 96, 96); // Red
            default -> new Color(40, 44, 52);
        };
    }
    
    private void drawLegend(Graphics2D g2d) {
        int x = PADDING + 400;
        int y = 80;
        
        String[] labels = {"Excellent", "Good", "Average", "Poor"};
        Color[] colors = {
            new Color(62, 207, 142),
            new Color(91, 141, 238),
            new Color(245, 166, 35),
            new Color(240, 96, 96)
        };
        
        g2d.setFont(new Font("SansSerif", Font.PLAIN, 11));
        
        for (int i = 0; i < labels.length; i++) {
            g2d.setColor(colors[i]);
            g2d.fillRoundRect(x, y + i * 20, 12, 12, 2, 2);
            
            g2d.setColor(new Color(240, 240, 240));
            g2d.drawString(labels[i], x + 18, y + i * 20 + 10);
        }
    }
}
