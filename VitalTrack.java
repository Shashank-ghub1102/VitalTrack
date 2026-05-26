import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.*;
import javax.swing.*;
import javax.swing.table.*;

public class VitalTrack extends JFrame {
    // Color palette (dark theme)
    private static final Color BG = new Color(14, 15, 17);
    private static final Color SURFACE = new Color(22, 24, 28);
    private static final Color CARD = new Color(28, 31, 37);
    private static final Color BORDER = new Color(45, 48, 55);
    private static final Color TEXT = new Color(240, 240, 240);
    private static final Color MUTED = new Color(122, 127, 142);
    private static final Color GREEN = new Color(62, 207, 142);
    private static final Color BLUE = new Color(91, 141, 238);
    private static final Color AMBER = new Color(245, 166, 35);
    private static final Color RED = new Color(240, 96, 96);

    private HealthManager mgr = new HealthManager();
    private CardLayout cards;
    private JPanel content;
    private DefaultTableModel tblModel;
    private JLabel[] statLabels = new JLabel[4];
    private JPanel latestPanel, goalPanel, insPanel;
    
    public VitalTrack() {
        setTitle("VitalTrack — Personal Health Tracker");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1100, 700);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(BG);
        
        cards = new CardLayout();
        content = new JPanel(cards);
        content.setBackground(BG);
        content.add(buildDashboard(), "dash");
        content.add(buildAddRecord(), "add");
        content.add(buildRecords(), "recs");
        content.add(buildGoals(), "goals");
        content.add(buildInsights(), "ins");
        content.add(buildStreaks(), "streaks");
        content.add(buildChallenges(), "challenges");
        content.add(buildFood(), "food");
        content.add(buildAnalytics(), "analytics");
        content.add(buildAlerts(), "alerts");
        
        add(buildSidebar(), BorderLayout.WEST);
        add(content, BorderLayout.CENTER);
        setVisible(true);
    }
    
    private JPanel buildSidebar() {
        JPanel p = new JPanel();
        p.setBackground(SURFACE);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, BORDER));
        p.setPreferredSize(new Dimension(210, 0));
        
        JLabel title = lbl("VitalTrack", 20, Font.BOLD, TEXT);
        JLabel sub = lbl("HEALTH TRACKER", 9, Font.PLAIN, MUTED);
        p.add(Box.createVerticalStrut(24));
        p.add(title);
        p.add(Box.createVerticalStrut(4));
        p.add(sub);
        p.add(Box.createVerticalStrut(20));
        p.add(hsep());
        
        String[][] items = {{"⬡  Dashboard", "dash"}, {"＋  Add Record", "add"}, {"◫  Records", "recs"}, 
                             {"◎  Goals", "goals"}, {"◈  Insights", "ins"}, {"🔥  Streaks", "streaks"},
                             {"🎯  Challenges", "challenges"}, {"🍽️  Food", "food"},
                             {"📊  Analytics", "analytics"}, {"⚠️  Alerts", "alerts"}};
        for (String[] item : items) {
            JButton b = navBtn(item[0], item[1]);
            p.add(b);
        }
        p.add(Box.createVerticalGlue());
        p.add(Box.createVerticalStrut(14));
        return p;
    }
    
    private JButton navBtn(String text, String card) {
        JButton btn = new JButton(text);
        btn.setOpaque(false);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setFont(new Font("SansSerif", Font.PLAIN, 13));
        btn.setForeground(MUTED);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setBorder(BorderFactory.createEmptyBorder(11, 22, 11, 22));
        btn.setMaximumSize(new Dimension(210, 42));
        btn.addActionListener(e -> { cards.show(content, card); refresh(card); });
        return btn;
    }
    
    private JPanel buildDashboard() {
        JPanel p = page("Dashboard", "Your health overview");
        
        JPanel stats = new JPanel(new GridLayout(1, 4, 14, 0));
        stats.setBackground(BG);
        stats.setMaximumSize(new Dimension(Integer.MAX_VALUE, 108));
        statLabels[0] = lbl("—", 24, Font.BOLD, TEXT);
        statLabels[1] = lbl("—", 24, Font.BOLD, TEXT);
        statLabels[2] = lbl("—", 24, Font.BOLD, TEXT);
        statLabels[3] = lbl("—", 24, Font.BOLD, TEXT);
        stats.add(statCard("💧", "AVG WATER", statLabels[0], "L", GREEN));
        stats.add(statCard("😴", "AVG SLEEP", statLabels[1], "hrs", BLUE));
        stats.add(statCard("🔥", "AVG CALORIES", statLabels[2], "kcal", AMBER));
        stats.add(statCard("⚡", "AVG EXERCISE", statLabels[3], "min", RED));
        
        latestPanel = new JPanel();
        latestPanel.setLayout(new BoxLayout(latestPanel, BoxLayout.Y_AXIS));
        latestPanel.setBackground(CARD);
        
        JPanel latestCard = cardPanel("Latest Record");
        latestCard.add(new JScrollPane(latestPanel) {{
            setBorder(null);
            getViewport().setBackground(CARD);
        }}, BorderLayout.CENTER);
        
        JPanel body = new JPanel();
        body.setBackground(BG);
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.add(stats);
        body.add(Box.createVerticalStrut(16));
        body.add(latestCard);
        
        p.add(new JScrollPane(body) {{ setBorder(null); getViewport().setBackground(BG); }}, BorderLayout.CENTER);
        return p;
    }
    
    private JPanel statCard(String icon, String label, JLabel val, String unit, Color accent) {
        JPanel card = new JPanel(new GridLayout(4, 1));
        card.setBackground(CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
            new javax.swing.border.MatteBorder(2, 0, 0, 0, accent),
            BorderFactory.createEmptyBorder(12, 16, 12, 16)));
        card.add(lbl(icon, 17, Font.PLAIN, TEXT));
        card.add(lbl(label, 9, Font.BOLD, MUTED));
        card.add(val);
        card.add(lbl(unit, 11, Font.PLAIN, MUTED));
        return card;
    }
    
    private JPanel buildAddRecord() {
        JPanel p = page("Add Record", "Log your daily health metrics");
        
        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBackground(CARD);
        form.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));
        
        JTextField fDate = tf(new SimpleDateFormat("yyyy-MM-dd").format(new Date()));
        JTextField fWater = tf("2.5");
        JTextField fSleep = tf("7");
        JTextField fCal = tf("2000");
        JTextField fEx = tf("30");
        JComboBox<String> fMood = new JComboBox<>(new String[]{"", "Great 😄", "Good 🙂", "Okay 😐", "Low 😔"});
        JTextField fNotes = tf("optional");
        
        form.add(formRow("📅 Date", fDate));
        form.add(formRow("💧 Water (L)", fWater));
        form.add(formRow("😴 Sleep (hrs)", fSleep));
        form.add(formRow("🔥 Calories (kcal)", fCal));
        form.add(formRow("⚡ Exercise (min)", fEx));
        form.add(formRow("😊 Mood", fMood));
        form.add(formRow("📝 Notes", fNotes));
        
        JButton saveBtn = btn("＋  Save Record", GREEN);
        saveBtn.addActionListener(e -> {
            try {
                HealthRecord rec = new HealthRecord(fDate.getText(), Double.parseDouble(fWater.getText()),
                    Double.parseDouble(fSleep.getText()), Integer.parseInt(fCal.getText()),
                    Integer.parseInt(fEx.getText()), fMood.getSelectedItem().toString(), fNotes.getText());
                mgr.addRecord(rec);
                
                // Get alerts for this record
                java.util.List<HealthAlert> alerts = mgr.getAlertsForNewRecord(rec);
                StringBuilder alertMsg = new StringBuilder("✓ Saved!\n\n" + rec.getSummary() + "\nRating: " + rec.getRating() + "\n\n");
                for (HealthAlert alert : alerts) {
                    alertMsg.append(alert.getIcon()).append(" ").append(alert.title).append(": ").append(alert.message).append("\n");
                }
                
                JOptionPane.showMessageDialog(this, alertMsg.toString());
                fWater.setText(""); fSleep.setText(""); fCal.setText(""); fEx.setText(""); fNotes.setText("");
                refresh("dash");
                refresh("alerts");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Invalid input", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        form.add(saveBtn);
        
        JPanel card = cardPanel("Daily Metrics");
        card.add(new JScrollPane(form) {{ setBorder(null); getViewport().setBackground(CARD); }}, BorderLayout.CENTER);
        p.add(card, BorderLayout.CENTER);
        return p;
    }
    
    private JPanel buildRecords() {
        JPanel p = page("Records", "All your logged health data");
        String[] cols = {"Date", "Water (L)", "Sleep (hrs)", "Calories", "Exercise (min)", "Mood", "Rating"};
        tblModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable tbl = new JTable(tblModel);
        tbl.setBackground(CARD);
        tbl.setForeground(TEXT);
        tbl.setRowHeight(32);
        tbl.setGridColor(BORDER);
        tbl.setSelectionBackground(new Color(62, 207, 142, 50));
        tbl.getTableHeader().setBackground(SURFACE);
        tbl.getTableHeader().setForeground(MUTED);
        
        JScrollPane sp = new JScrollPane(tbl);
        sp.setBorder(BorderFactory.createLineBorder(BORDER, 1));
        sp.getViewport().setBackground(CARD);
        
        JButton delBtn = btn("✕  Delete Row", RED);
        delBtn.addActionListener(e -> {
            int row = tbl.getSelectedRow();
            if (row < 0) return;
            java.util.List<HealthRecord> sorted = new ArrayList<>(mgr.getRecords());
            sorted.sort((a, b) -> b.getDate().compareTo(a.getDate()));
            mgr.removeRecord(mgr.getRecords().indexOf(sorted.get(row)));
            refresh("recs");
        });
        
        JPanel card = cardPanel("Health Log");
        card.add(sp, BorderLayout.CENTER);
        card.add(delBtn, BorderLayout.SOUTH);
        p.add(card, BorderLayout.CENTER);
        return p;
    }
    
    private JPanel buildGoals() {
        JPanel p = page("Goals", "Set and track your health targets");
        JPanel body = new JPanel(new GridLayout(1, 2, 16, 0));
        body.setBackground(BG);
        
        JComboBox<String> gType = new JComboBox<>(new String[]{"Water", "Sleep", "Calories", "Exercise"});
        JTextField gTarget = tf("2.5");
        JButton setBtn = btn("Set Goal", GREEN);
        
        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBackground(CARD);
        form.add(formRow("Goal Type", gType));
        form.add(formRow("Target Value", gTarget));
        
        setBtn.addActionListener(e -> {
            try {
                Goal g = new Goal(gType.getSelectedItem().toString(), Double.parseDouble(gTarget.getText()));
                mgr.addGoal(g);
                gTarget.setText("");
                refresh("goals");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Invalid input", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        form.add(Box.createVerticalStrut(8));
        form.add(setBtn);
        
        JPanel formCard = cardPanel("Set a New Goal");
        formCard.add(new JScrollPane(form) {{ setBorder(null); getViewport().setBackground(CARD); }}, BorderLayout.CENTER);
        body.add(formCard);
        
        goalPanel = new JPanel();
        goalPanel.setLayout(new BoxLayout(goalPanel, BoxLayout.Y_AXIS));
        goalPanel.setBackground(CARD);
        JPanel goalCard = cardPanel("Active Goals");
        goalCard.add(new JScrollPane(goalPanel) {{ setBorder(null); getViewport().setBackground(CARD); }}, BorderLayout.CENTER);
        body.add(goalCard);
        
        p.add(new JScrollPane(body) {{ setBorder(null); getViewport().setBackground(BG); }}, BorderLayout.CENTER);
        return p;
    }
    
    private JPanel buildInsights() {
        JPanel p = page("Insights", "Personalised suggestions based on your data");
        insPanel = new JPanel();
        insPanel.setLayout(new BoxLayout(insPanel, BoxLayout.Y_AXIS));
        insPanel.setBackground(CARD);
        
        JPanel card = cardPanel("Personalised Suggestions");
        card.add(new JScrollPane(insPanel) {{ setBorder(null); getViewport().setBackground(CARD); }}, BorderLayout.CENTER);
        p.add(card, BorderLayout.CENTER);
        return p;
    }
    
    // FEATURE 1: STREAK TRACKER
    private JPanel buildStreaks() {
        JPanel p = page("Health Streaks", "Build consistency and earn badges");
        StreakTracker st = mgr.getStreakTracker();
        
        JPanel statsPanel = new JPanel(new GridLayout(1, 3, 14, 0));
        statsPanel.setBackground(BG);
        statsPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 100));
        statsPanel.add(statCard("🔥", "CURRENT", lbl(String.valueOf(st.getCurrentStreak()), 32, Font.BOLD, GREEN), "days", GREEN));
        statsPanel.add(statCard("👑", "LONGEST", lbl(String.valueOf(st.getLongestStreak()), 32, Font.BOLD, BLUE), "days", BLUE));
        statsPanel.add(statCard("📊", "TOTAL", lbl(String.valueOf(mgr.getRecords().size()), 32, Font.BOLD, AMBER), "entries", AMBER));
        
        JPanel statusCard = cardPanel("Streak Status");
        JLabel statusLabel = lbl(st.getStreakStatus(), 16, Font.BOLD, GREEN);
        statusLabel.setBorder(BorderFactory.createEmptyBorder(16, 12, 16, 12));
        statusCard.add(statusLabel, BorderLayout.NORTH);
        
        JLabel milestoneLabel = lbl(st.getMilestoneStatus(), 13, Font.PLAIN, MUTED);
        milestoneLabel.setBorder(BorderFactory.createEmptyBorder(0, 12, 16, 12));
        statusCard.add(milestoneLabel, BorderLayout.CENTER);
        
        JPanel badgesPanel = new JPanel();
        badgesPanel.setLayout(new BoxLayout(badgesPanel, BoxLayout.Y_AXIS));
        badgesPanel.setBackground(CARD);
        JPanel badgeCard = cardPanel("Unlocked Badges");
        for (String badge : st.getEarnedBadges()) {
            badgesPanel.add(lbl(badge, 12, Font.PLAIN, TEXT));
            badgesPanel.add(Box.createVerticalStrut(6));
        }
        if (st.getEarnedBadges().isEmpty()) {
            badgesPanel.add(lbl("Complete challenges to unlock badges!", 12, Font.ITALIC, MUTED));
        }
        badgeCard.add(new JScrollPane(badgesPanel) {{ setBorder(null); getViewport().setBackground(CARD); }}, BorderLayout.CENTER);
        
        JPanel body = new JPanel();
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setBackground(BG);
        body.add(statsPanel);
        body.add(Box.createVerticalStrut(16));
        body.add(statusCard);
        body.add(Box.createVerticalStrut(16));
        body.add(badgeCard);
        p.add(new JScrollPane(body) {{ setBorder(null); getViewport().setBackground(BG); }}, BorderLayout.CENTER);
        return p;
    }
    
    // FEATURE 2: CHALLENGES
    private JPanel buildChallenges() {
        JPanel p = page("Weekly Challenges", "Complete challenges to build better habits");
        
        JPanel challengesPanel = new JPanel();
        challengesPanel.setLayout(new BoxLayout(challengesPanel, BoxLayout.Y_AXIS));
        challengesPanel.setBackground(BG);
        
        ChallengeSystem cs = mgr.getChallengeSystem();
        JLabel statusLabel = lbl("Challenge Status: " + cs.getChallengeStatus(), 14, Font.BOLD, GREEN);
        statusLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 14, 0));
        challengesPanel.add(statusLabel);
        
        for (Challenge c : cs.getChallenges()) {
            JPanel cCard = new JPanel(new BorderLayout());
            cCard.setBackground(CARD);
            cCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER, 1),
                BorderFactory.createEmptyBorder(12, 14, 12, 14)));
            
            JPanel info = new JPanel(new GridLayout(2, 1));
            info.setBackground(CARD);
            info.add(lbl(c.getIcon() + " " + c.getDescription(), 12, Font.BOLD, TEXT));
            info.add(lbl(c.getProgressText(), 11, Font.PLAIN, MUTED));
            cCard.add(info, BorderLayout.NORTH);
            
            JProgressBar pb = new JProgressBar(0, 100);
            pb.setValue(c.getProgress());
            pb.setBackground(SURFACE);
            pb.setForeground(c.getProgress() == 100 ? GREEN : BLUE);
            pb.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));
            cCard.add(pb, BorderLayout.CENTER);
            
            challengesPanel.add(cCard);
            challengesPanel.add(Box.createVerticalStrut(10));
        }
        
        JPanel card = cardPanel("Active Challenges");
        card.add(new JScrollPane(challengesPanel) {{ setBorder(null); getViewport().setBackground(BG); }}, BorderLayout.CENTER);
        p.add(card, BorderLayout.CENTER);
        return p;
    }
    
    // FEATURE 3: FOOD SUGGESTIONS
    private JPanel buildFood() {
        JPanel p = page("Food Recommendations", "Smart food suggestions from our database");
        
        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBackground(CARD);
        form.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));
        
        JTextField calorieInput = tf("Enter remaining calories");
        JButton suggestBtn = btn("Find Foods", GREEN);
        
        JPanel foodPanel = new JPanel();
        foodPanel.setLayout(new BoxLayout(foodPanel, BoxLayout.Y_AXIS));
        foodPanel.setBackground(CARD);
        
        suggestBtn.addActionListener(e -> {
            try {
                double remaining = Double.parseDouble(calorieInput.getText());
                foodPanel.removeAll();
                java.util.List<FoodItem> suggestions = mgr.suggestFoods(remaining);
                for (FoodItem f : suggestions) {
                    JLabel foodLabel = lbl(f.getInfo(), 11, Font.PLAIN, TEXT);
                    foodLabel.setBorder(BorderFactory.createEmptyBorder(6, 0, 6, 0));
                    foodPanel.add(foodLabel);
                }
                if (suggestions.isEmpty()) {
                    foodPanel.add(lbl("No foods found for this calorie range.", 12, Font.ITALIC, MUTED));
                }
                foodPanel.revalidate();
                foodPanel.repaint();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Enter a valid calorie amount", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        
        form.add(formRow("Remaining Calories", calorieInput));
        form.add(suggestBtn);
        
        JPanel formCard = cardPanel("Search Foods");
        formCard.add(new JScrollPane(form) {{ setBorder(null); getViewport().setBackground(CARD); }}, BorderLayout.CENTER);
        
        JPanel resultsCard = cardPanel("Suggestions");
        resultsCard.add(new JScrollPane(foodPanel) {{ setBorder(null); getViewport().setBackground(CARD); }}, BorderLayout.CENTER);
        
        JPanel body = new JPanel();
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setBackground(BG);
        body.add(formCard);
        body.add(Box.createVerticalStrut(16));
        body.add(resultsCard);
        p.add(new JScrollPane(body) {{ setBorder(null); getViewport().setBackground(BG); }}, BorderLayout.CENTER);
        return p;
    }
    
    // FEATURE 4: ANALYTICS (HEATMAP + CORRELATION)
    private JPanel buildAnalytics() {
        JPanel p = page("Health Analytics", "Patterns, trends, and correlations in your data");
        
        JPanel body = new JPanel();
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setBackground(BG);
        
        // Heatmap
        JPanel heatmapCard = cardPanel("30-Day Health Timeline");
        heatmapCard.add(mgr.getHeatmapPanel(), BorderLayout.CENTER);
        body.add(heatmapCard);
        body.add(Box.createVerticalStrut(16));
        
        // Correlation
        JPanel corrCard = cardPanel("Sleep-Exercise Correlation");
        JPanel corrPanel = new JPanel();
        corrPanel.setLayout(new BoxLayout(corrPanel, BoxLayout.Y_AXIS));
        corrPanel.setBackground(CARD);
        corrPanel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        corrPanel.add(lbl(mgr.getSleepExerciseInsight(), 12, Font.PLAIN, TEXT));
        corrCard.add(corrPanel, BorderLayout.CENTER);
        body.add(corrCard);
        
        p.add(new JScrollPane(body) {{ setBorder(null); getViewport().setBackground(BG); }}, BorderLayout.CENTER);
        return p;
    }
    
    // FEATURE 5: PROACTIVE ALERTS
    private JPanel buildAlerts() {
        JPanel p = page("Recent Alerts", "Smart notifications from your recent activity");
        
        JPanel alertsPanel = new JPanel();
        alertsPanel.setLayout(new BoxLayout(alertsPanel, BoxLayout.Y_AXIS));
        alertsPanel.setBackground(CARD);
        
        java.util.List<HealthRecord> recs = mgr.getRecords();
        if (recs.isEmpty()) {
            alertsPanel.add(lbl("Add records to see alerts", 13, Font.ITALIC, MUTED));
        } else {
            HealthRecord latest = recs.get(recs.size() - 1);
            java.util.List<HealthAlert> alerts = mgr.getAlertsForNewRecord(latest);
            for (HealthAlert alert : alerts) {
                JPanel alertItem = new JPanel(new BorderLayout(8, 0));
                alertItem.setBackground(SURFACE);
                alertItem.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(BORDER, 1),
                    BorderFactory.createEmptyBorder(10, 12, 10, 12)));
                
                Color alertColor = switch(alert.type) {
                    case SUCCESS -> GREEN;
                    case WARNING -> AMBER;
                    case CONCERN -> RED;
                    default -> BLUE;
                };
                
                JPanel icon = new JPanel();
                icon.setBackground(SURFACE);
                JLabel iconLabel = lbl(alert.getIcon(), 20, Font.PLAIN, alertColor);
                icon.add(iconLabel);
                alertItem.add(icon, BorderLayout.WEST);
                
                JPanel text = new JPanel();
                text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
                text.setBackground(SURFACE);
                text.add(lbl(alert.title, 12, Font.BOLD, alertColor));
                text.add(lbl(alert.message, 11, Font.PLAIN, MUTED));
                alertItem.add(text, BorderLayout.CENTER);
                
                alertsPanel.add(alertItem);
                alertsPanel.add(Box.createVerticalStrut(8));
            }
        }
        
        JPanel card = cardPanel("Notifications");
        card.add(new JScrollPane(alertsPanel) {{ setBorder(null); getViewport().setBackground(CARD); }}, BorderLayout.CENTER);
        p.add(card, BorderLayout.CENTER);
        return p;
    }
    
    private void refresh(String page) {
        switch(page) { case "dash": refreshDash(); break; case "recs": refreshRecs(); break; 
            case "goals": refreshGoals(); break; case "ins": refreshIns(); break;
            case "streaks": refreshStreaks(); break; case "challenges": refreshChallenges(); break;
            case "food": refreshFood(); break; case "analytics": refreshAnalytics(); break;
            case "alerts": refreshAlerts(); break; }
    }
    
    private void refreshStreaks() {
        // Auto-refresh on tab open
    }
    
    private void refreshChallenges() {
        // Auto-refresh on tab open
    }
    
    private void refreshFood() {
        // Auto-refresh on tab open
    }
    
    private void refreshAnalytics() {
        // Auto-refresh on tab open
    }
    
    private void refreshAlerts() {
        // Auto-refresh on tab open
    }
    
    private void refreshDash() {
        statLabels[0].setText(String.format("%.1f", mgr.getAvg("water")));
        statLabels[1].setText(String.format("%.1f", mgr.getAvg("sleep")));
        statLabels[2].setText(String.format("%.0f", mgr.getAvg("cal")));
        statLabels[3].setText(String.format("%.0f", mgr.getAvg("ex")));
        
        latestPanel.removeAll();
        java.util.List<HealthRecord> recs = mgr.getRecords();
        if (recs.isEmpty()) {
            latestPanel.add(lbl("No records yet — add one to get started!", 13, Font.ITALIC, MUTED));
        } else {
            HealthRecord r = recs.get(recs.size() - 1);
            latestPanel.setBorder(BorderFactory.createEmptyBorder(6, 2, 6, 2));
            latestPanel.add(infoRow("Date", r.getDate()));
            latestPanel.add(infoRow("Water", r.getWater() + " L"));
            latestPanel.add(infoRow("Sleep", r.getSleep() + " hrs"));
            latestPanel.add(infoRow("Calories", r.getCalories() + " kcal"));
            latestPanel.add(infoRow("Exercise", r.getExercise() + " min"));
            latestPanel.add(infoRow("Mood", r.getMood().isEmpty() ? "—" : r.getMood()));
            latestPanel.add(infoRow("Rating", r.getRating()));
        }
        latestPanel.revalidate();
        latestPanel.repaint();
    }
    
    private void refreshRecs() {
        tblModel.setRowCount(0);
        java.util.List<HealthRecord> sorted = new ArrayList<>(mgr.getRecords());
        sorted.sort((a, b) -> b.getDate().compareTo(a.getDate()));
        for (HealthRecord r : sorted) 
            tblModel.addRow(new Object[]{r.getDate(), r.getWater(), r.getSleep(), r.getCalories(), r.getExercise(), r.getMood(), r.getRating()});
    }
    
    private void refreshGoals() {
        goalPanel.removeAll();
        java.util.List<Goal> goals = mgr.getGoals();
        if (goals.isEmpty()) {
            goalPanel.add(lbl("No goals set yet.", 13, Font.ITALIC, MUTED));
        } else {
            for (int i = 0; i < goals.size(); i++) {
                Goal g = goals.get(i);
                double actual = mgr.getAvg(g.getType().toLowerCase());
                int pct = g.getProgress(actual);
                final int idx = i;
                
                JPanel item = new JPanel(new BorderLayout(6, 4));
                item.setBackground(SURFACE);
                item.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(BORDER, 1),
                    BorderFactory.createEmptyBorder(10, 12, 10, 12)));
                
                item.add(lbl(g.getType(), 13, Font.BOLD, TEXT), BorderLayout.WEST);
                item.add(lbl(g.getStatus(actual), 11, Font.PLAIN, GREEN), BorderLayout.CENTER);
                JButton del = btn("✕", RED);
                del.addActionListener(e -> { mgr.removeGoal(idx); refreshGoals(); });
                item.add(del, BorderLayout.EAST);
                
                goalPanel.add(item);
                goalPanel.add(Box.createVerticalStrut(8));
            }
        }
        goalPanel.revalidate();
        goalPanel.repaint();
    }
    
    private void refreshIns() {
        insPanel.removeAll();
        for (String tip : mgr.getInsights())
            insPanel.add(lbl(tip, 12, Font.PLAIN, TEXT));
        WeeklyReport rep = mgr.getReport();
        if (rep.getCount() >= 2) {
            insPanel.add(Box.createVerticalStrut(10));
            insPanel.add(lbl("Weekly Report: " + rep.getRating(), 12, Font.BOLD, GREEN));
            insPanel.add(lbl(rep.getSummary(), 11, Font.PLAIN, MUTED));
        }
        insPanel.revalidate();
        insPanel.repaint();
    }
    
    // Helpers
    private JPanel page(String title, String subtitle) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(BG);
        p.setBorder(BorderFactory.createEmptyBorder(28, 32, 20, 32));
        JPanel h = new JPanel();
        h.setLayout(new BoxLayout(h, BoxLayout.Y_AXIS));
        h.setBackground(BG);
        h.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
        h.add(lbl(title, 28, Font.BOLD, TEXT));
        h.add(Box.createVerticalStrut(4));
        h.add(lbl(subtitle, 13, Font.PLAIN, MUTED));
        p.add(h, BorderLayout.NORTH);
        return p;
    }
    
    private JPanel cardPanel(String title) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER, 1),
            BorderFactory.createEmptyBorder(16, 18, 16, 18)));
        JLabel t = lbl(title, 15, Font.BOLD, TEXT);
        t.setBorder(BorderFactory.createEmptyBorder(0, 0, 12, 0));
        card.add(t, BorderLayout.NORTH);
        return card;
    }
    
    private JPanel formRow(String label, JComponent field) {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBackground(CARD);
        p.setBorder(BorderFactory.createEmptyBorder(3, 0, 8, 0));
        p.add(lbl(label, 11, Font.BOLD, MUTED));
        p.add(Box.createVerticalStrut(4));
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        field.setBackground(SURFACE);
        p.add(field);
        return p;
    }
    
    private JPanel infoRow(String k, String v) {
        JPanel row = new JPanel(new BorderLayout());
        row.setBackground(CARD);
        row.setBorder(BorderFactory.createEmptyBorder(5, 0, 5, 0));
        row.add(lbl(k, 12, Font.PLAIN, MUTED), BorderLayout.WEST);
        row.add(lbl(v, 12, Font.BOLD, TEXT), BorderLayout.EAST);
        return row;
    }
    
    private JTextField tf(String placeholder) {
        JTextField f = new JTextField();
        f.setBackground(SURFACE);
        f.setForeground(TEXT);
        f.setCaretColor(TEXT);
        f.setFont(new Font("SansSerif", Font.PLAIN, 13));
        f.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER, 1),
            BorderFactory.createEmptyBorder(5, 8, 5, 8)));
        f.setToolTipText(placeholder);
        return f;
    }
    
    private JButton btn(String text, Color color) {
        JButton btn = new JButton(text);
        btn.setBackground(color);
        btn.setForeground(new Color(10, 31, 20));
        btn.setFont(new Font("SansSerif", Font.BOLD, 13));
        btn.setBorder(BorderFactory.createEmptyBorder(10, 18, 10, 18));
        btn.setFocusPainted(false);
        return btn;
    }
    
    private JLabel lbl(String text, int size, int style, Color color) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("SansSerif", style, size));
        l.setForeground(color);
        return l;
    }
    
    private JSeparator hsep() {
        JSeparator sep = new JSeparator();
        sep.setForeground(BORDER);
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        return sep;
    }
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(VitalTrack::new);
    }
}
