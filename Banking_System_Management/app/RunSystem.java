package app;

import gui.SystemGUI;
import utilities.SystemData;

import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

public class RunSystem {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            SystemData systemData = new SystemData();
            SystemGUI mainAppWindow = new SystemGUI(systemData);

            mainAppWindow.setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
            mainAppWindow.addWindowListener(new WindowAdapter() {
                @Override
                public void windowClosing(WindowEvent e) {
                    systemData.saveDataToFile(); // final synchronous save on exit
                    systemData.shutdown();
                    mainAppWindow.dispose();
                    System.exit(0);
                }
            });

            mainAppWindow.setVisible(true);
        });
    }
}
