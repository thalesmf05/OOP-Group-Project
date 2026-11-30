package ShoppingList;
/**
 *
 * @author Thales Ferrari
 */
import pantry.PantryItem;
import recipe.Ingredient;
import recipe.Recipe;
import ShoppingList.ShoppingListItem;

import java.util.ArrayList;

public abstract class ShoppingListGenerator {
    //INSTANCES
    ShoppingListManager shoppingListManager = new ShoppingListManager();

    //VARIABLES
    protected ArrayList<ShoppingListItem> ingredientToAddList = new ArrayList<>();

    //ABSTRACT METHODS
    public abstract void generateShoppingList(ArrayList<Ingredient> ingredients); //main method to generate the shopping list, other methods are called from here

    //METHODS
    //check the availability of ingredients in the pantry
    public void checkAvailability(ArrayList<PantryItem> items, Recipe recipe) {
        //TODO: implement the logic to check the availability of ingredients in the pantry
        //TODO: add the ingredients to the ingredientToAddList
    }
    //add the ingredients to the shopping list
    public void addIngredientsToShoppingList(){
        for(ShoppingListItem item : ingredientToAddList){
            // Add each item to the shopping list
            shoppingListManager.addItem(item);
        }
    }

}
