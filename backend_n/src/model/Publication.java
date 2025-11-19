package model;

import java.time.LocalDate;
import java.util.ArrayList;

public class Publication extends Item {

    public Publication(String title,
                       String category,
                       ArrayList<String> authors,
                       LocalDate publishDate,
                       String publisherName) {

        super(title, category, authors, publishDate, publisherName);
    }

    @Override
    public String toString() {
        return "Publication: " +
                getItemId() + " | " +
                getTitle() + " | " +
                String.join(", ", getAuthors()) + " | " +
                getPublishDate() + " | " +
                getPublisherName();
    }
}
