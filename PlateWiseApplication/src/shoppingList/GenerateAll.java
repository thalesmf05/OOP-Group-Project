package shoppingList;

import pantry.PantryItem;
import recipe.Ingredient;

import java.util.ArrayList;

/**
 *
 * @author Thales Ferrari
 */
public class GenerateAll extends ShoppingListGenerator{


    @Override
    public void generateShoppingList(ArrayList<Ingredient> recipe, ArrayList<PantryItem> items) {
        if (recipe == null) {
            throw new IllegalArgumentException("Recipe cannot be null");
        }
        if (items == null) {
            throw new IllegalArgumentException("Items cannot be null");
        }

        ingredientToAddList.clear(); // Clear the list before adding new items

        // Loop through each ingredient in the recipe and add it to the ingredientToAddList
        for (Ingredient ingredient : recipe) {
            // Create a new ShoppingListItem for each ingredient
            Ingredient item = new Ingredient(ingredient.getName(), ingredient.getRequiredAmount(), ingredient.getUnit());
            ingredientToAddList.add(item);
        }

        // Add the ingredients to the shopping list
        addIngredientsToShoppingList();
        ingredientToAddList.clear(); // Clear the list after adding items to the shopping list
    }
}
