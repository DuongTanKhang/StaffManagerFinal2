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

public class OTDetailDialog extends JDialog {

	private static final long serialVersionUID = 1L;

	public OTDetailDialog(int otId) {
		setTitle("Chi tiết OT");
		setModal(true);
		setSize(350, 220);
		setLocationRelativeTo(null);
		setLayout(new BorderLayout(10, 10));

		// Lấy OT chi tiết từ DB
		var ot = new com.example.swingapp.service.OTJunctionService().getById(otId);

		// Panel hiển thị thông tin
		var info = new JPanel();
		info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
		info.setBorder(new EmptyBorder(15, 25, 15, 25));

		// Tên OT luôn hiển thị
		var otName = "OT";
		if (ot != null) {
			var otTypeId = ot.getOtTypeId(); // int primitive
			if (otTypeId != 0) {
				var otType = new com.example.swingapp.service.OTTypeService().getById(otTypeId);
				if (otType != null) {
					otName = otType.getOtName();
				}
			}
		}

		var lblName = label("Tên OT: " + otName);
		var lblStart = label("Giờ checkin: " + safeTime(ot != null ? ot.getOtCheckInTime() : null));
		var lblEnd = label("Giờ checkout: " + safeTime(ot != null ? ot.getOtCheckOutTime() : null));

		info.add(lblName);
		info.add(lblStart);
		info.add(lblEnd);

		add(info, BorderLayout.CENTER);

		// Nút đóng
		var ok = new JButton("Đóng");
		ok.addActionListener(e -> dispose());
		var bottom = new JPanel(new FlowLayout(FlowLayout.CENTER));
		bottom.add(ok);
		add(bottom, BorderLayout.SOUTH);

		setVisible(true);
	}

	// Safe hiển thị giờ
	private String safeTime(Object o) {
		return o != null ? o.toString() : "(không có dữ liệu)";
	}

	// Tạo label
	private JLabel label(String text) {
		var l = new JLabel(text);
		l.setFont(new Font("Segoe UI", Font.PLAIN, 14));
		l.setBorder(new EmptyBorder(2, 5, 2, 5));
		return l;
	}
}
