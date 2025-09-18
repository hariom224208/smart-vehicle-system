package loading;

import javax.swing.*;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class UserLogin extends JFrame {

    private static final String BACKGROUND_IMAGE_URL = "https://placehold.co/800x600/1e1e1e/ffffff?text=Login+Screen";

    private JTextField usernameField;
    private JPasswordField passwordField;

    public UserLogin() {
        setTitle("Login Application");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 600);
        setLocationRelativeTo(null);
        setResizable(false);

        BackgroundPanel mainPanel = new BackgroundPanel();
        mainPanel.setLayout(new GridBagLayout());
        add(mainPanel);

        JPanel loginPanel = new JPanel();
        loginPanel.setOpaque(false);
        loginPanel.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel titleLabel = new JLabel("Welcome", SwingConstants.CENTER);
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 28));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        loginPanel.add(titleLabel, gbc);

        JLabel usernameLabel = new JLabel("User ID or Mobile No:");
        usernameLabel.setForeground(Color.WHITE);
        usernameLabel.setFont(new Font("Arial", Font.PLAIN, 16));
        gbc.gridy = 1;
        gbc.gridwidth = 1;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.gridx = 0;
        loginPanel.add(usernameLabel, gbc);

        usernameField = new JTextField(20);
        gbc.gridx = 1;
        loginPanel.add(usernameField, gbc);

        JLabel passwordLabel = new JLabel("Password:");
        passwordLabel.setForeground(Color.WHITE);
        passwordLabel.setFont(new Font("Arial", Font.PLAIN, 16));
        gbc.gridx = 0;
        gbc.gridy = 2;
        loginPanel.add(passwordLabel, gbc);

        passwordField = new JPasswordField(20);
        gbc.gridx = 1;
        loginPanel.add(passwordField, gbc);

        JPanel buttonPanel = new JPanel(new GridLayout(2, 2, 10, 10));
        buttonPanel.setOpaque(false);
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(20, 0, 0, 0);
        loginPanel.add(buttonPanel, gbc);

        JButton loginButton = new JButton("Login");
        styleButton(loginButton);
        JButton signUpButton = new JButton("Sign Up");
        styleButton(signUpButton);
        JButton forgotPasswordButton = new JButton("Forgot Password");
        styleButton(forgotPasswordButton);
        JButton backButton = new JButton("Back");
        styleButton(backButton);

        buttonPanel.add(loginButton);
        buttonPanel.add(signUpButton);
        buttonPanel.add(forgotPasswordButton);
        buttonPanel.add(backButton);

        mainPanel.add(loginPanel);

        // Action on Login button - validate DB credentials
        loginButton.addActionListener(e -> {
            String userInput = usernameField.getText().trim();
            String passwordInput = new String(passwordField.getPassword());

            if (userInput.isEmpty() || passwordInput.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please enter both username/mobile and password.", "Input Error", JOptionPane.WARNING_MESSAGE);
                return;
            }

            try {
                Con con = new Con();
                String sql = "SELECT * FROM RegistrationPage WHERE (userid = ? OR mobilenumber = ?) AND password = ?";
                PreparedStatement pstmt = con.connection.prepareStatement(sql);

                pstmt.setString(1, userInput);

                // For mobilenumber compare, convert input to long only if numeric and length 10, else set impossible number (0)
                long mobileNum = 0;
                if (userInput.matches("\\d{10}")) {
                    mobileNum = Long.parseLong(userInput);
                }
                pstmt.setLong(2, mobileNum);

                pstmt.setString(3, passwordInput);

                ResultSet rs = pstmt.executeQuery();

                if (rs.next()) {
                    // Credentials matched, open VehicleBooking window
                    VehicleBooking vb = new VehicleBooking();
                    vb.setVisible(true);
                    con.connection.close();
                    this.dispose();
                } else {
                    JOptionPane.showMessageDialog(this, "Invalid UserID/Mobile Number or Password.", "Login Failed", JOptionPane.ERROR_MESSAGE);
                }
                pstmt.close();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                ex.printStackTrace();
            }
        });

        // Action on Sign Up button opens RegistrationPage
        signUpButton.addActionListener(e -> {
            RegistrationPage regPage = new RegistrationPage();
            regPage.setVisible(true);
            this.dispose();
        });

        // Action on Forgot Password button opens forgetUser page
        forgotPasswordButton.addActionListener(e -> {
            forgetUser forget = new forgetUser();
            forget.setVisible(true);
            this.dispose();
        });

        // Action on Back button opens LoginApp page
        backButton.addActionListener(e -> {
            LoginApp loginApp = new LoginApp();
            loginApp.setVisible(true);
            this.dispose();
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
                e.printStackTrace();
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

  //  private static final String BACKGROUND_IMAGE_URL = "https://placehold.co/800x600/1e1e1e/ffffff?text=Login+Screen";
  public static void main(String[] args) {
      SwingUtilities.invokeLater(() -> {
          UserLogin app = new UserLogin();
          app.setVisible(true);
      });
  }

}
