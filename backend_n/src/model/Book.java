package model;

import java.time.LocalDate;
import java.util.ArrayList;

public class Book extends Item {
    private int numberOfPages;

    public Book(String title, String category, ArrayList<String> authors, LocalDate publishDate,
                String publisherName, int numberOfPages) {
        super(title, category, authors, publishDate, publisherName);
        this.numberOfPages = numberOfPages;
    }

    public int getNumberOfPages() { return numberOfPages; }
    public void setNumberOfPages(int numberOfPages) { this.numberOfPages = numberOfPages; }
    @Override
    public String toString() {
        return "Book: " + super.toString() +  " | Pages: " + numberOfPages;
    }
}
