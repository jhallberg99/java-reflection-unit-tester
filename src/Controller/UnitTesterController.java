/**
 * Class: UnitTesterController - A controller handling the data exchange between a model and a view for a unit tester.
 * Version: 1.0
 * @author Jacob Hållberg (ens19jbg)
 */
package Controller;

import Model.UnitTesterModel;
import View.UnitTesterGUI;

import javax.swing.*;
import java.util.concurrent.ExecutionException;

public class UnitTesterController {
    private UnitTesterGUI unitTesterGUI;

    /**
     * Constructs controller, sets up GUI to invoke on the EDT.
     */
    public UnitTesterController(){
        SwingUtilities.invokeLater( () -> {
            unitTesterGUI = new UnitTesterGUI(actionEvent -> startTestThread());
            unitTesterGUI.show();
        });
    }

    /**
     * Implements a SwingWorker thread that creates model which performs
     * and returns the result of a test class.
     */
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
