import javax.swing.*;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.List;
import java.util.concurrent.ExecutionException;

public class SwingWorker extends javax.swing.SwingWorker<String,String> {
    String textFieldInput;
    JTextArea activeTestTextArea;
    JTextArea summaryTestTextArea;

    public SwingWorker(String textFieldInput, JTextArea activeTestTextArea, JTextArea summaryTestTextArea) {
        this.textFieldInput = textFieldInput;
        this.activeTestTextArea = activeTestTextArea;
        this.summaryTestTextArea = summaryTestTextArea;
    }

    @Override
    protected String doInBackground() throws Exception {
        String testSummary;
        try {
            Class <?> classToTest = Class.forName(textFieldInput);
            Object instanceOfClass = classToTest.newInstance();

            if (!TestClass.class.isAssignableFrom(classToTest)) {
                String errorMsg = "Class does not implement the TestClass interface.\n";
                System.out.println(errorMsg);
                return errorMsg;
            }

            testSummary = testMethods(instanceOfClass);

        } catch (ClassNotFoundException | NoClassDefFoundError e) {
            String errorMsg = "Class was not found.\n";
            System.out.println(errorMsg);
            return errorMsg;
        } catch (InstantiationException e){
            String errorMsg = "Class instantiation failed, could lack nullary constructor.\n";
            System.out.println(errorMsg);
            return errorMsg;
        }

        return testSummary;
    }

    private String testMethods(Object instanceOfClass) throws IllegalAccessException, InvocationTargetException {
        Method[] classMethods = instanceOfClass.getClass().getDeclaredMethods();
        Method[] setAndTearMethods = findSetUpAndTearDownMethods(classMethods);

        int[] resultDistribution = new int[]{ 0, 0, 0 };
        for (Method method : classMethods) {
            sendMethodTestResult(instanceOfClass, setAndTearMethods, method, resultDistribution);
        }
        String summary = textFieldInput + " End Results\n"
                + resultDistribution[0] + " tests succeeded\n"
                + resultDistribution[1] + " tests failed\n"
                + resultDistribution[2] + " tests failed because of an exception\n\n";

        return summary;
    }

    private Method[] findSetUpAndTearDownMethods(Method[] classMethods){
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

    private void sendMethodTestResult(Object instanceOfClass, Method[] setAndTearMethods, Method method,
                                int[] resultDistribution) throws IllegalAccessException, InvocationTargetException {
        String message;
        if(method.getName().startsWith("test")) {
            message = method.getName() + ": ";

            if(setAndTearMethods[0] != null) {
                setAndTearMethods[0].invoke(instanceOfClass);
            }

            try {
                if((Boolean) method.invoke(instanceOfClass)){
                    message += "SUCCESS";
                    resultDistribution[0] += 1;
                } else {
                    message += "FAIL";
                    resultDistribution[1] += 1;
                }
            } catch (InvocationTargetException e) {
                message += "FAIL " + e.getTargetException().getClass();
                resultDistribution[2] += 1;
            }

            if(setAndTearMethods[0] != null && setAndTearMethods[1] != null) {
                setAndTearMethods[1].invoke(instanceOfClass);
            }
            publish(message);
        }
    }

    @Override
    protected void process(List<String> chunks) {
        for(String line:chunks) {
            activeTestTextArea.append(line + "\n");
        }
    }

    @Override
    protected void done() {
        try {
            activeTestTextArea.append("\n");
            summaryTestTextArea.append(get());
        } catch (InterruptedException e) {
            e.printStackTrace();
        } catch (ExecutionException e) {
            throw new RuntimeException(e);
        }
    }
}
