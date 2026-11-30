package ShoppingList;

import recipe.Ingredient;
import recipe.Recipe;

import java.util.ArrayList;

/**
 *
 * @author Thales Ferrari
 */
public class GenerateAll extends ShoppingListGenerator{


    @Override
    public void generateShoppingList(ArrayList<Ingredient> ingredients) {
        if (ingredients == null) {
            throw new IllegalArgumentException("Recipe cannot be null");
        }

        ingredientToAddList.clear(); // Clear the list before adding new items

        // Loop through each ingredient in the recipe and add it to the shopping list
        for (Ingredient ingredient : ingredients) {
            // Create a new ShoppingListItem for each ingredient
            ShoppingListItem item = new ShoppingListItem(ingredient.getName(), ingredient.getRequiredAmount(), ingredient.getUnit());
            ingredientToAddList.add(item);
        }

        // Add the ingredients to the shopping list
        addIngredientsToShoppingList();
    }
}
