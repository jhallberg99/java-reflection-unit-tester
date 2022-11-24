import javax.swing.*;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.List;
import java.util.concurrent.ExecutionException;

public class ControllerSwingWorker extends javax.swing.SwingWorker<String,String> {
    String textFieldInput;
    JTextArea activeTestText;
    JTextArea summaryTestText;

    public ControllerSwingWorker(String textFieldInput, JTextArea activeTestText, JTextArea summaryTestText) {
        this.textFieldInput = textFieldInput;
        this.activeTestText = activeTestText;
        this.summaryTestText = summaryTestText;
    }

    @Override
    protected String doInBackground() {
        String testSummary;
        try {
            Class <?> classToTest = Class.forName(textFieldInput);
            Object instanceOfClass = classToTest.newInstance();

            if (!TestClass.class.isAssignableFrom(classToTest)) {
                return "Class does not implement the TestClass interface.\n";
            }

            testSummary = runTests(instanceOfClass);
        } catch (ClassNotFoundException | NoClassDefFoundError e) {
            return "Class was not found.\n";
        } catch (InstantiationException e){
            return "Class instantiation failed, could lack nullary constructor.\n";
        } catch (IllegalAccessException e) {
            return "Could not create instance of class\n";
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
            result += "Test Method or possible setUp/tearDown method is inaccessible";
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
        return textFieldInput + " End Results\n"
                + resultDistribution[0] + " tests succeeded\n"
                + resultDistribution[1] + " tests failed\n"
                + resultDistribution[2] + " tests failed because of an exception\n\n";
    }

    @Override
    protected void process(List<String> chunks) {
        for(String line:chunks) {
            activeTestText.append(line + "\n");
        }
    }

    @Override
    protected void done() {
        try {
            activeTestText.append("\n");
            summaryTestText.append(get());
        } catch (InterruptedException e) {
            summaryTestText.append("Current thread was interrupted while waiting. Please try again!");
        } catch (ExecutionException e) {
            summaryTestText.append("Exception was thrown. Cause: " + e.getCause() + "Please try again!");
        }
    }
}
