package tt.utility;

public class Slot {
    private int day;   // 0 = Monday ... 4 = Friday
    private int slot;  // 0–5 slots per day

    public Slot(int day, int slot) {
        this.day = day;
        this.slot = slot;
    }

    public int getDay() { return day; }
    public int getSlot() { return slot; }
}
