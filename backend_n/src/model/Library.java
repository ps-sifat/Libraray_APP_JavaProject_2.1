package model;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Library implements Serializable {
    private static final long serialVersionUID = 1L;
    private ArrayList<Item> items = new ArrayList<>();
    private ArrayList<Member> members = new ArrayList<>();
    private ArrayList<CheckOutRecord> checkOutRecords = new ArrayList<>();
    private Member loggedInMember = null;

    public Library() {}

    public void addItem(Item item) {
        this.items.add(item);
    }

    public String addBook(String title, String category, ArrayList<String> authors, LocalDate publishDate,
                          String publisherName, int numberOfPages) {
        Book book = new Book(title, category, authors, publishDate, publisherName, numberOfPages);
        this.addItem(book);
        return book.getItemId();
    }

    public String addPublication(String title, String category, ArrayList<String> authors, LocalDate publishDate,
                                 String publisherName) {
        Publication pub = new Publication(title, category, authors, publishDate, publisherName);
        this.addItem(pub);
        return pub.getItemId();
    }

    public Item findItem(String itemId) throws InvalidItemException {
        for(Item it : this.items) {
            if (it.getItemId().equals(itemId)) {
                return it;
            }
        }
        throw new InvalidItemException(itemId);
    }

    public ArrayList<Item> findItems(String title, String author) {
        ArrayList<Item> res = new ArrayList<>();
        for(Item it : this.items) {
            if (it.getTitle().toLowerCase().contains(title.toLowerCase()) &&
                    it.isAnAuthor(author)) {
                res.add(it);
            }
        }
        return res.isEmpty() ? null : res;
    }

    public void addMember(String name, String id) {
        this.members.add(new Member(name, id));
    }

    public Member findMember(String id) {
        for(Member m : this.members) {
            if (m.getMemberId().equals(id)) { return m; }
        }
        return null;
    }

    public List<Member> getMembers() { return this.members; }
    public ArrayList<Item> getAllItems() { return items; }
    public ArrayList<Book> getAllBooks() {
        ArrayList<Book> books = new ArrayList<>();
        for(Item item : this.items) {
            if (item instanceof Book) books.add((Book)item);
        }
        return books;
    }

    public ArrayList<Publication> getAllPublications() {
        ArrayList<Publication> publications = new ArrayList<>();
        for(Item item : this.items) {
            if (item instanceof Publication) publications.add((Publication)item);
        }
        return publications;
    }

    public void loginMember(String memberId) throws InvalidMemberException {
        Member m = this.findMember(memberId);
        if (m == null) throw new InvalidMemberException(memberId);
        this.loggedInMember = m;
    }

    public void logoutMember() { this.loggedInMember = null; }

    public Member getLoggedInMember() { return this.loggedInMember; }

    public void checkOut(String itemId, String memberId) throws InvalidItemException, CheckedOutException {
               Item it = findItem(itemId);
        Member m = findMember(memberId);
        if(m == null) throw new CheckedOutException("Invalid member id or item id");

        if(it.getIsCheckedOut()) throw new CheckedOutException(itemId, it.getTitle());

        it.setIsCheckedOut(true);


        CheckOutRecord rec = new CheckOutRecord(m.getMemberId(), m.getName(), it.getItemId(), it.getTitle());
        checkOutRecords.add(rec);
    }

    public void checkOut(String itemId) throws InvalidItemException, CheckedOutException {
        if(loggedInMember != null) checkOut(itemId, loggedInMember.getMemberId());
    }


    public void checkIn(String itemId) throws InvalidItemException, CheckedOutException {
        Item it = findItem(itemId);
        if(!it.getIsCheckedOut()) throw new CheckedOutException("Item is not checked out");

        CheckOutRecord rec = findActiveCheckOutRecord(itemId);
        if(rec == null) throw new CheckedOutException("No active checkout record found");

        it.setIsCheckedOut(false);

        // Create a new record for check-in
        CheckOutRecord checkinRec = new CheckOutRecord(rec.getMemberId(), rec.getMemberName(), rec.getItemId(), rec.getItemName());
        checkinRec.markCheckIn();
        checkOutRecords.add(checkinRec);
    }

    public void extendCheckOut(String itemId, String memberId) throws InvalidItemException, CheckedOutException {
        Item it = findItem(itemId);
        Member m = findMember(memberId);
        if(m == null) throw new CheckedOutException("Invalid member id or item id");

        CheckOutRecord rec = findCheckOutRecord(itemId, memberId);
        if(rec == null) throw new CheckedOutException("No active checkout record found");

        if(!rec.markExtended()) throw new CheckedOutException("Already extended once. Cannot extend again");

        // Create a new record for extend
        CheckOutRecord extendRec = new CheckOutRecord(m.getMemberId(), m.getName(), it.getItemId(), it.getTitle());
        extendRec.markExtended();
        checkOutRecords.add(extendRec);
    }

    public void extendCheckOut(String itemId) throws InvalidItemException, CheckedOutException {
        if(loggedInMember != null) extendCheckOut(itemId, loggedInMember.getMemberId());
    }


    private CheckOutRecord findActiveCheckOutRecord(String itemId) {
        CheckOutRecord latestRecord = null;
        for(CheckOutRecord r : checkOutRecords) {
            if(r.getItemId().equals(itemId) && 
               (r.getStatus().equals("CHECKOUT") || r.getStatus().equals("EXTENDED"))) {
                if(latestRecord == null || r.getActionTime().isAfter(latestRecord.getActionTime())) {
                    latestRecord = r;
                }
            }
        }
        return latestRecord;
    }

    private CheckOutRecord findCheckOutRecord(String itemId, String memberId) {
        CheckOutRecord latestRecord = null;
        for(CheckOutRecord r : checkOutRecords) {
            if(r.getItemId().equals(itemId) &&
                    r.getMemberId().equals(memberId) &&
                    (r.getStatus().equals("CHECKOUT") || r.getStatus().equals("EXTENDED"))) {
                if(latestRecord == null || r.getActionTime().isAfter(latestRecord.getActionTime())) {
                    latestRecord = r;
                }
            }
        }
        return latestRecord;
    }

    public ArrayList<CheckOutRecord> getCheckOutRecordsForMember(String memberId) {
        ArrayList<CheckOutRecord> res = new ArrayList<>();
        for(CheckOutRecord r : checkOutRecords) {
            if(r.getMemberId().equals(memberId)) res.add(r);
        }
        return res.isEmpty() ? null : res;
    }
    public ArrayList<CheckOutRecord> getAllCheckOutRecords() {
        return new ArrayList<>(this.checkOutRecords);
    }
}
