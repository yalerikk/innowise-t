package by.yalerikk.task3.reader;

import by.yalerikk.task3.exception.ProjectException;
import java.util.List;

public interface FileReader {
    List<String> readLines(String filePath) throws ProjectException;
}
