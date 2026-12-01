/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dailydiary;

import java.util.ArrayList;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import Persistency.FileStorage;
import java.io.UncheckedIOException;
import java.time.LocalDate;
import java.time.DateTimeException;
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
    private static final String DIARY_FILE = "daily_diary.txt";
    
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
    
    public void saveToFile(String fileName) throws IOException{
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(fileName))){
            for(FoodEntry entry : entries){
                String line;
                
                if(entry instanceof HomeCookedEntry){
                    HomeCookedEntry home = (HomeCookedEntry) entry;
                    
                    line = String.join("|",
                            "HOME",
                            entry.getEntryDate().toString(),
                            entry.getFoodName(),
                            entry.getMealType(),
                            entry.getQuantity(),
                            String.valueOf(entry.getCalories()),
                            String.valueOf(entry.getProtein()),
                            String.valueOf(entry.getCarbs()),
                            String.valueOf(entry.getFat()),
                            home.getIngredients()
                    );
                } else if(entry instanceof TakeawayEntry){
                    TakeawayEntry takeaway = (TakeawayEntry) entry;
                    
                    line = String.join("|",
                            "TAKEAWAY",
                            entry.getEntryDate().toString(),
                            entry.getFoodName(),
                            entry.getMealType(),
                            entry.getQuantity(),
                            String.valueOf(entry.getCalories()),
                            String.valueOf(entry.getProtein()),
                            String.valueOf(entry.getCarbs()),
                            String.valueOf(entry.getFat()),
                            takeaway.getRestaurantName()
                    );
                } else{
                    throw new IOException("Unknown food entry type.");
                }
                
                writer.write(line);
                writer.newLine();             
            }
        }
      
    }
    
    public void loadFromFile(String fileName) throws IOException{
        File file = new File(fileName);
        
        if(!file.exists()){
            return;
        }
        
        ArrayList<FoodEntry> loadedEntries = new ArrayList<>();
        
        try(BufferedReader reader = new BufferedReader(new FileReader(file))){
            
            String line;
            int lineNumber = 0;
            
            while((line = reader.readLine()) != null){
                lineNumber++;
                
                String[] data = line.split("\\|", - 1);
                
                LocalDate entryDate;
                int offset;
                
                // detect which file formate we are reading
                if(data.length == 9){
                    entryDate = LocalDate.now();
                    offset = 0;
                    
                } else if(data.length == 10){
                                        
                    try{
                        entryDate = LocalDate.parse(data[1]);
                    } catch(DateTimeException ex){
                        throw new IOException(
                            "Invalid data at line " + lineNumber, ex
                        );
                    }
                    offset = 1;
                    
                } else {
                    throw new IOException(
                                "Unknown entry type at line " + lineNumber
                        );
                }
              
                try{
                    FoodEntry entry;
                    
                    if(data[0].equals("HOME")) {
                        entry = new HomeCookedEntry( 
                                data[1 + offset],data[2 + offset], data[3 + offset],
                                Double.parseDouble(data[4 + offset]),
                                Double.parseDouble(data[5 + offset]),
                                Double.parseDouble(data[6 + offset]),
                                Double.parseDouble(data[7 + offset]),
                                data[8 + offset],
                                entryDate
                        );
                    } else if (data[0].equals("TAKEAWAY")){
                        entry = new TakeawayEntry( 
                                data[1 + offset],data[2 + offset], data[3 + offset],
                                Double.parseDouble(data[4 + offset]),
                                Double.parseDouble(data[5 + offset]),
                                Double.parseDouble(data[6 + offset]),
                                Double.parseDouble(data[7 + offset]),
                                data[8 + offset],
                                entryDate
                        );
                    } else {
                         throw new IOException(
                                "Unknown entry type at line " + lineNumber
                        );
                    }
                    
                    loadedEntries.add(entry);
                    
                } catch(IllegalArgumentException ex){
                    throw new IOException(
                            "Invalid data at line " + lineNumber, ex
                    );
                }
            }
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
                "Could not save diary.", ex
            );
        }
    }
}
