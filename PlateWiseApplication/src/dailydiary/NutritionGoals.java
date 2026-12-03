/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dailydiary;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Properties;

/**
 * Stores and manages the user's daily nutrition targets.
 * 
 * @author matheusreis
 */
public class NutritionGoals {
    private static final String GOALS_FILE = "nutrition_goals.txt";
    
    //default target used when no saved goals exist
    private double calories =2500;
    private double protein =150;
    private double carbs = 300;
    private double fat = 80;
    
    // updates all four targets after validating the values
    public void setGoals(
            double calories,
            double protein,
            double carbs,
            double fat){
        
        validateGoal(calories,"Calories");
        validateGoal(protein,"Protein");
        validateGoal(carbs,"Carbs");
        validateGoal(fat,"Fat");
        
        this.calories = calories;
        this.protein = protein;
        this.carbs = carbs;
        this.fat = fat;
        }
    
    //loads saved targets
    public void loadFromFile() throws IOException{
        File file = new File(GOALS_FILE);
        
        if(!file.exists()){
            return;
        }
        
        Properties properties = new Properties();
        
        try(FileReader reader = new FileReader(file)){
            properties.load(reader);
        }
        
        try{
            double loadedCalories = Double.parseDouble(properties.getProperty("calories","2500"));
            double loadedProtein = Double.parseDouble(properties.getProperty("protein","150"));
            double loadedCarbs = Double.parseDouble(properties.getProperty("carbs","300"));
            double loadedFat = Double.parseDouble(properties.getProperty("fat","80"));
            
            //validate all values before changing the current
            setGoals(
                    loadedCalories,
                    loadedProtein,
                    loadedCarbs,
                    loadedFat
            );
            
        }catch(IllegalArgumentException ex){
            throw new IOException("The nutrition goals file contains invalid values.", ex);
        }
    }
    
    //saves the current targets to a text file
    public void saveToFile() throws IOException{
        Properties properties = new Properties();
        
        properties.setProperty("calories", String.valueOf(calories));
        properties.setProperty("protein", String.valueOf(protein));
        properties.setProperty("carbs", String.valueOf(carbs));
        properties.setProperty("fat", String.valueOf(fat));
        
        try(BufferedWriter writer = new BufferedWriter(new FileWriter(GOALS_FILE))){
            properties.store(writer, "PlateWise Nutrition Goals");
        }
    }
    
    //ensure each target is a positive, finite number
    private void validateGoal(double value, String fieldName){
        if(!Double.isFinite(value) || value <= 0){
            throw new IllegalArgumentException(fieldName + " goal must be greater than zero.");
        }
    }
    
    public double getCalories(){
        return calories;
    }
    
    public double getProtein(){
        return protein;
    }
    
    public double getCarbs(){
        return carbs;
    }
    
    public double getFat(){
        return fat;
    }
 }
