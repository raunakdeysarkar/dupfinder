import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

public class DupFinder {
    public static void main(String[] args) throws IOException {
        Path folderPath = Path.of(args.length > 0 ? args[0] : ".");
        Map<Long, List<Path>> sizeMap = new HashMap<>();

        try (Stream<Path> paths = Files.walk(folderPath)) {
            paths.filter(Files::isRegularFile).forEach(file -> {
                try {
                    long size = Files.size(file);
                    sizeMap.computeIfAbsent(size, k -> new ArrayList<>()).add(file);
                } catch (IOException e) {
                    System.err.println("Skipping unreadable file: " + file);
                }
            });
        }

        Map<String, List<Path>> hashMap = new HashMap<>();

        for (Map.Entry<Long, List<Path>> entry : sizeMap.entrySet()) {
            if (entry.getValue().size() > 1) {
                for (Path file : entry.getValue()) {
                    try {
                        String hash = getSha256(file);
                        hashMap.computeIfAbsent(hash, k -> new ArrayList<>()).add(file);
                    } catch (IOException e) {
                        System.err.println("Skipping unreadable file: " + file);
                    }
                }
            }
        }

        for (Map.Entry<String, List<Path>> entry : hashMap.entrySet()) {
            if (entry.getValue().size() > 1) {
                System.out.println("Duplicate files (" + entry.getKey() + "): " + entry.getValue());
            }
        }
    }

    private static String getSha256(Path file) throws IOException {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashBytes = digest.digest(Files.readAllBytes(file));
            return HexFormat.of().formatHex(hashBytes);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
    }
}