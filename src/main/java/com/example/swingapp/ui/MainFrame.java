package com.example.swingapp.ui;

import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {

    private String role;
    private int employeeId;

    public MainFrame(String role, int employeeId) {
        this.role = role;
        this.employeeId = employeeId;
        initUI();
        setLocationRelativeTo(null);
    }

    private void initUI() {
        setTitle("Trang chính - " + role);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1000, 700);

        JPanel content = new JPanel(new BorderLayout());

        if ("ADMIN".equalsIgnoreCase(role)) {
            content.add(new MainDashboard(employeeId), BorderLayout.CENTER);
        } else {
            content.add(new EmployeePanel(employeeId), BorderLayout.CENTER);
        }

        setContentPane(content);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            // Giả lập user nhân viên có ID = 1
            new MainFrame("EMPLOYEE", 1).setVisible(true);
        });
    }
}
