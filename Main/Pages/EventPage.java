package Main.Pages;

import javax.swing.*;

import Main.Database.DatabaseConnectionHandler;

import java.awt.CardLayout;
import java.util.*;

public class EventPage extends BaseEntityPage {
    private DatabaseConnectionHandler db;
    
    // Checkboxes for column selection
    private JCheckBox nameCheckBox;
    private JCheckBox descriptionCheckBox;
    
    // Add new event fields
    private JTextField nameField;
    private JTextField descriptionField;
    
    public EventPage(JPanel mainPanel, CardLayout cardLayout, DatabaseConnectionHandler db) {
        super(mainPanel, cardLayout);
        this.db = db;
    }
    
    @Override
    protected void initializeSpecificComponents() {
        // Initialize checkboxes
        nameCheckBox = new JCheckBox("Name");
        descriptionCheckBox = new JCheckBox("Description");
        
        // Initialize text fields for adding new event
        nameField = createLimitedTextField(50);
        descriptionField = createLimitedTextField(50);
    }
    
    @Override
    protected List<JCheckBox> getColumnCheckboxes() {
        return Arrays.asList(nameCheckBox, descriptionCheckBox);
    }
    
    @Override
    protected List<JTextField> getEntityFields() {
        return Arrays.asList(nameField, descriptionField);
    }
    
    @Override
    protected String[] getEntityFieldLabels() {
        return new String[]{"Name", "Description"};
    }
    
    @Override
    protected String getEntityName() {
        return "Event";
    }
    
    @Override
    protected String getPageTitle() {
        return "Events";
    }
    
    @Override
    protected String getPageDescription() {
        return "Events important enough to be carved into the historical record.<br>" +
               "An event will involve both persons and countries of interest.";
    }
    
    @Override
    protected String getMainCardName() {
        return "MAIN";
    }
    
    @Override
    protected String[][] getSampleData() {
        List<String> keys = Arrays.asList("NAME", "DESCRIPTION");
        List<Map<String, String>> events = db.getEvents(keys);

        String[][] result = new String[events.size()][keys.size()];

        for (int i = 0; i < events.size(); i++) {
            Map<String, String> map = events.get(i);
            for (int j = 0; j < keys.size(); j++) {
                result[i][j] = map.getOrDefault(keys.get(j), "");
            }
        }

        return result;
    }
    
    @Override
    protected void addSampleDataToTable(List<String> columns) {
        String[][] sampleData = getSampleData();
        
        for (String[] event : sampleData) {
            Object[] row = new Object[columns.size()];
            int colIndex = 0;
            
            if (nameCheckBox.isSelected()) row[colIndex++] = event[0];
            if (descriptionCheckBox.isSelected()) row[colIndex++] = event[1];
            row[colIndex] = "X"; // Action column
            
            mainTableModel.addRow(row);
        }
    }
    
    @Override
    protected Map<String, String[]> getRelationshipTypes() {
        Map<String, String[]> relationships = new HashMap<>();
        relationships.put("Country", new String[]{"Event", "Country", "Action"});
        relationships.put("People", new String[]{"Event", "People", "Action"});
        return relationships;
    }
    
    @Override
    protected void loadSampleRelationshipData() {
        if (selectedEntity == null) return;

        List<Map<String, String>> people = db.getEventPeople(selectedEntity, Arrays.asList("event_name", "person_name"));
        for (Map<String, String> row : people) {
            relationshipModels.get("People").addRow(new Object[]{selectedEntity, row.get("person_name"), "X"});
        }

        List<Map<String, String>> countries = db.getEventCountries(selectedEntity, Arrays.asList("event_name", "country_name"));
        for (Map<String, String> row : countries) {
            relationshipModels.get("Country").addRow(new Object[]{selectedEntity, row.get("country_name"), "X"});
        }
    }
    
    @Override
    protected boolean validateEntityFields() {
        String name = nameField.getText().trim();
        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(this, 
                "Please enter an event name.", 
                "Input Required", 
                JOptionPane.WARNING_MESSAGE);
            return false;
        }
        return true;
    }
    
    @Override
    protected void clearEntityFields() {
        nameField.setText("");
        descriptionField.setText("");
    }
    
    @Override
    protected void addEntityToDatabase() {
        db.addEvent(nameField.getText(), descriptionField.getText());
    }

    @Override
    protected void deleteEntityFromDatabase() {
        db.deleteEvent(selectedEntity);
    }

    @Override
    protected void addRelationshipToDatabase(String relationshipName, String value) {
        switch (relationshipName) {
            case "Country":
                db.addCountryEvent(selectedEntity, value);
                break;
            case "People":
                db.addEventPeople(selectedEntity, value);
                break;
            default:
                break;
        }
    }

    @Override
    protected void deleteRelationshipFromDatabase(String relationshipName, String value) {
        switch (relationshipName) {
            case "Country":
                db.deleteCountryEvent(selectedEntity, value);
                break;
            case "People":
                db.deleteEventPeople(selectedEntity, value);
                break;
            default:
                break;
        }
    }
}