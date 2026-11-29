package com.studentmanagement;

import com.studentmanagement.database.DatabaseInitializer;
import com.studentmanagement.database.DatabaseManager;
import com.studentmanagement.service.AuthService;
import com.studentmanagement.service.ResultService;
import com.studentmanagement.service.StudentService;
import com.studentmanagement.ui.LoginFrame;
import com.studentmanagement.util.UIHelper;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

/**
 * Application entry point for the Student Management System.
 */
public class Main {

    public static void main(String[] args) {
        UIHelper.initLookAndFeel();

        SwingUtilities.invokeLater(() -> {
            try {
                DatabaseManager dbManager = new DatabaseManager();
                DatabaseInitializer initializer = new DatabaseInitializer(dbManager);
                initializer.initialize();

                StudentService studentService = new StudentService(dbManager);
                ResultService resultService = new ResultService(dbManager);
                AuthService authService = new AuthService(dbManager);

                LoginFrame loginFrame = new LoginFrame(authService, studentService, resultService);
                loginFrame.setVisible(true);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(
                        null,
                        "Failed to start Student Management System:\n" + ex.getMessage(),
                        "Startup Error",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        });
    }
}
