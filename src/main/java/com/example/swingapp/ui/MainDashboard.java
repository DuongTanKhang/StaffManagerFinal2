package com.example.swingapp.ui;

import javax.swing.*;
import java.awt.*;
import java.util.LinkedHashMap;
import java.util.Map;
import com.example.swingapp.ui.module.*;

public class MainDashboard extends JFrame {

    private JPanel contentPanel;
    private int employeeId;
    private JButton currentButton = null;

    // Màu chủ đạo
    private final Color NAVY = new Color(44, 62, 80);
    private final Color BLUE = new Color(52, 152, 219);
    private final Color LIGHT = new Color(236, 240, 241);
    private final Color HOVER = new Color(52, 73, 94);

    public MainDashboard(int employeeId) {
        this.employeeId = employeeId;
        setTitle("HỆ THỐNG QUẢN LÝ NHÂN SỰ");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1350, 850);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // ===== HEADER =====
        JPanel headerPanel = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0, 0, new Color(33, 150, 243),
                        getWidth(), getHeight(), new Color(25, 118, 210));
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        headerPanel.setPreferredSize(new Dimension(0, 70));

        JLabel header = new JLabel("HỆ THỐNG QUẢN LÝ CHẤM CÔNG", SwingConstants.CENTER);
        header.setFont(new Font("Segoe UI", Font.BOLD, 22));
        header.setForeground(Color.WHITE);
        headerPanel.add(header, BorderLayout.CENTER);
        add(headerPanel, BorderLayout.NORTH);

        // ===== SIDEBAR =====
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new GridLayout(0, 1, 0, 10));
        sidebar.setBackground(NAVY);
        sidebar.setPreferredSize(new Dimension(240, 0));
        sidebar.setBorder(BorderFactory.createEmptyBorder(20, 10, 20, 10));

        // Map để giữ menu và icon
        Map<String, String> menuItems = new LinkedHashMap<>();
        menuItems.put("Nhân viên", "icons/employee.png");
        menuItems.put("Tài khoản", "icons/account.png");
        menuItems.put("Hợp đồng", "icons/contract.png");
        menuItems.put("Lương tháng", "icons/salary.png");
        menuItems.put("Ca làm", "icons/shift.png");
        menuItems.put("OT & Nghỉ phép", "icons/ot.png");
        menuItems.put("Nhà hàng", "icons/restaurant.png");
        menuItems.put("Đường phố", "icons/street.png");
        menuItems.put("Đăng xuất", "icons/logout.png");

        // Tạo menu
        JButton btnLogout = null;
        for (Map.Entry<String, String> entry : menuItems.entrySet()) {
            JButton btn = createMenuButton(entry.getKey(), entry.getValue());
            if (entry.getKey().equals("Nhân viên")) {
                btn.addActionListener(e -> switchPanel(btn, new EmployeeManagementPanel()));
            } else if (entry.getKey().equals("Tài khoản")) {
                btn.addActionListener(e -> switchPanel(btn, new AccountManagementPanel()));
            } else if (entry.getKey().equals("Hợp đồng")) {
                btn.addActionListener(e -> switchPanel(btn, new ContractManagementPanel()));
            } else if (entry.getKey().equals("Lương tháng")) {
                btn.addActionListener(e -> switchPanel(btn, new MonthlySummaryPanel()));
            } else if (entry.getKey().equals("Ca làm")) {
                btn.addActionListener(e -> switchPanel(btn, new ShiftManagementPanel()));
            } else if (entry.getKey().equals("OT & Nghỉ phép")) {
                btn.addActionListener(e -> switchPanel(btn, new OvertimeAbsentPanel()));
            } else if (entry.getKey().equals("Nhà hàng")) {
                btn.addActionListener(e -> switchPanel(btn, new RestaurantManagementPanel()));
            } else if (entry.getKey().equals("Đường phố")) {
                btn.addActionListener(e -> switchPanel(btn, new StreetManagementPanel()));
            } else if (entry.getKey().equals("Đăng xuất")) {
                btnLogout = btn;
            }
            sidebar.add(btn);
        }

        // Đăng xuất
        if (btnLogout != null) {
            sidebar.add(Box.createVerticalStrut(10));
            btnLogout.addActionListener(e -> {
                dispose();
                JOptionPane.showMessageDialog(null, "Đăng xuất thành công!");
                new LoginForm().setVisible(true);
            });
        }

        add(sidebar, BorderLayout.WEST);

        // ===== CONTENT PANEL =====
        contentPanel = new JPanel(new BorderLayout());
        contentPanel.setBackground(LIGHT);

        JLabel welcome = new JLabel("<html><center>Chào mừng đến HỆ THỐNG QUẢN LÝ NHÂN SỰ<br><br>"
                + "<font color='#1976d2'>Vui lòng chọn một mục bên trái để bắt đầu làm việc</font></center></html>",
                SwingConstants.CENTER);
        welcome.setFont(new Font("Segoe UI", Font.BOLD, 20));
        welcome.setForeground(new Color(52, 73, 94));
        contentPanel.add(welcome, BorderLayout.CENTER);
        add(contentPanel, BorderLayout.CENTER);
    }

    // ====== MENU BUTTON CREATION ======
    private JButton createMenuButton(String text, String iconPath) {
        JButton btn = new JButton(text);
        btn.setFocusPainted(false);
        btn.setBackground(NAVY);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 15));
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 10));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // Nếu có icon thì gắn
        try {
            ImageIcon icon = new ImageIcon(getClass().getClassLoader().getResource(iconPath));
            if (icon.getImage() != null) {
                Image scaled = icon.getImage().getScaledInstance(24, 24, Image.SCALE_SMOOTH);
                btn.setIcon(new ImageIcon(scaled));
                btn.setIconTextGap(15);
            }
        } catch (Exception e) {
            System.out.println("Không tìm thấy icon: " + iconPath);
        }

        // Hiệu ứng hover
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                if (btn != currentButton) btn.setBackground(HOVER);
            }

            public void mouseExited(java.awt.event.MouseEvent evt) {
                if (btn != currentButton) btn.setBackground(NAVY);
            }
        });
        return btn;
    }

    // ====== CHUYỂN PANEL ======
    private void switchPanel(JButton clickedButton, JPanel panel) {
        if (currentButton != null) {
            currentButton.setBackground(NAVY);
        }
        clickedButton.setBackground(BLUE);
        currentButton = clickedButton;

        contentPanel.removeAll();
        contentPanel.add(panel, BorderLayout.CENTER);
        contentPanel.revalidate();
        contentPanel.repaint();
    }

    // ====== MAIN TEST ======
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new MainDashboard(1).setVisible(true);
        });
    }
}
