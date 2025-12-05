package Client.gui;

import Client.ClientMain;
import Client.Request;
import Client.Response;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;
import java.time.LocalTime;

/**
 * AdminView - Provides admin functions that match the server's supported actions.
 * <p>
 * Available actions:
 *  - Set restaurant hours
 *  - Set pricing multiplier per section
 *  - Lock / unlock sections
 *  - Add / remove tables
 *  - View seating chart
 *  - View reservations by date
 *  - Logout
 *
 *
 *  @author Nathan Mai mai49
 *  * @version 1.0
 */

public class AdminView extends JFrame implements AdminViewInterface {

    private final ClientMain client;
    private final String adminName;
    private final LoginScreen loginScreen;

    public AdminView(ClientMain client, String adminName, LoginScreen loginScreen) {
        super("Admin Tools");
        this.client = client;
        this.adminName = adminName;
        this.loginScreen = loginScreen;
        buildUi();
    }

    private void buildUi() {
        setSize(500, 400);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel header = new JLabel("Admin Tools", SwingConstants.CENTER);
        header.setFont(new Font("Arial", Font.BOLD, 20));
        root.add(header, BorderLayout.NORTH);

        JPanel panel = new JPanel(new GridLayout(0, 1, 10, 10));

        panel.add(createButton("Set Hours", e -> setHours()));
        panel.add(createButton("Set Pricing Multiplier", e -> setPricing()));
        panel.add(createButton("Lock Section", e -> lockSection()));
        panel.add(createButton("Unlock Section", e -> unlockSection()));
        panel.add(createButton("Add Table", e -> addTable()));
        panel.add(createButton("Remove Table", e -> removeTable()));
        panel.add(createButton("View Seating Chart", e -> viewSeatingChart()));
        panel.add(createButton("View Reservations By Date", e -> viewByDate()));
        panel.add(createButton("Log Out", e -> handleLogout()));
        root.add(panel, BorderLayout.CENTER);
        setContentPane(root);
        setVisible(true);
    }

    private JButton createButton(String text, ActionListener listener) {
        JButton b = new JButton(text);
        b.setFont(new Font("Arial", Font.PLAIN, 20));
        b.addActionListener(listener);
        return b;
    }

    //Admin actions start here:

    private void setHours() {
        String openStr = JOptionPane.showInputDialog(this, "Opening time (HH:mm):");
        String closeStr = JOptionPane.showInputDialog(this, "Closing time (HH:mm):");

        try {
            LocalTime open = LocalTime.parse(openStr.trim());
            LocalTime close = LocalTime.parse(closeStr.trim());

            Request req = new Request("SET_HOURS");
            req.setConfigOpenTime(open);
            req.setConfigCloseTime(close);

            showResponse(client.sendRequest(req));

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Invalid time format");
        }
    }

    private void setPricing() {
        String section = JOptionPane.showInputDialog(this, "Section name:");
        String multiplierStr = JOptionPane.showInputDialog(this, "Multiplier:");

        try {
            double multiplier = Double.parseDouble(multiplierStr);

            Request req = new Request("SET_PRICING");
            req.setConfigSectionName(section);
            req.setConfigSectionMultiplier(multiplier);

            showResponse(client.sendRequest(req));

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Invalid multiplier");
        }
    }

    private void lockSection() {
        String section = JOptionPane.showInputDialog(this, "Section to lock:");
        if (section == null || section.isBlank())
            return;
        Request req = new Request("LOCK_SECTION");
        req.setConfigSectionName(section);
        showResponse(client.sendRequest(req));
    }

    private void unlockSection() {
        String section = JOptionPane.showInputDialog(this, "Section to unlock:");

        Request req = new Request("UNLOCK_SECTION");
        req.setConfigSectionName(section);

        showResponse(client.sendRequest(req));
    }

    private void addTable() {
        String id = JOptionPane.showInputDialog(this, "Table ID:");
        String capStr = JOptionPane.showInputDialog(this, "Capacity:");
        String section = JOptionPane.showInputDialog(this, "Section:");

        try {
            int cap = Integer.parseInt(capStr);

            Request req = new Request("ADD_TABLE");
            req.setTableId(id);
            req.setCapacity(cap);
            req.setConfigSectionName(section);

            showResponse(client.sendRequest(req));

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Capacity must be a number");
        }
    }

    private void removeTable() {
        String id = JOptionPane.showInputDialog(this, "Table ID to remove:");

        Request req = new Request("REMOVE_TABLE");
        req.setTableId(id);

        showResponse(client.sendRequest(req));
    }

    private void viewSeatingChart() {
        Request req = new Request("GET_SEATING_CHART");
        Response resp = client.sendRequest(req);

        if (!resp.isSuccess()) {
            showResponse(resp);
            return;
        }
        String unformatted = resp.getFileData();
        String[] lines = unformatted.split("\\R");
        String formatted = "";
        for (String line : lines) {
            if (line.trim().isEmpty()) continue;

            String[] parts = line.split(",");
            if (parts.length < 4) {
                formatted += "Invalid entry: " + line + "\n";
                continue;
            }

            String table = parts[0].trim();   // T1
            String party = parts[1].trim();    // 4
            String section = parts[2].trim();    // Main
            boolean locked = Boolean.parseBoolean(parts[3].trim());

            formatted += String.format("Table %s, Seats %s, Section %s, Locked - %b\n",
                    table, party, section, locked);
        }

        JTextArea area = new JTextArea(formatted);
        area.setEditable(false);

        JScrollPane scroll = new JScrollPane(area);

        JOptionPane.showMessageDialog(this, scroll, "Seating Chart", JOptionPane.INFORMATION_MESSAGE);
    }

    private void viewByDate() {
        String dateStr = JOptionPane.showInputDialog(this, "Date (YYYY-MM-DD):");

        try {
            LocalDate date = LocalDate.parse(dateStr.trim());

            Request req = new Request("GET_RESERVATIONS_BY_DATE");
            req.setDate(date);

            Response resp = client.sendRequest(req);

            String raw = resp.getFileData();
            String[] lines = raw.split("\\R");

            String formatted = "";

            for (String line : lines) {
                if (line.trim().isEmpty()) continue;

                // id,username,date,start,end,party,table,deposit
                String[] p = line.split(",");
                if (p.length < 8) {
                    formatted += "Invalid entry: " + line + "\n";
                    continue;
                }
                formatted += "For " + p[1].trim() +
                        ", Date: " + p[2].trim() +
                        ", Time: " + p[3].trim() + "–" + p[4].trim() +
                        ", Party Size: " + p[5].trim() +
                        ", Table: " + p[6].trim() +
                        ", Deposit: $" + p[7].trim() +
                        ", Res ID: " + p[0] + "\n";
            }

            JTextArea area = new JTextArea(formatted);
            area.setEditable(false);

            JOptionPane.showMessageDialog(
                    this,
                    new JScrollPane(area),
                    "Reservations on " + date,
                    JOptionPane.INFORMATION_MESSAGE
            );

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Invalid date format");
        }
    }

    private void showResponse(Response resp) {
        if (resp == null) {
            JOptionPane.showMessageDialog(this, "No response from server.");
            return;
        }
        JOptionPane.showMessageDialog(this, resp.getMessage());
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
}