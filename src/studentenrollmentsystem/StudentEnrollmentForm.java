
package studentenrollmentsystem;

import javax.swing.*;
import java.awt.*;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.LocalDate;
import java.time.Duration;
import com.google.gson.*;

public class StudentEnrollmentForm extends JFrame {

    private static final String TOKEN =
            System.getenv("JPDB_TOKEN");

    private static final String DB_NAME = "SCHOOL-DB";
    private static final String REL_NAME = "STUDENT-TABLE";
    private static final String BASE_URL =
            "https://api.login2explore.com:5577";

    private final JTextField rollField = new JTextField();
    private final JTextField nameField = new JTextField();
    private final JTextField classField = new JTextField();
    private final JTextField birthField = new JTextField();
    private final JTextField addressField = new JTextField();
    private final JTextField enrollmentField = new JTextField();

    private final JButton saveButton = new JButton("Save");
    private final JButton updateButton = new JButton("Update");
    private final JButton resetButton = new JButton("Reset");

    private int recordNo = -1;
    private boolean checked = false;

    private final HttpClient client = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();

    public StudentEnrollmentForm() {

        setTitle("Student Enrollment System");
        setSize(600, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel panel = new JPanel(null);
        panel.setBackground(new Color(240, 245, 250));

        JLabel title = new JLabel(
                "Student Enrollment Form",
                SwingConstants.CENTER);

        title.setFont(new Font("Arial", Font.BOLD, 24));
        title.setBounds(30, 20, 520, 40);
        panel.add(title);

        addField(panel, "Roll Number:", rollField, 85);
        addField(panel, "Full Name:", nameField, 135);
        addField(panel, "Class:", classField, 185);
        addField(panel, "Birth Date:", birthField, 235);
        addField(panel, "Address:", addressField, 285);
        addField(panel, "Enrollment Date:", enrollmentField, 335);

        birthField.setToolTipText("YYYY-MM-DD");
        enrollmentField.setToolTipText("YYYY-MM-DD");

        saveButton.setBounds(100, 400, 110, 35);
        updateButton.setBounds(240, 400, 110, 35);
        resetButton.setBounds(380, 400, 110, 35);

        panel.add(saveButton);
        panel.add(updateButton);
        panel.add(resetButton);

        add(panel);

        rollField.addActionListener(e -> checkStudent());

        rollField.addFocusListener(
                new java.awt.event.FocusAdapter() {

            @Override
            public void focusLost(java.awt.event.FocusEvent e) {

                if (!e.isTemporary()
                        && !checked
                        && !rollField.getText().trim().isEmpty()
                        && e.getOppositeComponent() != resetButton) {

                    checkStudent();
                }
            }
        });

        saveButton.addActionListener(e -> saveStudent());
        updateButton.addActionListener(e -> updateStudent());
        resetButton.addActionListener(e -> resetForm());

        resetForm();
    }

    private void addField(JPanel panel, String label,
                          JTextField field, int y) {

        JLabel lbl = new JLabel(label);

        lbl.setFont(new Font("Arial", Font.BOLD, 14));
        lbl.setBounds(50, y, 150, 30);

        field.setBounds(210, y, 310, 30);
        field.setFont(new Font("Arial", Font.PLAIN, 14));

        panel.add(lbl);
        panel.add(field);
    }

    private JsonObject createRequest(String command) {

        JsonObject request = new JsonObject();

        request.addProperty("token", TOKEN);
        request.addProperty("cmd", command);
        request.addProperty("dbName", DB_NAME);
        request.addProperty("rel", REL_NAME);

        return request;
    }

    private JsonObject sendRequest(JsonObject request,
                                   String endpoint) throws Exception {

        if (TOKEN == null || TOKEN.isBlank()) {

            throw new Exception(
                    "Please configure JPDB_TOKEN environment variable.");
        }

        HttpRequest httpRequest = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + endpoint))
                .timeout(Duration.ofSeconds(15))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(
                        request.toString()))
                .build();

        HttpResponse<String> response = client.send(
                httpRequest,
                HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {

            throw new Exception(
                    "HTTP Error: " + response.statusCode());
        }

        return JsonParser.parseString(response.body())
                .getAsJsonObject();
    }

    private boolean checking = false;

    private void checkStudent() {

        String roll = rollField.getText().trim();

        if (roll.isEmpty() || checked || checking) {
            return;
        }

        checking = true;

        try {

            JsonObject request = createRequest("GET_BY_KEY");

            JsonObject key = new JsonObject();
            key.addProperty("Roll-No", roll);

            request.add("jsonStr", key);

            JsonObject response = sendRequest(
                    request, "/api/irl");

            int status = response.get("status").getAsInt();

            if (status == 200) {

                JsonElement dataElement = response.get("data");

                JsonObject data;

                if (dataElement.isJsonObject()) {

                    data = dataElement.getAsJsonObject();

                } else {

                    data = JsonParser.parseString(
                            dataElement.getAsString())
                            .getAsJsonObject();
                }

                recordNo = data.get("rec_no").getAsInt();

                JsonObject record =
                        data.getAsJsonObject("record");

                nameField.setText(
                        getValue(record, "Full-Name"));

                classField.setText(
                        getValue(record, "Class"));

                birthField.setText(
                        getValue(record, "Birth-Date"));

                addressField.setText(
                        getValue(record, "Address"));

                enrollmentField.setText(
                        getValue(record, "Enrollment-Date"));

                saveButton.setEnabled(false);
                updateButton.setEnabled(true);

            } else if (status == 400
                    && getValue(response, "message")
                    .toLowerCase(java.util.Locale.ROOT)
                    .contains("not found")) {

                recordNo = -1;

                saveButton.setEnabled(true);
                updateButton.setEnabled(false);

            } else {

                JOptionPane.showMessageDialog(this,
                        "Database Error: "
                        + getValue(response, "message"));

                return;
            }

            checked = true;

            rollField.setEnabled(false);
            enableFields(true);
            nameField.requestFocusInWindow();

        } catch (Exception e) {

            showError(e);

        } finally {

            checking = false;
        }
    }

    private String getValue(JsonObject object, String key) {

        if (object.has(key) && !object.get(key).isJsonNull()) {

            return object.get(key).getAsString();
        }

        return "";
    }

    private JsonObject getStudentData() {

        JsonObject student = new JsonObject();

        student.addProperty("Roll-No",
                rollField.getText().trim());

        student.addProperty("Full-Name",
                nameField.getText().trim());

        student.addProperty("Class",
                classField.getText().trim());

        student.addProperty("Birth-Date",
                birthField.getText().trim());

        student.addProperty("Address",
                addressField.getText().trim());

        student.addProperty("Enrollment-Date",
                enrollmentField.getText().trim());

        return student;
    }

    private boolean validateFields() {

        if (rollField.getText().trim().isEmpty()
                || nameField.getText().trim().isEmpty()
                || classField.getText().trim().isEmpty()
                || birthField.getText().trim().isEmpty()
                || addressField.getText().trim().isEmpty()
                || enrollmentField.getText().trim().isEmpty()) {

            JOptionPane.showMessageDialog(this,
                    "Please fill all fields!");

            return false;
        }

        try {

            LocalDate birth = LocalDate.parse(
                    birthField.getText().trim());

            LocalDate enrollment = LocalDate.parse(
                    enrollmentField.getText().trim());

            if (birth.isAfter(LocalDate.now())
                    || enrollment.isBefore(birth)) {

                JOptionPane.showMessageDialog(this,
                        "Please enter valid dates!");

                return false;
            }

        } catch (Exception e) {

            JOptionPane.showMessageDialog(this,
                    "Date format must be YYYY-MM-DD");

            return false;
        }

        return true;
    }

    private void saveStudent() {

        if (!checked || recordNo != -1 || !validateFields()) {
            return;
        }

        try {

            JsonObject request = createRequest("PUT");

            request.add("jsonStr", getStudentData());

            JsonObject response = sendRequest(
                    request, "/api/iml");

            if (response.get("status").getAsInt() == 200) {

                JOptionPane.showMessageDialog(this,
                        "Student Saved Successfully!");

                resetForm();

            } else {

                JOptionPane.showMessageDialog(this,
                        "Save Failed: "
                        + getValue(response, "message"));
            }

        } catch (Exception e) {

            showError(e);
        }
    }

    private void updateStudent() {

        if (recordNo == -1 || !validateFields()) {
            return;
        }

        try {

            JsonObject request = createRequest("UPDATE");

            JsonObject updateData = new JsonObject();

            updateData.add(
                    String.valueOf(recordNo),
                    getStudentData());

            request.add("jsonStr", updateData);

            JsonObject response = sendRequest(
                    request, "/api/iml");

            if (response.get("status").getAsInt() == 200) {

                JOptionPane.showMessageDialog(this,
                        "Student Updated Successfully!");

                resetForm();

            } else {

                JOptionPane.showMessageDialog(this,
                        "Update Failed: "
                        + getValue(response, "message"));
            }

        } catch (Exception e) {

            showError(e);
        }
    }

    private void showError(Exception e) {

        JOptionPane.showMessageDialog(
                this,
                "Unable to complete database request.\n"
                + e.getMessage(),
                "Connection Error",
                JOptionPane.ERROR_MESSAGE);
    }

    private void enableFields(boolean enabled) {

        nameField.setEnabled(enabled);
        classField.setEnabled(enabled);
        birthField.setEnabled(enabled);
        addressField.setEnabled(enabled);
        enrollmentField.setEnabled(enabled);
    }

    private void resetForm() {

        rollField.setText("");
        nameField.setText("");
        classField.setText("");
        birthField.setText("");
        addressField.setText("");
        enrollmentField.setText("");

        recordNo = -1;
        checked = false;

        rollField.setEnabled(true);
        enableFields(false);

        saveButton.setEnabled(false);
        updateButton.setEnabled(false);
        resetButton.setEnabled(true);

        rollField.requestFocusInWindow();
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            new StudentEnrollmentForm().setVisible(true);
        });
    }
}
