package loading;

import javax.swing.*;
import java.awt.*;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class forgetStaff extends JFrame {

    private static final String BACKGROUND_IMAGE_URL = "https://placehold.co/800x600/1e1e1e/ffffff?text=Forget+Password";

    private JTextField mobileField;
    private JTextField emailField;
    private JPasswordField newPasswordField;

    public forgetStaff() {
        setTitle("Forgot Password");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 600);
        setLocationRelativeTo(null);
        setResizable(false);

        BackgroundPanel mainPanel = new BackgroundPanel();
        mainPanel.setLayout(new GridBagLayout());
        add(mainPanel);

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel titleLabel = new JLabel("sForgot Password", SwingConstants.CENTER);
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 28));
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        formPanel.add(titleLabel, gbc);

        JLabel mobileLabel = new JLabel("Mobile No:");
        mobileLabel.setForeground(Color.WHITE);
        mobileLabel.setFont(new Font("Arial", Font.PLAIN, 16));
        gbc.gridy = 1; gbc.gridwidth = 1; gbc.anchor = GridBagConstraints.WEST; gbc.gridx = 0;
        formPanel.add(mobileLabel, gbc);

        mobileField = new JTextField(20);
        gbc.gridx = 1;
        formPanel.add(mobileField, gbc);

        JLabel emailLabel = new JLabel("Email:");
        emailLabel.setForeground(Color.WHITE);
        emailLabel.setFont(new Font("Arial", Font.PLAIN, 16));
        gbc.gridx = 0; gbc.gridy = 2;
        formPanel.add(emailLabel, gbc);

        emailField = new JTextField(20);
        gbc.gridx = 1;
        formPanel.add(emailField, gbc);

        JLabel newPasswordLabel = new JLabel("New Password:");
        newPasswordLabel.setForeground(Color.WHITE);
        newPasswordLabel.setFont(new Font("Arial", Font.PLAIN, 16));
        gbc.gridx = 0; gbc.gridy = 3;
        formPanel.add(newPasswordLabel, gbc);

        newPasswordField = new JPasswordField(20);
        gbc.gridx = 1;
        formPanel.add(newPasswordField, gbc);

        JPanel buttonPanel = new JPanel(new GridLayout(1, 2, 20, 0));
        buttonPanel.setOpaque(false);
        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2; gbc.insets = new Insets(20, 0, 0, 0);
        formPanel.add(buttonPanel, gbc);

        JButton backButton = new JButton("Back");
        styleButton(backButton);
        JButton nextButton = new JButton("Next");
        styleButton(nextButton);

        buttonPanel.add(backButton);
        buttonPanel.add(nextButton);

        mainPanel.add(formPanel);

        backButton.addActionListener(e -> {
            staffLogin loginPage = new staffLogin();
            loginPage.setVisible(true);
            this.dispose();
        });

        nextButton.addActionListener(e -> {
            String mobile = mobileField.getText().trim();
            String email = emailField.getText().trim();
            String newPass = new String(newPasswordField.getPassword()).trim();

            if (mobile.isEmpty() || email.isEmpty() || newPass.isEmpty()) {
                JOptionPane.showMessageDialog(this, "All fields are required.", "Input Error", JOptionPane.WARNING_MESSAGE);
                return;
            }

            if (!mobile.matches("\\d{10}")) {
                JOptionPane.showMessageDialog(this, "Mobile number must be exactly 10 digits.", "Validation Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (!email.endsWith("@gmail.com")) {
                JOptionPane.showMessageDialog(this, "Email must end with @gmail.com.", "Validation Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Verify user exists and update password
            try (Con con = new Con()) {
                if (!con.isConnected()) {
                    JOptionPane.showMessageDialog(this, "Cannot connect to database.", "Database Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                String checkSql = "SELECT * FROM sRegistrationPage WHERE mobilenumber = ? AND emailid = ?";
                PreparedStatement checkStmt = con.connection.prepareStatement(checkSql);
                checkStmt.setLong(1, Long.parseLong(mobile));
                checkStmt.setString(2, email);
                ResultSet rs = checkStmt.executeQuery();

                if (rs.next()) {
                    // User exists, update password
                    String updateSql = "UPDATE sRegistrationPage SET password = ? WHERE mobilenumber = ? AND emailid = ?";
                    PreparedStatement updateStmt = con.connection.prepareStatement(updateSql);
                    updateStmt.setString(1, newPass);
                    updateStmt.setLong(2, Long.parseLong(mobile));
                    updateStmt.setString(3, email);
                    int updatedRows = updateStmt.executeUpdate();
                    updateStmt.close();

                    if (updatedRows > 0) {
                        JOptionPane.showMessageDialog(this, "Password changed successfully! Please login with your new password.");
                        staffLogin loginPage = new staffLogin();
                        loginPage.setVisible(true);
                        this.dispose();
                    } else {
                        JOptionPane.showMessageDialog(this, "Failed to update password. Please try again.");
                    }
                } else {
                    JOptionPane.showMessageDialog(this, "User with given mobile number and email does not exist.");
                }

                rs.close();
                checkStmt.close();
                con.connection.close();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                ex.printStackTrace();
            }
        });
    }

    private void styleButton(JButton button) {
        button.setBackground(new Color(50, 150, 250));
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Arial", Font.BOLD, 14));
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(25, 120, 200), 1, true),
                BorderFactory.createEmptyBorder(10, 20, 10, 20)
        ));
    }

    class BackgroundPanel extends JPanel {
        private Image backgroundImage;

        public BackgroundPanel() {
            try {
                backgroundImage = new ImageIcon(new java.net.URL(BACKGROUND_IMAGE_URL)).getImage();
            } catch (Exception e) {
                System.err.println("Failed to load background image.");
            }
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (backgroundImage != null) {
                g.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            forgetStaff app = new forgetStaff();
            app.setVisible(true);
        });
    }
}
