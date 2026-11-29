package pantry;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.ArrayList;
import javax.swing.JOptionPane;
/**
 * @author Merlin M
 */
public class PantryFileIO {
    // saves the pantry items to a file
    public static void savePantry(Pantry pantry, String fileName) {

        // opens the file to write the pantry items
        try (ObjectOutputStream oStream
                = new ObjectOutputStream(new FileOutputStream(fileName))) {
            // writes the pantry items to the file
            oStream.writeObject(pantry.getItems());
        } catch (IOException e) {
            // displays an error message if saving fails
            JOptionPane.showMessageDialog(null, "Error saving pantry.");
        }
    }
    // loads the pantry items from a file
    public static Pantry loadPantry(String fileName) {
        // creates a new pantry
        Pantry pantry = new Pantry();
        // creates a file using the given file name
        File f = new File(fileName);
        // checks if the file exists
        if (!f.exists()) {
            return pantry;
        }
        // opens the file to read the saved items
        try (ObjectInputStream oStream
                = new ObjectInputStream(new FileInputStream(f))) {
            // reads the saved object from the file
            Object savedObject = oStream.readObject();

            // checks if the saved object is an ArrayList
            if (savedObject instanceof ArrayList<?>) {
                // stores the saved items in a temporary ArrayList
                ArrayList<?> items = (ArrayList<?>) savedObject;
                // loops through each saved item
                for (Object item : items) {
                    // checks if the item is a PantryItem
                    if (item instanceof PantryItem) {
                        pantry.addItem((PantryItem) item);
                    } else {
                        // displays an error if an invalid item is found
                        JOptionPane.showMessageDialog(null, "Invalid pantry data found in file.");
                        return new Pantry();
                    }
                }
            } else {
                // displays an error if the saved object is invalid
                JOptionPane.showMessageDialog(null,
                        "Invalid pantry file.");
            }
        } catch (IOException e) {
            // handles errors when reading the file
            JOptionPane.showMessageDialog(null, "Error loading pantry.");
        } catch (ClassNotFoundException e) {
            // handles errors if a saved class cannot be found
            JOptionPane.showMessageDialog(null, "Pantry item class could not be found.");
        }
        // returns the loaded pantry
        return pantry;
    }
}
