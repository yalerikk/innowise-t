package by.yalerikk.task3.service;

import by.yalerikk.task3.model.BookCopy;
import by.yalerikk.task3.model.BookReader;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

public class Library {
    private static final Logger LOGGER = LogManager.getLogger(Library.class);

    private static class Holder {
        static final Library INSTANCE = new Library();
    }

    public static Library getInstance() {
        return Holder.INSTANCE;
    }

    private final Map<String, List<BookCopy>> booksByTitle;
    private final Lock lock;
    private final Condition bookAvailable;

    private Library() {
        booksByTitle = new HashMap<>();
        lock = new ReentrantLock();
        bookAvailable = lock.newCondition();
    }

    public void addBookCopy(BookCopy copy) {
        lock.lock();
        try {
            booksByTitle.computeIfAbsent(copy.getTitle(), k -> new ArrayList<>()).add(copy);
            LOGGER.debug("Added copy of '{}'", copy.getTitle());
        } finally {
            lock.unlock();
        }
    }

    public boolean borrowBooks(BookReader reader, List<String> titles) throws InterruptedException {
        lock.lock();
        try {
            if (titles.size() > reader.getLimit()) {
                LOGGER.error("Reader {} requested {} books but limit is {}", reader.getName(), titles.size(), reader.getLimit());
                return false;
            }
            while (!areAllAvailable(titles)) {
                LOGGER.info("{} waiting for books to become available", reader.getName());
                bookAvailable.await();
            }
            List<BookCopy> borrowed = new ArrayList<>();
            for (String title : titles) {
                BookCopy copy = findAvailableCopy(title);
                copy.setBorrowed(true);
                borrowed.add(copy);
            }
            reader.setBorrowedCopies(borrowed);
            LOGGER.info("{} borrowed books: {}", reader.getName(), titles);
            return true;
        } finally {
            lock.unlock();
        }
    }

    public void returnBooks(BookReader reader, List<BookCopy> copies) {
        lock.lock();
        try {
            for (BookCopy copy : copies) {
                copy.setBorrowed(false);
            }
            reader.setBorrowedCopies(new ArrayList<>());
            LOGGER.info("{} returned books", reader.getName());
            bookAvailable.signalAll();
        } finally {
            lock.unlock();
        }
    }

    private boolean areAllAvailable(List<String> titles) {
        for (String title : titles) {
            List<BookCopy> copies = booksByTitle.get(title);
            if (copies == null) return false;
            boolean available = copies.stream().anyMatch(c -> !c.isBorrowed());
            if (!available) return false;
        }
        return true;
    }

    private BookCopy findAvailableCopy(String title) {
        return booksByTitle.get(title).stream()
                .filter(c -> !c.isBorrowed())
                .findFirst()
                .orElse(null);
    }
}
