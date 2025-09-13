package com.dormland.service;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * A cache for storing and retrieving email addresses by Bilkent ID. This is
 * used as a fallback when database connection fails.
 */
public class EmailCache {

    private static final Logger LOGGER = Logger.getLogger(EmailCache.class.getName());
    private static final String CACHE_FILE = "email-cache.properties";
    private static final Map<String, String> memoryCache = new HashMap<>();
    private static boolean cacheLoaded = false;

    /**
     * Add or update a Bilkent ID to email mapping in the cache
     */
    public static void addToCache(String bilkentId, String email) {
        if (bilkentId == null || email == null) {
            return;
        }

        loadCacheIfNeeded();

        // Update memory cache
        memoryCache.put(bilkentId, email);

        // Write to file
        try {
            Properties props = new Properties();

            // Load existing properties file if it exists
            File file = new File(CACHE_FILE);
            if (file.exists()) {
                try (FileInputStream fis = new FileInputStream(file)) {
                    props.load(fis);
                }
            }

            // Add or update the bilkentId -> email mapping
            props.setProperty(bilkentId, email);

            // Save the properties file
            try (FileOutputStream fos = new FileOutputStream(file)) {
                props.store(fos, "Bilkent ID to Email mapping cache");
                LOGGER.info("Added to email cache: " + bilkentId + " -> " + email);
            }
        } catch (IOException e) {
            LOGGER.log(Level.WARNING, "Failed to write to email cache file", e);
        }
    }

    /**
     * Get a cached email by Bilkent ID
     *
     * @return The email, or null if not found
     */
    public static String getEmail(String bilkentId) {
        loadCacheIfNeeded();

        // First check memory cache for performance
        if (memoryCache.containsKey(bilkentId)) {
            LOGGER.info("Email found in memory cache for " + bilkentId);
            return memoryCache.get(bilkentId);
        }

        // Try to load from file
        try {
            File file = new File(CACHE_FILE);
            if (!file.exists()) {
                return null;
            }

            Properties props = new Properties();
            try (FileInputStream fis = new FileInputStream(file)) {
                props.load(fis);
            }

            String email = props.getProperty(bilkentId);
            if (email != null) {
                // Update memory cache
                memoryCache.put(bilkentId, email);
                LOGGER.info("Email found in file cache for " + bilkentId + ": " + email);
            }

            return email;
        } catch (IOException e) {
            LOGGER.log(Level.WARNING, "Failed to read from email cache file", e);
            return null;
        }
    }

    /**
     * Load all cache entries from file to memory
     */
    private static synchronized void loadCacheIfNeeded() {
        if (cacheLoaded) {
            return;
        }

        try {
            File file = new File(CACHE_FILE);
            if (!file.exists()) {
                cacheLoaded = true;
                return;
            }

            Properties props = new Properties();
            try (FileInputStream fis = new FileInputStream(file)) {
                props.load(fis);
            }

            // Copy all properties to memory cache
            for (String key : props.stringPropertyNames()) {
                memoryCache.put(key, props.getProperty(key));
            }

            LOGGER.info("Loaded " + memoryCache.size() + " email cache entries");
            cacheLoaded = true;
        } catch (IOException e) {
            LOGGER.log(Level.WARNING, "Failed to load email cache from file", e);
            cacheLoaded = true; // prevent repeated attempts
        }
    }

    /**
     * Clear the cache (for testing or reset purposes)
     */
    public static void clearCache() {
        memoryCache.clear();

        try {
            Files.deleteIfExists(Paths.get(CACHE_FILE));
            LOGGER.info("Email cache cleared");
        } catch (IOException e) {
            LOGGER.log(Level.WARNING, "Failed to delete email cache file", e);
        }
    }
}
