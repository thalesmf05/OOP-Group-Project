/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package dailydiary;

import java.io.IOException;

/**
 *
 * @author matheusreis
 */
public interface FileSavable {
    void saveToFile(String fileName) throws IOException;
    void loadFromFile(String fileName) throws IOException;
}
