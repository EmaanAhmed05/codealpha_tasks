package com.mycompany.hotelreservationsystem;  // Adjust to your package if different

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.*;
import java.util.ArrayList;

class Room {
    String category;
    int roomNumber;
    boolean available;

    Room(String category, int roomNumber) {
        this.category = category;
        this.roomNumber = roomNumber;
        this.available = true;
    }
}

class Reservation {
    String guestName;
    Room room;
    String checkInDate;

    Reservation(String guestName, Room room, String checkInDate) {
        this.guestName = guestName;
        this.room = room;
        this.checkInDate = checkInDate;
        room.available = false;
    }
}

public class HotelReservationSystem extends JFrame {
    private ArrayList<Room> rooms = new ArrayList<>();
    private ArrayList<Reservation> reservations = new ArrayList<>();
    private JTextArea displayArea;

    public HotelReservationSystem() {
        // Initialize rooms
        rooms.add(new Room("Standard", 101));
        rooms.add(new Room("Deluxe", 201));
        rooms.add(new Room("Suite", 301));

        setTitle("Hotel Reservation System");
        setSize(600, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // Input Panel
        JPanel inputPanel = new JPanel(new GridLayout(4, 2));
        inputPanel.add(new JLabel("Guest Name:"));
        JTextField nameField = new JTextField();
        inputPanel.add(nameField);
        inputPanel.add(new JLabel("Room Category:"));
        JComboBox<String> categoryBox = new JComboBox<>(new String[]{"Standard", "Deluxe", "Suite"});
        inputPanel.add(categoryBox);
        inputPanel.add(new JLabel("Check-In Date (YYYY-MM-DD):"));
        JTextField dateField = new JTextField();
        inputPanel.add(dateField);
        JButton bookButton = new JButton("Book Room");
        inputPanel.add(bookButton);
        JButton cancelButton = new JButton("Cancel Reservation");
        inputPanel.add(cancelButton);
        JButton viewButton = new JButton("View Reservations");
        inputPanel.add(viewButton);

        // Display Area
        displayArea = new JTextArea();
        displayArea.setEditable(false);
        JScrollPane scrollPane = new JScrollPane(displayArea);

        add(inputPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);

        // Event Listeners
        bookButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String name = nameField.getText();
                String category = (String) categoryBox.getSelectedItem();
                String date = dateField.getText();
                if (name.isEmpty() || date.isEmpty()) {
                    JOptionPane.showMessageDialog(null, "Fill all fields.");
                    return;
                }
                for (Room r : rooms) {
                    if (r.category.equals(category) && r.available) {
                        reservations.add(new Reservation(name, r, date));
                        JOptionPane.showMessageDialog(null, "Room booked! Payment simulated.");
                        saveData();
                        return;
                    }
                }
                JOptionPane.showMessageDialog(null, "No available rooms in this category.");
            }
        });

        cancelButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String name = JOptionPane.showInputDialog("Enter guest name to cancel:");
                for (Reservation res : reservations) {
                    if (res.guestName.equals(name)) {
                        res.room.available = true;
                        reservations.remove(res);
                        JOptionPane.showMessageDialog(null, "Reservation canceled.");
                        saveData();
                        return;
                    }
                }
                JOptionPane.showMessageDialog(null, "Reservation not found.");
            }
        });

        viewButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                StringBuilder report = new StringBuilder("Reservations:\n");
                for (Reservation res : reservations) {
                    report.append("Guest: ").append(res.guestName).append(", Room: ").append(res.room.roomNumber)
                          .append(" (").append(res.room.category).append("), Date: ").append(res.checkInDate).append("\n");
                }
                displayArea.setText(report.toString());
            }
        });

        loadData();
        setVisible(true);
    }

    private void saveData() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream("reservations.dat"))) {
            oos.writeObject(reservations);
            oos.writeObject(rooms);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(null, "Error saving data.");
        }
    }

    private void loadData() {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream("reservations.dat"))) {
            reservations = (ArrayList<Reservation>) ois.readObject();
            rooms = (ArrayList<Room>) ois.readObject();
        } catch (IOException | ClassNotFoundException e) {
            // File not found or error, start fresh
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new HotelReservationSystem());
    }
}
