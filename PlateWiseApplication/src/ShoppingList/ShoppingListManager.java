package ShoppingList;
/**
 *
 * @author Thales Ferrari
 */
import recipe.Ingredient;
import recipe.Recipe;

import javax.swing.*;
import java.io.*;
import java.util.ArrayList;

public class ShoppingListManager implements Persistency.FileStorage {

    //VARIABLES
    private ArrayList<Ingredient> shoppingListItems = new ArrayList<>();

    //CONSTRUCTOR
    public ShoppingListManager(){
        loadFromFile(); //load the shopping list from the file
    }

    //GETTERS AND SETTERS
    public ArrayList<Ingredient> getShoppingListItems(){
        return shoppingListItems;
    }

    //SHOPPING LIST MANAGEMENT METHODS
    public void addItem(Ingredient item){
        shoppingListItems.add(item);
    }

    public void clearShoppingList(){
        shoppingListItems.clear();
    }

    //PERSISTENCE METHODS
    @Override
    public void saveToFile() {
        //save the recipes to a file
        File f;
        FileOutputStream fStream;
        ObjectOutputStream oStream;

        try {
            f = new File("data/shoppingList.dat");
            f.getParentFile().mkdirs(); //create the data folder if it doesn't exist

            fStream = new FileOutputStream(f);
            oStream = new ObjectOutputStream(fStream);

            oStream.writeObject(shoppingListItems);
            oStream.close();

        } catch (IOException e) {
            JOptionPane.showMessageDialog(null, "An error occured while saving" + e);
        }
    }

    @Override
    public void loadFromFile() {
        //load the recipes from a file
        File f;
        FileInputStream fStream;
        ObjectInputStream oStream;

        try {
            f = new File("data/shoppingList.dat");

            //if the file doesn't exist or is empty, start with an empty arraylist
            if (!f.exists() || f.length() == 0) {
                shoppingListItems = new ArrayList<>();
                return;
            }

            fStream = new FileInputStream(f);
            oStream = new ObjectInputStream(fStream);

            shoppingListItems = (ArrayList<Ingredient>) oStream.readObject(); //read the recipes from the file and saves it to recipes
            oStream.close();

        } catch (IOException e) { //catch any errors that may occur
            JOptionPane.showMessageDialog(null, "An error occured while loading" + e);
        } catch (ClassNotFoundException e) {
            JOptionPane.showMessageDialog(null, "Class not found error ocurred while loading" + e);
        }
    }
}
