package com.hcltraining.assignment4;

public class StackTraceDemo {
    public static void main(String[] args) {
        if (args.length != 2 || (!args[0].equals("fail") && !args[0].equals("safe"))) {
            System.out.println("Usage: StackTraceDemo <fail|safe> <marks>");
            return;
        }

        String input = args[1];
        if (args[0].equals("fail")) {
            int marks = Integer.parseInt(input);
            System.out.println("Parsed marks: " + marks);
            return;
        }

        try {
            int marks = Integer.parseInt(input);
            Student student = new Student("S01", "Demo Student", marks);
            System.out.println("Accepted marks: " + student.marks());
        } catch (NumberFormatException exception) {
            System.out.println("Enter marks as a whole number from 0 to 100.");
        } catch (IllegalArgumentException exception) {
            System.out.println(exception.getMessage());
        }
    }
}
