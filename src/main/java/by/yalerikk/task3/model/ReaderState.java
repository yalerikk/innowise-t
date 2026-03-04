package by.yalerikk.task3.model;

import by.yalerikk.task3.exception.ProjectException;

public interface ReaderState {
    void handle(Reader reader) throws ProjectException, InterruptedException;
}
