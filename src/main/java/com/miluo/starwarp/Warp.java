package com.miluo.starwarp;

import org.bukkit.Location;

public class Warp {
    private final String name;
    private final String owner;
    private final Location location;
    private double price;

    public Warp(String name, String owner, Location location, double price) {
        this.name = name;
        this.owner = owner;
        this.location = location;
        this.price = price;
    }

    public String getName() {
        return name;
    }

    public String getOwner() {
        return owner;
    }

    public Location getLocation() {
        return location;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }
}