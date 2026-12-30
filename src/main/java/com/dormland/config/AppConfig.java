package com.dormland.config;

/**
 * Runtime configuration, read from environment variables.
 * Nothing here should ever fall back to a real credential.
 */
public final class AppConfig {

    /** Defaults to the address used by a local Supabase instance. */
    public static final String SUPABASE_URL = stripTrailingSlash(env("SUPABASE_URL", "http://localhost:54321"));

    public static final String SUPABASE_ANON_KEY = env("SUPABASE_ANON_KEY", "");

    /** Staff login is disabled while this is empty. */
    public static final String STAFF_PASSWORD = env("DORMLAND_STAFF_PASSWORD", "");

    private AppConfig() {
    }

    public static boolean isSupabaseConfigured() {
        return !SUPABASE_ANON_KEY.isEmpty();
    }

    public static boolean isStaffPassword(String candidate) {
        return !STAFF_PASSWORD.isEmpty() && STAFF_PASSWORD.equals(candidate);
    }

    static String env(String name, String fallback) {
        String value = System.getenv(name);
        return value == null || value.isBlank() ? fallback : value.trim();
    }

    static String stripTrailingSlash(String url) {
        return url.endsWith("/") ? url.substring(0, url.length() - 1) : url;
    }
}
