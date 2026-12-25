import dispatch.DispatchManager;
import dispatch.DispatchPolicy;
import javax.swing.*;
import java.awt.*;
import java.io.*;
import units.*;
import incidents.*;

public class EmergencyResponseGUI extends JFrame {
    private DispatchManager dispatch = new DispatchManager(new DispatchPolicy());
    private JTextArea displayArea = new JTextArea();
    private StatusPanel statusPanel = new StatusPanel();

    private JTextField unitId = new JTextField();
    private JTextField unitName = new JTextField();
    private JTextField unitSpeed = new JTextField();
    private JComboBox<String> unitType = new JComboBox<>(new String[]{"AMBULANCE", "FIRE ENGINE", "REPAIR VAN", "SEARCH DRONE", "FLOOD RESCUE BOAT"});
    private JTextField unitTrafficFactor = new JTextField();
    private JTextField unitFuelLevel = new JTextField();
    private JTextField unitExtra = new JTextField();
    private JPanel trafficFactorRow = new JPanel(new GridLayout(1, 2));
    private JPanel fuelLevelRow = new JPanel(new GridLayout(1, 2));
    private JPanel unitExtraRow = new JPanel(new GridLayout(1, 2));
    private JLabel unitExtraLabel = new JLabel("N/A:");

    private JTextField incidentId = new JTextField();
    private JTextField incidentDescription = new JTextField();
    private JTextField incidentDistance = new JTextField();
    private JComboBox<String> incidentType = new JComboBox<>(new String[]{"FIRE", "FLOOD", "INFRASTRUCTURE", "MEDICAL", "SEARCH"});
    private JSlider severitySlider = new JSlider(1, 5, 1);
    private JTextField incidentExtra1 = new JTextField();
    private JTextField incidentExtra2 = new JTextField();
    private JCheckBox incidentCheckBox = new JCheckBox();
    private JLabel incidentExtra1Label = new JLabel();
    private JLabel incidentExtra2Label = new JLabel();
    private JLabel incidentCheckBoxLabel = new JLabel();
    private JPanel incidentExtra1Row = new JPanel(new GridLayout(1, 2));
    private JPanel incidentExtra2Row = new JPanel(new GridLayout(1, 2));
    private JPanel incidentCheckBoxRow = new JPanel(new GridLayout(1, 2));

    private JLabel severityValueLabel = new JLabel("Selected severity: 1");
    private JComboBox<String> refillUnitCombo = new JComboBox<>();
    private JButton refillBtn = new JButton("Refill");

    private final java.util.HashSet<String> activeSimulations = new java.util.HashSet<>();
    private JTextField simIncidentIdField = new JTextField();
    private JLabel    simStatusLabel      = new JLabel(" ");

    private String captureOutput(Runnable action) {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PrintStream old = System.out;
        PrintStream ps = new PrintStream(baos);
        System.setOut(ps);
        try {
            action.run();
        }finally{
            System.setOut(old);
            ps.close();
        }
        return baos.toString();
    }

    private void setUIFont(java.awt.Component component){
        component.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        if(component instanceof java.awt.Container) {
            for (java.awt.Component child:((java.awt.Container) component).getComponents()) {
                setUIFont(child);
            }
        }
    }

    private void showIncidentsByStatus(String status) {
        synchronized(dispatch){
            java.util.ArrayList<incidents.Incident> incidents=dispatch.getIncidentsByStatus(status);
            if (incidents.isEmpty()) {
                displayArea.setText("No incidents with status: " + status);
            }else {
                StringBuilder sb = new StringBuilder("Incidents (" + status + "):\n");
                for (incidents.Incident i : incidents) {
                    sb.append(i.toString()).append("\n");
                }
                displayArea.setText(sb.toString());
            }
        }
    }

    private void styleTextField(JTextField field) {
        field.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        field.setBackground(Color.WHITE);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(210, 215, 222)),
                BorderFactory.createEmptyBorder(4, 6, 4, 6)
        ));
    }

    public EmergencyResponseGUI() {
        setTitle("Emergency Dispatch System");
        setSize(1000, 900);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setLayout(new BorderLayout());

        styleTextField(unitId);
        styleTextField(unitName);
        styleTextField(unitSpeed);
        styleTextField(unitTrafficFactor);
        styleTextField(unitFuelLevel);
        styleTextField(unitExtra);

        styleTextField(incidentId);
        styleTextField(incidentDescription);
        styleTextField(incidentDistance);
        styleTextField(incidentExtra1);
        styleTextField(incidentExtra2);

        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setBackground(new Color(36, 54, 75));
        header.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        JLabel title = new JLabel("Emergency Response Control Centre");
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        title.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel("Emergency Monitoring & Dispatch System");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subtitle.setForeground(new Color(210, 220, 230));

        header.add(title);
        header.add(Box.createVerticalStrut(5));
        header.add(subtitle);

        getContentPane().add(header, BorderLayout.NORTH);

        JPanel leftPanel = new JPanel();
        leftPanel.setLayout(new BoxLayout(leftPanel, BoxLayout.Y_AXIS));
        leftPanel.setBackground(Color.LIGHT_GRAY);
        leftPanel.setPreferredSize(new Dimension(330, 0));

        JTabbedPane tabbedPane = new JTabbedPane();

        JPanel addUnitPanel = new JPanel();
        addUnitPanel.setBackground(Color.WHITE);

        addUnitPanel.setLayout(new BoxLayout(addUnitPanel, BoxLayout.Y_AXIS));

        addUnitPanel.add(makeRow("ID:", unitId));
        addUnitPanel.add(makeRow("Name:", unitName));
        addUnitPanel.add(makeRow("Max Speed:", unitSpeed));
        addUnitPanel.add(makeRow("Unit Type:", unitType));

        trafficFactorRow.add(new JLabel("Traffic Factor:"));
        trafficFactorRow.add(unitTrafficFactor);
        addUnitPanel.add(trafficFactorRow);
        trafficFactorRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        fuelLevelRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        fuelLevelRow.add(new JLabel("Fuel Level:"));
        fuelLevelRow.add(unitFuelLevel);
        addUnitPanel.add(fuelLevelRow);

        unitExtraRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        unitExtraRow.add(unitExtraLabel);
        unitExtraRow.add(unitExtra);
        unitExtraRow.setVisible(false);
        addUnitPanel.add(unitExtraRow);

        JButton addUnitBtn = new JButton("Add Unit");
        addUnitBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        addUnitPanel.add(Box.createVerticalStrut(5));
        addUnitPanel.add(addUnitBtn);

        unitType.addActionListener(e -> {
            String selected=(String)unitType.getSelectedItem();
            switch(selected){
                case "AMBULANCE":
                    trafficFactorRow.setVisible(true);
                    fuelLevelRow.setVisible(true);
                    unitExtraRow.setVisible(false);
                    break;
                case "FIRE ENGINE":
                    trafficFactorRow.setVisible(true);
                    fuelLevelRow.setVisible(true);
                    unitExtraRow.setVisible(true);
                    unitExtraLabel.setText("Water Level:");
                    break;
                case "REPAIR VAN":
                    trafficFactorRow.setVisible(true);
                    fuelLevelRow.setVisible(true);
                    unitExtraRow.setVisible(true);
                    unitExtraLabel.setText("Supply Level:");
                    break;
                case "SEARCH DRONE":
                    trafficFactorRow.setVisible(false);
                    fuelLevelRow.setVisible(false);
                    unitExtraRow.setVisible(true);
                    unitExtraLabel.setText("Battery Level:");
                    break;
                case "FLOOD RESCUE BOAT":
                    trafficFactorRow.setVisible(true);
                    fuelLevelRow.setVisible(true);
                    unitExtraRow.setVisible(false);
                    break;
            }
            addUnitPanel.revalidate();
            addUnitPanel.repaint();
        });

        addUnitBtn.addActionListener(e -> addUnit());

        JPanel addIncidentPanel = new JPanel();
        addIncidentPanel.setBackground(Color.WHITE);
        addIncidentPanel.setLayout(new BoxLayout(addIncidentPanel, BoxLayout.Y_AXIS));

        addUnitPanel.setBorder(
                BorderFactory.createEmptyBorder(12, 10, 12, 10)
        );
        addIncidentPanel.setBorder(
                BorderFactory.createEmptyBorder(12, 10, 12, 10)
        );

        addIncidentPanel.add(makeRow("ID:", incidentId));
        addIncidentPanel.add(makeRow("Description:", incidentDescription));
        addIncidentPanel.add(makeRow("Distance:", incidentDistance));
        addIncidentPanel.add(makeRow("Type:", incidentType));

        severitySlider.setMajorTickSpacing(1);
        severitySlider.setPaintTicks(true);
        severitySlider.setPaintLabels(true);
        addIncidentPanel.add(makeRow("Severity:", severitySlider));
        severityValueLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        addIncidentPanel.add(severityValueLabel);

        severitySlider.addChangeListener(e -> {
            severityValueLabel.setText("Selected severity: " + severitySlider.getValue()
            );
        });

        incidentExtra1Row.add(incidentExtra1Label);
        incidentExtra1Row.add(incidentExtra1);
        addIncidentPanel.add(incidentExtra1Row);

        incidentExtra2Row.add(incidentExtra2Label);
        incidentExtra2Row.add(incidentExtra2);
        addIncidentPanel.add(incidentExtra2Row);

        incidentCheckBoxRow.add(incidentCheckBoxLabel);
        incidentCheckBoxRow.add(incidentCheckBox);
        addIncidentPanel.add(incidentCheckBoxRow);

        incidentExtra1Row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        incidentExtra2Row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        incidentCheckBoxRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));

        JButton addIncidentBtn = new JButton("Add Incident");
        addIncidentBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        addIncidentPanel.add(Box.createVerticalStrut(5));
        addIncidentPanel.add(addIncidentBtn);

        updateIncidentFields("FIRE", addIncidentPanel);

        incidentType.addActionListener(e -> {
            String selected = (String) incidentType.getSelectedItem();
            updateIncidentFields(selected, addIncidentPanel);
        });

        addIncidentBtn.addActionListener(e -> addIncident());

        tabbedPane.addTab("Add Unit", addUnitPanel);
        tabbedPane.addTab("Add Incident", addIncidentPanel);
        leftPanel.add(tabbedPane);

        JPanel dispatchPanel = new JPanel();
        dispatchPanel.setLayout(new BoxLayout(dispatchPanel, BoxLayout.Y_AXIS));

        JTextField dispatchIncidentId = new JTextField();
        JButton previewBtn = new JButton("Preview Dispatch");
        JButton dispatchBtn = new JButton("Dispatch");
        JButton resolveBtn = new JButton("Resolve");

        dispatchPanel.add(makeRow("Incident ID:", dispatchIncidentId));
        JPanel dispatchBtnRow = new JPanel(new FlowLayout());
        dispatchBtnRow.add(previewBtn);
        dispatchBtnRow.add(dispatchBtn);
        dispatchBtnRow.add(resolveBtn);
        dispatchPanel.add(dispatchBtnRow);

        JPanel viewPanel = new JPanel();
        viewPanel.setLayout(new BoxLayout(viewPanel, BoxLayout.Y_AXIS));

        JPanel refillPanel = new JPanel();
        refillPanel.setLayout(new BoxLayout(refillPanel, BoxLayout.Y_AXIS));
        refillPanel.setBackground(Color.WHITE);

        refillPanel.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createTitledBorder(BorderFactory.createLineBorder(new Color(215, 220, 228)),"Unit Refilling"),
                        BorderFactory.createEmptyBorder(8, 8, 8, 8)
                )
        );

        refillPanel.add(makeRow("Select Unit:", refillUnitCombo));
        refillPanel.add(Box.createVerticalStrut(8));

        refillBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        refillPanel.add(refillBtn);

        dispatchPanel.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createTitledBorder(BorderFactory.createLineBorder(new Color(215, 220, 228)),"Dispatch Operations"),
                        BorderFactory.createEmptyBorder(8, 8, 8, 8)
                )
        );

        viewPanel.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createTitledBorder(BorderFactory.createLineBorder(new Color(215, 220, 228)),"View & Filter"),
                        BorderFactory.createEmptyBorder(8, 8, 8, 8)
                )
        );

        Font sectionFont = new Font("Segoe UI", Font.BOLD, 13);
        dispatchPanel.setFont(sectionFont);
        viewPanel.setFont(sectionFont);

        JRadioButton openRadio = new JRadioButton("OPEN", true);
        JRadioButton assignedRadio = new JRadioButton("ASSIGNED");
        JRadioButton resolvedRadio = new JRadioButton("RESOLVED");

        ButtonGroup statusGroup = new ButtonGroup();
        statusGroup.add(openRadio);
        statusGroup.add(assignedRadio);
        statusGroup.add(resolvedRadio);

        openRadio.addActionListener(e -> showIncidentsByStatus("OPEN"));
        assignedRadio.addActionListener(e -> showIncidentsByStatus("ASSIGNED"));
        resolvedRadio.addActionListener(e -> showIncidentsByStatus("RESOLVED"));

        JPanel radioRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        radioRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        radioRow.add(new JLabel("Status:"));
        radioRow.add(openRadio);
        radioRow.add(assignedRadio);
        radioRow.add(resolvedRadio);

        Font radioFont = new Font("Segoe UI", Font.PLAIN, 12);
        openRadio.setFont(radioFont);
        assignedRadio.setFont(radioFont);
        resolvedRadio.setFont(radioFont);
        openRadio.setBackground(Color.WHITE);
        assignedRadio.setBackground(Color.WHITE);
        resolvedRadio.setBackground(Color.WHITE);

        JButton allUnitsBtn = new JButton("All Units");
        JButton availableUnitsBtn = new JButton("Available Units");
        JButton allIncidentsBtn = new JButton("All Incidents");
        JButton byStatusBtn = new JButton("By Status");
        JButton reportBtn = new JButton("Generate Report");

        JPanel viewBtnRow = new JPanel(new FlowLayout());
        viewBtnRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
        viewBtnRow.add(allUnitsBtn);
        viewBtnRow.add(availableUnitsBtn);
        viewBtnRow.add(allIncidentsBtn);
        viewBtnRow.add(byStatusBtn);
        viewBtnRow.add(reportBtn);

        viewPanel.add(radioRow);
        viewPanel.add(Box.createVerticalStrut(15));
        viewPanel.add(viewBtnRow);

        dispatchPanel.setBackground(Color.WHITE);
        viewPanel.setBackground(Color.WHITE);

        statusPanel.setPreferredSize(new Dimension(0, 100));
        statusPanel.setBackground(Color.WHITE);
        statusPanel.setBorder(
                BorderFactory.createTitledBorder("Live System Status")
        );

        JPanel operationsPanel = new JPanel(new BorderLayout(10, 10));
        operationsPanel.setBackground(new Color(244, 246, 249));
        operationsPanel.setBorder(
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        );

        JPanel rightPanel = new JPanel(new BorderLayout(10, 10));
        rightPanel.setBackground(new Color(244, 246, 249));

        JPanel middlePanel = new JPanel(new BorderLayout(10, 10));
        middlePanel.setBackground(new Color(244, 246, 249));

        middlePanel.add(refillPanel, BorderLayout.NORTH);
        middlePanel.add(viewPanel, BorderLayout.CENTER);

        JPanel simPanel = new JPanel();
        simPanel.setLayout(new BoxLayout(simPanel, BoxLayout.Y_AXIS));
        simPanel.setBackground(Color.WHITE);
        simPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(
                        BorderFactory.createLineBorder(new Color(215, 220, 228)),
                        "Response Simulation"
                ),
                BorderFactory.createEmptyBorder(8, 8, 8, 8)
        ));

        styleTextField(simIncidentIdField);
        simPanel.add(makeRow("Incident ID:", simIncidentIdField));
        simPanel.add(Box.createVerticalStrut(6));

        JButton startSimBtn = new JButton("Start Response");
        startSimBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        startSimBtn.addActionListener(e -> startResponseSimulation());
        simPanel.add(startSimBtn);

        simPanel.add(Box.createVerticalStrut(6));
        simStatusLabel.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        simStatusLabel.setForeground(new Color(80, 100, 130));
        simStatusLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        simPanel.add(simStatusLabel);

        JPanel topRightPanel = new JPanel();
        topRightPanel.setLayout(new BoxLayout(topRightPanel, BoxLayout.Y_AXIS));
        topRightPanel.setBackground(new Color(244, 246, 249));
        topRightPanel.add(dispatchPanel);
        topRightPanel.add(Box.createVerticalStrut(8));
        topRightPanel.add(simPanel);

        JPanel rightContent = new JPanel();
        rightContent.setLayout(new BoxLayout(rightContent, BoxLayout.Y_AXIS));
        rightContent.setBackground(new Color(244, 246, 249));

        topRightPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        middlePanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        rightContent.add(topRightPanel);
        rightContent.add(Box.createVerticalStrut(10));
        rightContent.add(middlePanel);

        JScrollPane rightScroll = new JScrollPane(rightContent);
        rightScroll.setBorder(null);
        rightScroll.getVerticalScrollBar().setUnitIncrement(16);

        rightPanel.add(rightScroll, BorderLayout.CENTER);

        operationsPanel.add(statusPanel, BorderLayout.NORTH);
        operationsPanel.add(leftPanel, BorderLayout.WEST);
        operationsPanel.add(rightPanel, BorderLayout.CENTER);

        getContentPane().add(operationsPanel, BorderLayout.CENTER);

        displayArea.setEditable(false);
        displayArea.setFont(new Font("Consolas", Font.PLAIN, 13));
        displayArea.setBackground(new Color(250, 251, 253));
        displayArea.setMargin(new Insets(10, 10, 10, 10));
        displayArea.setLineWrap(true);
        displayArea.setWrapStyleWord(true);

        JScrollPane scrollPane = new JScrollPane(displayArea);
        scrollPane.setBorder(
                BorderFactory.createTitledBorder("System Output")
        );
        scrollPane.setPreferredSize(new Dimension(0, 220));

        getContentPane().add(scrollPane, BorderLayout.SOUTH);

        refillBtn.addActionListener(e -> {
            String selectedId = (String) refillUnitCombo.getSelectedItem();
            if (selectedId == null) {
                displayArea.setText("Please add or select a unit first.");
                return;
            }
            try {
                dispatch.refillUnit(selectedId);
                displayArea.setText("All resources refilled for unit: " + selectedId);
            } catch (Exception ex) {
                displayArea.setText("Error refilling unit: " + ex.getMessage());
            }
        });

        previewBtn.addActionListener(e -> {
            String id = dispatchIncidentId.getText().trim();
            if (id.isEmpty()) {
                displayArea.setText("Error: Enter an Incident ID.");
                return;
            }
            try {
                String result = captureOutput(() -> {
                    try {
                        dispatch.displayDispatchCandidates(id);
                    } catch (Exception ex) {
                        throw new RuntimeException(ex);
                    }
                });
                displayArea.setText(result);
                displayArea.setCaretPosition(displayArea.getDocument().getLength());
            } catch (RuntimeException ex) {
                displayArea.setText("Error: " + ex.getCause().getMessage());
            }
        });

        dispatchBtn.addActionListener(e -> {
            String id = dispatchIncidentId.getText().trim();
            if (id.isEmpty()) {
                displayArea.setText("Error: Enter an Incident ID.");
                return;
            }
            try {
                synchronized (dispatch) {
                    ResponseUnit chosenUnit = dispatch.dispatchBestUnit(id);
                    Incident incident = dispatch.findIncident(id);
                    StringBuilder sb = new StringBuilder();
                    sb.append("DISPATCH SUCCESSFUL\n\n");
                    sb.append("Selected Response Unit:\n");
                    sb.append(chosenUnit.toString()).append("\n\n");
                    sb.append("Updated Incident Details:\n");
                    sb.append(incident.toString());
                    displayArea.setText(sb.toString());
                    refreshStatus();
                }
            } catch (Exception ex) {
                displayArea.setText("Dispatch failed: " + ex.getMessage());
            }
        });

        resolveBtn.addActionListener(e -> {
            String id = dispatchIncidentId.getText().trim();
            if (id.isEmpty()) {
                displayArea.setText("Error: Enter an Incident ID.");
                return;
            }
            synchronized (activeSimulations) {
                if (activeSimulations.contains(id)) {
                    displayArea.setText(
                            "Cannot manually resolve this incident while its simulation is running."
                    );
                    return;
                }
            }
            try {
                synchronized (dispatch) {
                    Incident incident = dispatch.findIncident(id);
                    String unitId = incident.getAssignedUnitId();
                    dispatch.resolveIncident(id);
                    ResponseUnit releasedUnit = dispatch.findUnit(unitId);
                    StringBuilder sb = new StringBuilder();
                    sb.append("INCIDENT RESOLVED SUCCESSFULLY\n\n");
                    sb.append("Updated Incident Details:\n");
                    sb.append(incident.toString()).append("\n\n");
                    sb.append("Released Response Unit:\n");
                    sb.append(releasedUnit.toString());

                    displayArea.setText(sb.toString());
                    refreshStatus();
                }
            } catch (Exception ex) {
                displayArea.setText("Resolution failed: " + ex.getMessage());
            }
        });

        allUnitsBtn.addActionListener(e -> {
            String result = captureOutput(() -> dispatch.listAllUnits());
            displayArea.setText(result.isEmpty() ? "No units registered." : result);
            displayArea.setCaretPosition(displayArea.getDocument().getLength());
        });

        availableUnitsBtn.addActionListener(e -> {
            synchronized (dispatch) {
                java.util.ArrayList<units.ResponseUnit> units =
                        dispatch.getAvailableUnits();
                if (units.isEmpty()) {
                    displayArea.setText("No available units.");
                } else {
                    StringBuilder sb = new StringBuilder("Available Units:\n");
                    for (units.ResponseUnit u : units) {
                        sb.append(u.toString()).append("\n");
                    }
                    displayArea.setText(sb.toString());
                }
            }
        });

        allIncidentsBtn.addActionListener(e -> {
            String result = captureOutput(() -> dispatch.listAllIncidents());
            displayArea.setText(result.isEmpty() ? "No incidents registered." : result);
            displayArea.setCaretPosition(displayArea.getDocument().getLength());
        });

        byStatusBtn.addActionListener(e -> {
            String status = openRadio.isSelected() ? "OPEN"
                    : assignedRadio.isSelected() ? "ASSIGNED"
                    : "RESOLVED";

            showIncidentsByStatus(status);
        });

        reportBtn.addActionListener(e -> {
            displayArea.setText(dispatch.generateReport());
        });

        JMenuBar menuBar = new JMenuBar();

        JMenu systemMenu = new JMenu("System");
        JMenu viewMenu = new JMenu("View");

        JMenuItem reportMenuItem = new JMenuItem("Generate Report");

        JMenuItem allUnitsMenuItem = new JMenuItem("All Units");
        JMenuItem availableUnitsMenuItem = new JMenuItem("Available Units");
        JMenuItem allIncidentsMenuItem = new JMenuItem("All Incidents");

        systemMenu.add(reportMenuItem);

        viewMenu.add(allUnitsMenuItem);
        viewMenu.add(availableUnitsMenuItem);
        viewMenu.add(allIncidentsMenuItem);

        JMenu fileMenu = new JMenu("File");

        JMenuItem saveMenuItem = new JMenuItem("Save");
        JMenuItem loadMenuItem = new JMenuItem("Load");
        JMenuItem fileExitMenuItem = new JMenuItem("Exit");

        fileMenu.add(saveMenuItem);
        fileMenu.add(loadMenuItem);
        fileMenu.addSeparator();
        fileMenu.add(fileExitMenuItem);

        menuBar.add(fileMenu);
        menuBar.add(systemMenu);
        menuBar.add(viewMenu);

        setJMenuBar(menuBar);

        saveMenuItem.addActionListener(e -> saveState());
        loadMenuItem.addActionListener(e -> loadState());
        fileExitMenuItem.addActionListener(e -> System.exit(0));

        reportMenuItem.addActionListener(e -> reportBtn.doClick());
        allUnitsMenuItem.addActionListener(e -> allUnitsBtn.doClick());
        availableUnitsMenuItem.addActionListener(e -> availableUnitsBtn.doClick());
        allIncidentsMenuItem.addActionListener(e -> allIncidentsBtn.doClick());

        refreshStatus();
        refreshRefillUnitCombo();
        setVisible(true);
    }

    private void startResponseSimulation() {
        String id = simIncidentIdField.getText().trim();
        if (id.isEmpty()) {
            simStatusLabel.setText("Enter an incident ID.");
            return;
        }
        synchronized (activeSimulations) {
            if (activeSimulations.contains(id)) {
                simStatusLabel.setText("Simulation already running for " + id);
                return;
            }

            try {
                incidents.Incident inc = dispatch.findIncident(id);

                if (!inc.getStatus().equals("ASSIGNED")) {
                    simStatusLabel.setText("Incident " + id + " is not ASSIGNED.");
                    return;
                }
            } catch (Exception e) {
                simStatusLabel.setText("Incident not found: " + id);
                return;
            }

            activeSimulations.add(id);
        }
        simStatusLabel.setText("Incident " + id + " is being handled...");
        long delay = 3000;
        java.util.function.Consumer<Boolean> onComplete = resolved -> {
            synchronized (activeSimulations) {
                activeSimulations.remove(id);
            }
            refreshStatus();
            if (resolved) {
                simStatusLabel.setText("Incident " + id + " resolved.");
                displayArea.append("\nIncident " + id + " resolved by background thread.");
            } else {
                simStatusLabel.setText("Response simulation failed or was interrupted for " + id);
                displayArea.append("\nResponse simulation failed or was interrupted for " + id);
            }
        };
        Runnable task = new IncidentResponseTask(dispatch, id, delay, onComplete);
        Thread thread = new Thread(task);
        thread.start();
    }

    private void refreshStatus() {
        int available = dispatch.getAvailableUnits().size();
        int busy = dispatch.getAllUnits().size() - available;
        int open = dispatch.getIncidentsByStatus("OPEN").size();
        statusPanel.update(available, busy, open);
    }

    private void addUnit() {
        String id = unitId.getText().trim();
        if (id.isEmpty()) { displayArea.setText("Error: ID cannot be empty"); return; }
        String name = unitName.getText().trim();
        if (name.isEmpty()) { displayArea.setText("Error: Name cannot be empty"); return; }
        double speedVal;
        try {
            speedVal = Double.parseDouble(unitSpeed.getText().trim());
            if (speedVal <= 0) { displayArea.setText("Error: Speed must be positive."); return; }
            if (!Double.isFinite(speedVal)) {
                displayArea.setText("Error: Speed must be a positive finite number."); return;
            }
        } catch (NumberFormatException ex) { displayArea.setText("Error: Speed must be a number."); return; }

        String type = (String) unitType.getSelectedItem();
        String tfStr = unitTrafficFactor.getText().trim();
        String flStr = unitFuelLevel.getText().trim();
        String exStr = unitExtra.getText().trim();
        try {
            switch (type) {
                case "AMBULANCE":
                    dispatch.addUnit(new Ambulance(id, name, speedVal, Double.parseDouble(tfStr), Double.parseDouble(flStr))); break;
                case "FIRE ENGINE":
                    dispatch.addUnit(new FireEngine(id, name, speedVal, Double.parseDouble(tfStr), Double.parseDouble(flStr), Double.parseDouble(exStr))); break;
                case "REPAIR VAN":
                    dispatch.addUnit(new RepairVan(id, name, speedVal, Double.parseDouble(tfStr), Double.parseDouble(flStr), Integer.parseInt(exStr))); break;
                case "SEARCH DRONE":
                    dispatch.addUnit(new SearchDrone(id, name, speedVal, Double.parseDouble(exStr))); break;
                case "FLOOD RESCUE BOAT":
                    dispatch.addUnit(new FloodRescueBoat(id, name, speedVal, Double.parseDouble(tfStr), Double.parseDouble(flStr))); break;
            }
            displayArea.setText("Unit added: " + id);
            refreshStatus();
            unitId.setText("");
            unitName.setText("");
            unitSpeed.setText("");
            unitTrafficFactor.setText("");
            unitFuelLevel.setText("");
            unitExtra.setText("");
            refreshRefillUnitCombo();
        } catch (NumberFormatException ex) {
            displayArea.setText("Error: All fields must be valid numbers.");
        } catch (Exception ex) {
            displayArea.setText("Error: " + ex.getMessage());
        }

    }

    private void addIncident() {
        String id = incidentId.getText().trim();
        if (id.isEmpty()) { displayArea.setText("Error: ID cannot be empty"); return; }
        String desc = incidentDescription.getText().trim();
        if (desc.isEmpty()) { displayArea.setText("Error: Description cannot be empty"); return; }
        double dist;
        try {
            dist = Double.parseDouble(incidentDistance.getText().trim());
            if (dist < 0) { displayArea.setText("Error: Distance cannot be negative."); return; }
            if (!Double.isFinite(dist)) {
                displayArea.setText("Error: Distance must be a finite non-negative number."); return;
            }
        } catch (NumberFormatException ex) { displayArea.setText("Error: Distance must be a number."); return; }
        int severity = severitySlider.getValue();
        String type = (String) incidentType.getSelectedItem();
        String ex1 = incidentExtra1.getText().trim();
        String ex2 = incidentExtra2.getText().trim();
        boolean checked = incidentCheckBox.isSelected();
        try {
            switch (type) {
                case "FIRE":
                    dispatch.addIncident(new FireIncident(id, desc, dist, severity, Double.parseDouble(ex1), checked)); break;
                case "FLOOD":
                    dispatch.addIncident(new FloodIncident(id, desc, dist, severity, Integer.parseInt(ex1), checked)); break;
                case "INFRASTRUCTURE":
                    dispatch.addIncident(new InfrastructureIncident(id, desc, dist, severity, Integer.parseInt(ex1), checked)); break;
                case "MEDICAL":
                    dispatch.addIncident(new MedicalIncident(id, desc, dist, severity, Integer.parseInt(ex1), Integer.parseInt(ex2))); break;
                case "SEARCH":
                    dispatch.addIncident(new SearchIncident(id, desc, dist, severity, Integer.parseInt(ex1), Double.parseDouble(ex2))); break;
            }
            displayArea.setText("Incident added: " + id);
            refreshStatus();
            incidentId.setText("");
            incidentDescription.setText("");
            incidentDistance.setText("");
            incidentExtra1.setText("");
            incidentExtra2.setText("");
            incidentCheckBox.setSelected(false);
            severitySlider.setValue(1);
        } catch (NumberFormatException ex) {
            displayArea.setText("Error: All fields must be valid numbers.");
        } catch (Exception ex) {
            displayArea.setText("Error: " + ex.getMessage());
        }
    }

    private void updateIncidentFields(String type, JPanel panel) {
        incidentExtra1.setText("");
        incidentExtra2.setText("");
        incidentCheckBox.setSelected(false);
        switch (type) {
            case "FIRE":
                incidentExtra1Label.setText("Affected Area:");
                incidentExtra2Row.setVisible(false);
                incidentCheckBoxLabel.setText("Hazardous Material:");
                incidentCheckBoxRow.setVisible(true);
                break;
            case "FLOOD":
                incidentExtra1Label.setText("Affected Residents:");
                incidentExtra2Row.setVisible(false);
                incidentCheckBoxLabel.setText("Rising Water:");
                incidentCheckBoxRow.setVisible(true);
                break;
            case "INFRASTRUCTURE":
                incidentExtra1Label.setText("Affected Users:");
                incidentExtra2Row.setVisible(false);
                incidentCheckBoxLabel.setText("Critical Service:");
                incidentCheckBoxRow.setVisible(true);
                break;
            case "MEDICAL":
                incidentCheckBox.setSelected(false);
                incidentExtra1Label.setText("Patient Count:");
                incidentExtra2Label.setText("Critical Patients:");
                incidentExtra2Row.setVisible(true);
                incidentCheckBoxRow.setVisible(false);
                break;
            case "SEARCH":
                incidentCheckBox.setSelected(false);
                incidentExtra1Label.setText("Missing Persons:");
                incidentExtra2Label.setText("Search Area:");
                incidentExtra2Row.setVisible(true);
                incidentCheckBoxRow.setVisible(false);
                break;
        }
        incidentExtra1Row.setVisible(true);
        panel.revalidate();
        panel.repaint();
    }

    private JPanel makeRow(String labelText, JComponent field) {
        JPanel row = new JPanel(new GridLayout(1, 2));
        JLabel label = new JLabel(labelText);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        label.setForeground(new Color(55, 65, 80));
        row.add(label);
        row.add(field);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        return row;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new EmergencyResponseGUI());
    }

    private boolean hasActiveSimulations() {
        synchronized (activeSimulations) {
            return !activeSimulations.isEmpty();
        }
    }

    private void saveState() {
        if (hasActiveSimulations()) {
            JOptionPane.showMessageDialog(this,
                    "Cannot save while response simulations are running.",
                    "Simulation Active", JOptionPane.WARNING_MESSAGE);
            return;
        }
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Save Emergency Response State");
        chooser.setSelectedFile(new File("emergency_response"));

        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            String prefix = chooser.getSelectedFile().getAbsolutePath();

            try {
                dispatch.saveState(prefix);
                displayArea.setText("State saved successfully.\n"
                        + "Files:\n" + prefix + "_units.csv\n"
                        + prefix + "_incidents.csv");
            } catch (IOException e) {
                JOptionPane.showMessageDialog(this,
                        "Error saving state: " + e.getMessage(),
                        "Save Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void loadState() {
        if (hasActiveSimulations()) {
            JOptionPane.showMessageDialog(this,
                    "Cannot load while response simulations are running.",
                    "Simulation Active", JOptionPane.WARNING_MESSAGE);
            return;
        }
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Load Emergency Response State");

        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            String prefix = chooser.getSelectedFile().getAbsolutePath();

            if (prefix.endsWith("_units.csv")) {
                prefix = prefix.substring(0, prefix.length() - "_units.csv".length());
            } else if (prefix.endsWith("_incidents.csv")) {
                prefix = prefix.substring(0, prefix.length() - "_incidents.csv".length());
            } else {
                JOptionPane.showMessageDialog(this,
                        "Please select either the _units.csv or _incidents.csv file.",
                        "Invalid File", JOptionPane.ERROR_MESSAGE);
                return;
            }

            try {
                dispatch.loadState(prefix);
                refreshStatus();
                displayArea.setText("State loaded successfully.\n\n"
                        + dispatch.generateReport());
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this,
                        "Error loading state: " + e.getMessage(),
                        "Load Error", JOptionPane.ERROR_MESSAGE);
            }
        }
        refreshRefillUnitCombo();
    }
    private void refreshRefillUnitCombo() {
        refillUnitCombo.removeAllItems();

        for (ResponseUnit unit : dispatch.getAllUnits()) {
            refillUnitCombo.addItem(unit.getId());
        }
    }
}