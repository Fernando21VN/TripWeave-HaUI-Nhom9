package com.haui.tripweave.model;

/** Mirrors the expenses table in the group's supplied SQLite ZIP. */
public final class Expense {
    public final long id;
    public final long tripId;
    public final String title;
    public final String category;
    public final long amount;
    public final String spentDate;
    public final String note;

    public Expense(long id, long tripId, String title, String category,
                   long amount, String spentDate, String note) {
        this.id = id;
        this.tripId = tripId;
        this.title = title;
        this.category = category;
        this.amount = amount;
        this.spentDate = spentDate;
        this.note = note == null ? "" : note;
    }
}
