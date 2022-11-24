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
            GUI gui = new GUI();
            gui.show();
        });
    }
}
