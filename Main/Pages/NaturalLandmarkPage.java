package Main.Pages;

import javax.swing.*;

import Main.Database.DatabaseConnectionHandler;

import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.util.*;

public class NaturalLandmarkPage extends BaseEntityPage {
    private DatabaseConnectionHandler db;
    
    // Checkboxes for column selection
    private JCheckBox nameCheckBox;
    private JCheckBox locationCheckBox;
    private JCheckBox countryCheckBox;
    private JCheckBox dateDiscoveredCheckBox;
    
    // Add new landmark fields
    private JTextField nameField;
    private JTextField locationField;
    private JTextField countryField;
    private JTextField dateDiscoveredField;
    private SimpleDateFormat dateDiscoveredFormat = new SimpleDateFormat("yyyy-MM-dd");
    
    public NaturalLandmarkPage(JPanel mainPanel, CardLayout cardLayout, DatabaseConnectionHandler db) {
        super(mainPanel, cardLayout);
        this.db = db;
    }
    
    @Override
    protected void initializeSpecificComponents() {
        // Initialize checkboxes
        nameCheckBox = new JCheckBox("Name");
        locationCheckBox = new JCheckBox("Location");
        countryCheckBox = new JCheckBox("Country");
        dateDiscoveredCheckBox = new JCheckBox("Date Discovered");
        
        // Initialize text fields for adding new landmark
        nameField = createLimitedTextField(50);
        locationField = createLimitedTextField(50);
        countryField = createLimitedTextField(50);
        dateDiscoveredField = createLimitedTextField(10); // For YYYY-MM-DD format
    }
    
    @Override
    protected List<JCheckBox> getColumnCheckboxes() {
        return Arrays.asList(nameCheckBox, locationCheckBox, countryCheckBox, dateDiscoveredCheckBox);
    }
    
    @Override
    protected List<JTextField> getEntityFields() {
        return Arrays.asList(nameField, locationField, countryField, dateDiscoveredField);
    }
    
    @Override
    protected String[] getEntityFieldLabels() {
        return new String[]{"Name", "Location", "Country", "Date Discovered"};
    }
    
    @Override
    protected String getEntityName() {
        return "Natural Landmark";
    }
    
    @Override
    protected String getPageTitle() {
        return "Natural Landmark";
    }
    
    @Override
    protected String getPageDescription() {
        return "Human-made structures that have left their mark on the world, and on maps. <br>" +
               "It must reside in a location and country, and was discovered on a given date";
    }
    
    @Override
    protected String getMainCardName() {
        return "MAIN";
    }
    
    @Override
    protected String[][] getSampleData() {
        List<String> keys = Arrays.asList("NAME", "LOCATION", "COUNTRY", "DISCOVERDATE");
        List<Map<String, String>> naturalMarkers = db.getNaturalMarker(Arrays.asList("MARKER_NAME", "DISCOVERDATE"));
        List<Map<String, String>> geographicMarkers = db.getGeographicMarker(Arrays.asList("NAME", "LOCATION_NAME"));
        List<Map<String, String>> countries = db.getCountries(Arrays.asList("NAME", "LOCATION"));
        
        Map<String, String> markerToLocation = new HashMap<>();
        for (Map<String, String> geo : geographicMarkers) {
            markerToLocation.put(geo.get("NAME"), geo.get("LOCATION_NAME"));
        }
        
        Map<String, String> locationToCountry = new HashMap<>();
        for (Map<String, String> country : countries) {
            locationToCountry.put(country.get("LOCATION"), country.get("NAME"));
        }
        
        List<Map<String, String>> joinedRows = new ArrayList<>();
        for (Map<String, String> natural : naturalMarkers) {
            String name = natural.get("MARKER_NAME");
            String discoverDate = natural.get("DISCOVERDATE");

            String location = markerToLocation.getOrDefault(name, "");
            String country = locationToCountry.getOrDefault(location, "");

            Map<String, String> combined = new HashMap<>();
            combined.put("NAME", name);
            combined.put("LOCATION", location);
            combined.put("COUNTRY", country);
            combined.put("DISCOVERDATE", discoverDate);

            joinedRows.add(combined);
        }
        
        String[][] result = new String[joinedRows.size()][keys.size()];
        for (int i = 0; i < joinedRows.size(); i++) {
            Map<String, String> row = joinedRows.get(i);
            for (int j = 0; j < keys.size(); j++) {
                result[i][j] = row.getOrDefault(keys.get(j), "");
            }
        }

        return result;
    }
    
    @Override
    protected void addSampleDataToTable(List<String> columns) {
        String[][] sampleData = getSampleData();
        
        for (String[] landmark : sampleData) {
            Object[] row = new Object[columns.size()];
            int colIndex = 0;
            
            if (nameCheckBox.isSelected()) row[colIndex++] = landmark[0];
            if (locationCheckBox.isSelected()) row[colIndex++] = landmark[1];
            if (countryCheckBox.isSelected()) row[colIndex++] = landmark[2];
            if (dateDiscoveredCheckBox.isSelected()) row[colIndex++] = landmark[3];
            row[colIndex] = "X"; // Action column
            
            mainTableModel.addRow(row);
        }
    }
    
    @Override
    protected Map<String, String[]> getRelationshipTypes() {
        // Man-made landmarks do not have relationships, or you can add some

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
                "Please enter a landmark name.", 
                "Input Required", 
                JOptionPane.WARNING_MESSAGE);
            return false;
        }
        
        // Optionally validate date format
        String dateText = dateDiscoveredField.getText().trim();
        if (!dateText.isEmpty()) {
            try {
                dateDiscoveredFormat.parse(dateText);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, 
                    "Please enter date in YYYY-MM-DD format.", 
                    "Invalid Date Format", 
                    JOptionPane.WARNING_MESSAGE);
                return false;
            }
        }
        
        return true;
    }
    
    @Override
    protected void clearEntityFields() {
        nameField.setText("");
        locationField.setText("");
        countryField.setText("");
        dateDiscoveredField.setText("");
    }
    
    @Override
    protected void addEntityToDatabase() {
        db.addNaturalMarker(nameField.getText(), locationField.getText(), countryField.getText(), LocalDate.parse(dateDiscoveredField.getText()));
    }
    
    @Override
    protected void deleteEntityFromDatabase() {
        db.deleteNaturalMarker(selectedEntity);
    }

    @Override
    protected void addRelationshipToDatabase(String relationshipName, String value) {
        
    }

    @Override
    protected void deleteRelationshipFromDatabase(String relationshipName, String value) {
        
    }

    @Override
    protected JPanel createAddEntityPanel() {
        JPanel addPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        addPanel.setBorder(BorderFactory.createTitledBorder("Add New " + getEntityName()));
        
        // Add all entity fields
        List<JTextField> fields = getEntityFields();
        String[] fieldLabels = getEntityFieldLabels();
        
        for (int i = 0; i < fields.size() && i < fieldLabels.length; i++) {
            addPanel.add(new JLabel(fieldLabels[i] + ":"));
            addPanel.add(fields.get(i));
        }
        
        JButton addButton = new JButton("ADD " + getEntityName().toUpperCase());
        addButton.setBackground(Color.GRAY);
        addButton.setForeground(Color.BLACK);
        addButton.setFont(new Font("Arial", Font.BOLD, 12));
        
        
        addButton.addActionListener(e -> addNewEntity());
        addPanel.add(addButton);
        
        // Give the panel more height to accommodate the taller button
        addPanel.setPreferredSize(new Dimension(addPanel.getPreferredSize().width, 100));
        
        return addPanel;
    }
}