import gui.LoginFrame;
import java.awt.EventQueue;
import javax.swing.UIManager;
import service.DemoData;

public class Main {

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            System.setProperty("swing.plaf", "javax.swing.plaf.metal.MetalLookAndFeel");
        }
        DemoData.seedIfEmpty();
        EventQueue.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}
