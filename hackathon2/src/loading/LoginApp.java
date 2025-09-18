package loading;

import javax.swing.*;
import java.awt.*;

public class LoginApp extends JFrame {

    public LoginApp() {
        setTitle("Login Application");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); 
        setSize(800, 600);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBackground(Color.DARK_GRAY);
        add(mainPanel);

        JPanel loginPanel = new JPanel();
        loginPanel.setOpaque(false);
        loginPanel.setLayout(new BorderLayout(0, 30));

        JLabel titleLabel = new JLabel("Welcome to the Login Portal", SwingConstants.CENTER);
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));

        JPanel buttonPanel = new JPanel(new GridLayout(2, 1, 0, 15));
        buttonPanel.setOpaque(false);

        JButton staffLoginButton = new JButton("Staff Login");
        styleButton(staffLoginButton);

        JButton userLoginButton = new JButton("User Login");
        styleButton(userLoginButton);

        buttonPanel.add(staffLoginButton);
        buttonPanel.add(userLoginButton);

        loginPanel.add(titleLabel, BorderLayout.NORTH);
        loginPanel.add(buttonPanel, BorderLayout.CENTER);

        mainPanel.add(loginPanel);

        // Action: open your external staffLogin JFrame
        staffLoginButton.addActionListener(e -> {
            try {
                Class<?> staffClass = Class.forName("loading.staffLogin");
                JFrame staffFrame = (JFrame) staffClass.getDeclaredConstructor().newInstance();
                staffFrame.setVisible(true);
                this.dispose();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error opening Staff Login: " + ex.getMessage());
            }
        });

        // Action: open your external UserLogin JFrame
        userLoginButton.addActionListener(e -> {
            try {
                Class<?> userClass = Class.forName("loading.UserLogin");
                JFrame userFrame = (JFrame) userClass.getDeclaredConstructor().newInstance();
                userFrame.setVisible(true);
                this.dispose();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error opening User Login: " + ex.getMessage());
            }
        });
    }

    private void styleButton(JButton button) {
        button.setBackground(new Color(50, 150, 250));
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Arial", Font.BOLD, 18));
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(10, 25, 10, 25));
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(25, 120, 200), 1, true),
                BorderFactory.createEmptyBorder(10, 25, 10, 25)
        ));
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            LoginApp app = new LoginApp();
            app.setVisible(true);
        });
    }
}
