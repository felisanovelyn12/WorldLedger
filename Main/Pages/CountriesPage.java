package Main.Pages;

import javax.swing.*;

import Main.Database.DatabaseConnectionHandler;

import java.awt.CardLayout;
import java.util.*;

public class CountriesPage extends BaseEntityPage {
    private DatabaseConnectionHandler db;
    
    // Checkboxes for column selection
    private JCheckBox nameCheckBox;
    private JCheckBox capitalCheckBox;
    private JCheckBox capitalLocationCheckBox;
    
    // Add new country fields
    private JTextField nameField;
    private JTextField capitalField;
    private JTextField capitalLocationField;
    
    public CountriesPage(JPanel mainPanel, CardLayout cardLayout, DatabaseConnectionHandler db) {
        super(mainPanel, cardLayout);
        this.db = db;
    }
    
    @Override
    protected void initializeSpecificComponents() {
        // Initialize checkboxes
        nameCheckBox = new JCheckBox("Name");
        capitalCheckBox = new JCheckBox("Capital");
        capitalLocationCheckBox = new JCheckBox("Capital Location");
        
        // Initialize text fields for adding new country
        nameField = createLimitedTextField(50);
        capitalField = createLimitedTextField(50);
        capitalLocationField = createLimitedTextField(50);
    }
    
    @Override
    protected List<JCheckBox> getColumnCheckboxes() {
        List<JCheckBox> checkboxes = new ArrayList<>();
        checkboxes.add(nameCheckBox);
        checkboxes.add(capitalCheckBox);
        checkboxes.add(capitalLocationCheckBox);
        return checkboxes;
    }
    
    @Override
    protected List<JTextField> getEntityFields() {
        List<JTextField> fields = new ArrayList<>();
        fields.add(nameField);
        fields.add(capitalField);
        fields.add(capitalLocationField);
        return fields;
    }
    
    @Override
    protected String[] getEntityFieldLabels() {
        return new String[]{"Name", "Capital", "Capital Location"};
    }
    
    @Override
    protected String getEntityName() {
        return "Country";
    }
    
    @Override
    protected String getPageTitle() {
        return "Countries";
    }
    
    @Override
    protected String getPageDescription() {
        return "Country: A kingdom, republic, or empire where historical events occur. This Country is inhabited<br>" +
               "by fantasy races, cities, a capital, resources, and landmarks, both natural and man-made";
    }
    
    @Override
    protected String getMainCardName() {
        return "MAIN";
    }
    
    @Override
    protected String[][] getSampleData() {
        List<String> keys = Arrays.asList("NAME", "CAPITAL", "LOCATION");
        List<Map<String, String>> abilities = db.getCountries(keys);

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
        
        for (String[] country : sampleData) {
            Object[] row = new Object[columns.size()];
            int colIndex = 0;
            
            if (nameCheckBox.isSelected()) row[colIndex++] = country[0];
            if (capitalCheckBox.isSelected()) row[colIndex++] = country[1];
            if (capitalLocationCheckBox.isSelected()) row[colIndex++] = country[2];
            row[colIndex] = "X"; // Action column
            
            mainTableModel.addRow(row);
        }
    }
    
    @Override
    protected Map<String, String[]> getRelationshipTypes() {
        Map<String, String[]> relationships = new HashMap<>();
        relationships.put("Locations", new String[]{"Country", "Location", "Action"});
        relationships.put("Events", new String[]{"Country", "Event", "Action"});
        relationships.put("Species", new String[]{"Country", "Species", "Action"});
        relationships.put("Cities", new String[]{"Country", "City", "Action"});
        relationships.put("Markers", new String[]{"Country", "Marker", "Action"});
        return relationships;
    }
    
    @Override
    protected void loadSampleRelationshipData() {
        if (selectedEntity == null) return;
        
        List<Map<String, String>> locations = db.getCountryLocations(selectedEntity, Arrays.asList("location"));
        for (Map<String, String> row : locations) {
            relationshipModels.get("Locations").addRow(new Object[]{selectedEntity, row.get("location_name"), "X"});
        }

        List<Map<String, String>> events = db.getCountryEvents(selectedEntity, Arrays.asList("event_name"));
        for (Map<String, String> row : events) {
            relationshipModels.get("Events").addRow(new Object[]{selectedEntity, row.get("event_name"), "X"});
        }

        List<Map<String, String>> species = db.getCountrySpecies(selectedEntity, Arrays.asList("species_name"));
        for (Map<String, String> row : species) {
            relationshipModels.get("Species").addRow(new Object[]{selectedEntity, row.get("species_name"), "X"});
        }

        List<Map<String, String>> cities = db.getCountryCities(selectedEntity, Arrays.asList("name"));
        for (Map<String, String> row : cities) {
            relationshipModels.get("Cities").addRow(new Object[]{selectedEntity, row.get("name"), "X"});
        }

        List<Map<String, String>> markers = db.getCountryMarkers(selectedEntity, Arrays.asList("name"));
        for (Map<String, String> row : markers) {
            relationshipModels.get("Markers").addRow(new Object[]{selectedEntity, row.get("name"), "X"});
        }
    }
    
    @Override
    protected boolean validateEntityFields() {
        String name = nameField.getText().trim();
        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(this, 
                "Please enter a country name.", 
                "Input Required", 
                JOptionPane.WARNING_MESSAGE);
            return false;
        }
        return true;
    }
    
    @Override
    protected void clearEntityFields() {
        nameField.setText("");
        capitalField.setText("");
        capitalLocationField.setText("");
    }
    
    @Override
    protected void addEntityToDatabase() {
        db.addCountry(nameField.getText(), capitalField.getText(), capitalLocationField.getText());
    }

    @Override
    protected void deleteEntityFromDatabase() {
        db.deleteCountry(selectedEntity);
    }

    @Override
    protected void addRelationshipToDatabase(String relationshipName, String value) {
        switch (relationshipName) {
            case "Locations":
                db.addCountryLocation(selectedEntity, value);
                break;
            case "Events":
                db.addCountryEvent(selectedEntity, value);
                break;
            case "Species":
                db.addCountrySpecies(selectedEntity, value);
                break;
            default:
                break;
        }
    }

    @Override
    protected void deleteRelationshipFromDatabase(String relationshipName, String value) {
        switch (relationshipName) {
            case "Locations":
                db.deleteCountryLocation(selectedEntity, value);
                break;
            case "Events":
                db.deleteCountryEvent(selectedEntity, value);
                break;
            case "Species":
                db.deleteCountrySpecies(selectedEntity, value);
                break;
            default:
                break;
        }
    }
}