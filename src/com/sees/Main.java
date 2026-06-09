package com.sees;

import com.sees.data.CSVStore;
import com.sees.ui.LoginFrame;
import javax.swing.SwingUtilities;

public class Main {
    public static CSVStore.User currentUser = null;

    public static void main(String[] args) {
        CSVStore.init();
        SwingUtilities.invokeLater(() -> {
            new LoginFrame().setVisible(true);
        });
    }
}
