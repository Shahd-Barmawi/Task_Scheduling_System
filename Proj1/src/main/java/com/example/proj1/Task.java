package com.example.proj1;

public class Task {
    private String name;
    private int timeRequired;
    private int productivityValue;

    public Task(String name, int timeRequired, int productivityValue) {
        this.name = name;
        this.timeRequired = timeRequired;
        this.productivityValue = productivityValue;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getTimeRequired() {
        return timeRequired;
    }

    public void setTimeRequired(int timeRequired) {
        this.timeRequired = timeRequired;
    }

    public int getProductivityValue() {
        return productivityValue;
    }

    public void setProductivityValue(int productivityValue) {
        this.productivityValue = productivityValue;
    }

    @Override
    public String toString() {
        return name + " (Time: " + timeRequired + "h, Value: " + productivityValue + ")";
    }
}
