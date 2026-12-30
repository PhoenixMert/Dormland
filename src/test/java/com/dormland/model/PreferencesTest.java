package com.dormland.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class PreferencesTest {

    private static Preferences preferences(String study, String sleep, String smoking) {
        Preferences p = new Preferences();
        p.setStudyHabit(study);
        p.setSleepSchedule(sleep);
        p.setSmokingHabit(smoking);
        return p;
    }

    @Test
    void identicalPreferencesScoreFull() {
        Preferences a = preferences("Flexible", "Early bird", "Non-smoker");
        Preferences b = preferences("Flexible", "Early bird", "Non-smoker");
        assertEquals(100, a.calculateCompatibilityScore(b));
    }

    @Test
    void scoreIsSymmetric() {
        Preferences a = preferences("Flexible", "Early bird", "Non-smoker");
        Preferences b = preferences("Quiet", "Mixed/irregular schedule", "Occasional smoker");
        assertEquals(a.calculateCompatibilityScore(b), b.calculateCompatibilityScore(a));
    }

    @Test
    void conflictingHabitsScoreLowerThanAdaptableOnes() {
        Preferences base = preferences("Quiet", "Early bird", "Non-smoker");
        Preferences adaptable = preferences("Flexible", "Mixed/irregular schedule", "Occasional smoker");
        Preferences conflicting = preferences("Group", "Night owl", "Regular smoker");
        assertTrue(base.calculateCompatibilityScore(adaptable) > base.calculateCompatibilityScore(conflicting));
    }

    @Test
    void unansweredQuestionsAreIgnored() {
        Preferences a = preferences("Quiet", null, null);
        Preferences b = preferences("Quiet", "Night owl", "Regular smoker");
        assertEquals(100, a.calculateCompatibilityScore(b));
    }
}
