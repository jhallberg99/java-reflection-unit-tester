package Controller;

import se.umu.cs.unittest.TestClass;

import javax.swing.*;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.List;
import java.util.concurrent.ExecutionException;

public class ThreadTestRunner extends javax.swing.SwingWorker<String,String> {
    private JTextField textFieldInput;
    private JTextArea displayTextArea;


    public ThreadTestRunner(JTextField textFieldInput, JTextArea displayTextArea) {
        this.textFieldInput = textFieldInput;
        this.displayTextArea = displayTextArea;
    }


    @Override
    protected String doInBackground() {
        String testSummary;
        try {
            displayTextArea.setText("");

            Class <?> classToTest = Class.forName(textFieldInput.getText());
            Object instanceOfClass = classToTest.newInstance();

            if (!TestClass.class.isAssignableFrom(classToTest)) {
                return textFieldInput.getText() + " class does not implement the TestClass interface.\n\n";
            }

            testSummary = runTests(instanceOfClass);
        } catch (ClassNotFoundException | NoClassDefFoundError e) {
            return textFieldInput.getText() + " class was not found.\n\n";
        } catch (InstantiationException e){
            return "Class instantiation failed, could lack nullary constructor.\n\n";
        } catch (IllegalAccessException e) {
            return "Could not create instance of class\n\n";
        }

        return testSummary;
    }

    private String runTests(Object instanceOfClass) {
        Method[] classMethods = instanceOfClass.getClass().getDeclaredMethods();
        Method[] setAndTearMethods = findSetUpAndTearDownMethods(classMethods);
        int[] resultDistribution = new int[]{ 0, 0, 0 };

        for (Method method : classMethods) {
            if(method.getName().startsWith("test") && method.getParameterCount() == 0 && method.getReturnType().equals(Boolean.TYPE)) {
                String testResult = getTestResult(instanceOfClass, method, setAndTearMethods, resultDistribution);
                publish(testResult);
            }
        }

        return getResultSummary(resultDistribution);
    }

    private String getTestResult(Object instanceOfClass, Method method,
                                 Method[] setAndTearMethods, int[] resultDistribution) {
        String result = method.getName() + ": ";
        try {
            if (setAndTearMethods[0] != null) {
                setAndTearMethods[0].invoke(instanceOfClass);
            }
            if((Boolean) method.invoke(instanceOfClass)){
                result += "SUCCESS";
                resultDistribution[0] += 1;
            } else {
                result += "FAIL";
                resultDistribution[1] += 1;
            }
            if (setAndTearMethods[0] != null && setAndTearMethods[1] != null) {
                setAndTearMethods[1].invoke(instanceOfClass);
            }
        } catch (InvocationTargetException e) {
            result += "FAIL " + e.getTargetException().getClass();
            resultDistribution[2] += 1;
        } catch (IllegalAccessException e){
            result += "Test method or possible setUp/tearDown method is inaccessible";
        }
        
        return result;
    }

    private Method[] findSetUpAndTearDownMethods(Method[] classMethods) {
        Method[] setAndTearMethods = new Method[2];
        for (Method method : classMethods) {
            if(method.getName().equals("setUp")) {
                setAndTearMethods[0] = method;
            } else if(method.getName().equals("tearDown")){
                setAndTearMethods[1] = method;
            }
        }

        return setAndTearMethods;
    }

    private String getResultSummary(int[] resultDistribution) {
        return "\n" + textFieldInput.getText() + " Result Summary\n"
                + resultDistribution[0] + " tests succeeded\n"
                + resultDistribution[1] + " tests failed\n"
                + resultDistribution[2] + " tests failed because of an exception\n\n";
    }

    @Override
    protected void process(List<String> chunks) {
        for(String line:chunks) {
            displayTextArea.append(line + "\n");
        }
    }

    @Override
    protected void done() {
        try {
            displayTextArea.append(get());
        } catch (InterruptedException e) {
            displayTextArea.append("Current thread was interrupted while waiting. Please try again!\n");

        } catch (ExecutionException e) {
            displayTextArea.append("Exception was thrown. Cause: " + e.getCause() + "Please try again!\n");
        }
    }
}
