// FIFA WORLD CUP 2026

package com.uniwa.aircraftMS.model;

public class AircraftModel {
	private int modelId;
    private String name;
    private String manufacturer;
    private long cost;
    private String type;
    private int releaseYear;
    private int maxSpeed;
    private int seats;
    private int flightRange;
    private String armament;

    public AircraftModel() {}

    public int getModelId() { return modelId; }
    public void setModelId(int modelId) { this.modelId = modelId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getManufacturer() { return manufacturer; }
    public void setManufacturer(String manufacturer) { this.manufacturer = manufacturer; }

    public long getCost() { return cost; }
    public void setCost(long cost) { this.cost = cost; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public int getReleaseYear() { return releaseYear; }
    public void setReleaseYear(int releaseYear) { this.releaseYear = releaseYear; }

    public int getMaxSpeed() { return maxSpeed; }
    public void setMaxSpeed(int maxSpeed) { this.maxSpeed = maxSpeed; }

    public int getSeats() { return seats; }
    public void setSeats(int seats) { this.seats = seats; }

    public int getFlightRange() { return flightRange; }
    public void setFlightRange(int flightRange) { this.flightRange = flightRange; }

    public String getArmament() { return armament; }
    public void setArmament(String armament) { this.armament = armament; }
}
