package com.anylostguducat.librarymanagementsystem;

public class RegexTest {
    public static void main(String[] args) {
        String pattern = "^[\\u4e00-\\u9fa5a-zA-Z0-9\\s\\-_]+$";
        String[] testStrings = {
            "计算机科学",
            "Computer Science",
            "数学-高等数学",
            "物理_量子力学",
            "历史 古代史",
            "ABC123",
            "中文English123-_"
        };
        
        for (String test : testStrings) {
            boolean matches = test.matches(pattern);
            System.out.println("'" + test + "' matches: " + matches);
        }
    }
}
