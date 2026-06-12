package Main.Pages;

import javax.swing.*;

import Main.Database.DatabaseConnectionHandler;

import java.awt.CardLayout;
import java.time.LocalDate;
import java.util.*;

public class PeoplePage extends BaseEntityPage {
    private DatabaseConnectionHandler db;
    
    // Checkboxes for column selection
    private JCheckBox nameCheckBox;
    private JCheckBox speciesCheckBox;
    private JCheckBox occupationCheckBox;
    private JCheckBox birthdayCheckBox;
    
    // Add new person fields
    private JTextField nameField;
    private JTextField speciesField;
    private JTextField occupationField;
    private JTextField birthdayField;
    
    public PeoplePage(JPanel mainPanel, CardLayout cardLayout, DatabaseConnectionHandler db) {
        super(mainPanel, cardLayout);
        this.db = db;
    }
    
    @Override
    protected void initializeSpecificComponents() {
        // Initialize checkboxes
        nameCheckBox = new JCheckBox("Name");
        speciesCheckBox = new JCheckBox("Species");
        occupationCheckBox = new JCheckBox("Occupation");
        birthdayCheckBox = new JCheckBox("Birthday");
        
        // Initialize text fields for adding new person
        nameField = createLimitedTextField(50);
        speciesField = createLimitedTextField(50);
        occupationField = createLimitedTextField(50);
        birthdayField = createLimitedTextField(50);
    }
    
    @Override
    protected List<JCheckBox> getColumnCheckboxes() {
        return Arrays.asList(nameCheckBox, speciesCheckBox, occupationCheckBox, birthdayCheckBox);
    }
    
    @Override
    protected List<JTextField> getEntityFields() {
        return Arrays.asList(nameField, speciesField, occupationField, birthdayField);
    }
    
    @Override
    protected String[] getEntityFieldLabels() {
        return new String[]{"Name", "Species", "Occupation", "Birthday"};
    }
    
    @Override
    protected String getEntityName() {
        return "Person";
    }
    
    @Override
    protected String getPageTitle() {
        return "People";
    }
    
    @Override
    protected String getPageDescription() {
        return "Good, bad, or somewhere in between, a person must have a species and a birthday and they may<br>" +
               "have been involved in a historical event, or have invented a wonderful skill.";
    }
    
    @Override
    protected String getMainCardName() {
        return "MAIN";
    }
    
    @Override
    protected String[][] getSampleData() {
        List<String> keys = Arrays.asList("NAME", "SPECIES_NAME", "OCCUPATION", "DOB");
        List<Map<String, String>> people = db.getPeople(keys);

        String[][] result = new String[people.size()][keys.size()];

        for (int i = 0; i < people.size(); i++) {
            Map<String, String> map = people.get(i);
            for (int j = 0; j < keys.size(); j++) {
                result[i][j] = map.getOrDefault(keys.get(j), "");
            }
        }

        return result;
    }
    
    @Override
    protected void addSampleDataToTable(List<String> columns) {
        String[][] sampleData = getSampleData();
        
        for (String[] person : sampleData) {
            Object[] row = new Object[columns.size()];
            int colIndex = 0;
            
            if (nameCheckBox.isSelected()) row[colIndex++] = person[0];
            if (speciesCheckBox.isSelected()) row[colIndex++] = person[1];
            if (occupationCheckBox.isSelected()) row[colIndex++] = person[2];
            if (birthdayCheckBox.isSelected()) row[colIndex++] = person[3];
            row[colIndex] = "X"; // Action column
            
            mainTableModel.addRow(row);
        }
    }
    
    @Override
    protected Map<String, String[]> getRelationshipTypes() {
        Map<String, String[]> relationships = new HashMap<>();
        relationships.put("Events", new String[]{"Person", "Event", "Action"});
        relationships.put("Ability", new String[]{"Person", "Ability", "Action"});
        return relationships;
    }
    
    @Override
    protected void loadSampleRelationshipData() {
        if (selectedEntity == null) return;

        List<Map<String, String>> events = db.getPersonEvents(selectedEntity, Arrays.asList("person_name", "event_name"));
        for (Map<String, String> row : events) {
            relationshipModels.get("Events").addRow(new Object[]{selectedEntity, row.get("event_name"), "X"});
        }
        
        List<Map<String, String>> abilities = db.getPersonAbility(selectedEntity, Arrays.asList("person_name", "ability_name"));
        for (Map<String, String> row : abilities) {
            relationshipModels.get("Ability").addRow(new Object[]{selectedEntity, row.get("ability_name"), "X"});
        }
    }
    
    @Override
    protected boolean validateEntityFields() {
        String name = nameField.getText().trim();
        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(this, 
                "Please enter a person name.", 
                "Input Required", 
                JOptionPane.WARNING_MESSAGE);
            return false;
        }
        return true;
    }
    
    @Override
    protected void clearEntityFields() {
        nameField.setText("");
        speciesField.setText("");
        occupationField.setText("");
        birthdayField.setText("");
    }
    
    @Override
    protected void addEntityToDatabase() {
        db.addPerson(nameField.getText(), occupationField.getText(), LocalDate.parse(birthdayField.getText()), speciesField.getText());
    }

    @Override
    protected void deleteEntityFromDatabase() {
        db.deletePerson(selectedEntity);
    }

    @Override
    protected void addRelationshipToDatabase(String relationshipName, String value) {
        switch (relationshipName) {
            case "Events":
                db.addEventPeople(selectedEntity, value);
                break;
            default:
                break;
        }
    }

    @Override
    protected void deleteRelationshipFromDatabase(String relationshipName, String value) {
        switch (relationshipName) {
            case "Events":
                db.deleteEventPeople(selectedEntity, value);
                break;
            default:
                break;
        }
    }
}