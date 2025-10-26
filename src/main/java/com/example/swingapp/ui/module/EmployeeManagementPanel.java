package com.example.swingapp.ui.module;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.*;


public class EmployeeManagementPanel extends JPanel {

	private DefaultTableModel model;
	private JTable tableEmployee;
	private JTextField txtSearch;
	private EmployeeFormPanel formPanel;
	private JButton btnAdd;

	// Modern Color Palette
	private static final Color PRIMARY_BLUE = new Color(25, 118, 210);
	private static final Color ACCENT_BLUE = new Color(33, 150, 243);
	private static final Color BG_LIGHT = new Color(250, 251, 255);
	private static final Color CARD_WHITE = new Color(255, 255, 255);
	private static final Color TEXT_PRIMARY = new Color(33, 33, 33);
	private static final Color BORDER_COLOR = new Color(224, 235, 250);
	private static final Color TEAL = new Color(0, 150, 136);

	public EmployeeManagementPanel() {
		setBackground(BG_LIGHT);
		setLayout(new BorderLayout(0, 20));
		setBorder(new EmptyBorder(0, 0, 0, 0));

		// Top: Search Bar
		JPanel searchPanel = createModernSearchPanel();
		add(searchPanel, BorderLayout.NORTH);

		// Center: Main Content
		JPanel contentPanel = new JPanel(new BorderLayout(0, 15));
		contentPanel.setBackground(BG_LIGHT);

		formPanel = new EmployeeFormPanel(this::handleFormSave, this::handleFormCancel);
		formPanel.setVisible(false);
		contentPanel.add(formPanel, BorderLayout.NORTH);

		JPanel tableCard = createModernTablePanel();
		contentPanel.add(tableCard, BorderLayout.CENTER);
		add(contentPanel, BorderLayout.CENTER);

		// Bottom: Action Buttons
		JPanel actionPanel = createModernActionPanel();
		add(actionPanel, BorderLayout.SOUTH);
	}

	// ======== UI CREATION ========

	private JPanel createModernSearchPanel() {
		JPanel searchPanel = new JPanel() {
			@Override
			protected void paintComponent(Graphics g) {
				super.paintComponent(g);
				Graphics2D g2d = (Graphics2D) g;
				g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
				g2d.setColor(CARD_WHITE);
				g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 15, 15);
				g2d.setColor(BORDER_COLOR);
				g2d.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 15, 15);
			}
		};
		searchPanel.setOpaque(false);
		searchPanel.setLayout(new FlowLayout(FlowLayout.LEFT, 15, 15));
		searchPanel.setPreferredSize(new Dimension(0, 70));

		txtSearch = createStyledTextField("Tìm kiếm theo tên, email, số điện thoại...", 400);
		searchPanel.add(txtSearch);

		JButton btnSearch = createModernButton("Tìm Kiếm", PRIMARY_BLUE, 120, 38);
		btnSearch.addActionListener(e -> searchEmployee());
		searchPanel.add(btnSearch);

		searchPanel.add(Box.createHorizontalStrut(200));

		btnAdd = createModernButton("+ Thêm Mới", ACCENT_BLUE, 130, 38);
		btnAdd.addActionListener(e -> addEmployee());
		searchPanel.add(btnAdd);

		return searchPanel;
	}

	private JPanel createModernTablePanel() {
		JPanel cardPanel = new JPanel() {
			@Override
			protected void paintComponent(Graphics g) {
				super.paintComponent(g);
				Graphics2D g2d = (Graphics2D) g;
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

		JLabel headerLabel = new JLabel("DANH SÁCH NHÂN VIÊN");
		headerLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
		headerLabel.setForeground(PRIMARY_BLUE);
		headerLabel.setBorder(new EmptyBorder(0, 0, 15, 0));

		String[] columns = { "Mã NV", "Họ Tên", "Chức Vụ", "Số ĐT", "Email", "Ngày Sinh", "Giới Tính" };
		Object[][] data = {
				{ 1, "Nguyễn Văn A", "Phục vụ", "0123456789", "nva@example.com", "01/01/1990", "Nam" },
				{ 2, "Trần Thị B", "Thu ngân", "0987654321", "ttb@example.com", "15/05/1992", "Nữ" },
				{ 3, "Lê Văn C", "Đầu bếp", "0345678901", "lvc@example.com", "20/08/1988", "Nam" },
				{ 4, "Phạm Thị D", "Quản lý", "0765432109", "ptd@example.com", "10/03/1985", "Nữ" },
				{ 5, "Hoàng Văn E", "Bảo vệ", "0876543210", "hve@example.com", "25/12/1995", "Nam" } };

		model = new DefaultTableModel(data, columns) {
			@Override
			public boolean isCellEditable(int row, int column) {
				return false;
			}
		};

		tableEmployee = new JTable(model);
		styleTable(tableEmployee);
		tableEmployee.addMouseListener(new java.awt.event.MouseAdapter() {
			public void mouseClicked(java.awt.event.MouseEvent evt) {
				tableEmployeeMouseClicked(evt);
			}
		});

		JScrollPane scrollPane = new JScrollPane(tableEmployee);
		scrollPane.setBorder(BorderFactory.createLineBorder(BORDER_COLOR, 1));
		scrollPane.getViewport().setBackground(CARD_WHITE);

		cardPanel.add(headerLabel, BorderLayout.NORTH);
		cardPanel.add(scrollPane, BorderLayout.CENTER);
		return cardPanel;
	}

	private JPanel createModernActionPanel() {
		JPanel actionPanel = new JPanel();
		actionPanel.setBackground(BG_LIGHT);
		actionPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 20, 10));
		actionPanel.setBorder(new EmptyBorder(10, 0, 0, 0));

		JButton btnPDF = createModernButton("Xuất PDF", TEAL, 120, 38);
		btnPDF.addActionListener(e -> printPDF());
		actionPanel.add(btnPDF);
		return actionPanel;
	}

	// ======== TABLE STYLE ========

	private void styleTable(JTable table) {
		JTableHeader header = table.getTableHeader();
		header.setFont(new Font("Segoe UI", Font.BOLD, 13));
		header.setBackground(PRIMARY_BLUE);
		header.setForeground(Color.WHITE);
		header.setPreferredSize(new Dimension(0, 40));
		header.setBorder(BorderFactory.createEmptyBorder());

		DefaultTableCellRenderer headerRenderer = new DefaultTableCellRenderer() {
			@Override
			public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
					boolean hasFocus, int row, int column) {
				super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
				setBackground(PRIMARY_BLUE);
				setForeground(Color.WHITE);
				setFont(new Font("Segoe UI", Font.BOLD, 13));
				setHorizontalAlignment(JLabel.CENTER);
				return this;
			}
		};

		for (int i = 0; i < table.getColumnCount(); i++) {
			table.getColumnModel().getColumn(i).setHeaderRenderer(headerRenderer);
		}

		table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
		table.setRowHeight(35);
		table.setGridColor(BORDER_COLOR);
		table.setSelectionBackground(new Color(227, 242, 253));
		table.setSelectionForeground(TEXT_PRIMARY);
		table.setShowVerticalLines(true);
		table.setShowHorizontalLines(true);
		table.setIntercellSpacing(new Dimension(1, 1));
	}

	// ======== HELPER COMPONENTS ========

	private JTextField createStyledTextField(String placeholder, int width) {
		JTextField field = new JTextField(placeholder);
		field.setFont(new Font("Segoe UI", Font.PLAIN, 13));
		field.setForeground(TEXT_PRIMARY);
		field.setBackground(new Color(248, 250, 252));
		field.setBorder(BorderFactory.createCompoundBorder(
				BorderFactory.createLineBorder(BORDER_COLOR, 1, true), new EmptyBorder(8, 12, 8, 12)));
		field.setPreferredSize(new Dimension(width, 38));
		return field;
	}

	private JButton createModernButton(String text, Color bgColor, int width, int height) {
		JButton button = new JButton(text) {
			@Override
			protected void paintComponent(Graphics g) {
				Graphics2D g2d = (Graphics2D) g;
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
				FontMetrics fm = g2d.getFontMetrics();
				int textX = (getWidth() - fm.stringWidth(getText())) / 2;
				int textY = (getHeight() + fm.getAscent() - fm.getDescent()) / 2;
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

	// ======== EVENT LOGIC ========

	private void searchEmployee() {
		String key = txtSearch.getText().trim();
		if (key.isEmpty()) {
			JOptionPane.showMessageDialog(this, "Vui lòng nhập từ khóa tìm kiếm!", "Thông Báo",
					JOptionPane.WARNING_MESSAGE);
			return;
		}
		JOptionPane.showMessageDialog(this, "Đang tìm kiếm: " + key + "\n(Demo - TODO: Implement)",
				"Tìm Kiếm", JOptionPane.INFORMATION_MESSAGE);
	}

	private void addEmployee() {
		formPanel.setAddMode(true);
		formPanel.setVisible(true);
		btnAdd.setVisible(false);
		formPanel.focusNameField();
	}

	private void tableEmployeeMouseClicked(java.awt.event.MouseEvent evt) {
		int selectedRow = tableEmployee.getSelectedRow();
		if (selectedRow != -1) {
			formPanel.setEditMode(selectedRow, getRowData(selectedRow));
			formPanel.setVisible(true);
			btnAdd.setVisible(false);
			formPanel.focusNameField();
		}
	}

	private Object[] getRowData(int row) {
		Object[] data = new Object[7];
		for (int i = 0; i < 7; i++) {
			data[i] = model.getValueAt(row, i);
		}
		return data;
	}

	private void handleFormSave(ActionEvent e) {
		String cmd = e.getActionCommand();
		Object[] formData = formPanel.getFormData();

		if ("add".equals(cmd)) {
			int newId = model.getRowCount() + 1;
			formData[0] = newId;
			model.addRow(formData);
			JOptionPane.showMessageDialog(this, "Thêm nhân viên mới thành công! ID: " + newId);
		} else if ("update".equals(cmd)) {
			int row = formPanel.getSelectedRowForEdit();
			if (row != -1) {
				for (int i = 1; i < formData.length; i++) {
					model.setValueAt(formData[i], row, i);
				}
				JOptionPane.showMessageDialog(this, "Cập nhật thành công!");
			}
		}

		formPanel.setVisible(false);
		btnAdd.setVisible(true);
	}

	private void handleFormCancel(ActionEvent e) {
		formPanel.setVisible(false);
		btnAdd.setVisible(true);
	}

	private void printPDF() {
		try {
			java.text.MessageFormat header = new java.text.MessageFormat("DANH SÁCH NHÂN VIÊN");
			java.text.MessageFormat footer = new java.text.MessageFormat("Trang {0,number,integer}");
			tableEmployee.print(JTable.PrintMode.FIT_WIDTH, header, footer);
			JOptionPane.showMessageDialog(this, "Xuất PDF thành công!", "Thành Công",
					JOptionPane.INFORMATION_MESSAGE);
		} catch (Exception ex) {
			JOptionPane.showMessageDialog(this, "Lỗi khi xuất PDF: " + ex.getMessage(), "Lỗi",
					JOptionPane.ERROR_MESSAGE);
		}
	}

	// =================== INNER CLASS: EmployeeFormPanel ===================

	private static class EmployeeFormPanel extends JPanel {
		private JTextField txtID, txtName, txtPhone, txtEmail, txtDOB;
		private JComboBox<String> cbxGender, cbxRole;
		private boolean isAddMode = true;
		private int selectedRowForEdit = -1;

		private ActionListener saveListener, cancelListener;
		private static final Color PRIMARY_BLUE = new Color(25, 118, 210);
		private static final Color BORDER_COLOR = new Color(224, 235, 250);
		private static final Color CARD_WHITE = Color.WHITE;
		private static final Color SUCCESS_GREEN = new Color(76, 175, 80);
		private static final Color DANGER_RED = new Color(244, 67, 54);

		public EmployeeFormPanel(ActionListener save, ActionListener cancel) {
			this.saveListener = save;
			this.cancelListener = cancel;
			initUI();
		}

		private void initUI() {
			setOpaque(false);
			setLayout(new BorderLayout());
			setBorder(new EmptyBorder(20, 25, 20, 25));

			JPanel cardPanel = new JPanel(new BorderLayout()) {
				@Override
				protected void paintComponent(Graphics g) {
					super.paintComponent(g);
					Graphics2D g2d = (Graphics2D) g;
					g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
					g2d.setColor(new Color(0, 0, 0, 8));
					g2d.fillRoundRect(2, 2, getWidth() - 4, getHeight() - 4, 15, 15);
					g2d.setColor(CARD_WHITE);
					g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 15, 15);
				}
			};

			JLabel header = new JLabel("THÔNG TIN NHÂN VIÊN");
			header.setFont(new Font("Segoe UI", Font.BOLD, 16));
			header.setForeground(PRIMARY_BLUE);
			header.setBorder(new EmptyBorder(0, 0, 15, 0));
			cardPanel.add(header, BorderLayout.NORTH);

			JPanel form = new JPanel(new GridBagLayout());
			form.setBackground(CARD_WHITE);
			GridBagConstraints gbc = new GridBagConstraints();
			gbc.fill = GridBagConstraints.HORIZONTAL;
			gbc.insets = new Insets(8, 5, 8, 15);

			// ==== Hàng 1 ====
			gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
			form.add(new JLabel("Mã NV:"), gbc);

			gbc.gridx = 1; gbc.weightx = 0.3;
			txtID = createTextField("Auto");
			form.add(txtID, gbc);

			gbc.gridx = 2; gbc.weightx = 0;
			form.add(new JLabel("Họ và Tên:"), gbc);

			gbc.gridx = 3; gbc.weightx = 0.4;
			txtName = createTextField("");
			form.add(txtName, gbc);

			gbc.gridx = 4; gbc.weightx = 0;
			form.add(new JLabel("Số ĐT:"), gbc);

			gbc.gridx = 5; gbc.weightx = 0.3;
			txtPhone = createTextField("");
			form.add(txtPhone, gbc);

			// ==== Hàng 2 ====
			gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
			form.add(new JLabel("Chức Vụ:"), gbc);

			gbc.gridx = 1; gbc.weightx = 0.3;
			cbxRole = new JComboBox<>(new String[]{"Phục vụ", "Thu ngân", "Đầu bếp", "Quản lý", "Bảo vệ"});
			form.add(cbxRole, gbc);

			gbc.gridx = 2; gbc.weightx = 0;
			form.add(new JLabel("Email:"), gbc);

			gbc.gridx = 3; gbc.weightx = 0.4;
			txtEmail = createTextField("");
			form.add(txtEmail, gbc);

			gbc.gridx = 4; gbc.weightx = 0;
			form.add(new JLabel("Giới Tính:"), gbc);

			gbc.gridx = 5; gbc.weightx = 0.3;
			cbxGender = new JComboBox<>(new String[]{"Nam", "Nữ", "Khác"});
			form.add(cbxGender, gbc);

			// ==== Hàng 3 ====
			gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0;
			form.add(new JLabel("Ngày Sinh:"), gbc);

			gbc.gridx = 1; gbc.weightx = 0.3;
			txtDOB = createTextField("01/01/1990 (dd/MM/yyyy)");
			form.add(txtDOB, gbc);


			// Hàng 3
			gbc.gridx = 0; gbc.gridy = 2;
			form.add(new JLabel("Ngày Sinh:"), gbc);
			gbc.gridx = 1; txtDOB = createTextField("01/01/1990 (dd/MM/yyyy)"); form.add(txtDOB, gbc);

			cardPanel.add(form, BorderLayout.CENTER);

			JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
			JButton btnSave = createModernButton("Lưu", SUCCESS_GREEN);
			JButton btnCancel = createModernButton("Hủy", DANGER_RED);

			btnSave.addActionListener(this::handleSave);
			btnCancel.addActionListener(this::handleCancel);
			btnPanel.add(btnSave); btnPanel.add(btnCancel);

			cardPanel.add(btnPanel, BorderLayout.SOUTH);
			add(cardPanel, BorderLayout.CENTER);
		}

		private JTextField createTextField(String ph) {
			JTextField f = new JTextField(ph);
			f.setBorder(BorderFactory.createCompoundBorder(
					BorderFactory.createLineBorder(BORDER_COLOR, 1, true), new EmptyBorder(8, 12, 8, 12)));
			return f;
		}

		private JButton createModernButton(String text, Color color) {
			JButton b = new JButton(text);
			b.setForeground(Color.WHITE);
			b.setFont(new Font("Segoe UI", Font.BOLD, 13));
			b.setBorderPainted(false);
			b.setFocusPainted(false);
			b.setCursor(new Cursor(Cursor.HAND_CURSOR));
			b.setBackground(color);
			return b;
		}

		// ===== Logic =====
		public void setAddMode(boolean add) {
			isAddMode = add;
			if (add) {
				txtID.setText("Auto");
				clearForm();
			}
		}

		public void setEditMode(int row, Object[] data) {
			isAddMode = false;
			selectedRowForEdit = row;
			txtID.setText(data[0].toString());
			txtName.setText(data[1].toString());
			cbxRole.setSelectedItem(data[2]);
			txtPhone.setText(data[3].toString());
			txtEmail.setText(data[4].toString());
			txtDOB.setText(data[5].toString());
			cbxGender.setSelectedItem(data[6]);
		}

		public Object[] getFormData() {
			return new Object[] { txtID.getText(), txtName.getText(), cbxRole.getSelectedItem(), txtPhone.getText(),
					txtEmail.getText(), txtDOB.getText(), cbxGender.getSelectedItem() };
		}

		public int getSelectedRowForEdit() {
			return selectedRowForEdit;
		}

		public void focusNameField() {
			txtName.requestFocusInWindow();
		}

		private void clearForm() {
			txtName.setText(""); txtPhone.setText(""); txtEmail.setText("");
			txtDOB.setText("01/01/1990 (dd/MM/yyyy)");
			cbxRole.setSelectedIndex(0); cbxGender.setSelectedIndex(0);
		}

		private void handleSave(ActionEvent e) {
			if (txtName.getText().trim().isEmpty() || txtPhone.getText().trim().isEmpty()
					|| txtEmail.getText().trim().isEmpty() || txtDOB.getText().trim().isEmpty()) {
				JOptionPane.showMessageDialog(this, "Vui lòng nhập đủ thông tin!", "Cảnh báo",
						JOptionPane.WARNING_MESSAGE);
				return;
			}
			if (saveListener != null)
				saveListener.actionPerformed(
						new ActionEvent(this, ActionEvent.ACTION_PERFORMED, isAddMode ? "add" : "update"));
		}

		private void handleCancel(ActionEvent e) {
			if (cancelListener != null)
				cancelListener.actionPerformed(e);
		}
	}
}
