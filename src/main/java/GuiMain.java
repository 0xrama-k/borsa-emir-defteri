import ui.OrderBookFrame;

import javax.swing.SwingUtilities;

public class GuiMain {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new OrderBookFrame().setVisible(true));
    }
}
