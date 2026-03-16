package by.yalerikk.task3;

import by.yalerikk.task3.exception.ProjectException;
import by.yalerikk.task3.model.BookReader;
import by.yalerikk.task3.util.LibraryDataLoader;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class Main {
    private static final Logger LOGGER = LogManager.getLogger(Main.class);

    public static void main(String[] args) {
        try {
            LibraryDataLoader.loadData("config.txt");
        } catch (ProjectException e) {
            LOGGER.error("Failed to load data", e);
            return;
        }

        List<BookReader> readers = LibraryDataLoader.getReaders();
        if (readers.isEmpty()) {
            LOGGER.warn("No readers to serve");
            return;
        }

        ExecutorService executor = Executors.newFixedThreadPool(readers.size());

        List<Callable<Void>> tasks = readers.stream()
                .map(reader -> (Callable<Void>) () -> {
                    Thread.currentThread().setName(reader.getName());
                    while (reader.getState() != null) {
                        try {
                            reader.getState().handle(reader);
                        } catch (InterruptedException e) {
                            LOGGER.error("{} interrupted", reader.getName(), e);
                            Thread.currentThread().interrupt();
                            break;
                        } catch (ProjectException e) {
                            LOGGER.error("{} encountered an error", reader.getName(), e);
                            break;
                        }
                    }
                    LOGGER.info("{} finished", reader.getName());
                    return null;
                })
                .toList();

        try {
            executor.invokeAll(tasks);
        } catch (InterruptedException e) {
            LOGGER.error("Main thread interrupted while waiting for tasks", e);
        } finally {
            executor.shutdown();
            try {
                if (!executor.awaitTermination(5, TimeUnit.SECONDS)) {
                    executor.shutdownNow();
                }
            } catch (InterruptedException e) {
                executor.shutdownNow();
            }
        }

        LOGGER.info("All readers served. Exiting.");
    }
}
