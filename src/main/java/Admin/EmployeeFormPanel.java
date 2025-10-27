package Admin;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;

import com.example.swingapp.model.Employee;
import com.example.swingapp.util.DBConnection;

public class EmployeeFormPanel extends JPanel {
	private static final long serialVersionUID = 1L;

	private Map<String, JComponent> fields = new LinkedHashMap<>();
	private Map<Integer, String> restaurantMap = new LinkedHashMap<>();
	private JButton btnSave, btnCancel;
	private ActionListener saveListener, cancelListener;
	private boolean isAddMode = true;
	private int selectedRowForEdit = -1;
	private int editingEmployeeId = -1;

	private static final Color PRIMARY_BLUE = new Color(25, 118, 210);
	private static final Color CARD_WHITE = new Color(255, 255, 255);
	private static final Color BORDER_COLOR = new Color(224, 235, 250);
	private static final Color TEXT_PRIMARY = new Color(33, 33, 33);
	private static final Color SUCCESS_GREEN = new Color(76, 175, 80);
	private static final Color DANGER_RED = new Color(244, 67, 54);

	public EmployeeFormPanel(ActionListener save, ActionListener cancel) {
		saveListener = save;
		cancelListener = cancel;
		initUI();
	}

	private void initUI() {
		setOpaque(false);
		setLayout(new BorderLayout());
		setBorder(new EmptyBorder(20, 25, 20, 25));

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
		card.setLayout(new BorderLayout());
		card.setOpaque(false);

		var title = new JLabel("THÔNG TIN NHÂN VIÊN");
		title.setFont(new Font("Segoe UI", Font.BOLD, 16));
		title.setForeground(PRIMARY_BLUE);
		title.setBorder(new EmptyBorder(0, 0, 15, 0));
		card.add(title, BorderLayout.NORTH);

		var form = new JPanel(new GridBagLayout());
		form.setBackground(CARD_WHITE);
		var gbc = new GridBagConstraints();
		gbc.fill = GridBagConstraints.HORIZONTAL;
		gbc.insets = new Insets(8, 5, 8, 10);

		String[] fieldNames = {
				"Mã NV", "Họ Tên", "Ngày sinh", "Giới tính",
				"Chức vụ", "Email", "Điện thoại", "Lương",
				"Ngày vào làm", "Loại hợp đồng", "Nhà hàng"
		};

		for (var i = 0; i < fieldNames.length; i++) {
			gbc.gridx = 0;
			gbc.gridy = i;
			form.add(label(fieldNames[i]), gbc);

			gbc.gridx = 1;
			JComponent comp;

			switch (fieldNames[i]) {
			case "Giới tính":
				comp = combo(new String[]{"Nam", "Nữ", "Khác"});
				break;
			case "Chức vụ":
				comp = combo(new String[]{"Phục vụ", "Thu ngân", "Đầu bếp", "Quản lý", "Bảo vệ"});
				break;
			case "Loại hợp đồng":
				comp = combo(new String[]{"Full-time", "Part-time"});
				break;
			case "Nhà hàng":
				var cb = new JComboBox<String>();
				loadRestaurants(cb);
				comp = cb;
				break;
			default:
				comp = field("", 180);
				if (fieldNames[i].equals("Mã NV")) {
					comp.setEnabled(false);
				}
				break;
			}
			form.add(comp, gbc);
			fields.put(fieldNames[i], comp);
		}

		// ✅ Thêm scroll để form dài có thể cuộn được
		var scroll = new JScrollPane(form);
		scroll.setBorder(BorderFactory.createEmptyBorder());
		scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
		scroll.getVerticalScrollBar().setUnitIncrement(16);
		scroll.getVerticalScrollBar().setPreferredSize(new Dimension(10, 0));

		card.add(scroll, BorderLayout.CENTER);

		var btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
		btnPanel.setBackground(CARD_WHITE);
		btnSave = button("Lưu", SUCCESS_GREEN, this::handleSave);
		btnCancel = button("Hủy", DANGER_RED, this::handleCancel);
		btnPanel.add(btnCancel);
		btnPanel.add(btnSave);
		card.add(btnPanel, BorderLayout.SOUTH);

		add(card, BorderLayout.CENTER);
	}

	private JLabel label(String t) {
		var l = new JLabel(t);
		l.setFont(new Font("Segoe UI", Font.BOLD, 13));
		l.setForeground(TEXT_PRIMARY);
		return l;
	}

	private JTextField field(String ph, int w) {
		var f = new JTextField(ph);
		f.setFont(new Font("Segoe UI", Font.PLAIN, 13));
		f.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(BORDER_COLOR, 1, true),
				new EmptyBorder(8, 12, 8, 12)));
		f.setPreferredSize(new Dimension(w, 36));
		return f;
	}

	public boolean isEditMode() {
		return !isAddMode;
	}

	public int getEditingEmployeeId() {
		return editingEmployeeId;
	}

	private JComboBox<String> combo(String[] items) {
		var c = new JComboBox<>(items);
		c.setFont(new Font("Segoe UI", Font.PLAIN, 13));
		c.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(BORDER_COLOR, 1, true),
				new EmptyBorder(5, 8, 5, 8)));
		c.setBackground(CARD_WHITE);
		c.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
		return c;
	}

	private JButton button(String text, Color color, ActionListener act) {
		JButton b = new JButton(text) {
			@Override
			protected void paintComponent(Graphics g) {
				var g2 = (Graphics2D) g;
				g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
				g2.setColor(getModel().isPressed() ? color.darker()
						: getModel().isRollover() ? color.brighter() : color);
				g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
				g2.setColor(Color.WHITE);
				var fm = g2.getFontMetrics();
				g2.drawString(getText(), (getWidth() - fm.stringWidth(getText())) / 2,
						(getHeight() + fm.getAscent() - fm.getDescent()) / 2);
			}
		};
		b.setFont(new Font("Segoe UI", Font.BOLD, 13));
		b.setPreferredSize(new Dimension(100, 38));
		b.addActionListener(act);
		b.setContentAreaFilled(false);
		b.setFocusPainted(false);
		return b;
	}

	public void setAddMode(boolean add) {
		isAddMode = add;
		selectedRowForEdit = -1;
		editingEmployeeId = -1;
		clear();
		((JTextField) fields.get("Mã NV")).setText("Auto");
	}

	public void focusNameField() {
		fields.get("Họ Tên").requestFocus();
	}

	public Employee getEmployeeData() {
		var emp = new Employee();
		emp.setName(((JTextField) fields.get("Họ Tên")).getText());
		try {
			var utilDate = new SimpleDateFormat("dd/MM/yyyy")
					.parse(((JTextField) fields.get("Ngày sinh")).getText());
			emp.setDob(new java.sql.Date(utilDate.getTime())); // ← chuyển sang sql.Date
		} catch (Exception ex) {
			emp.setDob(new java.sql.Date(System.currentTimeMillis()));
		}
		emp.setRole((String) ((JComboBox<?>) fields.get("Chức vụ")).getSelectedItem());
		emp.setEmail(((JTextField) fields.get("Email")).getText());
		emp.setGender((String) ((JComboBox<?>) fields.get("Giới tính")).getSelectedItem());
		emp.setPhone(((JTextField) fields.get("Điện thoại")).getText());
		return emp;
	}

	public int getSelectedRestaurantId() {
		var cb = (JComboBox<String>) fields.get("Nhà hàng");
		var selectedName = (String) cb.getSelectedItem();
		var restaurantId = 0;
		try (var conn = DBConnection.getConnection();
				var pst = conn.prepareStatement("SELECT id FROM tbl_Restaurant WHERE name=?")) {
			pst.setString(1, selectedName);
			var rs = pst.executeQuery();
			if (rs.next()) {
				restaurantId = rs.getInt("id");
			}
		} catch (Exception ex) {
			ex.printStackTrace();
		}
		return restaurantId;
	}

	public void setEditMode(int row, Object[] rowData) {
		try {
			// ID đang chỉnh sửa
			editingEmployeeId = Integer.parseInt(rowData[0].toString().replaceAll("[^0-9]", ""));
			((JTextField) fields.get("Mã NV")).setText(rowData[0].toString());
		} catch (Exception e) {
			editingEmployeeId = -1;
		}

		// Họ tên
		((JTextField) fields.get("Họ Tên")).setText(rowData[1] != null ? rowData[1].toString() : "");

		// Chức vụ
		var roleCb = (JComboBox<String>) fields.get("Chức vụ");
		var role = rowData[2] != null ? rowData[2].toString().trim() : "";
		if (existsInCombo(roleCb, role)) {
			roleCb.setSelectedItem(role);
		} else if (roleCb.getItemCount() > 0) {
			roleCb.setSelectedIndex(0);
		}

		// Giới tính
		var genderCb = (JComboBox<String>) fields.get("Giới tính");
		var gender = rowData[3] != null ? rowData[3].toString().trim() : "";
		if (existsInCombo(genderCb, gender)) {
			genderCb.setSelectedItem(gender);
		} else if (genderCb.getItemCount() > 0) {
			genderCb.setSelectedIndex(0);
		}

		// Ngày sinh
		try {
			Date dob = null;
			if (rowData[4] instanceof java.sql.Date) {
				dob = (java.sql.Date) rowData[4];
			} else if (rowData[4] instanceof String && !rowData[4].toString().isBlank()) {
				dob = new SimpleDateFormat("yyyy-MM-dd").parse((String) rowData[4]);
			}
			((JTextField) fields.get("Ngày sinh"))
			.setText(dob != null ? new SimpleDateFormat("dd/MM/yyyy").format(dob) : "");
		} catch (Exception ex) {
			((JTextField) fields.get("Ngày sinh")).setText("");
		}

		// Điện thoại
		((JTextField) fields.get("Điện thoại")).setText(rowData[5] != null ? rowData[5].toString() : "");

		// Email
		((JTextField) fields.get("Email")).setText(rowData[6] != null ? rowData[6].toString() : "");

		// Lương
		((JTextField) fields.get("Lương"))
		.setText(rowData[7] != null ? rowData[7].toString() : "");

		// Ngày vào làm
		try {
			Date startDate = null;
			if (rowData[8] instanceof java.sql.Date) {
				startDate = (java.sql.Date) rowData[8];
			} else if (rowData[8] instanceof String && !rowData[8].toString().isBlank()) {
				startDate = new SimpleDateFormat("yyyy-MM-dd").parse((String) rowData[8]);
			}
			((JTextField) fields.get("Ngày vào làm"))
			.setText(startDate != null ? new SimpleDateFormat("dd/MM/yyyy").format(startDate) : "");
		} catch (Exception ex) {
			((JTextField) fields.get("Ngày vào làm")).setText("");
		}

		// Loại hợp đồng
		var contractCb = (JComboBox<String>) fields.get("Loại hợp đồng");
		var contract = rowData[9] != null ? rowData[9].toString().trim() : "";
		if (existsInCombo(contractCb, contract)) {
			contractCb.setSelectedItem(contract);
		} else if (contractCb.getItemCount() > 0) {
			contractCb.setSelectedIndex(0);
		}

		// Nhà hàng
		var restCb = (JComboBox<String>) fields.get("Nhà hàng");
		var restaurant = rowData[10] != null ? rowData[10].toString().trim() : "";
		if (existsInCombo(restCb, restaurant)) {
			restCb.setSelectedItem(restaurant);
		} else if (restCb.getItemCount() > 0) {
			restCb.setSelectedIndex(0);
		}

		// Chế độ edit
		isAddMode = false;
		selectedRowForEdit = row;
	}




	private boolean existsInCombo(JComboBox<?> cb, String value) {
		if (value == null || value.isEmpty()) {
			return false;
		}
		for (var i = 0; i < cb.getItemCount(); i++) {
			if (cb.getItemAt(i).toString().equals(value)) {
				return true;
			}
		}
		return false;
	}

	private void handleSave(ActionEvent e) {
		var emp = getEmployeeData();
		var restaurantId = getSelectedRestaurantId();

		if (emp.getName().isEmpty() || emp.getPhone().isEmpty() ||
				emp.getEmail().isEmpty() || emp.getDob() == null) {
			JOptionPane.showMessageDialog(this, "Vui lòng nhập đầy đủ thông tin!", "Cảnh báo",
					JOptionPane.WARNING_MESSAGE);
			return;
		}

		if (saveListener != null) {
			saveListener.actionPerformed(
					new ActionEvent(new Object[]{emp, restaurantId},
							ActionEvent.ACTION_PERFORMED,
							isAddMode ? "add" : "update"));
		}
	}

	private void handleCancel(ActionEvent e) {
		if (cancelListener != null) {
			cancelListener.actionPerformed(e);
		}
	}

	private void loadRestaurants(JComboBox<String> cb) {
		restaurantMap.clear();
		try (var conn = DBConnection.getConnection();
				var stmt = conn.prepareStatement("SELECT id, name FROM tbl_Restaurant ORDER BY name");
				var rs = stmt.executeQuery()) {
			while (rs.next()) {
				var id = rs.getInt("id");
				var name = rs.getString("name");
				cb.addItem(name);
				restaurantMap.put(id, name);
			}
		} catch (Exception ex) {
			ex.printStackTrace();
		}
	}

	private void clear() {
		for (JComponent comp : fields.values()) {
			if (comp instanceof JTextField) {
				((JTextField) comp).setText("");
			} else if (comp instanceof JComboBox) {
				((JComboBox<?>) comp).setSelectedIndex(0);
			}
		}
		((JTextField) fields.get("Ngày sinh")).setText("01/01/1990");
	}


}
