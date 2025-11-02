package Admin;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.event.ActionListener;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;

public class Svae extends JPanel {
	private static final long serialVersionUID = 1L;
	private static final Color BORDER_COLOR = new Color(224, 235, 250);
	private static final Color PRIMARY_BLUE = new Color(25, 118, 210);
	private static final Color DANGER_RED = new Color(244, 67, 54);

	private JTextField txtEmployee, txtDate, txtShift, txtComeLate, txtEarlyLeave, txtOT, txtIn, txtOut;
	private JButton btnSave, btnCancel;
	private int editingRow = -1;

	public Svae(ActionListener onSave, ActionListener onCancel) {
		setOpaque(false);
		setLayout(new BorderLayout());
		setBorder(new EmptyBorder(10, 25, 10, 25));

		// ✅ Tạo panel chứa form để scroll
		var formContainer = new JPanel(new BorderLayout());
		formContainer.setOpaque(false);

		// ✅ Panel chứa nội dung form (vẫn là GridLayout như cũ)
		JPanel form = new JPanel(new GridLayout(8, 2, 12, 12)) {
			@Override
			protected void paintComponent(Graphics g) {
				super.paintComponent(g);
				var g2d = (Graphics2D) g;
				g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
				g2d.setColor(Color.WHITE);
				g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
			}
		};
		form.setOpaque(false);
		form.setBorder(BorderFactory.createCompoundBorder(
				BorderFactory.createLineBorder(BORDER_COLOR, 1, true),
				new EmptyBorder(20, 20, 20, 20)
				));

		// ✅ Các field gốc
		txtEmployee = field(false);
		txtDate = field(false);
		txtShift = field(false);
		txtComeLate = field(true);
		txtEarlyLeave = field(true);
		txtOT = field(true);
		txtIn = field(true);
		txtOut = field(true);

		form.add(label("Nhân Viên"));
		form.add(txtEmployee);
		form.add(label("Ngày Làm"));
		form.add(txtDate);
		form.add(label("Ca Làm"));
		form.add(txtShift);
		form.add(label("Đi Trễ (Có/Không)"));
		form.add(txtComeLate);
		form.add(label("Về Sớm (Có/Không)"));
		form.add(txtEarlyLeave);
		form.add(label("Giờ OT"));
		form.add(txtOT);
		form.add(label("Check In"));
		form.add(txtIn);
		form.add(label("Check Out"));
		form.add(txtOut);

		// ✅ Gói form trong scroll
		var scroll = new JScrollPane(form);
		scroll.setBorder(null);
		scroll.setOpaque(false);
		scroll.getViewport().setOpaque(false);
		scroll.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
		scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
		scroll.getVerticalScrollBar().setUnitIncrement(16);

		formContainer.add(scroll, BorderLayout.CENTER);

		// ✅ Panel nút bấm
		var actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
		actions.setOpaque(false);
		btnCancel = button("Hủy", DANGER_RED);
		btnSave = button("Lưu", PRIMARY_BLUE);

		btnSave.addActionListener(e -> {
			e.setSource(btnSave);
			btnSave.setActionCommand("update");
			onSave.actionPerformed(e);
		});
		btnCancel.addActionListener(onCancel);

		actions.add(btnCancel);
		actions.add(btnSave);

		add(formContainer, BorderLayout.CENTER);
		add(actions, BorderLayout.SOUTH);
	}

	private JLabel label(String t) {
		var l = new JLabel(t);
		l.setFont(new Font("Segoe UI", Font.BOLD, 13));
		l.setForeground(new Color(33, 33, 33));
		return l;
	}

	private JTextField field(boolean editable) {
		var f = new JTextField();
		f.setEditable(editable);
		f.setBorder(BorderFactory.createCompoundBorder(
				BorderFactory.createLineBorder(BORDER_COLOR, 1, true),
				new EmptyBorder(8, 12, 8, 12)
				));
		f.setFont(new Font("Segoe UI", Font.PLAIN, 13));
		f.setBackground(editable ? new Color(248, 250, 252) : new Color(240, 240, 240));
		return f;
	}

	private JButton button(String t, Color bg) {
		JButton b = new JButton(t) {
			@Override
			protected void paintComponent(Graphics g) {
				var g2d = (Graphics2D) g;
				g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
				g2d.setColor(getModel().isPressed() ? bg.darker() :
					getModel().isRollover() ? bg.brighter() : bg);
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

	public void setEditMode(int row, Object[] data) {
		editingRow = row;
		txtEmployee.setText(String.valueOf(data[1]));
		txtDate.setText(String.valueOf(data[2]));
		txtShift.setText(String.valueOf(data[3]));
		txtComeLate.setText(String.valueOf(data[4]));
		txtEarlyLeave.setText(String.valueOf(data[5]));
		txtOT.setText(String.valueOf(data[7]));
		txtIn.setText(String.valueOf(data[8]));
		txtOut.setText(String.valueOf(data[9]));
	}

	public Object[] getFormData() {
		return new Object[] {
				null,
				txtEmployee.getText().trim(),
				txtDate.getText().trim(),
				txtShift.getText().trim(),
				txtComeLate.getText().trim(),
				txtEarlyLeave.getText().trim(),
				"",
				txtOT.getText().trim(),
				txtIn.getText().trim(),
				txtOut.getText().trim()
		};
	}

	public int getEditingRow() {
		return editingRow;
	}

	public void focusFirst() {
		txtIn.requestFocusInWindow();
	}

	public void setEmployeeAndDate(String employee, String date) {
		txtEmployee.setText(employee != null ? employee : "");
		txtDate.setText(date != null ? date : "");
	}
}
