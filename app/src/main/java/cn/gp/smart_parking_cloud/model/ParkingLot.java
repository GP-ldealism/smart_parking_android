package cn.gp.smart_parking_cloud.model;

import java.util.List;

public class ParkingLot {
    private int id;
    private String name;
    private String distance;
    private int available;
    private int total;
    private String price;
    private double rating;
    private String address;
    private List<String> features;
    private double lat;
    private double lng;

    public ParkingLot(int id, String name, String distance, int available, int total, String price, double rating, String address, List<String> features, double lat, double lng) {
        this.id = id;
        this.name = name;
        this.distance = distance;
        this.available = available;
        this.total = total;
        this.price = price;
        this.rating = rating;
        this.address = address;
        this.features = features;
        this.lat = lat;
        this.lng = lng;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDistance() {
        return distance;
    }

    public void setDistance(String distance) {
        this.distance = distance;
    }

    public int getAvailable() {
        return available;
    }

    public void setAvailable(int available) {
        this.available = available;
    }

    public int getTotal() {
        return total;
    }

    public void setTotal(int total) {
        this.total = total;
    }

    public String getPrice() {
        return price;
    }

    public void setPrice(String price) {
        this.price = price;
    }

    public double getRating() {
        return rating;
    }

    public void setRating(double rating) {
        this.rating = rating;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public List<String> getFeatures() {
        return features;
    }

    public void setFeatures(List<String> features) {
        this.features = features;
    }

    public double getLat() {
        return lat;
    }

    public void setLat(double lat) {
        this.lat = lat;
    }

    public double getLng() {
        return lng;
    }

    public void setLng(double lng) {
        this.lng = lng;
    }
}
