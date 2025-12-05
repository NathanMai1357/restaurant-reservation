package Client.gui;

import Client.ClientMain;
import Client.Request;
import Client.Response;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

/**
 * Checkout - GUI for confirming reservation details before finalizing
 * <p>
 * This screen displays reservation summary, price breakdown,
 * credit card information, and allows the user to confirm or cancel.
 *
 * @author Ajay Bharanidhar abharan
 * @version 3.0
 */
public class Checkout extends JFrame implements CheckoutInterface {

    private ClientMain client;
    private String username;
    private LocalDate date;
    private LocalTime startTime;
    private LocalTime endTime;
    private int partySize;
    private String tableId;
    private String section;
    private double totalPrice;
    private String creditCardLast4;
    private String email;
    private JLabel statusLabel;
    private JLabel priceLabel;
    private JLabel emailLabel;
    private JLabel cardLabel;

    /**
     * Constructs a Checkout screen with reservation details.
     *
     * @param client    the ClientMain used to communicate with the server
     * @param username  the username making the reservation
     * @param date      the reservation date
     * @param startTime the reservation start time
     * @param endTime   the reservation end time
     * @param partySize the number of people in the party
     * @param tableId   the table ID
     * @param section   the table section
     */
    public Checkout(ClientMain client, String username, LocalDate date,
                    LocalTime startTime, LocalTime endTime, int partySize,
                    String tableId, String section) {
        this.client = client;
        this.username = username;
        this.date = date;
        this.startTime = startTime;
        this.endTime = endTime;
        this.partySize = partySize;
        this.tableId = tableId;
        this.section = section;
        this.totalPrice = 0.0;
        this.creditCardLast4 = "";
        this.email = "";

        initializeComponents();
        loadUserData();
        calculatePrice();
    }

    /**
     * Initializes and arranges all GUI components.
     */
    private void initializeComponents() {
        setTitle("Checkout");
        setSize(450, 500);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBorder(new EmptyBorder(20, 30, 20, 30));

        JLabel titleLabel = new JLabel("Reservation Checkout");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        mainPanel.add(titleLabel);
        mainPanel.add(Box.createVerticalStrut(25));

        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("MMMM dd, yyyy");
        DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm");

        JLabel dateLabel = new JLabel("Date: " + date.format(dateFormatter));
        dateLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        dateLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        mainPanel.add(dateLabel);
        mainPanel.add(Box.createVerticalStrut(8));

        JLabel timeLabel = new JLabel(
                "Time: " + startTime.format(timeFormatter) + " - " + endTime.format(timeFormatter));
        timeLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        timeLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        mainPanel.add(timeLabel);
        mainPanel.add(Box.createVerticalStrut(8));

        JLabel tableLabel = new JLabel("Table: " + tableId + " (" + section + ")");
        tableLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        tableLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        mainPanel.add(tableLabel);
        mainPanel.add(Box.createVerticalStrut(8));

        JLabel partyLabel = new JLabel("Party Size: " + partySize + " guests");
        partyLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        partyLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        mainPanel.add(partyLabel);
        mainPanel.add(Box.createVerticalStrut(20));

        priceLabel = new JLabel("Total Price: Calculating...");
        priceLabel.setFont(new Font("Arial", Font.BOLD, 16));
        priceLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        mainPanel.add(priceLabel);
        mainPanel.add(Box.createVerticalStrut(20));

        emailLabel = new JLabel("Email: " + email);
        emailLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        emailLabel.setForeground(Color.GRAY);
        emailLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        mainPanel.add(emailLabel);
        mainPanel.add(Box.createVerticalStrut(5));

        cardLabel = new JLabel("Card: **** **** **** " + creditCardLast4);
        cardLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        cardLabel.setForeground(Color.GRAY);
        cardLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        mainPanel.add(cardLabel);
        mainPanel.add(Box.createVerticalStrut(25));

        statusLabel = new JLabel(" ");
        statusLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        mainPanel.add(statusLabel);
        mainPanel.add(Box.createVerticalStrut(20));

        JButton placeReservationButton = new JButton("Place Reservation");
        placeReservationButton.setFont(new Font("Arial", Font.BOLD, 14));
        placeReservationButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        placeReservationButton.setPreferredSize(new Dimension(200, 40));
        placeReservationButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                handlePlaceReservation();
            }
        });
        mainPanel.add(placeReservationButton);
        mainPanel.add(Box.createVerticalStrut(10));

        JButton goBackButton = new JButton("Go Back");
        goBackButton.setFont(new Font("Arial", Font.PLAIN, 14));
        goBackButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        goBackButton.setPreferredSize(new Dimension(200, 40));
        goBackButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                handleGoBack();
            }
        });
        mainPanel.add(goBackButton);

        add(mainPanel);
    }

    /**
     * Loads user data including email and credit card information.
     */
    private void loadUserData() {
        Request request = new Request("GET_USER");
        request.setUsername(username);
        Response response = client.sendRequest(request);

        if (response.isSuccess() && response.getFileData() != null) {
            String[] userParts = response.getFileData().split(",");
            if (userParts.length >= 4) {
                email = userParts[2];
                String creditCard = userParts[3];
                if (creditCard != null && creditCard.length() >= 4) {
                    creditCardLast4 = creditCard.substring(creditCard.length() - 4);
                }
                if (emailLabel != null) {
                    emailLabel.setText("Email: " + email);
                }
                if (cardLabel != null) {
                    cardLabel.setText("Card: **** **** **** " + creditCardLast4);
                }
            }
        }
    }

    /**
     * Calculates the reservation price by requesting the server to calculate it.
     * The server uses the same calculation logic as when creating reservations,
     * ensuring consistency and proper use of section multipliers.
     */
    private void calculatePrice() {
        statusLabel.setText("Calculating price...");
        statusLabel.setForeground(Color.BLUE);

        Request tableRequest = new Request("GET_TABLE");
        tableRequest.setTableId(tableId);
        Response tableResponse = client.sendRequest(tableRequest);

        if (!tableResponse.isSuccess() || tableResponse.getFileData() == null) {
            setPriceError("Could not retrieve table information");
            return;
        }

        String[] tableParts = tableResponse.getFileData().split(",");
        if (tableParts.length < 3) {
            setPriceError("Invalid table information");
            return;
        }

        String tableSection = tableParts[2];

        Request priceRequest = new Request("CALCULATE_RESERVATION_PRICE");
        priceRequest.setConfigSectionName(tableSection);
        priceRequest.setPartySize(partySize);
        Response priceResponse = client.sendRequest(priceRequest);

        if (priceResponse.isSuccess() && priceResponse.getFileData() != null) {
            try {
                totalPrice = Double.parseDouble(priceResponse.getFileData().trim());
                updatePriceDisplay();
                statusLabel.setText(" ");
            } catch (NumberFormatException e) {
                setPriceError("Error parsing calculated price");
            }
        } else {
            setPriceError("Could not calculate price: " + priceResponse.getMessage());
        }
    }

    /**
     * Updates the price display.
     */
    private void updatePriceDisplay() {
        priceLabel.setText("Total Price: " + String.format("$%.2f", totalPrice));
    }

    /**
     * Sets an error message for price calculation.
     */
    private void setPriceError(String message) {
        statusLabel.setText("Error: " + message);
        statusLabel.setForeground(Color.RED);
        priceLabel.setText("Total Price: Error");
    }

    /**
     * Handles placing the reservation.
     * Creates the reservation on the server and navigates to confirmation screen.
     */
    private void handlePlaceReservation() {
        statusLabel.setText("Processing reservation...");
        statusLabel.setForeground(Color.BLUE);

        Request request = new Request("CREATE_RESERVATION");
        request.setUsername(username);
        request.setDate(date);
        request.setStartTime(startTime);
        request.setEndTime(endTime);
        request.setPartySize(partySize);
        request.setTableId(tableId);

        Response response = client.sendRequest(request);

        if (response.isSuccess()) {
            String reservationId = response.getReservationId();
            dispose();
            Confirmation confirmation = new Confirmation(reservationId);
            confirmation.setVisible(true);
        } else {
            statusLabel.setText("Reservation failed: " + response.getMessage());
            statusLabel.setForeground(Color.RED);
        }
    }

    /**
     * Handles going back to the previous screen.
     */
    private void handleGoBack() {
        dispose();
    }

}
