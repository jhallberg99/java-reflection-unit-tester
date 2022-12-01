import Model.UnitTesterModel;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class TestUnitTesterModel {
    @Test
    public void testCorrectClass() {
        UnitTesterModel model = new UnitTesterModel("Test1");
        String result = model.testClass();
        assertTrue(result.contains("Test1 Result Summary"));
    }

    @Test
    public void testNrOfPassedTests() {
        UnitTesterModel model = new UnitTesterModel("Test1");
        String result = model.testClass();
        assertTrue(result.contains("3 tests succeeded"));
    }

    @Test
    public void testNrOfFailedTests() {
        UnitTesterModel model = new UnitTesterModel("Test1");
        String result = model.testClass();
        assertTrue(result.contains("1 tests failed"));
    }

    @Test
    public void testNrOfFailedByExceptionTests() {
        UnitTesterModel model = new UnitTesterModel("Test1");
        String result = model.testClass();
        assertTrue(result.contains("1 tests failed because of an exception"));
    }

    @Test
    public void testNonExistentClass() {
        UnitTesterModel model = new UnitTesterModel("NonExistent");
        String result = model.testClass();
        assertEquals(result, "NonExistent class was not found.\n\n");
    }

    @Test
    public void testClassWithWrongInterface() {
        UnitTesterModel model = new UnitTesterModel("Test2");
        String result = model.testClass();
        assertEquals(result, "Test2 class does not implement the TestClass interface.\n\n");
    }

    @Test
    public void testClassWrongConstructor() {
        UnitTesterModel model = new UnitTesterModel("Test3");
        String result = model.testClass();
        assertEquals(result, "Test3 class instantiation failed, could lack nullary constructor.\n\n");
    }
}
