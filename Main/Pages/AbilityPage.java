package Main.Pages;

import javax.swing.*;
import javax.swing.plaf.synth.SynthEditorPaneUI;

import Main.Database.DatabaseConnectionHandler;

import java.awt.CardLayout;
import java.util.*;

public class AbilityPage extends BaseEntityPage {
    private DatabaseConnectionHandler db;
    
    // Checkboxes for column selection
    private JCheckBox nameCheckBox;
    private JCheckBox descriptionCheckBox;
    
    // Add new ability fields
    private JTextField nameField;
    private JTextField descriptionField;
    
    public AbilityPage(JPanel mainPanel, CardLayout cardLayout, DatabaseConnectionHandler db) {
        super(mainPanel, cardLayout);
        this.db = db;
    }
    
    @Override
    protected void initializeSpecificComponents() {
        // Initialize checkboxes
        nameCheckBox = new JCheckBox("Name");
        descriptionCheckBox = new JCheckBox("Description");
        
        // Initialize text fields for adding new ability
        nameField = createLimitedTextField(50);
        descriptionField = createLimitedTextField(50);
    }
    
    @Override
    protected List<JCheckBox> getColumnCheckboxes() {
        List<JCheckBox> checkboxes = new ArrayList<>();
        checkboxes.add(nameCheckBox);
        checkboxes.add(descriptionCheckBox);
        return checkboxes;
    }
    
    @Override
    protected List<JTextField> getEntityFields() {
        List<JTextField> fields = new ArrayList<>();
        fields.add(nameField);
        fields.add(descriptionField);
        return fields;
    }
    
    @Override
    protected String[] getEntityFieldLabels() {
        return new String[]{"Name", "Description"};
    }
    
    @Override
    protected String getEntityName() {
        return "Ability";
    }
    
    @Override
    protected String getPageTitle() {
        return "Ability";
    }
    
    @Override
    protected String getPageDescription() {
        return "You'll believe a man can fly. At least, Peter Pan can fly. But each skill may have been invented by a person (Peter Pan in the case of flying), has a race that excels at it,<br>" +
               "and just might require some fairy dust (or other resource).";
    }
    
    @Override
    protected String getMainCardName() {
        return "MAIN";
    }
    
    @Override
    protected String[][] getSampleData() {
        List<String> keys = Arrays.asList("NAME", "DESCRIPTION");
        List<Map<String, String>> abilities = db.getAbilities(keys);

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
        
        for (String[] ability : sampleData) {
            Object[] row = new Object[columns.size()];
            int colIndex = 0;
            
            if (nameCheckBox.isSelected()) row[colIndex++] = ability[0];
            if (descriptionCheckBox.isSelected()) row[colIndex++] = ability[1];
            row[colIndex] = "X"; // Action column
            
            mainTableModel.addRow(row);
        }
    }
    
    @Override
    protected Map<String, String[]> getRelationshipTypes() {
        Map<String, String[]> relationships = new HashMap<>();
        relationships.put("Person", new String[]{"Ability", "Person", "Action"});
        relationships.put("Species", new String[]{"Ability", "Species", "Action"});
        relationships.put("Resource", new String[]{"Ability", "Resource", "Action"});
        return relationships;
    }
    
    @Override
    protected void loadSampleRelationshipData() {
        if (selectedEntity == null) return;

        List<Map<String, String>> people = db.getAbilityPerson(selectedEntity, Arrays.asList("ability_name", "person_name"));
        for (Map<String, String> row : people) {
            relationshipModels.get("Person").addRow(new Object[]{selectedEntity, row.get("person_name"), "X"});
        }

        List<Map<String, String>> species = db.getAbilitySpecies(selectedEntity, Arrays.asList("ability_name", "species_name"));
        for (Map<String, String> row : species) {
            relationshipModels.get("Species").addRow(new Object[]{selectedEntity, row.get("species_name"), "X"});
        }

        List<Map<String, String>> resource = db.getAbilityResources(selectedEntity, Arrays.asList("ability_name", "resource_name"));
        for (Map<String, String> row : resource) {
            relationshipModels.get("Resource").addRow(new Object[]{selectedEntity, row.get("resource_name"), "X"});
        }
    }
    
    @Override
    protected boolean validateEntityFields() {
        String name = nameField.getText().trim();
        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(this, 
                "Please enter an ability name.", 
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
        db.addAbility(nameField.getText(), descriptionField.getText());
    }

    @Override
    protected void deleteEntityFromDatabase() {
        db.deleteAbility(selectedEntity);
    }

    @Override
    protected void addRelationshipToDatabase(String relationshipName, String value) {
        switch (relationshipName) {
            case "Person":
                db.addAbilityPerson(selectedEntity, value);
                break;
            case "Species":
                db.addAbilitySpecies(selectedEntity, value);
                break;
            case "Resource":
                db.addAbilityResource(selectedEntity, value);
                break;
            default:
                break;
        }
    }

    @Override
    protected void deleteRelationshipFromDatabase(String relationshipName, String value) {
        switch (relationshipName) {
            case "Person":
                db.deleteAbilityPerson(selectedEntity, value);
                break;
            case "Species":
                db.deleteAbilitySpecies(selectedEntity, value);
                break;
            case "Resource":
                db.deleteAbilityResource(selectedEntity, value);
                break;
            default:
                break;
        }
    }
}