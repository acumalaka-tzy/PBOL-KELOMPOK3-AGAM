package com.cafe;

import com.cafe.view.AppContext;
import com.cafe.view.frame.LoginFrame;
import com.cafe.view.theme.Theme;

import javax.swing.SwingUtilities;

/**
 * Titik masuk utama aplikasi desktop Warkop Agam Medan POS.
 */
public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Theme.setup();
            AppContext appContext = new AppContext();
            new LoginFrame(appContext).setVisible(true);
        });
    }
}
