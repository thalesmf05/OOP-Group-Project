/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dailydiary;
import java.time.LocalDate;

/**
 * home-cooked food entry.
 * 
 * @author matheusreis
 */
public class HomeCookedEntry extends FoodEntry {
    private static final long serialVersionUID = 1L;
    
    //additional attribute
    private String ingredients;
    
    //constructor
    public HomeCookedEntry(String foodName, String mealType, String quantity, 
                    double calories, double protein, double carbs, double fat, String ingredients){
        
        this(foodName, mealType, quantity, calories, protein, carbs, fat, ingredients, LocalDate.now());
    }
    
    // data aware constructor
    public HomeCookedEntry(String foodName, String mealType, String quantity, 
                    double calories, double protein, double carbs, double fat, 
                    String ingredients, LocalDate entryDate){
        
        // inherited attributes
        super(foodName, mealType, quantity, calories, protein, carbs, fat, entryDate);
        
        // subclass attribute
        validateText(ingredients, "Ingredients");
        this.ingredients = ingredients.trim();
    }
    
    //getter
    public String getIngredients() {
        return ingredients;
    }
    
    //setter
    public void setIngredients(String ingredients){
        validateText(ingredients, "Ingredients");
        this.ingredients = ingredients.trim();
    }
    
    //abstract method
    @Override
    public String getEntryType(){
        return "Home-cooked";
    }
}
