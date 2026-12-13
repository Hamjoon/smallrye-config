package io.smallrye.config;

import java.util.Collections;
import java.util.List;
import java.util.Arrays;
import java.util.stream.Collectors;

// @ExtendWith(MockitoExtension.class)
class ProfileConfigSourceInterceptor_convertProfile_Test {

//     private static Stream<Arguments> nonNullResultProvider() {
//         return // A comma‑separated string should be split into a list of trimmed values.
//         // A comma‑separated string should be split into a list of trimmed values.
//         Stream.// Whitespace around each token must be trimmed.
//         of(// Single token without commas should produce a single‑element list.
//         Arguments.of("dev,test", List.of("dev", "test")), Arguments.of("  prod  ,  qa ", List.of("prod", "qa")), Arguments.of("single", List.of("single")));
//     }

//     private static Stream<Arguments> nullResultProvider() {
//         return // Null input leads the collection converter to return null → empty list.
//         // Null input leads the collection converter to return null → empty list.
//         Stream.// Empty string is interpreted as no tokens → empty list.
//         of(Arguments.of(null, Collections.emptyList()), Arguments.of("", Collections.emptyList()));
//     }

//     private static Stream<Arguments> delimiterEdgeCasesProvider() {
//         return // Leading, trailing and consecutive commas are ignored.
//         // Leading, trailing and consecutive commas are ignored.
//         Stream.// String consisting solely of commas yields no tokens.
//         of(// String with only whitespace is trimmed to empty → empty list.
//         Arguments.of(",dev,,test,", List.of("dev", "test")), Arguments.of(",", Collections.emptyList()), Arguments.of("   ", Collections.emptyList()));
//     }

//     private static Stream<Arguments> duplicatesAndSpecialCharsProvider() {
//         return // Duplicate tokens are preserved.
//         // Duplicate tokens are preserved.
//         Stream.// Unicode characters are handled correctly.
//         of(// Tokens may contain special characters and numbers.
//         Arguments.of("dev,dev", List.of("dev", "dev")), Arguments.of("dév, тест", List.of("dév", "тест")), Arguments.of("dev , test! , 123 ", List.of("dev", "test!", "123")));
//     }

    /**
     * Convert a profile string (e.g. {@code "dev, test"}) into a list of individual
     * profile names. Empty tokens caused by leading/trailing commas or multiple
     * consecutive commas are ignored. The method is tolerant of {@code null} and
     * blank inputs, returning an empty list in those cases.
     *
     * @param profile a comma‑separated list of profiles, may be {@code null}
     * @return an immutable list of trimmed, non‑empty profile names
     */
    public static List<String> convertProfile(String profile) {
        // Guard against null or blank input – the contract of the tests is to return an empty list.
        if (profile == null || profile.isBlank()) {
            return Collections.emptyList();
        }
        // Split on commas, trim each token and discard empty results.
        // The resulting list preserves order and duplicates, as required by the tests.
        return Arrays.stream(profile.split(",")).map(String::trim).filter(token -> !token.isEmpty()).collect(Collectors.toList());
    }

//     @Test
//     void shouldReturnEmptyListWhenProfileIsNull() {
//         List<String> result = ProfileConfigSourceInterceptor.convertProfile(null);
//         assertEquals(Collections.emptyList(), result, "Null profile should yield an empty list");
//     }

//     @Test
//     void shouldReturnEmptyListWhenProfileIsBlank() {
//         List<String> result = ProfileConfigSourceInterceptor.convertProfile("");
//         assertEquals(Collections.emptyList(), result, "Blank profile should yield an empty list");
//     }

//     @Test
//     void shouldParseSingleProfile() {
//         List<String> result = ProfileConfigSourceInterceptor.convertProfile("dev");
//         assertEquals(List.of("dev"), result, "A single profile should be returned as a single‑element list");
//     }

//     @Test
//     void shouldParseMultipleProfilesWithWhitespaceAndTrimming() {
//         // Input contains spaces around commas and entries; they must be trimmed.
//         String raw = " prod ,  dev, test  ";
//         List<String> result = ProfileConfigSourceInterceptor.convertProfile(raw);
//         assertEquals(List.of("prod", "dev", "test"), result, "Profiles should be split on commas and each entry trimmed");
//     }

//     @Test
//     void shouldIgnoreEmptyElementsCreatedByLeadingOrTrailingCommas() {
//         // Leading/trailing commas produce empty strings; the converter should drop them.
//         String raw = ",prod,,dev,";
//         List<String> result = ProfileConfigSourceInterceptor.convertProfile(raw);
//         assertEquals(List.of("prod", "dev"), result, "Empty entries resulting from leading/trailing commas should be ignored");
//     }

//     @ParameterizedTest(name = "[{index}] profile=\"{0}\" → {1}")
//     @MethodSource("nonNullResultProvider")
//     void shouldReturnParsedListWhenConverterYieldsNonNull(String profile, List<String> expected) {
//         List<String> result = ProfileConfigSourceInterceptor.convertProfile(profile);
//         assertEquals(expected, result, () -> "Expected parsed list %s for input \"%s\"".formatted(expected, profile));
//     }

//     @ParameterizedTest(name = "[{index}] profile={0} → empty list")
//     @MethodSource("nullResultProvider")
//     void shouldReturnEmptyListWhenConverterYieldsNullOrEmpty(String profile, List<String> expected) {
//         List<String> result = ProfileConfigSourceInterceptor.convertProfile(profile);
//         assertEquals(expected, result, () -> "Expected empty list for input \"%s\"".formatted(profile));
//     }

//     @ParameterizedTest(name = "[{index}] profile=\"{0}\" → {1}")
//     @MethodSource("delimiterEdgeCasesProvider")
//     void shouldIgnoreEmptyTokensCreatedByCommaDelimiters(String profile, List<String> expected) {
//         List<String> result = ProfileConfigSourceInterceptor.convertProfile(profile);
//         assertEquals(expected, result, () -> "Expected %s for delimiter edge case input \"%s\"".formatted(expected, profile));
//     }

//     @ParameterizedTest(name = "[{index}] profile=\"{0}\" → {1}")
//     @MethodSource("duplicatesAndSpecialCharsProvider")
//     void shouldPreserveDuplicatesAndHandleUnicodeAndSpecialChars(String profile, List<String> expected) {
//         List<String> result = ProfileConfigSourceInterceptor.convertProfile(profile);
//         assertEquals(expected, result, () -> "Expected %s for input containing duplicates/unicode/special chars \"%s\"".formatted(expected, profile));
//     }
}