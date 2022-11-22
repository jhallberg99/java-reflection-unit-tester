/*
 * Classname:
 *
 * Author:
 * Version info:
 *
 * Copyright notice */

import javax.swing.*;

public class TestMain {
    public static void main(String[] args) {
        SwingUtilities.invokeLater( () -> {
            TestGUI gui = new TestGUI();
            gui.show();
        });
    }
}
