package Client.gui;

import Client.ClientMain;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.Arrays;

import Client.Request;
import Client.Response;

/**
 * HomeScreen - Landing page after login.
 * <p>
 * Displays quick navigation plus real-time table availability
 * and reservations for the logged-in user.
 *
 * @author Srreyansh Sethi sethi64
 * @version 3.0
 */
public class HomeScreen extends JFrame {

    private final ClientMain client;
    private final String username;
    private final boolean isAdmin;
    private final LoginScreen loginScreen;

    /**
     * Constructs the HomeScreen for the logged-in user.
     * <p>
     * Initializes the frame
     *
     * @param client      The client object
     * @param username    The username of the user who logged in
     * @param isAdmin     Admin or not
     * @param loginScreen The login object
     */
    public HomeScreen(ClientMain client, String username, boolean isAdmin, LoginScreen loginScreen) {
        super("Reservation System");
        this.client = client;
        this.username = username;
        this.isAdmin = isAdmin;
        this.loginScreen = loginScreen;

        if (SwingUtilities.isEventDispatchThread()) {
            buildUi();
        } else {
            SwingUtilities.invokeLater(new Runnable() {
                @Override
                public void run() {
                    buildUi();
                }
            });
        }
    }

    /**
     * Builds a small JFrame with a welcome label and vertical buttons.
     */
    private void buildUi() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(400, 300);
        setLocationRelativeTo(null);

        JPanel rootPanel = new JPanel(new BorderLayout());
        JLabel welcomeLabel = new JLabel("Welcome, " + username, SwingConstants.CENTER);
        welcomeLabel.setFont(new Font("Arial", Font.BOLD, 20));
        rootPanel.add(welcomeLabel, BorderLayout.NORTH);

        JPanel buttonPanel = new JPanel(new GridLayout(0, 1, 10, 10));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40));

        buttonPanel.add(createButton("Manage Reservations", new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new SeatingChartView(client, username);
            }
        }));

        buttonPanel.add(createButton("Cancel Reservation", new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleCancelReservation();
            }
        }));

        buttonPanel.add(createButton("Log Out", new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleLogout();
            }
        }));

        rootPanel.add(buttonPanel, BorderLayout.CENTER);
        setContentPane(rootPanel);
        setVisible(true);
    }

    /**
     * Creates a styled JButton with the given text and ActionListener
     *
     * @param text     The button label
     * @param listener The listener to invoke
     * @return A fully constructed JButton.
     */
    private JButton createButton(String text, ActionListener listener) {
        JButton button = new JButton(text);
        button.setFont(new Font("Arial", Font.PLAIN, 16));
        button.addActionListener(listener);
        return button;
    }

    /**
     * Displays a Message
     *
     * @param message The message to display
     */
    private void showSimpleMessage(String message) {
        JOptionPane.showMessageDialog(this, message, "Information", JOptionPane.INFORMATION_MESSAGE);
    }

    /**
     * Logs out and returns to the login screen if one is available.
     */
    private void handleLogout() {
        JOptionPane.showMessageDialog(this, "Logging out...", "Goodbye", JOptionPane.INFORMATION_MESSAGE);
        setVisible(false);
        if (loginScreen != null) {
            loginScreen.showLoginFromHome();
        }
        dispose();
    }

    /**
     * Cancel a reservations
     * 1. Fetch reservations
     * 2. Show them in a list
     * 3. Cancel selected one
     */
    private void handleCancelReservation() {

        Request req = new Request("GET_USER_RESERVATIONS");
        req.setUsername(username);
        Response res = client.sendRequest(req);

        if (res == null || !res.isSuccess() || res.getFileData() == null) {
            JOptionPane.showMessageDialog(this, "You have no reservations.",
                    "Cancel Reservation", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        String[] reservations = res.getFileData().split("\\R");
        String[] formatted = formatReservationDisplay(reservations);
        if (reservations.length == 0) {
            JOptionPane.showMessageDialog(this, "You have no reservations.",
                    "Cancel Reservation", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        String selected = (String) JOptionPane.showInputDialog(
                this, "Select a reservation to cancel:",
                "Cancel Reservation", JOptionPane.PLAIN_MESSAGE,
                null, formatted, formatted[0]);
        if (selected == null) {
            return;
        }
        int index = Arrays.asList(formatted).indexOf(selected);
        if (index == -1) {
            JOptionPane.showMessageDialog(this,
                    "Unable to determine which reservation was selected.",
                    "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        String[] tokens = reservations[index].split(",");
        if (tokens.length < 6) {
            JOptionPane.showMessageDialog(this,
                    "Invalid reservation entry.", "Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }
        String reservationId = tokens[0].trim();

        Request cancelReq = new Request("CANCEL_RESERVATION");
        cancelReq.setReservationId(reservationId);
        Response cancelRes = client.sendRequest(cancelReq);

        if (cancelRes != null && cancelRes.isSuccess()) {
            JOptionPane.showMessageDialog(this,
                    "Reservation canceled successfully.", "Success",
                    JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this,
                    "Failed to cancel reservation.", "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Formats raw reservation entries into display strings
     *
     * @param s An array of raw reservation entries from the server
     * @return A formatted String array for UI dropdown selection
     */
    private String[] formatReservationDisplay(String[] s) {
        int length = s.length;
        String[] result = new String[length];
        for (int i = 0; i < length; i++) {
            String[] p = s[i].split(",");
            if (p.length < 7)
                return s;
            String date = p[2].trim();
            String start = p[3].trim();
            String end = p[4].trim();
            String party = p[5].trim();
            String table = p[6].trim();
            result[i] = String.format("Table %s — %s   [%s → %s]   Party: %s",
                    table, date, start, end, party);
        }
        return result;
    }

}
