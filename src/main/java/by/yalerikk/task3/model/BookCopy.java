package by.yalerikk.task3.model;

public class BookCopy {
    private final String title;
    private boolean borrowed;

    public BookCopy(String title) {
        this.title = title;
        this.borrowed = false;
    }

    public String getTitle() {
        return title;
    }

    public boolean isBorrowed() {
        return borrowed;
    }

    public void setBorrowed(boolean borrowed) {
        this.borrowed = borrowed;
    }
}
