/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dailydiary;

import java.io.Serializable;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;

/**
 * Stores and manages the user's daily nutrition targets.
 * 
 * @author matheusreis
 */
public class NutritionGoals implements Serializable {
    private static final long serialVersionUID = 1L;
    private static final String GOALS_FILE = "data/nutrition_goals.dat";
    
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
    
    //loads saved NutritionGoals object.
    public void loadFromFile() throws IOException{
        File file = new File(GOALS_FILE);
        
        if(!file.exists()){
            return;
        }
                
        try(ObjectInputStream input = 
                new ObjectInputStream(
                        new FileInputStream(file))){
            Object savedObject = input. readObject();
            
            if(!(savedObject instanceof NutritionGoals)){
                throw new IOException(
                        "Invalid nutrition goals file format."
                );
            }
            NutritionGoals savedGoals =
                    (NutritionGoals) savedObject;
            
            //validate values before update
            setGoals(
                    savedGoals.getCalories(),
                    savedGoals.getProtein(),
                    savedGoals.getCarbs(),
                    savedGoals.getFat()
            );
        } catch(ClassNotFoundException ex){
            throw new IOException(
                    "Could not identify saved nutrition goals.", ex
            );
        } catch(IllegalArgumentException ex){
            throw new IOException(
                    "The saved nutrition goals contain invalid values.", ex
            );
        }
    }
    
    //saves the comple NutritionGoals object
    public void saveToFile() throws IOException{
        File file = new File(GOALS_FILE);
        
        //create the date directory when necessary
        File parent = file.getParentFile();
        
        if(parent != null && !parent.exists() && !parent.mkdirs()){
            throw new IOException(
                    "Could not create data directory."
            );
        }
        
        try(ObjectOutputStream output =
                new ObjectOutputStream(
                    new FileOutputStream(file))){
            output.writeObject(this);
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
