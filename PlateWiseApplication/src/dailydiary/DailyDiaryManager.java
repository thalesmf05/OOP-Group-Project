/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dailydiary;

import java.util.ArrayList;

/**
 * This file manages the user's daily food entries
 * @author matheusreis
 */
public class DailyDiaryManager {
    // store all food entries
    private ArrayList<FoodEntry> entries;
    
    // constructor
    public DailyDiaryManager(){
        entries = new ArrayList<>();
    }
    
    // add a food entry
    public void addEntry(FoodEntry entry) {
        if (entry == null){
            throw new IllegalArgumentException(
                    "Food entry cannot be null."
            );
        }
        
        entries.add(entry);
    }
    
    // display and also retrieve all entries
    public ArrayList<FoodEntry> getEntries(){
        return new ArrayList<>(entries);
    }
    
    // search for an entry by food name
    public FoodEntry searchEntry(String foodName){
        if(foodName == null || foodName.trim().isEmpty()){
            return null;
        }
        
        for(FoodEntry entry : entries){
            if(entry.getFoodName().equalsIgnoreCase(
                    foodName.trim())){
                return entry;
            }
        }
        return null;
    }
    
    // delete an entry by food name
    public boolean deleteEntry(String foodName){
        FoodEntry entry = searchEntry(foodName);
        
        if(entry == null){
            return false;
        }
        
        entries.remove(entry);
        return true;
    }
    
    // return the number of entries
    public int getEntryCount(){
        return entries.size();
    }
}
