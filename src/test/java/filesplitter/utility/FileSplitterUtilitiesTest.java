package filesplitter.utility;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class FileSplitterUtilitiesTest {

    @TempDir
    Path tempDir;

    @Test
    void testCalculateSizeInBytes() {
        assertEquals(500L, FileSplitterUtilities.calculateSizeInBytes("500", "B"));
        assertEquals(2048L, FileSplitterUtilities.calculateSizeInBytes("2", "KB"));
        assertEquals(1024L * 1024L, FileSplitterUtilities.calculateSizeInBytes("1", "MB"));
        assertEquals(1024L * 1024L * 1024L, FileSplitterUtilities.calculateSizeInBytes("1", "GB"));
        assertEquals(1536L, FileSplitterUtilities.calculateSizeInBytes("1.5", "KB"));

        assertThrows(IllegalArgumentException.class, () -> FileSplitterUtilities.calculateSizeInBytes("0", "MB"));
        assertThrows(IllegalArgumentException.class, () -> FileSplitterUtilities.calculateSizeInBytes("-5", "MB"));
        assertThrows(IllegalArgumentException.class, () -> FileSplitterUtilities.calculateSizeInBytes("", "MB"));
    }

    @Test
    void testParsePartExtension() {
        assertEquals(0, FileSplitterUtilities.parsePartExtension("archive.zip.000"));
        assertEquals(12, FileSplitterUtilities.parsePartExtension("video.mp4.012"));
        assertEquals(-1, FileSplitterUtilities.parsePartExtension("document.pdf"));
        assertEquals(-1, FileSplitterUtilities.parsePartExtension("noextension"));
    }

    @Test
    void testSplitAndJoinIntegrity() throws Exception {
        // Create 250 KB random file
        Path original = tempDir.resolve("sample.bin");
        byte[] data = new byte[250 * 1024];
        new Random(42).nextBytes(data);
        Files.write(original, data);

        String originalSha256 = FileSplitterUtilities.calculateSHA256(original);

        // Split into 100 KB parts -> expects 3 parts (.000, .001, .002)
        List<File> parts = FileSplitterUtilities.splitFile(original.toFile(), 100 * 1024, null);
        assertEquals(3, parts.size());
        assertEquals("sample.bin.000", parts.get(0).getName());
        assertEquals("sample.bin.001", parts.get(1).getName());
        assertEquals("sample.bin.002", parts.get(2).getName());

        // Delete original before rejoining
        Files.delete(original);
        assertFalse(Files.exists(original));

        // Join parts back
        File joined = FileSplitterUtilities.joinFiles(parts.get(0), true, null);
        assertTrue(joined.exists());
        assertEquals(originalSha256, FileSplitterUtilities.calculateSHA256(joined.toPath()));

        // Verify parts were deleted
        for (File part : parts) {
            assertFalse(part.exists());
        }
    }
}
