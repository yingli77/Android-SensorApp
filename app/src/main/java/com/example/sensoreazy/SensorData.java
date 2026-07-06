package com.example.sensoreazy;

public class SensorData {
    private long id;
    private String timestamp;
    private String sensorType;
    private double value;

    public SensorData() {}

    public SensorData(long id, String timestamp, String sensorType, double value) {
        this.id = id;
        this.timestamp = timestamp;
        this.sensorType = sensorType;
        this.value = value;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public String getTimestamp() { return timestamp; }
    public void setTimestamp(String timestamp) { this.timestamp = timestamp; }
    public String getSensorType() { return sensorType; }
    public void setSensorType(String sensorType) { this.sensorType = sensorType; }
    public double getValue() { return value; }
    public void setValue(double value) { this.value = value; }
}
