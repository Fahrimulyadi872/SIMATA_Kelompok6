import ui.LoginFrame;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class Main {
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception e) {
            // jika gagal, tampilan bawaan tetap dipakai
        }
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}
