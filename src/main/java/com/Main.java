package com;

import com.gui.LoginFrame;
import javax.swing.SwingUtilities;



public class Main {
    public static void main(String[] args) {
        
        SwingUtilities.invokeLater(() -> {
            LoginFrame login = new LoginFrame();
            login.setVisible(true);
        });
    }
}