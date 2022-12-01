/**
 * Class: UnitTesterGUI - A Graphical User Interface for a unit tester.
 * Version: 1.0
 * @author Jacob Hållberg (ens19jbg)
 */
package View;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;

public class UnitTesterGUI {
    private final JFrame frame;

    private ActionListener runTestActionListener;

    private JScrollPane scroll;

    private JButton runTestsBtn;
    private JButton clearBtn;

    private JTextField inputTextField;

    private JTextArea displayTextArea;

    /**
     * Constructs the GUI for a unit tester.
     * @param runTestsActionListener - ActionListener which runs the tests.
     */
    public UnitTesterGUI(ActionListener runTestsActionListener) {
        frame = new JFrame("My Unit Tester");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        this.runTestActionListener = runTestsActionListener;

        JPanel upperPanel = buildUpperPanel();
        JPanel middlePanel = buildMiddlePanel();
        JPanel lowerPanel = buildLowerPanel();

        frame.add(upperPanel, BorderLayout.NORTH);
        frame.add(middlePanel, BorderLayout.CENTER);
        frame.add(lowerPanel, BorderLayout.SOUTH);
        frame.add(scroll);

        frame.pack();
    }

    /**
     * Sets the frame to visible.
     */
    public void show() {
        frame.setVisible(true);
        frame.setSize(600,400);
    }

    /**
     * Creates a panel containing an input text field and a run button for existing test classes.
     * @return JPanel - The panel which is to be placed at the top of the screen.
     */
    private JPanel buildUpperPanel() {
        JPanel upperPanel = new JPanel();

        inputTextField = new JTextField();
        inputTextField.setPreferredSize(new Dimension(400,20));
        inputTextField.addActionListener(runTestActionListener);
        upperPanel.add(inputTextField);

        runTestsBtn = new JButton("Run Tests");
        runTestsBtn.addActionListener(runTestActionListener);
        upperPanel.add(runTestsBtn);

        return upperPanel;
    }

    /**
     * Creates a panel containing a text area which will be used to display test results.
     * @return JPanel - The panel which is to be placed at the center of the screen.
     */
    private JPanel buildMiddlePanel() {
        JPanel middlePanel = new JPanel();
        middlePanel.setLayout(new BoxLayout(middlePanel, BoxLayout.PAGE_AXIS));

        displayTextArea = new JTextArea();
        displayTextArea.setEditable(false);
        displayTextArea.setLineWrap(true);
        displayTextArea.setBorder(BorderFactory.createTitledBorder("Test Results"));
        middlePanel.add(displayTextArea);

        scroll = new JScrollPane(displayTextArea);

        return middlePanel;
    }

    /**
     * Creates a panel containing a clear button intended to be used to clear the GUI of added text.
     * @return JPanel - The panel which is to be placed at the bottom of the screen.
     */
    private JPanel buildLowerPanel() {
        JPanel lowerPanel = new JPanel();

        clearBtn = new JButton("Clear");
        clearBtn.addActionListener(actionEvent -> clearTexts());

        lowerPanel.add(clearBtn);

        return lowerPanel;
    }

    /**
     * Removes the text from the text field and text area.
     */
    private void clearTexts(){
        inputTextField.setText("");
        displayTextArea.setText("");
    }

    /**
     * Getter for the text in the text field.
     * @return String - The content of the text field
     */
    public String getInputTextFieldString() {
        return inputTextField.getText();
    }

    /**
     * Setter for the text in the text area.
     */
    public void setDisplayTextArea(String text) {
        displayTextArea.setText(text);
    }
}
