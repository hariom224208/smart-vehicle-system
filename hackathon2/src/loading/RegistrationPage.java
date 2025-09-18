package loading;

import javax.swing.*;
import java.awt.*;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class RegistrationPage extends JFrame {

    private static final String BACKGROUND_IMAGE_URL = "https://placehold.co/800x600/1e1e1e/ffffff?text=Registration+Page";

    private JTextField nameField;
    private JTextField userIdField;
    private JTextField mobileField;
    private JTextField emailField;
    private JPasswordField passwordField;

    public RegistrationPage() {
        setTitle("Registration Page");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 600);
        setLocationRelativeTo(null);
        setResizable(false);

        BackgroundPanel mainPanel = new BackgroundPanel();
        mainPanel.setLayout(new GridBagLayout());
        add(mainPanel);

        JPanel formPanel = new JPanel();
        formPanel.setOpaque(false);
        formPanel.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10,10,10,10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel titleLabel = new JLabel("Create Your Account", SwingConstants.CENTER);
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 28));
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        formPanel.add(titleLabel, gbc);

        JLabel nameLabel = new JLabel("Name:");
        styleLabel(nameLabel);
        gbc.gridy = 1; gbc.gridwidth = 1; gbc.gridx = 0; gbc.anchor = GridBagConstraints.WEST;
        formPanel.add(nameLabel, gbc);
        nameField = new JTextField(20);
        gbc.gridx = 1;
        formPanel.add(nameField, gbc);

        JLabel userIdLabel = new JLabel("User ID:");
        styleLabel(userIdLabel);
        gbc.gridy = 2; gbc.gridx = 0;
        formPanel.add(userIdLabel, gbc);
        userIdField = new JTextField(20);
        gbc.gridx = 1;
        formPanel.add(userIdField, gbc);

        JLabel mobileLabel = new JLabel("Mobile No:");
        styleLabel(mobileLabel);
        gbc.gridy = 3; gbc.gridx = 0;
        formPanel.add(mobileLabel, gbc);
        mobileField = new JTextField(20);
        gbc.gridx = 1;
        formPanel.add(mobileField, gbc);

        JLabel emailLabel = new JLabel("Email:");
        styleLabel(emailLabel);
        gbc.gridy = 4; gbc.gridx = 0;
        formPanel.add(emailLabel, gbc);
        emailField = new JTextField(20);
        gbc.gridx = 1;
        formPanel.add(emailField, gbc);

        JLabel passwordLabel = new JLabel("Password:");
        styleLabel(passwordLabel);
        gbc.gridy = 5; gbc.gridx = 0;
        formPanel.add(passwordLabel, gbc);
        passwordField = new JPasswordField(20);
        gbc.gridx = 1;
        formPanel.add(passwordField, gbc);

        JPanel buttonPanel = new JPanel(new GridLayout(1, 2, 20, 0));
        buttonPanel.setOpaque(false);
        gbc.gridy = 6; gbc.gridx = 0; gbc.gridwidth = 2; gbc.insets = new Insets(20,0,0,0);
        formPanel.add(buttonPanel, gbc);

        JButton backButton = new JButton("Back");
        styleButton(backButton);
        JButton nextButton = new JButton("Next");
        styleButton(nextButton);

        buttonPanel.add(backButton);
        buttonPanel.add(nextButton);

        mainPanel.add(formPanel);

        backButton.addActionListener(e -> {
            UserLogin userLogin = new UserLogin();
            userLogin.setVisible(true);
            this.dispose();
        });

        nextButton.addActionListener(e -> {
            String name = nameField.getText().trim();
            String userId = userIdField.getText().trim();
            String mobile = mobileField.getText().trim();
            String email = emailField.getText().trim();
            String password = new String(passwordField.getPassword());

            if(name.isEmpty() || userId.isEmpty() || mobile.isEmpty() || email.isEmpty() || password.isEmpty()){
                JOptionPane.showMessageDialog(this, "All fields are required.", "Error", JOptionPane.WARNING_MESSAGE);
                return;
            }

            if(!mobile.matches("\\d{10}")){
                JOptionPane.showMessageDialog(this, "Mobile number must be exactly 10 digits.", "Validation Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if(!email.endsWith("@gmail.com")){
                JOptionPane.showMessageDialog(this, "Email must end with @gmail.com.", "Validation Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            try {
                insertRegistration(name, userId, Long.parseLong(mobile), email, password);
                JOptionPane.showMessageDialog(this, "Registration Successful!", "Success", JOptionPane.INFORMATION_MESSAGE);

                VehicleBooking vehicleBooking = new VehicleBooking();
                vehicleBooking.setVisible(true);
                this.dispose();

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
    }

    private void insertRegistration(String name, String userId, long mobile, String email, String password) throws SQLException {
        Con con = new Con();
        if (con.connection == null) {
            throw new SQLException("Unable to establish database connection.");
        }
        PreparedStatement pstmt = null;
        String sql = "INSERT INTO RegistrationPage (name, userid, mobilenumber, emailid, password) VALUES (?, ?, ?, ?, ?)";

        try {
            pstmt = con.connection.prepareStatement(sql);
            pstmt.setString(1, name);
            pstmt.setString(2, userId);
            pstmt.setLong(3, mobile);
            pstmt.setString(4, email);
            pstmt.setString(5, password);

            pstmt.executeUpdate();
        } finally {
            if (pstmt != null) pstmt.close();
            if (con.connection != null) con.connection.close();
        }
    }

    private void styleLabel(JLabel label) {
        label.setForeground(Color.WHITE);
        label.setFont(new Font("Arial", Font.PLAIN, 16));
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
            if(backgroundImage != null){
                g.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            RegistrationPage app = new RegistrationPage();
            app.setVisible(true);
        });
    }
}
