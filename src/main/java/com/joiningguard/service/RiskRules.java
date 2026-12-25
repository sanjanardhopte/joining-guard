package com.joiningguard.service;

import java.util.Arrays;

public final class RiskRules {
    public record Result(String level, String reason) {}

    public static Result assess(String reply) {
        String text = reply.toLowerCase();
        if (has(text, "not join", "won't join", "decline"))
            return new Result("URGENT", "Candidate may be withdrawing");
        if (has(text, "counter", "another offer", "not sure", "delay", "postpone",
                "extend", "cannot", "can't"))
            return new Result("ATTENTION", "Reply mentions a concern or change");
        if (has(text, "will join", "confirm"))
            return new Result("NORMAL", "Candidate confirmed");
        return new Result("ATTENTION", "Unclear reply, review manually");
    }

    private static boolean has(String text, String... words) {
        return Arrays.stream(words).anyMatch(text::contains);
    }
}
