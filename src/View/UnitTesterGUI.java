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

    public UnitTesterGUI(ActionListener actionListener) {
        frame = new JFrame("My Unit Tester");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        this.runTestActionListener = actionListener;

        JPanel upperPanel = buildUpperPanel();
        JPanel middlePanel = buildMiddlePanel();
        JPanel lowerPanel = buildLowerPanel();

        frame.add(upperPanel, BorderLayout.NORTH);
        frame.add(middlePanel, BorderLayout.CENTER);
        frame.add(lowerPanel, BorderLayout.SOUTH);
        frame.add(scroll);

        frame.pack();
    }

    public void show() {
        frame.setVisible(true);
        frame.setSize(600,400);
    }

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

    private JPanel buildLowerPanel() {
        JPanel lowerPanel = new JPanel();

        clearBtn = new JButton("Clear");
        clearBtn.addActionListener(actionEvent -> clearTexts());

        lowerPanel.add(clearBtn);

        return lowerPanel;
    }

    private void clearTexts(){
        inputTextField.setText("");
        displayTextArea.setText("");
    }

    public String getInputTextFieldString() {
        return inputTextField.getText();
    }

    public void setDisplayTextArea(String text) {
        displayTextArea.setText(text);
    }
}
