package com.studentmanagement;

import com.studentmanagement.database.DataStore;
import com.studentmanagement.service.ResultService;
import com.studentmanagement.service.StudentService;
import com.studentmanagement.ui.LoginFrame;

import javax.swing.SwingUtilities;

/**
 * Application entry point.
 * Just creates the storage, services, and opens the login window.
 */
public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            DataStore dataStore = new DataStore();
            dataStore.loadData();                       // load saved records from files

            StudentService studentService = new StudentService(dataStore);
            ResultService resultService   = new ResultService(dataStore);

            new LoginFrame(dataStore, studentService, resultService).setVisible(true);
        });
    }
}
