package com.haui.tripweave.model;

/** A trip stored in the shared trips table. */
public class Trip {
    public final long id;
    public final String name;
    public final String destination;
    public final String startDate;
    public final String endDate;
    public final long budget;
    public final int peopleCount;
    public final String transport;
    public final String status;
    public final String note;

    public Trip(long id, String name, String destination, String startDate, String endDate,
                long budget, int peopleCount, String transport, String status, String note) {
        this.id = id;
        this.name = name;
        this.destination = destination;
        this.startDate = startDate;
        this.endDate = endDate;
        this.budget = budget;
        this.peopleCount = peopleCount;
        this.transport = transport;
        this.status = status;
        this.note = note;
    }
}
