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
import java.text.MessageFormat;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

public class AttendanceAdminPanel extends JPanel {
	/**
	 *
	 */
	private static final long serialVersionUID = 1L;
	private JTable table;
	private DefaultTableModel model;
	private JTextField txtSearch;
	private JComboBox<String> cmbMonthYear;

	private static final Color PRIMARY_BLUE = new Color(25, 118, 210);
	private static final Color BG_LIGHT = new Color(250, 251, 255);
	private static final Color CARD_WHITE = new Color(255, 255, 255);
	private static final Color BORDER_COLOR = new Color(224, 235, 250);
	private static final Color TEXT_PRIMARY = new Color(33, 33, 33);
	private static final Color DANGER_RED = new Color(244, 67, 54);
	private static final Color TEAL = new Color(0, 150, 136);
	private static final Color SUCCESS_GREEN = new Color(76, 175, 80);
	private static final Color WARNING_ORANGE = new Color(255, 152, 0);

	public AttendanceAdminPanel() {
		setBackground(BG_LIGHT);
		setLayout(new BorderLayout(0, 20));

		add(createSearchPanel(), BorderLayout.NORTH);
		add(createTableCard(), BorderLayout.CENTER);
		add(createActionPanel(), BorderLayout.SOUTH);
	}

	// ======= Thanh tìm kiếm với chọn tháng/năm =======
	private JPanel createSearchPanel() {
		JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 15)) {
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
		p.setOpaque(false);
		p.setPreferredSize(new Dimension(0, 70));

		// ComboBox chọn tháng/năm để thể hiện nghiệp vụ quản lý theo kỳ
		String[] months = {"01/2025", "02/2025", "03/2025", "04/2025", "05/2025", "06/2025",
				"07/2025", "08/2025", "09/2025", "10/2025", "11/2025", "12/2025"};
		cmbMonthYear = new JComboBox<>(months);
		cmbMonthYear.setFont(new Font("Segoe UI", Font.PLAIN, 13));
		cmbMonthYear.setBackground(CARD_WHITE);
		cmbMonthYear.setBorder(BorderFactory.createLineBorder(BORDER_COLOR, 1));
		cmbMonthYear.setPreferredSize(new Dimension(140, 36));
		cmbMonthYear.addActionListener(e -> updateTableHeaderAndData()); // Demo cập nhật dữ liệu theo tháng

		txtSearch = styledField("Tìm kiếm theo tên nhân viên...", 300);
		var btnSearch = createButton("Tìm Kiếm", PRIMARY_BLUE, 120);
		btnSearch.addActionListener(e -> performSearch());
		p.add(new JLabel("Tháng/Năm: "));
		p.add(cmbMonthYear);
		p.add(Box.createHorizontalStrut(10));
		p.add(txtSearch);
		p.add(btnSearch);
		return p;
	}

	private void updateTableHeaderAndData() {
		// Demo: Cập nhật header và dữ liệu theo tháng chọn (giữ nguyên logic, chỉ demo)
		var selectedMonth = (String) cmbMonthYear.getSelectedItem();
		// Có thể reload data từ DB ở đây, nhưng demo thì show message
		JOptionPane.showMessageDialog(this, "Cập nhật bảng chấm công cho kỳ: " + selectedMonth + " (Demo nghiệp vụ quản lý theo tháng)");
		// Ví dụ: model.setValueAt(newValue, row, col); để update
	}

	private void performSearch() {
		var query = txtSearch.getText().toLowerCase();
		if (query.isEmpty()) {
			return;
		}
		// Demo tìm kiếm: Lọc bảng theo tên (giữ nguyên logic)
		for (var i = 0; i < model.getRowCount(); i++) {
			var name = model.getValueAt(i, 2).toString().toLowerCase(); // Cột "Họ và tên"
			table.setRowSelectionInterval(i, i); // Highlight nếu match
			if (name.contains(query)) {
				table.setRowSelectionInterval(i, i);
				break;
			}
		}
		JOptionPane.showMessageDialog(this, "Tìm thấy kết quả cho: " + query + " (Demo lọc theo tên nhân viên)");
	}

	private JTextField styledField(String ph, int w) {
		var f = new JTextField(ph);
		f.setFont(new Font("Segoe UI", Font.PLAIN, 13));
		f.setForeground(TEXT_PRIMARY);
		f.setBackground(new Color(248, 250, 252));
		f.setBorder(BorderFactory.createCompoundBorder(
				BorderFactory.createLineBorder(BORDER_COLOR, 1, true),
				new EmptyBorder(8, 12, 8, 12)));
		f.setPreferredSize(new Dimension(w, 36));
		return f;
	}

	// ======= Bảng chấm công tổng hợp tháng với Legend =======
	private JPanel createTableCard() {
		JPanel card = new JPanel(new BorderLayout()) {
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
		card.setBorder(new EmptyBorder(20, 25, 20, 25));
		card.setOpaque(false);

		var header = new JLabel("BẢNG CHẤM CÔNG TỔNG HỢP THÁNG 01/2025");
		header.setFont(new Font("Segoe UI", Font.BOLD, 18));
		header.setForeground(PRIMARY_BLUE);
		header.setBorder(new EmptyBorder(0, 0, 15, 0));
		card.add(header, BorderLayout.NORTH);

		// ========== Legend để thể hiện nghiệp vụ chấm công rõ ràng hơn ======
		var legendPanel = createLegendPanel();
		card.add(legendPanel, BorderLayout.NORTH); // Đặt sau header, trước bảng

		// ========== Cột dữ liệu ==========
		String[] infoCols = {"STT", "MSNV", "Họ và tên", "Chức danh", "Phòng ban"};

		var dayCols = new String[31];
		for (var i = 0; i < 31; i++) {
			dayCols[i] = String.format("%02d/01", i + 1);
		}

		String[] summaryCols = {
				"Công Ngày", "Công Đêm", "Tổng Công",
				"Tăng ca Ngày", "Tăng ca Nghỉ", "Tăng ca Lễ", "Tổng Tăng Ca",
				"WFH", "Tăng ca WFH", "Tổng WFH",
				"Phép", "Lễ", "Nghỉ riêng", "Nghỉ bù", "Ngừng việc", "Tổng CN Có Lương",
				"BHXH", "Không lương", "Không phép", "Tổng CN Không Lương"
		};

		var cols = new String[infoCols.length + dayCols.length + summaryCols.length];
		System.arraycopy(infoCols, 0, cols, 0, infoCols.length);
		System.arraycopy(dayCols, 0, cols, infoCols.length, dayCols.length);
		System.arraycopy(summaryCols, 0, cols, infoCols.length + dayCols.length, summaryCols.length);

		Object[][] data = {
				{1, "LMS00184", "Nguyễn Văn A", "Nhân viên", "Kinh doanh",
					"X","X","X","X","P","X","X","X","X","X","P","X","X","X","X","X","X","X","X","P","X","X","X","X","X","X","X",
					20,5,25,1,1,0,2,1,0,1,2,1,1,0,1,0,0,2},
				{2, "LMS00185", "Trần Thị B", "Kế toán", "Tài chính",
						"X","X","P","P","X","X","X","X","X","X","P","X","X","X","X","X","P","X","X","X","X","P","X","X","X","X","X","X",
						22,4,26,1,1,1,3,2,0,2,1,2,1,0,1,1,0,3},
				{3, "LMS00186", "Lê Văn C", "Quản lý", "Nhân sự",
							"X","P","X","X","X","X","X","P","X","X","X","X","X","X","X","X","X","X","P","X","X","X","X","X","X","X","X","X",
							25,0,25,0,2,1,3,0,1,1,0,3,0,1,0,0,1,2},
				{4, "LMS00187", "Phạm Thị D", "Nhân viên", "IT",
								"X","X","X","X","X","P","X","X","X","P","X","X","X","X","X","X","X","X","X","X","P","X","X","X","X","X","X","X",
								24,3,27,2,0,0,2,3,0,3,1,0,2,0,0,1,0,3}
		};

		model = new DefaultTableModel(data, cols) {
			@Override
			public boolean isCellEditable(int r, int c) {
				// Giữ nguyên: Không editable, nhưng có thể mở cho nghiệp vụ chỉnh sửa sau
				return false;
			}
		};

		table = new JTable(model);
		styleTable(table);

		for (var i = 0; i < table.getColumnCount(); i++) {
			var width = (i < 5) ? 110 : (i < 36 ? 45 : 90);
			table.getColumnModel().getColumn(i).setPreferredWidth(width);
		}

		// Thêm tooltip cho các ô ngày để giải thích ký hiệu (thể hiện nghiệp vụ)
		table.setToolTipText("Di chuột vào ô ngày để xem giải thích ký hiệu chấm công");

		var sp = new JScrollPane(table);
		sp.setBorder(BorderFactory.createLineBorder(BORDER_COLOR, 1));
		sp.getViewport().setBackground(CARD_WHITE);
		sp.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_ALWAYS);
		sp.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);

		card.add(sp, BorderLayout.CENTER);
		return card;
	}

	private JPanel createLegendPanel() {
		var legend = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
		legend.setBackground(CARD_WHITE);
		legend.setBorder(BorderFactory.createCompoundBorder(
				BorderFactory.createLineBorder(BORDER_COLOR, 1),
				new EmptyBorder(10, 0, 10, 0)));

		// Legend cho ký hiệu ngày (thể hiện rõ nghiệp vụ chấm công)
		String[][] legends = {
				{"X", "Làm việc bình thường (Có mặt)"},
				{"P", "Phép năm"},
				{"L", "Lễ/Tết"},
				{"N", "Nghỉ không lương"},
				{"W", "WFH (Làm việc từ xa)"},
				{"T", "Tăng ca"}
		};

		for (String[] lg : legends) {
			var icon = new JLabel(lg[0]);
			icon.setFont(new Font("Segoe UI", Font.BOLD, 12));
			icon.setForeground(PRIMARY_BLUE);
			icon.setPreferredSize(new Dimension(20, 20));
			icon.setToolTipText(lg[1]);

			var desc = new JLabel(lg[1]);
			desc.setFont(new Font("Segoe UI", Font.PLAIN, 11));
			desc.setForeground(TEXT_PRIMARY);

			var item = new JPanel(new BorderLayout(5, 0));
			item.add(icon, BorderLayout.WEST);
			item.add(desc, BorderLayout.CENTER);
			legend.add(item);
		}

		// Legend cho tổng hợp (màu sắc để phân biệt)
		var summaryLegend = new JLabel("Tổng hợp: ");
		summaryLegend.setFont(new Font("Segoe UI", Font.BOLD, 12));
		summaryLegend.setForeground(SUCCESS_GREEN);
		legend.add(summaryLegend);

		var cnLuong = new JLabel("CN Có Lương (Xanh)");
		cnLuong.setForeground(SUCCESS_GREEN);
		legend.add(cnLuong);

		var cnKhongLuong = new JLabel("CN Không Lương (Đỏ)");
		cnKhongLuong.setForeground(DANGER_RED);
		legend.add(cnKhongLuong);

		return legend;
	}

	private void styleTable(JTable t) {
		var h = t.getTableHeader();
		h.setFont(new Font("Segoe UI", Font.BOLD, 12));
		h.setBackground(PRIMARY_BLUE);
		h.setForeground(Color.WHITE);
		h.setPreferredSize(new Dimension(0, 45));

		DefaultTableCellRenderer renderer = new DefaultTableCellRenderer() {
			@Override
			public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
					boolean hasFocus, int row, int column) {
				var lbl = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
				lbl.setHorizontalAlignment(SwingConstants.CENTER);
				lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
				lbl.setForeground(Color.WHITE);
				lbl.setBackground(PRIMARY_BLUE);
				lbl.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, Color.WHITE));
				return lbl;
			}
		};
		h.setDefaultRenderer(renderer);

		// Renderer cho ô dữ liệu ngày: Màu sắc theo ký hiệu để thể hiện nghiệp vụ
		DefaultTableCellRenderer dayRenderer = new DefaultTableCellRenderer() {
			@Override
			public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
					boolean hasFocus, int row, int column) {
				var lbl = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
				lbl.setHorizontalAlignment(SwingConstants.CENTER);
				lbl.setFont(new Font("Segoe UI", Font.PLAIN, 11));
				lbl.setForeground(TEXT_PRIMARY);

				// Màu nền theo ký hiệu (giữ nguyên logic, chỉ visual)
				var val = value != null ? value.toString() : "";
				if (val != null) {
					switch (val) {
					case "X":
						lbl.setBackground(new Color(200, 230, 201)); // Xanh nhạt cho có mặt
						break;
					case "P":
						lbl.setBackground(new Color(255, 235, 59)); // Vàng cho phép
						break;
					case "W":
						lbl.setBackground(new Color(179, 229, 252)); // Xanh dương cho WFH
						break;
					default:
						lbl.setBackground(CARD_WHITE);
						break;
					}
				} else {
					lbl.setBackground(CARD_WHITE);
				}

				if (isSelected) {
					lbl.setBackground(new Color(227, 242, 253));
				}

				lbl.setBorder(BorderFactory.createMatteBorder(1, 0, 1, 1, BORDER_COLOR));
				return lbl;
			}
		};

		// Áp dụng renderer cho cột ngày (từ cột 5 đến 35)
		for (var i = 5; i < 36; i++) {
			table.getColumnModel().getColumn(i).setCellRenderer(dayRenderer);
		}

		// Renderer cho cột tổng hợp: Màu cho CN Có/Không Lương
		DefaultTableCellRenderer summaryRenderer = new DefaultTableCellRenderer() {
			@Override
			public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
					boolean hasFocus, int row, int column) {
				var lbl = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
				lbl.setHorizontalAlignment(SwingConstants.CENTER);
				lbl.setFont(new Font("Segoe UI", Font.BOLD, 11));
				lbl.setForeground(TEXT_PRIMARY);
				lbl.setBackground(CARD_WHITE);

				// Màu cho cột CN Có Lương (giả sử cột 42-46) và Không Lương (48-51)
				var colIdx = table.convertColumnIndexToModel(column);
				if (colIdx >= 42 && colIdx <= 46) { // Tổng CN Có Lương
					lbl.setBackground(new Color(200, 230, 201));
					lbl.setForeground(SUCCESS_GREEN);
				} else if (colIdx >= 48 && colIdx <= 51) { // Tổng CN Không Lương
					lbl.setBackground(new Color(248, 215, 218));
					lbl.setForeground(DANGER_RED);
				}

				if (isSelected) {
					lbl.setBackground(new Color(227, 242, 253));
				}

				lbl.setBorder(BorderFactory.createMatteBorder(1, 0, 1, 1, BORDER_COLOR));
				return lbl;
			}
		};

		for (var i = 36; i < table.getColumnCount(); i++) {
			table.getColumnModel().getColumn(i).setCellRenderer(summaryRenderer);
		}

		t.setRowHeight(35);
		t.setSelectionBackground(new Color(227, 242, 253));
		t.setSelectionForeground(TEXT_PRIMARY);
		t.setGridColor(BORDER_COLOR);
		t.setShowGrid(true);
		t.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
	}

	// ======= Thanh hành động (Xuất PDF / Xóa / Ký hiệu) =======
	private JPanel createActionPanel() {
		var panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
		panel.setBackground(BG_LIGHT);

		var btnPDF = createButton("Xuất PDF", TEAL, 130);
		btnPDF.addActionListener(e -> printPDF());
		var btnDelete = createButton("Xóa Dòng", DANGER_RED, 130);
		btnDelete.addActionListener(e -> deleteRow());

		// Thêm nút mới để thể hiện nghiệp vụ: Duyệt chấm công
		var btnApprove = createButton("Duyệt Chấm Công", SUCCESS_GREEN, 150);
		btnApprove.addActionListener(e -> approveAttendance());

		// Thêm nút Ký hiệu Chấm Công để mở dialog chi tiết
		var btnLegend = createButton("Ký Hiệu Chấm Công", WARNING_ORANGE, 150);
		btnLegend.addActionListener(e -> showLegendDialog());

		panel.add(btnDelete);
		panel.add(btnPDF);
		panel.add(btnApprove);
		panel.add(btnLegend);
		return panel;
	}

	private void showLegendDialog() {
		// Mở dialog hiển thị chi tiết ký hiệu chấm công
		var dialog = new AttendanceLegendDialog(this);
		dialog.setVisible(true);
	}

	private void approveAttendance() {
		// Demo nghiệp vụ duyệt chấm công (giữ nguyên logic, chỉ thêm action)
		var selectedRows = table.getSelectedRowCount();
		if (selectedRows == 0) {
			JOptionPane.showMessageDialog(this, "Vui lòng chọn nhân viên cần duyệt!", "Thông báo", JOptionPane.INFORMATION_MESSAGE);
			return;
		}
		JOptionPane.showMessageDialog(this, "Duyệt chấm công cho " + selectedRows + " nhân viên (Demo: Cập nhật trạng thái duyệt trong DB)");
	}

	private JButton createButton(String text, Color bg, int w) {
		JButton b = new JButton(text) {
			@Override
			protected void paintComponent(Graphics g) {
				var g2 = (Graphics2D) g;
				g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
				g2.setColor(getModel().isPressed() ? bg.darker() : getModel().isRollover() ? bg.brighter() : bg);
				g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
				g2.setColor(Color.WHITE);
				var fm = g2.getFontMetrics();
				g2.drawString(getText(), (getWidth() - fm.stringWidth(getText())) / 2,
						(getHeight() + fm.getAscent() - fm.getDescent()) / 2);
			}
		};
		b.setFont(new Font("Segoe UI", Font.BOLD, 13));
		b.setForeground(Color.WHITE);
		b.setPreferredSize(new Dimension(w, 36));
		b.setContentAreaFilled(false);
		b.setBorderPainted(false);
		b.setFocusPainted(false);
		return b;
	}

	private void deleteRow() {
		var r = table.getSelectedRow();
		if (r == -1) {
			JOptionPane.showMessageDialog(this, "Vui lòng chọn dòng cần xóa!", "Cảnh báo", JOptionPane.WARNING_MESSAGE);
			return;
		}
		if (JOptionPane.showConfirmDialog(this, "Xóa dòng này? (Sẽ xóa dữ liệu chấm công của nhân viên)", "Xác nhận", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
			model.removeRow(r);
		}
	}

	private void printPDF() {
		try {
			var h = new MessageFormat("BẢNG CHẤM CÔNG NHÂN VIÊN - THÁNG " + cmbMonthYear.getSelectedItem());
			var f = new MessageFormat("Trang {0}");
			table.print(JTable.PrintMode.FIT_WIDTH, h, f);
			JOptionPane.showMessageDialog(this, "Xuất PDF thành công! (Bao gồm tổng hợp công và nghỉ cho quản lý)");
		} catch (Exception ex) {
			JOptionPane.showMessageDialog(this, "Lỗi xuất PDF: " + ex.getMessage());
		}
	}
}