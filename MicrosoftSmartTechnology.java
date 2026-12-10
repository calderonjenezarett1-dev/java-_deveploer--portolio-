import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Base64;

/**
 * MICROSOFT SMART TECHNOLOGY
 * Independent Java desktop application project prepared for presentation.
 * This is not an official Microsoft product.
 */
public class MicrosoftSmartTechnology extends JFrame {

    private static final String APP_NAME = "MICROSOFT SMART TECHNOLOGY";
    private static final String FILE_NAME = "microsoft_data.csv";

    private final ArrayList<String[]> records = new ArrayList<>();
    private DefaultTableModel model;
    private JTable table;
    private JLabel statusLabel;
    private JLabel totalLabel;
    private JTextField searchField;
    private JComboBox<String> categoryFilter;

    private final String[] categories = {
        "Users", "Employees", "Students", "Projects", "Finance"
    };

    public MicrosoftSmartTechnology() {
        setTitle(APP_NAME);
        setSize(1250, 780);
        setMinimumSize(new Dimension(950, 600));
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setLocationRelativeTo(null);

        loadData();
        createInterface();
        refreshTable();

        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent event) {
                exitApplication();
            }
        });
    }

    // Builds the main application window.
    private void createInterface() {
        setLayout(new BorderLayout());

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(20, 55, 100));
        header.setPreferredSize(new Dimension(1250, 82));

        JLabel title = new JLabel("  MICROSOFT SMART TECHNOLOGY");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Arial", Font.BOLD, 25));

        JLabel subtitle = new JLabel("Independent Java Project | Version 1.0  ");
        subtitle.setForeground(Color.WHITE);

        header.add(title, BorderLayout.WEST);
        header.add(subtitle, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        createSidebar();
        createWorkspace();
        createFooter();
    }

    // Creates navigation buttons on the left.
    private void createSidebar() {
        JPanel sidebar = new JPanel(new GridLayout(12, 1, 5, 8));
        sidebar.setBackground(new Color(25, 40, 65));
        sidebar.setPreferredSize(new Dimension(225, 0));

        String[] options = {
            "Dashboard", "Users", "Employees", "Students",
            "Projects", "Finance", "Reports", "Search",
            "Save Data", "Load Data", "About", "Exit"
        };

        for (String option : options) {
            JButton button = new JButton(option);
            button.setForeground(Color.WHITE);
            button.setBackground(new Color(35, 75, 125));
            button.setFont(new Font("Arial", Font.BOLD, 14));
            button.setFocusPainted(false);
            button.addActionListener(event -> navigate(option));
            sidebar.add(button);
        }
        add(sidebar, BorderLayout.WEST);
    }

    // Creates the central table and action toolbar.
    private void createWorkspace() {
        JPanel workspace = new JPanel(new BorderLayout());
        workspace.setBackground(new Color(240, 245, 250));

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton addButton = new JButton("Add Record");
        JButton editButton = new JButton("Edit Record");
        JButton deleteButton = new JButton("Delete Record");
        JButton refreshButton = new JButton("Show All");

        addButton.addActionListener(event -> addRecord());
        editButton.addActionListener(event -> editRecord());
        deleteButton.addActionListener(event -> deleteRecord());
        refreshButton.addActionListener(event -> refreshTable());

        toolbar.add(addButton);
        toolbar.add(editButton);
        toolbar.add(deleteButton);
        toolbar.add(refreshButton);
        workspace.add(toolbar, BorderLayout.NORTH);

        String[] columns = {"ID", "Category", "Name", "Details"};
        model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(model);
        table.setRowHeight(28);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setFont(new Font("Arial", Font.PLAIN, 14));
        table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 14));
        workspace.add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.LEFT));
        totalLabel = new JLabel("Total records: 0");
        bottom.add(totalLabel);
        workspace.add(bottom, BorderLayout.SOUTH);

        add(workspace, BorderLayout.CENTER);
    }

    // Creates the status bar.
    private void createFooter() {
        statusLabel = new JLabel(" System ready | MICROSOFT SMART TECHNOLOGY");
        statusLabel.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
        add(statusLabel, BorderLayout.SOUTH);
    }

    // Handles navigation between application modules.
    private void navigate(String option) {
        switch (option) {
            case "Dashboard": showDashboard(); break;
            case "Users": showCategory("Users"); break;
            case "Employees": showCategory("Employees"); break;
            case "Students": showCategory("Students"); break;
            case "Projects": showCategory("Projects"); break;
            case "Finance": showCategory("Finance"); break;
            case "Reports": showReports(); break;
            case "Search": showSearch(); break;
            case "Save Data": saveData(); break;
            case "Load Data": loadData(); refreshTable(); break;
            case "About": showAbout(); break;
            case "Exit": exitApplication(); break;
            default: setStatus("Unknown menu option");
        }
    }

    // Displays all records and a short dashboard summary.
    private void showDashboard() {
        refreshTable();
        setStatus("Dashboard opened successfully");
        JOptionPane.showMessageDialog(
            this,
            "Welcome to MICROSOFT SMART TECHNOLOGY\n\n" +
            "Total records: " + records.size() + "\n" +
            "Users: " + countCategory("Users") + "\n" +
            "Employees: " + countCategory("Employees") + "\n" +
            "Students: " + countCategory("Students") + "\n" +
            "Projects: " + countCategory("Projects") + "\n" +
            "Finance entries: " + countCategory("Finance"),
            "Dashboard",
            JOptionPane.INFORMATION_MESSAGE
        );
    }

    // Filters the table by a selected category.
    private void showCategory(String category) {
        model.setRowCount(0);
        for (String[] record : records) {
            if (record[1].equals(category)) {
                model.addRow(record);
            }
        }
        updateTotal();
        setStatus(category + " management opened");
    }

    // Opens a dialog to add a new record.
    private void addRecord() {
        JComboBox<String> categoryBox = new JComboBox<>(categories);
        JTextField nameField = new JTextField(20);
        JTextField detailsField = new JTextField(20);

        JPanel panel = new JPanel(new GridLayout(0, 1, 5, 5));
        panel.add(new JLabel("Category:"));
        panel.add(categoryBox);
        panel.add(new JLabel("Name:"));
        panel.add(nameField);
        panel.add(new JLabel("Details:"));
        panel.add(detailsField);

        int result = JOptionPane.showConfirmDialog(
            this, panel, "MICROSOFT - ADD NEW RECORD",
            JOptionPane.OK_CANCEL_OPTION
        );

        if (result != JOptionPane.OK_OPTION) return;

        String name = nameField.getText().trim();
        String details = detailsField.getText().trim();

        if (name.isEmpty()) {
            showMessage("Name is required.");
            return;
        }

        String id = String.valueOf(System.currentTimeMillis());
        records.add(new String[] {
            id, categoryBox.getSelectedItem().toString(), name, details
        });

        refreshTable();
        saveData();
        setStatus("New record created successfully");
    }

    // Edits the selected record.
    private void editRecord() {
        int selected = table.getSelectedRow();
        if (selected < 0) {
            showMessage("Select a record first.");
            return;
        }

        String id = model.getValueAt(selected, 0).toString();
        String[] record = findRecord(id);
        if (record == null) return;

        JTextField nameField = new JTextField(record[2]);
        JTextField detailsField = new JTextField(record[3]);
        JPanel panel = new JPanel(new GridLayout(0, 1));
        panel.add(new JLabel("Name:"));
        panel.add(nameField);
        panel.add(new JLabel("Details:"));
        panel.add(detailsField);

        int result = JOptionPane.showConfirmDialog(
            this, panel, "EDIT RECORD", JOptionPane.OK_CANCEL_OPTION
        );

        if (result == JOptionPane.OK_OPTION) {
            if (nameField.getText().trim().isEmpty()) {
                showMessage("Name cannot be empty.");
                return;
            }
            record[2] = nameField.getText().trim();
            record[3] = detailsField.getText().trim();
            refreshTable();
            saveData();
            setStatus("Record updated successfully");
        }
    }

    // Deletes the selected record after confirmation.
    private void deleteRecord() {
        int selected = table.getSelectedRow();
        if (selected < 0) {
            showMessage("Select a record to delete.");
            return;
        }

        String id = model.getValueAt(selected, 0).toString();
        int answer = JOptionPane.showConfirmDialog(
            this, "Delete the selected record?",
            "CONFIRM DELETE", JOptionPane.YES_NO_OPTION
        );

        if (answer == JOptionPane.YES_OPTION) {
            records.removeIf(record -> record[0].equals(id));
            refreshTable();
            saveData();
            setStatus("Record deleted");
        }
    }

    // Displays a search panel and filters records by text.
    private void showSearch() {
        searchField = new JTextField(22);
        categoryFilter = new JComboBox<>();
        categoryFilter.addItem("All categories");
        for (String category : categories) {
            categoryFilter.addItem(category);
        }

        JButton searchButton = new JButton("Search");
        JButton resetButton = new JButton("Reset");

        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panel.add(new JLabel("Search:"));
        panel.add(searchField);
        panel.add(categoryFilter);
        panel.add(searchButton);
        panel.add(resetButton);

        searchButton.addActionListener(event -> searchRecords());
        resetButton.addActionListener(event -> refreshTable());

        JOptionPane.showMessageDialog(
            this, panel, "MICROSOFT SEARCH CENTER",
            JOptionPane.PLAIN_MESSAGE
        );
    }

    // Performs the search using name, category, and details.
    private void searchRecords() {
        String query = searchField.getText().trim().toLowerCase();
        String category = categoryFilter.getSelectedItem().toString();
        model.setRowCount(0);

        for (String[] record : records) {
            boolean textMatches =
                record[2].toLowerCase().contains(query) ||
                record[1].toLowerCase().contains(query) ||
                record[3].toLowerCase().contains(query);

            boolean categoryMatches =
                category.equals("All categories") ||
                record[1].equals(category);

            if (textMatches && categoryMatches) {
                model.addRow(record);
            }
        }
        updateTotal();
        setStatus("Search completed");
    }

    // Creates a summary report.
    private void showReports() {
        String report =
            "====================================\n" +
            " MICROSOFT SMART TECHNOLOGY REPORT\n" +
            "====================================\n\n" +
            "Total records: " + records.size() + "\n" +
            "Users: " + countCategory("Users") + "\n" +
            "Employees: " + countCategory("Employees") + "\n" +
            "Students: " + countCategory("Students") + "\n" +
            "Projects: " + countCategory("Projects") + "\n" +
            "Finance: " + countCategory("Finance") + "\n\n" +
            "Application version: 1.0\n" +
            "Status: Operational\n";

        JTextArea area = new JTextArea(report, 18, 42);
        area.setEditable(false);
        area.setFont(new Font("Monospaced", Font.PLAIN, 14));

        JOptionPane.showMessageDialog(
            this, new JScrollPane(area), "SYSTEM REPORT",
            JOptionPane.INFORMATION_MESSAGE
        );
        setStatus("Report generated");
    }

    // Counts records in one category.
    private int countCategory(String category) {
        int count = 0;
        for (String[] record : records) {
            if (record[1].equals(category)) count++;
        }
        return count;
    }

    // Saves all records to a local data file.
    private void saveData() {
        try (PrintWriter writer = new PrintWriter(
                new FileWriter(FILE_NAME))) {
            for (String[] record : records) {
                writer.println(
                    encode(record[0]) + "," +
                    encode(record[1]) + "," +
                    encode(record[2]) + "," +
                    encode(record[3])
                );
            }
            setStatus("Data saved successfully");
        } catch (IOException error) {
            showMessage("Error saving data: " + error.getMessage());
        }
    }

    // Loads records from the local data file.
    private void loadData() {
        records.clear();
        File file = new File(FILE_NAME);
        if (!file.exists()) return;

        try (BufferedReader reader =
                new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = decode(line);
                if (parts.length == 4) records.add(parts);
            }
            setStatus("Data loaded successfully");
        } catch (IOException error) {
            showMessage("Error loading data: " + error.getMessage());
        }
    }

    // Encodes a value so commas and line breaks do not break the file.
    private String encode(String value) {
        return Base64.getEncoder().encodeToString(
            value.getBytes(StandardCharsets.UTF_8)
        );
    }

    // Decodes one saved data row.
    private String[] decode(String line) {
        String[] parts = line.split(",", -1);
        String[] result = new String[parts.length];

        try {
            for (int index = 0; index < parts.length; index++) {
                result[index] = new String(
                    Base64.getDecoder().decode(parts[index]),
                    StandardCharsets.UTF_8
                );
            }
        } catch (IllegalArgumentException error) {
            return new String[0];
        }
        return result;
    }

    // Finds a record by its unique ID.
    private String[] findRecord(String id) {
        for (String[] record : records) {
            if (record[0].equals(id)) return record;
        }
        return null;
    }

    // Refreshes the table with every record.
    private void refreshTable() {
        if (model == null) return;
        model.setRowCount(0);
        for (String[] record : records) model.addRow(record);
        updateTotal();
        setStatus("Table refreshed");
    }

    // Updates the record count below the table.
    private void updateTotal() {
        if (totalLabel != null) {
            totalLabel.setText("Total records: " + model.getRowCount());
        }
    }

    // Displays application information.
    private void showAbout() {
        JOptionPane.showMessageDialog(
            this,
            "MICROSOFT SMART TECHNOLOGY\n\n" +
            "Independent Java desktop project\n" +
            "Version: 1.0\n" +
            "Technology: Java Swing\n" +
            "Purpose: Enterprise record management\n\n" +
            "This is an independent project and is not an\n" +
            "official Microsoft product or endorsement.",
            "ABOUT THE APPLICATION",
            JOptionPane.INFORMATION_MESSAGE
        );
    }

    // Asks before closing and saves current data.
    private void exitApplication() {
        int answer = JOptionPane.showConfirmDialog(
            this, "Save data and close the application?",
            APP_NAME, JOptionPane.YES_NO_CANCEL_OPTION
        );

        if (answer == JOptionPane.YES_OPTION) {
            saveData();
            dispose();
            System.exit(0);
        } else if (answer == JOptionPane.NO_OPTION) {
            dispose();
            System.exit(0);
        }
    }

    // Updates the status bar if it has already been created.
    private void setStatus(String message) {
        if (statusLabel != null) {
            statusLabel.setText(" " + message);
        }
    }

    // Displays a simple information dialog.
    private void showMessage(String message) {
        JOptionPane.showMessageDialog(
            this, message, APP_NAME, JOptionPane.INFORMATION_MESSAGE
        );
    }

    // Application entry point.
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(
                    UIManager.getSystemLookAndFeelClassName()
                );
            } catch (Exception error) {
                System.out.println("Using default interface.");
            }

            MicrosoftSmartTechnology application =
                new MicrosoftSmartTechnology();
            application.setVisible(true);
        });
    }
}
