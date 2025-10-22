package chatapp;

import javax.swing.*;
import java.awt.event.*;
import java.sql.*;

public class Register extends JFrame implements ActionListener {

    private final String jdbcUrl;
    private final String dbUser;
    private final String dbPass;

    private JTextField usernameField;
    private JPasswordField passwordField;
    private JPasswordField confirmField;
    private JRadioButton serverRadio;
    private JRadioButton clientRadio;
    private JButton createButton;

    public Register(String jdbcUrl, String dbUser, String dbPass) {
        this.jdbcUrl = jdbcUrl;
        this.dbUser = dbUser;
        this.dbPass = dbPass;

        setTitle("ChatApp - Register");
        setSize(420, 380);
        setLayout(null);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JLabel title = new JLabel("Create new account");
        title.setBounds(130, 20, 200, 30);
        add(title);

        JLabel userLabel = new JLabel("Username:");
        userLabel.setBounds(50, 70, 100, 30);
        add(userLabel);

        usernameField = new JTextField();
        usernameField.setBounds(150, 70, 200, 30);
        add(usernameField);

        JLabel passLabel = new JLabel("Password:");
        passLabel.setBounds(50, 120, 100, 30);
        add(passLabel);

        passwordField = new JPasswordField();
        passwordField.setBounds(150, 120, 200, 30);
        add(passwordField);

        JLabel confirmLabel = new JLabel("Confirm:");
        confirmLabel.setBounds(50, 170, 100, 30);
        add(confirmLabel);

        confirmField = new JPasswordField();
        confirmField.setBounds(150, 170, 200, 30);
        add(confirmField);

        // Role selection
        JLabel roleLabel = new JLabel("Register as:");
        roleLabel.setBounds(50, 215, 100, 30);
        add(roleLabel);

        serverRadio = new JRadioButton("Server");
        serverRadio.setBounds(150, 215, 90, 30);
        clientRadio = new JRadioButton("Client");
        clientRadio.setBounds(250, 215, 90, 30);
        ButtonGroup group = new ButtonGroup();
        group.add(serverRadio);
        group.add(clientRadio);
        clientRadio.setSelected(true); // default

        add(serverRadio);
        add(clientRadio);

        createButton = new JButton("Create Account");
        createButton.setBounds(120, 260, 180, 35);
        createButton.addActionListener(this);
        add(createButton);

        setVisible(true);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());
        String confirm = new String(confirmField.getPassword());
        String role = serverRadio.isSelected() ? "server" : "client";

        if (username.isEmpty() || password.isEmpty() || confirm.isEmpty()) {
            JOptionPane.showMessageDialog(this, "All fields are required.", "Missing fields", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!password.equals(confirm)) {
            JOptionPane.showMessageDialog(this, "Passwords do not match.", "Validation error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (username.length() < 3) {
            JOptionPane.showMessageDialog(this, "Username must be at least 3 characters.", "Validation error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (password.length() < 4) {
            JOptionPane.showMessageDialog(this, "Password must be at least 4 characters.", "Validation error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Insert into DB
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            try (Connection con = DriverManager.getConnection(jdbcUrl, dbUser, dbPass)) {
                String insert = "INSERT INTO users (username, password, role) VALUES (?, ?, ?)";
                try (PreparedStatement pst = con.prepareStatement(insert)) {
                    pst.setString(1, username);
                    pst.setString(2, password); // plain text for demo
                    pst.setString(3, role);
                    pst.executeUpdate();
                    JOptionPane.showMessageDialog(this, "Account created. You can login now.", "Success", JOptionPane.INFORMATION_MESSAGE);
                    this.dispose();
                }
            }
        } catch (SQLIntegrityConstraintViolationException dup) {
            JOptionPane.showMessageDialog(this, "Username already taken. Choose another.", "Duplicate username", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(), "DB Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // test main (optional)
    public static void main(String[] args) {
        // example: pass jdbc url and credentials; change password accordingly
        new Register("jdbc:mysql://localhost:3306/chatdb?useSSL=false&serverTimezone=UTC", "root", "845438@#@");
    }
}
