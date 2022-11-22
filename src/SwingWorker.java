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
                String errorMsg = "Class does not implement the TestClass interface.";
                System.out.println(errorMsg);
                return errorMsg;
            }

            testSummary = testMethods(instanceOfClass);

        } catch (ClassNotFoundException e) {
            String errorMsg = "Class was not found.";
            System.out.println(errorMsg);
            return errorMsg;
        } catch (InstantiationException e){
            String errorMsg = "Class instantiation failed, could lack nullary constructor.";
            System.out.println(errorMsg);
            return errorMsg;
        }

        return testSummary;
    }

    private String testMethods(Object instanceOfClass) throws IllegalAccessException, InvocationTargetException {
        Method[] classMethods = instanceOfClass.getClass().getDeclaredMethods();
        Method setUpMethod = null;
        Method tearDownMethod = null;
        for (Method method : classMethods) {
            if(method.getName().equals("setUp")) {
                setUpMethod = method;
            } else if(method.getName().equals("tearDown")){
                tearDownMethod = method;
            }
        }

        int[] resultDistribution = new int[]{ 0, 0, 0 };
        for (Method method : classMethods) {
            sendTestResult(instanceOfClass, setUpMethod, tearDownMethod, method, resultDistribution);
        }
        String summary = resultDistribution[0] + " tests succeeded\n"
                + resultDistribution[1] + " tests failed\n"
                + resultDistribution[2] + " tests failed because of an exception\n";

        return summary;
    }

    private void findSetUpAndTearDownMethods(Method[] classMethods, Method setUpMethod, Method tearDownMethod){
        for (Method method : classMethods) {
            if(method.getName().equals("setUp")) {
                setUpMethod = method;
            } else if(method.getName().equals("tearDown")){
                tearDownMethod = method;
            }
        }
    }

    private void sendTestResult(Object instanceOfClass, Method setUpMethod, Method tearDownMethod, Method method, int[] resultDistribution) throws IllegalAccessException, InvocationTargetException {
        String message;
        if(method.getName().startsWith("test")) {
            message = method.getName() + ": ";

            if(setUpMethod != null) {
                setUpMethod.invoke(instanceOfClass);
            }

            try {
                if((Boolean) method.invoke(instanceOfClass)){
                    message += "SUCCESS";
                    resultDistribution[0] += 1;
                } else {
                    message += "FAIL";
                    resultDistribution[1] += 1;
                }
            } catch (Exception e) {
                message += "FAIL " + e.toString();
                resultDistribution[2] += 1;
            }

            if(tearDownMethod != null) {
                tearDownMethod.invoke(instanceOfClass);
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
            summaryTestTextArea.append(get());
        } catch (InterruptedException e) {
            e.printStackTrace();
        } catch (ExecutionException e) {
            throw new RuntimeException(e);
        }
    }
}
