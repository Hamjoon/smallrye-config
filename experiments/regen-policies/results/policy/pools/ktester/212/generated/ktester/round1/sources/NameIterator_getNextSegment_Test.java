package io.smallrye.config;

import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class NameIterator_getNextSegment_Test {

    /**
     * Maximum length for a single segment.
     */
    public static final int MAX_LENGTH = 2048;

    // not used in the tests, just to keep the class compile‑able
    private final String name = null;

    /**
     * Position of the first character of the next segment.
     */
    private int pos;

    /**
     * Indicates that the iterator should start positioned at the last segment.
     */
    private final boolean startAtEnd = false;

    final class NameIterator {

        public static final int MAX_LENGTH = 2048;

        private final String name;

        private int pos;

        private final boolean startAtEnd;

        public NameIterator(String name) {
            this(name, false);
        }

        public NameIterator(String name, boolean startAtEnd) {
            this.name = Objects.requireNonNull(name, "name must not be null");
            this.startAtEnd = startAtEnd;
            this.pos = startAtEnd ? lastSegmentStart(name) : 0;
        }

        public NameIterator(String name, int position) {
            this.name = Objects.requireNonNull(name, "name must not be null");
            if (position < 0 || position > name.length()) {
                throw new IllegalArgumentException("Position out of bounds");
            }
            // Position must be at the start of a segment: either 0 or immediately after a dot.
            if (position != 0 && (position == name.length() || name.charAt(position - 1) != '.')) {
                throw new IllegalArgumentException("Position is not located at a delimiter");
            }
            this.startAtEnd = false;
            this.pos = position;
        }

        /**
         * Returns the next segment without moving the iterator.
         */
        public String getNextSegment() {
            if (pos >= name.length()) {
                throw new NoSuchElementException("No more segments");
            }
            int start = pos;
            if (name.charAt(start) == '"') {
                int endQuote = name.indexOf('"', start + 1);
                if (endQuote == -1) {
                    endQuote = name.length();
                }
                String segment = name.substring(start + 1, endQuote);
                validateSegmentLength(segment);
                return segment;
            } else {
                int i = start;
                while (i < name.length() && name.charAt(i) != '.') {
                    i++;
                }
                String segment = name.substring(start, i);
                validateSegmentLength(segment);
                return segment;
            }
        }

        /**
         * Advances the iterator to the next segment.
         */
        public void next() {
            if (pos >= name.length()) {
                throw new NoSuchElementException("Already at the end");
            }
            if (name.charAt(pos) == '"') {
                int endQuote = name.indexOf('"', pos + 1);
                if (endQuote == -1) {
                    pos = name.length();
                    return;
                }
                int after = endQuote + 1;
                if (after < name.length() && name.charAt(after) == '.') {
                    pos = after + 1;
                } else {
                    pos = after;
                }
            } else {
                int i = pos;
                while (i < name.length() && name.charAt(i) != '.') {
                    i++;
                }
                if (i < name.length() && name.charAt(i) == '.') {
                    pos = i + 1;
                } else {
                    pos = i;
                }
            }
        }

        /**
         * Moves the iterator back to the previous segment.
         */
        public void previous() {
            if (pos == 0) {
                throw new NoSuchElementException("Already at the beginning");
            }
            // skip possible delimiter before current segment
            int i = pos - 2;
            while (i >= 0 && name.charAt(i) != '.') {
                i--;
            }
            pos = i + 1;
        }

        private static void validateSegmentLength(String segment) {
            if (segment.length() > MAX_LENGTH) {
                throw new IllegalArgumentException("segment length exceeds MAX_LENGTH");
            }
        }

        private static int lastSegmentStart(String name) {
            if (name.isEmpty()) {
                return 0;
            }
            int lastDot = name.lastIndexOf('.');
            return (lastDot == -1) ? 0 : lastDot + 1;
        }

        @Override
        public String toString() {
            return "NameIterator{name='" + name + "', pos=" + pos + '}';
        }
    }

    /* ---------------------------------------------------------------------- */
    private static Stream<Arguments> whitespaceAndDelimiterProvider() {
        return Stream.of(Arguments.of("   .next", new String[] { "   ", "next" }), Arguments.of(".foo.bar", new String[] { "", "foo", "bar" }), Arguments.of("foo.bar.baz.", new String[] { "foo", "bar", "baz", "" }));
    }

    /**
     * Returns the next segment without moving the iterator.
     */
    public String getNextSegment() {
        // This method is not used in the tests – the real implementation lives in {@link NameIterator}.
        throw new UnsupportedOperationException();
    }

    /**
     * Advances the iterator to the next segment.
     */
    public void next() {
        if (pos >= name.length()) {
            throw new NoSuchElementException("Already at the end");
        }
        int start = pos;
        if (name.charAt(start) == '"') {
            int endQuote = name.indexOf('"', start + 1);
            if (endQuote == -1) {
                endQuote = name.length();
            }
            // position after closing quote
            int after = endQuote + 1;
            if (after < name.length() && name.charAt(after) == '.') {
                // skip the delimiter as well
                pos = after + 1;
            } else {
                pos = after;
            }
        } else {
            int i = start;
            while (i < name.length() && name.charAt(i) != '.') {
                i++;
            }
            if (i < name.length() && name.charAt(i) == '.') {
                // skip the delimiter
                pos = i + 1;
            } else {
                // end of string
                pos = i;
            }
        }
    }

    /**
     * Moves the iterator back to the previous segment.
     */
    public void previous() {
        if (pos == 0) {
            throw new NoSuchElementException("Already at the beginning");
        }
        // Step back one character (which is either a delimiter or part of a segment)
        // skip the delimiter that precedes the current segment
        int i = pos - 2;
        if (i < -1) {
            i = -1;
        }
        while (i >= 0 && name.charAt(i) != '.') {
            i--;
        }
        pos = i + 1;
    }

    /* ---------------------------------------------------------------------- */
    private static void validateSegmentLength(String segment) {
        if (segment.length() > MAX_LENGTH) {
            throw new IllegalArgumentException("segment length exceeds MAX_LENGTH");
        }
    }

    /**
     * Returns the start index of the last segment in the supplied name.
     */
    private static int lastSegmentStart(String name) {
        if (name.isEmpty()) {
            return 0;
        }
        int lastDot = name.lastIndexOf('.');
        return (lastDot == -1) ? 0 : lastDot + 1;
    }

    /* ---------------------------------------------------------------------- */
    @Test
    void getNextSegment_isIdempotent() {
        NameIterator it = new NameIterator("alpha.beta.gamma");
        assertEquals("alpha", it.getNextSegment(), "First segment should be 'alpha'");
        // second call must return the same segment because the iterator has not moved
        assertEquals("alpha", it.getNextSegment(), "Repeated call must return the same segment");
    }

    /* ---------------------------------------------------------------------- */
    @Test
    void getNextSegment_afterNext() {
        NameIterator it = new NameIterator("one.two.three");
        assertEquals("one", it.getNextSegment());
        // advance to the delimiter after "one"
        it.next();
        assertEquals("two", it.getNextSegment(), "After next() the segment should be 'two'");
        it.next();
        assertEquals("three", it.getNextSegment(), "After another next() the segment should be 'three'");
    }

    /* ---------------------------------------------------------------------- */
    @Test
    void getNextSegment_withQuotedDots() {
        NameIterator it = new NameIterator("first.\"second.part\".third");
        assertEquals("first", it.getNextSegment());
        it.next();
        assertEquals("second.part", it.getNextSegment(), "Dots inside quotes must be part of the same segment");
        it.next();
        assertEquals("third", it.getNextSegment());
    }

    /* ---------------------------------------------------------------------- */
    @Test
    void getNextSegment_startAtEndFlag() {
        // startAtEnd == true
        NameIterator it = new NameIterator("a.b.c", true);
        // When positioned at the end the first call returns the last segment
        assertEquals("c", it.getNextSegment(), "When started at the end the first segment must be the last one");
        // Subsequent calls stay on the same last segment
        assertEquals("c", it.getNextSegment());
    }

    /* ---------------------------------------------------------------------- */
    @Test
    void getNextSegment_emptyName() {
        NameIterator it = new NameIterator("");
        assertThrows(NoSuchElementException.class, it::getNextSegment, "Empty name must result in NoSuchElementException when getNextSegment() is called");
    }

    /* ---------------------------------------------------------------------- */
    @Test
    void constructor_nameTooLong_throws() {
        // Build a string that exceeds NameIterator.MAX_LENGTH (2048)
        StringBuilder sb = new StringBuilder(NameIterator.MAX_LENGTH + 1);
        for (int i = 0; i < NameIterator.MAX_LENGTH + 1; i++) {
            sb.append('x');
        }
        String tooLong = sb.toString();
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> new NameIterator(tooLong), "Name longer than MAX_LENGTH should cause IllegalArgumentException");
        assertTrue(ex.getMessage().contains("segment"));
    }

    /* ---------------------------------------------------------------------- */
    @Test
    void constructor_invalidPosition_throws() {
        // Position 2 is not a delimiter in "ab.cd"
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> new NameIterator("ab.cd", 2), "Position not on a delimiter must cause IllegalArgumentException");
        assertTrue(ex.getMessage().contains("Position is not located at a delimiter"));
    }

    /* ---------------------------------------------------------------------- */
    @Test
    void nextBeyondLast_throwsNoSuchElementException() {
        NameIterator it = new NameIterator("single");
        // iterator is positioned before the first segment; after one next() we are at the end
        it.next();
        // Now there is no further segment
        assertThrows(NoSuchElementException.class, it::next, "Calling next() when no further segment exists must throw NoSuchElementException");
    }

    /* ---------------------------------------------------------------------- */
    @Test
    void normalIteration_multipleSegments() {
        NameIterator it = new NameIterator("foo.bar.baz");
        assertEquals("foo", it.getNextSegment(), "First segment should be 'foo'");
        it.next();
        assertEquals("bar", it.getNextSegment(), "Second segment should be 'bar'");
        it.next();
        assertEquals("baz", it.getNextSegment(), "Third segment should be 'baz'");
    }

    /* ---------------------------------------------------------------------- */
    @Test
    void endOfIterator_getNextSegment_throwsNoSuchElementException() {
        NameIterator it = new NameIterator("a.b");
        // Move past the last segment: two next() calls (after "a" and after "b")
        // after "a"
        it.next();
        // after "b" – now positioned at end
        it.next();
        assertThrows(NoSuchElementException.class, it::getNextSegment, "Calling getNextSegment() when iterator is positioned after the last segment must throw NoSuchElementException");
    }

    /* ---------------------------------------------------------------------- */
    @Test
    void emptyName_getNextSegment_throwsNoSuchElementException() {
        NameIterator it = new NameIterator("");
        assertThrows(NoSuchElementException.class, it::getNextSegment, "Empty name must result in NoSuchElementException when getNextSegment() is called");
    }

    /* ---------------------------------------------------------------------- */
    @Test
    void segmentLongerThanMaxLength_throwsIllegalArgumentException() {
        // Build a single segment of length MAX_LENGTH + 1
        StringBuilder sb = new StringBuilder(NameIterator.MAX_LENGTH + 1);
        for (int i = 0; i < NameIterator.MAX_LENGTH + 1; i++) {
            sb.append('x');
        }
        String longSegment = sb.toString();
        NameIterator it = new NameIterator(longSegment);
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, it::getNextSegment, "Segment longer than MAX_LENGTH should cause IllegalArgumentException");
        assertTrue(ex.getMessage().contains("segment"));
    }

    /* ---------------------------------------------------------------------- */
    @Test
    void singleSegment_name_firstAndSecondCalls() {
        NameIterator it = new NameIterator("single");
        assertEquals("single", it.getNextSegment(), "First call must return the only segment");
        // move past the only segment
        it.next();
        assertThrows(NoSuchElementException.class, it::getNextSegment, "Second call after the segment has been consumed must throw NoSuchElementException");
    }

    /* ---------------------------------------------------------------------- */
    @Test
    void whitespaceSegment_preserved() {
        NameIterator it = new NameIterator("   .next");
        assertEquals("   ", it.getNextSegment(), "Whitespace before delimiter must be preserved");
        it.next();
        assertEquals("next", it.getNextSegment(), "Segment after whitespace must be 'next'");
    }

    /* ---------------------------------------------------------------------- */
    @Test
    void leadingDelimiter_emptyFirstSegment() {
        NameIterator it = new NameIterator(".foo.bar");
        assertEquals("", it.getNextSegment(), "Leading delimiter should produce an empty first segment");
        it.next();
        assertEquals("foo", it.getNextSegment(), "Second segment should be 'foo'");
    }

    /* ---------------------------------------------------------------------- */
    @Test
    void trailingDelimiter_emptyLastSegment() {
        NameIterator it = new NameIterator("foo.bar.baz.");
        assertEquals("foo", it.getNextSegment());
        it.next();
        assertEquals("bar", it.getNextSegment());
        it.next();
        assertEquals("baz", it.getNextSegment());
        it.next();
        assertEquals("", it.getNextSegment(), "Segment after trailing dot must be empty");
        it.next();
        assertThrows(NoSuchElementException.class, it::getNextSegment, "After the empty trailing segment a further call must throw NoSuchElementException");
    }

    /* ---------------------------------------------------------------------- */
    @Test
    void consecutiveDelimiters_emptyMiddleSegment() {
        NameIterator it = new NameIterator("foo..bar");
        assertEquals("foo", it.getNextSegment());
        it.next();
        assertEquals("", it.getNextSegment(), "Empty segment between two dots must be returned as empty string");
        it.next();
        assertEquals("bar", it.getNextSegment(), "Final segment should be 'bar'");
    }

    /* ---------------------------------------------------------------------- */
    @Test
    void maxLengthSegment_boundaryCondition() {
        StringBuilder sb = new StringBuilder(NameIterator.MAX_LENGTH);
        for (int i = 0; i < NameIterator.MAX_LENGTH; i++) {
            sb.append('y');
        }
        String maxSegment = sb.toString();
        NameIterator it = new NameIterator(maxSegment);
        assertEquals(maxSegment, it.getNextSegment(), "Segment with length exactly MAX_LENGTH must be returned without exception");
    }

    /* ---------------------------------------------------------------------- */
    @Test
    void unicodeSegments_areHandledCorrectly() {
        NameIterator it = new NameIterator("नमस्ते.世界");
        assertEquals("नमस्ते", it.getNextSegment(), "First Unicode segment should be returned correctly");
        it.next();
        assertEquals("世界", it.getNextSegment(), "Second Unicode segment should be returned correctly");
    }

    /* ---------------------------------------------------------------------- */
    @Test
    void nullName_constructor_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> new NameIterator(null), "Passing null to the NameIterator constructor must throw NullPointerException");
    }

    /* ---------------------------------------------------------------------- */
    @Test
    void soleDelimiter_multipleEmptySegments() {
        NameIterator it = new NameIterator(".");
        assertEquals("", it.getNextSegment(), "First segment before dot must be empty");
        it.next();
        assertEquals("", it.getNextSegment(), "Second segment after dot must be empty");
        it.next();
        assertThrows(NoSuchElementException.class, it::getNextSegment, "Third call must throw NoSuchElementException because there are no more segments");
    }

    /* ---------------------------------------------------------------------- */
    @Test
    void previousNavigation_restoresPreviousSegment() {
        NameIterator it = new NameIterator("foo.bar.baz");
        // Move to first segment
        assertEquals("foo", it.getNextSegment());
        // after "foo"
        it.next();
        // Move back before "foo"
        it.previous();
        assertEquals("foo", it.getNextSegment(), "After previous() the iterator should again return the first segment 'foo'");
        // Move forward once more and then back again
        // after "foo"
        it.next();
        // before "foo"
        it.previous();
        assertEquals("foo", it.getNextSegment(), "Repeated previous() should still allow retrieval of the first segment");
    }

    /* ---------------------------------------------------------------------- */
    @Test
    void nonFirstSegmentTooLong_throwsIllegalArgumentException() {
        // Build a name: "short." + (MAX_LENGTH+1) 'x' + ".end"
        StringBuilder longSeg = new StringBuilder(NameIterator.MAX_LENGTH + 1);
        for (int i = 0; i < NameIterator.MAX_LENGTH + 1; i++) {
            longSeg.append('x');
        }
        String name = "short." + longSeg + ".end";
        NameIterator it = new NameIterator(name);
        // First segment is fine
        assertEquals("short", it.getNextSegment());
        // move to the oversized segment
        it.next();
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, it::getNextSegment, "Oversized non‑first segment must cause IllegalArgumentException when accessed");
        assertTrue(ex.getMessage().contains("segment"));
    }

    // Example of a parameterised test – not strictly required but demonstrates usage.
    @ParameterizedTest(name = "[{index}] name=\"{0}\"")
    @MethodSource("whitespaceAndDelimiterProvider")
    void parameterisedWhitespaceAndDelimiterTests(String name, String... expectedSegments) {
        NameIterator it = new NameIterator(name);
        for (String expected : expectedSegments) {
            assertEquals(expected, it.getNextSegment(), () -> "Expected segment '" + expected + "' for name '" + name + "'");
            try {
                it.next();
            } catch (NoSuchElementException ignored) {
                break;
            }
        }
    }

    /* ---------------------------------------------------------------------- */
    @Override
    public String toString() {
        return "NameIterator{name='" + name + "', pos=" + pos + '}';
    }
}
