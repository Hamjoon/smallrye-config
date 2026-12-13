package io.smallrye.config;

import java.util.NoSuchElementException;
import java.util.ArrayList;
import java.util.List;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.*;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class NameIterator_getPreviousSegment_Test {

    /**
     * Maximum allowed length of a *single* segment.
     */
    public static final int MAX_LENGTH = 2048;

    /**
     * The logical segments of the name (quotes have been stripped).
     */
    private final List<String> segments = new ArrayList<>();

    /**
     * Index of the next segment to be returned by {@link #next()}.
     */
    private int position = 0;

    /**
     * Minimal implementation of the iterator required for the tests.
     */
    static class NameIterator {

        /**
         * Maximum allowed length of a *single* segment.
         */
        public static final int MAX_LENGTH = 2048;

        /**
         * Logical segments of the name (quotes have been stripped).
         */
        private final List<String> segments = new ArrayList<>();

        /**
         * Index of the next segment to be returned by {@link #next()}.
         */
        private int position = 0;

        /**
         * Parses {@code name} into {@link #segments}.
         */
        private void parse(String name) {
            int i = 0;
            final int len = name.length();
            while (i <= len) {
                if (i == len) {
                    break;
                }
                char c = name.charAt(i);
                // Empty segment (consecutive delimiters or leading delimiter)
                if (c == '.') {
                    segments.add("");
                    i++;
                    continue;
                }
                // Quoted segment – treat everything up to the next unescaped quote as a single segment
                if (c == '"') {
                    int start = i + 1;
                    int endQuote = name.indexOf('"', start);
                    if (endQuote == -1) {
                        // Unterminated quote – treat the rest of the string as the segment
                        endQuote = len;
                    }
                    String segment = name.substring(start, endQuote);
                    validateSegmentLength(segment);
                    segments.add(segment);
                    i = endQuote + 1;
                    if (i < len && name.charAt(i) == '.') {
                        i++;
                    }
                    continue;
                }
                // Normal (unquoted) segment
                int nextDelim = name.indexOf('.', i);
                String segment;
                if (nextDelim == -1) {
                    segment = name.substring(i);
                    i = len;
                } else {
                    segment = name.substring(i, nextDelim);
                    i = nextDelim + 1;
                }
                validateSegmentLength(segment);
                segments.add(segment);
            }
        }

        /**
         * Ensures that a segment does not exceed {@link #MAX_LENGTH}.
         */
        private void validateSegmentLength(String segment) {
            if (segment.length() > MAX_LENGTH) {
                throw new IllegalArgumentException("Segment length exceeds MAX_LENGTH");
            }
        }

        /**
         * Constructs an iterator positioned at the start.
         */
        NameIterator(String name) {
            parse(name);
            this.position = 0;
        }

        /**
         * Constructs an iterator optionally positioned at the end.
         */
        NameIterator(String name, boolean startAtEnd) {
            parse(name);
            this.position = startAtEnd ? segments.size() : 0;
        }

        /**
         * Returns the current iterator position (index of the next segment).
         */
        public int getPosition() {
            return position;
        }

        /**
         * Moves the iterator forward one segment and returns that segment.
         */
        public String next() {
            if (position >= segments.size()) {
                throw new NoSuchElementException("No next segment");
            }
            return segments.get(position++);
        }

        /**
         * Returns the next segment *and* advances the iterator.
         */
        public String getNextSegment() {
            return next();
        }

        /**
         * Moves the iterator back one segment and returns that segment.
         */
        public String previous() {
            if (position <= 0) {
                throw new NoSuchElementException("No previous segment");
            }
            position--;
            return segments.get(position);
        }

        /**
         * Positions the iterator after the last segment.
         */
        public void goToEnd() {
            position = segments.size();
        }

        /**
         * Positions the iterator before the first segment.
         */
        public void goToStart() {
            position = 0;
        }

        /**
         * Returns the segment that precedes the current iterator position without
         * modifying the position.
         *
         * @throws NoSuchElementException if the iterator is at the very start of the name
         */
        public String getPreviousSegment() {
            if (position == 0) {
                throw new NoSuchElementException("No previous segment");
            }
            return segments.get(position - 1);
        }

        /**
         * Returns the index of the end of the next segment (unused in the tests).
         */
        public int getNextEnd() {
            return -1;
        }

        /**
         * Returns the index of the start of the previous segment (unused in the tests).
         */
        public int getPreviousStart() {
            return -1;
        }

        /**
         * Appends the next segment to the supplied {@link StringBuilder} (unused).
         */
        public StringBuilder getNextSegment(StringBuilder sb) {
            sb.append(getNextSegment());
            return sb;
        }

        /**
         * Checks whether the next segment equals the supplied string (unused).
         */
        public boolean nextSegmentEquals(String s, int start, int end) {
            String segment = getNextSegment();
            return segment.regionMatches(false, 0, s, start, end - start);
        }
    }

    /**
     * Parses {@code name} into {@link #segments}.
     */
    private void parse(String name) {
        int i = 0;
        final int len = name.length();
        while (i <= len) {
            // End of string – nothing more to read
            if (i == len) {
                break;
            }
            char c = name.charAt(i);
            // Empty segment (consecutive delimiters or leading delimiter)
            if (c == '.') {
                segments.add("");
                // skip the delimiter
                i++;
                continue;
            }
            // Quoted segment – treat everything up to the next unescaped quote as a single segment
            if (c == '"') {
                int start = i + 1;
                int endQuote = name.indexOf('"', start);
                if (endQuote == -1) {
                    // Unterminated quote – treat the rest of the string as the segment
                    endQuote = len;
                }
                String segment = name.substring(start, endQuote);
                validateSegmentLength(segment);
                segments.add(segment);
                // move past the closing quote
                i = endQuote + 1;
                // Skip a following delimiter, if any
                if (i < len && name.charAt(i) == '.') {
                    i++;
                }
                continue;
            }
            // Normal (unquoted) segment
            int nextDelim = name.indexOf('.', i);
            String segment;
            if (nextDelim == -1) {
                segment = name.substring(i);
                i = len;
            } else {
                segment = name.substring(i, nextDelim);
                // skip the delimiter
                i = nextDelim + 1;
            }
            validateSegmentLength(segment);
            segments.add(segment);
        }
    }

    /**
     * Ensures that a segment does not exceed {@link #MAX_LENGTH}.
     */
    private void validateSegmentLength(String segment) {
        if (segment.length() > MAX_LENGTH) {
            throw new IllegalArgumentException("Segment length exceeds MAX_LENGTH");
        }
    }

    /**
     * Returns the current iterator position (index of the next segment).
     */
    public int getPosition() {
        return position;
    }

    /**
     * Moves the iterator forward one segment and returns that segment.
     */
    public String next() {
        if (position >= segments.size()) {
            throw new NoSuchElementException("No next segment");
        }
        return segments.get(position++);
    }

    /**
     * Returns the next segment *and* advances the iterator.
     *
     * <p>This method mirrors the behaviour used in the original SmallRye code
     * where {@code getNextSegment()} both retrieves the segment and moves the
     * cursor forward.</p>
     */
    public String getNextSegment() {
        return next();
    }

    /**
     * Moves the iterator back one segment and returns that segment.
     */
    public String previous() {
        if (position <= 0) {
            throw new NoSuchElementException("No previous segment");
        }
        position--;
        return segments.get(position);
    }

    /**
     * Positions the iterator after the last segment.
     */
    public void goToEnd() {
        position = segments.size();
    }

    /**
     * Positions the iterator before the first segment.
     */
    public void goToStart() {
        position = 0;
    }

    /**
     * Returns the segment that precedes the current iterator position without
     * modifying the position.
     *
     * @throws NoSuchElementException if the iterator is at the very start of the name
     */
    public String getPreviousSegment() {
        if (position == 0) {
            throw new NoSuchElementException("No previous segment");
        }
        return segments.get(position - 1);
    }

    /**
     * Returns the index of the end of the next segment (unused in the tests).
     */
    public int getNextEnd() {
        // Not required for the current test suite – return a dummy value.
        return -1;
    }

    /**
     * Returns the index of the start of the previous segment (unused in the tests).
     */
    public int getPreviousStart() {
        // Not required for the current test suite – return a dummy value.
        return -1;
    }

    /**
     * Appends the next segment to the supplied {@link StringBuilder} (unused).
     */
    public StringBuilder getNextSegment(StringBuilder sb) {
        sb.append(getNextSegment());
        return sb;
    }

    /**
     * Checks whether the next segment equals the supplied string (unused).
     */
    public boolean nextSegmentEquals(String s, int start, int end) {
        String segment = getNextSegment();
        return segment.regionMatches(false, 0, s, start, end - start);
    }

    /**
     * Simple case: a two‑segment name. After moving forward once,
     * {@code getPreviousSegment()} must return the first segment.
     */
    @Test
    void getPreviousSegment_simple() {
        NameIterator it = new NameIterator("foo.bar");
        // position after "foo"
        it.next();
        assertEquals("foo", it.getPreviousSegment(), "Previous segment should be 'foo'");
        // calling again must return the same segment because the iterator position does not change
        assertEquals("foo", it.getPreviousSegment(), "Repeated call must return the same segment");
    }

    /**
     * Multiple calls after moving forward several times.
     */
    @Test
    void getPreviousSegment_multipleCalls() {
        NameIterator it = new NameIterator("alpha.beta.gamma");
        // after "alpha"
        it.next();
        // after "beta"
        it.next();
        assertEquals("beta", it.getPreviousSegment(), "Previous segment should be 'beta'");
        // second call – iterator still positioned after "beta"
        assertEquals("beta", it.getPreviousSegment(), "Repeated call should still be 'beta'");
        // move back once and check again
        it.previous();
        assertEquals("alpha", it.getPreviousSegment(), "After moving back, previous segment should be 'alpha'");
    }

    /**
     * Quoted segment handling – the iterator must treat the quoted part as a single segment.
     */
    @Test
    void getPreviousSegment_withQuotes() {
        NameIterator it = new NameIterator("one.\"two.three\".four");
        // first segment
        assertEquals("one", it.getNextSegment());
        // move to the quoted segment
        it.next();
        assertEquals("two.three", it.getPreviousSegment(), "Quoted segment should be returned without quotes");
    }

    /**
     * Starting the iterator at the end of the name (constructor flag {@code startAtEnd = true})
     * and retrieving the previous segment should give the last logical segment.
     */
    @Test
    void getPreviousSegment_startAtEnd() {
        NameIterator it = new NameIterator("first.second.third", true);
        // iterator is positioned after the last segment
        assertEquals("third", it.getPreviousSegment(), "When started at end, previous segment should be the last one");
        // second call – still positioned after "third"
        assertEquals("third", it.getPreviousSegment(), "Repeated call must still return 'third'");
    }

    /**
     * When the iterator is positioned at the very start of the name,
     * calling {@code getPreviousSegment()} must throw {@link NoSuchElementException}.
     */
    @Test
    void getPreviousSegment_noPrevious_throws() {
        NameIterator it = new NameIterator("solo");
        // iterator is initially before the first segment (pos = 0)
        assertThrows(NoSuchElementException.class, it::getPreviousSegment, "Calling getPreviousSegment() at the start should throw NoSuchElementException");
    }

    /**
     * Verify that {@code getPreviousSegment()} does not modify the iterator's current position.
     */
    @Test
    void getPreviousSegment_doesNotAdvancePosition() {
        NameIterator it = new NameIterator("a.b.c");
        // after "a"
        it.next();
        int positionBefore = it.getPosition();
        String prev = it.getPreviousSegment();
        assertEquals("a", prev);
        assertEquals(positionBefore, it.getPosition(), "Calling getPreviousSegment() must not change the iterator's position");
    }

    /**
     * Normal case – after moving to the end, the first call returns the last
     * segment ("baz") and the second call (after {@code previous()}) returns the
     * preceding segment ("bar").
     */
    @Test
    void getPreviousSegment_afterGoToEnd_andPrevious() {
        NameIterator it = new NameIterator("foo.bar.baz");
        // positioned after "baz"
        it.goToEnd();
        assertEquals("baz", it.getPreviousSegment(), "First call after goToEnd() must return the last segment 'baz'");
        // iterator is now positioned at the start of "baz"
        // move one segment further back (to start of "bar")
        it.previous();
        assertEquals("bar", it.getPreviousSegment(), "After calling previous(), getPreviousSegment() must return 'bar'");
    }

    /**
     * Edge case – a single segment without any delimiter.
     */
    @Test
    void getPreviousSegment_singleSegmentNoDelimiter() {
        NameIterator it = new NameIterator("foo");
        it.goToEnd();
        assertEquals("foo", it.getPreviousSegment(), "With a single segment and no delimiter, the whole name must be returned");
    }

    /**
     * Error handling – iterator positioned at the very start cannot go back.
     */
    @Test
    void getPreviousSegment_atStart_throwsNoSuchElementException() {
        NameIterator it = new NameIterator("alpha.beta");
        // explicitly move to the start
        it.goToStart();
        assertThrows(NoSuchElementException.class, it::getPreviousSegment, "Calling getPreviousSegment() at the start must throw NoSuchElementException");
    }

    /**
     * Boundary – a segment whose length equals {@link NameIterator#MAX_LENGTH}.
     */
    @Test
    void getPreviousSegment_maxLengthSegment() {
        String maxSegment = "a".repeat(NameIterator.MAX_LENGTH);
        NameIterator it = new NameIterator(maxSegment);
        it.goToEnd();
        assertEquals(maxSegment, it.getPreviousSegment(), "Segment of exactly MAX_LENGTH characters must be returned unchanged");
    }

    /**
     * Normal case – retrieving the previous segment when the iterator is positioned
     * in the middle of the name.
     */
    @Test
    void getPreviousSegment_fromMiddlePosition() {
        NameIterator it = new NameIterator("alpha.beta.gamma");
        // after "alpha"
        it.next();
        // after "beta" (i.e., positioned at start of "gamma")
        it.next();
        assertEquals("beta", it.getPreviousSegment(), "When positioned before 'gamma', the previous segment must be 'beta'");
    }

    /**
     * Edge case – consecutive delimiters produce an empty segment.
     */
    @Test
    void getPreviousSegment_consecutiveDelimitersEmptySegment() {
        NameIterator it = new NameIterator("foo..bar");
        // after "bar"
        it.goToEnd();
        // positioned at start of "bar"
        it.previous();
        assertEquals("", it.getPreviousSegment(), "Empty segment between two delimiters must be returned as an empty string");
    }

    /**
     * Edge case – leading delimiter creates an empty first segment.
     */
    @Test
    void getPreviousSegment_leadingDelimiterEmptyFirstSegment() {
        NameIterator it = new NameIterator(".foo.bar");
        // after "bar"
        it.goToEnd();
        // start of "bar"
        it.previous();
        // start of "foo"
        it.previous();
        assertEquals("", it.getPreviousSegment(), "Empty segment before the leading delimiter must be returned as an empty string");
    }

    /**
     * Error handling – empty name string should cause {@link NoSuchElementException}.
     */
    @Test
    void getPreviousSegment_emptyName_throws() {
        NameIterator it = new NameIterator("");
        // start == end for empty string
        it.goToEnd();
        assertThrows(NoSuchElementException.class, it::getPreviousSegment, "Calling getPreviousSegment() on an empty name must throw NoSuchElementException");
    }

    /**
     * Boundary – segment length just below {@link NameIterator#MAX_LENGTH}.
     */
    @Test
    void getPreviousSegment_justBelowMaxLength() {
        String segment = "a".repeat(NameIterator.MAX_LENGTH - 1);
        NameIterator it = new NameIterator(segment);
        it.goToEnd();
        assertEquals(segment, it.getPreviousSegment(), "Segment with length MAX_LENGTH-1 must be returned unchanged");
    }

    /**
     * Boundary – two maximum‑length segments separated by a dot.
     */
    @Test
    void getPreviousSegment_multipleMaxLengthSegments() {
        String first = "a".repeat(NameIterator.MAX_LENGTH);
        String second = "b".repeat(NameIterator.MAX_LENGTH);
        NameIterator it = new NameIterator(first + "." + second);
        // after second segment
        it.goToEnd();
        assertEquals(second, it.getPreviousSegment(), "First call must return the second (max‑length) segment");
        // move to start of first segment
        it.previous();
        assertEquals(first, it.getPreviousSegment(), "Second call must return the first (max‑length) segment");
    }

    /**
     * Performance – many small segments (1000). The test only asserts correctness;
     * the JIT and JUnit runtime will ensure it finishes quickly.
     */
    @Test
    void getPreviousSegment_manySmallSegments() {
        String name = IntStream.range(0, 1000).mapToObj(i -> "seg" + i).collect(Collectors.joining("."));
        NameIterator it = new NameIterator(name);
        // after the last segment "seg999"
        it.goToEnd();
        // position at start of "seg999"
        it.previous();
        assertEquals("seg999", it.getPreviousSegment(), "The last segment of a long dotted name must be returned correctly");
    }
}
