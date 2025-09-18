package loading;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.util.Vector;

public class sBooking extends JFrame {

    private final JTable bookingTable;
    private final DefaultTableModel tableModel;

    public sBooking() {
        setTitle("Booking Management");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 400);
        setLocationRelativeTo(null);

        String[] columns = {"ID", "Vehicle Type", "Weight", "From Location", "To Location", "From Date", "To Date", "Status"};

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        bookingTable = new JTable(tableModel);
        bookingTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(new JScrollPane(bookingTable), BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel();
        JButton refreshButton = new JButton("Refresh Bookings");
        buttonPanel.add(refreshButton);
        add(buttonPanel, BorderLayout.SOUTH);

        refreshButton.addActionListener(event -> loadBookings());

        loadBookings();

        bookingTable.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent me) {
                if (me.getClickCount() == 2 && bookingTable.getSelectedRow() != -1) {
                    int row = bookingTable.getSelectedRow();
                    int bookingId = Integer.parseInt(bookingTable.getValueAt(row, 0).toString());
                    showBookingDialog(bookingId);
                }
            }
        });
    }

    private void loadBookings() {
        try (Con con = new Con()) {
            if (!con.isConnected()) {
                JOptionPane.showMessageDialog(this, "Cannot connect to database.", "DB Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            tableModel.setRowCount(0);

            String sql = "SELECT * FROM VehicleBooking";
            try (Statement stmt = con.connection.createStatement();
                 ResultSet rs = stmt.executeQuery(sql)) {

                while (rs.next()) {
                    Vector<Object> row = new Vector<>();
                    row.add(rs.getInt("id"));
                    row.add(rs.getString("vehicleType"));
                    row.add(rs.getInt("weight"));
                    row.add(rs.getString("fromLocation"));
                    row.add(rs.getString("toLocation"));
                    row.add(rs.getString("fromDate"));
                    row.add(rs.getString("toDate"));

                    String status = rs.getString("status");
                    if (status == null || status.isEmpty()) status = "Pending";
                    row.add(status);

                    tableModel.addRow(row);
                }
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error loading bookings: " + ex.getMessage());
        }
    }

    private void showBookingDialog(int bookingId) {
        try (Con con = new Con()) {
            if (!con.isConnected()) {
                JOptionPane.showMessageDialog(this, "Cannot connect to database.", "DB Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            String sql = "SELECT * FROM VehicleBooking WHERE id = ?";
            try (PreparedStatement pstmt = con.connection.prepareStatement(sql)) {
                pstmt.setInt(1, bookingId);
                try (ResultSet rs = pstmt.executeQuery()) {
                    if (rs.next()) {
                        String vehicleType = rs.getString("vehicleType");
                        int weight = rs.getInt("weight");
                        String fromLoc = rs.getString("fromLocation");
                        String toLoc = rs.getString("toLocation");
                        String fromDate = rs.getString("fromDate");
                        String toDate = rs.getString("toDate");
                        String status = rs.getString("status");
                        if (status == null || status.isEmpty()) status = "Pending";

                        String details = "<html><b>Booking ID:</b> " + bookingId + "<br>"
                                + "<b>Vehicle Type:</b> " + vehicleType + "<br>"
                                + "<b>Weight:</b> " + weight + " kg<br>"
                                + "<b>From Location:</b> " + fromLoc + "<br>"
                                + "<b>To Location:</b> " + toLoc + "<br>"
                                + "<b>From Date:</b> " + fromDate + "<br>"
                                + "<b>To Date:</b> " + toDate + "<br>"
                                + "<b>Status:</b> " + status + "</html>";

                        JPanel panel = new JPanel(new BorderLayout(10, 10));
                        JLabel label = new JLabel(details);
                        panel.add(label, BorderLayout.CENTER);

                        JButton confirmBtn = new JButton("Confirm");
                        JButton doneBtn = new JButton("Done");
                        confirmBtn.setEnabled(!status.equalsIgnoreCase("Confirmed") && !status.equalsIgnoreCase("Done"));
                        doneBtn.setEnabled(status.equalsIgnoreCase("Confirmed"));

                        JPanel btnPanel = new JPanel();
                        btnPanel.add(confirmBtn);
                        btnPanel.add(doneBtn);

                        JButton driverDetailsBtn = null;
                        if (status.equalsIgnoreCase("Confirmed")) {
                            driverDetailsBtn = new JButton("Driver Details");
                            btnPanel.add(driverDetailsBtn);
                        }

                        panel.add(btnPanel, BorderLayout.SOUTH);

                        JDialog dialog = new JDialog(this, "Booking Details", true);
                        dialog.setContentPane(panel);
                        dialog.setSize(450, 350);
                        dialog.setLocationRelativeTo(this);

                        confirmBtn.addActionListener(e -> {
                            updateBookingStatus(bookingId, "Confirmed");
                            dialog.dispose();
                            loadBookings();
                            JOptionPane.showMessageDialog(this, "Booking confirmed!");
                        });

                        doneBtn.addActionListener(e -> {
                            updateBookingStatus(bookingId, "Done");
                            dialog.dispose();
                            loadBookings();
                            JOptionPane.showMessageDialog(this, "Booking marked as done!");
                        });

                        if (driverDetailsBtn != null) {
                            // Create final copies for lambda use
                            final String fVehicleType = vehicleType;
                            final int fWeight = weight;
                            final String fFromLoc = fromLoc;
                            final String fToLoc = toLoc;
                            final String fFromDate = fromDate;
                            final String fToDate = toDate;
                            final String fStatus = status;

                            driverDetailsBtn.addActionListener(ev -> {
                                new Booking(fVehicleType, fWeight, fFromLoc, fToLoc, fFromDate, fToDate, fStatus).setVisible(true);
                                dialog.dispose();
                            });
                        }

                        dialog.setVisible(true);
                    } else {
                        JOptionPane.showMessageDialog(this, "Booking not found.");
                    }
                }
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error loading booking: " + ex.getMessage());
        }
    }

    private void updateBookingStatus(int bookingId, String status) {
        try (Con con = new Con()) {
            if (!con.isConnected()) {
                JOptionPane.showMessageDialog(this, "Cannot connect to database.", "DB Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            String sql = "UPDATE VehicleBooking SET status = ? WHERE id = ?";
            try (PreparedStatement pstmt = con.connection.prepareStatement(sql)) {
                pstmt.setString(1, status);
                pstmt.setInt(2, bookingId);
                pstmt.executeUpdate();
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error updating status: " + ex.getMessage());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            sBooking frame = new sBooking();
            frame.setVisible(true);
        });
    }
}
