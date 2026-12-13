package io.smallrye.config;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class NameIterator_getAllPreviousSegmentsWith_Test {

    /**
     * Provides arguments for the *branch coverage* group.
     *
     * Each {@link Arguments} consists of:
     * <ul>
     *   <li>suffix – the argument passed to {@code getAllPreviousSegmentsWith}</li>
     *   <li>expectedResult – the expected return value (null if an exception is expected)</li>
     *   <li>expectedException – the type of exception expected, or {@code null} if none</li>
     *   <li>iterator – a {@link NameIterator} instance configured for the test case</li>
     * </ul>
     */
    private static Stream<Arguments> branchCoverageProvider() {
        // Helper to create a NameIterator positioned on the first dot (index 3) of "foo.bar"
        NameIterator fooBarAtDot = new NameIterator("foo.bar", 3);
        // Helper for a name without any dot
        NameIterator singleSegment = new NameIterator("segment");
        // Helper for an empty name
        NameIterator emptyName = new NameIterator("");
        return Stream.of(// 1. No dot in name → position = -1 → suffix unchanged
        Arguments.of("mySuffix", "mySuffix", null, singleSegment), // 2. Dotted name, position on the dot → prefix + "." + suffix
        Arguments.of("mySuffix", "foo.mySuffix", null, fooBarAtDot), // 3. Empty suffix → only the dot after the prefix
        Arguments.of("", "foo.", null, fooBarAtDot), // 4. Suffix already starts with a dot → double dot is expected
        Arguments.of(".extra", "foo..extra", null, fooBarAtDot), // 5. Null suffix → NullPointerException
        Arguments.of(null, null, NullPointerException.class, fooBarAtDot), // 6. Empty name → position = -1 → suffix unchanged
        Arguments.of("suffix", "suffix", null, emptyName));
    }

    /**
     * Provides arguments for the *edge cases* group.
     */
    private static Stream<Arguments> edgeCasesProvider() {
        // Leading dot name ".foo" – position is 0 (the dot itself)
        NameIterator leadingDot = new NameIterator(".foo", 0);
        // Trailing dot name "foo." – position is the index of the trailing dot (3)
        NameIterator trailingDot = new NameIterator("foo.", 3);
        // Multiple dots "a.b.c" – position on the second dot (index 3)
        NameIterator multipleDots = new NameIterator("a.b.c", 3);
        // Very long name: 2047 'x' characters + ".longName"
        String longPrefix = "x".repeat(2047);
        String longName = longPrefix + ".longName";
        NameIterator veryLong = new NameIterator(longName, 2047);
        // Whitespace suffix
        NameIterator fooBar = new NameIterator("foo.bar", 3);
        // Newline & tab suffix
        NameIterator fooBar2 = new NameIterator("foo.bar", 3);
        return Stream.of(// Leading dot – empty prefix, dot added before suffix
        Arguments.of("leadDot", ".leadDot", null, leadingDot), // Trailing dot – prefix without trailing dot, then dot + suffix
        Arguments.of("trailDot", "foo.trailDot", null, trailingDot), // Multiple delimiters – use substring before the last dot
        Arguments.of("multi", "a.b.multi", null, multipleDots), // Very long name – ensure method works up to MAX_LENGTH
        Arguments.of("unicode☃", longPrefix + ".unicode☃", null, veryLong), // Whitespace suffix – treated like any other string
        Arguments.of("   ", "foo.   ", null, fooBar), // Newline and tab characters in suffix
        Arguments.of("\n\t", "foo.\n\t", null, fooBar2));
    }

    @Test
    void whenPositionIsMinusOne_returnsSuffixUnchanged() {
        // Position -1 = start of the iterator (default constructor)
        NameIterator iterator = new NameIterator("foo.bar");
        String suffix = "mySuffix";
        assertEquals(suffix, iterator.getAllPreviousSegmentsWith(suffix));
    }

    @Test
    void whenPositionAtFirstDelimiter_returnsPrefixDotSuffix() {
        // Position 3 is the index of the first '.' in "foo.bar"
        NameIterator iterator = new NameIterator("foo.bar", 3);
        String suffix = "mySuffix";
        assertEquals("foo.mySuffix", iterator.getAllPreviousSegmentsWith(suffix));
    }

    @Test
    void whenSuffixIsEmpty_returnsPrefixWithTrailingDot() {
        NameIterator iterator = new NameIterator("foo.bar", 3);
        assertEquals("foo.", iterator.getAllPreviousSegmentsWith(""));
    }

    @Test
    void whenMultipleDelimitersAndPositionAtSecondDelimiter_returnsCorrectPrefix() {
        // "a.b.c" – second delimiter is at index 3
        NameIterator iterator = new NameIterator("a.b.c", 3);
        String suffix = "end";
        assertEquals("a.b.end", iterator.getAllPreviousSegmentsWith(suffix));
    }

    @Test
    void whenNameHasNoDelimiterAndPositionMinusOne_returnsSuffix() {
        // Name without any '.'; iterator stays at -1
        NameIterator iterator = new NameIterator("single");
        String suffix = "suffix";
        assertEquals(suffix, iterator.getAllPreviousSegmentsWith(suffix));
    }

    /**
     * Parameterised test that covers the *branch coverage* group.
     */
    @ParameterizedTest(name = "[{index}] suffix={0}")
    @MethodSource("branchCoverageProvider")
    void branchCoverageTests(String suffix, String expectedResult, Class<? extends Throwable> expectedException, NameIterator iterator) {
        if (expectedException != null) {
            // Expect an exception (e.g. NullPointerException)
            assertThrows(expectedException, () -> iterator.getAllPreviousSegmentsWith(suffix));
        } else {
            assertEquals(expectedResult, iterator.getAllPreviousSegmentsWith(suffix));
        }
    }

    /**
     * Parameterised test that covers the *edge cases* group.
     */
    @ParameterizedTest(name = "[{index}] suffix={0}")
    @MethodSource("edgeCasesProvider")
    void edgeCasesTests(String suffix, String expectedResult, Class<? extends Throwable> expectedException, NameIterator iterator) {
        if (expectedException != null) {
            assertThrows(expectedException, () -> iterator.getAllPreviousSegmentsWith(suffix));
        } else {
            assertEquals(expectedResult, iterator.getAllPreviousSegmentsWith(suffix));
        }
    }
}
