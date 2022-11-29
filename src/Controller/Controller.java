package Controller;

import View.GUI;

import javax.swing.*;

public class Controller {
    private GUI unitTesterGUI;

    public Controller(){
        SwingUtilities.invokeLater( () -> {
            unitTesterGUI = new GUI(actionEvent -> startTestThread());
            unitTesterGUI.show();
        });
    }

    private void startTestThread() {
        new ThreadTestRunner(unitTesterGUI.getInputTextField(), unitTesterGUI.getDisplayTextArea()).execute();
    }
}
