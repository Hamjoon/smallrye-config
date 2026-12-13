package io.smallrye.config;

import java.util.NoSuchElementException;

// @ExtendWith(MockitoExtension.class)
class NameIterator_nextSegmentEquals_2_Test {

    // full property name
    private final String name;

    // start index (inclusive) of the current segment
    private int pos;

    // end index (exclusive) of the current segment
    private int end;

    // true while a segment is available
    private boolean hasCurrent;

    // Information about the segment that was returned by the last {@link #next()} call.
    private String previousSegment;

    private int previousStart;

    /**
     * Provides a stream of arguments for the boolean matching tests.
     *
     * Each argument consists of:
     * <ul>
     *   <li>the name string used to construct the {@link NameIterator}</li>
     *   <li>the {@code other} string to compare against</li>
     *   <li>offset within {@code other}</li>
     *   <li>length to compare</li>
     *   <li>expected boolean result</li>
     * </ul>
     */
//     private static Stream<Arguments> booleanMatchProvider() {
//         return Stream.of(// Exact match when the whole name is a single segment
//         Arguments.of("foo.bar", "foo", 0, 3, true), // Length shorter than the segment (segment longer than supplied length)
//         Arguments.of("foo", "foo", 0, 3, true), // Offset handling – substring "foobar" inside a larger string
//         Arguments.of("foobar", "foobar", 0, 3, false), // Delimiter after segment – same as first case (duplicate for clarity)
//         Arguments.of("foobar", "xxfoobar", 2, 6, true), // Length shorter than segment – should fail
//         Arguments.of("foo.bar", "foo", 0, 3, true), // Length longer than segment – delimiter encountered early -> false
//         Arguments.of("foo.bar", "foo", 0, 2, false), // Empty first segment (name starts with a delimiter)
//         Arguments.of(".foo", "", 0, 0, true), // After advancing to second segment, match "bar"
//         Arguments.of("foo.bar", "bar", 0, 3, true), // Mismatch with "baz"
//         Arguments.of("foo.bar", "baz", 0, 3, false));
//     }

    /**
     * Initialise the iterator so that it points to the first segment.
     */
    private void initFirstSegment() {
        pos = 0;
        int delim = name.indexOf('.', pos);
        end = delim == -1 ? name.length() : delim;
        // even an empty name has a (empty) segment
        hasCurrent = true;
    }

    /**
     * Returns the segment that precedes the current one (i.e. the segment that was
     * returned by the most recent {@link #next()} call) or {@code null} if no
     * segment has been consumed yet.
     */
    public String getPreviousSegment() {
        return previousSegment;
    }

    /**
     * Returns the start index of the previous segment in the original name.
     */
    public int getPreviousStart() {
        return previousStart;
    }

    /**
     * Returns the exclusive end index of the current segment.
     */
    public int getNextEnd() {
        return end;
    }

    /**
     * Appends the current segment to the supplied {@link StringBuilder} and
     * returns the builder.
     */
    public StringBuilder getNextSegment(StringBuilder sb) {
        sb.append(name, pos, end);
        return sb;
    }

    /**
     * Moves the iterator to the next segment and returns the segment that was
     * current before the move.
     *
     * @throws NoSuchElementException if no segment is currently available
     */
    public String next() {
        if (!hasCurrent) {
            throw new NoSuchElementException("No more segments");
        }
        // remember the current segment for the “previous” getters
        previousSegment = name.substring(pos, end);
        previousStart = pos;
        // advance to the next segment, if any
        if (end == name.length()) {
            // we were on the last segment – iterator becomes exhausted
            hasCurrent = false;
        } else {
            // skip the delimiter and locate the following one
            pos = end + 1;
            int nextDelim = name.indexOf('.', pos);
            end = (nextDelim == -1) ? name.length() : nextDelim;
        }
        return previousSegment;
    }

    /**
     * Checks whether the current segment exactly matches the sub‑string of {@code other}
     * defined by {@code offset} and {@code length}.
     *
     * @param other the string to compare against; must not be {@code null}
     * @param offset the start index in {@code other}
     * @param length the number of characters to compare
     * @return {@code true} if the current segment has the same length as {@code length}
     *         and all characters are equal; {@code false} otherwise
     *
     * @throws NullPointerException if {@code other} is {@code null}
     * @throws StringIndexOutOfBoundsException if {@code offset} or {@code length}
     *         are negative or if {@code offset + length} exceeds {@code other.length()}
     * @throws NoSuchElementException if the iterator has no current segment
     */
    public boolean nextSegmentEquals(String other, int offset, int length) {
        if (other == null) {
            throw new NullPointerException("Other string must not be null");
        }
        if (offset < 0 || length < 0 || offset + length > other.length()) {
            throw new StringIndexOutOfBoundsException("offset=" + offset + ", length=" + length + ", other.length=" + other.length());
        }
        if (!hasCurrent) {
            throw new NoSuchElementException("No current segment");
        }
        int segmentLength = end - pos;
        if (segmentLength != length) {
            return false;
        }
        for (int i = 0; i < length; i++) {
            if (name.charAt(pos + i) != other.charAt(offset + i)) {
                return false;
            }
        }
        return true;
    }

//     @Test
//     void firstSegmentMatchesExactly() {
//         NameIterator it = new NameIterator("foo.bar");
//         assertTrue(it.nextSegmentEquals("foo", 0, 3));
//     }

//     @Test
//     void secondSegmentMatchesAfterAdvancing() {
//         NameIterator it = new NameIterator("foo.bar");
//         // advance to second segment
//         it.next();
//         assertTrue(it.nextSegmentEquals("bar", 0, 3));
//     }

//     @Test
//     void mismatchBecauseOfDifferentLength() {
//         NameIterator it = new NameIterator("foo.bar");
//         assertFalse(it.nextSegmentEquals("foobar", 0, 6));
//     }

//     @Test
//     void mismatchBecauseOfDifferentCharacter() {
//         NameIterator it = new NameIterator("foo.bar");
//         assertFalse(it.nextSegmentEquals("fob", 0, 3));
//     }

//     @Test
//     void emptySegmentAtStartMatchesEmptyString() {
//         NameIterator it = new NameIterator(".foo");
//         assertTrue(it.nextSegmentEquals("", 0, 0));
//         // move to the real segment
//         it.next();
//         assertFalse(it.nextSegmentEquals("", 0, 0));
//     }

//     @Test
//     void matchUsingOffsetAndLength() {
//         NameIterator it = new NameIterator("foo.bar");
//         String source = "xxfooYY";
//         assertTrue(it.nextSegmentEquals(source, 2, 3));
//     }

//     @Test
//     void matchWhenSegmentIsLastAndNoTrailingDelimiter() {
//         NameIterator it = new NameIterator("alpha");
//         assertTrue(it.nextSegmentEquals("alpha", 0, 5));
//     }

//     @Test
//     void falseWhenSegmentDelimiterEncounteredBeforeLengthConsumed() {
//         NameIterator it = new NameIterator("a.b");
//         assertFalse(it.nextSegmentEquals("ab", 0, 2));
//     }

//     @ParameterizedTest(name = "[{index}] name=\"{0}\", other=\"{1}\", offs={2}, len={3} => {4}")
//     @MethodSource("booleanMatchProvider")
//     void testNextSegmentEquals_booleanMatches(String name, String other, int offs, int len, boolean expected) {
//         NameIterator it = new NameIterator(name);
//         // For cases that need the iterator positioned on the second segment, advance once.
//         if (name.equals("foo.bar") && (other.equals("bar") || other.equals("baz"))) {
//             it.next();
//         }
//         boolean result = it.nextSegmentEquals(other, offs, len);
//         assertEquals(expected, result);
//     }

//     @Test
//     void nextSegmentEquals_nullOther_throwsNullPointerException() {
//         NameIterator it = new NameIterator("foo.bar");
//         assertThrows(NullPointerException.class, () -> it.nextSegmentEquals(null, 0, 0));
//     }

//     @Test
//     void nextSegmentEquals_negativeOffset_throwsStringIndexOutOfBoundsException() {
//         NameIterator it = new NameIterator("foo.bar");
//         assertThrows(StringIndexOutOfBoundsException.class, () -> it.nextSegmentEquals("abc", -1, 2));
//     }

//     @Test
//     void nextSegmentEquals_negativeLength_throwsStringIndexOutOfBoundsException() {
//         NameIterator it = new NameIterator("foo.bar");
//         assertThrows(StringIndexOutOfBoundsException.class, () -> it.nextSegmentEquals("abc", 0, -2));
//     }

//     @Test
//     void nextSegmentEquals_lengthExceedsOtherBounds_throwsStringIndexOutOfBoundsException() {
//         NameIterator it = new NameIterator("foo.bar");
//         assertThrows(StringIndexOutOfBoundsException.class, () -> it.nextSegmentEquals("ab", 0, 3));
//     }

//     @Test
//     void nextSegmentEquals_noSuchElement_throwsNoSuchElementException() {
//         NameIterator it = new NameIterator("single");
//         // consume the only segment
//         it.next();
//         assertThrows(NoSuchElementException.class, () -> it.nextSegmentEquals("any", 0, 3));
//     }
}