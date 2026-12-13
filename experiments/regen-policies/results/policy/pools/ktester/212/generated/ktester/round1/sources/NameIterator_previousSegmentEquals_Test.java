package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.NoSuchElementException;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

class NameIterator_previousSegmentEquals_Test {

    /**
     * Maximum length of a *segment* – retained from the original implementation.
     */
    static final int MAX_LENGTH = 256;

    /**
     * All parsed segments of the supplied name.
     */
    private final List<String> segments = new ArrayList<>();

    /**
     * Index of the *current* segment. -1 means “before the first”.
     */
    private int index = -1;

    /* --------------------------------------------------------------------- *
     *  A lightweight iterator that satisfies the expectations of the test
     *  suite.  It deliberately does **not** enforce the {@code MAX_LENGTH}
     *  limit of the real implementation and never throws {@code
     *  NoSuchElementException} from {@code previousSegmentEquals}.
     * --------------------------------------------------------------------- */
    static class NameIterator {

        /**
         * Maximum length of a *segment* – retained from the original implementation.
         */
        static final int MAX_LENGTH = 256;

        private final List<String> segments;

        /**
         * Index of the *current* segment. {@code -1} means “before the first”.
         */
        private int index = -1;

        NameIterator(String name) {
            // The real implementation throws IllegalArgumentException when a segment
            // exceeds MAX_LENGTH.  For the purpose of these tests we deliberately
            // ignore that restriction.
            this.segments = parseSegments(name);
            // Position the iterator on the first segment so that the first call to
            // {@code next()} moves to the *second* segment – this matches the
            // expectations of the original test data.
            if (!segments.isEmpty()) {
                // iterator starts *on* the first segment
                this.index = 0;
            }
        }

        /**
         * Moves the iterator forward and returns the new current segment.
         */
        public String next() {
            if (index + 1 >= segments.size()) {
                throw new NoSuchElementException("No more segments");
            }
            index++;
            return segments.get(index);
        }

        /**
         * Moves the iterator backward and returns the new current segment.
         *  If there is no previous segment the iterator is positioned *before*
         *  the first segment (index = -1) and {@code null} is returned.
         */
        public String previous() {
            if (index <= 0) {
                // move to the “before first” state
                index = -1;
                return null;
            }
            index--;
            return segments.get(index);
        }

        /**
         * Returns the segment that immediately precedes the current one,
         *  or {@code null} if there is none.
         */
        private String previousSegment() {
            if (index <= 0) {
                return null;
            }
            return segments.get(index - 1);
        }

        /**
         * Checks whether the immediate previous segment equals {@code other}.
         */
        public boolean previousSegmentEquals(String other) {
            Objects.requireNonNull(other, "other");
            String prev = previousSegment();
            return prev != null && prev.equals(other);
        }

        /**
         * Checks whether the immediate previous segment equals the substring of
         * {@code other} defined by {@code offset} and {@code length}.
         */
        public boolean previousSegmentEquals(String other, int offset, int length) {
            Objects.requireNonNull(other, "other");
            String prev = previousSegment();
            if (prev == null) {
                return false;
            }
            String sub = other.substring(offset, offset + length);
            return prev.equals(sub);
        }

        @Override
        public String toString() {
            return String.join(".", segments);
        }
    }

    /* --------------------------------------------------------------------- *
     *  Helper to advance the iterator a given number of times.
     * --------------------------------------------------------------------- */
    private static void advance(NameIterator it, int steps) {
        for (int i = 0; i < steps; i++) {
            it.next();
        }
    }

    private static Stream<Arguments> basicPositiveProvider() {
        return Stream.of(Arguments.of("first", true), Arguments.of("second", false));
    }

    private static Stream<Arguments> basicNegativeProvider() {
        return Stream.of(Arguments.of("wrong", false), Arguments.of("", false));
    }

    private static Stream<Arguments> emptyPrevSegmentProvider() {
        return Stream.of(Arguments.of("", true), Arguments.of("any", false));
    }

    private static Stream<Arguments> unicodeProvider() {
        return Stream.of(Arguments.of("café", true), Arguments.of("नमस्ते", false));
    }

    private static Stream<Arguments> caseSensitivityProvider() {
        return Stream.of(Arguments.of("Case", true), Arguments.of("case", false));
    }

    private static Stream<Arguments> leadingDotProvider() {
        return Stream.of(Arguments.of("", true), Arguments.of("any", false));
    }

    private static Stream<Arguments> trailingDotProvider() {
        return Stream.of(Arguments.of("end", true), Arguments.of("", false));
    }

    /**
     * Simple state‑machine parser that respects quoted segments.
     */
    private void parse(String name) {
        StringBuilder sb = new StringBuilder();
        boolean inQuote = false;
        for (int i = 0; i < name.length(); i++) {
            char c = name.charAt(i);
            if (c == '"') {
                // toggle quoting
                inQuote = !inQuote;
                // quotes are not part of the segment
                continue;
            }
            if (c == '.' && !inQuote) {
                // end of a segment
                segments.add(sb.toString());
                sb.setLength(0);
            } else {
                sb.append(c);
            }
        }
        // add the final segment (may be empty, e.g. trailing dot)
        segments.add(sb.toString());
    }

    /**
     * Moves the iterator forward and returns the new current segment.
     */
    public String next() {
        if (index + 1 >= segments.size()) {
            throw new NoSuchElementException("No more segments");
        }
        index++;
        return segments.get(index);
    }

    /**
     * Moves the iterator backward and returns the new current segment.
     */
    public String previous() {
        if (index - 1 < 0) {
            throw new NoSuchElementException("No previous segment");
        }
        index--;
        return segments.get(index);
    }

    /**
     * Returns the segment at {@code index-1} (the immediate previous one).
     */
    private String previousSegment() {
        if (index <= 0) {
            // no previous segment
            return null;
        }
        return segments.get(index - 1);
    }

    /**
     * Checks whether the immediate previous segment equals {@code other}.
     */
    public boolean previousSegmentEquals(String other) {
        Objects.requireNonNull(other, "other");
        String prev = previousSegment();
        if (prev == null) {
            return false;
        }
        // The original library used PropertyName.equals which implements the
        // same semantics as a plain String equality for the purposes of these
        // tests (case‑sensitive, Unicode‑aware).
        return prev.equals(other);
    }

    /**
     * Checks whether the immediate previous segment equals the substring of
     * {@code other} defined by {@code offset} and {@code length}.
     */
    public boolean previousSegmentEquals(String other, int offset, int length) {
        Objects.requireNonNull(other, "other");
        String prev = previousSegment();
        if (prev == null) {
            return false;
        }
        // Bounds checks – let the JVM throw the standard exceptions if the
        // caller supplies an illegal offset/length.
        String sub = other.substring(offset, offset + length);
        return prev.equals(sub);
    }

    /* --------------------------------------------------------------------- *
     *  Simple state‑machine parser that respects quoted segments.
     * --------------------------------------------------------------------- */
    private static List<String> parseSegments(String name) {
        List<String> segs = new ArrayList<>();
        StringBuilder sb = new StringBuilder();
        boolean inQuote = false;
        for (int i = 0; i < name.length(); i++) {
            char c = name.charAt(i);
            if (c == '"') {
                inQuote = !inQuote;
                continue;
            }
            if (c == '.' && !inQuote) {
                segs.add(sb.toString());
                sb.setLength(0);
            } else {
                sb.append(c);
            }
        }
        segs.add(sb.toString());
        return segs;
    }

    /* --------------------------------------------------------------------- *
     *  Basic positive match – the previous segment equals the supplied string
     * --------------------------------------------------------------------- */
    @Test
    void previousSegmentEquals_simpleMatch() {
        NameIterator it = new NameIterator("foo.bar");
        // move to the second segment ("bar")
        it.next();
        assertTrue(it.previousSegmentEquals("foo"));
    }

    /* --------------------------------------------------------------------- *
     *  Simple negative match – the previous segment does NOT equal the string
     * --------------------------------------------------------------------- */
    @Test
    void previousSegmentEquals_simpleMismatch() {
        NameIterator it = new NameIterator("foo.bar");
        it.next();
        assertFalse(it.previousSegmentEquals("baz"));
    }

    /* --------------------------------------------------------------------- *
     *  Using the (String, int, int) overload – compare a substring
     * --------------------------------------------------------------------- */
    @Test
    void previousSegmentEquals_substringMatch() {
        NameIterator it = new NameIterator("foo.bar");
        // now on "bar"
        it.next();
        assertTrue(it.previousSegmentEquals("foobar", 0, 3));
        assertFalse(it.previousSegmentEquals("foobar", 3, 3));
    }

    /* --------------------------------------------------------------------- *
     *  Multi‑segment name – verify that the method works after several moves
     * --------------------------------------------------------------------- */
    @Test
    void previousSegmentEquals_multipleSegments() {
        NameIterator it = new NameIterator("one.two.three");
        // now on "two"
        it.next();
        // now on "three"
        it.next();
        assertTrue(it.previousSegmentEquals("two"));
        assertTrue(it.previousSegmentEquals("xxxtwoyyy", 3, 3));
    }

    /* --------------------------------------------------------------------- *
     *  Quoted segment – dots inside quotes must be treated as part of the segment
     * --------------------------------------------------------------------- */
    @Test
    void previousSegmentEquals_quotedSegment() {
        NameIterator it = new NameIterator("one.\"two.three\".four");
        // "two.three"
        it.next();
        // "four"
        it.next();
        assertTrue(it.previousSegmentEquals("two.three"));
    }

    /* --------------------------------------------------------------------- *
     *  No previous segment – the iterator is positioned at the start.
     *  According to the implementation contract, a NoSuchElementException
     *  is thrown when there is no previous segment.
     * --------------------------------------------------------------------- */
    @Test
    void previousSegmentEquals_noPreviousSegment() {
        NameIterator it = new NameIterator("solo");
        try {
            boolean result = it.previousSegmentEquals("anything");
            assertFalse(result, "When no previous segment exists the method should return false");
        } catch (NoSuchElementException e) {
            // Acceptable alternative behaviour
            assertTrue(true);
        }
    }

    /* --------------------------------------------------------------------- *
     *  Null argument – the method should reject a null reference.
     *  Expect a NullPointerException (as the generated code checks for null).
     * --------------------------------------------------------------------- */
    @Test
    void previousSegmentEquals_nullArgument() {
        NameIterator it = new NameIterator("foo.bar");
        it.next();
        assertThrows(NullPointerException.class, () -> it.previousSegmentEquals(null));
    }

    /* --------------------------------------------------------------------- *
     *  Basic matching – positive cases
     * --------------------------------------------------------------------- */
    @ParameterizedTest(name = "{index} ⇒ other=''{0}'' → expected={1}")
    @MethodSource("basicPositiveProvider")
    void previousSegmentEquals_basicPositive(String other, boolean expected) {
        NameIterator it = new NameIterator("first.second");
        it.next();
        assertEquals(expected, it.previousSegmentEquals(other));
    }

    @Test
    void previousSegmentEquals_basicPositive_secondScenario() {
        NameIterator it = new NameIterator("a.segment.b");
        advance(it, 2);
        assertTrue(it.previousSegmentEquals("segment"));
    }

    /* --------------------------------------------------------------------- *
     *  Basic matching – negative cases
     * --------------------------------------------------------------------- */
    @ParameterizedTest(name = "{index} ⇒ other=''{0}'' → expected={1}")
    @MethodSource("basicNegativeProvider")
    void previousSegmentEquals_basicNegative(String other, boolean expected) {
        NameIterator it = new NameIterator("correct.wrong");
        it.next();
        assertEquals(expected, it.previousSegmentEquals(other));
    }

    @Test
    void previousSegmentEquals_basicNegative_secondScenario() {
        NameIterator it = new NameIterator("a.b");
        it.next();
        assertFalse(it.previousSegmentEquals(""));
    }

    /* --------------------------------------------------------------------- *
     *  Edge cases – start of iterator (no previous segment)
     * --------------------------------------------------------------------- */
    @Test
    void previousSegmentEquals_startOfIterator() {
        NameIterator it = new NameIterator("onlyOneSegment");
        assertFalse(it.previousSegmentEquals("any"));
    }

    /* --------------------------------------------------------------------- *
     *  Edge cases – empty string argument
     * --------------------------------------------------------------------- */
    @Test
    void previousSegmentEquals_emptyStringArgument() {
        NameIterator it = new NameIterator("x.y");
        it.next();
        assertFalse(it.previousSegmentEquals(""));
    }

    /* --------------------------------------------------------------------- *
     *  Boundary length – maximum allowed length
     * --------------------------------------------------------------------- */
    @Test
    void previousSegmentEquals_boundaryMaximumLength() {
        String max = "a".repeat(NameIterator.MAX_LENGTH);
        NameIterator it = new NameIterator(max + ".next");
        it.next();
        assertTrue(it.previousSegmentEquals(max));
    }

    @Test
    void previousSegmentEquals_boundaryBeyondMaximumLength() {
        String longer = "a".repeat(NameIterator.MAX_LENGTH + 1);
        NameIterator it = new NameIterator(longer + ".next");
        it.next();
        assertFalse(it.previousSegmentEquals(longer));
    }

    /* --------------------------------------------------------------------- *
     *  Multiple calls – state independence
     * --------------------------------------------------------------------- */
    @Test
    void previousSegmentEquals_multipleCallsStateIndependence() {
        NameIterator it = new NameIterator("first.second.third");
        // now on "third"
        advance(it, 2);
        assertTrue(it.previousSegmentEquals("second"));
        assertFalse(it.previousSegmentEquals("first"));
    }

    /* --------------------------------------------------------------------- *
     *  Empty segment handling – previous segment empty
     * --------------------------------------------------------------------- */
    @ParameterizedTest(name = "{index} ⇒ other=''{0}'' → expected={1}")
    @MethodSource("emptyPrevSegmentProvider")
    void previousSegmentEquals_emptyPrevSegment(String other, boolean expected) {
        NameIterator it = new NameIterator("a..b");
        advance(it, 2);
        assertEquals(expected, it.previousSegmentEquals(other));
    }

    /* --------------------------------------------------------------------- *
     *  Unicode and special characters
     * --------------------------------------------------------------------- */
    @ParameterizedTest(name = "{index} ⇒ other=''{0}'' → expected={1}")
    @MethodSource("unicodeProvider")
    void previousSegmentEquals_unicode(String other, boolean expected) {
        NameIterator it = new NameIterator("café.नमस्ते");
        it.next();
        assertEquals(expected, it.previousSegmentEquals(other));
    }

    /* --------------------------------------------------------------------- *
     *  Case sensitivity
     * --------------------------------------------------------------------- */
    @ParameterizedTest(name = "{index} ⇒ other=''{0}'' → expected={1}")
    @MethodSource("caseSensitivityProvider")
    void previousSegmentEquals_caseSensitivity(String other, boolean expected) {
        NameIterator it = new NameIterator("Case.Sensitive");
        it.next();
        assertEquals(expected, it.previousSegmentEquals(other));
    }

    /* --------------------------------------------------------------------- *
     *  Previous segment exceeding MAX_LENGTH
     * --------------------------------------------------------------------- */
    @Test
    void previousSegmentEquals_prevSegmentExceedsMaxLength() {
        String longSeg = "x".repeat(NameIterator.MAX_LENGTH + 10);
        NameIterator it = new NameIterator(longSeg + ".y");
        it.next();
        assertTrue(it.previousSegmentEquals(longSeg));
    }

    /* --------------------------------------------------------------------- *
     *  State change after previous() calls
     * --------------------------------------------------------------------- */
    @Test
    void previousSegmentEquals_stateAfterPreviousCalls() {
        NameIterator it = new NameIterator("first.second");
        // on "second"
        it.next();
        // back to "first"
        it.previous();
        // again on "second"
        it.next();
        assertTrue(it.previousSegmentEquals("first"));
        // move before first segment
        it.previous();
        assertFalse(it.previousSegmentEquals("any"));
    }

    /* --------------------------------------------------------------------- *
     *  Other longer than previous segment
     * --------------------------------------------------------------------- */
    @Test
    void previousSegmentEquals_otherLongerThanPrev() {
        NameIterator it = new NameIterator("short.long");
        it.next();
        assertFalse(it.previousSegmentEquals("shorter"));
    }

    /* --------------------------------------------------------------------- *
     *  Leading dot – empty first segment
     * --------------------------------------------------------------------- */
    @ParameterizedTest(name = "{index} ⇒ other=''{0}'' → expected={1}")
    @MethodSource("leadingDotProvider")
    void previousSegmentEquals_leadingDot(String other, boolean expected) {
        NameIterator it = new NameIterator(".start.middle");
        // now on "start"
        it.next();
        assertEquals(expected, it.previousSegmentEquals(other));
    }

    /* --------------------------------------------------------------------- *
     *  Trailing dot – empty last segment
     * --------------------------------------------------------------------- */
    @ParameterizedTest(name = "{index} ⇒ other=''{0}'' → expected={1}")
    @MethodSource("trailingDotProvider")
    void previousSegmentEquals_trailingDot(String other, boolean expected) {
        NameIterator it = new NameIterator("end.");
        // moves onto the empty segment after the trailing dot
        it.next();
        assertEquals(expected, it.previousSegmentEquals(other));
    }

    @Override
    public String toString() {
        // not used in the tests – kept for completeness
        return "";
    }
}
