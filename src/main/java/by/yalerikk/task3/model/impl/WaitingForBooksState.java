package by.yalerikk.task3.model.impl;

import by.yalerikk.task3.exception.ProjectException;
import by.yalerikk.task3.model.BookReader;
import by.yalerikk.task3.model.ReaderState;
import by.yalerikk.task3.service.Library;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class WaitingForBooksState implements ReaderState {
    private static final Logger LOGGER = LogManager.getLogger(WaitingForBooksState.class);

    @Override
    public void handle(BookReader reader) throws ProjectException, InterruptedException {
        Library library = Library.getInstance();
        LOGGER.info("{} waiting for books: {}", reader.getName(), reader.getWantedBooks());
        boolean success = library.borrowBooks(reader, reader.getWantedBooks());
        if (success) {
            LOGGER.info("{} got all books", reader.getName());
            reader.setState(new ReadingState());
        } else {
            LOGGER.error("{} cannot borrow books (limit or missing books)", reader.getName());
            reader.setState(null);
        }
    }
}
