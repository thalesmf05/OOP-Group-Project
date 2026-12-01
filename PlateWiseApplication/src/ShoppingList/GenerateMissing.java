package ShoppingList;

import pantry.PantryItem;
import recipe.Ingredient;
import recipe.Recipe;

import java.util.ArrayList;

/**
 *
 * @author Thales Ferrari
 */

public class GenerateMissing extends ShoppingListGenerator{

    @Override
    public void generateShoppingList(ArrayList<Ingredient> ingredients, ArrayList<PantryItem> items) {
        checkAvailability(ingredients, items); //check the availability of ingredients in the pantry and return the missing ingredients and required amounts in the ingredientToAddList

        addIngredientsToShoppingList(); //add the ingredients to the shopping list
        ingredientToAddList.clear(); // Clear the list after adding items to the shopping list
    }
}
