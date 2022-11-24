import javax.swing.*;
import java.awt.*;

public class GUI {
    private final JFrame frame;

    private JButton runTestsBtn;
    private JButton clearBtn;

    private JTextField textField;

    private JTextArea activeTestText;
    private JTextArea summaryTestText;

    public GUI() {
        frame = new JFrame("My Unit Tester");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel windowPanel = new JPanel(new BorderLayout());
        JPanel upperPanel = buildUpperPanel();
        JPanel middlePanel = buildMiddlePanel();
        JPanel lowerPanel = buildLowerPanel();

        windowPanel.add(upperPanel, BorderLayout.NORTH);
        windowPanel.add(middlePanel, BorderLayout.CENTER);
        windowPanel.add(lowerPanel, BorderLayout.SOUTH);

        JScrollPane scroll = new JScrollPane(windowPanel);
        //scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        frame.add(scroll);

        setUpButtonListeners();

        frame.pack();
    }

    public void show() {
        frame.setVisible(true);
        frame.setSize(800,600);
    }

    private JPanel buildUpperPanel() {
        JPanel upperPanel = new JPanel();

        textField = new JTextField();
        textField.setPreferredSize(new Dimension(400,20));
        upperPanel.add(textField);

        runTestsBtn = new JButton("Run Tests");
        upperPanel.add(runTestsBtn);

        return upperPanel;
    }

    private JPanel buildMiddlePanel() {
        JPanel middlePanel = new JPanel();
        middlePanel.setLayout(new BoxLayout(middlePanel, BoxLayout.PAGE_AXIS));

        activeTestText = new JTextArea();
        activeTestText.setEditable(false);
        activeTestText.setLineWrap(true);
        activeTestText.setBorder(BorderFactory.createTitledBorder("Running tests"));

        summaryTestText = new JTextArea();
        summaryTestText.setEditable(false);
        summaryTestText.setLineWrap(true);
        summaryTestText.setBorder(BorderFactory.createTitledBorder("Summary of tests"));

        middlePanel.add(activeTestText);
        middlePanel.add(summaryTestText);

        return middlePanel;
    }

    private JPanel buildLowerPanel() {
        JPanel lowerPanel = new JPanel();

        clearBtn = new JButton("Clear");

        lowerPanel.add(clearBtn);

        return lowerPanel;
    }

    private void setUpButtonListeners(){
        runTestsBtn.addActionListener(actionEvent -> {
            ControllerSwingWorker worker = new ControllerSwingWorker(textField.getText(), activeTestText, summaryTestText);
            try {
                worker.execute();
            } catch (Exception exception) {
                exception.printStackTrace();
            }
        });

        clearBtn.addActionListener(actionEvent -> clearTexts());
    }

    private void clearTexts(){
        textField.setText("");
        activeTestText.setText("");
        summaryTestText.setText("");
    }
}
