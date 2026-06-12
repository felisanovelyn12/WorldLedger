package Main.Pages;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.*;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;
import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;


public abstract class BaseEntityPage extends JPanel {
    // Core components
    protected JPanel mainPanel;
    protected CardLayout cardLayout;
    
    // Main entity table
    protected JTable mainTable;
    protected DefaultTableModel mainTableModel;
    
    // Relationship management
    protected Map<String, JTable> relationshipTables = new HashMap<>();
    protected Map<String, DefaultTableModel> relationshipModels = new HashMap<>();
    protected Map<String, JTextField> relationshipFields = new HashMap<>();
    protected Map<String, JButton> relationshipAddButtons = new HashMap<>();
    protected Set<String> readOnlyRelationships = new HashSet<>();
    
    // State management
    protected String selectedEntity = null;
    
    // UI Constants
    private static final Color PRIMARY_COLOR = new Color(66, 139, 202);
    private static final Color SUCCESS_COLOR = new Color(92, 184, 92);
    private static final Color DANGER_COLOR = new Color(217, 83, 79);
    private static final Font TITLE_FONT = new Font("Arial", Font.BOLD, 24);
    private static final Font BUTTON_FONT = new Font("Arial", Font.BOLD, 12);
    private static final Font SMALL_BUTTON_FONT = new Font("Arial", Font.BOLD, 10);
    
    public BaseEntityPage(JPanel mainPanel, CardLayout cardLayout) {
        this.mainPanel = mainPanel;
        this.cardLayout = cardLayout;
        
        initializeUI();
    }
    
    // Custom table model to handle cell updates and propagation
    private class MainTableModel extends DefaultTableModel {
        public MainTableModel() {
            super();
        }
        
        public MainTableModel(Object[][] data, Object[] columnNames) {
            super(data, columnNames);
        }
        
        @Override
        public void setValueAt(Object value, int row, int col) {
            // Get the old value before updating
            Object oldValue = getValueAt(row, col);
            
            // Update the cell
            super.setValueAt(value, row, col);
            
            // If this is the first column (entity name) and it's different, propagate the change
            if (col == 0 && oldValue != null && !oldValue.equals(value)) {
                propagateEntityNameChange(oldValue.toString(), value.toString());
            }
            
            // If the currently selected entity was changed, update the selectedEntity reference
            if (col == 0 && mainTable.getSelectedRow() == row) {
                selectedEntity = value.toString();
            }
        }
    }
    
    // Initialize the complete UI layout
    private void initializeUI() {
        setLayout(new BorderLayout());
        setBackground(Color.WHITE);
        
        initializeComponents();
        layoutComponents();
    }
    
    // Initialize all components
    private void initializeComponents() {
        setupMainTable();
        initializeSpecificComponents();
        setupRelationshipTables();
    }
    
    // Setup the main entity table
    private void setupMainTable() {
        mainTableModel = new DefaultTableModel() {
            @Override
            public void setValueAt(Object value, int row, int col) {
                // Get the old value before updating
                Object oldValue = getValueAt(row, col);
                
                // Update the cell
                super.setValueAt(value, row, col);
                
                if (col == 0 && oldValue != null && !oldValue.equals(value)) {
                    propagateEntityNameChange(oldValue.toString(), value.toString());
                }
                
                if (col == 0 && mainTable.getSelectedRow() == row) {
                    selectedEntity = value.toString();
                }
            }
        };
        
        mainTable = new JTable(mainTableModel);
        mainTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        mainTable.setRowHeight(25);
        mainTable.getTableHeader().setReorderingAllowed(false);
        
        // Add mouse listener for selection and editing
        mainTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 1) {
                    selectEntity();
                } else if (e.getClickCount() == 2) {
                    editCell();
                }
            }
        });
    }
    
    // Setup relationship tables based on entity type
    protected void setupRelationshipTables() {
        Map<String, String[]> relationshipTypes = getRelationshipTypes();
        readOnlyRelationships = getReadOnlyRelationships();
        
        for (Map.Entry<String, String[]> entry : relationshipTypes.entrySet()) {
            String relationshipName = entry.getKey();
            String[] columnNames = entry.getValue();
            
            createRelationshipTable(relationshipName, columnNames);
            
            // Create input field for non-read-only relationships
            if (!readOnlyRelationships.contains(relationshipName)) {
                createRelationshipInput(relationshipName);
            }
        }
    }
    
    // Create a relationship table with delete functionality
    private void createRelationshipTable(String relationshipName, String[] columnNames) {
        DefaultTableModel model = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return col == columnNames.length - 1; // Only Action column is editable
            }
        };
        
        JTable table = new JTable(model);
        table.setRowHeight(25);
        table.getTableHeader().setReorderingAllowed(false);
        
        setupDeleteButtonColumn(table, model);
        
        relationshipModels.put(relationshipName, model);
        relationshipTables.put(relationshipName, table);
    }
    
    // Create input field for adding relationships
    private void createRelationshipInput(String relationshipName) {
        JTextField textField = createLimitedTextField(50);
        relationshipFields.put(relationshipName, textField);
    }
    
    // Setup delete button column for tables
    private void setupDeleteButtonColumn(JTable table, DefaultTableModel model) {
        int actionColumnIndex = table.getColumnCount() - 1;
        
        if (actionColumnIndex >= 0) {
            table.getColumnModel().getColumn(actionColumnIndex)
                .setCellRenderer(new DeleteButtonRenderer());
            table.getColumnModel().getColumn(actionColumnIndex)
                .setCellEditor(new DeleteButtonEditor(model, table));
            
            table.getColumnModel().getColumn(actionColumnIndex).setMaxWidth(60);
            table.getColumnModel().getColumn(actionColumnIndex).setMinWidth(60);
        }
    }
    
    // Create text field with character limit
    protected JTextField createLimitedTextField(int limit) {
        JTextField textField = new JTextField(15);
        textField.setPreferredSize(new Dimension(120, 25));
        
        ((AbstractDocument) textField.getDocument()).setDocumentFilter(new DocumentFilter() {
            @Override
            public void insertString(FilterBypass fb, int offset, String string, AttributeSet attr) 
                    throws BadLocationException {
                if (fb.getDocument().getLength() + string.length() <= limit) {
                    super.insertString(fb, offset, string, attr);
                }
            }
            
            @Override
            public void replace(FilterBypass fb, int offset, int length, String text, AttributeSet attrs) 
                    throws BadLocationException {
                if (fb.getDocument().getLength() - length + text.length() <= limit) {
                    super.replace(fb, offset, length, text, attrs);
                }
            }
        });
        
        return textField;
    }
    
    private void layoutComponents() {
        add(createHeaderPanel(), BorderLayout.NORTH);
        add(createMainContentPanel(), BorderLayout.CENTER);
    }
    
    // Create header panel with title and back button
    protected JPanel createHeaderPanel() {
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        headerPanel.setBackground(Color.WHITE);
        
        // Back button
        JButton backButton = createStyledButton("Back", PRIMARY_COLOR);
        backButton.setPreferredSize(new Dimension(120, 10));
        backButton.addActionListener(e -> cardLayout.show(mainPanel, getMainCardName()));
        
        // Title section
        JPanel titlePanel = new JPanel(new BorderLayout());
        titlePanel.setBackground(Color.WHITE);
        
        JLabel titleLabel = new JLabel(getPageTitle(), JLabel.CENTER);
        titleLabel.setFont(TITLE_FONT);
        
        JLabel descLabel = new JLabel(
            "<html><div style='text-align: center;'>" + getPageDescription() + "</div></html>", 
            JLabel.CENTER
        );
        descLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        descLabel.setForeground(Color.GRAY);
        
        titlePanel.add(titleLabel, BorderLayout.NORTH);
        titlePanel.add(descLabel, BorderLayout.CENTER);
        
        headerPanel.add(backButton, BorderLayout.WEST);
        headerPanel.add(titlePanel, BorderLayout.CENTER);
        
        return headerPanel;
    }
    
    // Create main content panel
    private JPanel createMainContentPanel() {
        JPanel contentPanel = new JPanel(new BorderLayout());
        contentPanel.setBackground(Color.WHITE);
        
        contentPanel.add(createEntityManagementPanel(), BorderLayout.NORTH);
        
        if (!relationshipTables.isEmpty()) {
            contentPanel.add(createRelationshipPanel(), BorderLayout.CENTER);
        }
        
        return contentPanel;
    }
    
    // Create entity management panel with table and controls
    protected JPanel createEntityManagementPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        panel.setBackground(Color.WHITE);
        
        // Column selection and load button
        JPanel controlPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        controlPanel.setBackground(Color.WHITE);
        
        for (JCheckBox checkbox : getColumnCheckboxes()) {
            controlPanel.add(checkbox);
        }
        
        JButton loadButton = createStyledButton("Load Data", PRIMARY_COLOR);
        loadButton.addActionListener(e -> loadMainTable());
        controlPanel.add(loadButton);
        
        panel.add(controlPanel, BorderLayout.NORTH);
        
        // Main table
        JScrollPane scrollPane = new JScrollPane(mainTable);
        scrollPane.setPreferredSize(new Dimension(800, 200));
        scrollPane.setBorder(BorderFactory.createLoweredBevelBorder());
        panel.add(scrollPane, BorderLayout.CENTER);
        
        // Add entity panel
        panel.add(createAddEntityPanel(), BorderLayout.SOUTH);
        
        return panel;
    }
    
    // Create panel for adding new entities
    protected JPanel createAddEntityPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panel.setBorder(BorderFactory.createTitledBorder("Add New " + getEntityName()));
        panel.setBackground(Color.WHITE);
        
        List<JTextField> fields = getEntityFields();
        String[] fieldLabels = getEntityFieldLabels();
        
        for (int i = 0; i < fields.size() && i < fieldLabels.length; i++) {
            JLabel label = new JLabel(fieldLabels[i] + ":");
            label.setFont(new Font("Arial", Font.PLAIN, 12));
            panel.add(label);
            panel.add(fields.get(i));
        }
        
        JButton addButton = createStyledButton("ADD " + getEntityName().toUpperCase(), SUCCESS_COLOR);
        addButton.addActionListener(e -> addNewEntity());
        panel.add(addButton);
        
        return panel;
    }
    
    // Create relationship management panel
    protected JPanel createRelationshipPanel() {
        int relationshipCount = relationshipTables.size();
        int cols = Math.min(3, relationshipCount);
        int rows = (int) Math.ceil((double) relationshipCount / cols);
        
        JPanel panel = new JPanel(new GridLayout(rows, cols, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        panel.setBackground(Color.WHITE);
        
        // Add relationship panels in order
        String[] relationshipOrder = {"Ability", "Occupation", "Addiction", "People", "Country"};
        
        for (String relationshipName : relationshipOrder) {
            if (relationshipTables.containsKey(relationshipName)) {
                panel.add(createRelationshipTablePanel(relationshipName));
            }
        }
        
        // Add remaining relationships
        for (String relationshipName : relationshipTables.keySet()) {
            if (!Arrays.asList(relationshipOrder).contains(relationshipName)) {
                panel.add(createRelationshipTablePanel(relationshipName));
            }
        }
        
        return panel;
    }
    
    // Create individual relationship table panel
    private JPanel createRelationshipTablePanel(String relationshipName) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder(relationshipName));
        panel.setBackground(Color.WHITE);
        
        // Table with scroll pane
        JTable table = relationshipTables.get(relationshipName);
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setPreferredSize(new Dimension(250, 120));
        panel.add(scrollPane, BorderLayout.CENTER);
        
        // Add input panel for non-read-only relationships
        if (!readOnlyRelationships.contains(relationshipName)) {
            panel.add(createRelationshipInputPanel(relationshipName), BorderLayout.SOUTH);
        }
        
        return panel;
    }
    
    // Create input panel for adding relationships
    private JPanel createRelationshipInputPanel(String relationshipName) {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panel.setBackground(Color.WHITE);
        
        JTextField textField = relationshipFields.get(relationshipName);
        if (textField != null) {
            panel.add(new JLabel(relationshipName + ":"));
            panel.add(textField);
            
            JButton addButton = createStyledButton("ADD", Color.BLACK);
            addButton.setForeground(Color.WHITE);
            addButton.setFont(SMALL_BUTTON_FONT);
            addButton.setPreferredSize(new Dimension(80, 25));
            addButton.addActionListener(e -> addRelationship(relationshipName, textField));
            
            relationshipAddButtons.put(relationshipName, addButton);
            panel.add(addButton);
        }
        
        return panel;
    }
    
    private JButton createStyledButton(String text, Color backgroundColor) {
        JButton button = new JButton(text);
        button.setBackground(backgroundColor);
        button.setForeground(Color.WHITE);
        button.setFont(BUTTON_FONT);
        button.setOpaque(true);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        return button;
    }
    
    // Load main table with selected columns
    protected void loadMainTable() {
        mainTableModel.setRowCount(0);
        mainTableModel.setColumnCount(0);
        
        List<String> columns = new ArrayList<>();
        for (JCheckBox checkbox : getColumnCheckboxes()) {
            if (checkbox.isSelected()) {
                columns.add(checkbox.getText());
            }
        }
        columns.add("Action");
        
        for (String column : columns) {
            mainTableModel.addColumn(column);
        }
        
        if (!columns.isEmpty()) {
            addSampleDataToTable(columns);
        }
        
        // Setup delete button column after data is loaded
        if (columns.contains("Action")) {
            SwingUtilities.invokeLater(() -> setupDeleteButtonColumn(mainTable, mainTableModel));
        }
    }
    
    // Select entity from main table
    protected void selectEntity() {
        int selectedRow = mainTable.getSelectedRow();
        if (selectedRow != -1) {
            List<JCheckBox> checkboxes = getColumnCheckboxes();
            for (int i = 0; i < checkboxes.size(); i++) {
                if (checkboxes.get(i).isSelected()) {
                    selectedEntity = (String) mainTableModel.getValueAt(selectedRow, 0);
                    loadRelationshipData();
                    break;
                }
            }
        }
    }
    
    // Load relationship data for selected entity
    protected void loadRelationshipData() {
        if (selectedEntity == null) return;
        
        clearRelationshipTables();
        loadSampleRelationshipData();
    }
    
    // Clear all relationship tables
    protected void clearRelationshipTables() {
        for (DefaultTableModel model : relationshipModels.values()) {
            model.setRowCount(0);
        }
    }
    
    // Enhanced edit cell method with validation
    protected void editCell() {
        int row = mainTable.getSelectedRow();
        int col = mainTable.getSelectedColumn();
        if (row != -1 && col != -1 && col != mainTable.getColumnCount() - 1) {
            // Store the original value for validation
            Object originalValue = mainTableModel.getValueAt(row, col);
            
            // Start editing
            mainTable.editCellAt(row, col);
            
            // Add validation for entity name editing
            if (col == 0) { // If editing the entity name column
                addEntityNameValidation(row, col, originalValue);
            }
        }
    }
    
    // Add validation for entity name editing
    private void addEntityNameValidation(int row, int col, Object originalValue) {
        // Add a focus listener to validate when editing is complete
        Component editor = mainTable.getEditorComponent();
        if (editor instanceof JTextField) {
            JTextField textField = (JTextField) editor;
            
            // Add action listener for Enter key
            textField.addActionListener(e -> {
                String newValue = textField.getText().trim();
                if (validateEntityName(newValue, originalValue.toString())) {
                    // Validation passed, the setValueAt in MainTableModel will handle propagation
                    mainTable.getCellEditor().stopCellEditing();
                } else {
                    // Validation failed, revert to original value
                    textField.setText(originalValue.toString());
                    showWarningMessage("Invalid entity name. Entity names cannot be empty and must be unique.");
                }
            });
        }
    }
    
    // Validate entity name changes
    private boolean validateEntityName(String newName, String originalName) {
        // Check if name is empty
        if (newName == null || newName.trim().isEmpty()) {
            return false;
        }
        
        // Check if name already exists (except for the current row)
        for (int i = 0; i < mainTableModel.getRowCount(); i++) {
            Object existingName = mainTableModel.getValueAt(i, 0);
            if (existingName != null && 
                existingName.toString().equalsIgnoreCase(newName) && 
                !existingName.toString().equals(originalName)) {
                return false;
            }
        }
        
        return true;
    }
    
    // Method to propagate entity name changes to relationship tables
    private void propagateEntityNameChange(String oldName, String newName) {
        // Update all relationship tables
        for (Map.Entry<String, DefaultTableModel> entry : relationshipModels.entrySet()) {
            DefaultTableModel model = entry.getValue();
            
            // Update the first column (Species/Entity column) in each relationship table
            for (int row = 0; row < model.getRowCount(); row++) {
                Object entityValue = model.getValueAt(row, 0);
                if (entityValue != null && entityValue.toString().equals(oldName)) {
                    model.setValueAt(newName, row, 0);
                }
            }
        }
        
        // Update selectedEntity if it matches the old name
        if (selectedEntity != null && selectedEntity.equals(oldName)) {
            selectedEntity = newName;
        }
        
        // Show confirmation message
        showSuccessMessage(oldName + " has been changed to '" + newName );
    }
    
    // Enhanced add new entity method with duplicate checking
    protected void addNewEntity() {
        if (!validateEntityFields()) {
            return;
        }
        
        String entityName = getEntityFields().get(0).getText().trim();
        
        // Check for duplicates in the main table
        for (int i = 0; i < mainTableModel.getRowCount(); i++) {
            Object existingName = mainTableModel.getValueAt(i, 0);
            if (existingName != null && existingName.toString().equalsIgnoreCase(entityName)) {
                showWarningMessage("Entity '" + entityName + "' already exists!");
                return;
            }
        }
        
        addEntityToDatabase();
        
        showSuccessMessage(getEntityName() + " '" + entityName + "' added successfully!");
        clearEntityFields();
        
        if (mainTableModel.getRowCount() > 0) {
            loadMainTable();
        }
    }
    
    // Add relationship to selected entity
    protected void addRelationship(String relationshipType, JTextField textField) {
        if (readOnlyRelationships.contains(relationshipType)) {
            showWarningMessage("Cannot add new " + relationshipType + " - this relationship is read-only.");
            return;
        }
        
        if (selectedEntity == null) {
            showWarningMessage("Please select a " + getEntityName().toLowerCase() + " first by clicking on a row in the main table.");
            return;
        }
        
        String value = textField.getText().trim();
        if (value.isEmpty()) {
            showWarningMessage("Please enter a " + relationshipType.toLowerCase() + ".");
            return;
        }
        
        DefaultTableModel model = relationshipModels.get(relationshipType);
        if (model != null) {
            model.addRow(new Object[]{selectedEntity, value, "X"});
            textField.setText("");
            showSuccessMessage(relationshipType + " '" + value + "' added to " + selectedEntity + " successfully!");
            addRelationshipToDatabase(relationshipType, value);
        }
    }
    
    // Utility methods for messages
    private void showSuccessMessage(String message) {
        JOptionPane.showMessageDialog(this, message, "Success", JOptionPane.INFORMATION_MESSAGE);
    }
    
    private void showWarningMessage(String message) {
        JOptionPane.showMessageDialog(this, message, "Warning", JOptionPane.WARNING_MESSAGE);
    }
    
    // Delete Button Components
    private class DeleteButtonRenderer extends JButton implements TableCellRenderer {
        public DeleteButtonRenderer() {
            setText("×");
            setOpaque(true);
            setBackground(DANGER_COLOR);
            setForeground(Color.WHITE);
            setFont(new Font("Arial", Font.BOLD, 14));
            setBorderPainted(false);
        }
        
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            if (isSelected) {
                setBackground(DANGER_COLOR.darker());
            } else {
                setBackground(DANGER_COLOR);
            }
            return this;
        }
    }
    
    private class DeleteButtonEditor extends DefaultCellEditor {
        private final JButton button;
        private final DefaultTableModel tableModel;
        private final JTable currentTable;
        private boolean isPushed;
        
        public DeleteButtonEditor(DefaultTableModel model, JTable table) {
            super(new JCheckBox());
            this.tableModel = model;
            this.currentTable = table;
            
            button = new JButton("×");
            button.setOpaque(true);
            button.setBackground(DANGER_COLOR);
            button.setForeground(Color.WHITE);
            button.setFont(new Font("Arial", Font.BOLD, 14));
            button.setBorderPainted(false);
            
            button.addActionListener(e -> fireEditingStopped());
        }
        
        @Override
        public Component getTableCellEditorComponent(JTable table, Object value,
                boolean isSelected, int row, int column) {
            isPushed = true;
            return button;
        }
        
        @Override
        public Object getCellEditorValue() {
            if (isPushed) {
                int row = currentTable.getSelectedRow();
                if (row != -1) {
                    int result = JOptionPane.showConfirmDialog(
                        currentTable,
                        "Are you sure you want to delete this item?",
                        "Confirm Delete",
                        JOptionPane.YES_NO_OPTION,
                        JOptionPane.WARNING_MESSAGE
                    );
                    
                    if (result == JOptionPane.YES_OPTION) {
                        tableModel.removeRow(row);
                        deleteEntityFromDatabase();
                        
                        if (currentTable == mainTable) {
                            selectedEntity = null;
                            clearRelationshipTables();
                        }
                    }
                }
            }
            isPushed = false;
            return "×";
        }
        
        @Override
        public boolean stopCellEditing() {
            isPushed = false;
            return super.stopCellEditing();
        }
    }
    
    // Abstract methods to be implemented by subclasses
    protected abstract void initializeSpecificComponents();
    protected abstract List<JCheckBox> getColumnCheckboxes();
    protected abstract List<JTextField> getEntityFields();
    protected abstract String getEntityName();
    protected abstract String getPageTitle();
    protected abstract String getPageDescription();
    protected abstract String getMainCardName();
    protected abstract String[][] getSampleData();
    protected abstract void addSampleDataToTable(List<String> columns);
    protected abstract Map<String, String[]> getRelationshipTypes();
    protected abstract void loadSampleRelationshipData();
    protected abstract boolean validateEntityFields();
    protected abstract void clearEntityFields();
    protected abstract void addEntityToDatabase();
    protected abstract String[] getEntityFieldLabels();
    protected abstract void deleteEntityFromDatabase();
    protected abstract void addRelationshipToDatabase(String relationshipName, String value);
    protected abstract void deleteRelationshipFromDatabase(String relationshipName, String value);
    
    // Specify which relationships should be read-only (no add functionality)
    protected Set<String> getReadOnlyRelationships() {
        Set<String> readOnly = new HashSet<>();
        readOnly.add("People"); // Default read-only relationship
        return readOnly;
    }
}