package by.yalerikk.task3.model;

import by.yalerikk.task3.exception.ProjectException;

public interface ReaderState {
    void handle(BookReader reader) throws ProjectException, InterruptedException;
}
