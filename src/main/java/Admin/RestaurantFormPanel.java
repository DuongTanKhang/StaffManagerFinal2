package Admin;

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

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;

import com.example.swingapp.model.Street;
import com.example.swingapp.util.DBConnection;

public class RestaurantFormPanel extends JPanel {
	private static final long serialVersionUID = 1L;

	private JTextField txtID;
	private JTextField txtName;
	private JComboBox<Street> cmbStreet;
	private JButton btnSave;
	private JButton btnCancel;

	private boolean isAddMode = true;
	private int selectedRowForEdit = -1;

	private ActionListener saveCallback;
	private ActionListener cancelCallback;

	// Modern colors
	private static final Color BG_LIGHT = new Color(250, 251, 255);
	private static final Color CARD_WHITE = new Color(255, 255, 255);
	private static final Color PRIMARY_BLUE = new Color(25, 118, 210);
	private static final Color ACCENT_BLUE = new Color(33, 150, 243);
	private static final Color DANGER_RED = new Color(244, 67, 54);
	private static final Color BORDER_COLOR = new Color(224, 235, 250);
	private static final Color TEXT_PRIMARY = new Color(33, 33, 33);

	public RestaurantFormPanel(ActionListener saveCallback, ActionListener cancelCallback) {
		this.saveCallback = saveCallback;
		this.cancelCallback = cancelCallback;

		setLayout(new GridBagLayout());
		setOpaque(false);
		setBorder(new EmptyBorder(20, 25, 20, 25));

		var gbc = new GridBagConstraints();
		gbc.insets = new Insets(10, 10, 10, 10);
		gbc.fill = GridBagConstraints.HORIZONTAL;

		// ID
		gbc.gridx = 0;
		gbc.gridy = 0;
		add(createLabel("ID:"), gbc);

		gbc.gridx = 1;
		txtID = createTextField(200);
		add(txtID, gbc);

		// Name
		gbc.gridx = 0;
		gbc.gridy = 1;
		add(createLabel("Tên Nhà Hàng:"), gbc);

		gbc.gridx = 1;
		txtName = createTextField(200);
		add(txtName, gbc);

		// Street
		gbc.gridx = 0;
		gbc.gridy = 2;
		add(createLabel("Tên Đường:"), gbc);

		gbc.gridx = 1;
		cmbStreet = new JComboBox<>();
		cmbStreet.setBackground(CARD_WHITE);
		cmbStreet.setBorder(BorderFactory.createLineBorder(BORDER_COLOR, 1, true));
		cmbStreet.setPreferredSize(new Dimension(200, 35));
		add(cmbStreet, gbc);

		// Buttons panel
		gbc.gridx = 0;
		gbc.gridy = 3;
		gbc.gridwidth = 2;
		gbc.anchor = GridBagConstraints.EAST;

		var btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
		btnPanel.setBackground(BG_LIGHT);

		btnSave = createButton("Lưu", ACCENT_BLUE);
		btnSave.addActionListener(this::handleSave);

		btnCancel = createButton("Hủy", DANGER_RED);
		btnCancel.addActionListener(cancelCallback);

		btnPanel.add(btnSave);
		btnPanel.add(btnCancel);

		add(btnPanel, gbc);

		loadStreetItems();
	}

	private JLabel createLabel(String text) {
		var label = new JLabel(text);
		label.setFont(new Font("Segoe UI", Font.BOLD, 13));
		label.setForeground(TEXT_PRIMARY);
		return label;
	}

	private JTextField createTextField(int width) {
		var field = new JTextField();
		field.setFont(new Font("Segoe UI", Font.PLAIN, 13));
		field.setForeground(TEXT_PRIMARY);
		field.setBackground(CARD_WHITE);
		field.setBorder(BorderFactory.createCompoundBorder(
				BorderFactory.createLineBorder(BORDER_COLOR, 1, true),
				new EmptyBorder(5, 10, 5, 10)));
		field.setPreferredSize(new Dimension(width, 35));
		return field;
	}

	private JButton createButton(String text, Color bgColor) {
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
				var fm = g2d.getFontMetrics();
				var textX = (getWidth() - fm.stringWidth(getText())) / 2;
				var textY = (getHeight() + fm.getAscent() - fm.getDescent()) / 2;
				g2d.drawString(getText(), textX, textY);
			}
		};
		button.setFont(new Font("Segoe UI", Font.BOLD, 13));
		button.setForeground(Color.WHITE);
		button.setPreferredSize(new Dimension(90, 35));
		button.setBorderPainted(false);
		button.setFocusPainted(false);
		button.setContentAreaFilled(false);
		button.setCursor(new Cursor(Cursor.HAND_CURSOR));
		return button;
	}

	private void loadStreetItems() {
		cmbStreet.removeAllItems();
		try (var conn = DBConnection.getConnection();
				var stmt = conn.prepareStatement("SELECT id, street_name FROM tbl_Street ORDER BY street_name");
				var rs = stmt.executeQuery()) {

			while (rs.next()) {
				cmbStreet.addItem(new Street(rs.getInt("id"), rs.getString("street_name")));
			}

			if (cmbStreet.getItemCount() > 0) {
				cmbStreet.setSelectedIndex(0);
			}
		} catch (Exception ex) {
			ex.printStackTrace();
			JOptionPane.showMessageDialog(this, "Lỗi khi tải danh sách đường!", "Lỗi", JOptionPane.ERROR_MESSAGE);
		}
	}

	public void setAddMode(boolean addMode) {
		isAddMode = addMode;
		txtID.setEditable(addMode);
		txtID.setText("");
		txtName.setText("");
		if (cmbStreet.getItemCount() > 0) {
			cmbStreet.setSelectedIndex(0);
		}
		selectedRowForEdit = -1;
	}

	public void setEditMode(int row, Object[] data) {
		selectedRowForEdit = row;
		isAddMode = false;

		txtID.setText(data[0].toString());
		txtID.setEditable(false);
		txtName.setText(data[1].toString());

		var streetName = data[2].toString();
		for (var i = 0; i < cmbStreet.getItemCount(); i++) {
			if (cmbStreet.getItemAt(i).getStreetName().equals(streetName)) {
				cmbStreet.setSelectedIndex(i);
				break;
			}
		}
	}

	public Object[] getFormData() {
		var street = (Street) cmbStreet.getSelectedItem();
		return new Object[]{txtID.getText(), txtName.getText(), street != null ? street.getId() : null};
	}

	public int getSelectedRowForEdit() { return selectedRowForEdit; }

	public void focusNameField() { txtName.requestFocus(); }

	private void handleSave(ActionEvent e) {
		var name = txtName.getText().trim();
		if (name.isEmpty()) { JOptionPane.showMessageDialog(this, "Vui lòng nhập tên nhà hàng!"); return; }

		var street = (Street) cmbStreet.getSelectedItem();
		if (street == null) { JOptionPane.showMessageDialog(this, "Vui lòng chọn đường!"); return; }

		try (var conn = DBConnection.getConnection()) {
			if (isAddMode) {
				var pst = conn.prepareStatement("INSERT INTO tbl_Restaurant(name, street_id) VALUES(?, ?)");
				pst.setString(1, name);
				pst.setInt(2, street.getId());
				pst.executeUpdate();
			} else {
				var pst = conn.prepareStatement("UPDATE tbl_Restaurant SET name=?, street_id=? WHERE id=?");
				pst.setString(1, name);
				pst.setInt(2, street.getId());
				pst.setInt(3, Integer.parseInt(txtID.getText()));
				pst.executeUpdate();
			}

			JOptionPane.showMessageDialog(this, "Lưu thành công!");
			if (saveCallback != null) {
				saveCallback.actionPerformed(e);
			}

		} catch (Exception ex) {
			ex.printStackTrace();
			JOptionPane.showMessageDialog(this, "Lỗi khi lưu dữ liệu!", "Error", JOptionPane.ERROR_MESSAGE);
		}
	}
}
