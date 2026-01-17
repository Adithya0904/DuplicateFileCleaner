import java.awt.Desktop;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class FileActionHandler {

    public static boolean deletePermanently(Path file) {
        try {
            Files.delete(file);
            System.out.println("  [DELETED] " + file.toAbsolutePath());
            return true;
        } catch (IOException e) {
            System.out.println("  [FAILED] Could not delete: " + file + " - " + e.getMessage());
            return false;
        }
    }


    public static boolean moveToRecycleBin(Path file) {
        if (!Desktop.isDesktopSupported()) {
            System.out.println("  [FAILED] Desktop operations not supported on this system.");
            return false;
        }

        Desktop desktop = Desktop.getDesktop();

        if (!desktop.isSupported(Desktop.Action.MOVE_TO_TRASH)) {
            System.out.println("  [FAILED] Move to Recycle Bin not supported on this system.");
            return false;
        }

        File fileObj = file.toFile();
        if (desktop.moveToTrash(fileObj)) {
            System.out.println("  [RECYCLED] " + file.toAbsolutePath());
            return true;
        } else {
            System.out.println("  [FAILED] Could not move to Recycle Bin: " + file);
            return false;
        }
    }
}
