/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dailydiary;

import java.util.ArrayList;
import java.io.File;
import java.io.IOException;
import java.io.FileOutputStream;
import java.io.FileInputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import Persistency.FileStorage;
import persistency.FileStorage;
import java.io.UncheckedIOException;
import java.time.LocalDate;
import java.util.Map;
import java.util.TreeMap;
import java.util.Comparator;

/**
 * This file manages the user's daily food entries
 * @author matheusreis
 */
public class DailyDiaryManager implements FileStorage{
    // store all food entries
    private ArrayList<FoodEntry> entries;
    
    // file to store diary data
    private static final String DIARY_FILE = "data/daily_diary.dat";
    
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
    
    public boolean removeEntry(FoodEntry entry){
        return entries.remove(entry);
    }
    
    //deletes the exact selected food entry
    public boolean deleteEntry(FoodEntry entry){
        if(entry == null){
            return false;
        }
        
        return entries.remove(entry);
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
    
    public boolean updateEntry(FoodEntry oldEntry, FoodEntry updatedEntry){
        if(oldEntry == null || updatedEntry == null){
            return false;
        }
        
        int index = entries.indexOf(oldEntry);
        
        if(index == -1){
            return false;
        }
        
        entries.set(index, updatedEntry);
        return true;
    }
    
    // return the number of entries
    public int getEntryCount(){
        return entries.size();
    }
    
    // groups food entries by date and calculate daily nutrition totals
    // and return daily summaries in order (newest to oldest)
    public ArrayList<NutritionSummary> getDailyNutritionSummaries(){
        
        //TreeMap keeps the dates sorted (newest first).
        Map<LocalDate, NutritionSummary> dailySummaries = new TreeMap<>(Comparator.reverseOrder());
        
        for(FoodEntry entry:entries){
            LocalDate date = entry.getEntryDate();
            
            NutritionSummary summary = dailySummaries.get(date);
            
            // create a summary
            if(summary == null){
                summary = new NutritionSummary(date);
                dailySummaries.put(date, summary);
            }
            
            // add the mea to that day's totals
            summary.addEntry(entry);
        }
        return new ArrayList<>(dailySummaries.values());
    }
    
    // save the complete list of food entry objects
    public void saveToFile(String fileName) throws IOException{
        
        File file = new File(fileName);
        
        //create the data directory
        File parent = file.getParentFile();
        
        //when necessary
        if(parent != null &&!parent.exists() && !parent.mkdirs()){
            throw new IOException("Could not create data directory");
        }
        
        try (ObjectOutputStream output = 
                new ObjectOutputStream(
                        new FileOutputStream(file))){
            output.writeObject(entries);
        }
    }
    
    //loads the complete list of serialized food entries
    public void loadFromFile(String fileName) throws IOException{
        File file = new File(fileName);
        
        if(!file.exists()){
            return;
        }
        
        ArrayList<FoodEntry> loadedEntries = new ArrayList<>();
        
        
        try (ObjectInputStream input = 
                new ObjectInputStream(
                        new FileInputStream(file))){
            
            Object savedObject = input.readObject();
            
            if(!(savedObject instanceof ArrayList<?>)){
                throw new IOException("Invalid diary file format.");
            }
        
        
        for(Object object : (ArrayList<?>) savedObject){
            if(!(object instanceof FoodEntry)){
                throw new IOException("Invalid food entry found.");
            }
            
            loadedEntries.add((FoodEntry) object);
        }
        
    } catch (ClassNotFoundException ex){
            throw new IOException(
                "Could not identify saved food entries.", ex
            );
    }
        
    entries.clear();
    entries.addAll(loadedEntries);
}
    
    @Override
    public void saveToFile() {
        try{
            saveToFile(DIARY_FILE);
        } catch (IOException ex){
            throw new UncheckedIOException(
                "Could not save diary.", ex
            );
        }
    }
    
    @Override
    public void loadFromFile() {
        try{
            loadFromFile(DIARY_FILE);
        } catch (IOException ex){
            throw new UncheckedIOException(
                "Could not load diary.", ex
            );
        }
    }
}
