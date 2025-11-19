package model;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Objects;

public class CheckOutRecord implements Serializable {
    private static final long serialVersionUID = 1L;

    private String memberId;
    private String memberName;
    private String itemId;
    private String itemName;

    private LocalDateTime actionTime;
    private String status; // CHECKOUT / CHECKIN / EXTENDED


    private LocalDateTime checkOutTime;
    private LocalDateTime expectedCheckInTime;
    private LocalDateTime checkInTime;
    private boolean extendedOnce = false;


    public CheckOutRecord(String memberId, String memberName, String itemId, String itemName) {
        this.memberId = memberId;
        this.memberName = memberName;
        this.itemId = itemId;
        this.itemName = itemName;

        this.actionTime = LocalDateTime.now();
        this.status = "CHECKOUT";

        this.checkOutTime = LocalDateTime.now();
        this.expectedCheckInTime = this.checkOutTime.plusWeeks(1);
    }
    public boolean isOverdue() {
        if (("CHECKOUT".equalsIgnoreCase(status) || "EXTENDED".equalsIgnoreCase(status))
                && LocalDateTime.now().isAfter(expectedCheckInTime)) {
            return true;
        }
        return false;
    }

    public void markCheckIn() {
        this.checkInTime = LocalDateTime.now();
        this.actionTime = this.checkInTime;
        this.status = "CHECKIN";
    }


    public boolean markExtended() {
        if (this.extendedOnce) return false;

        this.extendedOnce = true;
        this.expectedCheckInTime = this.expectedCheckInTime.plusWeeks(1);

        this.actionTime = LocalDateTime.now();
        this.status = "EXTENDED";

        return true;
    }


    public String getMemberId() { return memberId; }
    public String getMemberName() { return memberName; }
    public String getItemId() { return itemId; }
    public String getItemName() { return itemName; }
    public LocalDateTime getActionTime() { return actionTime; }
    public String getStatus() { return status; }
    public LocalDateTime getCheckOutTime() { return checkOutTime; }
    public LocalDateTime getExpectedCheckInTime() { return expectedCheckInTime; }
    public LocalDateTime getCheckInTime() { return checkInTime; }
    public boolean isExtendedOnce() { return extendedOnce; }


    @Override
    public String toString() {
        DateTimeFormatter f = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");
        return itemId + " | " +
                itemName + " | " +
                memberId + " | " +
                memberName + " | " +
                actionTime.format(f) + " | " +
                status;
    }

    // ===== EQUALS + HASHCODE =====
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof CheckOutRecord)) return false;
        CheckOutRecord that = (CheckOutRecord) o;
        return Objects.equals(memberId, that.memberId)
                && Objects.equals(itemId, that.itemId)
                && Objects.equals(actionTime, that.actionTime);
    }

    @Override
    public int hashCode() {
        return Objects.hash(memberId, itemId, actionTime);
    }
}
