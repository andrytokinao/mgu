package com.linkeo.si.gestusr.utils;

public enum SambaAccountFlags {
    ENABLED("U"), DISABLED("D");

    private String value;

    SambaAccountFlags(String value){
        this.value = value;
    }

    public String getValue() {
        return value;
    }
}
