package Main;

import javax.swing.*;

import Main.Pages.MainPage;
import Main.Pages.ManmadePage;
import Main.Pages.NaturalLandmarkPage;
import Main.Pages.PeoplePage;
import Main.Pages.ResourcePage;
import Main.Pages.SpeciesPage;
import Main.Database.DatabaseConnectionHandler;
import Main.Pages.AbilityPage;
import Main.Pages.AbilityParser;
import Main.Pages.CityPage;
import Main.Pages.CountriesPage;
import Main.Pages.EventPage;

import java.awt.*;

public class MainFrame extends JFrame {
    private DatabaseConnectionHandler db;

    private final CardLayout cardLayout;
    private final JPanel mainPanel;

    public MainFrame() {
        try {
            db = new DatabaseConnectionHandler();
            db.test();
        } catch (Exception e) {
            e.printStackTrace();
        }

        setTitle("Fantasy World Database");
        setSize(1200, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);
        add(mainPanel);
        
        createPages();
        showMainPage();
        showStartPage();
      
    }

    private void createPages() {

        StartPagePanel startPagePanel = new StartPagePanel(mainPanel, cardLayout);
        mainPanel.add(startPagePanel, "START");
        // Create and add pages to the CardLayout
        mainPanel.add(new MainPage(mainPanel, cardLayout), "MAIN"); 
        mainPanel.add(new CountriesPage(mainPanel, cardLayout, db), "COUNTRIES");
        mainPanel.add(new PeoplePage(mainPanel, cardLayout, db), "PEOPLE");
        mainPanel.add(new EventPage(mainPanel, cardLayout, db), "EVENTS");
        mainPanel.add(new ResourcePage(mainPanel, cardLayout, db), "RESOURCES");
        mainPanel.add(new AbilityPage(mainPanel, cardLayout, db), "ABILITIES");
        mainPanel.add(new CityPage(mainPanel, cardLayout, db), "CITIES");
        mainPanel.add(new ManmadePage(mainPanel, cardLayout, db), "MANMADE");
        mainPanel.add(new NaturalLandmarkPage(mainPanel, cardLayout, db), "NATURAL");
        mainPanel.add(new SpeciesPage(mainPanel, cardLayout, db), "SPECIES");
        mainPanel.add(new AbilityParser(mainPanel, cardLayout, db), "ABILITYPARSER");

    }

     private void showStartPage() {
        cardLayout.show(mainPanel, "START");
    }

    private void showMainPage() {
        cardLayout.show(mainPanel, "MAIN");
    }   

    private class StartPagePanel extends JPanel {
        public StartPagePanel(JPanel mainPanel, CardLayout cardLayout) {
            setLayout(new GridBagLayout());
            setBackground(Color.WHITE);

            JButton startButton = new JButton("Welcome to a world of endless imagination");
            startButton.setFont(new Font("Arial", Font.PLAIN, 16));
            startButton.addActionListener(e -> {
                cardLayout.show(mainPanel, "MAIN");
            });
            
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.gridwidth = GridBagConstraints.REMAINDER;
            gbc.insets = new Insets(10, 10, 10, 10);
            add(startButton, gbc);
        }
    }
    
}
