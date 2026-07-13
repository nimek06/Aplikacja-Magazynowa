package com.gui;

import com.dao.MagazynDAO;
import javax.swing.*;
import java.awt.*;

public class LoginFrame extends JFrame {
    
    private JTextField loginField;
    private JPasswordField passField;
    private MagazynDAO dao;

    public LoginFrame() {
        super("Logowanie do Systemu");
        this.dao = new MagazynDAO();
        this.setSize(300, 200);
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        this.setLocationRelativeTo(null);
        this.setLayout(new GridLayout(4, 1, 10, 10));

      
        JLabel l1 = new JLabel("Login:", SwingConstants.CENTER);
        loginField = new JTextField();
        JLabel l2 = new JLabel("Hasło:", SwingConstants.CENTER);
        passField = new JPasswordField();
        JButton loginButton = new JButton("ZALOGUJ");

        this.add(l1);
        this.add(loginField);
        this.add(l2);
        this.add(passField);  
        this.add(loginButton);

        
        loginButton.addActionListener(e -> wykonajLogowanie());
       
        this.getRootPane().setDefaultButton(loginButton);
    }

    private void wykonajLogowanie() {
        String login = loginField.getText();
        String pass = new String(passField.getPassword());

         
        com.model.Uzytkownik user = dao.zaloguj(login, pass);

        if (user != null) {
            this.dispose(); 
            SwingUtilities.invokeLater(() -> {
                new MainFrame(user).setVisible(true);
            });
        } else {
            JOptionPane.showMessageDialog(this, "Błędny login lub hasło!", "Błąd", JOptionPane.ERROR_MESSAGE);
        }
    }
}