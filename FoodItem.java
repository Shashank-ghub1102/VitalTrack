class FoodItem {
    private String name;
    private double calories, protein, carbs, fat;
    private String category;
    
    public FoodItem(String name, double cal, double protein, double carbs, double fat) {
        this.name = name;
        this.calories = cal;
        this.protein = protein;
        this.carbs = carbs;
        this.fat = fat;
    }
    
    public String getName() { return name; }
    public double getCalories() { return calories; }
    public double getProtein() { return protein; }
    public double getCarbs() { return carbs; }
    public double getFat() { return fat; }
    
    public String getInfo() {
        return String.format("%s - %.0fC | P:%.0fg C:%.0fg F:%.0fg", 
            name, calories, protein, carbs, fat);
    }
}
