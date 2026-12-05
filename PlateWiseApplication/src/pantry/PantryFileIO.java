
package pantry;

import persistency.FileStorage;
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
public class PantryFileIO implements FileStorage {

    private static final String FILE_NAME = "data/pantry.dat";

    // stores the pantry inventory
    private Pantry pantry;

    // creates a new PantryFileIO object
    public PantryFileIO() {
        pantry = new Pantry();
    }

    // saves the pantry items to a file
    @Override
    public void saveToFile() {

        // opens the file to write the pantry items
        File f = new File(FILE_NAME);

        try {
            // creates the data folder if it doesn't exist
            f.getParentFile().mkdirs();

            try (ObjectOutputStream oStream
                    = new ObjectOutputStream(new FileOutputStream(f))) {

                // writes the pantry items to the file
                oStream.writeObject(pantry.getItems());
            }

        } catch (IOException e) {
            // displays an error message if saving fails
            JOptionPane.showMessageDialog(null, "Error saving pantry.");
        }
    }

    // loads the pantry items from a file
    @Override
    public void loadFromFile() {

        // creates a new pantry
        pantry = new Pantry();

        // creates a file using the given file name
        File f = new File(FILE_NAME);

        // checks if the file exists or is empty
        if (!f.exists() || f.length() == 0) {
            return;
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
                        JOptionPane.showMessageDialog(null,"Invalid pantry data found in file.");
                        pantry = new Pantry();
                        return;
                    }
                }

            } else {
                // displays an error if the saved object is invalid
                JOptionPane.showMessageDialog(null,"Invalid pantry file.");
            }

        } catch (IOException e) {
            // handles errors when reading the file
            JOptionPane.showMessageDialog(null, "Error loading pantry.");
        } catch (ClassNotFoundException e) {
            // handles errors if a saved class cannot be found
            JOptionPane.showMessageDialog(null,"Pantry item class could not be found.");
        }
    }
    // returns the loaded pantry
    public Pantry getPantry() {
        return pantry;
    }
}
