package Client.gui;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.LocalTime;

/**
 * CheckoutScreen - simple placeholder dialog for security deposit flow.
 */
public class CheckoutScreen extends JDialog {

    public CheckoutScreen(JFrame parent,
                          String tableId,
                          LocalDate date,
                          LocalTime start,
                          LocalTime end,
                          int partySize) {
        super(parent, "Checkout", true);
        setLayout(new BorderLayout(10, 10));
        JLabel summaryLabel = new JLabel(
                "Table " + tableId + " on " + date + " from " + start + " to " + end + " for " + partySize + " guests.",
                SwingConstants.CENTER);
        JLabel depositLabel = new JLabel("A refundable security deposit is required to hold your table.",
                SwingConstants.CENTER);

        JButton confirmButton = new JButton("Confirm Deposit");
        confirmButton.addActionListener(e -> {
            JOptionPane.showMessageDialog(this,
                    "Deposit confirmed! You can close this window.",
                    "Checkout",
                    JOptionPane.INFORMATION_MESSAGE);
            dispose();
        });

        add(summaryLabel, BorderLayout.NORTH);
        add(depositLabel, BorderLayout.CENTER);
        JPanel buttonPanel = new JPanel();
        buttonPanel.add(confirmButton);
        add(buttonPanel, BorderLayout.SOUTH);

        setSize(400, 200);
        setLocationRelativeTo(parent);
    }
}

