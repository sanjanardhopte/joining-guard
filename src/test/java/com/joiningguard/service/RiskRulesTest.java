package com.joiningguard.service;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class RiskRulesTest {
    private void check(String reply, String level) {
        assertEquals(level, RiskRules.assess(reply).level());
    }

    @Test
    void classifiesReplies() {
        check("I will not join", "URGENT");
        check("I got a counter offer", "ATTENTION");
        check("I cannot confirm yet", "ATTENTION");
        check("I will join on time", "NORMAL");
        check("Okay", "ATTENTION");
    }
}