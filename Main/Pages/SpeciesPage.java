package Main.Pages;

import javax.swing.*;

import Main.Database.DatabaseConnectionHandler;

import java.awt.CardLayout;
import java.util.*;

public class SpeciesPage extends BaseEntityPage {
    private DatabaseConnectionHandler db;
    
    // Checkboxes for column selection
    private JCheckBox nameCheckBox;

    
    // Add new species fields
    private JTextField nameField;

    
    public SpeciesPage(JPanel mainPanel, CardLayout cardLayout, DatabaseConnectionHandler db) {
        super(mainPanel, cardLayout);
        this.db = db;
    }
    
    @Override
    protected void initializeSpecificComponents() {
        // Initialize checkboxes
        nameCheckBox = new JCheckBox("Name");

        
        // Initialize text fields for adding new species
        nameField = createLimitedTextField(50);

    }
    
    @Override
    protected List<JCheckBox> getColumnCheckboxes() {
        List<JCheckBox> checkboxes = new ArrayList<>();
        checkboxes.add(nameCheckBox);
        return checkboxes;
    }
    
    @Override
    protected List<JTextField> getEntityFields() {
        List<JTextField> fields = new ArrayList<>();
        fields.add(nameField);
        return fields;
    }
    
    @Override
    protected String[] getEntityFieldLabels() {
        return new String[]{"Name"};
    }
    
    @Override
    protected String getEntityName() {
        return "Species";
    }
    
    @Override
    protected String getPageTitle() {
        return "Species";
    }
    
    @Override
    protected String getPageDescription() {
        return "Think elves, dwarves, and humans. A race has person of interest, skills, homes, occupations they excel at,<br>" +
               "and resources they will tear themselves and others to pieces to obtain.";
    }
    
    @Override
    protected String getMainCardName() {
        return "MAIN";
    }
    
    @Override
    protected String[][] getSampleData() {
        List<String> keys = Arrays.asList("NAME");
        List<Map<String, String>> species = db.getSpecies();

        String[][] result = new String[species.size()][keys.size()];

        for (int i = 0; i < species.size(); i++) {
            Map<String, String> map = species.get(i);
            for (int j = 0; j < keys.size(); j++) {
                result[i][j] = map.getOrDefault(keys.get(j), "");
            }
        }

        return result;
    }
    
    @Override
    protected void addSampleDataToTable(List<String> columns) {
        String[][] sampleData = getSampleData();
        
        for (String[] species : sampleData) {
            Object[] row = new Object[columns.size()];
            int colIndex = 0;
            
            if (nameCheckBox.isSelected()) row[colIndex++] = species[0];

            row[colIndex] = "X"; // Action column
            
            mainTableModel.addRow(row);
        }
    }
    
    @Override
    protected Map<String, String[]> getRelationshipTypes() {
        Map<String, String[]> relationships = new HashMap<>();
        relationships.put("Ability", new String[]{"Species", "Ability", "Action"});
        relationships.put("Resources", new String[]{"Species", "Resources", "Action"});
        relationships.put("People", new String[]{"Species", "Person", "Action"});
        relationships.put("Country", new String[]{"Species", "Country", "Action"});
        relationships.put("Occupation", new String[]{"Species", "Occupation", "Action"});
        return relationships;
    }
    
    // Override this method to specify which relationships should be read-only (no add functionality)
    @Override
    protected Set<String> getReadOnlyRelationships() {
        Set<String> readOnly = new HashSet<>();
        readOnly.add("People"); // Remove add functionality for People relationship
        // You can add more relationships to make read-only here if needed
        // readOnly.add("Events");
        // readOnly.add("Country");
        return readOnly;
    }
    
    @Override
    protected void loadSampleRelationshipData() {
        if (selectedEntity == null) return;

        List<Map<String, String>> abilities = db.getSpeciesAbilities(selectedEntity, Arrays.asList("species_name", "ability_name"));
        for (Map<String, String> row : abilities) {
            relationshipModels.get("Ability").addRow(new Object[]{selectedEntity, row.get("ability_name"), "X"});
        }

        List<Map<String, String>> resources = db.getSpeciesResources(selectedEntity, Arrays.asList("species_name", "resource_name"));
        for (Map<String, String> row : resources) {
            relationshipModels.get("Resources").addRow(new Object[]{selectedEntity, row.get("resource_name"), "X"});
        }

        List<Map<String, String>> people = db.getSpeciesPerson(selectedEntity, Arrays.asList("species_name", "name"));
        for (Map<String, String> row : people) {
            relationshipModels.get("People").addRow(new Object[]{selectedEntity, row.get("name"), "X"});
        }

        List<Map<String, String>> countries = db.getSpeciesCountry(selectedEntity, Arrays.asList("species_name", "country_name"));
        for (Map<String, String> row : countries) {
            relationshipModels.get("Country").addRow(new Object[]{selectedEntity, row.get("country_name"), "X"});
        }

        List<Map<String, String>> occupations = db.getSpeciesOccupations(selectedEntity, Arrays.asList("species_name", "occupation_name"));
        for (Map<String, String> row : occupations) {
            relationshipModels.get("Occupation").addRow(new Object[]{selectedEntity, row.get("occupation_name"), "X"});
        }
    }
    
    @Override
    protected boolean validateEntityFields() {
        String name = nameField.getText().trim();
        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(this, 
                "Please enter a species name.", 
                "Input Required", 
                JOptionPane.WARNING_MESSAGE);
            return false;
        }
        return true;
    }
    
    @Override
    protected void clearEntityFields() {
        nameField.setText("");
    }
    
    @Override
    protected void addEntityToDatabase() {
        db.addSpecies(nameField.getText());
    }

    @Override
    protected void deleteEntityFromDatabase() {
        db.deleteSpecies(selectedEntity);
    }

    @Override
    protected void addRelationshipToDatabase(String relationshipName, String value) {
        switch (relationshipName) {
            case "Ability":
                db.addAbilitySpecies(selectedEntity, value);
                break;
            case "Resources":
                db.addResourceSpecies(selectedEntity, value);
                break;
            case "Country":
                db.addCountrySpecies(selectedEntity, value);
                break;
            case "Occupation":
                db.addOccupationSpecies(selectedEntity, value);
                break;
            default:
                break;
        }
    }

    @Override
    protected void deleteRelationshipFromDatabase(String relationshipName, String value) {
        switch (relationshipName) {
            case "Ability":
                db.deleteAbilitySpecies(selectedEntity, value);
                break;
            case "Resources":
                db.deleteResourceSpecies(selectedEntity, value);
                break;
            case "Country":
                db.deleteCountrySpecies(selectedEntity, value);
                break;
            case "Occupation":
                db.deleteOccupationSpecies(selectedEntity, value);
                break;
            default:
                break;
        }
    }
}