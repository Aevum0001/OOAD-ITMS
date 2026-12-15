package itms;

import itms.boundary.RoleSelectionFrame;
import itms.data.CsvDataLoader;
import itms.data.DataLoadException;
import itms.data.DataStore;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import java.awt.GraphicsEnvironment;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Entry point. Usage: {@code java -cp out itms.Main [dataFolder]} (default data folder: "data").
 */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        final Path dataDirectory = Paths.get(args.length > 0 ? args[0] : "data");
        if (GraphicsEnvironment.isHeadless()) {
            System.err.println("ITMS needs a graphical desktop (Swing). No display is available.");
            System.exit(2);
        }
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                start(dataDirectory);
            }
        });
    }

    private static void start(Path dataDirectory) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            // Keep the default cross-platform look and feel.
        }
        DataStore store = DataStore.getInstance();
        try {
            new CsvDataLoader(dataDirectory).loadInto(store);
        } catch (DataLoadException e) {
            JOptionPane.showMessageDialog(null, e.getMessage(), "ITMS - cannot load sample data", JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }
        AppModules.registerAll();
        new RoleSelectionFrame(store, dataDirectory).setVisible(true);
    }
}
