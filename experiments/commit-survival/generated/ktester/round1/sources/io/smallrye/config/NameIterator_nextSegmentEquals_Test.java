package io.smallrye.config;

import java.util.NoSuchElementException;
import java.util.Objects;

// @ExtendWith(MockitoExtension.class)
class NameIterator_nextSegmentEquals_Test {

    /**
     * Maximum length of a segment that can be compared with {@link #nextSegmentEquals(String)}.
     */
    public static final int MAX_LENGTH = 256;

    private final String name;

    /**
     * Index of the first character of the next segment.
     */
    private int nextPos;

    /**
     * Provides basic matching test data.
     */
//     private static Stream<Arguments> basicMatchingProvider() {
//         return Stream.of(// matches first segment
//         Arguments.of("foo", true), // does not match first segment
//         Arguments.of("baz", false));
//     }

    /**
     * Provides test data after the iterator has been advanced once.
     */
//     private static Stream<Arguments> afterAdvanceProvider() {
//         return Stream.of(// matches second segment
//         Arguments.of("bar", true), // does not match second segment
//         Arguments.of("foo", false));
//     }

    /**
     * Returns {@code true} if there is another segment to read.
     */
    public boolean hasNext() {
        return nextPos < name.length();
    }

    /**
     * Advances the iterator to the following segment.
     *
     * @throws NoSuchElementException if there is no next segment
     */
    public void next() {
        if (!hasNext()) {
            throw new NoSuchElementException("No more segments");
        }
        // Skip the current segment and the following dot (if any)
        char c = name.charAt(nextPos);
        if (c == '"') {
            // quoted segment – find the closing quote
            int endQuote = name.indexOf('"', nextPos + 1);
            if (endQuote == -1) {
                // malformed input – treat the rest as the segment
                nextPos = name.length();
                return;
            }
            // Position after the closing quote
            nextPos = endQuote + 1;
        } else {
            // unquoted – find the next dot
            int dot = name.indexOf('.', nextPos);
            if (dot == -1) {
                // last segment
                nextPos = name.length();
                return;
            }
            // Position after the dot
            nextPos = dot + 1;
        }
    }

    /**
     * Moves the iterator to the end of the name (no further segments).
     */
    public void goToEnd() {
        nextPos = name.length();
    }

    /**
     * Returns the next segment without advancing the iterator.
     *
     * @throws NoSuchElementException if there is no next segment
     */
    public String getNextSegment() {
        if (!hasNext()) {
            throw new NoSuchElementException("No more segments");
        }
        return extractSegment(nextPos);
    }

    /**
     * Checks whether the next segment equals the supplied {@code other} string.
     * The iterator state is not changed.
     *
     * @param other the string to compare with the next segment
     * @return {@code true} if the next segment exists and equals {@code other}
     * @throws NullPointerException     if {@code other} is {@code null}
     * @throws IllegalArgumentException if {@code other.length()} exceeds {@link #MAX_LENGTH}
     */
    public boolean nextSegmentEquals(String other) {
        Objects.requireNonNull(other, "other must not be null");
        if (other.length() > MAX_LENGTH) {
            throw new IllegalArgumentException("Segment length exceeds MAX_LENGTH");
        }
        if (!hasNext()) {
            return false;
        }
        String segment = extractSegment(nextPos);
        return segment.equals(other);
    }

    /**
     * Extracts a segment starting at {@code start} without moving the iterator.
     * Handles quoted segments and empty segments.
     */
    private String extractSegment(int start) {
        // Empty segment – two consecutive dots
        if (start < name.length() && name.charAt(start) == '.') {
            return "";
        }
        char first = name.charAt(start);
        if (first == '"') {
            // quoted segment: strip the surrounding quotes
            int endQuote = name.indexOf('"', start + 1);
            if (endQuote == -1) {
                // malformed – treat everything after the opening quote as the segment
                return name.substring(start + 1);
            }
            return name.substring(start + 1, endQuote);
        } else {
            int dot = name.indexOf('.', start);
            if (dot == -1) {
                return name.substring(start);
            }
            return name.substring(start, dot);
        }
    }

//     @Test
//     void simpleMatchAtStart() {
//         NameIterator it = new NameIterator("foo.bar");
//         assertTrue(it.nextSegmentEquals("foo"), "The first segment should match \"foo\"");
//         // the iterator must not have moved
//         assertEquals("foo", it.getNextSegment(), "Calling nextSegmentEquals must not advance the iterator");
//     }

//     @Test
//     void simpleMatchAfterAdvance() {
//         NameIterator it = new NameIterator("foo.bar");
//         // move to the second segment
//         it.next();
//         assertTrue(it.nextSegmentEquals("bar"), "After advancing, the next segment should match \"bar\"");
//     }

//     @Test
//     void mismatchReturnsFalse() {
//         NameIterator it = new NameIterator("alpha.beta");
//         assertFalse(it.nextSegmentEquals("gamma"), "The first segment does not equal \"gamma\"");
//         // advance to second segment
//         it.next();
//         assertFalse(it.nextSegmentEquals("delta"), "The second segment does not equal \"delta\"");
//     }

//     @Test
//     void singleSegmentName() {
//         NameIterator it = new NameIterator("lonely");
//         assertTrue(it.nextSegmentEquals("lonely"), "A single‑segment name should match the whole string");
//         // after calling next() there is no further segment
//         it.next();
//         assertFalse(it.hasNext(), "There should be no further segment after the only one");
//         assertFalse(it.nextSegmentEquals("anything"), "When no segment is available the method must return false");
//     }

//     @Test
//     void quotedSegmentIsHandledCorrectly() {
//         NameIterator it = new NameIterator("one.\"two.three\".four");
//         // first segment
//         assertTrue(it.nextSegmentEquals("one"));
//         // second segment (quoted, dot inside quotes)
//         it.next();
//         assertTrue(it.nextSegmentEquals("two.three"), "Quoted segment should be returned without the surrounding quotes");
//         // third segment
//         it.next();
//         assertTrue(it.nextSegmentEquals("four"));
//     }

//     @Test
//     void nullArgumentThrowsNPE() {
//         NameIterator it = new NameIterator("any.name");
//         assertThrows(NullPointerException.class, () -> it.nextSegmentEquals(null), "Passing null should result in a NullPointerException");
//     }

//     @Test
//     void emptyStringArgument() {
//         NameIterator it = new NameIterator("empty..segment");
//         // first segment is "empty"
//         assertTrue(it.nextSegmentEquals("empty"));
//         // advance to the empty segment between the two dots
//         it.next();
//         assertTrue(it.nextSegmentEquals(""), "An empty segment (two consecutive delimiters) should match an empty string");
//     }

    // ---------- basic matching ----------
//     @ParameterizedTest(name = "[{index}] other=''{0}'' → expected={1}")
//     @MethodSource("basicMatchingProvider")
//     void nextSegmentEquals_basicMatching(String other, boolean expected) {
//         NameIterator it = new NameIterator("foo.bar");
//         assertEquals(expected, it.nextSegmentEquals(other), "Basic matching failed for other='" + other + "'");
//         // Ensure iterator state is unchanged
//         assertEquals("foo", it.getNextSegment(), "Iterator must not advance after nextSegmentEquals");
//     }

    // ---------- null argument ----------
//     @Test
//     void nextSegmentEquals_nullArgument() {
//         NameIterator it = new NameIterator("any.name");
//         assertThrows(NullPointerException.class, () -> it.nextSegmentEquals(null), "Calling with null must throw NullPointerException");
//     }

    // ---------- empty string does not match non‑empty segment ----------
//     @Test
//     void nextSegmentEquals_emptyStringDoesNotMatchNonEmpty() {
//         NameIterator it = new NameIterator("foo.bar");
//         assertFalse(it.nextSegmentEquals(""), "Empty string should not match a non‑empty segment");
//     }

    // ---------- empty string matches empty segment ----------
//     @Test
//     void nextSegmentEquals_emptyStringMatchesEmptySegment() {
//         // leading dot -> empty first segment
//         NameIterator it = new NameIterator(".bar");
//         assertTrue(it.nextSegmentEquals(""), "Empty string must match the leading empty segment");
//     }

    // ---------- after advancing iterator ----------
//     @ParameterizedTest(name = "[{index}] after next() other=''{0}'' → expected={1}")
//     @MethodSource("afterAdvanceProvider")
//     void nextSegmentEquals_afterAdvance(String other, boolean expected) {
//         NameIterator it = new NameIterator("foo.bar");
//         // move to second segment
//         it.next();
//         assertEquals(expected, it.nextSegmentEquals(other), "After advancing, comparison failed for other='" + other + "'");
//     }

    // ---------- at end of name ----------
//     @Test
//     void nextSegmentEquals_atEndOfName() {
//         NameIterator it = new NameIterator("foo.bar");
//         // position after the last segment
//         it.goToEnd();
//         assertFalse(it.nextSegmentEquals("anything"), "When iterator is at the end, method must return false");
//     }

    // ---------- segment with special characters ----------
//     @Test
//     void nextSegmentEquals_specialCharacters() {
//         NameIterator it = new NameIterator("foo-bar_123.baz");
//         assertTrue(it.nextSegmentEquals("foo-bar_123"), "Segment containing hyphen and underscore must match exactly");
//     }

    // ---------- case sensitivity ----------
//     @Test
//     void nextSegmentEquals_caseSensitivity() {
//         NameIterator it = new NameIterator("foo.bar");
//         assertFalse(it.nextSegmentEquals("Foo"), "Comparison must be case‑sensitive");
//     }

    // ---------- segment length exceeds MAX_LENGTH ----------
//     @Test
//     void nextSegmentEquals_exceedsMaxLength() {
//         // Build a string longer than the allowed maximum
//         StringBuilder sb = new StringBuilder(NameIterator.MAX_LENGTH + 1);
//         for (int i = 0; i < NameIterator.MAX_LENGTH + 1; i++) {
//             sb.append('a');
//         }
//         String tooLong = sb.toString();
//         NameIterator it = new NameIterator("dummy");
//         // The contract expects an IllegalArgumentException
//         assertThrows(IllegalArgumentException.class, () -> it.nextSegmentEquals(tooLong), "String longer than MAX_LENGTH must cause IllegalArgumentException");
//     }
}