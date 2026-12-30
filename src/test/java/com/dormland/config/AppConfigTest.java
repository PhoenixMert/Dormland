package com.dormland.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import org.junit.jupiter.api.Test;

class AppConfigTest {

    @Test
    void missingVariableUsesFallback() {
        assertEquals("fallback", AppConfig.env("DORMLAND_NOT_SET", "fallback"));
    }

    @Test
    void trailingSlashIsRemovedFromUrl() {
        assertEquals("https://example.test", AppConfig.stripTrailingSlash("https://example.test/"));
        assertEquals("https://example.test", AppConfig.stripTrailingSlash("https://example.test"));
    }

    @Test
    void staffLoginRejectsEmptyPassword() {
        assertFalse(AppConfig.isStaffPassword(""));
        assertFalse(AppConfig.isStaffPassword(null));
    }
}
