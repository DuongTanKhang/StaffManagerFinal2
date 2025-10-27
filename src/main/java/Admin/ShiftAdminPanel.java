package Admin;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.sql.PreparedStatement;
import java.text.MessageFormat;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

import com.example.swingapp.util.DBConnection;

public class ShiftAdminPanel extends JPanel {
	private static final long serialVersionUID = 1L;
	private DefaultTableModel model;
	private JTable table;
	private JTextField txtSearch;
	private JButton btnAdd;
	private ShiftFormPanel formPanel;

	// Color palette
	private static final Color PRIMARY_BLUE = new Color(25, 118, 210);
	private static final Color ACCENT_BLUE = new Color(33, 150, 243);
	private static final Color BG_LIGHT = new Color(250, 251, 255);
	private static final Color CARD_WHITE = new Color(255, 255, 255);
	private static final Color TEXT_PRIMARY = new Color(33, 33, 33);
	private static final Color BORDER_COLOR = new Color(224, 235, 250);
	private static final Color DANGER_RED = new Color(244, 67, 54);
	private static final Color TEAL = new Color(0, 150, 136);

	public ShiftAdminPanel() {
		setBackground(BG_LIGHT);
		setLayout(new BorderLayout(0, 20));

		add(createSearchPanel(), BorderLayout.NORTH);

		var content = new JPanel(new BorderLayout(0, 15));
		content.setBackground(BG_LIGHT);

		formPanel = new ShiftFormPanel(this::onSave, this::onCancel);
		formPanel.setVisible(false);
		content.add(formPanel, BorderLayout.NORTH);

		content.add(createTableCard(), BorderLayout.CENTER);
		add(content, BorderLayout.CENTER);

		var actions = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
		actions.setBackground(BG_LIGHT);
		var btnDelete = createButton("Xóa", DANGER_RED, 110, 36);
		btnDelete.addActionListener(e -> deleteRow());
		var btnPDF = createButton("Xuất PDF", TEAL, 110, 36);
		btnPDF.addActionListener(e -> printPDF());
		actions.add(btnDelete);
		actions.add(btnPDF);
		add(actions, BorderLayout.SOUTH);
	}

	private JPanel createSearchPanel() {
		JPanel p = new JPanel() {
			@Override
			protected void paintComponent(Graphics g) {
				super.paintComponent(g);
				var g2d = (Graphics2D) g;
				g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
				g2d.setColor(CARD_WHITE);
				g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 15, 15);
				g2d.setColor(BORDER_COLOR);
				g2d.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 15, 15);
			}
		};
		p.setOpaque(false);
		p.setLayout(new FlowLayout(FlowLayout.LEFT, 15, 15));
		p.setPreferredSize(new Dimension(0, 70));

		txtSearch = styledField("Tìm kiếm ca làm...", 400);
		p.add(txtSearch);

		var btnSearch = createButton("Tìm Kiếm", PRIMARY_BLUE, 110, 36);
		btnSearch.addActionListener(e -> search());
		p.add(btnSearch);

		p.add(Box.createHorizontalStrut(200));

		btnAdd = createButton("+ Thêm Mới", ACCENT_BLUE, 130, 36);
		btnAdd.addActionListener(e -> addNew());
		p.add(btnAdd);

		return p;
	}

	private JPanel createTableCard() {
		JPanel card = new JPanel() {
			@Override
			protected void paintComponent(Graphics g) {
				super.paintComponent(g);
				var g2d = (Graphics2D) g;
				g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
				g2d.setColor(new Color(0, 0, 0, 8));
				g2d.fillRoundRect(2, 2, getWidth() - 4, getHeight() - 4, 15, 15);
				g2d.setColor(CARD_WHITE);
				g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 15, 15);
			}
		};
		card.setOpaque(false);
		card.setLayout(new BorderLayout());
		card.setBorder(new EmptyBorder(20, 25, 20, 25));

		var header = new JLabel("DANH SÁCH CA LÀM VIỆC");
		header.setFont(new Font("Segoe UI", Font.BOLD, 16));
		header.setForeground(PRIMARY_BLUE);
		header.setBorder(new EmptyBorder(0, 0, 12, 0));

		model = new DefaultTableModel(new String[] { "Tên Ca", "Giờ Bắt Đầu", "Giờ Kết Thúc" }, 0) {
			@Override
			public boolean isCellEditable(int r, int c) {
				return false;
			}
		};

		table = new JTable(model);
		styleTable(table);
		loadShiftTable();

		table.addMouseListener(new java.awt.event.MouseAdapter() {
			@Override
			public void mouseClicked(java.awt.event.MouseEvent e) {
				var r = table.getSelectedRow();
				if (r != -1) {
					formPanel.setEditMode(r, getRow(r));
					formPanel.setVisible(true);
					btnAdd.setVisible(false);
					formPanel.focusFirst();
				}
			}
		});

		var sp = new JScrollPane(table);
		sp.setBorder(BorderFactory.createLineBorder(BORDER_COLOR, 1));
		sp.getViewport().setBackground(CARD_WHITE);

		card.add(header, BorderLayout.NORTH);
		card.add(sp, BorderLayout.CENTER);
		return card;
	}

	private JTextField styledField(String placeholder, int w) {
		JTextField f = new JTextField(placeholder) {
			@Override
			protected void paintComponent(Graphics g) {
				var g2d = (Graphics2D) g;
				g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
				g2d.setColor(getBackground());
				g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
				super.paintComponent(g);
			}
		};
		f.setFont(new Font("Segoe UI", Font.PLAIN, 13));
		f.setForeground(TEXT_PRIMARY);
		f.setBackground(new Color(248, 250, 252));
		f.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(BORDER_COLOR, 1, true),
				new EmptyBorder(8, 12, 8, 12)));
		f.setPreferredSize(new Dimension(w, 36));
		f.setOpaque(false);
		return f;
	}

	private JButton createButton(String text, Color bg, int w, int h) {
		JButton b = new JButton(text) {
			@Override
			protected void paintComponent(Graphics g) {
				var g2d = (Graphics2D) g;
				g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
				if (getModel().isPressed()) {
					g2d.setColor(bg.darker());
				} else if (getModel().isRollover()) {
					g2d.setColor(bg.brighter());
				} else {
					g2d.setColor(bg);
				}
				g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
				g2d.setColor(Color.WHITE);
				var fm = g2d.getFontMetrics(getFont());
				var x = (getWidth() - fm.stringWidth(getText())) / 2;
				var y = (getHeight() + fm.getAscent() - fm.getDescent()) / 2;
				g2d.drawString(getText(), x, y);
			}
		};
		b.setFont(new Font("Segoe UI", Font.BOLD, 13));
		b.setForeground(Color.WHITE);
		b.setPreferredSize(new Dimension(w, h));
		b.setContentAreaFilled(false);
		b.setFocusPainted(false);
		b.setBorderPainted(false);
		return b;
	}

	private void styleTable(JTable t) {
		var h = t.getTableHeader();
		h.setFont(new Font("Segoe UI", Font.BOLD, 13));
		h.setBackground(PRIMARY_BLUE);
		h.setForeground(Color.WHITE);
		h.setPreferredSize(new Dimension(0, 40));
		h.setBorder(BorderFactory.createEmptyBorder());

		DefaultTableCellRenderer hr = new DefaultTableCellRenderer() {
			@Override
			public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
					boolean hasFocus, int row, int col) {
				super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, col);
				setBackground(PRIMARY_BLUE);
				setForeground(Color.WHITE);
				setFont(new Font("Segoe UI", Font.BOLD, 13));
				setHorizontalAlignment(JLabel.CENTER);
				return this;
			}
		};
		for (var i = 0; i < t.getColumnCount(); i++) {
			t.getColumnModel().getColumn(i).setHeaderRenderer(hr);
		}

		t.setFont(new Font("Segoe UI", Font.PLAIN, 13));
		t.setRowHeight(35);
		t.setGridColor(BORDER_COLOR);
		t.setSelectionBackground(new Color(227, 242, 253));
		t.setSelectionForeground(TEXT_PRIMARY);
		t.setIntercellSpacing(new Dimension(1, 1));
	}

	private Object[] getRow(int r) {
		var d = new Object[model.getColumnCount()];
		for (var i = 0; i < d.length; i++) {
			d[i] = model.getValueAt(r, i);
		}
		return d;
	}

	private void loadShiftTable() {
		try (var conn = DBConnection.getConnection()) {
			var sql = "SELECT TOP (1000) id, shift_name, start_time, end_time FROM tbl_Shift ORDER BY id";
			try (var stmt = conn.prepareStatement(sql)) {
				var rs = stmt.executeQuery();
				model.setRowCount(0);
				while (rs.next()) {
					Object[] row = {
							rs.getString("shift_name"),
							rs.getString("start_time"),
							rs.getString("end_time")
					};
					model.addRow(row);
				}
			}
		} catch (Exception ex) {
			ex.printStackTrace();
			JOptionPane.showMessageDialog(this, "Lỗi load dữ liệu: " + ex.getMessage(),
					"Lỗi", JOptionPane.ERROR_MESSAGE);
		}
	}

	private void search() {
		var q = txtSearch.getText().trim();
		if (q.isEmpty() || q.equals("Tìm kiếm ca làm...")) {
			loadShiftTable();
			return;
		}

		try (var conn = DBConnection.getConnection()) {
			var sql = "SELECT TOP (1000) id, shift_name, start_time, end_time FROM tbl_Shift WHERE shift_name LIKE ? ORDER BY id";
			try (var stmt = conn.prepareStatement(sql)) {
				stmt.setString(1, "%" + q + "%");
				var rs = stmt.executeQuery();
				model.setRowCount(0);
				while (rs.next()) {
					Object[] row = {
							rs.getInt("id"),
							rs.getString("shift_name"),
							rs.getString("start_time"),
							rs.getString("end_time")
					};
					model.addRow(row);
				}
			}
		} catch (Exception ex) {
			ex.printStackTrace();
			JOptionPane.showMessageDialog(this, "Lỗi tìm kiếm: " + ex.getMessage(),
					"Lỗi", JOptionPane.ERROR_MESSAGE);
		}
	}

	private void addNew() {
		formPanel.setAddMode(true);
		formPanel.setVisible(true);
		btnAdd.setVisible(false);
		formPanel.focusFirst();
	}

	private void deleteRow() {
		var r = table.getSelectedRow();
		if (r != -1) {
			var cf = JOptionPane.showConfirmDialog(this, "Xóa ca làm này?", "Xác nhận", JOptionPane.YES_NO_OPTION);
			if (cf == JOptionPane.YES_OPTION) {
				var id = (int) model.getValueAt(r, 0);
				try (var conn = DBConnection.getConnection()) {
					var sql = "DELETE FROM tbl_Shift WHERE id = ?";
					try (var stmt = conn.prepareStatement(sql)) {
						stmt.setInt(1, id);
						stmt.executeUpdate();
					}
					model.removeRow(r);
					formPanel.setVisible(false);
					btnAdd.setVisible(true);
					JOptionPane.showMessageDialog(this, "Đã xóa thành công!", "Thông Báo", JOptionPane.INFORMATION_MESSAGE);
				} catch (Exception ex) {
					ex.printStackTrace();
					JOptionPane.showMessageDialog(this, "Lỗi xóa: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
				}
			}
		} else {
			JOptionPane.showMessageDialog(this, "Chọn dòng cần xóa!", "Cảnh Báo", JOptionPane.WARNING_MESSAGE);
		}
	}

	private void printPDF() {
		try {
			var h = new MessageFormat("DANH SÁCH CA LÀM");
			var f = new MessageFormat("Trang {0}");
			table.print(JTable.PrintMode.FIT_WIDTH, h, f);
			JOptionPane.showMessageDialog(this, "Xuất PDF thành công!", "Thành Công", JOptionPane.INFORMATION_MESSAGE);
		} catch (Exception ex) {
			JOptionPane.showMessageDialog(this, "Lỗi xuất PDF: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
		}
	}

	private void onSave(ActionEvent e) {
		var cmd = e.getActionCommand();
		var data = formPanel.getFormData();
		if ("add".equals(cmd)) {
			// Thêm vào DB
			try (var conn = DBConnection.getConnection()) {
				var sql = "INSERT INTO tbl_Shift (shift_name, start_time, end_time) VALUES (?, ?, ?)";
				try (var stmt = conn.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {
					stmt.setString(1, (String) data[1]);
					stmt.setString(2, (String) data[2]);
					stmt.setString(3, (String) data[3]);
					stmt.executeUpdate();

					var rs = stmt.getGeneratedKeys();
					if (rs.next()) {
						data[0] = rs.getInt(1); // Lấy ID mới
					}
				}
				model.addRow(data);
				JOptionPane.showMessageDialog(this, "Thêm ca làm thành công!", "Thành Công",
						JOptionPane.INFORMATION_MESSAGE);
			} catch (Exception ex) {
				ex.printStackTrace();
				JOptionPane.showMessageDialog(this, "Lỗi thêm ca làm: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
			}
		} else {
			// Cập nhật DB
			var r = formPanel.getEditingRow();
			if (r != -1) {
				var id = (int) model.getValueAt(r, 0);
				try (var conn = DBConnection.getConnection()) {
					var sql = "UPDATE tbl_Shift SET shift_name = ?, start_time = ?, end_time = ? WHERE id = ?";
					try (var stmt = conn.prepareStatement(sql)) {
						stmt.setString(1, (String) data[1]);
						stmt.setString(2, (String) data[2]);
						stmt.setString(3, (String) data[3]);
						stmt.setInt(4, id);
						stmt.executeUpdate();
					}
					for (var i = 1; i < model.getColumnCount(); i++) {
						model.setValueAt(data[i], r, i);
					}
					JOptionPane.showMessageDialog(this, "Cập nhật thành công!", "Thành Công",
							JOptionPane.INFORMATION_MESSAGE);
				} catch (Exception ex) {
					ex.printStackTrace();
					JOptionPane.showMessageDialog(this, "Lỗi cập nhật ca làm: " + ex.getMessage(), "Lỗi",
							JOptionPane.ERROR_MESSAGE);
				}
			}
		}
		formPanel.setVisible(false);
		btnAdd.setVisible(true);
	}

	private void onCancel(ActionEvent e) {
		formPanel.setVisible(false);
		btnAdd.setVisible(true);
	}
}
