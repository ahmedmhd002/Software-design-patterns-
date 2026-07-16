package ui;

import data.DataManager;
import model.User;
import util.UserFactory;

import javax.swing.*;
import java.awt.*;

public class LoginFrame extends JFrame {
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JTextField emailField;
    private JComboBox<String> roleComboBox;
    private JButton loginButton;
    private JButton registerButton;
    private JButton switchToRegisterButton;
    private JButton switchToLoginButton;
    private JPanel cardPanel;
    private CardLayout cardLayout;

    public LoginFrame() {
        setTitle("Job Portal - Login");
        setSize(500, 600); // Increased size for better spacing
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(Theme.BACKGROUND_COLOR);
        setLayout(new GridBagLayout()); // Center the card

        cardLayout = new CardLayout();
        cardPanel = new JPanel(cardLayout);
        cardPanel.setOpaque(false); // Let background show through if needed, but we'll wrap in cards

        // Wrapper to center the card
        JPanel loginWrapper = new JPanel(new GridBagLayout());
        loginWrapper.setBackground(Theme.BACKGROUND_COLOR);
        loginWrapper.add(createLoginPanel());

        JPanel registerWrapper = new JPanel(new GridBagLayout());
        registerWrapper.setBackground(Theme.BACKGROUND_COLOR);
        registerWrapper.add(createRegisterPanel());

        cardPanel.add(loginWrapper, "Login");
        cardPanel.add(registerWrapper, "Register");

        add(cardPanel);
        setVisible(true);
    }

    private JPanel createLoginPanel() {
        JPanel card = Theme.createCardPanel();
        card.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;

        JLabel titleLabel = new JLabel(" Welcome", SwingConstants.CENTER);
        Theme.styleLabel(titleLabel, Theme.HEADER_FONT, Theme.PRIMARY_COLOR);
        card.add(titleLabel, gbc);

        gbc.gridy++;
        gbc.gridwidth = 1;
        JLabel userLabel = new JLabel("Username");
        Theme.styleLabel(userLabel, Theme.BODY_FONT, Theme.TEXT_COLOR);
        card.add(userLabel, gbc);

        gbc.gridy++;
        gbc.gridwidth = 2;
        usernameField = new JTextField(20);
        Theme.styleTextField(usernameField);
        card.add(usernameField, gbc);

        gbc.gridy++;
        gbc.gridwidth = 1;
        JLabel passLabel = new JLabel("Password");
        Theme.styleLabel(passLabel, Theme.BODY_FONT, Theme.TEXT_COLOR);
        card.add(passLabel, gbc);

        gbc.gridy++;
        gbc.gridwidth = 2;
        passwordField = new JPasswordField(20);
        Theme.styleTextField(passwordField);
        card.add(passwordField, gbc);

        gbc.gridy++;
        gbc.insets = new Insets(20, 10, 10, 10); // More space before buttons
        loginButton = new JButton("Login");
        Theme.styleButton(loginButton, true);
        loginButton.addActionListener(e -> login());
        card.add(loginButton, gbc);

        gbc.gridy++;
        gbc.insets = new Insets(5, 10, 10, 10);
        switchToRegisterButton = new JButton("Create Account");
        Theme.styleButton(switchToRegisterButton, false);
        switchToRegisterButton.addActionListener(e -> cardLayout.show(cardPanel, "Register"));
        card.add(switchToRegisterButton, gbc);

        return card;
    }

    private JPanel createRegisterPanel() {
        JPanel card = Theme.createCardPanel();
        card.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;

        JLabel titleLabel = new JLabel("Create Account", SwingConstants.CENTER);
        Theme.styleLabel(titleLabel, Theme.HEADER_FONT, Theme.PRIMARY_COLOR);
        card.add(titleLabel, gbc);

        gbc.gridy++;
        gbc.gridwidth = 1;
        JLabel userLabel = new JLabel("Username");
        Theme.styleLabel(userLabel, Theme.BODY_FONT, Theme.TEXT_COLOR);
        card.add(userLabel, gbc);

        gbc.gridy++;
        gbc.gridwidth = 2;
        JTextField regUsernameField = new JTextField(20);
        Theme.styleTextField(regUsernameField);
        card.add(regUsernameField, gbc);

        gbc.gridy++;
        gbc.gridwidth = 1;
        JLabel passLabel = new JLabel("Password");
        Theme.styleLabel(passLabel, Theme.BODY_FONT, Theme.TEXT_COLOR);
        card.add(passLabel, gbc);

        gbc.gridy++;
        gbc.gridwidth = 2;
        JPasswordField regPasswordField = new JPasswordField(20);
        Theme.styleTextField(regPasswordField);
        card.add(regPasswordField, gbc);

        gbc.gridy++;
        gbc.gridwidth = 1;
        JLabel emailLabel = new JLabel("Email");
        Theme.styleLabel(emailLabel, Theme.BODY_FONT, Theme.TEXT_COLOR);
        card.add(emailLabel, gbc);

        gbc.gridy++;
        gbc.gridwidth = 2;
        emailField = new JTextField(20);
        Theme.styleTextField(emailField);
        card.add(emailField, gbc);

        gbc.gridy++;
        gbc.gridwidth = 1;
        JLabel roleLabel = new JLabel("Role");
        Theme.styleLabel(roleLabel, Theme.BODY_FONT, Theme.TEXT_COLOR);
        card.add(roleLabel, gbc);

        gbc.gridy++;
        gbc.gridwidth = 2;
        roleComboBox = new JComboBox<>(new String[] { "APPLICANT", "COMPANY" });
        Theme.styleComboBox(roleComboBox);
        card.add(roleComboBox, gbc);

        gbc.gridy++;
        gbc.insets = new Insets(20, 10, 10, 10);
        registerButton = new JButton("Register");
        Theme.styleButton(registerButton, true);
        registerButton.addActionListener(e -> {
            String username = regUsernameField.getText().trim();
            String password = new String(regPasswordField.getPassword());
            String email = emailField.getText().trim();
            String role = (String) roleComboBox.getSelectedItem();

            // Validate all fields are filled
            if (username.isEmpty() || password.isEmpty() || email.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill all fields.", "Validation Error",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Validate username format
            if (!util.ValidationUtils.isValidUsername(username)) {
                JOptionPane.showMessageDialog(this,
                        "Username must be 3-20 characters and contain only letters, numbers, and underscores.",
                        "Invalid Username", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Check if username is already taken
            if (DataManager.getInstance().isUsernameTaken(username)) {
                JOptionPane.showMessageDialog(this,
                        "This username is already taken. Please choose a different username.",
                        "Username Exists", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Validate email format
            if (!util.ValidationUtils.isValidEmail(email)) {
                JOptionPane.showMessageDialog(this,
                        "Please enter a valid email address (e.g., user@example.com).",
                        "Invalid Email", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Validate password
            if (!util.ValidationUtils.isValidPassword(password)) {
                JOptionPane.showMessageDialog(this,
                        "Password must be at least 4 characters long.",
                        "Invalid Password", JOptionPane.ERROR_MESSAGE);
                return;
            }
            // Factory pattern Usage by ahmeeeeed
            User newUser = UserFactory.createUser(role, username, password, email);
            DataManager.getInstance().registerUser(newUser);
            JOptionPane.showMessageDialog(this, "Registration successful! Please login.", "Success",
                    JOptionPane.INFORMATION_MESSAGE);
            cardLayout.show(cardPanel, "Login");
        });
        card.add(registerButton, gbc);

        gbc.gridy++;
        gbc.insets = new Insets(5, 10, 10, 10);
        switchToLoginButton = new JButton("Back to Login");
        Theme.styleButton(switchToLoginButton, false);
        switchToLoginButton.addActionListener(e -> cardLayout.show(cardPanel, "Login"));
        card.add(switchToLoginButton, gbc);

        return card;
    }

    private void login() {
        String username = usernameField.getText();
        String password = new String(passwordField.getPassword());

        User user = DataManager.getInstance().login(username, password);
        if (user != null) {
            new DashboardFrame(user);
            dispose();
        } else {
            JOptionPane.showMessageDialog(this, "Invalid username or password.");
        }
    }
}
