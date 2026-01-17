# Duplicate File Cleaner

A Java command-line tool that scans directories for duplicate files and provides options to handle them.

## Problem Statement

Over time, storage devices accumulate duplicate files—downloaded multiple times, copied for backups, or created through various workflows. These duplicates:
- Waste valuable storage space
- Make file organization difficult
- Slow down backups and searches

This tool identifies duplicate files by comparing their content (using SHA-256 hashing) and gives users control over how to handle them.

## How to Run

### Prerequisites
- Java 9 or later (required for Recycle Bin feature)
- IntelliJ IDEA (recommended) or any Java IDE

### Using IntelliJ IDEA

1. Open the project in IntelliJ IDEA
2. Build the project: `Build → Rebuild Project`
3. Edit Run Configuration:
   - Go to `Run → Edit Configurations`
   - Add program argument: `"C:\path\to\scan"`
4. Click the Run button

### Using Command Line

After building in IntelliJ:

```powershell
cd path\to\DuplicateFileCleaner\out\production\DuplicateFileCleaner
java Main "C:\path\to\directory"
```

### Usage

When you run the program, you'll see an interactive menu:

```
========================================
     DUPLICATE FILE CLEANER
========================================
What would you like to do with duplicate files?
  1. Display duplicate files only
  2. Delete duplicate files permanently
  3. Move duplicate files to Recycle Bin
  0. Exit
```

## Design Decisions

### 1. Two-Phase Duplicate Detection

Files are compared in two phases for efficiency:
1. **Size grouping**: Files are first grouped by size. Files with unique sizes cannot be duplicates.
2. **Hash comparison**: Only files with matching sizes are hashed using SHA-256.

This avoids expensive hash computation for files that clearly aren't duplicates.

### 2. SHA-256 Hashing

SHA-256 was chosen because:
- Extremely low collision probability
- Widely trusted cryptographic standard
- Fast enough for file comparison purposes

### 3. Original File Preservation

The first file found in each duplicate group is always kept as the "original." Only subsequent duplicates are subject to deletion or recycling.

### 4. Recycle Bin Support

Instead of only offering permanent deletion, the tool supports moving files to the Recycle Bin using Java's `Desktop.moveToTrash()` API. This provides a safety net for accidental deletions.

### 5. Confirmation Prompts

Destructive actions (delete/recycle) require explicit user confirmation to prevent accidental data loss.

## Project Structure

```
src/
├── Main.java                 # Entry point, CLI menu
├── DuplicateFileFinder.java  # Core duplicate detection logic
├── FileActionHandler.java    # File deletion/recycle operations
└── HashingAlgorithm/
    └── SHA256Algorithm.java  # SHA-256 hash computation
```

