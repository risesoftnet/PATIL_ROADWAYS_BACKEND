package com.patilroadwaysbackend.customExceptions;

public class ResourceNotFoundException extends Exception {

    public ResourceNotFoundException(String msg) {
        super(msg);
    }
}
