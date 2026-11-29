/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package recipe;

import java.io.*;
import java.util.ArrayList;
import javax.swing.JOptionPane;

/**
 *
 * @author Thales Ferrari
 */
public class RecipeManager implements Persistency.FileStorage {
    @Override
    public void saveToFile() {
        //save the recipes to a file
        File f;
        FileOutputStream fStream;
        ObjectOutputStream oStream;

        try {
            f = new File("data/recipes.dat");
            f.getParentFile().mkdirs(); //create the data folder if it doesn't exist

            fStream = new FileOutputStream(f);
            oStream = new ObjectOutputStream(fStream);

            oStream.writeObject(recipes);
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
            f = new File("data/recipes.dat");

            fStream = new FileInputStream(f);
            oStream = new ObjectInputStream(fStream);

            recipes = (ArrayList<Recipe>) oStream.readObject(); //read the recipes from the file and saves it to recipes
            oStream.close();

        } catch (IOException e) { //catch any errors that may occur
            JOptionPane.showMessageDialog(null, "An error occured while loading" + e);
        } catch (ClassNotFoundException e) {
            JOptionPane.showMessageDialog(null, "Class not found error ocurred while loading" + e);
        }


    }

    ArrayList<Recipe> recipes = new ArrayList<Recipe>(); //list of recipes


    public RecipeManager() {}

    //GETTERS AND SETTERS
    public ArrayList<Recipe> getRecipes(){ //returns a copy of the recipes arraylist
        return recipes;
    }

    public Recipe getRecipe(int id){
        return recipes.get(id);
    }

    //RECIPE MANAGEMENT METHODS
    public void addRecipe(Recipe recipe){
        recipes.add(recipe);
    }

    //there is no need to get the id from the old recipe object as the new object was created using the same id on the recipe constructor
    public void editRecipe(Recipe updatedRecipe){ //replace the old recipe with the updated recipe
        for (int i = 0; i < recipes.size(); i++) {
            if (recipes.get(i).getId() == updatedRecipe.getId()) {
                recipes.set(i, updatedRecipe);
                return;
            }
        }
        throw new IllegalArgumentException("Recipe not found: " + updatedRecipe.getId());
    }

    public void deleteRecipe(Recipe recipe){
        recipes.remove(recipe);
    }

    //SEARCH METHODS
    public Recipe searchRecipeByName(String name) {
        for (Recipe recipe : recipes) {
            if (recipe.getName().equalsIgnoreCase(name.trim())) {
                return recipe; //return the recipe if it is found
            }
        }
        return null; //recipe not found
    }

}
