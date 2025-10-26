package Admin;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.UIManager;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

// Modern Blue Color Palette (tái sử dụng từ Employee panel)
class Colors {
	static final Color BG_WHITE = new Color(250, 251, 255);
	static final Color CARD_WHITE = new Color(255, 255, 255);
	static final Color TEXT_PRIMARY = new Color(33, 33, 33);
	static final Color TEXT_SECONDARY = new Color(117, 117, 117);
	static final Color PRIMARY_BLUE = new Color(25, 118, 210);
	static final Color SUCCESS_GREEN = new Color(76, 175, 80);
	static final Color WARNING_ORANGE = new Color(255, 152, 0);
	static final Color DANGER_RED = new Color(244, 67, 54);
	static final Color INFO_PURPLE = new Color(156, 39, 176);
	static final Color BORDER_COLOR = new Color(224, 235, 250);
	static final Color ACCENT_BLUE = new Color(33, 150, 243);
	static final Color TEAL = new Color(0, 150, 136);
}

public class OverviewAdminPanel extends JPanel {
	private static final long serialVersionUID = 1L;
	private DefaultTableModel attendanceModel;
	private JTable tableAttendance;
	private JTextField txtSearchAttendance;

	public OverviewAdminPanel() {
		// Fix L&F để button màu hiển thị đúng (quan trọng nhất!)
		try {
			UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
		} catch (Exception e) {
			try {
				UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
			} catch (Exception ex) {
				// Fallback
			}
		}
		UIManager.put("Button.background", Colors.PRIMARY_BLUE); // Override global button bg nếu cần

		setLayout(new BorderLayout());
		setBackground(Colors.BG_WHITE);
		setOpaque(true); // Đảm bảo panel opaque để background hiển thị

		// Main content panel with vertical BoxLayout (đơn giản hóa)
		var mainContent = new JPanel();
		mainContent.setLayout(new BoxLayout(mainContent, BoxLayout.Y_AXIS));
		mainContent.setBackground(Colors.BG_WHITE);
		mainContent.setBorder(new EmptyBorder(20, 20, 20, 20));

		// Welcome message ngắn gọn
		var welcomeLabel = new JLabel("Chào mừng đến với Trang Tổng Quan!");
		welcomeLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
		welcomeLabel.setForeground(Colors.TEXT_PRIMARY);
		welcomeLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
		mainContent.add(welcomeLabel);
		mainContent.add(Box.createVerticalStrut(30));

		// Table Section: Tổng Quan Chấm Công (phần chính, dạng bảng)
		mainContent.add(createAttendanceTableSection());
		mainContent.add(Box.createVerticalGlue());

		// Wrap in scroll pane
		var scrollPane = new JScrollPane(mainContent);
		scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
		scrollPane.setOpaque(false);
		scrollPane.getViewport().setOpaque(false);
		add(scrollPane, BorderLayout.CENTER);
	}

	// Section table chấm công (tối ưu làm phần chính, lớn hơn)
	private JPanel createAttendanceTableSection() {
		JPanel section = new RoundedPanel(new BorderLayout());
		section.setPreferredSize(new Dimension(900, 450)); // Lớn hơn để focus bảng
		section.setBorder(new EmptyBorder(15, 15, 15, 15));
		section.setAlignmentX(Component.CENTER_ALIGNMENT);

		// Header & Search
		var headerPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
		headerPanel.setOpaque(false);
		var headerLabel = new JLabel("Tổng Quan Chấm Công Hôm Nay (23/10/2025)");
		headerLabel.setFont(new Font("Segoe UI", Font.BOLD, 18)); // Lớn hơn tí
		headerLabel.setForeground(Colors.PRIMARY_BLUE);
		headerPanel.add(headerLabel);

		headerPanel.add(Box.createHorizontalGlue());
		txtSearchAttendance = new JTextField("Tìm kiếm theo tên hoặc mã NV...", 20);
		txtSearchAttendance.setFont(new Font("Segoe UI", Font.PLAIN, 13));
		txtSearchAttendance.setBackground(new Color(248, 250, 252));
		txtSearchAttendance.setBorder(BorderFactory.createCompoundBorder(
				BorderFactory.createLineBorder(Colors.BORDER_COLOR, 1, true), new EmptyBorder(8, 12, 8, 12)));
		// Thêm placeholder clear khi focus
		txtSearchAttendance.addMouseListener(new MouseAdapter() {
			@Override
			public void mouseClicked(MouseEvent e) {
				if ("Tìm kiếm theo tên hoặc mã NV...".equals(txtSearchAttendance.getText())) {
					txtSearchAttendance.setText("");
				}
			}
		});
		headerPanel.add(txtSearchAttendance);

		var btnSearch = createStyledButton("Tìm", Colors.PRIMARY_BLUE, "search");
		btnSearch.addActionListener(e -> searchAttendance());
		headerPanel.add(btnSearch);

		section.add(headerPanel, BorderLayout.NORTH);

		// Table (dữ liệu placeholder, thêm vài row để demo tổng quan)
		String[] columns = { "Mã NV", "Họ Tên", "Trạng Thái", "Giờ Vào", "Giờ Ra", "Ghi Chú" };
		Object[][] data = { { 1, "Nguyễn Văn A", "Đúng Giờ", "08:00", "17:00", "" },
				{ 2, "Trần Thị B", "Đi Trễ", "08:15", "17:00", "Cảnh báo" },
				{ 3, "Lê Văn C", "Vắng", "-", "-", "Nghỉ phép" },
				{ 4, "Phạm Thị D", "Đúng Giờ", "08:00", "18:30", "Tăng ca" },
				{ 5, "Hoàng Văn E", "Đúng Giờ", "08:00", "17:00", "" },
				{ 6, "Vũ Thị F", "Đúng Giờ", "07:45", "16:45", "Sớm" }, { 7, "Đặng Văn G", "Vắng", "-", "-", "Bệnh" } };

		attendanceModel = new DefaultTableModel(data, columns) {
			@Override
			public boolean isCellEditable(int row, int column) {
				return false;
			}
		};

		tableAttendance = new JTable(attendanceModel);
		styleTable(tableAttendance);

		tableAttendance.addMouseListener(new MouseAdapter() {
			@Override
			public void mouseClicked(MouseEvent evt) {
				if (tableAttendance.getSelectedRow() != -1) {
					JOptionPane.showMessageDialog(OverviewAdminPanel.this,
							"Chi tiết nhân viên: " + attendanceModel.getValueAt(tableAttendance.getSelectedRow(), 1));
				}
			}
		});

		var scrollPane = new JScrollPane(tableAttendance);
		scrollPane.setBorder(BorderFactory.createLineBorder(Colors.BORDER_COLOR, 1));
		scrollPane.getViewport().setBackground(Colors.CARD_WHITE);
		section.add(scrollPane, BorderLayout.CENTER);

		// Action buttons dưới table
		var actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
		actionPanel.setOpaque(false);
		var btnRefresh = createStyledButton("Làm Mới", Colors.ACCENT_BLUE, "refresh");
		btnRefresh.addActionListener(e -> refreshAttendance());
		actionPanel.add(btnRefresh);

		var btnExport = createStyledButton("Xuất PDF", Colors.TEAL, "export");
		btnExport.addActionListener(e -> exportAttendancePDF());
		actionPanel.add(btnExport);

		section.add(actionPanel, BorderLayout.SOUTH);

		return section;
	}

	// Custom Styled Button Class (fix triệt để màu trắng - override paint)
	private static class StyledButton extends JButton {
		private static final long serialVersionUID = 1L;
		private Color hoverColor;
		private Color pressedColor;
		private Color originalColor;

		public StyledButton(String text, Color bgColor) {
			super(text);
			originalColor = bgColor;
			hoverColor = bgColor.darker().darker();
			pressedColor = bgColor.brighter();

			setForeground(Color.WHITE);
			setFont(new Font("Segoe UI", Font.BOLD, 12));
			setPreferredSize(new Dimension(100, 35));
			setBorderPainted(false);
			setFocusPainted(false);
			setContentAreaFilled(false); // Không fill default, tự paint để control màu
			setOpaque(false); // Transparent để paint custom

			// Mouse listeners cho hover/press
			addMouseListener(new MouseAdapter() {
				@Override
				public void mouseEntered(MouseEvent e) {
					setBackground(hoverColor);
					repaint(); // Force repaint
				}

				@Override
				public void mouseExited(MouseEvent e) {
					setBackground(originalColor);
					repaint();
				}

				@Override
				public void mousePressed(MouseEvent e) {
					setBackground(pressedColor);
					repaint();
				}

				@Override
				public void mouseReleased(MouseEvent e) {
					if (getMousePosition(true) != null) { // Vẫn hover
						setBackground(hoverColor);
					} else {
						setBackground(originalColor);
					}
					repaint();
				}
			});

			setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
		}

		@Override
		protected void paintComponent(Graphics g) {
			var g2d = (Graphics2D) g.create();
			g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

			// Vẽ background bo góc
			var width = getWidth();
			var height = getHeight();
			var arc = 8; // Bo góc nhỏ

			// Background
			g2d.setColor(getBackground() != null ? getBackground() : originalColor);
			g2d.fillRoundRect(0, 0, width, height, arc, arc);

			// Border nhẹ (optional)
			g2d.setColor(originalColor.darker());
			g2d.drawRoundRect(0, 0, width - 1, height - 1, arc, arc);

			super.paintComponent(g); // Vẽ text/icon
			g2d.dispose();
		}
	}

	// Factory method sử dụng StyledButton
	private JButton createStyledButton(String text, Color bgColor, String style) {
		var button = new StyledButton(text, bgColor);

		// Optional: Thêm icon nếu có resources (giả sử không có, bỏ qua)
		if (style != null) {
			switch (style) {
			case "search":
				// button.setIcon(new ImageIcon(getClass().getResource("/icons/search.png")));
				button.setHorizontalTextPosition(JButton.LEFT); // Icon left nếu có
				break;
			case "refresh":
				break;
			case "export":
				break;
			default:
				break;
			}
		}

		return button;
	}

	// Style table (giữ nguyên từ Employee panel, tinh chỉnh)
	private void styleTable(JTable table) {
		var header = table.getTableHeader();
		header.setFont(new Font("Segoe UI", Font.BOLD, 13));
		header.setBackground(Colors.PRIMARY_BLUE);
		header.setForeground(Color.WHITE);
		header.setPreferredSize(new Dimension(0, 40));
		header.setBorder(BorderFactory.createEmptyBorder());

		DefaultTableCellRenderer headerRenderer = new DefaultTableCellRenderer() {
			@Override
			public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
					boolean hasFocus, int row, int column) {
				super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
				setBackground(Colors.PRIMARY_BLUE);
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

		table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
		table.setRowHeight(35);
		table.setGridColor(Colors.BORDER_COLOR);
		table.setSelectionBackground(new Color(227, 242, 253));
		table.setSelectionForeground(Colors.TEXT_PRIMARY);
		table.setShowVerticalLines(true);
		table.setShowHorizontalLines(true);
		table.setIntercellSpacing(new Dimension(1, 1));

		var centerRenderer = new DefaultTableCellRenderer();
		centerRenderer.setHorizontalAlignment(JLabel.CENTER);
		for (var i = 0; i < table.getColumnCount(); i++) {
			table.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
		}
	}

	// Event handlers (giữ nguyên, tinh chỉnh message)
	private void searchAttendance() {
		var keyword = txtSearchAttendance.getText().trim();
		if ("Tìm kiếm theo tên hoặc mã NV...".equals(keyword) || keyword.isEmpty()) {
			JOptionPane.showMessageDialog(this, "Vui lòng nhập từ khóa tìm kiếm!", "Thông Báo",
					JOptionPane.WARNING_MESSAGE);
		} else {
			JOptionPane.showMessageDialog(this,
					"Đang tìm: " + keyword + "\n(Demo - Implement filter logic với dữ liệu thực tế)", "Tìm Kiếm",
					JOptionPane.INFORMATION_MESSAGE);
			// TODO: Thêm logic filter table thực tế
		}
	}

	private void refreshAttendance() {
		JOptionPane.showMessageDialog(this, "Đã làm mới dữ liệu chấm công hôm nay (23/10/2025)!", "Thành Công",
				JOptionPane.INFORMATION_MESSAGE);
		// TODO: Reload data từ file hoặc DB
	}

	private void exportAttendancePDF() {
		try {
			var header = new java.text.MessageFormat("TỔNG QUAN CHẤM CÔNG HÔM NAY");
			var footer = new java.text.MessageFormat(
					"Ngày {0,date,dd/MM/yyyy} - Trang {1,number,integer}");
			tableAttendance.print(javax.swing.JTable.PrintMode.FIT_WIDTH, header, footer);
			JOptionPane.showMessageDialog(this, "Xuất PDF thành công!", "Thành Công", JOptionPane.INFORMATION_MESSAGE);
		} catch (Exception ex) {
			JOptionPane.showMessageDialog(this, "Lỗi xuất PDF: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
		}
	}

	// RoundedPanel helper (tinh chỉnh shadow mịn hơn)
	private static class RoundedPanel extends JPanel {
		private static final long serialVersionUID = 1L;

		public RoundedPanel(LayoutManager layout) {
			super(layout);
			setOpaque(true); // Opaque để màu card white hiện rõ
			setBackground(Colors.CARD_WHITE); // Set background trực tiếp
		}

		@Override
		protected void paintComponent(Graphics g) {
			super.paintComponent(g);
			var g2d = (Graphics2D) g;
			g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
			// Shadow nhẹ hơn, bo góc mịn
			g2d.setColor(new Color(0, 0, 0, 8)); // Alpha thấp hơn cho shadow mờ
			g2d.fillRoundRect(4, 4, getWidth() - 8, getHeight() - 8, 20, 20);
			g2d.setColor(Colors.CARD_WHITE);
			g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20); // Bo góc lớn hơn tí
		}
	}
}