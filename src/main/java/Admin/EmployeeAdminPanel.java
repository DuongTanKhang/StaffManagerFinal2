package Admin;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dialog;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;

import com.example.swingapp.util.DBConnection;

public class EmployeeAdminPanel extends JPanel {
	private static final long serialVersionUID = 1L;
	private DefaultTableModel model;
	private JTable tableEmployee;
	private JTextField txtSearch;
	private JButton btnAdd;
	private JPanel tableCard;
	private EmployeeFormPanel formPanel;
	private JScrollPane formScroll;

	private static final Color PRIMARY_BLUE = new Color(25, 118, 210);
	private static final Color ACCENT_BLUE = new Color(33, 150, 243);
	private static final Color BG_LIGHT = new Color(250, 251, 255);
	private static final Color CARD_WHITE = new Color(255, 255, 255);
	private static final Color TEXT_PRIMARY = new Color(33, 33, 33);
	private static final Color BORDER_COLOR = new Color(224, 235, 250);
	private static final Color DANGER_RED = new Color(244, 67, 54);
	private static final Color TEAL = new Color(0, 150, 136);

	public EmployeeAdminPanel() {
		setBackground(BG_LIGHT);
		setLayout(new BorderLayout(0, 20));

		var searchPanel = createSearchPanel();
		add(searchPanel, BorderLayout.NORTH);

		var contentPanel = new JPanel(new BorderLayout(0, 15));
		contentPanel.setBackground(BG_LIGHT);

		formPanel = new EmployeeFormPanel(this::handleFormSave, this::handleFormCancel);
		formScroll = new JScrollPane(formPanel);
		formScroll.setBorder(BorderFactory.createEmptyBorder());
		formScroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
		formScroll.getVerticalScrollBar().setUnitIncrement(16);
		formScroll.setPreferredSize(new Dimension(0, 520));

		tableCard = createTableCard();

		var cardContainer = new JPanel(new CardLayout());
		cardContainer.add(tableCard, "table");
		cardContainer.add(formScroll, "form");

		((CardLayout) cardContainer.getLayout()).show(cardContainer, "table");
		contentPanel.add(cardContainer, BorderLayout.CENTER);
		add(contentPanel, BorderLayout.CENTER);

		var actionPanel = createActionPanel();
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

		txtSearch = new JTextField("Tìm kiếm nhân viên...");
		txtSearch.setColumns(30);
		txtSearch.setFont(new Font("Segoe UI", Font.PLAIN, 13));
		txtSearch.setForeground(Color.GRAY);
		txtSearch.setBackground(new Color(248, 250, 252));
		txtSearch.setBorder(BorderFactory.createCompoundBorder(
				BorderFactory.createLineBorder(BORDER_COLOR, 1, true),
				new EmptyBorder(8, 12, 8, 12)));

		txtSearch.addFocusListener(new java.awt.event.FocusAdapter() {
			@Override
			public void focusGained(java.awt.event.FocusEvent e) {
				if (txtSearch.getText().equals("Tìm kiếm nhân viên...")) {
					txtSearch.setText("");
					txtSearch.setForeground(TEXT_PRIMARY);
				}
			}

			@Override
			public void focusLost(java.awt.event.FocusEvent e) {
				if (txtSearch.getText().isEmpty()) {
					txtSearch.setText("Tìm kiếm nhân viên...");
					txtSearch.setForeground(Color.GRAY);
				}
			}
		});

		var btnSearch = createButton("Tìm Kiếm", PRIMARY_BLUE, 120);
		btnAdd = createButton("+ Thêm Mới", ACCENT_BLUE, 130);

		btnSearch.addActionListener(e -> searchEmployee());
		btnAdd.addActionListener(e -> addEmployee());

		panel.add(txtSearch);
		panel.add(btnSearch);
		panel.add(Box.createHorizontalStrut(200));
		panel.add(btnAdd);
		return panel;
	}

	private JPanel createTableCard() {
		JPanel card = new JPanel() {
			@Override
			protected void paintComponent(Graphics g) {
				super.paintComponent(g);
				var g2 = (Graphics2D) g;
				g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
				g2.setColor(new Color(0, 0, 0, 8));
				g2.fillRoundRect(2, 2, getWidth() - 4, getHeight() - 4, 15, 15);
				g2.setColor(CARD_WHITE);
				g2.fillRoundRect(0, 0, getWidth(), getHeight(), 15, 15);
			}
		};
		card.setOpaque(false);
		card.setLayout(new BorderLayout());
		card.setBorder(new EmptyBorder(20, 25, 20, 25));

		var header = new JLabel("DANH SÁCH NHÂN VIÊN");
		header.setFont(new Font("Segoe UI", Font.BOLD, 18));
		header.setForeground(PRIMARY_BLUE);
		header.setBorder(new EmptyBorder(0, 0, 15, 0));

		String[] cols = {
				"Mã NV", "Họ tên", "Chức vụ", "Giới tính", "Ngày sinh",
				"SĐT", "Email", "Lương", "Ngày vào làm", "Trạng thái",
				"Nhà hàng", "Địa chỉ"
		};

		var data = loadEmployeeData("");
		model = new DefaultTableModel(data, cols) {
			@Override
			public boolean isCellEditable(int row, int column) { return false; }
		};

		tableEmployee = new JTable(model);
		styleTable(tableEmployee);
		setupColumnWidths(tableEmployee);

		tableEmployee.addMouseListener(new MouseAdapter() {
			@Override
			public void mouseClicked(MouseEvent e) {
				var row = tableEmployee.getSelectedRow();
				if (row != -1) {
					formPanel.setEditMode(row, getRowData(row));
					formScroll.setVisible(true);
					tableCard.setVisible(false);
					btnAdd.setVisible(false);
					formPanel.focusNameField();
				}
			}
		});

		var scroll = new JScrollPane(tableEmployee);
		scroll.setBorder(BorderFactory.createLineBorder(BORDER_COLOR));
		scroll.getViewport().setBackground(CARD_WHITE);
		scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_ALWAYS);
		tableEmployee.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

		card.add(header, BorderLayout.NORTH);
		card.add(scroll, BorderLayout.CENTER);
		return card;
	}

	private Object[][] loadEmployeeData(String keyword) {
		var list = new ArrayList<Object[]>();
		var sql = """
				    SELECT e.id, e.name, e.role, e.gender, e.dob,
				           e.phone, e.email, c.salary, c.start_date, c.status AS contract_status,
				           STRING_AGG(r.name, ', ') AS restaurants,
				           STRING_AGG(s.street_name, ', ') AS addresses
				    FROM dbo.tbl_Employee e
				    LEFT JOIN dbo.tbl_Contract c ON e.id = c.employee_id
				    LEFT JOIN dbo.tbl_Employee_Restaurant er ON e.id = er.employee_id
				    LEFT JOIN dbo.tbl_Restaurant r ON er.restaurant_id = r.id
				    LEFT JOIN dbo.tbl_Street s ON r.street_id = s.id
				    WHERE e.name LIKE ? OR e.email LIKE ? OR e.phone LIKE ?
				    GROUP BY e.id, e.name, e.role, e.gender, e.dob, e.phone, e.email,
				             c.salary, c.start_date, c.status
				    ORDER BY e.id
				""";

		try (var conn = DBConnection.getConnection();
				var stmt = conn.prepareStatement(sql)) {

			var kw = "%" + (keyword != null ? keyword : "") + "%";
			stmt.setString(1, kw);
			stmt.setString(2, kw);
			stmt.setString(3, kw);

			var rs = stmt.executeQuery();
			while (rs.next()) {
				list.add(new Object[]{
						"NV" + String.format("%03d", rs.getInt("id")),
						rs.getString("name"),
						rs.getString("role"),
						rs.getString("gender"),
						rs.getDate("dob"),
						rs.getString("phone"),
						rs.getString("email"),
						rs.getBigDecimal("salary"),
						rs.getDate("start_date"),
						rs.getString("contract_status"),
						rs.getString("restaurants"),
						rs.getString("addresses")
				});
			}
		} catch (Exception ex) {
			ex.printStackTrace();
			JOptionPane.showMessageDialog(this, "Lỗi load dữ liệu: " + ex.getMessage());
		}
		return list.toArray(new Object[0][]);
	}

	private void setupColumnWidths(JTable table) {
		int[] widths = {70, 140, 120, 80, 100, 120, 150, 100, 120, 100, 150, 150};
		var columnModel = table.getColumnModel();
		for (var i = 0; i < columnModel.getColumnCount(); i++) {
			columnModel.getColumn(i).setPreferredWidth(widths[i]);
		}
	}

	private JPanel createActionPanel() {
		var panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
		panel.setBackground(BG_LIGHT);

		var btnDelete = createButton("Xóa", DANGER_RED, 110);
		btnDelete.addActionListener(e -> deleteEmployee());
		var btnContract = createButton("Hợp Đồng", PRIMARY_BLUE, 130);
		var btnPDF = createButton("Xuất PDF", TEAL, 120);
		var btnSchedule = createButton("Lịch Làm", ACCENT_BLUE, 130);
		btnSchedule.addActionListener(e -> showWorkSchedule());
		btnPDF.addActionListener(e -> printPDF());

		panel.add(btnDelete);
		panel.add(btnContract);
		panel.add(btnSchedule);
		panel.add(btnPDF);
		return panel;
	}

	private JButton createButton(String text, Color color, int width) {
		JButton b = new JButton(text) {
			@Override
			protected void paintComponent(Graphics g) {
				var g2 = (Graphics2D) g;
				g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
				g2.setColor(getModel().isPressed() ? color.darker() :
					getModel().isRollover() ? color.brighter() : color);
				g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
				g2.setColor(Color.WHITE);
				var fm = g2.getFontMetrics();
				g2.drawString(getText(), (getWidth() - fm.stringWidth(getText())) / 2,
						(getHeight() + fm.getAscent() - fm.getDescent()) / 2);
			}
		};
		b.setFont(new Font("Segoe UI", Font.BOLD, 13));
		b.setForeground(Color.WHITE);
		b.setPreferredSize(new Dimension(width, 38));
		b.setBorderPainted(false);
		b.setFocusPainted(false);
		b.setContentAreaFilled(false);
		b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
		return b;
	}

	private void styleTable(JTable t) {
		var h = t.getTableHeader();
		h.setFont(new Font("Segoe UI", Font.BOLD, 13));
		h.setForeground(Color.WHITE);
		h.setPreferredSize(new Dimension(0, 45));
		h.setReorderingAllowed(false);

		TableCellRenderer headerRenderer = new DefaultTableCellRenderer() {
			@Override
			public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
					boolean hasFocus, int row, int column) {
				var lbl = (JLabel) super.getTableCellRendererComponent(
						table, value, isSelected, hasFocus, row, column);
				lbl.setHorizontalAlignment(SwingConstants.CENTER);
				lbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
				lbl.setForeground(Color.WHITE);
				lbl.setBackground(PRIMARY_BLUE);
				lbl.setOpaque(true);
				lbl.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, Color.WHITE));
				return lbl;
			}
		};
		h.setDefaultRenderer(headerRenderer);

		t.setFont(new Font("Segoe UI", Font.PLAIN, 13));
		t.setRowHeight(45);
		t.setSelectionBackground(new Color(232, 240, 254));
		t.setSelectionForeground(TEXT_PRIMARY);
		t.setGridColor(new Color(220, 220, 220));
		t.setShowVerticalLines(true);
		t.setShowHorizontalLines(true);
		t.setIntercellSpacing(new Dimension(1, 1));

		var centerRenderer = new DefaultTableCellRenderer();
		centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);
		for (var i = 0; i < t.getColumnCount(); i++) {
			t.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
		}
		t.getTableHeader().repaint();
	}

	// ======================= CRUD =======================
	private void addEmployee() {
		formScroll.setVisible(true);
		tableCard.setVisible(false);
		btnAdd.setVisible(false);
		formPanel.focusNameField();
	}

	private void handleFormSave(ActionEvent e) {
		var emp = formPanel.getEmployeeData();
		var restaurantId = formPanel.getSelectedRestaurantId();

		if (emp.getName().isEmpty() || emp.getPhone().isEmpty() ||
				emp.getEmail().isEmpty() || emp.getDob() == null) {
			JOptionPane.showMessageDialog(this, "Vui lòng nhập đầy đủ thông tin!");
			return;
		}

		try (var conn = DBConnection.getConnection()) {
			conn.setAutoCommit(false);
			var sqlDob = new java.sql.Date(emp.getDob().getTime());

			if (formPanel.isEditMode()) {
				var empId = formPanel.getEditingEmployeeId();

				var sqlEmp = "UPDATE tbl_Employee SET name=?, role=?, phone=?, email=?, dob=?, gender=? WHERE id=?";
				try (var pst = conn.prepareStatement(sqlEmp)) {
					pst.setString(1, emp.getName());
					pst.setString(2, emp.getRole());
					pst.setString(3, emp.getPhone());
					pst.setString(4, emp.getEmail());
					pst.setDate(5, sqlDob);
					pst.setString(6, emp.getGender());
					pst.setInt(7, empId);
					pst.executeUpdate();
				}

				try (var pst = conn.prepareStatement("DELETE FROM tbl_Employee_Restaurant WHERE employee_id=?")) {
					pst.setInt(1, empId);
					pst.executeUpdate();
				}
				try (var pst = conn.prepareStatement(
						"INSERT INTO tbl_Employee_Restaurant (employee_id, restaurant_id) VALUES (?,?)")) {
					pst.setInt(1, empId);
					pst.setInt(2, restaurantId);
					pst.executeUpdate();
				}
			} else {
				int empId;
				var sqlInsert = "INSERT INTO tbl_Employee (name, role, phone, email, dob, gender) VALUES (?,?,?,?,?,?)";
				try (var pst = conn.prepareStatement(sqlInsert, java.sql.Statement.RETURN_GENERATED_KEYS)) {
					pst.setString(1, emp.getName());
					pst.setString(2, emp.getRole());
					pst.setString(3, emp.getPhone());
					pst.setString(4, emp.getEmail());
					pst.setDate(5, sqlDob);
					pst.setString(6, emp.getGender());
					pst.executeUpdate();
					var rs = pst.getGeneratedKeys();
					rs.next();
					empId = rs.getInt(1);
				}

				try (var pst = conn.prepareStatement(
						"INSERT INTO tbl_Employee_Restaurant (employee_id, restaurant_id) VALUES (?,?)")) {
					pst.setInt(1, empId);
					pst.setInt(2, restaurantId);
					pst.executeUpdate();
				}
			}

			conn.commit();
			JOptionPane.showMessageDialog(this, "Lưu thành công!");
			reloadTable();
			handleFormCancel(null);

		} catch (Exception ex) {
			ex.printStackTrace();
			JOptionPane.showMessageDialog(this, "Lỗi lưu dữ liệu: " + ex.getMessage());
		}
	}

	private void handleFormCancel(ActionEvent e) {
		formScroll.setVisible(false);
		tableCard.setVisible(true);
		btnAdd.setVisible(true);
	}

	private Object[] getRowData(int row) {
		var d = new Object[model.getColumnCount()];
		for (var i = 0; i < d.length; i++) {
			d[i] = model.getValueAt(row, i);
		}
		return d;
	}

	private void searchEmployee() {
		var data = loadEmployeeData(txtSearch.getText().trim());
		model.setRowCount(0);
		for (Object[] row : data) {
			model.addRow(row);
		}
	}

	private void deleteEmployee() {
		var row = tableEmployee.getSelectedRow();
		if (row == -1) {
			JOptionPane.showMessageDialog(this, "Chọn nhân viên cần xóa!");
			return;
		}
		if (JOptionPane.showConfirmDialog(this, "Xóa nhân viên này?", "Xác nhận",
				JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
			var idStr = (String) model.getValueAt(row, 0);
			var id = Integer.parseInt(idStr.replace("NV", ""));
			try (var conn = DBConnection.getConnection();
					var pst = conn.prepareStatement("DELETE FROM tbl_Employee WHERE id=?")) {
				pst.setInt(1, id);
				pst.executeUpdate();
				JOptionPane.showMessageDialog(this, "Xóa nhân viên thành công!");
				reloadTable();
			} catch (Exception ex) {
				ex.printStackTrace();
				JOptionPane.showMessageDialog(this, "Lỗi khi xóa: " + ex.getMessage());
			}
		}
	}

	private void reloadTable() {
		var data = loadEmployeeData("");
		model.setRowCount(0);
		for (Object[] row : data) {
			model.addRow(row);
		}
	}

	private void printPDF() {
		JOptionPane.showMessageDialog(this, "Tính năng xuất PDF đang được phát triển!");
	}
	private void showWorkSchedule() {
		var row = tableEmployee.getSelectedRow();
		if (row == -1) {
			JOptionPane.showMessageDialog(this, "Vui lòng chọn nhân viên để xem lịch làm!");
			return;
		}

		var empCode = model.getValueAt(row, 0).toString();
		var empId = Integer.parseInt(empCode.replaceAll("\\D", ""));
		var empName = model.getValueAt(row, 1).toString();

		var dialog = new JDialog(SwingUtilities.getWindowAncestor(this),
				"Lịch Làm Việc Trong Tuần - " + empName,
				Dialog.ModalityType.APPLICATION_MODAL);
		dialog.setSize(760, 420);
		dialog.setLocationRelativeTo(this);
		dialog.setLayout(new BorderLayout());

		var panel = new EmployeeWorkSchedulePanel(empId);
		dialog.add(panel, BorderLayout.CENTER);

		dialog.setVisible(true);
	}


}

