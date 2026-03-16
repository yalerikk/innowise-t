package by.yalerikk.task3.model.impl;

import by.yalerikk.task3.model.BookReader;
import by.yalerikk.task3.model.ReaderState;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.concurrent.TimeUnit;

public class ReadingState implements ReaderState {
    private static final Logger LOGGER = LogManager.getLogger(ReadingState.class);

    @Override
    public void handle(BookReader reader) throws InterruptedException {
        LOGGER.info("{} is reading...", reader.getName());
        TimeUnit.SECONDS.sleep(2);
        LOGGER.info("{} finished reading", reader.getName());
        reader.setState(new ReturningState());
    }
}
