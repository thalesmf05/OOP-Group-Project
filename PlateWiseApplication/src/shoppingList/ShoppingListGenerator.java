package shoppingList;
/**
 *
 * @author Thales Ferrari
 */
import pantry.PantryItem;
import recipe.Ingredient;

import java.util.ArrayList;

public abstract class ShoppingListGenerator {
    //INSTANCES
    ShoppingListManager shoppingListManager = new ShoppingListManager();

    //VARIABLES
    protected ArrayList<Ingredient> ingredientToAddList = new ArrayList<>();

    //ABSTRACT METHODS
    public abstract void generateShoppingList(ArrayList<Ingredient> recipe, ArrayList<PantryItem> items); //main method to generate the shopping list, other methods are called from here

    //METHODS
    //check the availability of ingredients in the pantry and return the missing ingredients and required amounts in the ingredientToAddList
    public void checkAvailability(ArrayList<Ingredient> ingredients, ArrayList<PantryItem> items) {
        double missingAmount = 0;
        boolean foundIngredient = false;
        for (Ingredient ingredient : ingredients) {
            for (PantryItem item : items) {
                // Check if the ingredient is available in the pantry
                if (ingredient.getName().equalsIgnoreCase(item.getFoodName())) {
                    foundIngredient = true;

                    //check if quantity is less than required amount, if so add to list, if not there is no need to add it
                    if(ingredient.getRequiredAmount() > item.getQuantity()) {
                        missingAmount = ingredient.getRequiredAmount() - item.getQuantity(); //calculate the missing amount

                        //ADD TO LIST
                        ingredientToAddList.add(new Ingredient(ingredient.getName(), missingAmount, ingredient.getUnit()));
                    }
                }
            }
            //Ingredient not found in the pantry, add it to the list
            if(!foundIngredient) {
                ingredientToAddList.add(ingredient);
            }
            foundIngredient = false; //reset the foundIngredient flag
        }


    }
    //add the ingredients to the shopping list
    public void addIngredientsToShoppingList(){
        for(Ingredient item : ingredientToAddList){
            // Add each item to the shopping list
            shoppingListManager.addItem(item);
        }
        ingredientToAddList.clear();
        shoppingListManager.saveToFile();
    }
}
