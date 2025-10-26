package Admin;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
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
import javax.swing.table.JTableHeader;

@SuppressWarnings("serial")
public class PayrollAdminPanel extends JPanel {
	private DefaultTableModel model;
	private JTable table;
	private JTextField txtSearch;
	private JButton btnAdd;
	private PayrollFormPanel formPanel;

	private static final Color PRIMARY_BLUE = new Color(25, 118, 210);
	private static final Color ACCENT_BLUE = new Color(33, 150, 243);
	private static final Color BG_LIGHT = new Color(250, 251, 255);
	private static final Color CARD_WHITE = new Color(255, 255, 255);
	private static final Color TEXT_PRIMARY = new Color(33, 33, 33);
	private static final Color BORDER_COLOR = new Color(224, 235, 250);
	private static final Color DANGER_RED = new Color(244, 67, 54);
	private static final Color TEAL = new Color(0, 150, 136);

	public PayrollAdminPanel() {
		setBackground(BG_LIGHT);
		setLayout(new BorderLayout(0, 20));

		add(createSearchPanel(), BorderLayout.NORTH);

		JPanel content = new JPanel(new BorderLayout(0, 15));
		content.setBackground(BG_LIGHT);

		formPanel = new PayrollFormPanel(this::onSave, this::onCancel);
		formPanel.setVisible(false);
		content.add(formPanel, BorderLayout.NORTH);

		content.add(createTableCard(), BorderLayout.CENTER);
		add(content, BorderLayout.CENTER);

		JPanel actions = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
		actions.setBackground(BG_LIGHT);
		JButton btnDelete = createButton("Xóa", DANGER_RED, 110, 36);
		btnDelete.addActionListener(e -> deleteRow());
		JButton btnPDF = createButton("Xuất PDF", TEAL, 110, 36);
		btnPDF.addActionListener(e -> printPDF());
		actions.add(btnDelete);
		actions.add(btnPDF);
		add(actions, BorderLayout.SOUTH);
	}

	private JPanel createSearchPanel() {
		JPanel p = new JPanel() {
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
		p.setOpaque(false);
		p.setLayout(new FlowLayout(FlowLayout.LEFT, 15, 15));
		p.setPreferredSize(new Dimension(0, 70));

		txtSearch = styledField("Tìm kiếm theo tên nhân viên...", 400);
		p.add(txtSearch);

		JButton btnSearch = createButton("Tìm Kiếm", PRIMARY_BLUE, 110, 36);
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
		card.setOpaque(false);
		card.setLayout(new BorderLayout());
		card.setBorder(new EmptyBorder(20, 25, 20, 25));

		JLabel header = new JLabel("BẢNG LƯƠNG NHÂN VIÊN");
		header.setFont(new Font("Segoe UI", Font.BOLD, 16));
		header.setForeground(PRIMARY_BLUE);
		header.setBorder(new EmptyBorder(0, 0, 12, 0));

		String[] cols = { "ID", "Nhân Viên", "Lương Cơ Bản", "Số Ngày Làm", "Giờ OT", "Hệ Số OT", "Tổng Lương" };
		Object[][] data = { { 1, "Nguyễn Văn A", 20000000, 26, 10, 1.5, 21538461 },
				{ 2, "Trần Thị B", 15000000, 24, 8, 1.5, 16615384 } };
		model = new DefaultTableModel(data, cols) {
			public boolean isCellEditable(int r, int c) {
				return false;
			}
		};
		table = new JTable(model);
		styleTable(table);

		table.addMouseListener(new java.awt.event.MouseAdapter() {
			public void mouseClicked(java.awt.event.MouseEvent e) {
				int r = table.getSelectedRow();
				if (r != -1) {
					formPanel.setEditMode(r, getRow(r));
					formPanel.setVisible(true);
					btnAdd.setVisible(false);
					formPanel.focusFirst();
				}
			}
		});

		JScrollPane sp = new JScrollPane(table);
		sp.setBorder(BorderFactory.createLineBorder(BORDER_COLOR, 1));
		sp.getViewport().setBackground(CARD_WHITE);

		card.add(header, BorderLayout.NORTH);
		card.add(sp, BorderLayout.CENTER);
		return card;
	}

	private JTextField styledField(String placeholder, int w) {
		JTextField f = new JTextField(placeholder) {
			protected void paintComponent(Graphics g) {
				Graphics2D g2d = (Graphics2D) g;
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
			protected void paintComponent(Graphics g) {
				Graphics2D g2d = (Graphics2D) g;
				g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
				if (getModel().isPressed())
					g2d.setColor(bg.darker());
				else if (getModel().isRollover())
					g2d.setColor(bg.brighter());
				else
					g2d.setColor(bg);
				g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
				g2d.setColor(Color.WHITE);
				FontMetrics fm = g2d.getFontMetrics(getFont());
				int x = (getWidth() - fm.stringWidth(getText())) / 2;
				int y = (getHeight() + fm.getAscent() - fm.getDescent()) / 2;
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
		JTableHeader h = t.getTableHeader();
		h.setFont(new Font("Segoe UI", Font.BOLD, 13));
		h.setBackground(PRIMARY_BLUE);
		h.setForeground(Color.WHITE);
		h.setPreferredSize(new Dimension(0, 40));
		DefaultTableCellRenderer hr = new DefaultTableCellRenderer() {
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
		for (int i = 0; i < t.getColumnCount(); i++)
			t.getColumnModel().getColumn(i).setHeaderRenderer(hr);

		t.setFont(new Font("Segoe UI", Font.PLAIN, 13));
		t.setRowHeight(35);
		t.setGridColor(BORDER_COLOR);
		t.setSelectionBackground(new Color(227, 242, 253));
		t.setSelectionForeground(TEXT_PRIMARY);
		t.setIntercellSpacing(new Dimension(1, 1));
	}

	private Object[] getRow(int r) {
		Object[] d = new Object[model.getColumnCount()];
		for (int i = 0; i < d.length; i++)
			d[i] = model.getValueAt(r, i);
		return d;
	}

	private void search() {
		String q = txtSearch.getText().trim();
		if (q.isEmpty()) {
			JOptionPane.showMessageDialog(this, "Vui lòng nhập từ khóa tìm kiếm!", "Thông Báo",
					JOptionPane.WARNING_MESSAGE);
		} else {
			JOptionPane.showMessageDialog(this, "Đang tìm kiếm: " + q + " (Demo)", "Tìm Kiếm",
					JOptionPane.INFORMATION_MESSAGE);
		}
	}

	private void addNew() {
		formPanel.setAddMode(true);
		formPanel.setVisible(true);
		btnAdd.setVisible(false);
		formPanel.focusFirst();
	}

	private void deleteRow() {
		int r = table.getSelectedRow();
		if (r != -1) {
			int cf = JOptionPane.showConfirmDialog(this, "Xóa bản ghi lương này?", "Xác nhận",
					JOptionPane.YES_NO_OPTION);
			if (cf == JOptionPane.YES_OPTION) {
				model.removeRow(r);
				formPanel.setVisible(false);
				btnAdd.setVisible(true);
				JOptionPane.showMessageDialog(this, "Đã xóa thành công!", "Thông Báo", JOptionPane.INFORMATION_MESSAGE);
			}
		} else {
			JOptionPane.showMessageDialog(this, "Chọn dòng cần xóa!", "Cảnh Báo", JOptionPane.WARNING_MESSAGE);
		}
	}

	private void printPDF() {
		try {
			MessageFormat h = new MessageFormat("BẢNG LƯƠNG NHÂN VIÊN");
			MessageFormat f = new MessageFormat("Trang {0}");
			table.print(JTable.PrintMode.FIT_WIDTH, h, f);
			JOptionPane.showMessageDialog(this, "Xuất PDF thành công!", "Thành Công", JOptionPane.INFORMATION_MESSAGE);
		} catch (Exception ex) {
			JOptionPane.showMessageDialog(this, "Lỗi xuất PDF: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
		}
	}

	private void onSave(ActionEvent e) {
		String cmd = e.getActionCommand();
		Object[] data = formPanel.getFormData();
		if ("add".equals(cmd)) {
			int newId = model.getRowCount() + 1;
			data[0] = newId;
			model.addRow(data);
			JOptionPane.showMessageDialog(this, "Thêm bảng lương thành công!", "Thành Công",
					JOptionPane.INFORMATION_MESSAGE);
		} else {
			int r = formPanel.getEditingRow();
			if (r != -1) {
				for (int i = 1; i < model.getColumnCount(); i++)
					model.setValueAt(data[i], r, i);
				JOptionPane.showMessageDialog(this, "Cập nhật thành công!", "Thành Công",
						JOptionPane.INFORMATION_MESSAGE);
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
