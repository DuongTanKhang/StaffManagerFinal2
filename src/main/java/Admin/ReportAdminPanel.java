package Admin;

import java.awt.BorderLayout;
import java.awt.Font;

import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

public class ReportAdminPanel extends JPanel {
	/**
	 *
	 */
	private static final long serialVersionUID = 1L;

	public ReportAdminPanel() {
		setLayout(new BorderLayout());
		var label = new JLabel("Báo Cáo & Thống Kê", SwingConstants.CENTER);
		label.setFont(new Font("Segoe UI", Font.BOLD, 22));
		add(label, BorderLayout.CENTER);
	}
}
