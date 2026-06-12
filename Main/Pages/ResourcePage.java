package Main.Pages;

import javax.swing.*;

import Main.Database.DatabaseConnectionHandler;

import java.awt.CardLayout;
import java.util.*;

public class ResourcePage extends BaseEntityPage {
    private DatabaseConnectionHandler db;
    
    // Checkboxes for column selection
    private JCheckBox nameCheckBox;
    private JCheckBox descriptionCheckBox;
    
    // Add new resource fields
    private JTextField nameField;
    private JTextField descriptionField;
    
    public ResourcePage(JPanel mainPanel, CardLayout cardLayout, DatabaseConnectionHandler db) {
        super(mainPanel, cardLayout);
        this.db = db;
    }
    
    @Override
    protected void initializeSpecificComponents() {
        // Initialize checkboxes
        nameCheckBox = new JCheckBox("Name");
        descriptionCheckBox = new JCheckBox("Description");
        
        // Initialize text fields for adding new resource
        nameField = createLimitedTextField(50);
        descriptionField = createLimitedTextField(100); // Longer description field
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
        return "Resource";
    }
    
    @Override
    protected String getPageTitle() {
        return "Resources";
    }
    
    @Override
    protected String getPageDescription() {
        return "The spice must flow. Each resource is located in a place, enables a skill, has a race desperate to seize it, <br>" +
               "or some combination of the three.";
    }
    
    @Override
    protected String getMainCardName() {
        return "MAIN";
    }
    
    @Override
    protected String[][] getSampleData() {
        List<String> keys = Arrays.asList("NAME", "DESCRIPTION");
        List<Map<String, String>> resources = db.getResources(keys);

        String[][] result = new String[resources.size()][keys.size()];

        for (int i = 0; i < resources.size(); i++) {
            Map<String, String> map = resources.get(i);
            for (int j = 0; j < keys.size(); j++) {
                result[i][j] = map.getOrDefault(keys.get(j), "");
            }
        }

        return result;
    }
    
    @Override
    protected void addSampleDataToTable(List<String> columns) {
        String[][] sampleData = getSampleData();
        
        for (String[] resource : sampleData) {
            Object[] row = new Object[columns.size()];
            int colIndex = 0;
            
            if (nameCheckBox.isSelected()) row[colIndex++] = resource[0];
            if (descriptionCheckBox.isSelected()) row[colIndex++] = resource[1];
            row[colIndex] = "X"; // Action column
            
            mainTableModel.addRow(row);
        }
    }
    
    @Override
    protected Map<String, String[]> getRelationshipTypes() {
        // Resources have relationships with countries, species, and abilities
        Map<String, String[]> relationships = new HashMap<>();
        relationships.put("Countries", new String[]{"Resource", "Country", "Action"});
        relationships.put("Species", new String[]{"Resource", "Species", "Action"});
        relationships.put("Abilities", new String[]{"Resource", "Ability", "Action"});
        return relationships;
    }
    
    @Override
    protected void loadSampleRelationshipData() {
        if (selectedEntity == null) return;

        List<Map<String, String>> countries = db.getResourceCountry(selectedEntity, Arrays.asList("resource_name", "country_name"));
        for (Map<String, String> row : countries) {
            relationshipModels.get("Countries").addRow(new Object[]{selectedEntity, row.get("country_name"), "X"});
        }

        List<Map<String, String>> species = db.getResourceSpecies(selectedEntity, Arrays.asList("resource_name", "species_name"));
        for (Map<String, String> row : species) {
            relationshipModels.get("Species").addRow(new Object[]{selectedEntity, row.get("species_name"), "X"});
        }

        List<Map<String, String>> abilities = db.getResourceAbilities(selectedEntity, Arrays.asList("resource_name", "ability_name"));
        for (Map<String, String> row : abilities) {
            relationshipModels.get("Abilities").addRow(new Object[]{selectedEntity, row.get("ability_name"), "X"});
        }
    }
    
    @Override
    protected boolean validateEntityFields() {
        String name = nameField.getText().trim();
        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(this, 
                "Please enter a resource name.", 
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
        db.addResource(nameField.getText(), descriptionField.getText());
    }

    @Override
    protected void deleteEntityFromDatabase() {
        db.deleteResource(selectedEntity);
    }

    @Override
    protected void addRelationshipToDatabase(String relationshipName, String value) {
        switch (relationshipName) {
            case "Species":
                db.addResourceSpecies(selectedEntity, value);
                break;
            case "Abilities":
                db.addAbilityResource(selectedEntity, value);
                break;
            case "Countries":
                db.addResourceCountry(selectedEntity, value);
                break;
            default:
                break;
        }
    }

    @Override
    protected void deleteRelationshipFromDatabase(String relationshipName, String value) {
        switch (relationshipName) {
            case "Species":
                db.deleteResourceSpecies(selectedEntity, value);
                break;
            case "Abilities":
                db.deleteAbilityResource(selectedEntity, value);
                break;
            default:
                break;
        }
    }
}