package com.mycompany.rentalcarapp;

import java.awt.*;
import java.util.regex.Pattern;
import javax.swing.*;

public class RentalCarApp {
    private static final int FRAME_WIDTH = 800;
    private static final int FRAME_HEIGHT = 600;
    // Demo password for the admin dashboard. A real app would store a hashed password.
    private static final String ADMIN_PASSWORD = "admin123";

    public static void main(String[] args) {
        SwingUtilities.invokeLater(RentalCarApp::new);
    }

    public RentalCarApp() {
        createMainPage();
    }

    private void createMainPage() {
        JFrame mainFrame = new JFrame("Car Rental");
        setupFrame(mainFrame);

        JPanel contentPanel = new JPanel();
        contentPanel.add(new JLabel("Welcome to the Car Rental App! Click the profile icon to log in."));
        mainFrame.add(contentPanel, BorderLayout.CENTER);

        // Scale the image down to the button size
        Image profileImage = new ImageIcon("images/hero_offroad.jpg").getImage()
                .getScaledInstance(40, 40, Image.SCALE_SMOOTH);
        JButton profileButton = new JButton(new ImageIcon(profileImage));
        profileButton.setToolTipText("Login / Sign Up");
        profileButton.setPreferredSize(new Dimension(40, 40));
        profileButton.setFocusPainted(false);
        profileButton.setBorder(BorderFactory.createEmptyBorder());
        profileButton.addActionListener(e -> {
            mainFrame.setVisible(false);
            createAuthPage(mainFrame);
        });

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        topPanel.add(profileButton);
        mainFrame.add(topPanel, BorderLayout.NORTH);

        mainFrame.setVisible(true);
    }

    private void createAuthPage(JFrame mainFrame) {
        JFrame authFrame = new JFrame("Login");
        setupFrame(authFrame);

        JPanel centerPanel = new JPanel();
        centerPanel.setLayout(new BoxLayout(centerPanel, BoxLayout.Y_AXIS));

        JLabel titleLabel = new JLabel("Login or Sign Up");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        centerPanel.add(titleLabel);
        centerPanel.add(Box.createRigidArea(new Dimension(0, 20)));

        JTextField emailField = createTextField("Email");
        JPasswordField passwordField = createPasswordField("Password");

        centerPanel.add(emailField);
        centerPanel.add(passwordField);
        centerPanel.add(Box.createRigidArea(new Dimension(0, 20)));

        JButton loginButton = new JButton("Login");
        JButton signupButton = new JButton("Sign Up");
        JButton adminLoginButton = new JButton("Admin Login");
        JPanel buttonPanel = new JPanel();
        buttonPanel.add(loginButton);
        buttonPanel.add(signupButton);
        buttonPanel.add(adminLoginButton);
        centerPanel.add(buttonPanel);

        authFrame.add(centerPanel, BorderLayout.CENTER);

        JButton backButton = new JButton("Back");
        backButton.addActionListener(e -> {
            authFrame.dispose();
            mainFrame.setVisible(true);
        });
        authFrame.add(backButton, BorderLayout.SOUTH);

        loginButton.addActionListener(e -> {
            String email = emailField.getText().trim();
            String password = new String(passwordField.getPassword());

            if (email.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(authFrame, "Email or password cannot be empty.", "Error", JOptionPane.ERROR_MESSAGE);
            } else if (!DataStore.checkLogin(email, password)) {
                JOptionPane.showMessageDialog(authFrame, "Wrong email or password. New user? Click Sign Up.", "Error", JOptionPane.ERROR_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(authFrame, "Login Successful!", "Success", JOptionPane.INFORMATION_MESSAGE);
                authFrame.dispose();
                mainFrame.dispose();
                new CustomerDashboard(email.toLowerCase());
            }
        });

        signupButton.addActionListener(e -> {
            authFrame.setVisible(false);
            createSignupPage(authFrame, mainFrame);
        });

        adminLoginButton.addActionListener(e -> {
            String adminPassword = JOptionPane.showInputDialog(authFrame, "Enter Admin Password:");
            if (adminPassword == null) {
                return; // cancelled
            }
            if (ADMIN_PASSWORD.equals(adminPassword)) {
                new AdminDashboard();
            } else {
                JOptionPane.showMessageDialog(authFrame, "Invalid Admin Password.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        authFrame.setVisible(true);
    }

    private void createSignupPage(JFrame authFrame, JFrame mainFrame) {
        JFrame signupFrame = new JFrame("Sign Up");
        setupFrame(signupFrame);

        JPanel centerPanel = new JPanel();
        centerPanel.setLayout(new BoxLayout(centerPanel, BoxLayout.Y_AXIS));

        JLabel titleLabel = new JLabel("Sign Up");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        centerPanel.add(titleLabel);
        centerPanel.add(Box.createRigidArea(new Dimension(0, 20)));

        JTextField emailField = createTextField("Email");
        JPasswordField passwordField = createPasswordField("Password");
        JPasswordField confirmPasswordField = createPasswordField("Confirm Password");

        centerPanel.add(emailField);
        centerPanel.add(passwordField);
        centerPanel.add(confirmPasswordField);
        centerPanel.add(Box.createRigidArea(new Dimension(0, 20)));

        JButton submitButton = new JButton("Sign Up");
        centerPanel.add(submitButton);

        signupFrame.add(centerPanel, BorderLayout.CENTER);

        JButton backButton = new JButton("Back");
        backButton.addActionListener(e -> {
            signupFrame.dispose();
            authFrame.setVisible(true);
        });
        signupFrame.add(backButton, BorderLayout.SOUTH);

        submitButton.addActionListener(e -> {
            String email = emailField.getText().trim();
            String password = new String(passwordField.getPassword());
            String confirmPassword = new String(confirmPasswordField.getPassword());

            if (!isValidEmail(email)) {
                JOptionPane.showMessageDialog(signupFrame, "Invalid email format.", "Error", JOptionPane.ERROR_MESSAGE);
            } else if (DataStore.accountExists(email)) {
                JOptionPane.showMessageDialog(signupFrame, "An account with this email already exists.", "Error", JOptionPane.ERROR_MESSAGE);
            } else if (password.isEmpty() || confirmPassword.isEmpty()) {
                JOptionPane.showMessageDialog(signupFrame, "Password cannot be empty.", "Error", JOptionPane.ERROR_MESSAGE);
            } else if (password.length() < 8) {
                JOptionPane.showMessageDialog(signupFrame, "Password must be at least 8 characters long.", "Error", JOptionPane.ERROR_MESSAGE);
            } else if (!password.equals(confirmPassword)) {
                JOptionPane.showMessageDialog(signupFrame, "Passwords do not match.", "Error", JOptionPane.ERROR_MESSAGE);
            } else {
                DataStore.addAccount(email, password);
                JOptionPane.showMessageDialog(signupFrame, "Sign Up Successful!", "Success", JOptionPane.INFORMATION_MESSAGE);
                signupFrame.dispose();
                authFrame.dispose();
                mainFrame.dispose();
                new CustomerDashboard(email.toLowerCase());
            }
        });

        signupFrame.setVisible(true);
    }

    private JTextField createTextField(String placeholder) {
        JTextField textField = new JTextField();
        textField.setMaximumSize(new Dimension(400, 40));
        textField.setBorder(BorderFactory.createTitledBorder(placeholder));
        return textField;
    }

    private JPasswordField createPasswordField(String placeholder) {
        JPasswordField passwordField = new JPasswordField();
        passwordField.setMaximumSize(new Dimension(400, 40));
        passwordField.setBorder(BorderFactory.createTitledBorder(placeholder));
        return passwordField;
    }

    private boolean isValidEmail(String email) {
        String emailRegex = "^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$";
        return Pattern.matches(emailRegex, email);
    }

    private void setupFrame(JFrame frame) {
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(FRAME_WIDTH, FRAME_HEIGHT);
        frame.setLocationRelativeTo(null);
        frame.setLayout(new BorderLayout());
    }
}
