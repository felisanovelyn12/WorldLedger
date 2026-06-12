package Main.Pages;

import javax.swing.*;

import Main.MainFrame;

import java.awt.*;

public class StartPage extends JFrame {
    public StartPage() {
        setTitle("Welcome");
        setSize(400, 300);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new GridBagLayout());
        
       
        
        JButton startButton = new JButton("Welcome to a world of endless imagination ");
        startButton.setFont(new Font("Arial", Font.PLAIN, 16));
        startButton.addActionListener(e -> {
            new MainFrame().setVisible(true);
            this.dispose();
        });
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridwidth = GridBagConstraints.REMAINDER;
        gbc.insets = new Insets(10, 10, 10, 10);
        add(startButton, gbc);
    }
    

}
