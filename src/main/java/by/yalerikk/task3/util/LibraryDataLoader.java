package by.yalerikk.task3.util;

import by.yalerikk.task3.exception.ProjectException;
import by.yalerikk.task3.model.BookCopy;
import by.yalerikk.task3.model.BookReader;
import by.yalerikk.task3.reader.ProjectFileReader;
import by.yalerikk.task3.reader.impl.ProjectFileReaderImpl;
import by.yalerikk.task3.service.Library;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class LibraryDataLoader {
    private static final Logger LOGGER = LogManager.getLogger(LibraryDataLoader.class);
    private static final List<BookReader> readers = new ArrayList<>();

    public static void loadData(String filePath) throws ProjectException {
        ProjectFileReader fileReader = new ProjectFileReaderImpl();
        List<String> lines = fileReader.readLines(filePath);

        String section = "";
        for (String line : lines) {
            String trimmed = line.strip();
            if (trimmed.isBlank() || trimmed.startsWith("#")) {
                continue;
            }
            if (trimmed.equals("BOOKS:")) {
                section = "BOOKS";
                continue;
            }
            if (trimmed.equals("READERS:")) {
                section = "READERS";
                continue;
            }

            if (section.equals("BOOKS")) {
                parseBookLine(trimmed);
            } else if (section.equals("READERS")) {
                parseReaderLine(trimmed);
            } else {
                LOGGER.warn("Ignoring line outside section: {}", trimmed);
            }
        }
    }

    private static void parseBookLine(String line) throws ProjectException {
        String[] parts = line.split("\\s+");
        if (parts.length < 2) {
            throw new ProjectException("Invalid book line: " + line);
        }
        String title = parts[0];
        int count;
        try {
            count = Integer.parseInt(parts[1]);
        } catch (NumberFormatException e) {
            throw new ProjectException("Invalid book count in line: " + line, e);
        }
        for (int i = 0; i < count; i++) {
            Library.getInstance().addBookCopy(new BookCopy(title));
        }
        LOGGER.info("Added {} copies of '{}'", count, title);
    }

    private static void parseReaderLine(String line) throws ProjectException {
        String[] parts = line.split("\\s+");
        if (parts.length < 3) {
            throw new ProjectException("Invalid reader line: " + line);
        }
        String name = parts[0];
        List<String> wantedBooks = Arrays.stream(parts[1].split(","))
                .map(String::strip)
                .collect(Collectors.toList());
        int limit;
        try {
            limit = Integer.parseInt(parts[2]);
        } catch (NumberFormatException e) {
            throw new ProjectException("Invalid reader limit in line: " + line, e);
        }
        BookReader reader = new BookReader(name, wantedBooks, limit);
        readers.add(reader);
        LOGGER.info("Added reader: {} wants {} limit {}", name, wantedBooks, limit);
    }

    public static List<BookReader> getReaders() {
        return readers;
    }
}
