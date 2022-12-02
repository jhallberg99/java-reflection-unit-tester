/*
 * Class: UnitTesterModel - A model using Reflection. Responsible for searching for a test
 *                          class, ensuring that it is correctly implemented and finally run
 *                          the tests and compose a result.
 * Version: 1.0
 * @author Jacob Hållberg (ens19jbg)
 */
package Model;

import se.umu.cs.unittest.TestClass;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

public class UnitTesterModel {
    private String className;
    private String testResult = "";


    /**
     * Constructor for model that runs test class methods.
     * @param className - The name of the test class.
     */
    public UnitTesterModel(String className) {
        this.className = className;
    }

    /**
     * Checks if entered class exists and is implemented with the correct interface
     * and constructor. If correct, then invokes further methods to run tests.
     * @return String - The result of the tests that has been run.
     */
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

    /**
     * Loops through class methods and runs correctly implemented test methods.
     * @param instanceOfClass - An instance of the test class.
     */
    public void runTestMethods(Object instanceOfClass) {
        Method[] classMethods = instanceOfClass.getClass().getDeclaredMethods();
        Method[] setAndTearMethods = findSetUpAndTearDownMethods(classMethods);
        int[] resultDistribution = new int[]{ 0, 0, 0 };

        for (Method method : classMethods) {
            if(method.getName().startsWith("test") && method.getParameterCount() == 0 && method.getReturnType().equals(Boolean.TYPE)) {
                testResult += getMethodResult(instanceOfClass, method, setAndTearMethods, resultDistribution) + "\n";
            }
        }
        addSummaryToTestResult(resultDistribution);
    }

    /**
     * Gets the result of a test method.
     * @param instanceOfClass - An instance of the test class.
     * @param method - The test method which is to be run.
     * @param setAndTearMethods - Array containing potential setUp and tearDown methods which is to be used
     *                          if they exist aka are not null.
     * @param resultDistribution - Array with the results distribution up until this point consisting of passed
     *                           tests on index 0, failed tests on index 1 and failed tests by exception on index 2.
     * @return String - The result of the test.
     */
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

    /**
     * Loops through methods to look for and save setUp and tearDown methods.
     * @param classMethods - All the methods of the test class.
     * @return Method[] - Containing potential setUp and tearDown methods.
     */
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

    /**
     * Configures a test summary string depicting the result distribution and adds it to testResult.
     * @param resultDistribution -  Array with the results distribution consisting of passed tests on
     *                           index 0, failed tests on index 1 and failed tests by exception on index 2.
     */
    private void addSummaryToTestResult(int[] resultDistribution) {
        testResult += "\n" + className + " Result Summary\n"
                + resultDistribution[0] + " tests succeeded\n"
                + resultDistribution[1] + " tests failed\n"
                + resultDistribution[2] + " tests failed because of an exception\n\n";
    }
}