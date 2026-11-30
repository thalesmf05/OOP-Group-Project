package ShoppingList;
/**
 *
 * @author Thales Ferrari
 */
import java.util.ArrayList;

public class ShoppingListManager {
    //VARIABLES
    private ArrayList<ShoppingListItem> shoppingListItems = new ArrayList<>();

    //CONSTRUCTOR
    public ShoppingListManager(){
    }

    //GETTERS AND SETTERS
    public ArrayList<ShoppingListItem> getShoppingListItems(){
        return shoppingListItems;
    }

    //SHOPPING LIST MANAGEMENT METHODS
    public void addItem(ShoppingListItem item){
        shoppingListItems.add(item);
    }

    public void removeItem(ShoppingListItem item){
        shoppingListItems.remove(item);
    }

//    public void editItem(ShoppingListItem updatedItem){
//        shoppingListItems.set(updatedItem.getId(), updatedItem);
//    }


    public void clearList(){
        shoppingListItems.clear();
    }
}
