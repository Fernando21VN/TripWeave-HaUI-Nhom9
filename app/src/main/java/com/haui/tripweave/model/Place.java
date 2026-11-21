package com.haui.tripweave.model;

public class Place {
    private int id;
    private String name;
    private String province;
    private String category;
    private int estimatedCost;
    private String openTime;
    private String address;
    private double lat;
    private double lng;

    public Place() {
    }

    public Place(int id, String name, String province, String category, int estimatedCost, String openTime, String address, double lat, double lng) {
        this.id = id;
        this.name = name;
        this.province = province;
        this.category = category;
        this.estimatedCost = estimatedCost;
        this.openTime = openTime;
        this.address = address;
        this.lat = lat;
        this.lng = lng;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getProvince() { return province; }
    public void setProvince(String province) { this.province = province; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public int getEstimatedCost() { return estimatedCost; }
    public void setEstimatedCost(int estimatedCost) { this.estimatedCost = estimatedCost; }
    public String getOpenTime() { return openTime; }
    public void setOpenTime(String openTime) { this.openTime = openTime; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public double getLat() { return lat; }
    public void setLat(double lat) { this.lat = lat; }
    public double getLng() { return lng; }
    public void setLng(double lng) { this.lng = lng; }
}
