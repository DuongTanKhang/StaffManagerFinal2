
import com.example.swingapp.util.DBConnection;
import java.sql.Connection;
import javax.swing.*; 

public class Main {
    public static void main(String[] args) {
        Connection conn = DBConnection.getConnection();
        if (conn != null) {
            System.out.println("Ứng dụng sẵn sàng hoạt động!");
        } else {
            System.out.println("Kết nối thất bại!");
        }

        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Demo Swing + Maven");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(400, 300);
            frame.setLocationRelativeTo(null);
            JLabel label = new JLabel("Xin chào từ Java Swing!", SwingConstants.CENTER);
            frame.add(label);
            frame.setVisible(true);
        });
    }
}
