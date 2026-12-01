/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package recipe;

import java.io.Serializable;
import java.util.ArrayList;

/**
 *
 * @author Thales Ferrari
 */
public class Recipe implements Serializable {
    private static final long serialVersionUID = 1L; //serial version UID
    private String name;
    private int timeInMinutes;
    private String mealType;
    private double calories;
    private double protein;
    private double fat;
    private double carbs;

    ArrayList<Ingredient> ingredients = new ArrayList<>(); //arraylist of ingredients


    //CONSTRUCTORS
    //new recipe, automatically generates a new id
    public Recipe(String name, double carbs, double fat, double protein, double calories, String mealType, int timeInMinutes, ArrayList<Ingredient> ingredients) {
        this.name = name;
        this.carbs = carbs;
        this.fat = fat;
        this.protein = protein;
        this.calories = calories;
        this.mealType = mealType;
        this.timeInMinutes = timeInMinutes;
        this.ingredients = new ArrayList<>(ingredients);
    }


    //GETTERS AND SETTERS

    public String getName() {
        return name;
    }

    public int getTimeInMinutes() {
        return timeInMinutes;
    }

    public String getRecipeType() {
        return mealType;
    }

    public double getCalories() {
        return calories;
    }

    public double getProtein() {
        return protein;
    }

    public double getFat() {
        return fat;
    }

    public double getCarbs() {
        return carbs;
    }

    public ArrayList<Ingredient> getIngredients() {
        return ingredients;
    } //returns a copy of the ingredients arraylist

    //INGREDIENT MANAGEMENT METHODS
    public void addIngredient(Ingredient ingredient){
        ingredients.add(ingredient);
    }

    public void removeIngredient(Ingredient ingredient){
        ingredients.remove(ingredient);
    }


    //OTHER METHODS
    public int countRecipes(){ //returns the number of recipes
        return ingredients.size();
    }







}
