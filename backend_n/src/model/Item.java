package model;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.*;

public abstract class Item implements Serializable {

    private String itemId;
    private String title;
    private String category;
    private ArrayList<String> authors;
    private LocalDate publishDate;
    private boolean isCheckedOut;
    private String publisherName;


    public Item(String title, String category, ArrayList<String> authors, LocalDate publishDate, boolean isCheckedOut, String publisherName) {
        this.itemId = generateUniqueId();
        this.title = title;
        this.category = category;
        this.authors = authors;
        this.publishDate = publishDate;
        this.isCheckedOut = isCheckedOut;
        this.publisherName = publisherName;
    }
    public Item(String title, String category, ArrayList<String> authors, LocalDate publishDate, String publisherName) {
        this.itemId = generateUniqueId();
        this.title = title;
        this.category = category;
        this.authors = authors;
        this.publishDate = publishDate;
        this.publisherName = publisherName;
    }
    private String generateUniqueId() {
        Library lib = DataHandler.loadLibrary();
        String id;
        Random rand = new Random();

        do {
            id = "I"
                    + rand.nextInt(10)
                    + rand.nextInt(10)
                    + rand.nextInt(10)
                    + rand.nextInt(10)
                    + rand.nextInt(10);
        } while (idExists(lib, id));
        return id;
    }


    private boolean idExists(Library lib, String id) {
        if (lib == null) return false;
        for (Item it : lib.getAllItems()) {
            if (it.getItemId().equals(id)) {
                return true;
            }
        }
        return false;
    }

    public String getItemId() { return itemId; }
    public String getTitle() { return title; }
    public String getCategory() { return category; }
    public List<String> getAuthors() {
        return authors != null ? authors : new ArrayList<>();
    }
    public LocalDate getPublishDate() { return publishDate; }
    public boolean getIsCheckedOut() { return isCheckedOut; }
    public String getPublisherName() { return publisherName; }

    public void setIsCheckedOut(boolean isCheckedOut) { this.isCheckedOut = isCheckedOut; }

    public boolean isAnAuthor(String author) {
        for (String a : authors) {
            if (a.toLowerCase().contains(author.toLowerCase())) return true;
        }
        return false;
    }

    @Override
    public String toString() {
        return String.format("%s | %s | %s | %s | Checked Out: %s",
                itemId, title, String.join(", ", authors), publishDate, isCheckedOut);
    }
}
