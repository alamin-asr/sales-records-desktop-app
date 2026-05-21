package org.alamin.ui;

import org.alamin.dao.UserDAO;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

public class LoginUI extends JFrame {

    private static final Color BG_MAIN   = new Color(240, 244, 252);
    private static final Color BG_PANEL  = new Color(255, 255, 255);
    private static final Color FG_TEXT   = new Color(25, 25, 35);
    private static final Color FG_LIGHT  = new Color(90, 95, 115);
    private static final Color ACCENT    = new Color(35, 95, 200);
    private static final Color FIELD_BG  = new Color(255, 255, 255);
    private static final Color FIELD_BORDER = new Color(180, 185, 210);
    private static final Color TOPBAR_BG = new Color(35, 80, 160);

    private JTextField     usernameField;
    private JPasswordField passwordField;
    private JComboBox<String> roleCombo;
    private JButton loginBtn, signUpBtn, toggleBtn;
    private boolean isLoginMode = true;

    public LoginUI() {
        setTitle("Product Sales System — Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(440, 420);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(BG_MAIN);

        // ── Title bar ──
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(TOPBAR_BG);
        topBar.setBorder(new EmptyBorder(18, 0, 18, 0));
        JLabel titleLabel = new JLabel("Product Sales System", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        titleLabel.setForeground(Color.WHITE);
        topBar.add(titleLabel, BorderLayout.CENTER);
        root.add(topBar, BorderLayout.NORTH);

        // ── Form card ──
        JPanel formPanel = new JPanel();
        formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));
        formPanel.setBackground(BG_PANEL);
        formPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(FIELD_BORDER, 1),
            new EmptyBorder(28, 38, 28, 38)));

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(BG_MAIN);
        wrapper.setBorder(new EmptyBorder(22, 38, 22, 38));
        wrapper.add(formPanel, BorderLayout.CENTER);

        // Username
        formPanel.add(mkLabel("Username"));
        formPanel.add(Box.createVerticalStrut(6));
        usernameField = mkTextField();
        formPanel.add(usernameField);
        formPanel.add(Box.createVerticalStrut(14));

        // Password
        formPanel.add(mkLabel("Password"));
        formPanel.add(Box.createVerticalStrut(6));
        passwordField = mkPasswordField();
        formPanel.add(passwordField);
        formPanel.add(Box.createVerticalStrut(14));

        // Role combo (sign-up only)
        roleCombo = new JComboBox<>(new String[]{"USER"});
        styleCombo(roleCombo);

        // Buttons
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 14, 0));
        btnPanel.setBackground(BG_PANEL);

        loginBtn  = mkButton("Login",   new Color(35, 95, 200));
        signUpBtn = mkButton("Sign Up", new Color(30, 145, 55));
        btnPanel.add(loginBtn);
        btnPanel.add(signUpBtn);
        signUpBtn.setVisible(false);

        formPanel.add(btnPanel);
        formPanel.add(Box.createVerticalStrut(14));

        // Toggle link
        toggleBtn = new JButton("Don't have an account? Sign Up");
        toggleBtn.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        toggleBtn.setForeground(ACCENT);
        toggleBtn.setBackground(BG_PANEL);
        toggleBtn.setBorderPainted(false);
        toggleBtn.setContentAreaFilled(false);
        toggleBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        toggleBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        formPanel.add(toggleBtn);

        root.add(wrapper, BorderLayout.CENTER);
        setContentPane(root);

        // ── Listeners ──
        loginBtn .addActionListener(e -> handleLogin());
        signUpBtn.addActionListener(e -> handleSignUp());
        toggleBtn.addActionListener(e -> toggleMode());

        KeyAdapter enter = new KeyAdapter() {
            @Override public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    if (isLoginMode) handleLogin(); else handleSignUp();
                }
            }
        };
        usernameField.addKeyListener(enter);
        passwordField.addKeyListener(enter);

        setVisible(true);
    }

    private void toggleMode() {
        isLoginMode = !isLoginMode;
        if (isLoginMode) {
            setTitle("Product Sales System — Login");
            loginBtn .setVisible(true);
            signUpBtn.setVisible(false);
            toggleBtn.setText("Don't have an account? Sign Up");
            Container parent = roleCombo.getParent();
            if (parent != null) {
                parent.remove(roleCombo);
                for (Component c : parent.getComponents()) {
                    if (c instanceof JLabel l && "Role".equals(l.getText())) { parent.remove(l); break; }
                }
                parent.revalidate(); parent.repaint();
            }
        } else {
            setTitle("Product Sales System — Sign Up");
            loginBtn .setVisible(false);
            signUpBtn.setVisible(true);
            toggleBtn.setText("Already have an account? Login");
            JPanel fp = (JPanel) roleCombo.getParent();
            if (fp == null) {
                fp = (JPanel) passwordField.getParent();
                int idx = indexOf(fp, passwordField) + 2;
                fp.add(mkLabel("Role"),                  idx);
                fp.add(Box.createVerticalStrut(6),       idx + 1);
                fp.add(roleCombo,                        idx + 2);
                fp.add(Box.createVerticalStrut(14),      idx + 3);
                fp.revalidate(); fp.repaint();
            }
        }
        pack();
        setSize(440, isLoginMode ? 420 : 490);
        setLocationRelativeTo(null);
    }

    private int indexOf(Container c, Component comp) {
        for (int i = 0; i < c.getComponentCount(); i++)
            if (c.getComponent(i) == comp) return i;
        return -1;
    }

    private void handleLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());
        if (username.isEmpty() || password.isEmpty()) {
            showError("Please enter both username and password."); return;
        }
        String role = new UserDAO().login(username, password);
        if (role != null) { new MainUI(role, username); dispose(); }
        else {
            showError("Invalid username or password.");
            passwordField.setText(""); passwordField.requestFocus();
        }
    }

    private void handleSignUp() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());
        String role     = (String) roleCombo.getSelectedItem();
        if (username.isEmpty() || password.isEmpty()) { showError("Please fill in all fields."); return; }
        if (username.length() < 3) { showError("Username must be at least 3 characters."); return; }
        if (password.length() < 4) { showError("Password must be at least 4 characters."); return; }

        UserDAO dao = new UserDAO();
        if (dao.usernameExists(username)) { showError("Username already exists. Please choose another."); return; }
        if (dao.register(username, password, role)) {
            JOptionPane.showMessageDialog(this, "Account created! You can now log in.", "Success", JOptionPane.INFORMATION_MESSAGE);
            if (!isLoginMode) toggleMode();
            usernameField.setText(username); passwordField.setText(""); passwordField.requestFocus();
        } else {
            showError("Registration failed. Please try again.");
        }
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }

    // ── Component factories ──────────────────────────────────────────────────

    private JLabel mkLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        l.setForeground(FG_TEXT);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    private JTextField mkTextField() {
        JTextField f = new JTextField();
        f.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        f.setBackground(FIELD_BG);
        f.setForeground(FG_TEXT);
        f.setCaretColor(FG_TEXT);
        f.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(FIELD_BORDER),
            BorderFactory.createEmptyBorder(7, 10, 7, 10)));
        f.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        return f;
    }

    private JPasswordField mkPasswordField() {
        JPasswordField f = new JPasswordField();
        f.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        f.setBackground(FIELD_BG);
        f.setForeground(FG_TEXT);
        f.setCaretColor(FG_TEXT);
        f.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(FIELD_BORDER),
            BorderFactory.createEmptyBorder(7, 10, 7, 10)));
        f.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        return f;
    }

    private void styleCombo(JComboBox<String> combo) {
        combo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        combo.setBackground(FIELD_BG);
        combo.setForeground(FG_TEXT);
        combo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
    }

    private JButton mkButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setOpaque(true);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(130, 38));
        return btn;
    }
}
