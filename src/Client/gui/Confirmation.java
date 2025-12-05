package Client.gui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * Confirmation - GUI for displaying reservation confirmation
 * <p>
 * This screen appears after a successful reservation is placed,
 * showing a confirmation message and thank you note.
 *
 * @author Ajay Bharanidhar abharan
 * @version 3.0
 */
public class Confirmation extends JFrame implements ConfirmationInterface {

    /**
     * Constructs a Confirmation screen with reservation details.
     *
     * @param reservationId the ID of the newly created reservation
     */
    public Confirmation(String reservationId) {
        initializeComponents(reservationId);
    }

    /**
     * Initializes and arranges all GUI components.
     *
     * @param reservationId the reservation ID to display
     */
    private void initializeComponents(String reservationId) {
        setTitle("Reservation Confirmed");
        setSize(600, 400);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBorder(new EmptyBorder(50, 60, 60, 60));

        // Success icon or checkmark
        JLabel successIcon = new JLabel("✓");
        successIcon.setFont(new Font("Arial", Font.BOLD, 60));
        successIcon.setForeground(new Color(0, 150, 0));
        successIcon.setAlignmentX(Component.CENTER_ALIGNMENT);
        mainPanel.add(successIcon);
        mainPanel.add(Box.createVerticalStrut(20));

        // "Reservation Made" title
        JLabel titleLabel = new JLabel("Reservation Made!");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        mainPanel.add(titleLabel);
        mainPanel.add(Box.createVerticalStrut(15));

        // Reservation ID
        if (reservationId != null && !reservationId.isEmpty()) {
            JLabel idLabel = new JLabel("Reservation ID: " + reservationId);
            idLabel.setFont(new Font("Arial", Font.PLAIN, 14));
            idLabel.setForeground(Color.GRAY);
            idLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
            mainPanel.add(idLabel);
            mainPanel.add(Box.createVerticalStrut(20));
        }

        // Thank you message
        JLabel thankYouLabel = new JLabel("Thank you for your reservation!");
        thankYouLabel.setFont(new Font("Arial", Font.PLAIN, 16));
        thankYouLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        mainPanel.add(thankYouLabel);
        mainPanel.add(Box.createVerticalStrut(50));

        // Close button
        JButton closeButton = new JButton("Close");
        closeButton.setFont(new Font("Arial", Font.PLAIN, 14));
        closeButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        closeButton.setPreferredSize(new Dimension(150, 35));
        closeButton.setMaximumSize(new Dimension(150, 35));
        closeButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                handleClose();
            }
        });
        mainPanel.add(closeButton);
        mainPanel.add(Box.createVerticalStrut(10));

        add(mainPanel);
    }

    /**
     * Handles closing the confirmation window.
     */
    private void handleClose() {
        dispose();
    }
}
