package Client.gui;

import Client.ClientMain;
import Client.Request;
import Client.Response;


import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

/**
 * LoginScreen - GUI for user login
 * <p>
 * This screen allows users to log in with their ID or go
 * to a registration screen
 *
 * @author Jack McCormick mccorm98
 * @version 3.0
 */
public class LoginScreen extends JFrame implements LoginScreenInterface {

    private ClientMain client;
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JButton loginButton;
    private JButton registerButton;
    private JLabel statusLabel;

    /**
     * Constructs a LoginScreen with the client connection.
     *
     * @param client the ClientMain used to communicate with the server
     */
    public LoginScreen(ClientMain client) {
        this.client = client;
        initializeComponents();
    }

    /**
     * Initializes and arranges all GUI components.
     */
    private void initializeComponents() {
        setTitle("Restaurant Reservation System - Login");
        setSize(400, 300);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        Container content = getContentPane();
        content.setLayout(new BorderLayout());

        // Title
        JLabel titleLabel = new JLabel("Welcome", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        content.add(titleLabel, BorderLayout.NORTH);

        // Panel
        JPanel formPanel = new JPanel();
        formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));

        // Username
        JPanel usernamePanel = new JPanel();
        usernamePanel.add(new JLabel("Username:"));
        usernameField = new JTextField(15);
        usernamePanel.add(usernameField);
        formPanel.add(usernamePanel);

        // Password
        JPanel passwordPanel = new JPanel();
        passwordPanel.add(new JLabel("Password:"));
        passwordField = new JPasswordField(15);
        passwordPanel.add(passwordField);
        formPanel.add(passwordPanel);

        // Status label
        statusLabel = new JLabel(" ", SwingConstants.CENTER);
        formPanel.add(statusLabel);

        // Buttons
        JPanel buttonPanel = new JPanel();
        loginButton = new JButton("Login");
        registerButton = new JButton("Create/Delete Account");
        buttonPanel.add(loginButton);
        buttonPanel.add(registerButton);
        formPanel.add(buttonPanel);

        content.add(formPanel, BorderLayout.CENTER);

        // action listeners
        loginButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                handleLogin();
            }
        });

        registerButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                handleRegister();
            }
        });

        // Enter key listener
        passwordField.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                handleLogin();
            }
        });
    }


    /**
     * Handles the login button action.
     * Checks input and sends login request to server.
     */
    private void handleLogin() {
        String username = usernameField.getText().trim();
        String password = passwordField.getText().trim();

        if (username.isEmpty() || password.isEmpty()) {
            statusLabel.setText("One or more fields are empty");
            return;
        }

        loginButton.setEnabled(false);
        statusLabel.setText("Logging in . . .");

        Request loginRequest = new Request("LOGIN");
        loginRequest.setUsername(username);
        loginRequest.setPassword(password);

        Response loginResponse = client.sendRequest(loginRequest);

        if (loginResponse.isSuccess()) {
            statusLabel.setText("Login Successful");
            boolean adminAccess = loginResponse.getMessage() != null
                    && loginResponse.getMessage().contains("Admin access granted");
            System.out.println(loginResponse.getMessage());
            loginButton.setEnabled(true);
            if (!adminAccess) {
                HomeScreen homeScreen = new HomeScreen(client, username, adminAccess, this);
                homeScreen.setVisible(true);
            } else {
                AdminView adminView = new AdminView(client, username, this);
                adminView.setVisible(true);
            }
            setVisible((false));
        } else {
            statusLabel.setText("Login Failed");
            loginButton.setEnabled(true);

            usernameField.setText("");
            passwordField.setText("");
        }
    }

    /**
     * Handles the register button action.
     * Opens the registration screen.
     */
    private void handleRegister() {
        new Registration(client, this).setVisible(true);
        setVisible(false);
    }

    /**
     * Shows the login screen again after logout from HomeScreen.
     * Resets the form for a fresh entry.
     */
    public void showLoginFromHome() {
        usernameField.setText("");
        passwordField.setText("");
        statusLabel.setText(" ");
        loginButton.setEnabled(true);
        setVisible(true);
    }
}
