import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;

public class StudentsPanel extends JFrame {
    private static final String DATA_FILE = "students.csv";

    private JPanel mainPanel;
    private JTable studentTable;
    private JButton addNewButton;
    private JButton deleteButton;
    private JButton editButton;
    private DefaultTableModel model;

    public StudentsPanel() {
        setTitle("Student Registration");
        setSize(800, 600);
        setContentPane(mainPanel);

        String[] columnNames = {
                "ID",
                "Name",
                "Age",
                "Email",
                "Phone"
        };

        model = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        studentTable.setModel(model);
        studentTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        loadStudents();

        addNewButton.addActionListener(e -> addStudent());
        editButton.addActionListener(e -> editStudent());
        deleteButton.addActionListener(e -> deleteStudent());

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private void addStudent() {
        String[] data = showStudentDialog("Add New Student", "", "", "", "");
        if (data != null) {
            String id = String.valueOf(getNextId());
            model.addRow(new Object[]{id, data[0], data[1], data[2], data[3]});
            saveStudents();
        }
    }

    private void editStudent() {
        int selectedRow = studentTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please select a student to edit.",
                    "No Selection",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        String currentName = model.getValueAt(selectedRow, 1).toString();
        String currentAge = model.getValueAt(selectedRow, 2).toString();
        String currentEmail = model.getValueAt(selectedRow, 3).toString();
        String currentPhone = model.getValueAt(selectedRow, 4).toString();

        String[] data = showStudentDialog("Edit Student", currentName, currentAge, currentEmail, currentPhone);
        if (data != null) {
            model.setValueAt(data[0], selectedRow, 1);
            model.setValueAt(data[1], selectedRow, 2);
            model.setValueAt(data[2], selectedRow, 3);
            model.setValueAt(data[3], selectedRow, 4);
            saveStudents();
        }
    }

    private void deleteStudent() {
        int selectedRow = studentTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please select a student to delete.",
                    "No Selection",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete this student?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm == JOptionPane.YES_OPTION) {
            model.removeRow(selectedRow);
            saveStudents();
        }
    }

    private void loadStudents() {
        Path path = Paths.get(DATA_FILE);
        if (!Files.exists(path)) {
            model.addRow(new Object[]{"1", "Abdallah", "23", "asdad@gmail.com", "12456789"});
            saveStudents();
            return;
        }

        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            String line;
            boolean isFirstLine = true;
            while ((line = reader.readLine()) != null) {
                if (isFirstLine) {
                    isFirstLine = false;
                    if (line.equalsIgnoreCase("ID,Name,Age,Email,Phone")) {
                        continue;
                    }
                }
                if (line.trim().isEmpty()) {
                    continue;
                }
                String[] fields = parseCsvLine(line);
                if (fields.length == 5) {
                    model.addRow(fields);
                }
            }
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Failed to load students: " + ex.getMessage(),
                    "Load Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void saveStudents() {
        Path path = Paths.get(DATA_FILE);
        try (BufferedWriter writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
            writer.write("ID,Name,Age,Email,Phone");
            writer.newLine();
            for (int i = 0; i < model.getRowCount(); i++) {
                String[] row = new String[5];
                for (int j = 0; j < 5; j++) {
                    Object value = model.getValueAt(i, j);
                    row[j] = escapeCsv(value == null ? "" : value.toString());
                }
                writer.write(String.join(",", row));
                writer.newLine();
            }
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Failed to save students: " + ex.getMessage(),
                    "Save Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private String escapeCsv(String value) {
        if (value.contains(",") || value.contains("\"") || value.contains("\n") || value.contains("\r")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }

    private String[] parseCsvLine(String line) {
        List<String> fields = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;

        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (inQuotes) {
                if (c == '\"') {
                    if (i + 1 < line.length() && line.charAt(i + 1) == '\"') {
                        current.append('\"');
                        i++;
                    } else {
                        inQuotes = false;
                    }
                } else {
                    current.append(c);
                }
            } else {
                if (c == '\"') {
                    inQuotes = true;
                } else if (c == ',') {
                    fields.add(current.toString());
                    current.setLength(0);
                } else {
                    current.append(c);
                }
            }
        }
        fields.add(current.toString());
        return fields.toArray(new String[0]);
    }

    private String[] showStudentDialog(String title, String name, String age, String email, String phone) {
        JTextField nameField = new JTextField(name, 20);
        JTextField ageField = new JTextField(age, 20);
        JTextField emailField = new JTextField(email, 20);
        JTextField phoneField = new JTextField(phone, 20);

        JPanel formPanel = new JPanel(new GridLayout(4, 2, 8, 8));
        formPanel.add(new JLabel("Name:"));
        formPanel.add(nameField);
        formPanel.add(new JLabel("Age:"));
        formPanel.add(ageField);
        formPanel.add(new JLabel("Email:"));
        formPanel.add(emailField);
        formPanel.add(new JLabel("Phone:"));
        formPanel.add(phoneField);

        while (true) {
            int result = JOptionPane.showConfirmDialog(
                    this,
                    formPanel,
                    title,
                    JOptionPane.OK_CANCEL_OPTION,
                    JOptionPane.PLAIN_MESSAGE
            );

            if (result != JOptionPane.OK_OPTION) {
                return null;
            }

            String newName = nameField.getText().trim();
            String newAge = ageField.getText().trim();
            String newEmail = emailField.getText().trim();
            String newPhone = phoneField.getText().trim();

            if (newName.isEmpty() || newAge.isEmpty() || newEmail.isEmpty() || newPhone.isEmpty()) {
                JOptionPane.showMessageDialog(
                        this,
                        "All fields are required.",
                        "Validation Error",
                        JOptionPane.ERROR_MESSAGE
                );
                continue;
            }

            try {
                int parsedAge = Integer.parseInt(newAge);
                if (parsedAge <= 0) {
                    throw new NumberFormatException();
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(
                        this,
                        "Age must be a positive number.",
                        "Validation Error",
                        JOptionPane.ERROR_MESSAGE
                );
                continue;
            }

            return new String[]{newName, newAge, newEmail, newPhone};
        }
    }

    private int getNextId() {
        int maxId = 0;
        for (int i = 0; i < model.getRowCount(); i++) {
            try {
                int id = Integer.parseInt(model.getValueAt(i, 0).toString());
                if (id > maxId) {
                    maxId = id;
                }
            } catch (NumberFormatException ignored) {
            }
        }
        return maxId + 1;
    }
}
