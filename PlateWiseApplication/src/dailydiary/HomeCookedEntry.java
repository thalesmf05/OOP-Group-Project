/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dailydiary;

/**
 * home-cooked food entry.
 * 
 * @author matheusreis
 */
public class HomeCookedEntry extends FoodEntry {
    //additional attribute
    private String ingredients;
    
    //constructor
    public HomeCookedEntry(String foodName, String mealType, String quantity, 
                    double calories, double protein, double carbs, double fat, String ingredients){
        
        // inherited attributes
        super(foodName, mealType, quantity, calories, protein, carbs, fat);
        
        // subclass attribute
        validateText(ingredients, "Ingredients");
        this.ingredients = ingredients.trim();
    }
    
    //getter
    public String getIngredients() {
        return ingredients;
    }
    
    //setter
    public void setIndreadients(String ingredients){
        validateText(ingredients, "Ingredients");
        this.ingredients = ingredients.trim();
    }
    
    //abstract method
    @Override
    public String getEntryType(){
        return "Home-cooked";
    }
}
