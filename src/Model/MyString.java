package Model;

public class MyString {
    private String text;

    public MyString(String text){
        this.text = text;
    }

    public void suffixString(String suffix){
        text += suffix;
    }

    public void prefixString(String prefix){
        text = prefix + text;
    }

    public String getText(){
        return  text;
    }
}
