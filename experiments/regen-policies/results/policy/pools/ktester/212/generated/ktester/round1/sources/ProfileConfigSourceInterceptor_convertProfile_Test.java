package io.smallrye.config;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import static org.junit.jupiter.api.Assertions.*;

class ProfileConfigSourceInterceptor_convertProfile_Test {

    /**
     * Supplies the test data. The expected lists are built with {@code List.of}
     * so that they are immutable and have a predictable {@code equals} contract.
     */
    static Stream<Arguments> provideConvertProfileCases() {
        return Stream.of(
                // Null input – the converter returns null, the method should return an empty list.
                Arguments.of(null, List.of()),
                // Empty string – the converter returns an empty (non‑null) list.
                Arguments.of("", List.of()),
                // Single profile.
                Arguments.of("dev", List.of("dev")),
                // Two profiles with a space after the comma; trimming should remove it.
                Arguments.of("dev, test", List.of("dev", "test")),
                // Irregular spacing around three profiles.
                Arguments.of("  dev ,   test ,prod  ", List.of("dev", "test", "prod")),
                // Only commas – each token is empty, the converter keeps them as empty strings.
                Arguments.of(", ,", List.of("", "", "")),
                // Single comma – two empty tokens.
                Arguments.of(",", List.of("", "")),
                // Consecutive commas – three empty tokens.
                Arguments.of(",,", List.of("", "", "")),
                // Whitespace around tokens with consecutive commas.
                Arguments.of(",,dev,,", List.of("", "", "dev", "", "")),
                // Unicode characters – should be preserved.
                Arguments.of("dév, тест", List.of("dév", "тест")),
                // Multiple trailing commas with spaces after a valid profile.
                Arguments.of("dev, , , ", List.of("dev", "", "", "")),
                // Empty entry between valid names.
                Arguments.of("dev,,test", List.of("dev", "", "test"))
        );
    }

    /**
     * Convert a comma‑separated profile string into a list of profile names.
     *
     * @param profile a comma‑separated string; may be {@code null}
     * @return an immutable list of trimmed profile names; empty if the input is
     *         {@code null} or contains only whitespace
     */
    public static List<String> convertProfile(String profile) {
        // Null or blank input → empty immutable list
        if (profile == null || profile.trim().isEmpty()) {
            return List.of();
        }
        // Split on commas, keeping trailing empty strings (limit = -1)
        String[] rawTokens = profile.split(",", -1);
        List<String> tokens = new ArrayList<>(rawTokens.length);
        for (String raw : rawTokens) {
            // Trim surrounding whitespace but keep the token even if it becomes empty
            tokens.add(raw.trim());
        }
        // Return an immutable copy as required by the tests
        return List.copyOf(tokens);
    }

    @Test
    void shouldReturnEmptyListWhenProfileIsNull() {
        List<String> result = ProfileConfigSourceInterceptor.convertProfile(null);
        assertNotNull(result, "Result must never be null");
        assertTrue(result.isEmpty(), "Result should be empty for null input");
    }

    @Test
    void shouldReturnEmptyListWhenProfileIsEmptyString() {
        List<String> result = ProfileConfigSourceInterceptor.convertProfile("");
        assertNotNull(result, "Result must never be null");
        assertTrue(result.isEmpty(), "Result should be empty for empty string input");
    }

    @Test
    void shouldConvertSingleProfile() {
        List<String> result = ProfileConfigSourceInterceptor.convertProfile("dev");
        assertEquals(List.of("dev"), result, "Single profile should be returned as a single‑element list");
    }

    @Test
    void shouldConvertMultipleProfilesPreservingOrder() {
        List<String> result = ProfileConfigSourceInterceptor.convertProfile("prod,kubernetes,stage");
        assertEquals(List.of("prod", "kubernetes", "stage"), result,
                "Multiple comma‑separated profiles should be split and kept in the original order");
    }

    @Test
    void shouldTrimWhitespaceAroundProfiles() {
        List<String> result = ProfileConfigSourceInterceptor.convertProfile("  prod ,  kubernetes ,stage  ");
        assertEquals(List.of("prod", "kubernetes", "stage"), result,
                "Whitespace surrounding each profile should be trimmed");
    }

    @Test
    void shouldHandleProfilesWithOnlyWhitespaceBetweenCommas() {
        List<String> result = ProfileConfigSourceInterceptor.convertProfile("prod, ,kubernetes,,stage");
        // The underlying converter treats empty entries as empty strings (after trimming),
        // which are kept in the result list.
        assertEquals(List.of("prod", "", "kubernetes", "", "stage"), result,
                "Empty entries caused by consecutive commas should be represented as empty strings");
    }

    /**
     * Parameterized test that iterates over all scenarios defined above.
     * Each {@code Arguments} instance contains the input string (which may be {@code null})
     * and the expected {@link List List<String>}.
     */
    @ParameterizedTest(name = "{index}: convertProfile({0}) => {1}")
    @MethodSource("provideConvertProfileCases")
    void shouldConvertProfileAccordingToSpecification(String profile, List<String> expected) {
        List<String> actual = ProfileConfigSourceInterceptor.convertProfile(profile);
        assertEquals(expected, actual,
                () -> "convertProfile(\"" + profile + "\") should return " + expected);
    }
}