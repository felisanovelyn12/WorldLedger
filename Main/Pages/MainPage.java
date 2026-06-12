package Main.Pages;

import javax.swing.*;

import java.awt.*;

public class MainPage extends JPanel {

    public MainPage(JPanel mainPanel, CardLayout cardLayout) {
        super(new GridBagLayout());
        setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        
        JLabel titleLabel = new JLabel("<html>Welcome back! If you're starting off, we recommend<br>building things in order.</html>");
        titleLabel.setHorizontalAlignment(JLabel.CENTER);
        titleLabel.setVerticalAlignment(JLabel.CENTER);
        titleLabel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Color.BLACK, 1),
            BorderFactory.createEmptyBorder(20, 40, 20, 40)
        ));


        titleLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        titleLabel.setHorizontalAlignment(JLabel.CENTER);
        
        JButton backButton = new JButton("Back to Start Page");
        backButton.addActionListener(e -> {
            cardLayout.show(mainPanel, "START");
        });
        
        // Add back button with proper GridBagConstraints
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 3;
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.anchor = GridBagConstraints.NORTH;
        add(backButton, gbc);
        
        // Add title label
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.gridwidth = 3;
        gbc.insets = new Insets(20, 20, 40, 20);
        gbc.anchor = GridBagConstraints.CENTER;
        add(titleLabel, gbc);

        // Button Grid
        String[][] buttonData = {
            {"Countries", "Species", "People"},
            {"Events", "Abilities", "Resources"},
            {"Cities", "Natural\nLandmarks", "Man-made\nLandmarks"},
            {"Ability\nParser","Ability\nParser","Ability\nParser"}
        };
        String[][] pageNames = {
            {"COUNTRIES", "SPECIES", "PEOPLE"},
            {"EVENTS", "ABILITIES", "RESOURCES"},
            {"CITIES", "NATURAL", "MANMADE"},
            {"ABILITYPARSER","ABILITYPARSER","ABILITYPARSER"}
        };

        gbc.gridwidth = 1;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weightx = 1.0;
        gbc.weighty = 1.0;
        gbc.anchor = GridBagConstraints.CENTER;

        
        for (int row = 0; row < 4; row++) {
            for (int col = 0; col < 3; col++) {
                JButton button = new JButton("<html><div style='text-align: center;'>"
                    + buttonData[row][col].replace("\n", "<br>") + "</div></html>");
                button.setPreferredSize(new Dimension(150, 100));
                button.setFont(new Font("Arial", Font.PLAIN, 12));
                final String pageName = pageNames[row][col];
                button.addActionListener(e -> cardLayout.show(mainPanel, pageName));
                gbc.gridx = col;
                gbc.gridy = row + 2; // Start from row 2 since title is at row 1
                gbc.insets = new Insets(10, 10, 10, 10);
                add(button, gbc);
            }
        }
    }
}