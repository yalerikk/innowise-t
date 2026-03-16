package by.yalerikk.task3.reader;

import by.yalerikk.task3.exception.ProjectException;
import java.util.List;

public interface ProjectFileReader {
    List<String> readLines(String filePath) throws ProjectException;
}
