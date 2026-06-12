package Main;

import javax.swing.*;

import Main.Database.DatabaseConnectionHandler;

public class App {
    private DatabaseConnectionHandler dbHandler;

    // public App() {
    //     try {
    //         dbHandler = new DatabaseConnectionHandler();
    //         dbHandler.test();
    //     } catch (Exception e) {
    //         e.printStackTrace();
    //     }
    // }
    
    public static void main(String[] args) {
        // App app = new App();

        SwingUtilities.invokeLater(() -> {
            new MainFrame().setVisible(true);
        });
    }
}
