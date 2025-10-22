package chatapp;

import javax.swing.*;
import java.awt.event.*;
import java.sql.*;

public class Login extends JFrame implements ActionListener {

    private final String jdbcUrl = "jdbc:mysql://localhost:3306/chatdb?useSSL=false&serverTimezone=UTC";
    private final String dbUser = "root";
    private final String dbPass = "845438@#@"; // <-- replace

    private JTextField usernameField;
    private JPasswordField passwordField;
    private JButton loginButton;
    private JButton registerButton;
    private JRadioButton serverRadio;
    private JRadioButton clientRadio;

    public Login() {
        setTitle("ChatApp - Login");
        setSize(460, 340);
        setLayout(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JLabel userLabel = new JLabel("Username:");
        userLabel.setBounds(50, 60, 100, 30);
        add(userLabel);

        usernameField = new JTextField();
        usernameField.setBounds(160, 60, 240, 30);
        add(usernameField);

        JLabel passLabel = new JLabel("Password:");
        passLabel.setBounds(50, 110, 100, 30);
        add(passLabel);

        passwordField = new JPasswordField();
        passwordField.setBounds(160, 110, 240, 30);
        add(passwordField);

        // Role selection on login
        JLabel roleLabel = new JLabel("Login as:");
        roleLabel.setBounds(50, 155, 100, 30);
        add(roleLabel);

        serverRadio = new JRadioButton("Server");
        serverRadio.setBounds(160, 155, 90, 30);
        clientRadio = new JRadioButton("Client");
        clientRadio.setBounds(260, 155, 90, 30);
        ButtonGroup group = new ButtonGroup();
        group.add(serverRadio);
        group.add(clientRadio);
        clientRadio.setSelected(true); // default
        add(serverRadio);
        add(clientRadio);

        loginButton = new JButton("Login");
        loginButton.setBounds(160, 200, 110, 36);
        loginButton.addActionListener(this);
        add(loginButton);

        registerButton = new JButton("Register");
        registerButton.setBounds(300, 200, 110, 36);
        registerButton.addActionListener(e -> new Register(jdbcUrl, dbUser, dbPass));
        add(registerButton);

        setVisible(true);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());
        String selectedRole = serverRadio.isSelected() ? "server" : "client";

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter username and password", "Missing fields", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // authenticate and fetch role
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            try (Connection con = DriverManager.getConnection(jdbcUrl, dbUser, dbPass)) {
                String q = "SELECT role FROM users WHERE username = ? AND password = ?";
                try (PreparedStatement pst = con.prepareStatement(q)) {
                    pst.setString(1, username);
                    pst.setString(2, password);
                    try (ResultSet rs = pst.executeQuery()) {
                        if (rs.next()) {
                            String storedRole = rs.getString("role");
                            if (!storedRole.equalsIgnoreCase(selectedRole)) {
                                JOptionPane.showMessageDialog(this,
                                        "Account role is '" + storedRole + "'.\nPlease select the correct role to login.",
                                        "Role mismatch", JOptionPane.WARNING_MESSAGE);
                                return;
                            }

                            // success -> open proper window and pass username
                            SwingUtilities.invokeLater(() -> {
                                if (storedRole.equalsIgnoreCase("server")) {
                                    new Server(username); // PASS username to Server
                                } else {
                                    new Client(username); // PASS username to Client
                                }
                            });

                            this.dispose();
                        } else {
                            JOptionPane.showMessageDialog(this, "Invalid username or password.", "Login failed", JOptionPane.ERROR_MESSAGE);
                        }
                    }
                }
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(), "DB Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(Login::new);
    }
}
