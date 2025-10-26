package Admin;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.ActionListener;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;

public class ContractFormPanel extends JPanel {
	/**
	 *
	 */
	private static final long serialVersionUID = 1L;
	private static final Color BORDER_COLOR = new Color(224, 235, 250);
	private static final Color PRIMARY_BLUE = new Color(25, 118, 210);
	private static final Color DANGER_RED = new Color(244, 67, 54);

	private JTextField txtEmployee, txtPosition, txtStart, txtEnd, txtSalary;
	private JComboBox<String> cbStatus;
	private JButton btnSave, btnCancel;
	private boolean addMode = true;
	private int editingRow = -1;

	public ContractFormPanel(ActionListener onSave, ActionListener onCancel) {
		setOpaque(false);
		setLayout(new BorderLayout());
		setBorder(new EmptyBorder(10, 25, 10, 25));

		var card = new JPanel(new GridBagLayout());
		card.setOpaque(false);
		card.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(BORDER_COLOR, 1, true),
				new EmptyBorder(20, 20, 15, 20)));

		txtEmployee = createField();
		txtPosition = createField();
		txtStart = createField();
		txtEnd = createField();
		txtSalary = createField();
		cbStatus = new JComboBox<>(new String[] { "Active", "Expired", "Pending" });

		var gc = new GridBagConstraints();
		gc.insets = new Insets(8, 8, 8, 8);
		gc.anchor = GridBagConstraints.WEST;
		gc.fill = GridBagConstraints.HORIZONTAL;
		gc.weightx = 1;

		addField(card, gc, 0, "Tên Nhân Viên", txtEmployee);
		addField(card, gc, 1, "Vị Trí", txtPosition);
		addField(card, gc, 2, "Ngày Bắt Đầu (yyyy-MM-dd)", txtStart);
		addField(card, gc, 3, "Ngày Kết Thúc (yyyy-MM-dd)", txtEnd);
		addField(card, gc, 4, "Lương Cơ Bản", txtSalary);
		addField(card, gc, 5, "Trạng Thái Hợp Đồng", cbStatus);

		var actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
		actions.setOpaque(false);
		btnCancel = createButton("Hủy", DANGER_RED);
		btnSave = createButton("Lưu", PRIMARY_BLUE);

		btnSave.addActionListener(e -> {
			e.setSource(btnSave);
			btnSave.setActionCommand(addMode ? "add" : "update");
			onSave.actionPerformed(e);
		});
		btnCancel.addActionListener(onCancel);

		actions.add(btnCancel);
		actions.add(btnSave);

		add(card, BorderLayout.CENTER);
		add(actions, BorderLayout.SOUTH);
	}

	private void addField(JPanel p, GridBagConstraints gc, int row, String title, JComponent field) {
		gc.gridx = 0;
		gc.gridy = row;
		gc.weightx = 0.3;
		var lb = new JLabel(title);
		lb.setFont(new Font("Segoe UI", Font.BOLD, 13));
		p.add(lb, gc);

		gc.gridx = 1;
		gc.gridy = row;
		gc.weightx = 0.7;
		p.add(field, gc);
	}

	private JTextField createField() {
		var f = new JTextField();
		f.setFont(new Font("Segoe UI", Font.PLAIN, 13));
		f.setBackground(new Color(248, 250, 252));
		f.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(BORDER_COLOR, 1, true),
				new EmptyBorder(8, 12, 8, 12)));
		return f;
	}

	private JButton createButton(String t, Color bg) {
		JButton b = new JButton(t) {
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
		b.setContentAreaFilled(false);
		b.setFocusPainted(false);
		b.setBorderPainted(false);
		b.setPreferredSize(new Dimension(100, 36));
		return b;
	}

	public void setAddMode(boolean add) {
		addMode = add;
		editingRow = -1;
		txtEmployee.setText("");
		txtPosition.setText("");
		txtStart.setText("");
		txtEnd.setText("");
		txtSalary.setText("");
		cbStatus.setSelectedIndex(0);
	}

	public void setEditMode(int row, Object[] data) {
		addMode = false;
		editingRow = row;
		txtEmployee.setText(String.valueOf(data[1]));
		txtPosition.setText(String.valueOf(data[2]));
		txtStart.setText(String.valueOf(data[3]));
		txtEnd.setText(String.valueOf(data[4]));
		txtSalary.setText(String.valueOf(data[5]));
		cbStatus.setSelectedItem(String.valueOf(data[6]));
	}

	public Object[] getFormData() {
		return new Object[] { null, txtEmployee.getText().trim(), txtPosition.getText().trim(),
				txtStart.getText().trim(), txtEnd.getText().trim(), txtSalary.getText().trim(),
				cbStatus.getSelectedItem().toString() };
	}

	public int getEditingRow() {
		return editingRow;
	}

	public void focusFirst() {
		txtEmployee.requestFocusInWindow();
	}
}
