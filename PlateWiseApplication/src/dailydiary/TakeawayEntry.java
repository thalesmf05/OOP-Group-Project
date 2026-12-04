/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dailydiary;
import java.time.LocalDate;

/**
 * takeaway food entry
 * @author matheusreis
 */
public class TakeawayEntry extends FoodEntry {
    private static final long serialVersionUID = 1L;
    
    // additional attribute
    private String restaurantName;
    
    // constructor
    public TakeawayEntry(String foodName, String mealType, String quantity, 
            double calories, double protein, double carbs, double fat, 
            String restaurantName){
        
        this(foodName, mealType, quantity, calories, protein, carbs, fat, restaurantName, LocalDate.now());
    }
    
    // data-aware constructor
    public TakeawayEntry(String foodName, String mealType, String quantity, 
            double calories, double protein, double carbs, double fat, 
            String restaurantName, LocalDate entryDate){
        
        // inherited attributes
        super(foodName, mealType, quantity, calories, protein, carbs, fat, entryDate);
        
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
