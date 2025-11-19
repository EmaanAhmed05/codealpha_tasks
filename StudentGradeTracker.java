package com.mycompany.studentgradetracker;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;

class Student {
    String name;
    double grade;

    Student(String name, double grade) {
        this.name = name;
        this.grade = grade;
    }
}

public class StudentGradeTracker extends JFrame {
    private ArrayList<Student> students = new ArrayList<>();
    private JTextField nameField, gradeField;
    private JTextArea reportArea;

    public StudentGradeTracker() {
        setTitle("Student Grade Tracker");
        setSize(500, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // Input Panel
        JPanel inputPanel = new JPanel(new GridLayout(3, 2));
        inputPanel.add(new JLabel("Student Name:"));
        nameField = new JTextField();
        inputPanel.add(nameField);
        inputPanel.add(new JLabel("Grade:"));
        gradeField = new JTextField();
        inputPanel.add(gradeField);
        JButton addButton = new JButton("Add Student");
        inputPanel.add(addButton);
        JButton calcButton = new JButton("Calculate & Show Report");
        inputPanel.add(calcButton);

        // Report Area
        reportArea = new JTextArea();
        reportArea.setEditable(false);
        JScrollPane scrollPane = new JScrollPane(reportArea);

        add(inputPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);

        // Event Listeners
        addButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try {
                    String name = nameField.getText();
                    double grade = Double.parseDouble(gradeField.getText());
                    students.add(new Student(name, grade));
                    JOptionPane.showMessageDialog(null, "Student added!");
                    nameField.setText("");
                    gradeField.setText("");
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(null, "Invalid grade. Enter a number.");
                }
            }
        });

        calcButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (students.isEmpty()) {
                    reportArea.setText("No students added.");
                    return;
                }
                double total = 0, highest = Double.MIN_VALUE, lowest = Double.MAX_VALUE;
                StringBuilder report = new StringBuilder("Student Report:\n");
                for (Student s : students) {
                    report.append("Name: ").append(s.name).append(", Grade: ").append(s.grade).append("\n");
                    total += s.grade;
                    if (s.grade > highest) highest = s.grade;
                    if (s.grade < lowest) lowest = s.grade;
                }
                double average = total / students.size();
                report.append("\nAverage: ").append(String.format("%.2f", average));
                report.append("\nHighest: ").append(highest);
                report.append("\nLowest: ").append(lowest);
                reportArea.setText(report.toString());

                // Optional: Save to file
                try (FileWriter writer = new FileWriter("grades.txt")) {
                    writer.write(report.toString());
                    JOptionPane.showMessageDialog(null, "Report saved to grades.txt");
                } catch (IOException ex) {
                    JOptionPane.showMessageDialog(null, "Error saving file.");
                }
            }
        });

        setVisible(true);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new StudentGradeTracker());
    }
}
