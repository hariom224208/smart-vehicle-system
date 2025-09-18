package loading;

import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class Booking extends JFrame {
    private String vehicleType;
    private int weight;
    private String fromLoc;
    private String toLoc;
    private String fromDate;
    private String toDate;
    private String status;

    public Booking(String vehicleType, int weight, String fromLoc, String toLoc, String fromDate, String toDate, String status) {
        this.vehicleType = vehicleType;
        this.weight = weight;
        this.fromLoc = fromLoc;
        this.toLoc = toLoc;
        this.fromDate = fromDate;
        this.toDate = toDate;
        this.status = status;

        setTitle("Booking Confirmation");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(450, 350);
        setLocationRelativeTo(null);

        String info = "<html><h2>Booking Details</h2>"
                + "<b>Vehicle Type:</b> " + vehicleType + "<br>"
                + "<b>Weight:</b> " + weight + " ton<br>"
                + "<b>From Location:</b> " + (fromLoc == null || fromLoc.isEmpty() ? "<i>Not Provided</i>" : fromLoc) + "<br>"
                + "<b>To Location:</b> " + (toLoc == null || toLoc.isEmpty() ? "<i>Not Provided</i>" : toLoc) + "<br>"
                + "<b>From Date:</b> " + (fromDate == null || fromDate.isEmpty() ? "<i>Not Provided</i>" : fromDate) + "<br>"
                + "<b>To Date:</b> " + (toDate == null || toDate.isEmpty() ? "<i>Not Provided</i>" : toDate) + "<br>"
                + "<b>Status:</b> " + (status == null || status.isEmpty() ? "Pending" : status) + "<br>"
                + "</html>";

        JLabel label = new JLabel(info);
        label.setFont(new Font("Arial", Font.PLAIN, 16));
        label.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        add(label, BorderLayout.CENTER);

        JButton closeButton = new JButton("Close");
        JButton showAllButton = new JButton("Show All Bookings");
        JPanel btnPanel = new JPanel();
        btnPanel.add(closeButton);
        btnPanel.add(showAllButton);
        add(btnPanel, BorderLayout.SOUTH);

        closeButton.addActionListener(e -> dispose());
        showAllButton.addActionListener(e -> showAllBookingsButtons());
    }

    private void showAllBookingsButtons() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        try (Con con = new Con()) {
            if (!con.isConnected()) {
                JLabel error = new JLabel("Cannot connect to database.");
                panel.add(error);
            } else {
                String sql = "SELECT * FROM VehicleBooking";
                try (Statement stmt = con.connection.createStatement();
                     ResultSet rs = stmt.executeQuery(sql)) {

                    int count = 0;
                    while (rs.next()) {
                        int id = rs.getInt("id");
                        String vtype = rs.getString("vehicleType");
                        String fDate = rs.getString("fromDate");
                        String status = rs.getString("status");
                        String confirmedBy = rs.getString("confirmed_by");
                        String btnText = "Booking #" + id + " : " + vtype + " @ " + fDate + " (" + status + ")";
                        JButton bookingBtn = new JButton(btnText);

                        // Make final copies for use inside lambda
                        final int bookingId = id;
                        final String bookingStatus = status != null ? status : "";
                        final String staffUserId = confirmedBy;

                        bookingBtn.addActionListener(ev -> {
                            if ("Confirmed".equalsIgnoreCase(bookingStatus)) {
                                if (staffUserId != null && !staffUserId.isEmpty()) {
                                    // Fetch staff details for this booking
                                    String staffName = "";
                                    String staffMobile = "";

                                    try (PreparedStatement staffStmt = con.connection.prepareStatement(
                                            "SELECT name, mobilenumber FROM sRegistrationPage WHERE userid = ?")) {
                                        staffStmt.setString(1, staffUserId);
                                        try (ResultSet staffRs = staffStmt.executeQuery()) {
                                            if (staffRs.next()) {
                                                staffName = staffRs.getString("name");
                                                staffMobile = staffRs.getString("mobilenumber");
                                            }
                                        }
                                    } catch (Exception ex) {
                                        JOptionPane.showMessageDialog(this,
                                                "Error fetching driver details: " + ex.getMessage(),
                                                "Error", JOptionPane.ERROR_MESSAGE);
                                        return;
                                    }
                                    if (!staffName.isEmpty()) {
                                        JOptionPane.showMessageDialog(this,
                                                "Driver (Staff) Name: " + staffName + "\nMobile: " + staffMobile,
                                                "Driver Details", JOptionPane.INFORMATION_MESSAGE);
                                    } else {
                                        JOptionPane.showMessageDialog(this,
                                                "Driver details not found for this booking.",
                                                "Driver Details", JOptionPane.WARNING_MESSAGE);
                                    }
                                } else {
                                    JOptionPane.showMessageDialog(this,
                                            "No staff assigned for this booking.",
                                            "Driver Details", JOptionPane.WARNING_MESSAGE);
                                }
                            } else {
                                JOptionPane.showMessageDialog(this,
                                        "This booking is not confirmed yet.",
                                        "Driver Details", JOptionPane.WARNING_MESSAGE);
                            }
                        });
                        panel.add(bookingBtn);
                        count++;
                    }
                    if (count == 0) {
                        JLabel none = new JLabel("No bookings found.");
                        panel.add(none);
                    }
                }
            }
        } catch (Exception ex) {
            JLabel err = new JLabel("Error fetching bookings: " + ex.getMessage());
            panel.add(err);
        }

        JScrollPane scrollPane = new JScrollPane(panel);
        scrollPane.setPreferredSize(new Dimension(500, 300));
        JOptionPane.showMessageDialog(this, scrollPane, "All Bookings", JOptionPane.INFORMATION_MESSAGE);
    }
}
