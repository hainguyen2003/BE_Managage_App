package org.exammanagement.util;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

public class FileUtil {
    private static final String UPLOAD_DIR = "uploads/";

    public static String saveFile(byte[] fileData, String fileName) throws IOException {
        Path directory = Paths.get(UPLOAD_DIR);
        if (!Files.exists(directory)) {
            Files.createDirectories(directory);
        }
        Path filePath = directory.resolve(fileName);
        Files.write(filePath, fileData);
        return filePath.toString();
    }

    public static byte[] loadFile(String fileName) throws IOException {
        Path filePath = Paths.get(UPLOAD_DIR, fileName);
        return Files.readAllBytes(filePath);
    }

    public static List<String> listFiles() {
        File folder = new File(UPLOAD_DIR);
        if (!folder.exists() || !folder.isDirectory()) {
            return List.of();
        }
        return List.of(folder.list());
    }
}
