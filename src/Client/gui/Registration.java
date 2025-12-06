package Client.gui;

import Client.ClientMain;
import Client.Request;
import Client.Response;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

/**
 * Registration - GUI for registering users
 * <p>
 * User will create a new account with username, password, and email
 * User can delete account is one is already in the system
 *
 * @author Jack McCormick mccorm98
 * @version 3.0
 */

public class Registration extends JFrame implements RegistrationInterface {
    private ClientMain client;
    private LoginScreen loginScreen;
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JPasswordField confirmPasswordField;
    private JTextField emailField;
    private JTextField creditCardField;
    private JButton registerButton;
    private JButton deleteButton;
    private JButton backButton;
    private JLabel statusLabel;


    /**
     * Constructs the Registration GUI and initializes all necessary components.
     *
     * @param client      the ClientMain  used for sending requests to the server
     * @param loginScreen the login screen
     */
    public Registration(ClientMain client, LoginScreen loginScreen) {
        this.client = client;
        this.loginScreen = loginScreen;
        initalizeComponents();
    }

    /**
     * Initializes all GUI components.
     */
    private void initalizeComponents() {
        setTitle("Restaurant Reservation System - Register/Delete");
        setSize(400, 450);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        Container content = getContentPane();
        content.setLayout(new BorderLayout());

        JLabel titleLabel = new JLabel("Create or Delete Account", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        content.add(titleLabel, BorderLayout.NORTH);

        JPanel formPanel = new JPanel();
        formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));

        JPanel usernamePanel = new JPanel();
        usernamePanel.add(new JLabel("Username:"));
        usernameField = new JTextField(15);
        usernamePanel.add(usernameField);
        formPanel.add(usernamePanel);

        JPanel passwordPanel = new JPanel();
        passwordPanel.add(new JLabel("Password:"));
        passwordField = new JPasswordField(15);
        passwordPanel.add(passwordField);
        formPanel.add(passwordPanel);

        JPanel confirmPasswordPanel = new JPanel();
        confirmPasswordPanel.add(new JLabel("Confirm Password:"));
        confirmPasswordField = new JPasswordField(15);
        confirmPasswordPanel.add(confirmPasswordField);
        formPanel.add(confirmPasswordPanel);

        JPanel emailPanel = new JPanel();
        emailPanel.add(new JLabel("Email:"));
        emailField = new JTextField(15);
        emailPanel.add(emailField);
        formPanel.add(emailPanel);

        JPanel creditCardPanel = new JPanel();
        creditCardPanel.add(new JLabel("Credit Card:"));
        creditCardField = new JTextField(15);
        creditCardPanel.add(creditCardField);
        formPanel.add(creditCardPanel);

        statusLabel = new JLabel(" ", SwingConstants.CENTER);
        formPanel.add(statusLabel);

        JPanel buttonPanel = new JPanel();
        registerButton = new JButton("Register");
        deleteButton = new JButton("Delete Account");
        backButton = new JButton("Back to Login");
        buttonPanel.add(registerButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(backButton);
        formPanel.add(buttonPanel);

        content.add(formPanel, BorderLayout.CENTER);

        registerButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                handleRegister();
            }
        });

        deleteButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                handleDelete();
            }
        });

        backButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                handleBack();
            }
        });
    }

    /**
     * Handles the registration process for a new user.
     */
    private void handleRegister() {
        String username = usernameField.getText().trim();
        String password = passwordField.getText().trim();
        String confirmPassword = confirmPasswordField.getText().trim();
        String email = emailField.getText().trim();
        String creditCard = creditCardField.getText().trim();

        if (username.isEmpty() || password.isEmpty() || email.isEmpty() || creditCard.isEmpty()) {
            statusLabel.setText("Please fill in all fields");
            return;
        }

        if (!password.equals(confirmPassword)) {
            statusLabel.setText("Passwords do not match");
            passwordField.setText("");
            confirmPasswordField.setText("");
            return;
        }

        registerButton.setEnabled(false);
        statusLabel.setText("Creating account . . .");

        Request registerReq = new Request("REGISTER");
        registerReq.setUsername(username);
        registerReq.setPassword(password);
        registerReq.setEmail(email);
        registerReq.setCreditCard(creditCard);

        Response registerRes = client.sendRequest(registerReq);

        if (registerRes.isSuccess()) {
            statusLabel.setText("Registration successful!");

            loginScreen.setVisible(true);
            dispose();
        } else {
            statusLabel.setText("Registration failed");
            registerButton.setEnabled(true);
        }
    }


    /**
     * Handles the account deletion process.
     * <p>
     * This method verifies that a username and password are provided,
     * asks the user to confirm deletion, sends a delete request to the server.
     *
     */
    private void handleDelete() {
        String username = usernameField.getText().trim();
        String password = passwordField.getText().trim();

        if (username.isEmpty() || password.isEmpty()) {
            statusLabel.setText("Enter username and password");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete this account?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        deleteButton.setEnabled(false);
        statusLabel.setText("Deleting account . . .");

        Request deleteReq = new Request("DELETE_USER");
        deleteReq.setUsername(username);
        deleteReq.setPassword(password);

        Response deleteRes = client.sendRequest(deleteReq);

        if (deleteRes.isSuccess()) {
            statusLabel.setText("Account deleted");

            JOptionPane.showMessageDialog(this,
                    "Account deleted successfully.",
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE);

            loginScreen.setVisible(true);
            dispose();
        } else {
            statusLabel.setText("Delete failed");
            deleteButton.setEnabled(true);
        }
    }

    /**
     * Handles navigation back to the login screen.
     */
    public void handleBack() {
        loginScreen.setVisible(true);
        dispose();
    }


}
