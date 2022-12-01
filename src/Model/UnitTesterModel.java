package Model;

import se.umu.cs.unittest.TestClass;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;;

public class UnitTesterModel {
    private String className;
    private String testResult = "";


    public UnitTesterModel(String className) {
        this.className = className;
    }

    public String testClass() {
        try {
            Class <?> classToTest = Class.forName(className);

            Object instanceOfClass = classToTest.newInstance();

            if (!TestClass.class.isAssignableFrom(classToTest)) {
                return className + " class does not implement the TestClass interface.\n\n";
            }

            runTestMethods(instanceOfClass);
        } catch (ClassNotFoundException | NoClassDefFoundError e) {
            return className + " class was not found.\n\n";
        } catch (InstantiationException e){
            return className + " class instantiation failed, could lack nullary constructor.\n\n";
        } catch (IllegalAccessException e) {
            return "Could not create instance of " + className +" class\n\n";
        }

        return testResult;
    }

    public void runTestMethods(Object instanceOfClass) {
        Method[] classMethods = instanceOfClass.getClass().getDeclaredMethods();
        Method[] setAndTearMethods = findSetUpAndTearDownMethods(classMethods);
        int[] resultDistribution = new int[]{ 0, 0, 0 };

        for (Method method : classMethods) {
            if(method.getName().startsWith("test") && method.getParameterCount() == 0 && method.getReturnType().equals(Boolean.TYPE)) {
                testResult += getMethodResult(instanceOfClass, method, setAndTearMethods, resultDistribution) + "\n";
            }
        }

        testResult += addSummaryToTestResult(resultDistribution);
    }

    private String getMethodResult(Object instanceOfClass, Method method,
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

    private String addSummaryToTestResult(int[] resultDistribution) {
        return "\n" + className + " Result Summary\n"
                + resultDistribution[0] + " tests succeeded\n"
                + resultDistribution[1] + " tests failed\n"
                + resultDistribution[2] + " tests failed because of an exception\n\n";
    }
}