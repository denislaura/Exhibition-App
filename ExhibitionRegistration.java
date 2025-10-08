/*
ExhibitionRegistration.java
Java Swing GUI for Exhibition Registration System
Uses UCanAccess JDBC driver to connect to VUE_Exhibition.accdb (placed in project root).
Features: Register, Search, Update, Delete, Clear, Exit. JFileChooser for ID image.
PreparedStatements, input validation, exception handling included.
*/
import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.io.File;

public class ExhibitionRegistration extends JFrame {

```
// UI components
private JTextField txtRegID, txtName, txtDept, txtPartner, txtContact, txtEmail;
private JLabel lblImage;
private String imagePath = "";
// DB path (place VUE_Exhibition.accdb in same folder as .class or provide full path)
private final String DB_PATH = "VUE_Exhibition.accdb";
private final String DB_URL = "jdbc:ucanaccess://" + DB_PATH;

public ExhibitionRegistration() {
    initComponents();
}

private void initComponents() {
    setTitle("VUE Exhibition Registration System");
    setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    setSize(820, 480);
    setLocationRelativeTo(null);

    JPanel main = new JPanel(new BorderLayout(10, 10));
    JPanel form = new JPanel(new GridBagLayout());
    GridBagConstraints gbc = new GridBagConstraints();
    gbc.insets = new Insets(6, 6, 6, 6);
    gbc.anchor = GridBagConstraints.WEST;

    // Row 0
    gbc.gridx = 0; gbc.gridy = 0;
    form.add(new JLabel("Registration ID:"), gbc);
    gbc.gridx = 1;
    txtRegID = new JTextField(18);
    form.add(txtRegID, gbc);

    gbc.gridx = 2;
    form.add(new JLabel("Participant Name:"), gbc);
    gbc.gridx = 3;
    txtName = new JTextField(18);
    form.add(txtName, gbc);

    // Row 1
    gbc.gridx = 0; gbc.gridy = 1;
    form.add(new JLabel("University Department:"), gbc);
    gbc.gridx = 1;
    txtDept = new JTextField(18);
    form.add(txtDept, gbc);

    gbc.gridx = 2;
    form.add(new JLabel("Dancing Partner:"), gbc);
    gbc.gridx = 3;
    txtPartner = new JTextField(18);
    form.add(txtPartner, gbc);

    // Row 2
    gbc.gridx = 0; gbc.gridy = 2;
    form.add(new JLabel("Contact Number:"), gbc);
    gbc.gridx = 1;
    txtContact = new JTextField(18);
    form.add(txtContact, gbc);

    gbc.gridx = 2;
    form.add(new JLabel("Email Address:"), gbc);
    gbc.gridx = 3;
    txtEmail = new JTextField(18);
    form.add(txtEmail, gbc);

    // Row 3 - Image panel
    gbc.gridx = 0; gbc.gridy = 3;
    form.add(new JLabel("University ID Image:"), gbc);
    gbc.gridx = 1; gbc.gridwidth = 3;
    JPanel imgPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
    lblImage = new JLabel();
    lblImage.setPreferredSize(new Dimension(200, 140));
    lblImage.setBorder(BorderFactory.createLineBorder(Color.GRAY));
    imgPanel.add(lblImage);

    JButton btnChoose = new JButton("Choose Image");
    btnChoose.addActionListener(e -> selectImage());
    imgPanel.add(btnChoose);

    form.add(imgPanel, gbc);
    gbc.gridwidth = 1;

    // Buttons row
    JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 10));
    JButton btnRegister = new JButton("Register");
    JButton btnSearch = new JButton("Search");
    JButton btnUpdate = new JButton("Update");
    JButton btnDelete = new JButton("Delete");
    JButton btnClear = new JButton("Clear");
    JButton btnExit = new JButton("Exit");

    btnPanel.add(btnRegister);
    btnPanel.add(btnSearch);
    btnPanel.add(btnUpdate);
    btnPanel.add(btnDelete);
    btnPanel.add(btnClear);
    btnPanel.add(btnExit);

    // Action listeners
    btnRegister.addActionListener(e -> registerParticipant());
    btnSearch.addActionListener(e -> searchParticipant());
    btnUpdate.addActionListener(e -> updateParticipant());
    btnDelete.addActionListener(e -> deleteParticipant());
    btnClear.addActionListener(e -> clearForm());
    btnExit.addActionListener(e -> System.exit(0));

    main.add(form, BorderLayout.CENTER);
    main.add(btnPanel, BorderLayout.SOUTH);

    add(main);
}

// Select image using JFileChooser
private void selectImage() {
    JFileChooser chooser = new JFileChooser();
    chooser.setFileFilter(new FileNameExtensionFilter("Image files", "jpg", "jpeg", "png", "gif"));
    int option = chooser.showOpenDialog(this);
    if (option == JFileChooser.APPROVE_OPTION) {
        File file = chooser.getSelectedFile();
        imagePath = file.getAbsolutePath();
        lblImage.setIcon(scaleImage(imagePath, lblImage.getWidth(), lblImage.getHeight()));
    }
}

// Scale image to fit label
private ImageIcon scaleImage(String path, int w, int h) {
    ImageIcon icon = new ImageIcon(path);
    Image img = icon.getImage();
    Image scaled = img.getScaledInstance(w, h, Image.SCALE_SMOOTH);
    return new ImageIcon(scaled);
}

// Input validation
private boolean validateInput(boolean requireAll) {
    String reg = txtRegID.getText().trim();
    String name = txtName.getText().trim();
    String dept = txtDept.getText().trim();
    String contact = txtContact.getText().trim();
    String email = txtEmail.getText().trim();

    if (requireAll) {
        if (reg.isEmpty() || name.isEmpty() || dept.isEmpty() || contact.isEmpty() || email.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill all required fields.", "Validation", JOptionPane.WARNING_MESSAGE);
            return false;
        }
    } else {
        if (reg.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Registration ID is required.", "Validation", JOptionPane.WARNING_MESSAGE);
            return false;
        }
    }

    if (!email.isEmpty() && !isValidEmail(email)) {
        JOptionPane.showMessageDialog(this, "Please enter a valid email address.", "Validation", JOptionPane.WARNING_MESSAGE);
        return false;
    }

    if (!contact.isEmpty() && !isValidPhone(contact)) {
        JOptionPane.showMessageDialog(this, "Contact number should contain only digits (7-15 digits).", "Validation", JOptionPane.WARNING_MESSAGE);
        return false;
    }

    return true;
}

private boolean isValidEmail(String email) {
    return email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$");
}

private boolean isValidPhone(String phone) {
    return phone.matches("\\d{7,15}");
}

// Register (Insert)
private void registerParticipant() {
    if (!validateInput(true)) return;

    String sql = "INSERT INTO Participants (RegistrationID, ParticipantName, UniversityDepartment, DancingPartner, ContactNumber, EmailAddress, IDImagePath) VALUES (?, ?, ?, ?, ?, ?, ?)";
    try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
        ps.setString(1, txtRegID.getText().trim());
        ps.setString(2, txtName.getText().trim());
        ps.setString(3, txtDept.getText().trim());
        ps.setString(4, txtPartner.getText().trim());
        ps.setString(5, txtContact.getText().trim());
        ps.setString(6, txtEmail.getText().trim());
        ps.setString(7, imagePath);

        int rows = ps.executeUpdate();
        if (rows > 0) {
            JOptionPane.showMessageDialog(this, "Participant registered successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
            clearForm();
        } else {
            JOptionPane.showMessageDialog(this, "Registration failed. No rows inserted.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    } catch (SQLException ex) {
        JOptionPane.showMessageDialog(this, "Error during registration: " + ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
    }
}

// Search (Retrieve by Registration ID)
private void searchParticipant() {
    if (!validateInput(false)) return;

    String sql = "SELECT * FROM Participants WHERE RegistrationID = ?";
    try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
        ps.setString(1, txtRegID.getText().trim());
        try (ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                txtName.setText(rs.getString("ParticipantName"));
                txtDept.setText(rs.getString("UniversityDepartment"));
                txtPartner.setText(rs.getString("DancingPartner"));
                txtContact.setText(rs.getString("ContactNumber"));
                txtEmail.setText(rs.getString("EmailAddress"));
                imagePath = rs.getString("IDImagePath");
                if (imagePath != null && !imagePath.trim().isEmpty() && new File(imagePath).exists()) {
                    lblImage.setIcon(scaleImage(imagePath, lblImage.getWidth(), lblImage.getHeight()));
                } else {
                    lblImage.setIcon(null);
                }
                JOptionPane.showMessageDialog(this, "Participant found.", "Found", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "No participant found with that Registration ID.", "Not Found", JOptionPane.INFORMATION_MESSAGE);
            }
        }
    } catch (SQLException ex) {
        JOptionPane.showMessageDialog(this, "Error during search: " + ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
    }
}

// Update (Modify)
private void updateParticipant() {
    if (!validateInput(true)) return;

    String sql = "UPDATE Participants SET ParticipantName=?, UniversityDepartment=?, DancingPartner=?, ContactNumber=?, EmailAddress=?, IDImagePath=? WHERE RegistrationID=?";
    try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
        ps.setString(1, txtName.getText().trim());
        ps.setString(2, txtDept.getText().trim());
        ps.setString(3, txtPartner.getText().trim());
        ps.setString(4, txtContact.getText().trim());
        ps.setString(5, txtEmail.getText().trim());
        ps.setString(6, imagePath);
        ps.setString(7, txtRegID.getText().trim());

        int rows = ps.executeUpdate();
        if (rows > 0) {
            JOptionPane.showMessageDialog(this, "Participant updated successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this, "Update failed: no matching Registration ID.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    } catch (SQLException ex) {
        JOptionPane.showMessageDialog(this, "Error during update: " + ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
    }
}

// Delete (Remove)
private void deleteParticipant() {
    if (!validateInput(false)) return;

    int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete this participant?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
    if (confirm != JOptionPane.YES_OPTION) return;

    String sql = "DELETE FROM Participants WHERE RegistrationID = ?";
    try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
        ps.setString(1, txtRegID.getText().trim());
        int rows = ps.executeUpdate();
        if (rows > 0) {
            JOptionPane.showMessageDialog(this, "Participant deleted successfully.", "Deleted", JOptionPane.INFORMATION_MESSAGE);
            clearForm();
        } else {
            JOptionPane.showMessageDialog(this, "Delete failed: Registration ID not found.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    } catch (SQLException ex) {
        JOptionPane.showMessageDialog(this, "Error during delete: " + ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
    }
}

// Clear form
private void clearForm() {
    txtRegID.setText("");
    txtName.setText("");
    txtDept.setText("");
    txtPartner.setText("");
    txtContact.setText("");
    txtEmail.setText("");
    imagePath = "";
    lblImage.setIcon(null);
}

// Get DB connection
private Connection getConnection() throws SQLException {
    try {
        Class.forName("net.ucanaccess.jdbc.UcanaccessDriver");
    } catch (ClassNotFoundException e) {
        throw new SQLException("UCanAccess driver not found. Ensure the ucanaccess jar and dependencies are in classpath.", e);
    }
    return DriverManager.getConnection(DB_URL);
}

public static void main(String[] args) {
    SwingUtilities.invokeLater(() -> {
        ExhibitionRegistration app = new ExhibitionRegistration();
        app.setVisible(true);
    });
}
```
private final String DB_PATH = "VUE_Exhibition.accdb";

}
