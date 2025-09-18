package loading;

import javax.swing.*;
import java.awt.*;
import java.sql.PreparedStatement;
import java.util.HashMap;
import java.util.Map;

public class VehicleBooking extends JFrame {

    private JComboBox<String> vehicleTypeComboBox;
    private JTextField weightField;

    private final Map<String, Integer> minWeightMap = new HashMap<>();
    private final Map<String, Integer> maxWeightMap = new HashMap<>();

    public VehicleBooking() {
        setTitle("Vehicle Booking");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(600, 350);
        setLocationRelativeTo(null);

        minWeightMap.put("LCV", 1);
        maxWeightMap.put("LCV", 40);
        minWeightMap.put("MCV", 41);
        maxWeightMap.put("MCV", 100);
        minWeightMap.put("HCV", 101);
        maxWeightMap.put("HCV", Integer.MAX_VALUE);

        JPanel formPanel = new JPanel(new GridLayout(3, 2, 10, 10));
        formPanel.add(new JLabel("Vehicle Type:"));
        vehicleTypeComboBox = new JComboBox<>(new String[]{"LCV", "MCV", "HCV"});
        formPanel.add(vehicleTypeComboBox);

        formPanel.add(new JLabel("Weight (ton):"));
        weightField = new JTextField();
        formPanel.add(weightField);

        JButton backButton = new JButton("Back");
        JButton nextButton = new JButton("Next");
        JButton bookingButton = new JButton("Booking");

        JPanel btnPanel = new JPanel();
        btnPanel.add(backButton);
        btnPanel.add(nextButton);
        btnPanel.add(bookingButton);

        add(formPanel, BorderLayout.CENTER);
        add(btnPanel, BorderLayout.SOUTH);

        backButton.addActionListener(e -> {
            new UserLogin().setVisible(true);
            this.dispose();
        });

        nextButton.addActionListener(e -> {
            String type = (String) vehicleTypeComboBox.getSelectedItem();
            String weightText = weightField.getText().trim();

            if (type == null || weightText.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill all details.", "Input Error", JOptionPane.WARNING_MESSAGE);
                return;
            }

            try {
                int weight = Integer.parseInt(weightText);
                int min = minWeightMap.get(type);
                int max = maxWeightMap.get(type);

                if (weight < min || (max != Integer.MAX_VALUE && weight > max)) {
                    JOptionPane.showMessageDialog(this, "Weight does not fit capacity for " + type,
                            "Validation Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                new BookingDetailsWithCalendar(type, weight).setVisible(true);
                this.dispose();

            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Invalid weight value.", "Input Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        bookingButton.addActionListener(e -> {
            String type = (String) vehicleTypeComboBox.getSelectedItem();
            String weightText = weightField.getText().trim();

            if (type == null || weightText.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please select vehicle type and enter weight.", "Input Error", JOptionPane.WARNING_MESSAGE);
                return;
            }

            try {
                int weight = Integer.parseInt(weightText);
                int min = minWeightMap.get(type);
                int max = maxWeightMap.get(type);

                if (weight < min || (max != Integer.MAX_VALUE && weight > max)) {
                    JOptionPane.showMessageDialog(this, "Weight out of range for " + type, "Validation Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                Booking booking = new Booking(type, weight, "", "", "", "", "Pending");
                booking.setVisible(true);
                this.dispose();

            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Invalid weight entered.", "Input Error", JOptionPane.ERROR_MESSAGE);
            }
        });


    }

    private void saveBooking(String vehicleType, int weight, String fromLoc, String toLoc, String fromDate, String toDate) {
        String status = "Pending"; // default status
        try (Con con = new Con()) {
            if (!con.isConnected()) {
                JOptionPane.showMessageDialog(this, "Could not connect to database.", "Database Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            String sql = "INSERT INTO VehicleBooking (vehicleType, weight, fromLocation, toLocation, fromDate, toDate, status) VALUES (?, ?, ?, ?, ?, ?, ?)";
            PreparedStatement pstmt = con.connection.prepareStatement(sql);
            pstmt.setString(1, vehicleType);
            pstmt.setInt(2, weight);
            pstmt.setString(3, fromLoc);
            pstmt.setString(4, toLoc);
            pstmt.setString(5, fromDate);
            pstmt.setString(6, toDate);
            pstmt.setString(7, status);
            pstmt.executeUpdate();
            pstmt.close();
            con.connection.close();

            JOptionPane.showMessageDialog(this, "Booking saved successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);

            new Booking(vehicleType, weight, fromLoc, toLoc, fromDate, toDate, status).setVisible(true);
            this.dispose();

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error saving booking: " + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            VehicleBooking vb = new VehicleBooking();
            vb.setVisible(true);
        });
    }
}
