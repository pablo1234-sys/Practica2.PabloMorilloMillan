package es.studium.hotel;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public final class HotelAppPMM {
    private HotelAppPMM() {
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            UIManager.put("swing.boldMetal", Boolean.FALSE);
            new VentanaHotelPMM().setVisible(true);
        });
    }
}
