import HashingAlgorithm.SHA256Algorithm;
import java.io.IOException;
import java.nio.file.*;
import java.security.NoSuchAlgorithmException;
import java.util.*;

public class DuplicateFileFinder {
    public static int totalDuplicateCount = 0;
    public static int deletedCount = 0;
    public static int recycledCount = 0;

    // Action constants
    public static final int ACTION_DISPLAY_ONLY = 1;
    public static final int ACTION_DELETE_PERMANENTLY = 2;
    public static final int ACTION_MOVE_TO_RECYCLE_BIN = 3;

    public static void findDuplicateFiles(Path rootDir, int action) throws IOException {
        // Reset counters
        totalDuplicateCount = 0;
        deletedCount = 0;
        recycledCount = 0;

        Map<Long, List<Path>> sizeMap = new HashMap<>();

        // Step 1: Walk directory and group files by size
        Files.walk(rootDir)
                .filter(Files::isRegularFile)
                .forEach(file -> {
                    try {
                        long size = Files.size(file);
                        sizeMap.computeIfAbsent(size, k -> new ArrayList<>()).add(file);
                    } catch (IOException e) {
                        System.out.println("Skipping file (cannot read size): " + file);
                    }
                });

        boolean duplicatesFound = false;
        List<Path> allDuplicatesToProcess = new ArrayList<>();

        // Step 2: For same-sized files, compare hashes
        for (Map.Entry<Long, List<Path>> entry : sizeMap.entrySet()) {
            List<Path> sameSizeFiles = entry.getValue();

            if (sameSizeFiles.size() < 2) {
                continue; // Cannot be duplicates
            }

            Map<String, List<Path>> hashMap = new HashMap<>();

            for (Path file : sameSizeFiles) {
                try {
                    String hash = SHA256Algorithm.computeFileHash(file);
                    hashMap.computeIfAbsent(hash, k -> new ArrayList<>()).add(file);
                } catch (IOException | NoSuchAlgorithmException e) {
                    System.out.println("Skipping file (hash error): " + file);
                }
            }

            // Step 3: Process duplicates
            for (List<Path> duplicates : hashMap.values()) {
                if (duplicates.size() > 1) {
                    duplicatesFound = true;
                    System.out.println("\nDuplicate files found:");

                    // Keep the first file as original, mark others as duplicates
                    Path original = duplicates.get(0);
                    System.out.println(" [ORIGINAL] " + original.toAbsolutePath());

                    for (int i = 1; i < duplicates.size(); i++) {
                        Path dup = duplicates.get(i);
                        System.out.println(" [DUPLICATE] " + dup.toAbsolutePath());
                        totalDuplicateCount++;
                        allDuplicatesToProcess.add(dup);
                    }
                }
            }
        }

        System.out.println("\n========================================");
        System.out.println("Total duplicate files found: " + totalDuplicateCount);

        if (!duplicatesFound) {
            System.out.println("No duplicate files found.");
            return;
        }

        // Step 4: Perform action on duplicates
        if (action == ACTION_DELETE_PERMANENTLY) {
            System.out.println("\nDeleting duplicate files permanently...\n");
            for (Path dup : allDuplicatesToProcess) {
                if (FileActionHandler.deletePermanently(dup)) {
                    deletedCount++;
                }
            }
            System.out.println("\n========================================");
            System.out.println("Files deleted: " + deletedCount + " / " + totalDuplicateCount);
        } else if (action == ACTION_MOVE_TO_RECYCLE_BIN) {
            System.out.println("\nMoving duplicate files to Recycle Bin...\n");
            for (Path dup : allDuplicatesToProcess) {
                if (FileActionHandler.moveToRecycleBin(dup)) {
                    recycledCount++;
                }
            }
            System.out.println("\n========================================");
            System.out.println("Files moved to Recycle Bin: " + recycledCount + " / " + totalDuplicateCount);
        } else {
            System.out.println("\nDisplay only mode - no files were modified.");
        }
    }
}
