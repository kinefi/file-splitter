/*
 * DosyaParcalayici (FileSplitter)
 *
 * Copyright (C) 2006-2026 T. E. KALAYCI
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>.
 */
package filesplitter.utility;

import filesplitter.gui.MainFrame;

import javax.swing.*;
import java.io.*;
import java.nio.channels.FileChannel;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;

public class FileSplitterUtilities {
    public static final String[] SIZE_UNITS = {"B", "KB", "MB", "GB"};
    private static final String CHECKSUM_EXTENSION = ".sha256";
    private static final String LEGACY_CHECKSUM_EXTENSION = ".checksum.txt";
    private static final int BUFFER_SIZE = 64 * 1024; // 64 KB buffer

    private final MainFrame mainFrame;
    private JFileChooser fileChooser;
    private File selectedFile;

    public FileSplitterUtilities(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
    }

    public File getSelectedFile() {
        return selectedFile;
    }

    public void setSelectedFile(File file) {
        this.selectedFile = file;
        if (mainFrame != null && file != null) {
            mainFrame.setSelectedFile(file);
        }
    }

    public void clearSelection() {
        this.selectedFile = null;
    }

    public void selectFile() {
        if (fileChooser == null) {
            fileChooser = new JFileChooser();
        }
        if (fileChooser.showDialog(mainFrame, Messages.getString(Messages.SELECT)) == JFileChooser.APPROVE_OPTION) {
            setSelectedFile(fileChooser.getSelectedFile());
        }
    }

    /**
     * Calculates SHA-256 checksum of a file using streaming buffer (safe for multi-GB files).
     */
    public static String calculateSHA256(Path filePath) throws IOException, NoSuchAlgorithmException {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        try (InputStream is = new BufferedInputStream(Files.newInputStream(filePath), BUFFER_SIZE)) {
            byte[] buffer = new byte[BUFFER_SIZE];
            int bytesRead;
            while ((bytesRead = is.read(buffer)) != -1) {
                digest.update(buffer, 0, bytesRead);
            }
        }
        byte[] hashBytes = digest.digest();
        StringBuilder hex = new StringBuilder(hashBytes.length * 2);
        for (byte b : hashBytes) {
            hex.append(String.format("%02x", b));
        }
        return hex.toString();
    }

    /**
     * Legacy MD5 support for backward compatibility with v1.0 .checksum.txt files.
     */
    public static String calculateMD5(Path filePath) throws IOException, NoSuchAlgorithmException {
        MessageDigest digest = MessageDigest.getInstance("MD5");
        try (InputStream is = new BufferedInputStream(Files.newInputStream(filePath), BUFFER_SIZE)) {
            byte[] buffer = new byte[BUFFER_SIZE];
            int bytesRead;
            while ((bytesRead = is.read(buffer)) != -1) {
                digest.update(buffer, 0, bytesRead);
            }
        }
        byte[] hashBytes = digest.digest();
        StringBuilder hex = new StringBuilder(hashBytes.length * 2);
        for (byte b : hashBytes) {
            hex.append(String.format("%02x", b));
        }
        return hex.toString();
    }

    /**
     * Parses size value and unit (binary IEC 1024-based or decimal? Uses standard 1024 binary units).
     */
    public static long calculateSizeInBytes(String sizeText, String unit) {
        if (sizeText == null || sizeText.trim().isEmpty()) {
            throw new IllegalArgumentException("Size cannot be empty");
        }
        double value = Double.parseDouble(sizeText.trim().replace(',', '.'));
        if (value <= 0) {
            throw new IllegalArgumentException("Size must be positive");
        }

        long multiplier = 1L;
        if (SIZE_UNITS[1].equals(unit)) {
            multiplier = 1024L;
        } else if (SIZE_UNITS[2].equals(unit)) {
            multiplier = 1024L * 1024L;
        } else if (SIZE_UNITS[3].equals(unit)) {
            multiplier = 1024L * 1024L * 1024L;
        } else if (!SIZE_UNITS[0].equals(unit)) {
            throw new IllegalArgumentException("Unsupported unit: " + unit);
        }

        return Math.round(value * multiplier);
    }

    public static String formatHumanReadableSize(long bytes) {
        if (bytes < 1024) {
            return bytes + " B";
        }
        String[] units = {"KB", "MB", "GB", "TB"};
        int unitIndex = -1;
        double size = bytes;
        while (size >= 1024 && unitIndex < units.length - 1) {
            size /= 1024.0;
            unitIndex++;
        }
        return new DecimalFormat("#,##0.##").format(size) + " " + units[unitIndex];
    }

    public static int parsePartExtension(String fileName) {
        int dotPos = fileName.lastIndexOf('.');
        if (dotPos < 0 || dotPos == fileName.length() - 1) {
            return -1;
        }
        String ext = fileName.substring(dotPos + 1);
        for (int i = 0; i < ext.length(); i++) {
            if (!Character.isDigit(ext.charAt(i))) {
                return -1;
            }
        }
        try {
            return Integer.parseInt(ext);
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    public static String getBaseFileName(String fileName) {
        int dotPos = fileName.lastIndexOf('.');
        return (dotPos > 0) ? fileName.substring(0, dotPos) : null;
    }

    public static String formatPartExtension(int index, int digits) {
        return String.format(".%0" + Math.max(3, digits) + "d", index);
    }

    /**
     * Core split routine separated from Swing UI for testability and background execution.
     */
    public static List<File> splitFile(File sourceFile, long chunkSizeBytes, ProgressListener listener) throws IOException {
        if (sourceFile == null || !sourceFile.isFile()) {
            throw new FileNotFoundException("Source file does not exist.");
        }
        long totalSize = sourceFile.length();
        if (chunkSizeBytes <= 0 || totalSize <= chunkSizeBytes) {
            throw new IllegalArgumentException("Chunk size must be positive and smaller than file size.");
        }

        long partCountLong = (totalSize + chunkSizeBytes - 1) / chunkSizeBytes;
        int digits = Math.max(3, String.valueOf(partCountLong).length());
        List<File> createdParts = new ArrayList<>();

        // Pre-check if any target file already exists
        for (int i = 0; i < partCountLong; i++) {
            File targetPart = new File(sourceFile.getAbsolutePath() + formatPartExtension(i, digits));
            if (targetPart.exists()) {
                throw new IOException(targetPart.getAbsolutePath() + Messages.getString(Messages.OVERWRITE));
            }
        }

        try (FileChannel inChannel = FileChannel.open(sourceFile.toPath(), StandardOpenOption.READ)) {
            long position = 0;
            int partIndex = 0;

            while (position < totalSize) {
                long bytesToTransfer = Math.min(chunkSizeBytes, totalSize - position);
                File partFile = new File(sourceFile.getAbsolutePath() + formatPartExtension(partIndex, digits));

                if (listener != null) {
                    listener.onMessage(partFile.getName() + Messages.getString(Messages.CREATING));
                }

                try (FileChannel outChannel = FileChannel.open(
                        partFile.toPath(),
                        StandardOpenOption.CREATE_NEW,
                        StandardOpenOption.WRITE)) {

                    long transferredInPart = 0;
                    while (transferredInPart < bytesToTransfer) {
                        long count = inChannel.transferTo(
                                position + transferredInPart,
                                bytesToTransfer - transferredInPart,
                                outChannel);
                        if (count <= 0) {
                            break;
                        }
                        transferredInPart += count;
                        if (listener != null) {
                            int percent = (int) (((position + transferredInPart) * 100) / totalSize);
                            listener.onProgress(percent);
                        }
                    }
                }

                createdParts.add(partFile);
                position += bytesToTransfer;
                partIndex++;
            }
        }

        return createdParts;
    }

    /**
     * Core join routine separated from Swing UI for testability and background execution.
     */
    public static File joinFiles(File firstPartFile, boolean deleteParts, ProgressListener listener) throws IOException {
        if (firstPartFile == null || !firstPartFile.isFile()) {
            throw new FileNotFoundException("Part file does not exist.");
        }

        int partNumber = parsePartExtension(firstPartFile.getName());
        if (partNumber < 0) {
            throw new IllegalArgumentException(Messages.getString(Messages.PART_ERROR));
        }

        String baseName = getBaseFileName(firstPartFile.getName());
        if (baseName == null || baseName.isEmpty()) {
            throw new IllegalArgumentException(Messages.getString(Messages.PART_ERROR));
        }

        String extString = firstPartFile.getName().substring(firstPartFile.getName().lastIndexOf('.') + 1);
        int digits = Math.max(3, extString.length());

        File parentDir = firstPartFile.getParentFile();
        File outputFile = new File(parentDir, baseName);

        if (outputFile.exists()) {
            throw new IOException(Messages.getString(Messages.FILE_EXISTS_ERROR) + outputFile.getAbsolutePath());
        }

        // Discover all sequential parts first to calculate accurate progress
        List<File> parts = new ArrayList<>();
        int currentIdx = partNumber;
        long totalBytes = 0;
        while (true) {
            File part = (currentIdx == partNumber)
                    ? firstPartFile
                    : new File(parentDir, baseName + formatPartExtension(currentIdx, digits));
            if (!part.exists() || !part.isFile()) {
                break;
            }
            parts.add(part);
            totalBytes += part.length();
            currentIdx++;
        }

        long processedBytes = 0;
        try (FileChannel outChannel = FileChannel.open(
                outputFile.toPath(),
                StandardOpenOption.CREATE_NEW,
                StandardOpenOption.WRITE)) {

            for (File part : parts) {
                if (listener != null) {
                    listener.onMessage(part.getName() + Messages.getString(Messages.FILE_ADDING));
                }
                try (FileChannel inChannel = FileChannel.open(part.toPath(), StandardOpenOption.READ)) {
                    long partSize = inChannel.size();
                    long transferred = 0;
                    while (transferred < partSize) {
                        long count = inChannel.transferTo(transferred, partSize - transferred, outChannel);
                        if (count <= 0) {
                            break;
                        }
                        transferred += count;
                        processedBytes += count;
                        if (listener != null && totalBytes > 0) {
                            int percent = (int) ((processedBytes * 100) / totalBytes);
                            listener.onProgress(percent);
                        }
                    }
                }
            }
        }

        if (deleteParts) {
            for (File part : parts) {
                if (part.delete() && listener != null) {
                    listener.onMessage(Messages.getString(Messages.DELETED_FILE) + part.getName());
                }
            }
        }

        return outputFile;
    }

    public void splitAsync(String expectedSizeText, String sizeType) {
        if (selectedFile == null || !selectedFile.exists()) {
            JOptionPane.showMessageDialog(mainFrame, Messages.getString(Messages.NO_FILE_SELECTED));
            return;
        }
        if (expectedSizeText == null || expectedSizeText.trim().isEmpty()) {
            JOptionPane.showMessageDialog(mainFrame, Messages.getString(Messages.SIZE_WARNING));
            return;
        }

        final long sizeLimit;
        try {
            sizeLimit = calculateSizeInBytes(expectedSizeText, sizeType);
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(mainFrame, Messages.getString(Messages.INVALID_SIZE_WARNING));
            return;
        }

        if (selectedFile.length() <= sizeLimit) {
            JOptionPane.showMessageDialog(mainFrame, Messages.getString(Messages.LIMIT_ERROR));
            return;
        }

        final File targetSource = selectedFile;
        mainFrame.operationStarted(Messages.getString(Messages.SPLITTING));
        mainFrame.notify(Messages.getString(Messages.FILE_SIZE) + targetSource.length());

        long fileCount = (targetSource.length() + sizeLimit - 1) / sizeLimit;
        mainFrame.notify(Messages.getString(Messages.FILE_COUNT) + fileCount);

        SwingWorker<Void, String> worker = new SwingWorker<>() {
            @Override
            protected Void doInBackground() throws Exception {
                splitFile(targetSource, sizeLimit, new ProgressListener() {
                    @Override
                    public void onProgress(int percentage) {
                        setProgress(Math.min(100, Math.max(0, percentage)));
                    }

                    @Override
                    public void onMessage(String message) {
                        publish(message);
                    }
                });

                String checksum = calculateSHA256(targetSource.toPath());
                publish("SHA-256: " + checksum);
                Path checksumPath = Path.of(targetSource.getAbsolutePath() + CHECKSUM_EXTENSION);
                Files.writeString(checksumPath, checksum, StandardCharsets.UTF_8);
                publish(Messages.getString(Messages.CHECKSUM_CREATED) + checksumPath);
                return null;
            }

            @Override
            protected void process(List<String> chunks) {
                for (String msg : chunks) {
                    mainFrame.notify(msg);
                }
            }

            @Override
            protected void done() {
                try {
                    get();
                } catch (Exception e) {
                    Throwable cause = (e.getCause() != null) ? e.getCause() : e;
                    JOptionPane.showMessageDialog(mainFrame, Messages.getString(Messages.ERROR) + cause.getMessage());
                    mainFrame.notify(Messages.getString(Messages.ERROR) + cause.getMessage());
                } finally {
                    mainFrame.operationFinished(Messages.getString(Messages.SPLITTING));
                }
            }
        };

        worker.addPropertyChangeListener(evt -> {
            if ("progress".equals(evt.getPropertyName())) {
                mainFrame.setProgress((Integer) evt.getNewValue());
            }
        });
        worker.execute();
    }

    public void joinAsync() {
        if (selectedFile == null || !selectedFile.exists()) {
            JOptionPane.showMessageDialog(mainFrame, Messages.getString(Messages.NO_FILE_SELECTED));
            return;
        }

        if (parsePartExtension(selectedFile.getName()) < 0) {
            JOptionPane.showMessageDialog(mainFrame, Messages.getString(Messages.PART_ERROR));
            return;
        }

        boolean deleteParts = JOptionPane.showConfirmDialog(
                mainFrame,
                Messages.getString(Messages.DELETE_PARTS_PROMPT),
                Messages.getString(Messages.JOIN),
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;

        final File firstPart = selectedFile;
        mainFrame.operationStarted(Messages.getString(Messages.JOINING));

        SwingWorker<Void, String> worker = new SwingWorker<>() {
            @Override
            protected Void doInBackground() throws Exception {
                File joinedFile = joinFiles(firstPart, deleteParts, new ProgressListener() {
                    @Override
                    public void onProgress(int percentage) {
                        setProgress(Math.min(100, Math.max(0, percentage)));
                    }

                    @Override
                    public void onMessage(String message) {
                        publish(message);
                    }
                });

                // Verify SHA-256 first, fallback to legacy MD5 (.checksum.txt)
                Path sha256Path = Path.of(joinedFile.getAbsolutePath() + CHECKSUM_EXTENSION);
                Path legacyMd5Path = Path.of(joinedFile.getAbsolutePath() + LEGACY_CHECKSUM_EXTENSION);

                if (Files.exists(sha256Path)) {
                    String expected = Files.readString(sha256Path, StandardCharsets.UTF_8).trim();
                    String actual = calculateSHA256(joinedFile.toPath());
                    if (expected.equalsIgnoreCase(actual)) {
                        publish(Messages.getString(Messages.CHECKSUM_OK));
                        if (deleteParts && Files.deleteIfExists(sha256Path)) {
                            publish(Messages.getString(Messages.DELETED_FILE) + sha256Path.getFileName());
                        }
                    } else {
                        publish(Messages.getString(Messages.CHECKSUM_ERROR) + expected + " | " + actual);
                    }
                } else if (Files.exists(legacyMd5Path)) {
                    String expected = Files.readString(legacyMd5Path, StandardCharsets.UTF_8).trim();
                    String actual = calculateMD5(joinedFile.toPath());
                    if (expected.equalsIgnoreCase(actual)) {
                        publish(Messages.getString(Messages.CHECKSUM_OK) + " (MD5)");
                        if (deleteParts && Files.deleteIfExists(legacyMd5Path)) {
                            publish(Messages.getString(Messages.DELETED_FILE) + legacyMd5Path.getFileName());
                        }
                    } else {
                        publish(Messages.getString(Messages.CHECKSUM_ERROR) + expected + " | " + actual);
                    }
                } else {
                    publish(Messages.getString(Messages.CHECKSUM_MISSING));
                }

                return null;
            }

            @Override
            protected void process(List<String> chunks) {
                for (String msg : chunks) {
                    mainFrame.notify(msg);
                }
            }

            @Override
            protected void done() {
                try {
                    get();
                } catch (Exception e) {
                    Throwable cause = (e.getCause() != null) ? e.getCause() : e;
                    JOptionPane.showMessageDialog(mainFrame, Messages.getString(Messages.ERROR) + cause.getMessage());
                    mainFrame.notify(Messages.getString(Messages.ERROR) + cause.getMessage());
                } finally {
                    mainFrame.operationFinished(Messages.getString(Messages.JOINING));
                }
            }
        };

        worker.addPropertyChangeListener(evt -> {
            if ("progress".equals(evt.getPropertyName())) {
                mainFrame.setProgress((Integer) evt.getNewValue());
            }
        });
        worker.execute();
    }

    public interface ProgressListener {
        void onProgress(int percentage);
        void onMessage(String message);
    }
}
