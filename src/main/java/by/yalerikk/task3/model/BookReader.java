package by.yalerikk.task3.model;

import by.yalerikk.task3.model.impl.WaitingForBooksState;

import java.util.ArrayList;
import java.util.List;

public class BookReader {
    private final String name;
    private final List<String> wantedBooks;
    private final int limit;
    private List<BookCopy> borrowedCopies;
    private ReaderState state;

    public BookReader(String name, List<String> wantedBooks, int limit) {
        this.name = name;
        this.wantedBooks = wantedBooks;
        this.limit = limit;
        this.borrowedCopies = new ArrayList<>();
        this.state = new WaitingForBooksState();
    }

    public String getName() {
        return name;
    }

    public List<String> getWantedBooks() {
        return wantedBooks;
    }

    public int getLimit() {
        return limit;
    }

    public List<BookCopy> getBorrowedCopies() {
        return borrowedCopies;
    }

    public void setBorrowedCopies(List<BookCopy> borrowedCopies) {
        this.borrowedCopies = borrowedCopies;
    }

    public ReaderState getState() {
        return state;
    }

    public void setState(ReaderState state) {
        this.state = state;
    }
}
