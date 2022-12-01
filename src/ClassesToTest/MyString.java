package ClassesToTest;

public class MyString {
    private String string;

    public MyString(String string){
        this.string = string;
    }

    public void suffixString(String suffix){
        string += suffix;
    }

    public void prefixString(String prefix){
        string = prefix + string;
    }

    public String getString(){
        return string;
    }
}
