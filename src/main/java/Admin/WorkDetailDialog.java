package Admin;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;

import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

import com.example.swingapp.model.WorkDetail;

public class WorkDetailDialog extends JDialog {

	private static final long serialVersionUID = 1L;

	public WorkDetailDialog(WorkDetail detail) {
		setTitle("Chi tiết ca làm");
		setModal(true);
		setSize(350, 250);
		setLocationRelativeTo(null);
		setLayout(new BorderLayout(10, 10));

		// 🧱 Panel hiển thị thông tin
		var info = new JPanel();
		info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
		info.setBorder(new EmptyBorder(15, 25, 15, 25));

		info.add(label("Giờ vào: " + safe(detail.checkIn)));
		info.add(label("Giờ ra: " + safe(detail.checkOut)));
		info.add(label("Đi trễ: " + detail.late + " phút"));
		info.add(label("Về sớm: " + detail.early + " phút"));
		info.add(label("Tổng làm: " + detail.workHours + "phút"));
		info.add(label("Tổng giờ OT: " + detail.otHours + " giờ"));

		add(info, BorderLayout.CENTER);

		// 🧩 Nút Đóng
		var ok = new JButton("Đóng");
		ok.addActionListener(e -> dispose());
		var bottom = new JPanel(new FlowLayout(FlowLayout.CENTER));
		bottom.add(ok);

		add(bottom, BorderLayout.SOUTH);

		setVisible(true);
	}

	private JLabel label(String text) {
		var l = new JLabel(text);
		l.setFont(new Font("Segoe UI", Font.PLAIN, 14));
		l.setBorder(new EmptyBorder(2, 5, 2, 5));
		return l;
	}

	private String safe(String s) {
		return (s == null || s.isBlank()) ? "(không có dữ liệu)" : s;
	}
}
