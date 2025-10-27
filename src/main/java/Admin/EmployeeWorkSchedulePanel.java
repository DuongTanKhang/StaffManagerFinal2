package Admin;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;

import javax.swing.BorderFactory;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

import com.example.swingapp.util.DBConnection;

public class EmployeeWorkSchedulePanel extends JPanel {
	/**
	 *
	 */
	private static final long serialVersionUID = 1L;
	private JTable table;
	private DefaultTableModel model;

	public EmployeeWorkSchedulePanel(int employeeId) {
		setLayout(new BorderLayout());
		setBackground(Color.WHITE);

		String[] cols = {"Ngày", "Ca Làm", "Giờ Check In", "Giờ Check Out"};
		model = new DefaultTableModel(cols, 0);
		table = new JTable(model);
		table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
		table.setRowHeight(36);
		table.setGridColor(new Color(230, 230, 230));
		table.setAutoCreateRowSorter(true);

		var headerRenderer = new DefaultTableCellRenderer();
		headerRenderer.setHorizontalAlignment(SwingConstants.CENTER);
		headerRenderer.setFont(new Font("Segoe UI", Font.BOLD, 13));
		headerRenderer.setBackground(new Color(25, 118, 210));
		headerRenderer.setForeground(Color.WHITE);
		headerRenderer.setOpaque(true);
		table.getTableHeader().setDefaultRenderer(headerRenderer);
		table.getTableHeader().setPreferredSize(new Dimension(0, 36));
		table.getTableHeader().setReorderingAllowed(false);

		var scrollPane = new JScrollPane(table);
		scrollPane.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
		add(scrollPane, BorderLayout.CENTER);

		loadData(employeeId);
	}

	private void loadData(int empId) {
		try (var conn = DBConnection.getConnection();
				var stmt = conn.prepareStatement("""
						    SELECT w.work_date, w.shift_id, w.check_in_time, w.check_out_time
						    FROM tbl_Work_Schedule w
						    WHERE w.employee_id = ?
						      AND w.work_date >= DATEADD(DAY, -DATEPART(WEEKDAY, GETDATE()) + 2, CAST(GETDATE() AS date))
						      AND w.work_date < DATEADD(DAY, 8 - DATEPART(WEEKDAY, GETDATE()) + 2, CAST(GETDATE() AS date))
						    ORDER BY w.work_date, w.check_in_time
						""")) {

			stmt.setInt(1, empId);
			var rs = stmt.executeQuery();
			while (rs.next()) {
				model.addRow(new Object[]{
						rs.getDate("work_date"),
						"Ca " + rs.getInt("shift_id"),
						rs.getTime("check_in_time"),
						rs.getTime("check_out_time")
				});
			}
		} catch (Exception ex) {
			ex.printStackTrace();
			JOptionPane.showMessageDialog(this, "Lỗi khi tải lịch làm: " + ex.getMessage());
		}
	}
}
