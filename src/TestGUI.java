import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class TestGUI {
    private final JFrame frame;

    private JButton runTestsBtn;
    private JButton clearBtn;

    private JTextField textField;

    private JTextArea activeTestsTextArea;
    private JTextArea summaryTestTextArea;

    public TestGUI() {
        frame = new JFrame();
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

        activeTestsTextArea = new JTextArea();
        activeTestsTextArea.setLineWrap(true);
        activeTestsTextArea.setBorder(BorderFactory.createTitledBorder("Running tests"));

        summaryTestTextArea = new JTextArea();
        summaryTestTextArea.setLineWrap(true);
        summaryTestTextArea.setBorder(BorderFactory.createTitledBorder("Summary of tests"));

        middlePanel.add(activeTestsTextArea);
        middlePanel.add(summaryTestTextArea);

        return middlePanel;
    }

    private JPanel buildLowerPanel() {
        JPanel lowerPanel = new JPanel();

        clearBtn = new JButton("Clear");

        lowerPanel.add(clearBtn);

        return lowerPanel;
    }

    private void setUpButtonListeners(){
        runTestsBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                SwingWorker worker = new SwingWorker(textField.getText(), activeTestsTextArea, summaryTestTextArea);
                try {
                    worker.execute();
                } catch (Exception exception) {
                    exception.printStackTrace();
                }
            }
        });

        clearBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                clearTexts();
            }
        });
    }

    private void clearTexts(){
        textField.setText("");
        activeTestsTextArea.setText("");
        summaryTestTextArea.setText("");
    }
}
