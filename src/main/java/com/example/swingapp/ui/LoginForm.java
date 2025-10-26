package com.example.swingapp.ui;

import com.example.swingapp.dao.AccountDAO;
import com.example.swingapp.model.Account;
import com.example.swingapp.util.PasswordUtils;

import javax.swing.*;
import javax.swing.border.AbstractBorder;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.util.List;

public class LoginForm extends JFrame {

    private JTextField txtUser;
    private JPasswordField txtPassword;
    private JButton btnLogin;
    private JLabel lblSignUp;
    private final Color PRIMARY = new Color(67, 97, 238);
    private final Color PRIMARY_HOVER = new Color(57, 87, 228);
    private final Color TEXT_LIGHT = new Color(117, 117, 117);
    private final Color CARD_BG = new Color(255, 255, 255, 245); // Subtle translucent white for elegance
    private final Color BORDER_DEFAULT = new Color(220, 220, 220);
    private final Color BORDER_FOCUS = PRIMARY;
    private final Color SHADOW_LIGHT = new Color(0, 0, 0, 10); // Lighter shadow for softer look
    private final Color SHADOW_DARK = new Color(0, 0, 0, 30);

    public LoginForm() {
        initModernComponents();
        setLocationRelativeTo(null);
    }

    private void initModernComponents() {
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setTitle("Đăng Nhập - Hệ Thống Chấm Công");
        setResizable(false);

        JPanel mainPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                int w = getWidth(), h = getHeight();
                GradientPaint gp = new GradientPaint(0, 0, PRIMARY, 0, h, new Color(109, 213, 250));
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, w, h);
            }
        };
        mainPanel.setLayout(new GridBagLayout());
        mainPanel.setBackground(null);

        JPanel card = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w = getWidth(), h = getHeight();
                RoundRectangle2D rounded = new RoundRectangle2D.Double(0, 0, w - 1, h - 1, 25, 25);
                // Subtle gradient background for card
                GradientPaint cardGp = new GradientPaint(0, 0, CARD_BG, w, h, Color.WHITE);
                g2d.setPaint(cardGp);
                g2d.fill(rounded);
                g2d.dispose();
            }
        };
        card.setBackground(Color.WHITE);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new ElegantShadowBorder(25, 12));
        card.setPreferredSize(new Dimension(450, 580));
        card.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel title = new JLabel("HỆ THỐNG CHẤM CÔNG", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        title.setForeground(new Color(33, 33, 33));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitle = new JLabel("Đăng nhập để bắt đầu chấm công của bạn", SwingConstants.CENTER);
        subtitle.setFont(new Font("Segoe UI", Font.ITALIC, 14));
        subtitle.setForeground(TEXT_LIGHT);
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        txtUser = new JTextField();
        styleTextField(txtUser, "Tên đăng nhập");

        txtPassword = new JPasswordField();
        styleTextField(txtPassword, "Mật khẩu");

        btnLogin = new JButton("ĐĂNG NHẬP") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w = getWidth(), h = getHeight();
                RoundRectangle2D rounded = new RoundRectangle2D.Double(0, 0, w - 1, h - 1, 25, 25);
                // Impressive gradient for button
                GradientPaint btnGp = new GradientPaint(0, 0, getBackground(), 0, h, PRIMARY_HOVER);
                g2d.setPaint(btnGp);
                g2d.fill(rounded);
                g2d.setColor(getForeground());
                g2d.setStroke(new BasicStroke(1.5f));
                g2d.setFont(getFont());
                FontMetrics fm = g2d.getFontMetrics();
                String text = getText();
                int textX = (w - fm.stringWidth(text)) / 2;
                int textY = (h - fm.getHeight()) / 2 + fm.getAscent();
                g2d.drawString(text, textX, textY);
                g2d.dispose();
            }
        };
        btnLogin.setFont(new Font("Segoe UI", Font.BOLD, 16));
        btnLogin.setForeground(Color.WHITE);
        btnLogin.setBackground(PRIMARY);
        btnLogin.setFocusPainted(false);
        btnLogin.setContentAreaFilled(false);
        btnLogin.setBorderPainted(false);
        btnLogin.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnLogin.setPreferredSize(new Dimension(380, 55));
        btnLogin.setMaximumSize(new Dimension(380, 55));
        btnLogin.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnLogin.addActionListener(e -> handleLogin());

        btnLogin.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { btnLogin.setBackground(PRIMARY_HOVER); btnLogin.repaint(); }
            public void mouseExited(MouseEvent e) { btnLogin.setBackground(PRIMARY); btnLogin.repaint(); }
        });

        // --- Phần "Chưa có tài khoản? Đăng ký ngay" ---
        JPanel signUpPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        signUpPanel.setBackground(Color.WHITE);
        signUpPanel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblNoAccount = new JLabel("Chưa có tài khoản? ");
        lblNoAccount.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lblNoAccount.setForeground(TEXT_LIGHT);

        lblSignUp = new JLabel("Đăng ký ngay");
        lblSignUp.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblSignUp.setForeground(PRIMARY);
        lblSignUp.setCursor(new Cursor(Cursor.HAND_CURSOR));
        lblSignUp.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                new SignUp().setVisible(true);
                dispose();
            }

            @Override
            public void mouseEntered(MouseEvent e) {
                lblSignUp.setForeground(PRIMARY_HOVER);
                lblSignUp.setText("<html><u>Đăng ký ngay</u></html>");
            }

            @Override
            public void mouseExited(MouseEvent e) {
                lblSignUp.setForeground(PRIMARY);
                lblSignUp.setText("Đăng ký ngay");
            }
        });

        signUpPanel.add(lblNoAccount);
        signUpPanel.add(lblSignUp);

        // Thêm các thành phần vào card với spacing tinh tế hơn
        card.add(Box.createVerticalGlue());
        card.add(title);
        card.add(Box.createRigidArea(new Dimension(0, 15)));
        card.add(subtitle);
        card.add(Box.createRigidArea(new Dimension(0, 50)));
        card.add(txtUser);
        card.add(Box.createRigidArea(new Dimension(0, 20)));
        card.add(txtPassword);
        card.add(Box.createRigidArea(new Dimension(0, 40)));
        card.add(btnLogin);
        card.add(Box.createRigidArea(new Dimension(0, 35)));
        card.add(signUpPanel);
        card.add(Box.createVerticalGlue());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.CENTER;
        mainPanel.add(card, gbc);

        setContentPane(mainPanel);
        pack();
        setMinimumSize(new Dimension(950, 700));
    }

    private void styleTextField(JTextField field, String placeholder) {
        field.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        field.setPreferredSize(new Dimension(380, 50));
        field.setMaximumSize(new Dimension(380, 50));
        field.setAlignmentX(Component.CENTER_ALIGNMENT);
        field.setBorder(new RoundedBorder(12, BORDER_DEFAULT)); // Slightly larger radius for elegance
        field.setToolTipText(placeholder);
        field.setCaretColor(PRIMARY);

        // Focus effect with smoother transition
        field.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                field.setBorder(new RoundedBorder(12, BORDER_FOCUS, 2));
            }

            @Override
            public void focusLost(FocusEvent e) {
                if (field.getText().isEmpty()) {
                    field.setBorder(new RoundedBorder(12, BORDER_DEFAULT, 1));
                }
            }
        });
    }

    // Enhanced rounded border
    private static class RoundedBorder extends AbstractBorder {
        private int radius;
        private Color color;
        private int thickness;

        RoundedBorder(int radius, Color color) {
            this(radius, color, 1);
        }

        RoundedBorder(int radius, Color color, int thickness) {
            this.radius = radius;
            this.color = color;
            this.thickness = thickness;
        }

        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
            Graphics2D g2d = (Graphics2D) g.create();
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2d.setColor(color);
            g2d.setStroke(new BasicStroke(thickness, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2d.drawRoundRect(x, y, width - 1, height - 1, radius, radius);
            g2d.dispose();
        }

        @Override
        public Insets getBorderInsets(Component c) {
            return new Insets(thickness + radius / 2, thickness + radius / 2, thickness + radius / 2, thickness + radius / 2);
        }

        @Override
        public boolean isBorderOpaque() {
            return false;
        }
    }

    // Elegant multi-layer shadow for sophistication
    private static class ElegantShadowBorder extends AbstractBorder {
        private int radius;
        private int size;

        ElegantShadowBorder(int radius, int size) {
            this.radius = radius;
            this.size = size;
        }

        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
            Graphics2D g2d = (Graphics2D) g.create();
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            // Multi-layer soft shadow: lighter outer, darker inner
            for (int i = 0; i < size; i++) {
                float factor = (float) i / size;
                int alpha = (int) (20 * (1 - factor) + 50 * factor); // Blend from light to dark
                g2d.setColor(new Color(0, 0, 0, alpha));
                g2d.drawRoundRect(x + i, y + i, width - 2 * i - 1, height - 2 * i - 1, radius, radius);
            }
            g2d.dispose();
        }

        @Override
        public Insets getBorderInsets(Component c) {
            return new Insets(size, size, size, size); // Symmetric for balanced look
        }

        @Override
        public boolean isBorderOpaque() {
            return false;
        }
    }

    private void handleLogin() {
        String username = txtUser.getText().trim();
        String password = new String(txtPassword.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập tài khoản và mật khẩu!", "Cảnh báo", JOptionPane.WARNING_MESSAGE);
            return;
        }

        AccountDAO dao = new AccountDAO();
        List<Account> accounts = dao.getAll();

        Account found = accounts.stream()
                .filter(a -> a.getAccountName().equalsIgnoreCase(username))
                .findFirst()
                .orElse(null);

        if (found == null) {
            JOptionPane.showMessageDialog(this, "Tài khoản không tồn tại!", "Lỗi đăng nhập", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String hashInput = PasswordUtils.hashPassword(password, found.getSalt());
        if (hashInput.equals(found.getPassword())) {
            JOptionPane.showMessageDialog(this, "Đăng nhập thành công!", "Thành công", JOptionPane.INFORMATION_MESSAGE);

            // Điều hướng theo quyền
            if ("ADMIN".equalsIgnoreCase(found.getAuth())) {
                // Mở giao diện Admin
                new Admin.Admin().setVisible(true);
            } else {
                // Giao diện nhân viên
                JFrame frame = new JFrame("Trang nhân viên");
                frame.setContentPane(new EmployeePanel(found.getEmployeeId()));
                frame.setSize(1100, 700);
                frame.setLocationRelativeTo(null);
                frame.setVisible(true);
            }

            dispose();
        } else {
            JOptionPane.showMessageDialog(this, "Sai mật khẩu!", "Lỗi đăng nhập", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LoginForm().setVisible(true));
    }
}