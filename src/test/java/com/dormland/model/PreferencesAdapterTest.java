package com.dormland.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

class PreferencesAdapterTest {

    @Test
    void valuesSurviveARoundTrip() {
        Preferences original = new Preferences();
        original.setQuietFloor(true);
        original.setSleepSchedule("Night owl");
        original.setHobbies(List.of("Guitar", "Chess"));
        original.setRoomType("Double");

        Preferences copy = PreferencesAdapter.toPreferences(PreferencesAdapter.toStudentPreferences(original));

        assertTrue(copy.isQuietFloor());
        assertEquals("Night owl", copy.getSleepSchedule());
        assertEquals(List.of("Guitar", "Chess"), copy.getHobbies());
        assertEquals("Double", copy.getRoomType());
    }

    @Test
    void nullInputGivesNull() {
        assertNull(PreferencesAdapter.toPreferences(null));
        assertNull(PreferencesAdapter.toStudentPreferences(null));
    }
}
