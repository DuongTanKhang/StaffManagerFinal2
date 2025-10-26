// RestaurantFormPanel.java (New separate file for form)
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

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;

public class RestaurantFormPanel extends JPanel {
	/**
	 *
	 */
	private static final long serialVersionUID = 1L;
	// Form fields
	private JTextField txtID;
	private JTextField txtName;
	private JTextField txtStreet;

	// Buttons
	private JButton btnSave;
	private JButton btnCancel;

	// Callbacks
	private ActionListener saveListener;
	private ActionListener cancelListener;
	private boolean isAddMode = true;
	private int selectedRowForEdit = -1;

	// Modern Color Palette
	private static final Color PRIMARY_BLUE = new Color(25, 118, 210);
	private static final Color CARD_WHITE = new Color(255, 255, 255);
	private static final Color TEXT_PRIMARY = new Color(33, 33, 33);
	private static final Color BORDER_COLOR = new Color(224, 235, 250);
	private static final Color SUCCESS_GREEN = new Color(76, 175, 80);
	private static final Color DANGER_RED = new Color(244, 67, 54);

	public RestaurantFormPanel(ActionListener saveCallback, ActionListener cancelCallback) {
		saveListener = saveCallback;
		cancelListener = cancelCallback;
		initComponents();
	}

	private void initComponents() {
		setOpaque(false);
		setLayout(new BorderLayout());
		setBorder(new EmptyBorder(20, 25, 20, 25));

		// Card background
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

		// Header
		var headerLabel = new JLabel("THÔNG TIN NHÀ HÀNG");
		headerLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
		headerLabel.setForeground(PRIMARY_BLUE);
		headerLabel.setBorder(new EmptyBorder(0, 0, 15, 0));
		cardPanel.add(headerLabel, BorderLayout.NORTH);

		// Form Panel
		var formPanel = new JPanel(new GridBagLayout());
		formPanel.setBackground(CARD_WHITE);
		var gbc = new GridBagConstraints();
		gbc.fill = GridBagConstraints.HORIZONTAL;
		gbc.insets = new Insets(8, 5, 8, 15);

		// Row 1: ID
		gbc.gridx = 0;
		gbc.gridy = 0;
		gbc.weightx = 0;
		formPanel.add(createFieldLabel("ID:"), gbc);

		gbc.gridx = 1;
		gbc.weightx = 0.3;
		txtID = createStyledTextField("Auto", 120);
		formPanel.add(txtID, gbc);

		// Row 2: Name
		gbc.gridx = 0;
		gbc.gridy = 1;
		gbc.weightx = 0;
		formPanel.add(createFieldLabel("Tên Nhà Hàng:"), gbc);

		gbc.gridx = 1;
		gbc.weightx = 0.6;
		txtName = createStyledTextField("", 300);
		formPanel.add(txtName, gbc);

		// Row 3: Street
		gbc.gridx = 0;
		gbc.gridy = 2;
		gbc.weightx = 0;
		formPanel.add(createFieldLabel("Tên Đường:"), gbc);

		gbc.gridx = 1;
		gbc.weightx = 0.6;
		txtStreet = createStyledTextField("", 300);
		formPanel.add(txtStreet, gbc);

		cardPanel.add(formPanel, BorderLayout.CENTER);

		// Buttons Panel
		var buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
		buttonPanel.setBackground(CARD_WHITE);

		btnSave = createModernButton("Lưu", SUCCESS_GREEN, 100, 38);
		btnSave.addActionListener(this::handleSave);
		buttonPanel.add(btnSave);

		btnCancel = createModernButton("Hủy", DANGER_RED, 100, 38);
		btnCancel.addActionListener(this::handleCancel);
		buttonPanel.add(btnCancel);

		cardPanel.add(buttonPanel, BorderLayout.SOUTH);
		add(cardPanel, BorderLayout.CENTER);
	}

	// Set mode và load data cho edit
	public void setAddMode(boolean addMode) {
		isAddMode = addMode;
		if (addMode) {
			txtID.setText("Auto");
			txtID.setEditable(false);
			clearForm();
		}
	}

	public void setEditMode(int rowIndex, Object[] data) {
		isAddMode = false;
		selectedRowForEdit = rowIndex;
		txtID.setText(data[0].toString());
		txtID.setEditable(false);
		txtName.setText(data[1].toString());
		txtStreet.setText(data[2].toString());
	}

	// Getter cho selectedRowForEdit
	public int getSelectedRowForEdit() {
		return selectedRowForEdit;
	}

	// Method focus txtName
	public void focusNameField() {
		if (txtName != null) {
			txtName.requestFocusInWindow();
		}
	}

	// Get data để parent dùng
	public Object[] getFormData() {
		return new Object[] { txtID.getText(), txtName.getText(), txtStreet.getText() };
	}

	// Get isAddMode
	public boolean isAddMode() {
		return isAddMode;
	}

	private void handleSave(ActionEvent e) {
		// Validate
		if (txtName.getText().trim().isEmpty() || txtStreet.getText().trim().isEmpty()) {
			JOptionPane.showMessageDialog(this, "Vui lòng nhập đầy đủ thông tin bắt buộc!", "Cảnh Báo",
					JOptionPane.WARNING_MESSAGE);
			return;
		}

		// Notify parent qua callback
		if (saveListener != null) {
			var saveEvent = new ActionEvent(this, ActionEvent.ACTION_PERFORMED, isAddMode ? "add" : "update");
			saveListener.actionPerformed(saveEvent);
		}
	}

	private void handleCancel(ActionEvent e) {
		if (cancelListener != null) {
			cancelListener.actionPerformed(e);
		}
	}

	// Helper methods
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

	private void clearForm() {
		txtName.setText("");
		txtStreet.setText("");
	}
}