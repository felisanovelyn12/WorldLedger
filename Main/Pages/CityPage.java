package Main.Pages;

import javax.swing.*;

import Main.Database.DatabaseConnectionHandler;

import java.awt.CardLayout;
import java.util.*;

public class CityPage extends BaseEntityPage {
    private DatabaseConnectionHandler db;
    
    // Checkboxes for column selection
    private JCheckBox nameCheckBox;
    private JCheckBox locationCheckBox;
    private JCheckBox countryCheckBox;
    
    // Add new city fields
    private JTextField nameField;
    private JTextField locationField;
    private JTextField countryField;
    
    public CityPage(JPanel mainPanel, CardLayout cardLayout, DatabaseConnectionHandler db) {
        super(mainPanel, cardLayout);
        this.db = db;
    }
    
    @Override
    protected void initializeSpecificComponents() {
        // Initialize checkboxes
        nameCheckBox = new JCheckBox("Name");
        locationCheckBox = new JCheckBox("Location");
        countryCheckBox = new JCheckBox("Country");
        
        // Initialize text fields for adding new city
        nameField = createLimitedTextField(50);
        locationField = createLimitedTextField(50);
        countryField = createLimitedTextField(50);
    }
    
    @Override
    protected List<JCheckBox> getColumnCheckboxes() {
        return Arrays.asList(nameCheckBox, locationCheckBox, countryCheckBox);
    }
    
    @Override
    protected List<JTextField> getEntityFields() {
        return Arrays.asList(nameField, locationField, countryField);
    }
    
    @Override
    protected String[] getEntityFieldLabels() {
        return new String[]{"Name", "Location", "Country"};
    }
    
    @Override
    protected String getEntityName() {
        return "City";
    }
    
    @Override
    protected String getPageTitle() {
        return "City";
    }
    
    @Override
    protected String getPageDescription() {
        return "The centers of politics, commerce, crime, and a billion other things. <br>" +
               "Each city is in a country and a location.";
    }
    
    @Override
    protected String getMainCardName() {
        return "MAIN";
    }
    
    @Override
    protected String[][] getSampleData() {
        List<String> keys = Arrays.asList("NAME", "COUNTRY_NAME", "LOCATION");
        List<Map<String, String>> abilities = db.getCities(keys);

        String[][] result = new String[abilities.size()][keys.size()];

        for (int i = 0; i < abilities.size(); i++) {
            Map<String, String> map = abilities.get(i);
            for (int j = 0; j < keys.size(); j++) {
                result[i][j] = map.getOrDefault(keys.get(j), "");
            }
        }

        return result;
    }
    
    @Override
    protected void addSampleDataToTable(List<String> columns) {
        String[][] sampleData = getSampleData();
        
        for (String[] city : sampleData) {
            Object[] row = new Object[columns.size()];
            int colIndex = 0;
            
            if (nameCheckBox.isSelected()) row[colIndex++] = city[0];
            if (locationCheckBox.isSelected()) row[colIndex++] = city[1];
            if (countryCheckBox.isSelected()) row[colIndex++] = city[2];
            row[colIndex] = "X"; // Action column
            
            mainTableModel.addRow(row);
        }
    }
    
    @Override
    protected Map<String, String[]> getRelationshipTypes() {
        Map<String, String[]> relationships = new HashMap<>();
        return relationships; 
    }
    
    @Override
    protected void loadSampleRelationshipData() {
        if (selectedEntity == null) return;

    }
    
    @Override
    protected boolean validateEntityFields() {
        String name = nameField.getText().trim();
        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(this, 
                "Please enter a city name.", 
                "Input Required", 
                JOptionPane.WARNING_MESSAGE);
            return false;
        }
        
        return true;
    }
    
    @Override
    protected void clearEntityFields() {
        nameField.setText("");
        locationField.setText("");
        countryField.setText("");
    }
    
    @Override
    protected void addEntityToDatabase() {
        db.addCity(nameField.getText(), locationField.getText(), countryField.getText());
    }

    @Override
    protected void deleteEntityFromDatabase() {
        db.deleteCity(selectedEntity);
    }

    @Override
    protected void addRelationshipToDatabase(String relationshipName, String value) {
        
    }

    @Override
    protected void deleteRelationshipFromDatabase(String relationshipName, String value) {
        
    }
}