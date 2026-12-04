/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dailydiary;
import java.time.LocalDate;

/**
 * Nutritional totals for one day
 * @author matheusreis
 */
public class NutritionSummary {
    private final LocalDate date;
    private double totalCalories;
    private double totalProtein;
    private double totalCarbs;
    private double totalFat;
    
    public NutritionSummary(LocalDate date){
        if(date == null){
            throw new IllegalArgumentException(
                    "Date cannot be null."
            );
        }
        
        this.date = date;
    }
    
    // add one food entry to nutritional table
    void addEntry(FoodEntry entry){
        if(entry == null){
            throw new IllegalArgumentException(
                    "Food entry cannot be null."
            );
        }
        
        totalCalories += entry.getCalories();
        totalProtein += entry.getProtein();
        totalCarbs += entry.getCarbs();
        totalFat += entry.getFat();
    }
    
    public LocalDate getDate(){
        return date;
    }
    
    public double getTotalCalories(){
        return totalCalories;
    }

    public double getTotalProtein() {
        return totalProtein;
    }

    public double getTotalCarbs() {
        return totalCarbs;
    }

    public double getTotalFat() {
        return totalFat;
    }
    
}
