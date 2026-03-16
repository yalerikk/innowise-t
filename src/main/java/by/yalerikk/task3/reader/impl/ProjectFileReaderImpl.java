package by.yalerikk.task3.reader.impl;

import by.yalerikk.task3.exception.ProjectException;
import by.yalerikk.task3.reader.ProjectFileReader;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.stream.Collectors;

public class ProjectFileReaderImpl implements ProjectFileReader {
    private static final Logger LOGGER = LogManager.getLogger(ProjectFileReaderImpl.class);

    @Override
    public List<String> readLines(String filePath) throws ProjectException {
        LOGGER.info("Reading file: {}", filePath);

        // Try to read from resources
        InputStream inputStream = getClass().getClassLoader().getResourceAsStream(filePath);
        if (inputStream != null) {
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8))) {
                List<String> lines = reader.lines().collect(Collectors.toList());
                LOGGER.info("Read {} lines from resource", lines.size());
                return lines;
            } catch (IOException e) {
                throw new ProjectException("Error reading resource: " + filePath, e);
            }
        }

        // Try to read from file system
        Path path = Paths.get(filePath);
        if (!Files.exists(path)) {
            LOGGER.warn("File not found: {}", filePath);
            throw new ProjectException("File does not exist: " + filePath);
        }

        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            List<String> lines = reader.lines().collect(Collectors.toList());
            LOGGER.info("Read {} lines from file", lines.size());
            return lines;
        } catch (IOException e) {
            throw new ProjectException("Error reading file: " + filePath, e);
        }
    }
}
