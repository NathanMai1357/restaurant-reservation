package Client.gui;

import Client.ClientMain;
import Client.Request;
import Client.Response;

import javax.swing.*;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * SeatingChartView - Simple seating chart viewer for CS 180 Phase 3.
 * Builds a basic Swing window with filters, table buttons, and confirmation flow.
 */
public class SeatingChartView extends JFrame {

    private final ClientMain client;
    private final String username;

    private JSpinner dateSpinner;
    private JComboBox<String> startTimeBox;
    private JComboBox<String> endTimeBox;
    private JSpinner partySizeSpinner;

    private JPanel tablePanel;
    private JLabel statusLabel;
    private JLabel selectionLabel;
    private JButton checkAvailabilityButton;
    private JButton confirmButton;

    private final List<JButton> tableButtons = new ArrayList<>();
    private final Set<String> availableTables = new HashSet<>();

    private JButton selectedButton;
    private String selectedTableId;

    /**
     * Creates the seating chart view.
     */
    public SeatingChartView(ClientMain client, String username) {
        super("Seating Chart");
        this.client = client;
        this.username = username;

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
     * Builds the window structure.
     */
    private void buildUi() {
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(1100, 750);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        add(buildHeaderPanel(), BorderLayout.NORTH);
        add(buildTablePanel(), BorderLayout.CENTER);
        add(buildFooterPanel(), BorderLayout.SOUTH);

        setVisible(true);
        loadSeatingChart();
    }

    /**
     * Header with filters and a button to check availability.
     */
    private JPanel buildHeaderPanel() {
        JPanel header = new JPanel(new BorderLayout());
        JPanel filters = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));

        filters.add(new JLabel("Date:"));
        LocalDate today = LocalDate.now();
        LocalDate maxDate = today.plusDays(7);
        ZoneId zone = ZoneId.systemDefault();
        Date startDate = Date.from(today.atStartOfDay(zone).toInstant());
        Date endDate = Date.from(maxDate.atStartOfDay(zone).toInstant());
        dateSpinner = new JSpinner(new SpinnerDateModel(startDate, startDate, endDate, Calendar.DAY_OF_MONTH));
        JSpinner.DateEditor dateEditor = new JSpinner.DateEditor(dateSpinner, "yyyy-MM-dd");
        dateSpinner.setEditor(dateEditor);
        dateEditor.getTextField().setColumns(10);
        filters.add(dateSpinner);

        filters.add(new JLabel("Start:"));
        startTimeBox = new JComboBox<>(buildTimeOptions());
        filters.add(startTimeBox);

        filters.add(new JLabel("End:"));
        endTimeBox = new JComboBox<>(buildTimeOptions());
        filters.add(endTimeBox);

        filters.add(new JLabel("Party Size:"));
        partySizeSpinner = new JSpinner(new SpinnerNumberModel(2, 1, 20, 1));
        filters.add(partySizeSpinner);

        checkAvailabilityButton = new JButton("Check Availability");
        checkAvailabilityButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                applyAvailabilityColors();
            }
        });
        filters.add(checkAvailabilityButton);

        ChangeListener filterChangeListener = new ChangeListener() {
            @Override
            public void stateChanged(ChangeEvent e) {
                handleFilterChange();
            }
        };
        dateSpinner.addChangeListener(filterChangeListener);
        partySizeSpinner.addChangeListener(filterChangeListener);

        ActionListener timeChangeListener = new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleFilterChange();
            }
        };
        startTimeBox.addActionListener(timeChangeListener);
        endTimeBox.addActionListener(timeChangeListener);

        header.add(filters, BorderLayout.CENTER);

        statusLabel = new JLabel("Load seating chart to begin.");
        header.add(statusLabel, BorderLayout.SOUTH);

        return header;
    }

    /**
     * Center area with scrollable grid of table buttons.
     */
    private JScrollPane buildTablePanel() {
        tablePanel = new JPanel(new GridLayout(0, 3, 10, 10));
        JScrollPane scrollPane = new JScrollPane(tablePanel);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        return scrollPane;
    }

    /**
     * Footer showing current selection and confirm button.
     */
    private JPanel buildFooterPanel() {
        JPanel footer = new JPanel(new BorderLayout());
        selectionLabel = new JLabel("Selected table: none");
        footer.add(selectionLabel, BorderLayout.CENTER);

        confirmButton = new JButton("Confirm Reservation");
        confirmButton.setEnabled(false);
        confirmButton.addActionListener(new java.awt.event.ActionListener() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                confirmSelection();
            }
        });
        footer.add(confirmButton, BorderLayout.EAST);

        return footer;
    }

    /**
     * Loads the seating layout from the server and builds buttons.
     */
    private void loadSeatingChart() {
        statusLabel.setText("Loading seating chart...");
        setControlsEnabled(false);

        new Thread(new Runnable() {
            @Override
            public void run() {
                Response response = null;
                try {
                    response = client.sendRequest(new Request("GET_SEATING_CHART"));
                } catch (Exception ex) {
                    response = null;
                }
                final Response finalResponse = response;
                SwingUtilities.invokeLater(new Runnable() {
                    @Override
                    public void run() {
                        updateSeatingChart(finalResponse);
                    }
                });
            }
        }).start();
    }

    private void updateSeatingChart(Response response) {
        tablePanel.removeAll();
        tableButtons.clear();
        availableTables.clear();
        selectedButton = null;
        selectedTableId = null;
        confirmButton.setEnabled(false);
        selectionLabel.setText("Selected table: none");
        if (response == null) {
            System.out.println("NULL PROBLEMO");
            return;
        }
        System.out.println(response.toString() + " " + response.isSuccess());
        if (response != null && response.isSuccess() && response.getFileData() != null) {
            String[] lines = response.getFileData().split("\\R");
            for (String line : lines) {
                String[] tokens = line.split(",");
                if (tokens.length < 4) {
                    continue;
                }
                final String tableId = tokens[0].trim();
                String capacity = tokens[1].trim();
                boolean locked = Boolean.parseBoolean(tokens[3].trim());

                JButton tableButton = new JButton("Table " + tableId + ": " + capacity + " seats");
                tableButton.putClientProperty("locked", locked);
                tableButton.setBackground(locked ? Color.GRAY : Color.LIGHT_GRAY);
                tableButton.setEnabled(false);
                tableButton.setActionCommand(tableId);
                tableButton.addActionListener(new java.awt.event.ActionListener() {
                    @Override
                    public void actionPerformed(java.awt.event.ActionEvent e) {
                        handleTableSelection(tableButton);
                    }
                });

                tablePanel.add(tableButton);
                tableButtons.add(tableButton);
            }
            statusLabel.setText("Seating chart loaded. Press Check Availability.");
        } else {
            statusLabel.setText("Unable to load seating chart.");
        }

        tablePanel.revalidate();
        tablePanel.repaint();
        setControlsEnabled(true);
    }

    /**
     * Sends availability request and colors table buttons.
     */
    private void applyAvailabilityColors() {
        LocalDate date = getSelectedDate();
        LocalTime start = parseTime((String) startTimeBox.getSelectedItem());
        LocalTime end = parseTime((String) endTimeBox.getSelectedItem());
        int partySize = (Integer) partySizeSpinner.getValue();

        if (date == null || start == null || end == null || !end.isAfter(start)) {
            statusLabel.setText("Select valid date and times.");
            return;
        }

        checkAvailabilityButton.setEnabled(false);
        statusLabel.setText("Checking availability...");

        new Thread(new Runnable() {
            @Override
            public void run() {
                Request request = new Request("GET_AVAILABLE_TABLES");
                request.setDate(date);
                request.setStartTime(start);
                request.setEndTime(end);
                request.setPartySize(partySize);

                Response response = null;
                try {
                    response = client.sendRequest(request);
                } catch (Exception ex) {
                    response = null;
                }
                final Response finalResponse = response;

                SwingUtilities.invokeLater(new Runnable() {
                    @Override
                    public void run() {
                        updateAvailability(finalResponse);
                    }
                });
            }
        }).start();
    }

    private void updateAvailability(Response response) {
        availableTables.clear();
        if (response == null || !response.isSuccess()) {
            statusLabel.setText("Unable to determine availability.");
            for (JButton button : tableButtons) {
                boolean locked = Boolean.TRUE.equals(button.getClientProperty("locked"));
                if (!locked) {
                    button.setBackground(Color.LIGHT_GRAY);
                    button.setEnabled(false);
                } else {
                    button.setBackground(Color.GRAY);
                    button.setEnabled(false);
                }
            }
            clearSelection();
            checkAvailabilityButton.setEnabled(true);
            return;
        }

        availableTables.addAll(parseAvailableIds(response.getFileData()));
        statusLabel.setText(response.getMessage());

        for (JButton button : tableButtons) {
            String tableId = button.getActionCommand();
            boolean locked = Boolean.TRUE.equals(button.getClientProperty("locked"));
            if (locked) {
                button.setBackground(Color.GRAY);
                button.setEnabled(false);
                continue;
            }

            if (availableTables.contains(tableId)) {
                button.setBackground(Color.GREEN);
                button.setEnabled(true);
            } else {
                button.setBackground(Color.LIGHT_GRAY);
                button.setEnabled(false);
            }
        }

        if (selectedTableId != null) {
            if (availableTables.contains(selectedTableId)) {
                if (selectedButton != null) {
                    selectedButton.setBackground(Color.BLUE);
                }
                selectionLabel.setText("Selected table: " + selectedTableId);
                confirmButton.setEnabled(true);
            } else {
                selectedTableId = null;
                selectedButton = null;
                selectionLabel.setText("Selected table: none");
                confirmButton.setEnabled(false);
            }
        }

        checkAvailabilityButton.setEnabled(true);
    }

    /**
     * Handles clicks on table buttons.
     */
    private void handleTableSelection(JButton button) {
        String tableId = button.getActionCommand();
        if (!availableTables.contains(tableId)) {
            JOptionPane.showMessageDialog(this,
                    "This table is not available for the selected time.",
                    "Unavailable",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        if (selectedButton != null) {
            selectedButton.setBackground(Color.GREEN);
        }

        selectedButton = button;
        selectedTableId = tableId;
        selectedButton.setBackground(Color.BLUE);
        selectionLabel.setText("Selected table: " + tableId);
        confirmButton.setEnabled(true);
    }

    /**
     * Shows a brief summary dialog for the reservation.
     */
    private void confirmSelection() {
        if (selectedTableId == null) {
            JOptionPane.showMessageDialog(this,
                    "Please select an available table first.",
                    "No Selection",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        LocalTime start;
        LocalTime end;
        LocalDate date;
        try {
            String startStr = (String) startTimeBox.getSelectedItem();
            start = LocalTime.parse(startStr);
            String endStr = (String) endTimeBox.getSelectedItem();
            end = LocalTime.parse(endStr);
            date = getSelectedDate();
            LocalDate today = LocalDate.now();
            if (date.isBefore(today) || date.isAfter(today.plusDays(7))) {
                statusLabel.setText("Date must be within 1 week from today.");
                return;
            }
            if (start.isAfter(end)) {
                JOptionPane.showMessageDialog(this,
                        "Please select a valid time.",
                        "Invalid Selection",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (start.plusMinutes(121).isBefore(end)) {
                JOptionPane.showMessageDialog(this,
                        "The reservation cannot be longer than 2 hours.",
                        "Invalid Selection",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }


        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "An error has occurred.",
                    "Invalid Selection",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        /*
        int size1 = (Integer) partySizeSpinner.getValue();
        String section = "default";
        Checkout checkout = new Checkout(
                client,
                username,
                date,
                start,
                end,
                size1,
                selectedTableId,
                section
        );



        checkout.setVisible(true);

         */
        Request req = new Request("CREATE_RESERVATION");
        req.setDate(date);
        req.setTableId(selectedTableId);
        req.setStartTime(start);
        req.setEndTime(end);
        int size = (Integer) partySizeSpinner.getValue();
        req.setPartySize(size);
        req.setUsername(username);
        Response result = client.sendRequest(req);
        if (result.isSuccess()) {
            JOptionPane.showMessageDialog(this,
                    "Reservation created successfully!",
                    "Success", JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this,
                    "Failed to create reservation.\n" + result.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
        confirmButton.setEnabled(false);
        selectedButton = null;
        selectedTableId = null;
        selectionLabel.setText("Selected table: none");
    }

    private String[] buildTimeOptions() {
        String[] options = new String[20];
        LocalTime time = LocalTime.of(11, 0);
        for (int i = 0; i < options.length; i++) {
            options[i] = time.toString();
            time = time.plusMinutes(30);
        }
        return options;
    }

    private LocalDate getSelectedDate() {
        Object value = dateSpinner.getValue();
        if (value instanceof java.util.Date) {
            java.util.Date date = (java.util.Date) value;
            return date.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        }
        return null;
    }

    private LocalTime parseTime(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return LocalTime.parse(value);
    }

    private Set<String> parseAvailableIds(String data) {
        Set<String> ids = new HashSet<>();
        if (data == null || data.isBlank()) {
            return ids;
        }
        String[] lines = data.split("\\R");
        for (String line : lines) {
            String[] parts = line.split(",");
            if (parts.length > 0) {
                ids.add(parts[0].trim());
            }
        }
        return ids;
    }

    private void setControlsEnabled(boolean enabled) {
        dateSpinner.setEnabled(enabled);
        startTimeBox.setEnabled(enabled);
        endTimeBox.setEnabled(enabled);
        partySizeSpinner.setEnabled(enabled);
        checkAvailabilityButton.setEnabled(enabled);
    }

    private void handleFilterChange() {
        availableTables.clear();
        for (JButton button : tableButtons) {
            if (Boolean.TRUE.equals(button.getClientProperty("locked"))) {
                button.setBackground(Color.GRAY);
            } else {
                button.setBackground(Color.LIGHT_GRAY);
                button.setEnabled(false);
            }
        }
        clearSelection();
        statusLabel.setText("Filters changed. Run Check Availability.");
    }

    private void clearSelection() {
        if (selectedButton != null) {
            if (Boolean.TRUE.equals(selectedButton.getClientProperty("locked"))) {
                selectedButton.setBackground(Color.GRAY);
            } else if (availableTables.contains(selectedTableId)) {
                selectedButton.setBackground(Color.GREEN);
            } else {
                selectedButton.setBackground(Color.LIGHT_GRAY);
            }
        }
        selectedButton = null;
        selectedTableId = null;
        selectionLabel.setText("Selected table: none");
        confirmButton.setEnabled(false);
    }
}
