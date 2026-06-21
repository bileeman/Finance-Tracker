package com.finance;

import javax.swing.SwingUtilities;

import com.finance.ui.MainFrame;
import com.finance.LoginFrame;


public class TransactionApp {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new LoginFrame();

        });
    }
}
