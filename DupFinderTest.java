import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.io.*;
import java.nio.file.*;

public class DupFinderTest {

    String run(Path dir) throws Exception {
        var out = new ByteArrayOutputStream();
        System.setOut(new PrintStream(out));
        DupFinder.main(new String[]{dir.toString()});
        return out.toString();
    }

    @Test
    void testDuplicatesAndEmptyFiles(@TempDir Path dir) throws Exception {
        Files.writeString(dir.resolve("a.txt"), "hello");
        Files.writeString(dir.resolve("b.txt"), "hello");
        Files.writeString(dir.resolve("e1.txt"), "");
        Files.writeString(dir.resolve("e2.txt"), "");

        String result = run(dir);
        assertTrue(result.contains("a.txt") && result.contains("b.txt"));
        assertTrue(result.contains("e1.txt") && result.contains("e2.txt"));
    }

    @Test
    void testSameSizeAndSymlinks(@TempDir Path dir) throws Exception {
        Files.writeString(dir.resolve("f1.txt"), "12345");
        Files.writeString(dir.resolve("f2.txt"), "abcde");
        Files.createSymbolicLink(dir.resolve("loop"), dir);

        assertEquals("", run(dir).trim());
    }
}