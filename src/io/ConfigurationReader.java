package io;

import java.io.BufferedReader;
import java.nio.file.Files;
import java.nio.file.Path;

public class ConfigurationReader {
    public void read(Path filePath) {
        try (BufferedReader br = Files.newBufferedReader(filePath)) {
            String line;
            while ((line = br.readLine()) != null) {
                System.out.println(line);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
