package com.example.swingapp.ui.module;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.*;
import java.awt.*;
import java.util.List;
import com.example.swingapp.dao.AccountDAO;
import com.example.swingapp.model.Account;

public class AccountManagementPanel extends JPanel {

    private DefaultTableModel model;
    private JTable table;
    private JTextField txtSearch;
    private static final Color PRIMARY_BLUE = new Color(25, 118, 210);
    private static final Color ACCENT_BLUE = new Color(33, 150, 243);
    private static final Color BG_LIGHT = new Color(245, 247, 250);
    private static final Color CARD_WHITE = Color.WHITE;
    private static final Color BORDER_COLOR = new Color(224, 235, 250);
    private static final Color DANGER_RED = new Color(244, 67, 54);
    private static final Color TEAL = new Color(0, 150, 136);

    public AccountManagementPanel() {
        setBackground(BG_LIGHT);
        setLayout(new BorderLayout(0, 20));
        setBorder(new EmptyBorder(0, 0, 0, 0));

        // Header gradient
        JPanel headerPanel = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0, 0, PRIMARY_BLUE, getWidth(), getHeight(), ACCENT_BLUE);
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        headerPanel.setPreferredSize(new Dimension(0, 70));
        JLabel lblTitle = new JLabel("QUẢN LÝ TÀI KHOẢN", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblTitle.setForeground(Color.WHITE);
        headerPanel.add(lblTitle, BorderLayout.CENTER);
        add(headerPanel, BorderLayout.NORTH);

        // Content main
        JPanel content = new JPanel(new BorderLayout(15, 15));
        content.setOpaque(false);
        content.setBorder(new EmptyBorder(20, 25, 20, 25));

        // Search bar
        JPanel searchPanel = createSearchPanel();
        content.add(searchPanel, BorderLayout.NORTH);

        // Table section
        JPanel tableCard = createTableCard();
        content.add(tableCard, BorderLayout.CENTER);

        // Action buttons bottom
        JPanel actionPanel = createActionPanel();
        content.add(actionPanel, BorderLayout.SOUTH);

        add(content, BorderLayout.CENTER);

        loadData();
    }

    // ---------------- UI Components ----------------

    private JPanel createSearchPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        panel.setOpaque(false);

        txtSearch = new JTextField("Tìm theo tên tài khoản hoặc trạng thái...");
        txtSearch.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtSearch.setPreferredSize(new Dimension(400, 38));
        txtSearch.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 1, true),
                new EmptyBorder(8, 12, 8, 12)));
        panel.add(txtSearch);

        JButton btnSearch = createModernButton("Tìm kiếm", PRIMARY_BLUE, 120, 38);
        btnSearch.addActionListener(e -> searchAccount());
        panel.add(btnSearch);

        panel.add(Box.createHorizontalStrut(200));

        JButton btnReload = createModernButton("Tải lại", ACCENT_BLUE, 120, 38);
        btnReload.addActionListener(e -> loadData());
        panel.add(btnReload);

        return panel;
    }

    private JPanel createTableCard() {
        JPanel card = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(0, 0, 0, 8));
                g2.fillRoundRect(2, 2, getWidth() - 4, getHeight() - 4, 15, 15);
                g2.setColor(CARD_WHITE);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 15, 15);
            }
        };
        card.setOpaque(false);
        card.setBorder(new EmptyBorder(10, 10, 10, 10));

        JLabel lbl = new JLabel("Danh sách tài khoản");
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lbl.setForeground(PRIMARY_BLUE);
        lbl.setBorder(new EmptyBorder(5, 10, 10, 0));
        card.add(lbl, BorderLayout.NORTH);

        String[] columns = { "ID", "Tên tài khoản", "Salt", "Trạng thái", "Employee ID", "Auth" };
        model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };

        table = new JTable(model);
        styleTable(table);

        JScrollPane sp = new JScrollPane(table);
        sp.setBorder(BorderFactory.createLineBorder(BORDER_COLOR, 1));
        card.add(sp, BorderLayout.CENTER);

        return card;
    }

    private JPanel createActionPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        panel.setOpaque(false);

        JButton btnDelete = createModernButton("Xóa tài khoản", DANGER_RED, 150, 38);
        btnDelete.addActionListener(e -> deleteRow());

        JButton btnExport = createModernButton("Xuất PDF", TEAL, 120, 38);
        btnExport.addActionListener(e -> exportPDF());

        panel.add(btnDelete);
        panel.add(btnExport);
        return panel;
    }

    private JButton createModernButton(String text, Color color, int width, int height) {
        JButton btn = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (getModel().isPressed()) g2.setColor(color.darker());
                else if (getModel().isRollover()) g2.setColor(color.brighter());
                else g2.setColor(color);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.setColor(Color.WHITE);
                FontMetrics fm = g2.getFontMetrics();
                int x = (getWidth() - fm.stringWidth(getText())) / 2;
                int y = (getHeight() + fm.getAscent() - fm.getDescent()) / 2;
                g2.drawString(getText(), x, y);
            }
        };
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setForeground(Color.WHITE);
        btn.setPreferredSize(new Dimension(width, height));
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setContentAreaFilled(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private void styleTable(JTable table) {
        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 13));
        header.setBackground(PRIMARY_BLUE);
        header.setForeground(Color.WHITE);
        header.setPreferredSize(new Dimension(0, 40));
        header.setBorder(BorderFactory.createEmptyBorder());
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setRowHeight(35);
        table.setGridColor(BORDER_COLOR);
        table.setSelectionBackground(new Color(227, 242, 253));
        table.setSelectionForeground(Color.BLACK);
    }

    // ---------------- Logic ----------------

    private void loadData() {
        model.setRowCount(0);
        AccountDAO dao = new AccountDAO();
        List<Account> list = dao.getAll();
        for (Account a : list) {
            model.addRow(new Object[]{
                    a.getAccountId(), a.getAccountName(), a.getSalt(),
                    a.isActive() ? "✅ Active" : "❌ Inactive",
                    a.getEmployeeId(), a.getAuth()
            });
        }
    }

    private void searchAccount() {
        String key = txtSearch.getText().trim().toLowerCase();
        if (key.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập từ khóa tìm kiếm!", "Thông báo",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        model.setRowCount(0);
        AccountDAO dao = new AccountDAO();
        List<Account> list = dao.getAll();
        for (Account a : list) {
            if (a.getAccountName().toLowerCase().contains(key)
                    || a.getAuth().toLowerCase().contains(key)
                    || (a.isActive() ? "active" : "inactive").contains(key)) {
                model.addRow(new Object[]{
                        a.getAccountId(), a.getAccountName(), a.getSalt(),
                        a.isActive() ? "✅ Active" : "❌ Inactive",
                        a.getEmployeeId(), a.getAuth()
                });
            }
        }
    }

    private void deleteRow() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn tài khoản cần xóa!", "Cảnh báo",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        int id = (int) model.getValueAt(row, 0);
        int confirm = JOptionPane.showConfirmDialog(this,
                "Bạn có chắc muốn xóa tài khoản ID: " + id + "?", "Xác nhận",
                JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            if (new AccountDAO().delete(id)) {
                JOptionPane.showMessageDialog(this, "✅ Xóa thành công!");
                loadData();
            } else {
                JOptionPane.showMessageDialog(this, "❌ Không thể xóa tài khoản này!", "Lỗi",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void exportPDF() {
        try {
            java.text.MessageFormat header = new java.text.MessageFormat("DANH SÁCH TÀI KHOẢN");
            java.text.MessageFormat footer = new java.text.MessageFormat("Trang {0,number,integer}");
            table.print(JTable.PrintMode.FIT_WIDTH, header, footer);
            JOptionPane.showMessageDialog(this, "Xuất PDF thành công!", "Thành công",
                    JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Lỗi khi xuất PDF: " + ex.getMessage(), "Lỗi",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
}
