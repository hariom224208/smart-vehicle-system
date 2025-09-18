package loading;

import com.toedter.calendar.JDateChooser;
import javax.swing.*;
import java.awt.*;
import java.sql.PreparedStatement;
import java.text.SimpleDateFormat;
import java.util.Date;

public class BookingDetailsWithCalendar extends JFrame {

    private JTextField fromLocationField;
    private JTextField toLocationField;
    private JDateChooser fromDateChooser, toDateChooser;

    private String vehicleType;
    private int vehicleWeight;

    public BookingDetailsWithCalendar(String vehicleType, int weight) {
        this.vehicleType = vehicleType;
        this.vehicleWeight = weight;

        setTitle("Booking Details");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(650, 400);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel(new GridLayout(6, 2, 10, 10));

        panel.add(new JLabel("Vehicle Type:"));
        panel.add(new JLabel(vehicleType));

        panel.add(new JLabel("Weight (ton):"));
        panel.add(new JLabel(String.valueOf(vehicleWeight)));

        panel.add(new JLabel("From Location:"));
        fromLocationField = new JTextField();
        panel.add(fromLocationField);

        panel.add(new JLabel("To Location:"));
        toLocationField = new JTextField();
        panel.add(toLocationField);

        panel.add(new JLabel("From Date:"));
        fromDateChooser = new JDateChooser();
        fromDateChooser.setDateFormatString("yyyy-MM-dd");
        panel.add(fromDateChooser);

        panel.add(new JLabel("To Date:"));
        toDateChooser = new JDateChooser();
        toDateChooser.setDateFormatString("yyyy-MM-dd");
        panel.add(toDateChooser);

        JButton backButton = new JButton("Back");
        JButton bookingButton = new JButton("Booking");

        JPanel btnPanel = new JPanel();
        btnPanel.add(backButton);
        btnPanel.add(bookingButton);

        add(panel, BorderLayout.CENTER);
        add(btnPanel, BorderLayout.SOUTH);

        backButton.addActionListener(e -> {
            new VehicleBooking().setVisible(true);
            this.dispose();
        });

        bookingButton.addActionListener(e -> {
            String fromLoc = fromLocationField.getText().trim();
            String toLoc = toLocationField.getText().trim();
            Date fromDate = fromDateChooser.getDate();
            Date toDate = toDateChooser.getDate();

            if (fromLoc.isEmpty() || toLoc.isEmpty() || fromDate == null || toDate == null) {
                JOptionPane.showMessageDialog(this, "All fields are required!");
                return;
            }

            if (toDate.before(fromDate)) {
                JOptionPane.showMessageDialog(this, "To Date must be after From Date.");
                return;
            }

            SimpleDateFormat df = new SimpleDateFormat("yyyy-MM-dd");
            saveBooking(vehicleType, vehicleWeight, fromLoc, toLoc, df.format(fromDate), df.format(toDate));
        });
    }

    private void saveBooking(String vehicleType, int weight, String fromLoc, String toLoc, String fromDate, String toDate) {
        String status = "Pending";  // default initial status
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

            JOptionPane.showMessageDialog(this, "Booking saved!");
            new Booking(vehicleType, weight, fromLoc, toLoc, fromDate, toDate, status).setVisible(true);
            this.dispose();

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "DB error: " + ex.getMessage());
        }
    }
}
