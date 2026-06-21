package com.finance;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import com.finance.ui.MainFrame;
import com.finance.RegisterFrame;
import com.finance.service.UserService;

public class LoginFrame extends JFrame {

    // ── Palette ────────────────────────────────────────────────
    private static final Color BG_DARK      = new Color(0x0F, 0x12, 0x1A);
    private static final Color CARD_BG      = new Color(0x16, 0x1B, 0x27);
    private static final Color ACCENT       = new Color(0x4A, 0xDE, 0xA8);   // emerald-mint
    private static final Color ACCENT_DIM   = new Color(0x2A, 0x9E, 0x72);
    private static final Color INPUT_BG     = new Color(0x1E, 0x25, 0x35);
    private static final Color INPUT_BORDER = new Color(0x2D, 0x37, 0x4E);
    private static final Color TEXT_PRIMARY = new Color(0xF0, 0xF4, 0xFF);
    private static final Color TEXT_MUTED   = new Color(0x7A);

    private JTextField     usernameField;
    private JPasswordField passwordField;
    private JButton        loginButton;

    // ── Constructor ────────────────────────────────────────────
    public LoginFrame() {
        setTitle("Finance — Sign In");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setUndecorated(true);                     // custom chrome
        setSize(450, 500);
        setLocationRelativeTo(null);
        setBackground(new Color(0, 0, 0, 0));     // transparent root

        // ── Root layer (background + noise texture) ──────────
        JPanel root = new JPanel(new GridBagLayout()) {
            private final BufferedImage noise = buildNoise();

            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);

                // Deep background
                g2.setColor(BG_DARK);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 24, 24);

                // Subtle noise grain
                if (noise != null) {
                    g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.03f));
                    g2.drawImage(noise, 0, 0, getWidth(), getHeight(), null);
                    g2.setComposite(AlphaComposite.SrcOver);
                }

                // Accent glow blob top-right
                RadialGradientPaint glow = new RadialGradientPaint(
                        new Point2D.Float(getWidth() * 0.80f, getHeight() * 0.10f),
                        getWidth() * 0.55f,
                        new float[]{0f, 1f},
                        new Color[]{new Color(0x4A, 0xDE, 0xA8, 35), new Color(0, 0, 0, 0)}
                );
                g2.setPaint(glow);
                g2.fillRect(0, 0, getWidth(), getHeight());

                g2.dispose();
            }

            /** 256×256 Perlin-like monochrome noise texture */
            private BufferedImage buildNoise() {
                BufferedImage img = new BufferedImage(256, 256, BufferedImage.TYPE_INT_ARGB);
                java.util.Random rng = new java.util.Random(42);
                for (int y = 0; y < 256; y++)
                    for (int x = 0; x < 256; x++) {
                        int v = rng.nextInt(256);
                        img.setRGB(x, y, new Color(v, v, v, 80).getRGB());
                    }
                return img;
            }
        };
        root.setOpaque(false);

        // ── Card panel ────────────────────────────────────────
        JPanel card = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);

                // Card body
                g2.setColor(CARD_BG);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);

                // 1-px border
                g2.setColor(INPUT_BORDER);
                g2.setStroke(new BasicStroke(1f));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 20, 20);

                // Top accent bar
                GradientPaint bar = new GradientPaint(
                        0, 0, ACCENT, getWidth(), 0, ACCENT_DIM
                );
                g2.setPaint(bar);
                g2.setClip(new RoundRectangle2D.Float(0, 0, getWidth(), 4, 4, 4));
                g2.fillRect(0, 0, getWidth(), 4);
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createEmptyBorder(40, 40, 40, 40));
        card.setPreferredSize(new Dimension(360, 440));

        // ── Logo / header ─────────────────────────────────────
        JLabel logo = new JLabel("◈");
        logo.setFont(new Font("Serif", Font.PLAIN, 32));
        logo.setForeground(ACCENT);
        logo.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel title = styledLabel("Welcome Back", 22, Font.BOLD, TEXT_PRIMARY);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitle = styledLabel("Sign in to your account", 13, Font.PLAIN, TEXT_MUTED);
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        // ── Fields ────────────────────────────────────────────
        usernameField = buildTextField("Username");
        passwordField = buildPasswordField("Password");

        JPanel userRow = fieldRow("USER", usernameField);
        JPanel passRow = fieldRow("PASSWORD", passwordField);

        // ── Login button ──────────────────────────────────────
        loginButton = new JButton("Sign In") {
            private float hover = 0f;
            private javax.swing.Timer fadeTimer;

            { // instance initialiser
                setOpaque(false);
                setContentAreaFilled(false);
                setBorderPainted(false);
                setFocusPainted(false);
                setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                setFont(new Font("SansSerif", Font.BOLD, 14));
                setForeground(BG_DARK);
                setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
                setAlignmentX(Component.CENTER_ALIGNMENT);

                addMouseListener(new MouseAdapter() {
                    @Override public void mouseEntered(MouseEvent e) { startFade(true);  }
                    @Override public void mouseExited (MouseEvent e) { startFade(false); }
                });
            }

            private void startFade(boolean in) {
                if (fadeTimer != null) fadeTimer.stop();
                fadeTimer = new javax.swing.Timer(12, null);
                fadeTimer.addActionListener(ev -> {
                    hover = in ? Math.min(1f, hover + 0.08f)
                            : Math.max(0f, hover - 0.08f);
                    repaint();
                    if ((in && hover >= 1f) || (!in && hover <= 0f)) fadeTimer.stop();
                });
                fadeTimer.start();
            }

            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                Color c1 = blend(ACCENT, ACCENT.brighter(), hover);
                Color c2 = blend(ACCENT_DIM, ACCENT, hover);
                g2.setPaint(new GradientPaint(0, 0, c1, getWidth(), 0, c2));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                super.paintComponent(g);
                g2.dispose();
            }

            private Color blend(Color a, Color b, float t) {
                int r = (int)(a.getRed()   + t * (b.getRed()   - a.getRed()));
                int g = (int)(a.getGreen() + t * (b.getGreen() - a.getGreen()));
                int bl= (int)(a.getBlue()  + t * (b.getBlue()  - a.getBlue()));
                return new Color(r, g, bl);
            }
        };

        loginButton.addActionListener(e -> login());

        // ── Footer link ───────────────────────────────────────
        JLabel footer = styledLabel("Don't have an account?  Register →", 12, Font.PLAIN, TEXT_MUTED);
        footer.setAlignmentX(Component.CENTER_ALIGNMENT);
        footer.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        footer.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { footer.setForeground(ACCENT); }
            @Override public void mouseExited (MouseEvent e) { footer.setForeground(TEXT_MUTED); }
            @Override public void mouseClicked(MouseEvent e) { new RegisterFrame(); }
        });

        // ── Assemble card ─────────────────────────────────────
        card.add(logo);
        card.add(Box.createVerticalStrut(12));
        card.add(title);
        card.add(Box.createVerticalStrut(4));
        card.add(subtitle);
        card.add(Box.createVerticalStrut(32));
        card.add(userRow);
        card.add(Box.createVerticalStrut(16));
        card.add(passRow);
        card.add(Box.createVerticalStrut(28));
        card.add(loginButton);
        card.add(Box.createVerticalStrut(20));
        card.add(footer);

        root.add(card);

        // ── Drag-to-move (replaces title bar) ─────────────────
        DragListener drag = new DragListener(this);
        root.addMouseListener(drag);
        root.addMouseMotionListener(drag);

        // ── Close button (top-right) ──────────────────────────
        root.setLayout(null);
        card.setBounds(30, 40, 360, 440);
        root.add(card);

        JButton closeBtn = roundClose();
        closeBtn.setBounds(getWidth() - 46, 14, 28, 28);
        root.add(closeBtn);

        setContentPane(root);
        setVisible(true);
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

    // ── Helpers ───────────────────────────────────────────────

    private JTextField buildTextField(String placeholder) {
        JTextField f = new JTextField(20) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(INPUT_BG);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                super.paintComponent(g);
                if (getText().isEmpty() && !isFocusOwner()) {
                    g2.setColor(TEXT_MUTED);
                    g2.setFont(getFont().deriveFont(Font.ITALIC));
                    g2.drawString(placeholder, 12, getHeight() / 2 + 5);
                }
                g2.dispose();
            }
            @Override protected void paintBorder(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(isFocusOwner() ? ACCENT : INPUT_BORDER);
                g2.setStroke(new BasicStroke(isFocusOwner() ? 1.5f : 1f));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
                g2.dispose();
            }
        };
        styleInputField(f);
        return f;
    }

    private JPasswordField buildPasswordField(String placeholder) {
        JPasswordField f = new JPasswordField(20) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(INPUT_BG);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                super.paintComponent(g);
                if (getPassword().length == 0 && !isFocusOwner()) {
                    g2.setColor(TEXT_MUTED);
                    g2.setFont(getFont().deriveFont(Font.ITALIC));
                    g2.drawString(placeholder, 12, getHeight() / 2 + 5);
                }
                g2.dispose();
            }
            @Override protected void paintBorder(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(isFocusOwner() ? ACCENT : INPUT_BORDER);
                g2.setStroke(new BasicStroke(isFocusOwner() ? 1.5f : 1f));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
                g2.dispose();
            }
        };
        styleInputField(f);
        return f;
    }

    private void styleInputField(JTextField f) {
        f.setOpaque(false);
        f.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        f.setBackground(INPUT_BG);
        f.setForeground(TEXT_PRIMARY);
        f.setCaretColor(ACCENT);
        f.setFont(new Font("SansSerif", Font.PLAIN, 14));
        f.setPreferredSize(new Dimension(Integer.MAX_VALUE, 44));
        f.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
    }

    /** Wraps a label + field in a vertical stack with a floating label */
    private JPanel fieldRow(String labelText, JComponent field) {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        JLabel lbl = styledLabel(labelText, 10, Font.BOLD, ACCENT);
        lbl.setBorder(BorderFactory.createEmptyBorder(0, 2, 4, 0));
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        field.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(lbl);
        p.add(field);
        return p;
    }

    private JLabel styledLabel(String text, int size, int style, Color color) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("SansSerif", style, size));
        l.setForeground(color);
        return l;
    }

    private JButton roundClose() {
        JButton b = new JButton("✕") {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getModel().isRollover()
                        ? new Color(0xFF, 0x5F, 0x5F, 180)
                        : new Color(0x2D, 0x37, 0x4E, 200));
                g2.fillOval(0, 0, getWidth(), getHeight());
                super.paintComponent(g);
                g2.dispose();
            }
        };
        b.setFont(new Font("SansSerif", Font.PLAIN, 11));
        b.setForeground(TEXT_MUTED);
        b.setOpaque(false);
        b.setContentAreaFilled(false);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.addActionListener(e -> System.exit(0));
        return b;
    }

    // ── Drag-to-move helper ───────────────────────────────────
    private static class DragListener extends MouseAdapter {
        private final JFrame frame;
        private Point origin;

        DragListener(JFrame frame) { this.frame = frame; }

        @Override public void mousePressed (MouseEvent e) { origin = e.getPoint(); }
        @Override public void mouseDragged (MouseEvent e) {
            if (origin == null) return;
            Point loc = frame.getLocation();
            frame.setLocation(
                    loc.x + e.getX() - origin.x,
                    loc.y + e.getY() - origin.y
            );
        }
    }

    // ── Entry point ───────────────────────────────────────────
    public static void main(String[] args) {
        // Use system anti-aliasing
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");

        SwingUtilities.invokeLater(LoginFrame::new);
    }
}