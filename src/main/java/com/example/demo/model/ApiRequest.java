package com.example.demo.model;

public class ApiRequest {
    private String tag;
    private String version;
    private String outputChoice;

    public String getTag() {
        return tag;
    }

    public void setTag(String tag) {
        this.tag = tag;
    }

    public String getVersion() {
        return version;
    }

    public void setVersion(String version) {
        this.version = version;
    }

    public String getOutputChoice() {
        return outputChoice;
    }

    public void setOutputChoice(String outputChoice) {
        this.outputChoice = outputChoice;
    }
}