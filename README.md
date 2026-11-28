# FileSplitter

[![GitHub Pages Deploy](https://github.com/kinefi/file-splitter/actions/workflows/deploy.yml/badge.svg)](https://kinefi.github.io/file-splitter/)

**FileSplitter** (*Dosya Parçalayıcı*) is a lightweight, cross-platform Java desktop utility designed to split large files into smaller, portable chunks and seamlessly rejoin them with **SHA-256** cryptographic integrity verification.

Originally created in **2006** for personal use, updated with checksum verification in **2016**, and modernized in **2026** with non-blocking asynchronous I/O, drag-and-drop support, responsive Swing UI, and automated JUnit 5 tests.

---

## ✨ Key Features

- **Fast NIO File Transfer:** Uses `java.nio.channels.FileChannel` with full loop-transfer guarantees (`transferTo`) to handle multi-gigabyte files reliably without high memory consumption.
- **Cryptographic Integrity Verification:** Automatically generates a `.sha256` checksum file upon splitting and verifies the reconstructed file upon joining (with backward compatibility for legacy v1.0 `.checksum.txt` MD5 files).
- **Non-Blocking Responsive UI:** File operations run asynchronously via `SwingWorker` with real-time progress bar updates (`JProgressBar`) and detailed activity logs—preventing UI freezes on large files.
- **Drag & Drop Support:** Drag any file directly onto the application window to select it for splitting or joining.
- **Bilingual Interface (EN / TR):** Automatic system locale detection with instant runtime switching between **English** and **Turkish** (`messages_en.properties` / `messages_tr.properties`).
- **Safe Overwrite Protection:** Prevents accidental data loss by checking existing target or part files before writing, and offers optional cleanup of part files after successful joining.

---

## 🛠️ Requirements

- **Java Development Kit (JDK):** Java 11 or higher
- **Apache Maven:** 3.6+

---

## 🚀 Building and Running

### 1. Clone the Repository
```bash
git clone https://github.com/kinefi/file-splitter.git
cd file-splitter
```

### 2. Run Unit Tests & Build Executable JAR
```bash
mvn clean package
```
This compiles the source code, runs the JUnit 5 test suite, and generates an executable JAR at `target/FileSplitter-2.0.0.jar`.

### 3. Launch the Application
```bash
java -jar target/FileSplitter-2.0.0.jar
```

---

## 📖 How to Use

### Splitting a File
1. Click **Select File** (or drag and drop the file onto the window).
2. Enter the desired **Chunk Size** and choose the unit (`B`, `KB`, `MB`, or `GB`).
3. Click **Split**.
4. The application creates numbered parts (`.000`, `.001`, `.002`, ...) alongside a `<filename>.sha256` checksum file in the same directory.

### Joining Files
1. Click **Select File** (or drag and drop) and choose the **first part** (e.g., `archive.zip.000`).
2. Click **Join** and confirm whether you want to automatically delete the part files after a successful merge.
3. FileSplitter reconstructs the original file and verifies its hash against the `.sha256` (or legacy `.checksum.txt`) file.

---

## 📂 Project Structure

```text
FileSplitter/
├── pom.xml                                                 # Maven configuration & dependencies
├── README.md                                               # Project documentation
├── LICENSE                                                 # GNU GPL v3.0 license
└── src/
    ├── main/
    │   ├── java/filesplitter/
    │   │   ├── gui/
    │   │   │   └── MainFrame.java                          # Responsive Swing GUI & Drag-and-Drop
    │   │   └── utility/
    │   │       ├── FileSplitterUtilities.java              # Core NIO split/join, SHA-256 & SwingWorker
    │   │       └── Messages.java                           # UTF-8 ResourceBundle localization manager
    │   └── resources/
    │       ├── messages_en.properties                      # English UI strings
    │       └── messages_tr.properties                      # Turkish UI strings
    └── test/
        └── java/filesplitter/utility/
            └── FileSplitterUtilitiesTest.java              # JUnit 5 unit & integration tests
```

---

## 📄 License

This program is free software: you can redistribute it and/or modify it under the terms of the **GNU General Public License** as published by the Free Software Foundation, either version 3 of the License, or (at your option) any later version.

This program is distributed in the hope that it will be useful, but **WITHOUT ANY WARRANTY**; without even the implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the [LICENSE](./LICENSE) file for more details.
