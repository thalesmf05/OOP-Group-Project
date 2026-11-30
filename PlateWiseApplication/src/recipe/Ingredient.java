/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package recipe;

import java.io.Serializable;

/**
 *
 * @author Thales Ferrari
 */
public class Ingredient implements Serializable {
    private static final long serialVersionUID = 1L; //serial version UID

    private static int nextId = 1; //static variable to keep track of the next id

    private final int id;
    private String name;
    private double requiredAmount;
    private final String unit;

    public Ingredient(String name, double requiredAmount, String unit){
        this.id = nextId;
        this.name = name;
        this.requiredAmount = requiredAmount;
        this.unit = unit;
        nextId++; //increment the nextId for the next ingredient
    }

    public String getName() {
        return name;
    }

    public double getRequiredAmount() {
        return requiredAmount;
    }

    public String getUnit() {
        return unit;
    }

}
