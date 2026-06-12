package Main.Pages;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;
import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;

import Main.Database.DatabaseConnectionHandler;

// import javafx.event.ActionEvent;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.*;
import java.util.List;

public class AbilityParser extends JPanel  {
    protected String selectedEntity = null;
    
    private static final Color PRIMARY_COLOR = new Color(66, 139, 202);
    private static final Color SUCCESS_COLOR = new Color(92, 184, 92);
    private static final Color DANGER_COLOR = new Color(217, 83, 79);
    private static final Font TITLE_FONT = new Font("Arial", Font.BOLD, 24);
    private static final Font BUTTON_FONT = new Font("Arial", Font.BOLD, 12);
    private static final Font SMALL_BUTTON_FONT = new Font("Arial", Font.BOLD, 10);
    // private static final String[] mainCols = {"abilityName", "abilityDescription", "personName", "personSpecies"};
    private static final String[] mainCols = {"ABILITYNAME", "ABILITYDESCRIPTION", "PERSONNAME", "PERSONSPECIES"};
    
    private DatabaseConnectionHandler db;

    public AbilityParser(JPanel mainPanel, CardLayout cardLayout, DatabaseConnectionHandler db) {
        JPanel panel = new JPanel(new GridLayout(0, 1));

        JButton backButton = createStyledButton("Back", PRIMARY_COLOR);
        backButton.setPreferredSize(new Dimension(120, 10));
        backButton.addActionListener(e -> cardLayout.show(mainPanel, "MAIN"));

        panel.add(backButton, BorderLayout.NORTH);

        this.db = db;






        add(panel, BorderLayout.CENTER);
        add(getSelectSection());
        add(getMiniTables());
    }
    


    private JPanel getSelectSection() {
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));

        JPanel selectLinesPanel = new JPanel(new GridLayout(0, 1));
        JPanel buttonPanel = new JPanel(new GridLayout(0, 3));
        DefaultTableModel mainTable = getMainTable();

        JLabel whereLabel = new JLabel("SELECT WHERE");
        mainPanel.add(whereLabel);


        JButton addButton = createStyledButton("ADD WHERE", PRIMARY_COLOR);
        addButton.addActionListener(e -> {
            selectLinesPanel.add(getSelectLine());
            selectLinesPanel.revalidate();
            selectLinesPanel.repaint();
        });

        JButton removeButton = createStyledButton("Remove last WHERE", PRIMARY_COLOR);
        removeButton.addActionListener(e -> {
            int count = selectLinesPanel.getComponentCount();

            if(count > 0) {
                selectLinesPanel.remove(count - 1);
                selectLinesPanel.revalidate();
                selectLinesPanel.repaint();
            }
        });

        JButton joinButton = createStyledButton("Run Join", PRIMARY_COLOR);
        joinButton.addActionListener(e -> {
            List<Map<String, String>> whereClauses = new ArrayList();
            for (Component lineComponent: selectLinesPanel.getComponents()) {

                HashMap<String, String> whereClause = new HashMap<>();
                JPanel line = (JPanel)lineComponent;

                // Either "AND" or "OR"
                whereClause.put("CONTROL", ((JComboBox)line.getComponent(0)).getSelectedItem().toString());

                // Either "Ability Name", "Ability Inventor", "Inventor Name", or "Inventor Description"
                whereClause.put("COL", ((JComboBox)line.getComponent(1)).getSelectedItem().toString());


                whereClause.put("VALUE", ((JTextField)line.getComponent(2)).getText());

                whereClauses.add(whereClause);
            }

            List<Map<String,String>> rows = joinData(whereClauses);
            addRows(mainTable, rows, mainCols);
        });

        

        JTable table = new JTable(mainTable);
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setPreferredSize(new Dimension(10, 100));

        mainPanel.add(selectLinesPanel);
        buttonPanel.add(addButton);
        buttonPanel.add(removeButton);
        buttonPanel.add(joinButton);
        mainPanel.add(buttonPanel);
        mainPanel.add(scrollPane);

        return mainPanel;
    }


    private void addRows(DefaultTableModel table, List<Map<String, String>> rows, String[] colNames) {
        table.setRowCount(0);
        for (Map<String, String> row: rows){
            Object[] rowData = new Object[colNames.length];
            
            for (int i = 0; i < colNames.length; i++) {
                rowData[i] = row.get(colNames[i]);
            }
            // {row.get(columns[0]), row.get(columns[1]), row.get(columns[2]), row.get(columns[3])};
            table.addRow(rowData);
        }
    }

    private List<Map<String, String>> joinData(List<Map<String, String>> clauses) {
        List<Map<String, String>> s = db.getAbilityInventorJoin(clauses);
		for (Map<String, String> sp : s) {
			System.out.println(sp);
		}
        return db.getAbilityInventorJoin(clauses);
    }

    private List<Map<String, String>> inventorData(int cutoff) {
        return db.getPersonNumInventions(cutoff);
    }


    private List<Map<String, String>> speciesInventorData() {
        return db.getSpeciesNumInventions();
    }


    private List<Map<String, String>> prolificData() {
        return db.getProlificInventor();
    }

    private JPanel getMiniTables() {
        JPanel mainPanel = new JPanel(new GridLayout(0, 3));
        JPanel personPanel = new JPanel(new GridLayout(0, 2));

        JButton personButton = createStyledButton("Get people with at least this many inventions", PRIMARY_COLOR);
        personButton.setPreferredSize(new Dimension(10, 20));

        SpinnerNumberModel inventionNum = new SpinnerNumberModel(0, 0, 10, 1); // initial, min, max, step
        JSpinner spinner = new JSpinner(inventionNum);

        personPanel.add(personButton);
        personPanel.add(spinner);

        JButton speciesButton = createStyledButton("Get average invention count by species", PRIMARY_COLOR);
        JButton prolificButton = createStyledButton("Get a list of people who helped invent everything", PRIMARY_COLOR);

        speciesButton.setPreferredSize(new Dimension(10, 20));
        prolificButton.setPreferredSize(new Dimension(10, 20));


        mainPanel.add(personPanel);
        mainPanel.add(speciesButton);
        mainPanel.add(prolificButton);




        // String[] personCols = {"person", "numInventions"};
        // String[] speciesCol = {"species", "numInventions"};

        String[] personCols = {"PERSON_NAME", "NUMINVENTIONS"};
        String[] speciesCol = {"SPECIES", "AVERAGEINVENTIONSSPECIES"};

        DefaultTableModel personTable = new DefaultTableModel(personCols, 0);
        DefaultTableModel speciesTable = new DefaultTableModel(speciesCol, 0);
        DefaultTableModel prolificTable = new DefaultTableModel(personCols, 0);

        JTable tablePerson = new JTable(personTable);
        JScrollPane scrollPanePerson = new JScrollPane(tablePerson);
        scrollPanePerson.setPreferredSize(new Dimension(10, 100));


        JTable tableSpecies = new JTable(speciesTable);
        JScrollPane scrollPanelSpecies = new JScrollPane(tableSpecies);
        scrollPanePerson.setPreferredSize(new Dimension(10, 100));


        JTable tableProlific = new JTable(prolificTable);
        JScrollPane scrollPanelProlific = new JScrollPane(tableProlific);
        scrollPanelProlific.setPreferredSize(new Dimension(10, 100));

        scrollPanePerson.setPreferredSize(new Dimension(50, 100));
        scrollPanelSpecies.setPreferredSize(new Dimension(500, 100));
        scrollPanelProlific.setPreferredSize(new Dimension(50, 100));



        personButton.addActionListener(e -> {
            addRows(personTable, inventorData((int) inventionNum.getValue()), personCols);
        });

        speciesButton.addActionListener(e -> {
            addRows(speciesTable, speciesInventorData(), speciesCol);
        });

        prolificButton.addActionListener(e -> {
            addRows(prolificTable, prolificData(), personCols);
        });

    
        mainPanel.add(scrollPanePerson);
        mainPanel.add(scrollPanelSpecies);
        mainPanel.add(scrollPanelProlific);

        return mainPanel;
    }

    private DefaultTableModel getMainTable() {
        // String[] columnNames = {"abilityName", "abilityDescription", "personName", "personSpecies"};
        String[] columnNames = {"ABILITYNAME", "ABILITYDESCRIPTION", "PERSONNAME", "PERSONSPECIES"};
        DefaultTableModel model = new DefaultTableModel(columnNames, 0);
        
        //model.addRow()

        return model;
    }

    private JPanel getSelectLine() {
        JPanel panel = new JPanel(new GridLayout(0, 3));

        String[] andOrChoices = { "AND", "OR" };
        // String[] columnChoices = {"abilityName", "abilityDescription", "personName", "personSpecies"};
        String[] columnChoices = {"ABILITYNAME", "ABILITYDESCRIPTION", "PERSONNAME", "PERSONSPECIES"};
        JTextField textField = new JTextField(); 





        final JComboBox<String> andOrComboBox = new JComboBox<String>(andOrChoices);
        final JComboBox<String> columnComboBox = new JComboBox<String>(columnChoices);

        andOrComboBox.setMaximumSize(andOrComboBox.getPreferredSize());
        andOrComboBox.setAlignmentX(Component.CENTER_ALIGNMENT);




        panel.add(andOrComboBox);
        panel.add(columnComboBox);
        panel.add(textField);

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
}