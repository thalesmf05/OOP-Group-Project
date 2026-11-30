/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dailydiary;

/**
 * takeaway food entry
 * @author matheusreis
 */
public class TakeawayEntry extends FoodEntry {
    // additional attribute
    private String restaurantName;
    
    public TakeawayEntry(String foodName, String mealType, String quantity, 
            double calories, double protein, double carbs, double fat, String restaurantName){
        
        super(foodName, mealType, quantity, calories, protein, carbs, fat);
        
        validateText(restaurantName, "Restaurant name");
        this.restaurantName = restaurantName.trim();
    }
    
    public String getRestaurantName(){
        return restaurantName;
    }

    public void setRestaurantName(String restaurantName){
        validateText(restaurantName, "Restaurant name");
        this.restaurantName = restaurantName.trim();
    }
    
    @Override
    public String getEntryType(){
        return "Takeaway";
    }
}
