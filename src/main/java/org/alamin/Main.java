package org.alamin;

import org.alamin.ui.LoginUI;
import org.alamin.util.DBInitializer;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        // Initialize database (create tables + default admin)
        DBInitializer.init();

        // Launch UI on the Event Dispatch Thread
        SwingUtilities.invokeLater(LoginUI::new);
    }
}