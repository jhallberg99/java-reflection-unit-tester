package Controller;

import Model.UnitTesterModel;
import View.UnitTesterGUI;

import javax.swing.*;
import java.util.concurrent.ExecutionException;

public class UnitTesterController {
    private UnitTesterGUI unitTesterGUI;

    public UnitTesterController(){
        SwingUtilities.invokeLater( () -> {
            unitTesterGUI = new UnitTesterGUI(actionEvent -> startTestThread());
            unitTesterGUI.show();
        });
    }

    private void startTestThread() {
        new SwingWorker<String, String>() {
            @Override
            protected String doInBackground() {
                UnitTesterModel model = new UnitTesterModel(unitTesterGUI.getInputTextFieldString());
                return model.testClass();
            }

            @Override
            protected void done() {
                try {
                    unitTesterGUI.setDisplayTextArea(get());
                } catch (InterruptedException e) {
                    unitTesterGUI.setDisplayTextArea("Current thread was interrupted while waiting. Please try again!\n");

                } catch (ExecutionException e) {
                    unitTesterGUI.setDisplayTextArea("Exception was thrown. Cause: " + e.getCause() + "Please try again!\n");
                }
            }
        }.execute();
    }
}
