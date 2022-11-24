/*
 * Classname:
 * Description:
 *
 * Author:
 * Version info:
 */

import javax.swing.*;

public class MyUnitTesterMain {
    public static void main(String[] args) {
        SwingUtilities.invokeLater( () -> {
            TestGUI gui = new TestGUI();
            gui.show();
        });
    }
}
