import java.io.IOException;
import java.nio.file.*;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        // ---------- Input Validation ----------
        if (args.length != 1) {
            System.out.println("Usage: java Main <directory_path>");
            return;
        }

        Path rootDir = Paths.get(args[0]);

        if (!Files.exists(rootDir) || !Files.isDirectory(rootDir)) {
            System.out.println("Error: Provided path is not a valid directory.");
            return;
        }

        // ---------- Display Menu ----------
        Scanner scanner = new Scanner(System.in);

        System.out.println("\n========================================");
        System.out.println("     DUPLICATE FILE CLEANER");
        System.out.println("========================================");
        System.out.println("Scanning directory: " + rootDir.toAbsolutePath());
        System.out.println("\nWhat would you like to do with duplicate files?");
        System.out.println("  1. Display duplicate files only");
        System.out.println("  2. Delete duplicate files permanently");
        System.out.println("  3. Move duplicate files to Recycle Bin");
        System.out.println("  0. Exit");
        System.out.print("\nEnter your choice (0-3): ");

        int choice;
        try {
            choice = Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("Invalid input. Please enter a number.");
            scanner.close();
            return;
        }

        if (choice == 0) {
            System.out.println("Exiting...");
            scanner.close();
            return;
        }

        if (choice < 1 || choice > 3) {
            System.out.println("Invalid choice. Please select 1, 2, or 3.");
            scanner.close();
            return;
        }

        // ---------- Confirmation for destructive actions ----------
        if (choice == 2 || choice == 3) {
            String actionDesc = (choice == 2) ? "PERMANENTLY DELETE" : "move to Recycle Bin";
            System.out.print("\nWARNING: This will " + actionDesc + " duplicate files.");
            System.out.print("\nAre you sure? (yes/no): ");
            String confirm = scanner.nextLine().trim().toLowerCase();

            if (!confirm.equals("yes") && !confirm.equals("y")) {
                System.out.println("Operation cancelled.");
                scanner.close();
                return;
            }
        }

        scanner.close();

        // ---------- Execute ----------
        System.out.println("\nScanning for duplicate files...\n");

        try {
            DuplicateFileFinder.findDuplicateFiles(rootDir, choice);
        } catch (IOException e) {
            System.out.println("Error while scanning files: " + e.getMessage());
        }

        System.out.println("\nDone!");
    }
}