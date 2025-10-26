package com.example.swingapp.ui.module;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.*;
import java.awt.*;
import java.util.List;
import com.example.swingapp.dao.OTJunctionDAO;
import com.example.swingapp.dao.AbsentDAO;
import com.example.swingapp.model.OTJunction;
import com.example.swingapp.model.Absent;

public class OvertimeAbsentPanel extends JPanel {

    private JTable tblOT, tblAbsent;
    private DefaultTableModel modelOT, modelAbsent;

    // Color palette
    private static final Color PRIMARY_BLUE = new Color(25, 118, 210);
    private static final Color ACCENT_BLUE = new Color(33, 150, 243);
    private static final Color BG_LIGHT = new Color(245, 247, 250);
    private static final Color CARD_WHITE = Color.WHITE;
    private static final Color BORDER_COLOR = new Color(224, 235, 250);
    private static final Color TEAL = new Color(0, 150, 136);

    public OvertimeAbsentPanel() {
        setBackground(BG_LIGHT);
        setLayout(new BorderLayout(0, 20));
        setBorder(new EmptyBorder(0, 0, 0, 0));

        // Header Gradient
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
        JLabel lblTitle = new JLabel("QUẢN LÝ OT & NGHỈ PHÉP", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblTitle.setForeground(Color.WHITE);
        headerPanel.add(lblTitle, BorderLayout.CENTER);
        add(headerPanel, BorderLayout.NORTH);

        // Content panel
        JPanel content = new JPanel(new GridLayout(2, 1, 0, 15));
        content.setOpaque(false);
        content.setBorder(new EmptyBorder(15, 25, 20, 25));

        // OT section
        JPanel otCard = createCardPanel("DANH SÁCH LÀM THÊM GIỜ (OT)");
        modelOT = new DefaultTableModel(
                new String[]{"ID", "WorkScheduleID", "OTTypeID", "CheckIn", "CheckOut", "Xác nhận"}, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
        tblOT = new JTable(modelOT);
        styleTable(tblOT);
        otCard.add(new JScrollPane(tblOT), BorderLayout.CENTER);

        JButton btnReloadOT = createModernButton("Tải lại OT", TEAL, 130, 35);
        btnReloadOT.addActionListener(e -> loadOT());
        JPanel otBtnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        otBtnPanel.setOpaque(false);
        otBtnPanel.add(btnReloadOT);
        otCard.add(otBtnPanel, BorderLayout.SOUTH);
        content.add(otCard);

        // Absent section
        JPanel abCard = createCardPanel("DANH SÁCH NGHỈ PHÉP");
        modelAbsent = new DefaultTableModel(
                new String[]{"ID", "Loại", "Lý do", "Mô tả"}, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
        tblAbsent = new JTable(modelAbsent);
        styleTable(tblAbsent);
        abCard.add(new JScrollPane(tblAbsent), BorderLayout.CENTER);

        JButton btnReloadAb = createModernButton("Tải lại nghỉ phép", TEAL, 160, 35);
        btnReloadAb.addActionListener(e -> loadAbsent());
        JPanel abBtnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        abBtnPanel.setOpaque(false);
        abBtnPanel.add(btnReloadAb);
        abCard.add(abBtnPanel, BorderLayout.SOUTH);
        content.add(abCard);

        add(content, BorderLayout.CENTER);
        loadData();
    }

    // ========= UI Helpers =========

    private JPanel createCardPanel(String title) {
        JPanel panel = new JPanel(new BorderLayout()) {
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
        panel.setOpaque(false);
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));

        JLabel lbl = new JLabel(title);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lbl.setForeground(PRIMARY_BLUE);
        lbl.setBorder(new EmptyBorder(0, 10, 10, 0));
        panel.add(lbl, BorderLayout.NORTH);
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
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setRowHeight(35);
        table.setGridColor(BORDER_COLOR);
        table.setSelectionBackground(new Color(227, 242, 253));
        table.setSelectionForeground(Color.BLACK);
    }

    // ========= Data Load =========

    private void loadData() {
        loadOT();
        loadAbsent();
    }

    private void loadOT() {
        modelOT.setRowCount(0);
        List<OTJunction> list = new OTJunctionDAO().getAll();
        for (OTJunction o : list) {
            modelOT.addRow(new Object[]{
                    o.getId(), o.getWorkScheduleId(), o.getOtTypeId(),
                    o.getOtCheckInTime(), o.getOtCheckOutTime(),
                    o.isOtConfirm() ? "✅ Xác nhận" : "❌ Chưa duyệt"
            });
        }
    }

    private void loadAbsent() {
        modelAbsent.setRowCount(0);
        List<Absent> list = new AbsentDAO().getAll();
        for (Absent a : list) {
            modelAbsent.addRow(new Object[]{
                    a.getId(), a.getAbsentType(), a.getReason(), a.getDescription()
            });
        }
    }
}
