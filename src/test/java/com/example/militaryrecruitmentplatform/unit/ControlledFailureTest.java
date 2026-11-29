package com.example.militaryrecruitmentplatform.unit;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

class ControlledFailureTest {

    @Test
    void shouldFailIntentionallyForJenkinsDemonstration() {
        assertTrue(false, "CONTROLLED FAILURE: This test is intentionally failing.");
    }
}