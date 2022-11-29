import Model.MyString;

// Class that does not implement interface TestClass, should get error message in View.GUI.
public class Test3 {
    private MyString myString;

    public Test3(){
        myString = new MyString("ipsum");
    }

    //Test that should succeed.
    public boolean testInitialisation(){
        myString = new MyString("ipsum");
        return myString.getString().equals("ipsum");
    }

    //Test that should succeed.
    public boolean testSuffix(){
        myString = new MyString("ipsum");
        myString.suffixString(" dolor sit amet");

        return myString.getString().equals("ipsum dolor sit amet");
    }

    //Test that should succeed,
    public boolean testPrefix(){
        myString = new MyString("ipsum");
        myString.prefixString("Lorem ");

        return myString.getString().equals("Lorem ipsum");
    }

    //Test that should fail.
    public boolean testFailing(){
        myString = new MyString("ipsum");
        myString.prefixString("Lorem ");

        return myString.getString().equals("Lorem ipsum dolor sit amet");
    }

    //Test that should fail because of an exception.
    public boolean testFailingByException(){
        myString = null;
        myString.suffixString("exception");
        return true;
    }
}
