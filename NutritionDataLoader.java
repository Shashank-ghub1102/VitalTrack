import java.io.*;
import java.util.*;

public class NutritionDataLoader {
    private static List<FoodItem> foods = new ArrayList<>();
    private static boolean loaded = false;
    
    public static void loadFromCSV(String folderPath) {
        if (loaded) return;
        
        try {
            File folder = new File(folderPath);
            if (!folder.exists()) {
                System.out.println("Folder not found: " + folderPath);
                createSampleData();
                return;
            }
            
            File[] files = folder.listFiles((d, n) -> n.endsWith(".csv"));
            if (files == null || files.length == 0) {
                System.out.println("No CSV files found in folder");
                createSampleData();
                return;
            }
            
            for (File file : files) {
                parseCSV(file);
            }
            
            if (foods.isEmpty()) {
                createSampleData();
            }
            loaded = true;
        } catch (Exception e) {
            System.err.println("Error loading nutrition data: " + e.getMessage());
            createSampleData();
            loaded = true;
        }
    }
    
    private static void parseCSV(File file) throws IOException {
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line = br.readLine(); // Skip header
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length >= 5) {
                    try {
                        String name = parts[0].trim().replaceAll("\"", "");
                        double cal = parseDouble(parts[1]);
                        double protein = parseDouble(parts[2]);
                        double carbs = parseDouble(parts[3]);
                        double fat = parseDouble(parts[4]);
                        
                        if (cal > 0) {
                            foods.add(new FoodItem(name, cal, protein, carbs, fat));
                        }
                    } catch (Exception e) {
                        // Skip malformed rows
                    }
                }
            }
        }
    }
    
    private static double parseDouble(String s) {
        try {
            return Double.parseDouble(s.trim());
        } catch (Exception e) {
            return 0;
        }
    }
    
    private static void createSampleData() {
        foods.add(new FoodItem("Chicken Breast (100g)", 165, 31, 0, 3.6));
        foods.add(new FoodItem("Salmon (100g)", 206, 22, 0, 13));
        foods.add(new FoodItem("Broccoli (100g)", 34, 2.8, 7, 0.4));
        foods.add(new FoodItem("Brown Rice (100g cooked)", 111, 2.6, 23, 0.9));
        foods.add(new FoodItem("Eggs (2 large)", 155, 13, 1.1, 11));
        foods.add(new FoodItem("Banana (medium)", 105, 1.3, 27, 0.3));
        foods.add(new FoodItem("Almonds (30g)", 164, 6, 6, 14));
        foods.add(new FoodItem("Oats (50g dry)", 191, 8, 34, 5));
        foods.add(new FoodItem("Greek Yogurt (100g)", 59, 10, 3.3, 0.4));
        foods.add(new FoodItem("Olive Oil (1 tbsp)", 119, 0, 0, 13.5));
        foods.add(new FoodItem("Peanut Butter (2 tbsp)", 188, 8, 7, 16));
        foods.add(new FoodItem("Sweet Potato (100g cooked)", 86, 1.6, 20, 0.1));
        foods.add(new FoodItem("Spinach (100g)", 23, 2.7, 3.6, 0.4));
        foods.add(new FoodItem("Cottage Cheese (100g)", 98, 11, 3.3, 5));
        foods.add(new FoodItem("Whole Wheat Bread (1 slice)", 69, 3.6, 12, 1));
        foods.add(new FoodItem("Apple (medium)", 95, 0.5, 25, 0.3));
        foods.add(new FoodItem("Tuna (100g canned)", 132, 29, 0, 1.3));
        foods.add(new FoodItem("Turkey Breast (100g)", 135, 30, 0, 0.7));
        foods.add(new FoodItem("Milk (200ml)", 124, 6.3, 9.7, 4.6));
        foods.add(new FoodItem("Carrot (100g)", 41, 0.9, 10, 0.2));
    }
    
    public static List<FoodItem> getFoods() {
        return foods;
    }
    
    public static List<FoodItem> suggestByCalories(double maxCalories, int limit) {
        return foods.stream()
            .filter(f -> f.getCalories() <= maxCalories)
            .sorted((a, b) -> Double.compare(Math.abs(maxCalories - a.getCalories()),
                                            Math.abs(maxCalories - b.getCalories())))
            .limit(limit)
            .toList();
    }
}
