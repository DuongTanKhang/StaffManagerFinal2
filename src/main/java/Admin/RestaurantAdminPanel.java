// RestaurantAdminPanel.java (Updated main panel)
package Admin;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;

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

public class RestaurantAdminPanel extends JPanel {
	private static final long serialVersionUID = 1L;
	private DefaultTableModel model;
	private JTable tableRestaurant;
	private JTextField txtSearch;

	// Form instance (separate)
	private RestaurantFormPanel formPanel;

	// Buttons
	private JButton btnAdd;

	// Modern Color Palette
	private static final Color PRIMARY_BLUE = new Color(25, 118, 210);
	private static final Color ACCENT_BLUE = new Color(33, 150, 243);
	private static final Color BG_LIGHT = new Color(250, 251, 255);
	private static final Color CARD_WHITE = new Color(255, 255, 255);
	private static final Color TEXT_PRIMARY = new Color(33, 33, 33);
	private static final Color BORDER_COLOR = new Color(224, 235, 250);
	private static final Color DANGER_RED = new Color(244, 67, 54);
	private static final Color TEAL = new Color(0, 150, 136);

	public RestaurantAdminPanel() {
		setBackground(BG_LIGHT);
		setLayout(new BorderLayout(0, 20));
		setBorder(new EmptyBorder(0, 0, 0, 0));

		// Top: Search Bar
		var searchPanel = createSearchPanel();
		add(searchPanel, BorderLayout.NORTH);

		// Center: Main Content
		var contentPanel = new JPanel(new BorderLayout(0, 15));
		contentPanel.setBackground(BG_LIGHT);
		contentPanel.setBorder(new EmptyBorder(0, 0, 0, 0));

		// Form Panel (hidden initially)
		formPanel = new RestaurantFormPanel(this::handleFormSave, this::handleFormCancel);
		formPanel.setVisible(false);
		contentPanel.add(formPanel, BorderLayout.NORTH);

		// Table Panel
		var tableCard = createModernTablePanel();
		contentPanel.add(tableCard, BorderLayout.CENTER);

		add(contentPanel, BorderLayout.CENTER);

		// Bottom: Action Buttons (only Delete and PDF for balance)
		var actionPanel = createModernActionPanel();
		add(actionPanel, BorderLayout.SOUTH);
	}

	private JPanel createSearchPanel() {
		JPanel panel = new JPanel() {
			@Override
			protected void paintComponent(Graphics g) {
				super.paintComponent(g);
				var g2 = (Graphics2D) g;
				g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
				g2.setColor(CARD_WHITE);
				g2.fillRoundRect(0, 0, getWidth(), getHeight(), 15, 15);
				g2.setColor(BORDER_COLOR);
				g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 15, 15);
			}
		};
		panel.setOpaque(false);
		panel.setLayout(new FlowLayout(FlowLayout.LEFT, 15, 15));
		panel.setPreferredSize(new Dimension(0, 70));

		// TextField search
		txtSearch = new JTextField("Tìm kiếm nhà hàng...");
		txtSearch.setColumns(30);
		txtSearch.setFont(new Font("Segoe UI", Font.PLAIN, 13));
		txtSearch.setForeground(Color.GRAY);
		txtSearch.setBackground(new Color(248, 250, 252));
		txtSearch.setBorder(BorderFactory.createCompoundBorder(
				BorderFactory.createLineBorder(BORDER_COLOR, 1, true),
				new EmptyBorder(8, 12, 8, 12)));
		txtSearch.setOpaque(false);

		txtSearch.addFocusListener(new java.awt.event.FocusAdapter() {
			@Override
			public void focusGained(java.awt.event.FocusEvent e) {
				if (txtSearch.getText().equals("Tìm kiếm nhà hàng...")) {
					txtSearch.setText("");
					txtSearch.setForeground(TEXT_PRIMARY);
				}
			}

			@Override
			public void focusLost(java.awt.event.FocusEvent e) {
				if (txtSearch.getText().trim().isEmpty()) {
					txtSearch.setText("Tìm kiếm nhà hàng...");
					txtSearch.setForeground(Color.GRAY);
				}
			}
		});

		// Enter key triggers search
		txtSearch.addActionListener(e -> searchRestaurant());

		// Search button
		var btnSearch = createModernButton("Tìm Kiếm", PRIMARY_BLUE, 120, 38);
		btnSearch.addActionListener(e -> searchRestaurant());

		// Add new button
		btnAdd = createModernButton("+ Thêm Mới", ACCENT_BLUE, 130, 38);
		btnAdd.addActionListener(e -> addRestaurant());

		panel.add(txtSearch);
		panel.add(btnSearch);
		panel.add(Box.createHorizontalStrut(200));
		panel.add(btnAdd);

		return panel;
	}

	private JPanel createModernTablePanel() {
		JPanel cardPanel = new JPanel() {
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
		cardPanel.setOpaque(false);
		cardPanel.setLayout(new BorderLayout());
		cardPanel.setBorder(new EmptyBorder(20, 25, 20, 25));

		// Header
		var headerLabel = new JLabel("DANH SÁCH NHÀ HÀNG");
		headerLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
		headerLabel.setForeground(PRIMARY_BLUE);
		headerLabel.setBorder(new EmptyBorder(0, 0, 15, 0));

		// Table
		String[] columns = { "ID", "Tên Nhà Hàng", "Tên Đường" };
		Object[][] data = {};  // rỗng ban đầu
		model = new DefaultTableModel(data, new String[] { "ID", "Tên Nhà Hàng", "Tên Đường" }) {
			@Override
			public boolean isCellEditable(int row, int column) { return false; }
		};
		tableRestaurant = new JTable(model);
		styleTable(tableRestaurant);

		loadRestaurantTable("");
		tableRestaurant.addMouseListener(new java.awt.event.MouseAdapter() {
			@Override
			public void mouseClicked(java.awt.event.MouseEvent evt) {
				tableRestaurantMouseClicked(evt);
			}
		});

		var scrollPane = new JScrollPane(tableRestaurant);
		scrollPane.setBorder(BorderFactory.createLineBorder(BORDER_COLOR, 1));
		scrollPane.getViewport().setBackground(CARD_WHITE);

		cardPanel.add(headerLabel, BorderLayout.NORTH);
		cardPanel.add(scrollPane, BorderLayout.CENTER);

		return cardPanel;
	}

	private JPanel createModernActionPanel() {
		var actionPanel = new JPanel();
		actionPanel.setBackground(BG_LIGHT);
		actionPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 20, 10)); // Center for balance
		actionPanel.setBorder(new EmptyBorder(10, 0, 0, 0));

		// Delete Button
		var btnDelete = createModernButton("Xóa", DANGER_RED, 120, 38);
		btnDelete.addActionListener(e -> deleteRestaurant());
		actionPanel.add(btnDelete);

		// Export PDF Button (only this for simplicity)
		var btnPDF = createModernButton("Xuất PDF", TEAL, 120, 38);
		btnPDF.addActionListener(e -> printPDF());
		actionPanel.add(btnPDF);

		return actionPanel;
	}

	// Helper Methods
	private JLabel createFieldLabel(String text) {
		var label = new JLabel(text);
		label.setFont(new Font("Segoe UI", Font.BOLD, 13));
		label.setForeground(TEXT_PRIMARY);
		return label;
	}

	private JTextField createStyledTextField(String placeholder, int width) {
		JTextField field = new JTextField(placeholder) {
			@Override
			protected void paintComponent(Graphics g) {
				var g2d = (Graphics2D) g;
				g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
				g2d.setColor(getBackground());
				g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
				super.paintComponent(g);
			}
		};
		field.setFont(new Font("Segoe UI", Font.PLAIN, 13));
		field.setForeground(TEXT_PRIMARY);
		field.setBackground(new Color(248, 250, 252));
		field.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(BORDER_COLOR, 1, true),
				new EmptyBorder(8, 12, 8, 12)));
		field.setPreferredSize(new Dimension(width, 38));
		field.setOpaque(false);
		return field;
	}

	private JButton createModernButton(String text, Color bgColor, int width, int height) {
		JButton button = new JButton(text) {
			@Override
			protected void paintComponent(Graphics g) {
				var g2d = (Graphics2D) g;
				g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

				if (getModel().isPressed()) {
					g2d.setColor(bgColor.darker());
				} else if (getModel().isRollover()) {
					g2d.setColor(bgColor.brighter());
				} else {
					g2d.setColor(bgColor);
				}

				g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);

				g2d.setColor(Color.WHITE);
				g2d.setFont(getFont());
				var fm = g2d.getFontMetrics();
				var textX = (getWidth() - fm.stringWidth(getText())) / 2;
				var textY = (getHeight() + fm.getAscent() - fm.getDescent()) / 2;
				g2d.drawString(getText(), textX, textY);
			}
		};

		button.setFont(new Font("Segoe UI", Font.BOLD, 13));
		button.setForeground(Color.WHITE);
		button.setPreferredSize(new Dimension(width, height));
		button.setBorderPainted(false);
		button.setFocusPainted(false);
		button.setContentAreaFilled(false);
		button.setCursor(new Cursor(Cursor.HAND_CURSOR));

		return button;
	}

	private void styleTable(JTable table) {
		// Header styling
		var header = table.getTableHeader();
		header.setFont(new Font("Segoe UI", Font.BOLD, 13));
		header.setBackground(PRIMARY_BLUE);
		header.setForeground(Color.WHITE);
		header.setPreferredSize(new Dimension(0, 40));
		header.setBorder(BorderFactory.createEmptyBorder());

		DefaultTableCellRenderer headerRenderer = new DefaultTableCellRenderer() {
			@Override
			public java.awt.Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
					boolean hasFocus, int row, int column) {
				super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
				setBackground(PRIMARY_BLUE);
				setForeground(Color.WHITE);
				setFont(new Font("Segoe UI", Font.BOLD, 13));
				setHorizontalAlignment(JLabel.CENTER);
				setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
				return this;
			}
		};

		for (var i = 0; i < table.getColumnCount(); i++) {
			table.getColumnModel().getColumn(i).setHeaderRenderer(headerRenderer);
		}

		// Cell styling
		table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
		table.setRowHeight(35);
		table.setGridColor(BORDER_COLOR);
		table.setSelectionBackground(new Color(227, 242, 253));
		table.setSelectionForeground(TEXT_PRIMARY);
		table.setShowVerticalLines(true);
		table.setShowHorizontalLines(true);
		table.setIntercellSpacing(new Dimension(1, 1));

		// Center align ID column
		var centerRenderer = new DefaultTableCellRenderer();
		centerRenderer.setHorizontalAlignment(JLabel.CENTER);
		table.getColumnModel().getColumn(0).setCellRenderer(centerRenderer);
	}

	// Event Handlers
	private void searchRestaurant() {
		var keyword = txtSearch.getText().trim();
		if (keyword.isEmpty()) {
			JOptionPane.showMessageDialog(this, "Vui lòng nhập từ khóa tìm kiếm!", "Thông Báo",
					JOptionPane.WARNING_MESSAGE);
		} else {
			loadRestaurantTable(keyword);
		}
	}

	private void loadRestaurantTable(String keyword) {
		try (var conn = DBConnection.getConnection()) {
			var sql = """
					SELECT r.id, r.name, s.street_name \
					FROM tbl_Restaurant r \
					LEFT JOIN tbl_Street s ON r.street_id = s.id \
					WHERE r.name LIKE ? OR s.street_name LIKE ? \
					ORDER BY r.id""";
			try (var stmt = conn.prepareStatement(sql)) {
				var kw = "%" + (keyword != null ? keyword : "") + "%";
				stmt.setString(1, kw);
				stmt.setString(2, kw);
				var rs = stmt.executeQuery();

				// Clear table
				model.setRowCount(0);

				while (rs.next()) {
					Object[] row = {
							rs.getInt("id"),
							rs.getString("name"),
							rs.getString("street_name")
					};
					model.addRow(row);
				}
			}

		} catch (Exception ex) {
			ex.printStackTrace();
			JOptionPane.showMessageDialog(this, "Lỗi load dữ liệu: " + ex.getMessage());
		}
	}
	private void addRestaurant() {
		formPanel.setAddMode(true);
		formPanel.setVisible(true);
		btnAdd.setVisible(false);
		formPanel.focusNameField();
	}

	private void tableRestaurantMouseClicked(java.awt.event.MouseEvent evt) {
		var selectedRow = tableRestaurant.getSelectedRow();
		if (selectedRow != -1) {
			formPanel.setEditMode(selectedRow, getRowData(selectedRow));
			formPanel.setVisible(true);
			btnAdd.setVisible(false);
			formPanel.focusNameField();
		}
	}

	// Callback từ form
	private void handleFormSave(ActionEvent e) {
		var command = e.getActionCommand();
		var formData = formPanel.getFormData();

		try (var conn = DBConnection.getConnection()) {
			if ("add".equals(command)) {
				var sql = "INSERT INTO tbl_Restaurant(id, name, street_id) VALUES(?, ?, ?)";
				try (var stmt = conn.prepareStatement(sql)) {
					stmt.setInt(1, Integer.parseInt(formData[0].toString()));
					stmt.setString(2, formData[1].toString());
					stmt.setInt(3, (Integer) formData[2]);
					stmt.executeUpdate();
				}
				JOptionPane.showMessageDialog(this, "Thêm nhà hàng mới thành công!", "Thành Công", JOptionPane.INFORMATION_MESSAGE);

			} else if ("update".equals(command)) {
				var sql = "UPDATE tbl_Restaurant SET name = ?, street_id = ? WHERE id = ?";
				try (var stmt = conn.prepareStatement(sql)) {
					stmt.setString(1, formData[1].toString());
					stmt.setInt(2, (Integer) formData[2]);
					stmt.setInt(3, Integer.parseInt(formData[0].toString()));
					stmt.executeUpdate();
				}
				JOptionPane.showMessageDialog(this, "Cập nhật nhà hàng thành công!", "Thành Công", JOptionPane.INFORMATION_MESSAGE);
			}

			// **Load lại dữ liệu từ DB**
			loadRestaurantTable("");

		} catch (Exception ex) {
			ex.printStackTrace();
			JOptionPane.showMessageDialog(this, "Lỗi khi lưu dữ liệu: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
		}

		// Sau save: Ẩn form, hiện btnAdd
		formPanel.setVisible(false);
		btnAdd.setVisible(true);
	}


	private void handleFormCancel(ActionEvent e) {
		formPanel.setVisible(false);
		btnAdd.setVisible(true);
	}

	private Object[] getRowData(int row) {
		return new Object[] { model.getValueAt(row, 0), model.getValueAt(row, 1), model.getValueAt(row, 2) };
	}

	private void deleteRestaurant() {
		var selectedRow = tableRestaurant.getSelectedRow();
		if (selectedRow != -1) {
			var confirm = JOptionPane.showConfirmDialog(this, "Bạn có chắc chắn muốn xóa nhà hàng này?", "Xác Nhận Xóa",
					JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

			if (confirm == JOptionPane.YES_OPTION) {
				model.removeRow(selectedRow);
				if (formPanel.isVisible()) {
					formPanel.setVisible(false);
					btnAdd.setVisible(true);
				}
				JOptionPane.showMessageDialog(this, "Đã xóa nhà hàng thành công!", "Thành Công",
						JOptionPane.INFORMATION_MESSAGE);
			}
		} else {
			JOptionPane.showMessageDialog(this, "Vui lòng chọn nhà hàng cần xóa!", "Cảnh Báo",
					JOptionPane.WARNING_MESSAGE);
		}
	}

	private void printPDF() {
		try {
			var header = new java.text.MessageFormat("DANH SÁCH NHÀ HÀNG");
			var footer = new java.text.MessageFormat("Trang {0,number,integer}");
			tableRestaurant.print(javax.swing.JTable.PrintMode.FIT_WIDTH, header, footer);
			JOptionPane.showMessageDialog(this, "Xuất PDF thành công!", "Thành Công", JOptionPane.INFORMATION_MESSAGE);
		} catch (Exception ex) {
			JOptionPane.showMessageDialog(this, "Lỗi khi xuất PDF: " + ex.getMessage(), "Lỗi",
					JOptionPane.ERROR_MESSAGE);
		}
	}
}