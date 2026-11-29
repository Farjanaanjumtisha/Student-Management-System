package com.studentmanagement;

import com.studentmanagement.database.DataStore;
import com.studentmanagement.service.ResultService;
import com.studentmanagement.service.StudentService;
import com.studentmanagement.ui.LoginFrame;

import javax.swing.SwingUtilities;

public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                DataStore dataStore = new DataStore();
                dataStore.loadData();

                StudentService studentService = new StudentService(dataStore);
                ResultService resultService = new ResultService(dataStore);

                LoginFrame login = new LoginFrame(dataStore, studentService, resultService);
                login.setVisible(true);
            }
        });
    }
}
