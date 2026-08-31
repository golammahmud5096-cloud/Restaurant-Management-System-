

public class Menu {

    public static FoodItem[] getFoods() {

        return new FoodItem[] {

            // Regular Food
            new FoodItem("Roti", 30, "Regular Food"),
            new FoodItem("Grill", 450, "Regular Food"),
            new FoodItem("Soup", 150, "Regular Food"),
            new FoodItem("Biryani", 250, "Regular Food"),

            // Beverages
            new FoodItem("Ice Cream", 120, "Beverages"),
            new FoodItem("Cake", 200, "Beverages"),
            new FoodItem("Sweet", 50, "Beverages"),
            new FoodItem("Cold Drinks", 80, "Beverages"),

            // Fast Food
            new FoodItem("Pizza", 450, "Fast Food"),
            new FoodItem("Burger", 250, "Fast Food"),
            new FoodItem("Nachos", 180, "Fast Food"),
            new FoodItem("Pasta", 300, "Fast Food"),
            new FoodItem("Ramen", 280, "Fast Food")
        };
    }
}