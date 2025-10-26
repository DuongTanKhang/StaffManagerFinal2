package com.example.swingapp.ui;

import com.example.swingapp.model.Shift;
import com.example.swingapp.service.ShiftService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Time;
import java.util.List;

public class ShiftPanel extends JPanel {
    private final ShiftService service = new ShiftService();
    private final DefaultTableModel model = new DefaultTableModel();
    private final JTable table = new JTable(model);

    public ShiftPanel() {
        setLayout(new BorderLayout(10, 10));
        setBackground(Color.WHITE);
        initTable();
        initButtons();
        loadData();
    }

    // --------------------------
    // Bảng hiển thị danh sách
    // --------------------------
    private void initTable() {
        model.setColumnIdentifiers(new Object[]{"ID", "Tên ca", "Giờ bắt đầu", "Giờ kết thúc"});
        table.setFillsViewportHeight(true);
        table.setRowHeight(25);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createTitledBorder("Danh sách ca làm việc"));
        add(scroll, BorderLayout.CENTER);
    }

    // --------------------------
    // Thanh nút chức năng CRUD
    // --------------------------
    private void initButtons() {
        JPanel panelButtons = new JPanel();
        panelButtons.setLayout(new FlowLayout(FlowLayout.CENTER, 15, 10));

        JButton btnAdd = new JButton("➕ Thêm");
        JButton btnEdit = new JButton("✏️ Sửa");
        JButton btnDelete = new JButton("🗑️ Xóa");
        JButton btnRefresh = new JButton("🔄 Làm mới");

        panelButtons.add(btnAdd);
        panelButtons.add(btnEdit);
        panelButtons.add(btnDelete);
        panelButtons.add(btnRefresh);

        add(panelButtons, BorderLayout.SOUTH);

        // Sự kiện
        btnAdd.addActionListener(e -> openForm(null));
        btnEdit.addActionListener(e -> {
            int selected = table.getSelectedRow();
            if (selected == -1) {
                JOptionPane.showMessageDialog(this, "Vui lòng chọn 1 dòng để sửa");
                return;
            }
            int id = (int) model.getValueAt(selected, 0);
            String name = (String) model.getValueAt(selected, 1);
            Time start = Time.valueOf(model.getValueAt(selected, 2).toString());
            Time end = Time.valueOf(model.getValueAt(selected, 3).toString());
            openForm(new Shift(id, name, start, end));
        });

        btnDelete.addActionListener(e -> deleteShift());
        btnRefresh.addActionListener(e -> loadData());
    }

    // --------------------------
    // Nạp dữ liệu từ DB
    // --------------------------
    private void loadData() {
        model.setRowCount(0);
        List<Shift> list = service.getAll();
        for (Shift s : list) {
            model.addRow(new Object[]{
                    s.getId(), s.getShiftName(), s.getStartTime(), s.getEndTime()
            });
        }
    }

    // --------------------------
    // Xóa ca làm
    // --------------------------
    private void deleteShift() {
        int selected = table.getSelectedRow();
        if (selected == -1) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn ca làm để xóa");
            return;
        }

        int id = (int) model.getValueAt(selected, 0);
        int confirm = JOptionPane.showConfirmDialog(this,
                "Bạn có chắc muốn xóa ca này?",
                "Xác nhận", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            if (service.delete(id)) {
                JOptionPane.showMessageDialog(this, "Xóa thành công!");
                loadData();
            } else {
                JOptionPane.showMessageDialog(this, "Không thể xóa!");
            }
        }
    }

    // --------------------------
    // Mở form thêm / sửa ca làm
    // --------------------------
    private void openForm(Shift shift) {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), true);
        dialog.setTitle(shift == null ? "Thêm ca làm mới" : "Cập nhật ca làm");
        dialog.setSize(400, 300);
        dialog.setLayout(new GridLayout(5, 2, 10, 10));
        dialog.setLocationRelativeTo(this);

        JLabel lblName = new JLabel("Tên ca:");
        JTextField txtName = new JTextField();
        JLabel lblStart = new JLabel("Giờ bắt đầu (HH:MM:SS):");
        JTextField txtStart = new JTextField();
        JLabel lblEnd = new JLabel("Giờ kết thúc (HH:MM:SS):");
        JTextField txtEnd = new JTextField();

        JButton btnSave = new JButton("Lưu");
        JButton btnCancel = new JButton("Hủy");

        if (shift != null) {
            txtName.setText(shift.getShiftName());
            txtStart.setText(shift.getStartTime().toString());
            txtEnd.setText(shift.getEndTime().toString());
        }

        dialog.add(lblName);
        dialog.add(txtName);
        dialog.add(lblStart);
        dialog.add(txtStart);
        dialog.add(lblEnd);
        dialog.add(txtEnd);
        dialog.add(new JLabel());
        dialog.add(new JLabel());
        dialog.add(btnSave);
        dialog.add(btnCancel);

        btnCancel.addActionListener(e -> dialog.dispose());
        btnSave.addActionListener(e -> {
            try {
                String name = txtName.getText().trim();
                Time start = Time.valueOf(txtStart.getText().trim());
                Time end = Time.valueOf(txtEnd.getText().trim());

                if (name.isEmpty()) {
                    JOptionPane.showMessageDialog(dialog, "Tên ca không được để trống!");
                    return;
                }

                Shift s = new Shift();
                s.setShiftName(name);
                s.setStartTime(start);
                s.setEndTime(end);

                boolean success;
                if (shift == null) success = service.add(s);
                else {
                    s.setId(shift.getId());
                    success = service.update(s);
                }

                if (success) {
                    JOptionPane.showMessageDialog(dialog, "Lưu thành công!");
                    loadData();
                    dialog.dispose();
                } else {
                    JOptionPane.showMessageDialog(dialog, "Lưu thất bại!");
                }

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "Lỗi định dạng giờ! Dạng hợp lệ: 08:00:00");
            }
        });

        dialog.setVisible(true);
    }
}
