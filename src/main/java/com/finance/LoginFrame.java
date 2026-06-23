package com.finance;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import com.finance.ui.MainFrame;
import com.finance.RegisterFrame;
import com.finance.service.UserService;

public class LoginFrame extends JFrame {

    private static final Color BG_DARK = new Color(0x0F, 0x12, 0x1A);
    private static final Color ACCENT = new Color(0x4A, 0xDE, 0xA8);
    private static final Color INPUT_BG = new Color(0x1E, 0x25, 0x35);
    private static final Color INPUT_BORDER = new Color(0x2D, 0x37, 0x4E);
    private static final Color TEXT_PRIMARY = new Color(0xF0, 0xF4, 0xFF);
    private static final Color TEXT_MUTED = new Color(0x88, 0x92, 0xA4);

    private JTextField usernameField;
    private JPasswordField passwordField;
    private JButton loginButton;

    public LoginFrame() {

        setTitle("Finance — Sign In");
        setSize(450, 420);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        getContentPane().setBackground(BG_DARK);

        JPanel panel = new JPanel(new GridLayout(5, 2, 12, 14));
        panel.setBackground(BG_DARK);
        panel.setBorder(BorderFactory.createEmptyBorder(28, 32, 28, 32));

        JLabel header = new JLabel("◈  Welcome back");
        header.setFont(new Font("SansSerif", Font.BOLD, 20));
        header.setForeground(ACCENT);
        panel.add(header);
        panel.add(new JLabel(""));
        panel.add( new JLabel(" "));

        usernameField = styled(new JTextField());
        passwordField = styled(new JPasswordField());

        panel.add(lbl("Username"));
        panel.add(usernameField);
        panel.add( new JLabel(" "));

        panel.add(lbl("Password"));
        panel.add(passwordField);
        panel.add( new JLabel(" "));

        loginButton = new JButton("Sign In");
        loginButton.setBackground(ACCENT);
        loginButton.setForeground(BG_DARK);
        loginButton.setFont(new Font("SansSerif", Font.BOLD, 14));
        loginButton.setFocusPainted(false);
        loginButton.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        panel.add(new JLabel(""));
        panel.add(loginButton);
        panel.add(new JLabel( (" ")));

        JLabel footer = new JLabel("Don't have an account?  Register →");
        footer.setFont(new Font("SansSerif", Font.PLAIN, 12));
        footer.setForeground(TEXT_MUTED);
        footer.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        footer.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) { dispose(); new RegisterFrame(); }
        });
        panel.add(footer);
        panel.add(new JLabel(""));

        add(panel);
        loginButton.addActionListener(e -> login());
        getRootPane().setDefaultButton(loginButton);
        SwingUtilities.invokeLater(() -> usernameField.requestFocusInWindow());
        setVisible(true);
    }

    private JLabel lbl(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("SansSerif", Font.BOLD, 11));
        l.setForeground(TEXT_MUTED);
        return l;
    }

    private <T extends JTextField> T styled(T field) {
        field.setBackground(INPUT_BG);
        field.setForeground(TEXT_PRIMARY);
        field.setCaretColor(ACCENT);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(INPUT_BORDER),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)));
        field.setFont(new Font("SansSerif", Font.PLAIN, 14));
        return field;
    }

    // ── Original login logic — UNCHANGED ──────────────────────
    private void login() {
        String username = usernameField.getText();
        String password = new String(passwordField.getPassword());

        UserService service = new UserService();

        if (service.login(username, password)) {
            JOptionPane.showMessageDialog(this, "Welcome " + username);
            dispose();
            new MainFrame(username);
        } else {
            if (!service.userExists(username)) {
                int choice = JOptionPane.showConfirmDialog(
                        this,
                        "Account not found.\nWould you like to register?",
                        "Register",
                        JOptionPane.YES_NO_OPTION
                );
                if (choice == JOptionPane.YES_OPTION) {
                    new RegisterFrame();
                    dispose();
                }
            } else {
                JOptionPane.showMessageDialog(this, "Incorrect Password");
            }
        }
    }

    // ── Entry point ───────────────────────────────────────────
    public static void main(String[] args) {
        SwingUtilities.invokeLater(LoginFrame::new);
    }
}