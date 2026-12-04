/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package dailydiary;

import java.awt.event.ActionEvent;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

/**
 *
 * @author matheusreis
 */
public class DailyDiaryGUI extends javax.swing.JPanel {
    
    private final DailyDiaryManager diaryManager = new DailyDiaryManager();
    private final NutritionGoals nutritionGoals = new NutritionGoals();
    private final java.util.ArrayList<FoodEntry> displayedEntries = new java.util.ArrayList<>();
    
    //null means that no historical date is selected
    private LocalDate selectedDateFilter;
    
    /**
     * Creates new form dailydiaryGUI
     */
    public DailyDiaryGUI() {
        initComponents();
        loadNutritionGoals();
        
        //connect the save goals button to its action
        saveGoalsBtn.addActionListener(event -> saveNutritionGoals());
        
        try{
            diaryManager.loadFromFile("data/daily_diary.dat");
        } catch(IOException ex) {
            JOptionPane.showMessageDialog(
                    this, "Could not load diary: " + ex.getMessage()
            );
        }
        
        refreshMealsTable();
        configureNutritionHistorySelection();
        configureMealActions();
    }
    
    private void configureMealActions(){
        javax.swing.JPopupMenu menu = new javax.swing.JPopupMenu();
        javax.swing.JMenuItem searchItem = new javax.swing.JMenuItem("Search meal");
        javax.swing.JMenuItem editItem = new javax.swing.JMenuItem("Edit selected meal");
        javax.swing.JMenuItem deleteItem = new javax.swing.JMenuItem("Delete selected meal");
        
        searchItem.addActionListener(event -> searchMeal());
        editItem.addActionListener(event -> editSelectedMeal());
        deleteItem.addActionListener(event -> deleteSelectedMeal());
        
        menu.add(searchItem);
        menu.add(editItem);
        menu.add(deleteItem);
        
        mealsTab.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        
        //select the row under the mouse
        mealsTab.addMouseListener(new java.awt.event.MouseAdapter() {
            private void showMenu(java.awt.event.MouseEvent event){
                if(event.isPopupTrigger()){
                    int row = mealsTab.rowAtPoint(event.getPoint());
                    
                    if(row >= 0){
                        mealsTab.setRowSelectionInterval(row, row);
                    } else{
                        mealsTab.clearSelection();
                    }
                    
                    menu.show(mealsTab, event.getX(), event.getY());
                }
            }
            
            @Override
            public void mousePressed(java.awt.event.MouseEvent event){
                showMenu(event);
            }
            
            @Override
            public void mouseReleased(java.awt.event.MouseEvent event){
                showMenu(event);
            }
        });
        
        //Ctrl + F opens the search prompt
        mealsTab.getInputMap(
                javax.swing.JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT
        ).put(javax.swing.KeyStroke.getKeyStroke("control F"), "searchMeal");
        
        mealsTab.getActionMap().put(
                "searchMeal", 
                new javax.swing.AbstractAction() {
                    @Override
                    public void actionPerformed(ActionEvent event) {
                       searchMeal();
                    }
                }
        );
    }

    //return the FOodEntry represented by the selected table row
    private FoodEntry getSelectedMeal(){
        int selectedRow = mealsTab.getSelectedRow();
        
        if(selectedRow == -1){
            javax.swing.JOptionPane.showMessageDialog(
                    this, "Please select a meal entry first."
            );
            return null;
        }
        
        int modelRow = mealsTab.convertRowIndexToModel(selectedRow);
        
        //check if the modelRow is within the bounds of displayedEntries
        if(modelRow < 0 || modelRow >= displayedEntries.size()){
            return null;
        }
        
        return displayedEntries.get(modelRow);
    }

    //searches for a meal by its excat food name (case_insensitive)
    private void searchMeal(){
        String foodName = javax.swing.JOptionPane.showInputDialog(
            this, "Enter the food name to search:"
        );

        if(foodName == null || foodName.trim().isEmpty()){
            return;
        }

        //search for the meal entry by food name
        FoodEntry foundEntry = diaryManager.searchEntry(foodName);

        //display the search result
        if(foundEntry == null){
            javax.swing.JOptionPane.showMessageDialog(
                    this, "No meal found with the name: " + foodName
            );
            return;
        } else{
            javax.swing.JOptionPane.showMessageDialog(
                    this, 
                    "Meal found:\n"
                    + "Food Name: " + foundEntry.getFoodName() + "\n"
                    + "Meal Type: " + foundEntry.getMealType() + "\n"
                    + "Quantity: " + foundEntry.getQuantity() + "\n"
                    + "Calories: " + foundEntry.getCalories() + " kcal\n"
                    + "Protein: " + foundEntry.getProtein() + " g\n"
                    + "Carbs: " + foundEntry.getCarbs() + " g\n"
                    + "Fat: " + foundEntry.getFat() + " g\n"
                    + "Date: " + foundEntry.getEntryDate()
            );
        }

        //display the date containing the matching meal
        refreshMealsTable(foundEntry.getEntryDate());
        refreshNutritionHistory();

        int row = displayedEntries.indexOf(foundEntry);

        if(row >= 0){
            mealsTab.setRowSelectionInterval(row, row);
        } else{
            mealsTab.clearSelection();
        }
    }

    //edits the selected meal while preserving its entry subtype
    private void editSelectedMeal(){
        FoodEntry selected = getSelectedMeal();
        
        if(selected == null){
            return;
        }
        
        //open a dialog to edit the meal entry
        javax.swing.JTextField foodNameField = new javax.swing.JTextField(selected.getFoodName());

        javax.swing.JComboBox<String> mealTypeField = new javax.swing.JComboBox<>(
                new String[]{"Breakfast", "Lunch", "Dinner", "Snack"}
        );

        mealTypeField.setSelectedItem(selected.getMealType());

        javax.swing.JTextField quantityField = new javax.swing.JTextField(selected.getQuantity());

        javax.swing.JTextField caloriesField = new javax.swing.JTextField(String.valueOf(selected.getCalories()));

        javax.swing.JTextField proteinField = new javax.swing.JTextField(String.valueOf(selected.getProtein()));

        javax.swing.JTextField carbsField = new javax.swing.JTextField(String.valueOf(selected.getCarbs()));

        javax.swing.JTextField fatField = new javax.swing.JTextField(String.valueOf(selected.getFat()));

        javax.swing.JTextField dateField = new javax.swing.JTextField(selected.getEntryDate().toString());

        javax.swing.JTextField extraField;
        String extraLabel;

        if(selected instanceof HomeCookedEntry){
            extraLabel = "Ingredients";
            extraField = new javax.swing.JTextField(((HomeCookedEntry) selected).getIngredients());
        } else {
            extraLabel = "Restaurant";
            extraField = new javax.swing.JTextField(((TakeawayEntry) selected).getRestaurantName());
        }
        
        javax.swing.JPanel panel = new javax.swing.JPanel(new java.awt.GridLayout(0, 2, 8, 6));

        panel.add(new javax.swing.JLabel("Food Name:"));
        panel.add(foodNameField);

        panel.add(new javax.swing.JLabel("Meal Type:"));
        panel.add(mealTypeField);

        panel.add(new javax.swing.JLabel("Quantity:"));
        panel.add(quantityField);

        panel.add(new javax.swing.JLabel("Calories:"));
        panel.add(caloriesField);

        panel.add(new javax.swing.JLabel("Protein (g):"));
        panel.add(proteinField);

        panel.add(new javax.swing.JLabel("Carbs (g):"));
        panel.add(carbsField);

        panel.add(new javax.swing.JLabel("Fat (g):"));
        panel.add(fatField);

        panel.add(new javax.swing.JLabel("Date (YYYY-MM-DD):"));
        panel.add(dateField);

        panel.add(new javax.swing.JLabel(extraLabel + ":"));
        panel.add(extraField);

        int choice = javax.swing.JOptionPane.showConfirmDialog(
                this, panel, "Edit Meal", 
                javax.swing.JOptionPane.OK_CANCEL_OPTION,
                javax.swing.JOptionPane.PLAIN_MESSAGE
        );

        if(choice != javax.swing.JOptionPane.OK_OPTION){
            return;
        }

        try{
            String foodName = foodNameField.getText().trim();
            String mealType = mealTypeField.getSelectedItem().toString();
            String quantity = quantityField.getText().trim();

            double calories = Double.parseDouble(caloriesField.getText().trim());
            double protein = Double.parseDouble(proteinField.getText().trim());
            double carbs = Double.parseDouble(carbsField.getText().trim());
            double fat = Double.parseDouble(fatField.getText().trim());

            LocalDate entryDate = LocalDate.parse(dateField.getText().trim());

            FoodEntry updatedEntry;

            if(selected instanceof HomeCookedEntry){
                updatedEntry = new HomeCookedEntry(
                        foodName, mealType, quantity, calories, protein, carbs, fat,
                        extraField.getText().trim(), entryDate
                );
            } else {
                updatedEntry = new TakeawayEntry(
                        foodName, mealType, quantity, calories, protein, carbs, fat,
                        extraField.getText().trim(), entryDate
                );
            }
            
            if(!diaryManager.updateEntry(selected, updatedEntry)){
                JOptionPane.showMessageDialog(this, "Failed to update the meal entry.");
                return;
            }
            
            try{
                diaryManager.saveToFile("data/daily_diary.dat");
            } catch(IOException ex){
                diaryManager.updateEntry(updatedEntry, selected);
                throw ex;
            }

            refreshMealsTable(updatedEntry.getEntryDate());
            refreshNutritionHistory();

            javax.swing.JOptionPane.showMessageDialog(this, "Meal entry updated successfully.");

        } catch(NumberFormatException ex){
            javax.swing.JOptionPane.showMessageDialog(this, "Please enter valid numbers for calories and macronutrients.");
        } catch(java.time.format.DateTimeParseException ex){
            javax.swing.JOptionPane.showMessageDialog(this, "Please enter a valid date in the format YYYY-MM-DD.");
        } catch(IllegalArgumentException ex){
            javax.swing.JOptionPane.showMessageDialog(this, "Invalid input: " + ex.getMessage());
        } catch(IOException ex){
            javax.swing.JOptionPane.showMessageDialog(this, "Could not save changes: " + ex.getMessage());
        }
    }

    //deletes the salected meal and saved the uipdated diary
    private void deleteSelectedMeal(){
        FoodEntry selected = getSelectedMeal();
        
        if(selected == null){
            return;
        }
        
        int choice = javax.swing.JOptionPane.showConfirmDialog(
                this, "Delete \"" + selected.getFoodName() + "\"?",
                "Confirm Deletion", javax.swing.JOptionPane.YES_NO_OPTION
        );
        
        if(choice != javax.swing.JOptionPane.YES_OPTION){
            return;
        }
        
        if(!diaryManager.deleteEntry(selected)){
            JOptionPane.showMessageDialog(this, "Failed to delete the meal entry.");
            return;
        }
        
        try{
            diaryManager.saveToFile("data/daily_diary.dat");
        } catch(IOException ex){
            diaryManager.addEntry(selected);
            JOptionPane.showMessageDialog(this, "Could not save changes: " + ex.getMessage());
            return;
        }
        
        refreshMealsTable(selectedDateFilter);
        refreshNutritionHistory();
        
        JOptionPane.showMessageDialog(this, "Meal entry deleted successfully.");
    }

    // refresh complete diary and nutrition history
    private void refreshMealsTable(){
       refreshMealsTable(null);
       refreshNutritionHistory();
    }
    
    // display all meals ou only meals belonging to a selected date
    private void refreshMealsTable(LocalDate selectedDate){
        selectedDateFilter = selectedDate;
        DefaultTableModel model = new DefaultTableModel(
                new String[]{
                    "Date",
                    "Meal Type",
                    "Food Name",
                    "Quantity",
                    "Calories (kcal)",
                    "Macros",
                    "Entry Type"
                }, 0
        ){
            @Override
            public boolean isCellEditable(int row, int column){
                return false;
            }
        };
       
        //clear the displayedEntries list before repopulating it
       displayedEntries.clear();

       //populate the table model with entries from the diary manager
       for(FoodEntry entry : diaryManager.getEntries()){
           
           //skip entries that do not belong to the selected date
           if(selectedDate != null && !entry.getEntryDate().equals(selectedDate)){
               continue;
           }
           
           displayedEntries.add(entry);
           
           String macros = String.format(
                   "P: %.1fg C: %.1fg F: %.1fg",
                   entry.getProtein(),
                   entry.getCarbs(),
                   entry.getFat()
           );
           
           model.addRow(new Object[]{
               entry.getEntryDate().format(
                DateTimeFormatter.ofPattern("dd MMM yyyy")
               ),
               entry.getMealType(),
               entry.getFoodName(),
               entry.getQuantity(),
               entry.getCalories(),
               macros,
               entry.getEntryType()
           });
       }
       
       mealsTab.setModel(model);
       
       //set practical widths for the seven table colums
       int[] columnWidths = {100, 100, 190, 100, 90, 210, 110};

       for(int i = 0; i < columnWidths.length; i++){
           mealsTab.getColumnModel().getColumn(i).setPreferredWidth(columnWidths[i]);
       }
       
       //update the meal heading label based on the selected date
       if(selectedDate == null){
           mealHeadingLbl.setText("Meals");
       } else{
           String formattedDate = selectedDate.format(DateTimeFormatter.ofPattern("dd MMM yyyy"));
           
           mealHeadingLbl.setText("Meals - " + formattedDate);
       }
       updateNutritionProgress(selectedDate);
    }
    
    
    
    private void  refreshNutritionHistory(){
        DefaultTableModel model = new DefaultTableModel(
                new String[]{
                    "Date",
                    "Calories (kcal)",
                    "Protein (g)",
                    "Carbs (g)",
                    "Fat (g)"
                }, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column){
                return false;
            }
        };
        
        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd MMM yyyy");
        
        for(NutritionSummary summary : diaryManager.getDailyNutritionSummaries()){
            model.addRow(new Object[]{
                summary.getDate().format(dateFormatter),
                String.format("%.1f", summary.getTotalCalories()),
                String.format("%.1f", summary.getTotalProtein()),
                String.format("%.1f", summary.getTotalCarbs()),
                String.format("%.1f", summary.getTotalFat()),
            });
        }
        
        nutritionTable.setModel(model);
    }
    
    // Conects Nutrition History row selection tot he Meals tab
    private void configureNutritionHistorySelection(){
        nutritionTable.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        
        nutritionTable.getSelectionModel().addListSelectionListener(event -> {
            if(event.getValueIsAdjusting()){
                return;
            }
            
            int selectedRow = nutritionTable.getSelectedRow();
            
            if(selectedRow == -1){
                return;
            }
            
            int modelRow = nutritionTable.convertRowIndexToModel(selectedRow);
            
            //use the same date ordering as the nutritionHistory table
            
            java.util.ArrayList<NutritionSummary> summaries = diaryManager.getDailyNutritionSummaries();
            
            if(modelRow >= 0 && modelRow < summaries.size()){
                LocalDate selectedDate = summaries.get(modelRow).getDate();
                
                refreshMealsTable(selectedDate);
            }
        });
        
        //return to Nutrition clear the filter so another date can be selected
        mealsTabPn.addChangeListener(event -> {
            if(mealsTabPn.getSelectedComponent() == nutritionTabPnl){
                nutritionTable.clearSelection();
                
                //restore the complete diary when returning to Nutrition
                refreshMealsTable(null);
            }
        });
        
        nutritionDescriptionLbl.setText(
                "Select a date, then open Meals to view that day's entries."
        );
    }
    
    //loads saved goals and updates the Goals tab
    private void loadNutritionGoals(){
        try{
            nutritionGoals.loadFromFile();
        } catch(IOException ex){
            JOptionPane.showMessageDialog(this, 
                    "Could not load nutrition goals. Using defaults: " 
                    + ex.getMessage()
            );
        }
        
        //always update the UI
        refreshGoalDisplays();
    }
    
    //updates the four goals card and input fields
    private void refreshGoalDisplays(){
        caloriesGoalTxt.setText(String.valueOf(nutritionGoals.getCalories()));
        proteinGoalTxt.setText(String.valueOf(nutritionGoals.getProtein()));
        carbsGoalTxt.setText(String.valueOf(nutritionGoals.getCarbs()));
        fatGoalTxt.setText(String.valueOf(nutritionGoals.getFat()));
        
        caloriesValueLbl3.setText(String.format("%.0f kcal", nutritionGoals.getCalories()));
        caloriesValueLbl5.setText(String.format("%.0f g", nutritionGoals.getProtein()));
        carbValueLbl.setText(String.format("%.0f g", nutritionGoals.getCarbs()));
        fatGoalValueLbl.setText(String.format("%.0f g", nutritionGoals.getFat()));
    }
    
    //validates and saves the user's nutrition targets
    private void saveNutritionGoals(){
        try{
            double calories = Double.parseDouble(caloriesGoalTxt.getText().trim());
            double protein = Double.parseDouble(proteinGoalTxt.getText().trim());
            double carbs = Double.parseDouble(carbsGoalTxt.getText().trim());
            double fat = Double.parseDouble(fatGoalTxt.getText().trim());
            
            //validate and save using a temporary objct -- existing goals remain unchaded if fails
            NutritionGoals updatedGoals = new NutritionGoals();
            
            updatedGoals.setGoals(calories, protein, carbs, fat);
            
            updatedGoals.saveToFile();
            
            //applu the new goals after saving succeeds
            nutritionGoals.setGoals(calories, protein, carbs, fat);
            
            refreshGoalDisplays();
            updateNutritionProgress(selectedDateFilter);
            
            JOptionPane.showMessageDialog(this, "Nutrition goals saved successfully.");
            
        } catch(NumberFormatException ex){
            JOptionPane.showMessageDialog(this, "Please enter valid number for all nutrition goals.");
            
        } catch(IllegalArgumentException ex){
            JOptionPane.showMessageDialog(this, ex.getMessage());
            
        } catch(IOException ex){
            JOptionPane.showMessageDialog(this, "Could not save nutrition goals: " + ex.getMessage());
        }
    }
        
    private void updateNutritionProgress(LocalDate selectedDate) {
        double totalCalories =0;
        double totalProtein =0;
        double totalCarbs =0;
        double totalFat =0;
        
        //calculate totals from all food entries
        for(FoodEntry entry :  diaryManager.getEntries()){
            if(selectedDate != null && !entry.getEntryDate().equals(selectedDate)){
                continue;
                }
            
            totalCalories += entry.getCalories();
            totalProtein += entry.getProtein();
            totalCarbs += entry.getCarbs();
            totalFat += entry.getFat();
            }
        
        //update nutrition labels
        caloriesValueLbl.setText(
                String.format("%.0f / %.0f kcal",
                        totalCalories, nutritionGoals.getCalories())
        );
        
        proteinValueLbl.setText(
                String.format("%.1f / %.0f g",
                        totalProtein, nutritionGoals.getProtein())
        );
        
        carbsValueLbl.setText(
                String.format("%.1f / %.0f g",
                        totalCarbs, nutritionGoals.getCarbs())
        );
        
        fatValueLbl.setText(
                String.format("%.1f / %.0f g",
                        totalFat, nutritionGoals.getFat())
        );
        
        // update progress bars
        caloriesProgressBar.setValue(
                calculatePercentage(totalCalories, nutritionGoals.getCalories())
        );
        
        proteinProgressBar.setValue(
                calculatePercentage(totalProtein, nutritionGoals.getProtein())
        );

        carbsProgressBar.setValue(
                calculatePercentage(totalCarbs, nutritionGoals.getCarbs())
        );

        fatProgressBar.setValue(
                calculatePercentage(totalFat, nutritionGoals.getFat())
        );
    }
   
    private int calculatePercentage(double current, double goal){
        return(int) Math.min(100, Math.round((current / goal) * 100));
    }
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        headerPnl = new javax.swing.JPanel();
        dailyDiaryTitleLbl = new javax.swing.JLabel();
        dailyDiaryDescLbl = new javax.swing.JLabel();
        nutritionPnl = new javax.swing.JPanel();
        caloriesCardPnl = new javax.swing.JPanel();
        caloriesTitleLbl = new javax.swing.JLabel();
        caloriesValueLbl = new javax.swing.JLabel();
        caloriesProgressBar = new javax.swing.JProgressBar();
        proteinCardPnl = new javax.swing.JPanel();
        proteinTitleLbl = new javax.swing.JLabel();
        proteinProgressBar = new javax.swing.JProgressBar();
        proteinValueLbl = new javax.swing.JLabel();
        carbsCardPnl = new javax.swing.JPanel();
        carbsTitleLbl = new javax.swing.JLabel();
        carbsValueLbl = new javax.swing.JLabel();
        carbsProgressBar = new javax.swing.JProgressBar();
        fatCardPnl = new javax.swing.JPanel();
        fatTitleLbl = new javax.swing.JLabel();
        fatValueLbl = new javax.swing.JLabel();
        fatProgressBar = new javax.swing.JProgressBar();
        mealsPnl = new javax.swing.JPanel();
        mealsTabPn = new javax.swing.JTabbedPane();
        mealsTabPnl = new javax.swing.JPanel();
        mealsScrollPnl = new javax.swing.JScrollPane();
        mealsTab = new javax.swing.JTable();
        addMealBtn = new javax.swing.JButton();
        mealHeadingLbl = new javax.swing.JLabel();
        nutritionTabPnl = new javax.swing.JPanel();
        nutritionHeadingLbl = new javax.swing.JLabel();
        nutritionDescriptionLbl = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        nutritionTable = new javax.swing.JTable();
        goalsTabPnl = new javax.swing.JPanel();
        goalsHeadingLbl = new javax.swing.JLabel();
        goalsDescLbl = new javax.swing.JLabel();
        caloriesGoalPnl = new javax.swing.JPanel();
        caloriesGoalsTitleLbl = new javax.swing.JLabel();
        caloriesValueLbl3 = new javax.swing.JLabel();
        targetCalLbl = new javax.swing.JLabel();
        editGoalsPnl = new javax.swing.JPanel();
        editTitleLbl = new javax.swing.JLabel();
        caloriesGoalTxt = new javax.swing.JTextField();
        carbsGoalTxt = new javax.swing.JTextField();
        proteinGoalTxt = new javax.swing.JTextField();
        fatGoalTxt = new javax.swing.JTextField();
        caloriesGoalLbl = new javax.swing.JLabel();
        proteinGoalLbl = new javax.swing.JLabel();
        carbsGoalLbl = new javax.swing.JLabel();
        fatGoalLbl = new javax.swing.JLabel();
        saveGoalsBtn = new javax.swing.JButton();
        carbGoalPnl = new javax.swing.JPanel();
        carbGoalTitleLbl = new javax.swing.JLabel();
        carbValueLbl = new javax.swing.JLabel();
        targetCarbLbl = new javax.swing.JLabel();
        proteinGoalPnl = new javax.swing.JPanel();
        proteinGoalsTitleLbl = new javax.swing.JLabel();
        caloriesValueLbl5 = new javax.swing.JLabel();
        targetProteinLbl = new javax.swing.JLabel();
        fatGoalPnl = new javax.swing.JPanel();
        fatGoalTitleLbl = new javax.swing.JLabel();
        fatGoalValueLbl = new javax.swing.JLabel();
        targetFatLbl = new javax.swing.JLabel();

        setBackground(new java.awt.Color(18, 27, 40));
        setFont(new java.awt.Font("SansSerif", 0, 13)); // NOI18N
        setPreferredSize(new java.awt.Dimension(1000, 750));

        headerPnl.setBackground(new java.awt.Color(23, 40, 59));
        headerPnl.setPreferredSize(new java.awt.Dimension(1000, 115));

        dailyDiaryTitleLbl.setFont(new java.awt.Font("SansSerif", 1, 24)); // NOI18N
        dailyDiaryTitleLbl.setForeground(new java.awt.Color(241, 245, 249));
        dailyDiaryTitleLbl.setText("Daily Diary");

        dailyDiaryDescLbl.setFont(new java.awt.Font("SansSerif", 0, 12)); // NOI18N
        dailyDiaryDescLbl.setForeground(new java.awt.Color(181, 198, 216));
        dailyDiaryDescLbl.setText("Track your meals, calories and nutrients.");

        javax.swing.GroupLayout headerPnlLayout = new javax.swing.GroupLayout(headerPnl);
        headerPnl.setLayout(headerPnlLayout);
        headerPnlLayout.setHorizontalGroup(
            headerPnlLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(headerPnlLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(headerPnlLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(dailyDiaryDescLbl)
                    .addComponent(dailyDiaryTitleLbl))
                .addContainerGap(752, Short.MAX_VALUE))
        );
        headerPnlLayout.setVerticalGroup(
            headerPnlLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(headerPnlLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(dailyDiaryTitleLbl)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(dailyDiaryDescLbl)
                .addContainerGap(58, Short.MAX_VALUE))
        );

        nutritionPnl.setBackground(new java.awt.Color(18, 27, 40));
        nutritionPnl.setToolTipText("");
        nutritionPnl.setMinimumSize(new java.awt.Dimension(0, 125));
        nutritionPnl.setPreferredSize(new java.awt.Dimension(1000, 125));

        caloriesCardPnl.setBackground(new java.awt.Color(18, 59, 59));
        caloriesCardPnl.setToolTipText("");
        caloriesCardPnl.setPreferredSize(new java.awt.Dimension(220, 100));

        caloriesTitleLbl.setBackground(new java.awt.Color(241, 245, 249));
        caloriesTitleLbl.setFont(new java.awt.Font("SansSerif", 1, 14)); // NOI18N
        caloriesTitleLbl.setForeground(new java.awt.Color(241, 245, 249));
        caloriesTitleLbl.setText("Calories");

        caloriesValueLbl.setFont(new java.awt.Font("SansSerif", 1, 20)); // NOI18N
        caloriesValueLbl.setForeground(new java.awt.Color(255, 255, 255));
        caloriesValueLbl.setText("1,850 / 2,500 kcal");

        caloriesProgressBar.setBackground(new java.awt.Color(49, 74, 80));
        caloriesProgressBar.setFont(new java.awt.Font("SansSerif", 0, 11)); // NOI18N
        caloriesProgressBar.setForeground(new java.awt.Color(55, 125, 122));
        caloriesProgressBar.setValue(74);
        caloriesProgressBar.setBorderPainted(false);

        javax.swing.GroupLayout caloriesCardPnlLayout = new javax.swing.GroupLayout(caloriesCardPnl);
        caloriesCardPnl.setLayout(caloriesCardPnlLayout);
        caloriesCardPnlLayout.setHorizontalGroup(
            caloriesCardPnlLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(caloriesCardPnlLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(caloriesCardPnlLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(caloriesProgressBar, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(caloriesCardPnlLayout.createSequentialGroup()
                        .addGroup(caloriesCardPnlLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(caloriesTitleLbl)
                            .addComponent(caloriesValueLbl))
                        .addGap(0, 19, Short.MAX_VALUE)))
                .addContainerGap())
        );
        caloriesCardPnlLayout.setVerticalGroup(
            caloriesCardPnlLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(caloriesCardPnlLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(caloriesTitleLbl)
                .addGap(18, 18, 18)
                .addComponent(caloriesValueLbl)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(caloriesProgressBar, javax.swing.GroupLayout.PREFERRED_SIZE, 6, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(16, Short.MAX_VALUE))
        );

        caloriesTitleLbl.getAccessibleContext().setAccessibleDescription("");

        proteinCardPnl.setBackground(new java.awt.Color(18, 47, 70));
        proteinCardPnl.setToolTipText("");
        proteinCardPnl.setPreferredSize(new java.awt.Dimension(220, 100));

        proteinTitleLbl.setBackground(new java.awt.Color(241, 245, 249));
        proteinTitleLbl.setFont(new java.awt.Font("SansSerif", 1, 14)); // NOI18N
        proteinTitleLbl.setForeground(new java.awt.Color(241, 245, 249));
        proteinTitleLbl.setText("Protein");

        proteinProgressBar.setBackground(new java.awt.Color(49, 74, 80));
        proteinProgressBar.setFont(new java.awt.Font("SansSerif", 0, 11)); // NOI18N
        proteinProgressBar.setForeground(new java.awt.Color(70, 190, 240));
        proteinProgressBar.setValue(80);
        proteinProgressBar.setBorderPainted(false);

        proteinValueLbl.setFont(new java.awt.Font("SansSerif", 1, 20)); // NOI18N
        proteinValueLbl.setForeground(new java.awt.Color(255, 255, 255));
        proteinValueLbl.setText("120 / 150 g");

        javax.swing.GroupLayout proteinCardPnlLayout = new javax.swing.GroupLayout(proteinCardPnl);
        proteinCardPnl.setLayout(proteinCardPnlLayout);
        proteinCardPnlLayout.setHorizontalGroup(
            proteinCardPnlLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(proteinCardPnlLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(proteinCardPnlLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(proteinTitleLbl)
                    .addComponent(proteinValueLbl))
                .addContainerGap(91, Short.MAX_VALUE))
            .addGroup(proteinCardPnlLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(proteinCardPnlLayout.createSequentialGroup()
                    .addContainerGap()
                    .addComponent(proteinProgressBar, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addContainerGap()))
        );
        proteinCardPnlLayout.setVerticalGroup(
            proteinCardPnlLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(proteinCardPnlLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(proteinTitleLbl)
                .addGap(18, 18, 18)
                .addComponent(proteinValueLbl)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
            .addGroup(proteinCardPnlLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(proteinCardPnlLayout.createSequentialGroup()
                    .addGap(73, 73, 73)
                    .addComponent(proteinProgressBar, javax.swing.GroupLayout.PREFERRED_SIZE, 6, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addContainerGap(21, Short.MAX_VALUE)))
        );

        carbsCardPnl.setBackground(new java.awt.Color(41, 36, 66));
        carbsCardPnl.setToolTipText("");
        carbsCardPnl.setPreferredSize(new java.awt.Dimension(220, 100));

        carbsTitleLbl.setBackground(new java.awt.Color(241, 245, 249));
        carbsTitleLbl.setFont(new java.awt.Font("SansSerif", 1, 14)); // NOI18N
        carbsTitleLbl.setForeground(new java.awt.Color(241, 245, 249));
        carbsTitleLbl.setText("Carbs");

        carbsValueLbl.setFont(new java.awt.Font("SansSerif", 1, 20)); // NOI18N
        carbsValueLbl.setForeground(new java.awt.Color(255, 255, 255));
        carbsValueLbl.setText("210 / 300 g");

        carbsProgressBar.setBackground(new java.awt.Color(49, 74, 80));
        carbsProgressBar.setFont(new java.awt.Font("SansSerif", 0, 11)); // NOI18N
        carbsProgressBar.setForeground(new java.awt.Color(112, 91, 157));
        carbsProgressBar.setValue(70);
        carbsProgressBar.setBorderPainted(false);

        javax.swing.GroupLayout carbsCardPnlLayout = new javax.swing.GroupLayout(carbsCardPnl);
        carbsCardPnl.setLayout(carbsCardPnlLayout);
        carbsCardPnlLayout.setHorizontalGroup(
            carbsCardPnlLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(carbsCardPnlLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(carbsCardPnlLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(carbsTitleLbl)
                    .addComponent(carbsValueLbl))
                .addContainerGap(91, Short.MAX_VALUE))
            .addGroup(carbsCardPnlLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(carbsCardPnlLayout.createSequentialGroup()
                    .addContainerGap()
                    .addComponent(carbsProgressBar, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addContainerGap()))
        );
        carbsCardPnlLayout.setVerticalGroup(
            carbsCardPnlLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(carbsCardPnlLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(carbsTitleLbl)
                .addGap(18, 18, 18)
                .addComponent(carbsValueLbl)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
            .addGroup(carbsCardPnlLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(carbsCardPnlLayout.createSequentialGroup()
                    .addGap(73, 73, 73)
                    .addComponent(carbsProgressBar, javax.swing.GroupLayout.PREFERRED_SIZE, 6, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addContainerGap(21, Short.MAX_VALUE)))
        );

        fatCardPnl.setBackground(new java.awt.Color(57, 52, 38));
        fatCardPnl.setToolTipText("");
        fatCardPnl.setPreferredSize(new java.awt.Dimension(220, 100));

        fatTitleLbl.setBackground(new java.awt.Color(241, 245, 249));
        fatTitleLbl.setFont(new java.awt.Font("SansSerif", 1, 14)); // NOI18N
        fatTitleLbl.setForeground(new java.awt.Color(241, 245, 249));
        fatTitleLbl.setText("Fat");

        fatValueLbl.setFont(new java.awt.Font("SansSerif", 1, 20)); // NOI18N
        fatValueLbl.setForeground(new java.awt.Color(255, 255, 255));
        fatValueLbl.setText("62 / 80 g");

        fatProgressBar.setBackground(new java.awt.Color(49, 74, 80));
        fatProgressBar.setFont(new java.awt.Font("SansSerif", 0, 11)); // NOI18N
        fatProgressBar.setForeground(new java.awt.Color(244, 197, 66));
        fatProgressBar.setValue(78);
        fatProgressBar.setBorderPainted(false);

        javax.swing.GroupLayout fatCardPnlLayout = new javax.swing.GroupLayout(fatCardPnl);
        fatCardPnl.setLayout(fatCardPnlLayout);
        fatCardPnlLayout.setHorizontalGroup(
            fatCardPnlLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(fatCardPnlLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(fatCardPnlLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(fatTitleLbl)
                    .addComponent(fatValueLbl))
                .addContainerGap(117, Short.MAX_VALUE))
            .addGroup(fatCardPnlLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(fatCardPnlLayout.createSequentialGroup()
                    .addContainerGap()
                    .addComponent(fatProgressBar, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addContainerGap()))
        );
        fatCardPnlLayout.setVerticalGroup(
            fatCardPnlLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(fatCardPnlLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(fatTitleLbl)
                .addGap(18, 18, 18)
                .addComponent(fatValueLbl)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
            .addGroup(fatCardPnlLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(fatCardPnlLayout.createSequentialGroup()
                    .addGap(73, 73, 73)
                    .addComponent(fatProgressBar, javax.swing.GroupLayout.PREFERRED_SIZE, 6, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addContainerGap(21, Short.MAX_VALUE)))
        );

        javax.swing.GroupLayout nutritionPnlLayout = new javax.swing.GroupLayout(nutritionPnl);
        nutritionPnl.setLayout(nutritionPnlLayout);
        nutritionPnlLayout.setHorizontalGroup(
            nutritionPnlLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(nutritionPnlLayout.createSequentialGroup()
                .addContainerGap(15, Short.MAX_VALUE)
                .addComponent(caloriesCardPnl, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(30, 30, 30)
                .addComponent(proteinCardPnl, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(30, 30, 30)
                .addComponent(carbsCardPnl, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(30, 30, 30)
                .addComponent(fatCardPnl, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(15, Short.MAX_VALUE))
        );
        nutritionPnlLayout.setVerticalGroup(
            nutritionPnlLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(nutritionPnlLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(nutritionPnlLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                    .addComponent(carbsCardPnl, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(proteinCardPnl, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(caloriesCardPnl, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(fatCardPnl, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        mealsPnl.setBackground(new java.awt.Color(18, 32, 48));
        mealsPnl.setPreferredSize(new java.awt.Dimension(1000, 430));

        mealsTabPn.setBackground(new java.awt.Color(23, 40, 59));
        mealsTabPn.setForeground(new java.awt.Color(255, 255, 255));

        mealsTabPnl.setBackground(new java.awt.Color(18, 32, 48));

        mealsScrollPnl.setPreferredSize(new java.awt.Dimension(452, 270));
        mealsScrollPnl.setSize(new java.awt.Dimension(452, 270));

        mealsTab.setBackground(new java.awt.Color(23, 40, 59));
        mealsTab.setFont(new java.awt.Font("SansSerif", 0, 13)); // NOI18N
        mealsTab.setForeground(new java.awt.Color(255, 255, 255));
        mealsTab.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {"Breakfast", "Oats, Banana, Protein Shake", "1 portion",  new Integer(520), "P: 35g C: 70g F: 15g", "Edit / Delete"},
                {"Lunch", "Chicken, Rice, Broccoli", "1 portion",  new Integer(650), "P: 45g C: 80g F: 18g", "Edit / Delete"},
                {"Dinner", "Salmon, Sweet Potato, Greens", "1 portion",  new Integer(680), "P: 40g C: 60g F: 20g", "Edit / Delete"},
                {"Snacks", "Greek Yoghurt, Nuts", "1 portion",  new Integer(220), "P: 15g C: 25g F: 10g", "Edit / Delete"}
            },
            new String [] {
                "Time", "Food Item", "Quantity", "Calories", "Macros", "Actions"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.Integer.class, java.lang.Object.class, java.lang.Object.class
            };
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        mealsTab.setGridColor(new java.awt.Color(38, 59, 78));
        mealsTab.setRowHeight(55);
        mealsTab.setSelectionBackground(new java.awt.Color(35, 119, 220));
        mealsTab.setSelectionForeground(new java.awt.Color(255, 255, 255));
        mealsTab.setShowGrid(true);
        mealsTab.setShowHorizontalLines(true);
        mealsScrollPnl.setViewportView(mealsTab);
        if (mealsTab.getColumnModel().getColumnCount() > 0) {
            mealsTab.getColumnModel().getColumn(0).setResizable(false);
            mealsTab.getColumnModel().getColumn(0).setPreferredWidth(140);
            mealsTab.getColumnModel().getColumn(1).setResizable(false);
            mealsTab.getColumnModel().getColumn(1).setPreferredWidth(250);
            mealsTab.getColumnModel().getColumn(2).setResizable(false);
            mealsTab.getColumnModel().getColumn(2).setPreferredWidth(130);
            mealsTab.getColumnModel().getColumn(3).setResizable(false);
            mealsTab.getColumnModel().getColumn(3).setPreferredWidth(120);
            mealsTab.getColumnModel().getColumn(4).setResizable(false);
            mealsTab.getColumnModel().getColumn(4).setPreferredWidth(230);
            mealsTab.getColumnModel().getColumn(5).setResizable(false);
            mealsTab.getColumnModel().getColumn(5).setPreferredWidth(160);
        }

        addMealBtn.setFont(new java.awt.Font("SansSerif", 1, 13)); // NOI18N
        addMealBtn.setForeground(new java.awt.Color(35, 119, 220));
        addMealBtn.setText("+ Add Meal");
        addMealBtn.setMaximumSize(new java.awt.Dimension(130, 36));
        addMealBtn.setMinimumSize(new java.awt.Dimension(130, 36));
        addMealBtn.setPreferredSize(new java.awt.Dimension(130, 36));
        addMealBtn.addActionListener(this::addMealBtnActionPerformed);

        mealHeadingLbl.setFont(new java.awt.Font("SansSerif", 1, 20)); // NOI18N
        mealHeadingLbl.setForeground(new java.awt.Color(255, 255, 255));
        mealHeadingLbl.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        mealHeadingLbl.setText("Meals");

        javax.swing.GroupLayout mealsTabPnlLayout = new javax.swing.GroupLayout(mealsTabPnl);
        mealsTabPnl.setLayout(mealsTabPnlLayout);
        mealsTabPnlLayout.setHorizontalGroup(
            mealsTabPnlLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(mealsTabPnlLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(mealHeadingLbl)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 759, Short.MAX_VALUE)
                .addComponent(addMealBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 114, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
            .addComponent(mealsScrollPnl, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        mealsTabPnlLayout.setVerticalGroup(
            mealsTabPnlLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(mealsTabPnlLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(mealsTabPnlLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(mealsTabPnlLayout.createSequentialGroup()
                        .addGap(4, 4, 4)
                        .addComponent(addMealBtn, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addComponent(mealHeadingLbl, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addComponent(mealsScrollPnl, javax.swing.GroupLayout.PREFERRED_SIZE, 250, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(90, 90, 90))
        );

        mealsTabPn.addTab("Meals", mealsTabPnl);

        nutritionTabPnl.setBackground(new java.awt.Color(18, 32, 48));

        nutritionHeadingLbl.setFont(new java.awt.Font("SansSerif", 1, 20)); // NOI18N
        nutritionHeadingLbl.setForeground(new java.awt.Color(255, 255, 255));
        nutritionHeadingLbl.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        nutritionHeadingLbl.setText("Nutritional Breakdown");

        nutritionDescriptionLbl.setFont(new java.awt.Font("SansSerif", 0, 13)); // NOI18N
        nutritionDescriptionLbl.setForeground(new java.awt.Color(181, 198, 216));
        nutritionDescriptionLbl.setText("View the calories and macronutrients for each meal.");

        nutritionTable.setBackground(new java.awt.Color(23, 40, 59));
        nutritionTable.setFont(new java.awt.Font("SansSerif", 0, 13)); // NOI18N
        nutritionTable.setForeground(new java.awt.Color(255, 255, 255));
        nutritionTable.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {"Breakfast ",  new Integer(520),  new Integer(35),  new Integer(70),  new Integer(15)},
                {"Lunch",  new Integer(650),  new Integer(45),  new Integer(80),  new Integer(18)},
                {"Dinner",  new Integer(680),  new Integer(40),  new Integer(60),  new Integer(20)},
                {"Snacks",  new Integer(220),  new Integer(15),  new Integer(25),  new Integer(10)}
            },
            new String [] {
                "Meal", "Calories (kcal)", "Protein (g)", "Carbs (g)", "Fat (g)"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.String.class, java.lang.Integer.class, java.lang.Integer.class, java.lang.Integer.class, java.lang.Integer.class
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }
        });
        nutritionTable.setGridColor(new java.awt.Color(38, 59, 78));
        nutritionTable.setRowHeight(55);
        nutritionTable.setSelectionBackground(new java.awt.Color(23, 40, 59));
        nutritionTable.setShowGrid(true);
        jScrollPane1.setViewportView(nutritionTable);

        javax.swing.GroupLayout nutritionTabPnlLayout = new javax.swing.GroupLayout(nutritionTabPnl);
        nutritionTabPnl.setLayout(nutritionTabPnlLayout);
        nutritionTabPnlLayout.setHorizontalGroup(
            nutritionTabPnlLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(nutritionTabPnlLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(nutritionTabPnlLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(nutritionTabPnlLayout.createSequentialGroup()
                        .addComponent(jScrollPane1)
                        .addContainerGap())
                    .addGroup(nutritionTabPnlLayout.createSequentialGroup()
                        .addGroup(nutritionTabPnlLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(nutritionHeadingLbl)
                            .addComponent(nutritionDescriptionLbl))
                        .addGap(501, 613, Short.MAX_VALUE))))
        );
        nutritionTabPnlLayout.setVerticalGroup(
            nutritionTabPnlLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(nutritionTabPnlLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(nutritionHeadingLbl)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(nutritionDescriptionLbl)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 243, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );

        mealsTabPn.addTab("Nutrition", nutritionTabPnl);

        goalsTabPnl.setBackground(new java.awt.Color(18, 32, 48));
        goalsTabPnl.setForeground(new java.awt.Color(181, 198, 216));
        goalsTabPnl.setDoubleBuffered(false);
        goalsTabPnl.setFont(new java.awt.Font("SansSerif", 0, 13)); // NOI18N
        goalsTabPnl.setPreferredSize(new java.awt.Dimension(1000, 430));

        goalsHeadingLbl.setFont(new java.awt.Font("SansSerif", 1, 20)); // NOI18N
        goalsHeadingLbl.setForeground(new java.awt.Color(255, 255, 255));
        goalsHeadingLbl.setText("Daily Nutrition Goals");

        goalsDescLbl.setFont(new java.awt.Font("SansSerif", 0, 13)); // NOI18N
        goalsDescLbl.setForeground(new java.awt.Color(181, 198, 216));
        goalsDescLbl.setText("Set your daily targets and track your progress.");

        caloriesGoalPnl.setPreferredSize(new java.awt.Dimension(350, 75));

        caloriesGoalsTitleLbl.setBackground(new java.awt.Color(241, 245, 249));
        caloriesGoalsTitleLbl.setFont(new java.awt.Font("SansSerif", 1, 12)); // NOI18N
        caloriesGoalsTitleLbl.setText("Calories");

        caloriesValueLbl3.setFont(new java.awt.Font("SansSerif", 1, 20)); // NOI18N
        caloriesValueLbl3.setText("2,500 kcal");

        targetCalLbl.setFont(new java.awt.Font("SansSerif", 0, 13)); // NOI18N
        targetCalLbl.setText("Daily target");

        javax.swing.GroupLayout caloriesGoalPnlLayout = new javax.swing.GroupLayout(caloriesGoalPnl);
        caloriesGoalPnl.setLayout(caloriesGoalPnlLayout);
        caloriesGoalPnlLayout.setHorizontalGroup(
            caloriesGoalPnlLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(caloriesGoalPnlLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(caloriesGoalPnlLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(caloriesGoalsTitleLbl)
                    .addComponent(caloriesValueLbl3)
                    .addComponent(targetCalLbl))
                .addContainerGap(237, Short.MAX_VALUE))
        );
        caloriesGoalPnlLayout.setVerticalGroup(
            caloriesGoalPnlLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(caloriesGoalPnlLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(caloriesGoalsTitleLbl)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(caloriesValueLbl3)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(targetCalLbl)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        editGoalsPnl.setPreferredSize(new java.awt.Dimension(920, 190));

        editTitleLbl.setFont(new java.awt.Font("SansSerif", 1, 14)); // NOI18N
        editTitleLbl.setText("Edit Daily Targets");

        caloriesGoalTxt.setFont(new java.awt.Font("SansSerif", 0, 13)); // NOI18N
        caloriesGoalTxt.setText("2500");
        caloriesGoalTxt.addActionListener(this::caloriesGoalTxtActionPerformed);

        carbsGoalTxt.setFont(new java.awt.Font("SansSerif", 0, 13)); // NOI18N
        carbsGoalTxt.setText("300");
        carbsGoalTxt.addActionListener(this::carbsGoalTxtActionPerformed);

        proteinGoalTxt.setText("150");

        fatGoalTxt.setFont(new java.awt.Font("SansSerif", 0, 13)); // NOI18N
        fatGoalTxt.setText("80");

        caloriesGoalLbl.setFont(new java.awt.Font("SansSerif", 0, 13)); // NOI18N
        caloriesGoalLbl.setText("Calories (kcal)");

        proteinGoalLbl.setFont(new java.awt.Font("SansSerif", 0, 13)); // NOI18N
        proteinGoalLbl.setText("Carbohydrates (g)");

        carbsGoalLbl.setFont(new java.awt.Font("SansSerif", 0, 13)); // NOI18N
        carbsGoalLbl.setText("Protein (g)");

        fatGoalLbl.setFont(new java.awt.Font("SansSerif", 0, 13)); // NOI18N
        fatGoalLbl.setText("Fat (g)");

        saveGoalsBtn.setText("Save Goals");

        javax.swing.GroupLayout editGoalsPnlLayout = new javax.swing.GroupLayout(editGoalsPnl);
        editGoalsPnl.setLayout(editGoalsPnlLayout);
        editGoalsPnlLayout.setHorizontalGroup(
            editGoalsPnlLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, editGoalsPnlLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(editGoalsPnlLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(editTitleLbl)
                    .addGroup(editGoalsPnlLayout.createSequentialGroup()
                        .addGroup(editGoalsPnlLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(caloriesGoalLbl)
                            .addComponent(proteinGoalLbl)
                            .addComponent(caloriesGoalTxt, javax.swing.GroupLayout.DEFAULT_SIZE, 350, Short.MAX_VALUE)
                            .addComponent(carbsGoalTxt))
                        .addGap(12, 12, 12)
                        .addGroup(editGoalsPnlLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addGroup(editGoalsPnlLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, editGoalsPnlLayout.createSequentialGroup()
                                    .addComponent(fatGoalLbl)
                                    .addGap(334, 334, 334))
                                .addComponent(carbsGoalLbl))
                            .addComponent(proteinGoalTxt)
                            .addComponent(fatGoalTxt))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(saveGoalsBtn, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                .addGap(21, 21, 21))
        );
        editGoalsPnlLayout.setVerticalGroup(
            editGoalsPnlLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, editGoalsPnlLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(editTitleLbl)
                .addGap(10, 10, 10)
                .addGroup(editGoalsPnlLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(caloriesGoalLbl)
                    .addComponent(carbsGoalLbl))
                .addGap(5, 5, 5)
                .addGroup(editGoalsPnlLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(caloriesGoalTxt, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(proteinGoalTxt, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(10, 10, 10)
                .addGroup(editGoalsPnlLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(proteinGoalLbl)
                    .addComponent(fatGoalLbl))
                .addGap(11, 11, 11)
                .addGroup(editGoalsPnlLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(carbsGoalTxt, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(fatGoalTxt)
                    .addComponent(saveGoalsBtn))
                .addContainerGap())
        );

        carbGoalPnl.setPreferredSize(new java.awt.Dimension(350, 75));

        carbGoalTitleLbl.setBackground(new java.awt.Color(241, 245, 249));
        carbGoalTitleLbl.setFont(new java.awt.Font("SansSerif", 1, 12)); // NOI18N
        carbGoalTitleLbl.setText("Carbs");

        carbValueLbl.setFont(new java.awt.Font("SansSerif", 1, 20)); // NOI18N
        carbValueLbl.setText("300 g");

        targetCarbLbl.setFont(new java.awt.Font("SansSerif", 0, 13)); // NOI18N
        targetCarbLbl.setText("Daily target");

        javax.swing.GroupLayout carbGoalPnlLayout = new javax.swing.GroupLayout(carbGoalPnl);
        carbGoalPnl.setLayout(carbGoalPnlLayout);
        carbGoalPnlLayout.setHorizontalGroup(
            carbGoalPnlLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(carbGoalPnlLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(carbGoalPnlLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(carbGoalTitleLbl)
                    .addComponent(carbValueLbl)
                    .addComponent(targetCarbLbl))
                .addGap(122, 271, Short.MAX_VALUE))
        );
        carbGoalPnlLayout.setVerticalGroup(
            carbGoalPnlLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(carbGoalPnlLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(carbGoalTitleLbl)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(carbValueLbl)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(targetCarbLbl)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        proteinGoalPnl.setPreferredSize(new java.awt.Dimension(350, 75));

        proteinGoalsTitleLbl.setBackground(new java.awt.Color(241, 245, 249));
        proteinGoalsTitleLbl.setFont(new java.awt.Font("SansSerif", 1, 12)); // NOI18N
        proteinGoalsTitleLbl.setText("Protein");

        caloriesValueLbl5.setFont(new java.awt.Font("SansSerif", 1, 20)); // NOI18N
        caloriesValueLbl5.setText("150 g");

        targetProteinLbl.setFont(new java.awt.Font("SansSerif", 0, 13)); // NOI18N
        targetProteinLbl.setText("Daily target");

        javax.swing.GroupLayout proteinGoalPnlLayout = new javax.swing.GroupLayout(proteinGoalPnl);
        proteinGoalPnl.setLayout(proteinGoalPnlLayout);
        proteinGoalPnlLayout.setHorizontalGroup(
            proteinGoalPnlLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(proteinGoalPnlLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(proteinGoalPnlLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(targetProteinLbl)
                    .addComponent(caloriesValueLbl5)
                    .addComponent(proteinGoalsTitleLbl))
                .addContainerGap(271, Short.MAX_VALUE))
        );
        proteinGoalPnlLayout.setVerticalGroup(
            proteinGoalPnlLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(proteinGoalPnlLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(proteinGoalsTitleLbl)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(caloriesValueLbl5)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(targetProteinLbl)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        fatGoalPnl.setPreferredSize(new java.awt.Dimension(350, 75));

        fatGoalTitleLbl.setBackground(new java.awt.Color(241, 245, 249));
        fatGoalTitleLbl.setFont(new java.awt.Font("SansSerif", 1, 12)); // NOI18N
        fatGoalTitleLbl.setText("Fat");

        fatGoalValueLbl.setFont(new java.awt.Font("SansSerif", 1, 20)); // NOI18N
        fatGoalValueLbl.setText("80 g");

        targetFatLbl.setFont(new java.awt.Font("SansSerif", 0, 13)); // NOI18N
        targetFatLbl.setText("Daily target");

        javax.swing.GroupLayout fatGoalPnlLayout = new javax.swing.GroupLayout(fatGoalPnl);
        fatGoalPnl.setLayout(fatGoalPnlLayout);
        fatGoalPnlLayout.setHorizontalGroup(
            fatGoalPnlLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(fatGoalPnlLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(fatGoalPnlLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(fatGoalTitleLbl)
                    .addComponent(fatGoalValueLbl)
                    .addComponent(targetFatLbl))
                .addGap(0, 271, Short.MAX_VALUE))
        );
        fatGoalPnlLayout.setVerticalGroup(
            fatGoalPnlLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(fatGoalPnlLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(fatGoalTitleLbl)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(fatGoalValueLbl)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(targetFatLbl)
                .addContainerGap())
        );

        javax.swing.GroupLayout goalsTabPnlLayout = new javax.swing.GroupLayout(goalsTabPnl);
        goalsTabPnl.setLayout(goalsTabPnlLayout);
        goalsTabPnlLayout.setHorizontalGroup(
            goalsTabPnlLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(goalsTabPnlLayout.createSequentialGroup()
                .addGroup(goalsTabPnlLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(carbGoalPnl, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(caloriesGoalPnl, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(30, 30, 30)
                .addGroup(goalsTabPnlLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(fatGoalPnl, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(proteinGoalPnl, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(215, Short.MAX_VALUE))
            .addGroup(goalsTabPnlLayout.createSequentialGroup()
                .addGroup(goalsTabPnlLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(goalsHeadingLbl)
                    .addComponent(goalsDescLbl, javax.swing.GroupLayout.PREFERRED_SIZE, 345, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(0, 0, Short.MAX_VALUE))
            .addComponent(editGoalsPnl, javax.swing.GroupLayout.DEFAULT_SIZE, 945, Short.MAX_VALUE)
        );
        goalsTabPnlLayout.setVerticalGroup(
            goalsTabPnlLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(goalsTabPnlLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(goalsHeadingLbl)
                .addGap(5, 5, 5)
                .addComponent(goalsDescLbl)
                .addGap(15, 15, 15)
                .addGroup(goalsTabPnlLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(caloriesGoalPnl, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(proteinGoalPnl, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(10, 10, 10)
                .addGroup(goalsTabPnlLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(carbGoalPnl, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(fatGoalPnl, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 22, Short.MAX_VALUE)
                .addComponent(editGoalsPnl, javax.swing.GroupLayout.PREFERRED_SIZE, 143, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );

        mealsTabPn.addTab("Goals", goalsTabPnl);

        javax.swing.GroupLayout mealsPnlLayout = new javax.swing.GroupLayout(mealsPnl);
        mealsPnl.setLayout(mealsPnlLayout);
        mealsPnlLayout.setHorizontalGroup(
            mealsPnlLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(mealsPnlLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(mealsTabPn, javax.swing.GroupLayout.DEFAULT_SIZE, 945, Short.MAX_VALUE)
                .addGap(37, 37, 37))
        );
        mealsPnlLayout.setVerticalGroup(
            mealsPnlLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(mealsPnlLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(mealsTabPn, javax.swing.GroupLayout.PREFERRED_SIZE, 433, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(63, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(headerPnl, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(nutritionPnl, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(0, 0, Short.MAX_VALUE))
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(mealsPnl, javax.swing.GroupLayout.PREFERRED_SIZE, 988, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(headerPnl, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(nutritionPnl, javax.swing.GroupLayout.PREFERRED_SIZE, 115, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(mealsPnl, javax.swing.GroupLayout.PREFERRED_SIZE, 502, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );
    }// </editor-fold>//GEN-END:initComponents

    private void addMealBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_addMealBtnActionPerformed
        AddMealGUI addMealWindow = new AddMealGUI(
                diaryManager,
                this::refreshMealsTable
        );
        addMealWindow.setLocationRelativeTo(this);
        addMealWindow.setVisible(true);        
    }//GEN-LAST:event_addMealBtnActionPerformed

    private void caloriesGoalTxtActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_caloriesGoalTxtActionPerformed
        proteinGoalTxt.requestFocusInWindow();
    }//GEN-LAST:event_caloriesGoalTxtActionPerformed

    private void carbsGoalTxtActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_carbsGoalTxtActionPerformed
        fatGoalTxt.requestFocusInWindow();
    }//GEN-LAST:event_carbsGoalTxtActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton addMealBtn;
    private javax.swing.JPanel caloriesCardPnl;
    private javax.swing.JLabel caloriesGoalLbl;
    private javax.swing.JPanel caloriesGoalPnl;
    private javax.swing.JTextField caloriesGoalTxt;
    private javax.swing.JLabel caloriesGoalsTitleLbl;
    private javax.swing.JProgressBar caloriesProgressBar;
    private javax.swing.JLabel caloriesTitleLbl;
    private javax.swing.JLabel caloriesValueLbl;
    private javax.swing.JLabel caloriesValueLbl3;
    private javax.swing.JLabel caloriesValueLbl5;
    private javax.swing.JPanel carbGoalPnl;
    private javax.swing.JLabel carbGoalTitleLbl;
    private javax.swing.JLabel carbValueLbl;
    private javax.swing.JPanel carbsCardPnl;
    private javax.swing.JLabel carbsGoalLbl;
    private javax.swing.JTextField carbsGoalTxt;
    private javax.swing.JProgressBar carbsProgressBar;
    private javax.swing.JLabel carbsTitleLbl;
    private javax.swing.JLabel carbsValueLbl;
    private javax.swing.JLabel dailyDiaryDescLbl;
    private javax.swing.JLabel dailyDiaryTitleLbl;
    private javax.swing.JPanel editGoalsPnl;
    private javax.swing.JLabel editTitleLbl;
    private javax.swing.JPanel fatCardPnl;
    private javax.swing.JLabel fatGoalLbl;
    private javax.swing.JPanel fatGoalPnl;
    private javax.swing.JLabel fatGoalTitleLbl;
    private javax.swing.JTextField fatGoalTxt;
    private javax.swing.JLabel fatGoalValueLbl;
    private javax.swing.JProgressBar fatProgressBar;
    private javax.swing.JLabel fatTitleLbl;
    private javax.swing.JLabel fatValueLbl;
    private javax.swing.JLabel goalsDescLbl;
    private javax.swing.JLabel goalsHeadingLbl;
    private javax.swing.JPanel goalsTabPnl;
    private javax.swing.JPanel headerPnl;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel mealHeadingLbl;
    private javax.swing.JPanel mealsPnl;
    private javax.swing.JScrollPane mealsScrollPnl;
    private javax.swing.JTable mealsTab;
    private javax.swing.JTabbedPane mealsTabPn;
    private javax.swing.JPanel mealsTabPnl;
    private javax.swing.JLabel nutritionDescriptionLbl;
    private javax.swing.JLabel nutritionHeadingLbl;
    private javax.swing.JPanel nutritionPnl;
    private javax.swing.JPanel nutritionTabPnl;
    private javax.swing.JTable nutritionTable;
    private javax.swing.JPanel proteinCardPnl;
    private javax.swing.JLabel proteinGoalLbl;
    private javax.swing.JPanel proteinGoalPnl;
    private javax.swing.JTextField proteinGoalTxt;
    private javax.swing.JLabel proteinGoalsTitleLbl;
    private javax.swing.JProgressBar proteinProgressBar;
    private javax.swing.JLabel proteinTitleLbl;
    private javax.swing.JLabel proteinValueLbl;
    private javax.swing.JButton saveGoalsBtn;
    private javax.swing.JLabel targetCalLbl;
    private javax.swing.JLabel targetCarbLbl;
    private javax.swing.JLabel targetFatLbl;
    private javax.swing.JLabel targetProteinLbl;
    // End of variables declaration//GEN-END:variables
}
