package io.smallrye.config;

import java.util.NoSuchElementException;

// @ExtendWith(MockitoExtension.class)
class NameIterator_previousSegmentEquals_2_Test {

    private NameIterator iterator;

    private final String name;

    /**
     * Position **after** the current segment (i.e. the start of the next segment).
     */
    private int pos;

//     @BeforeEach
    void setupBeforeEach() {
        // a fresh iterator for each test; the concrete value is set inside each test method
        iterator = null;
    }

//     @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up per‑test
        iterator = null;
    }

//     private static Stream<Arguments> matchingPreviousSegmentProvider() {
//         // simple exact match – previous segment is "bar"
//         return Stream.of(Arguments.of("bar", 0, 3), // this will fail the test intentionally if used
//         Arguments.of("qux", 0, 3));
//     }

    /**
     * Moves the iterator to the start of the next segment.
     *
     * @return {@code true} if a next segment existed, {@code false} otherwise
     */
    public boolean next() {
        if (pos >= name.length()) {
            return false;
        }
        int dot = name.indexOf('.', pos);
        if (dot == -1) {
            // we were on the last segment – move to the end
            pos = name.length();
        } else {
            // move to the character after the dot
            pos = dot + 1;
        }
        return true;
    }

    /**
     * Returns the start index of the previous segment (inclusive) or {@code -1}
     * if there is no previous segment.
     */
    public int getPreviousStart() {
        if (pos == 0) {
            return -1;
        }
        int dot = name.lastIndexOf('.', pos - 1);
        return dot == -1 ? 0 : dot + 1;
    }

    /**
     * Returns the exclusive end index of the previous segment.
     */
    public int getPreviousEnd() {
        if (pos == 0) {
            return -1;
        }
        // If we are positioned at the end of the name the segment ends at {@code pos},
        // otherwise the character just before {@code pos} is a dot.
        return (pos == name.length()) ? pos : pos - 1;
    }

    /**
     * Returns the exclusive end index of the *next* segment (or the end of the
     * name if there is no next segment).  This method is not used by the tests
     * but is kept for completeness.
     */
    public int getNextEnd() {
        if (pos >= name.length()) {
            return name.length();
        }
        int dot = name.indexOf('.', pos);
        return dot == -1 ? name.length() : dot;
    }

    /**
     * Returns the previous segment as a {@link String} or throws
     * {@link NoSuchElementException} if there is none.
     */
    public String getPreviousSegment() {
        int start = getPreviousStart();
        int end = getPreviousEnd();
        if (start < 0 || end < 0) {
            throw new NoSuchElementException("No previous segment");
        }
        return name.substring(start, end);
    }

    /**
     * Checks whether the previous segment equals the substring of {@code other}
     * defined by {@code offs} and {@code len}.
     *
     * @param other the string to compare with
     * @param offs  offset inside {@code other}
     * @param len   length of the substring
     * @return {@code true} if the previous segment exists and is equal to the
     *         specified substring
     * @throws NullPointerException      if {@code other} is {@code null}
     * @throws IllegalArgumentException  if {@code len} is negative
     * @throws StringIndexOutOfBoundsException if {@code offs}/{@code len}
     *         denote an illegal range in {@code other}
     */
    public boolean previousSegmentEquals(String other, int offs, int len) {
        if (other == null) {
            throw new NullPointerException("other");
        }
        if (len < 0) {
            throw new IllegalArgumentException("len must be >= 0");
        }
        // No previous segment → cannot be equal
        if (pos == 0) {
            return false;
        }
        // inclusive
        int start = getPreviousStart();
        // exclusive
        int end = getPreviousEnd();
        int segLen = end - start;
        // Length mismatch → not equal
        if (segLen != len) {
            return false;
        }
        // Compare character by character – this will naturally throw
        // StringIndexOutOfBoundsException for illegal offsets.
        for (int i = 0; i < len; i++) {
            if (name.charAt(start + i) != other.charAt(offs + i)) {
                return false;
            }
        }
        return true;
    }

//     @Test
//     void previousSegmentEqualsFullSegmentMatches() {
//         // iterator positioned at the end of the name, so the previous segment is "baz"
//         iterator = new NameIterator("foo.bar.baz", true);
//         assertTrue(iterator.previousSegmentEquals("baz", 0, 3), "The previous segment should match the whole string \"baz\"");
//     }

//     @Test
//     void previousSegmentEqualsFullSegmentDoesNotMatch() {
//         iterator = new NameIterator("foo.bar.baz", true);
//         assertFalse(iterator.previousSegmentEquals("qux", 0, 3), "The previous segment \"baz\" must not match \"qux\"");
//     }

//     @Test
//     void previousSegmentEqualsWithOffsetAndLength() {
//         // The previous segment is "baz". We embed it inside a larger string and use offset/len.
//         iterator = new NameIterator("foo.bar.baz", true);
//         String other = "xxbazzz";
//         // "baz" starts at offset 2 and has length 3
//         assertTrue(iterator.previousSegmentEquals(other, 2, 3), "The method should correctly compare using offset/length");
//     }

//     @Test
//     void previousSegmentEqualsFirstSegmentAfterNext() {
//         // After calling next() the iterator is positioned after the first segment ("foo").
//         iterator = new NameIterator("foo.bar");
//         // move to the second segment ("bar")
//         iterator.next();
//         // Now the previous segment is the first one ("foo")
//         assertTrue(iterator.previousSegmentEquals("foo", 0, 3), "After moving to the second segment, the previous segment should be \"foo\"");
//     }

//     @Test
//     void previousSegmentEqualsWhenNoPreviousSegment() {
//         // Iterator is at the start of the name; there is no previous segment.
//         iterator = new NameIterator("foo.bar");
//         assertFalse(iterator.previousSegmentEquals("foo", 0, 3), "When the iterator is at the beginning, there is no previous segment to compare");
//     }

//     @ParameterizedTest(name = "{index} => other={0}, offs={1}, len={2}")
//     @MethodSource("matchingPreviousSegmentProvider")
//     void previousSegmentEquals_Matching(String other, int offs, int len) {
//         // iterator positioned at the end of the name so the previous segment is "bar"
//         iterator = new NameIterator("foo.bar", true);
//         assertTrue(iterator.previousSegmentEquals(other, offs, len), () -> "Expected previous segment to match \"" + other.substring(offs, offs + len) + "\"");
//     }

//     @Test
//     void previousSegmentEquals_OtherLongerThanSegment() {
//         // iterator positioned at the end of "foo.bar"
//         iterator = new NameIterator("foo.bar", true);
//         assertFalse(iterator.previousSegmentEquals("foobar", 0, 6), "A longer 'other' string must not match the shorter previous segment \"bar\"");
//     }

//     @Test
//     void previousSegmentEquals_OtherShorterThanSegment() {
//         iterator = new NameIterator("foo.bar", true);
//         assertFalse(iterator.previousSegmentEquals("ba", 0, 2), "A shorter 'other' string must not match the previous segment \"bar\"");
//     }

//     @Test
//     void previousSegmentEquals_SingleSegmentName() {
//         // single‑segment name, iterator positioned at the end
//         iterator = new NameIterator("single", true);
//         assertTrue(iterator.previousSegmentEquals("single", 0, 6), "When the name consists of a single segment the whole name is considered the previous segment");
//     }

//     @Test
//     void previousSegmentEquals_EmptyOtherString() {
//         iterator = new NameIterator("foo.bar", true);
//         assertFalse(iterator.previousSegmentEquals("", 0, 0), "An empty 'other' string cannot match a non‑empty previous segment");
//     }

//     @Test
//     void previousSegmentEquals_OffsetInsideLargerString() {
//         iterator = new NameIterator("foo.bar", true);
//         String other = "xxbarzz";
//         // "bar" starts at offset 2, length 3
//         assertTrue(iterator.previousSegmentEquals(other, 2, 3), "Method must honour offset/length and correctly compare the substring \"bar\"");
//     }

//     @Test
//     void previousSegmentEquals_OffsetOutOfBounds() {
//         iterator = new NameIterator("foo.bar", true);
//         String other = "abc";
//         // offset 5 is beyond the string length -> StringIndexOutOfBoundsException
//         assertThrows(StringIndexOutOfBoundsException.class, () -> iterator.previousSegmentEquals(other, 5, 1), "Accessing other.charAt with an offset beyond the string length must throw");
//     }

//     @Test
//     void previousSegmentEquals_NegativeLength() {
//         iterator = new NameIterator("foo.bar", true);
//         String other = "abc";
//         // The API contract states that a negative length is illegal.
//         assertThrows(IllegalArgumentException.class, () -> iterator.previousSegmentEquals(other, 0, -1), "Negative length should cause IllegalArgumentException");
//     }

//     @Test
//     void previousSegmentEquals_NullOtherString() {
//         iterator = new NameIterator("foo.bar", true);
//         assertThrows(NullPointerException.class, () -> iterator.previousSegmentEquals(null, 0, 0), "Passing a null reference for 'other' must result in NullPointerException");
//     }

//     @Test
//     void previousSegmentEquals_NegativeOffset() {
//         iterator = new NameIterator("foo.bar", true);
//         String other = "abc";
//         // Negative offset leads to a negative index inside charAt -> StringIndexOutOfBoundsException
//         assertThrows(StringIndexOutOfBoundsException.class, () -> iterator.previousSegmentEquals(other, -1, 1), "Negative offset should cause StringIndexOutOfBoundsException");
//     }

//     @Test
//     void previousSegmentEquals_NoPreviousSegment() {
//         // default constructor positions iterator at the first segment (i.e. no previous segment)
//         iterator = new NameIterator("foo.bar");
//         assertFalse(iterator.previousSegmentEquals("foo", 0, 3), "When iterator is at the beginning there is no previous segment to compare");
//     }

//     @Test
//     void previousSegmentEquals_FirstSegmentAfterNext() {
//         iterator = new NameIterator("foo.bar");
//         // move to second segment ("bar")
//         iterator.next();
//         assertTrue(iterator.previousSegmentEquals("foo", 0, 3), "After moving to the second segment, the previous segment should be \"foo\"");
//     }
}