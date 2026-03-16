package by.yalerikk.task3.model.impl;

import by.yalerikk.task3.exception.ProjectException;
import by.yalerikk.task3.model.BookReader;
import by.yalerikk.task3.model.ReaderState;
import by.yalerikk.task3.service.Library;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ReturningState implements ReaderState {
    private static final Logger LOGGER = LogManager.getLogger(ReturningState.class);

    @Override
    public void handle(BookReader reader) throws ProjectException, InterruptedException {
        Library library = Library.getInstance();
        LOGGER.info("{} returning books", reader.getName());
        library.returnBooks(reader, reader.getBorrowedCopies());
        LOGGER.info("{} returned books", reader.getName());
        reader.setState(null);
    }
}
