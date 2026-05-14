package com.patilroadwaysbackend.services;

import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class MediaCacheService {

    private final Map<String, String> cache = new ConcurrentHashMap<>();

    public String get(String fileName) {
        return cache.get(fileName);
    }

    public void put(String fileName, String mediaId) {
        cache.put(fileName, mediaId);
    }
}