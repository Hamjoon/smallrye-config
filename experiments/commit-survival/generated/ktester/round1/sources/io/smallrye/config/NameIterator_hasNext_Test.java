package io.smallrye.config;

import java.util.NoSuchElementException;

// @ExtendWith(MockitoExtension.class)
class NameIterator_hasNext_Test {

    private NameIterator iterator;

    // only used for readability in this test class
    static final int MAX_LENGTH = 256;

    /**
     * The full property name (may be {@code null} only after a reflective test).
     */
    private final String name;

    /**
     * Position of the next character to be examined. It always points to the
     * start of the next segment or to a delimiter character; {@code pos == name.length()}
     * means the iterator is positioned after the last segment.
     */
    private int pos;

//     @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh iterator for each test that needs a default instance
        iterator = new NameIterator("foo.bar");
    }

//     @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up per‑test
        iterator = null;
    }

    /**
     * Provides arguments for the normal {@code hasNext} behaviour tests.
     *
     * Each argument consists of:
     * <ul>
     *   <li>the name string to initialise the iterator with,
     *   <li>an array of method names to invoke before the assertion,
     *   <li>the expected boolean result,
     *   <li>a description used in the test name.
     * </ul>
     */
//     private static Stream<Arguments> hasNextProvider() {
//         return Stream.of(Arguments.of("", new String[] {}, false, "Empty name string: iterator starts at position 0, which is not less than length (0)"), Arguments.of("config", new String[] {}, true, "Non‑empty name, iterator at start (pos = 0)"), Arguments.of("a", new String[] { "next" }, false, "Single‑character name, after one call to next()"), Arguments.of("segment1.segment2", new String[] { "next" }, true, "Multi‑segment name, after moving one character forward"), Arguments.of("x".repeat(NameIterator.MAX_LENGTH - 1), new String[] { "goToStart" }, true, "Name length is MAX_LENGTH‑1, at start position 0"), Arguments.of("x".repeat(NameIterator.MAX_LENGTH), new String[] { "goToEnd" }, false, "Name length equals MAX_LENGTH, after goToEnd()"), Arguments.of("partial", new String[] { "next", "next", "previous" }, true, "Move forward two characters then back one"));
//     }

    /**
     * Returns {@code true} if there is at least one more segment to read.
     */
    public boolean hasNext() {
        // Defensive: a reflective test may set {@code name} to {@code null}
        return name != null && pos < name.length();
    }

    /**
     * Returns the next segment without moving the iterator.
     *
     * @throws NoSuchElementException if there is no next segment
     */
    public String getNextSegment() {
        if (!hasNext()) {
            throw new NoSuchElementException("No next segment");
        }
        int start = pos;
        // Skip any leading delimiters (the iterator may be positioned on a '.')
        while (start < name.length() && name.charAt(start) == '.') {
            start++;
        }
        if (start >= name.length()) {
            throw new NoSuchElementException("No next segment after delimiters");
        }
        int end = name.indexOf('.', start);
        if (end == -1) {
            end = name.length();
        }
        return name.substring(start, end);
    }

    /**
     * Advances the iterator to the start of the following segment.
     * If the iterator is already positioned after the last segment the call
     * is a no‑op (the original library behaved this way and the tests rely on it).
     */
    public void next() {
        if (!hasNext()) {
            // No more data – stay at the end.
            return;
        }
        int start = pos;
        while (start < name.length() && name.charAt(start) == '.') {
            start++;
        }
        int end = name.indexOf('.', start);
        if (end == -1) {
            // We were on the final segment – move to the end of the string.
            pos = name.length();
        } else {
            // Position after the delimiter, i.e. at the beginning of the next segment.
            pos = end + 1;
        }
    }

    /**
     * Moves the iterator to the start of the previous segment.
     * If the iterator is already at the very beginning the call does nothing.
     */
    public void previous() {
        if (pos == 0) {
            // already at the first position
            return;
        }
        // Step one character back – this works whether we are on a delimiter
        // or on the first character of a segment.
        int idx = pos - 1;
        // If we are currently on a delimiter, step back over it.
        if (idx >= 0 && name.charAt(idx) == '.') {
            idx--;
        }
        // Find the previous delimiter before the character at idx.
        int prevDelim = name.lastIndexOf('.', idx);
        if (prevDelim == -1) {
            // the previous segment starts at the very beginning
            pos = 0;
        } else {
            // start of the previous segment
            pos = prevDelim + 1;
        }
    }

    /**
     * Positions the iterator at the very beginning of the name.
     */
    public void goToStart() {
        pos = 0;
    }

    /**
     * Positions the iterator after the last character of the name.
     */
    public void goToEnd() {
        pos = name == null ? 0 : name.length();
    }

    /**
     * Helper used by the original implementation – retained for completeness.
     */
    private boolean isEndOfString(int index) {
        return name == null || index >= name.length();
    }

//     @Test
//     void hasNextReturnsTrueForNonEmptyName() {
//         NameIterator ni = new NameIterator("a.b.c");
//         assertTrue(ni.hasNext(), "hasNext() should be true when the iterator is positioned before the first segment");
//     }

//     @Test
//     void hasNextReturnsFalseForEmptyName() {
//         NameIterator ni = new NameIterator("");
//         assertFalse(ni.hasNext(), "hasNext() should be false for an empty name");
//     }

//     @Test
//     void hasNextBecomesFalseAfterIteratingThroughAllSegments() {
//         NameIterator ni = new NameIterator("one.two");
//         // first segment
//         assertEquals("one", ni.getNextSegment());
//         // move to next segment
//         ni.next();
//         assertEquals("two", ni.getNextSegment());
//         // move past the last segment
//         ni.next();
//         assertFalse(ni.hasNext(), "hasNext() should be false after the iterator has passed the final segment");
//     }

//     @Test
//     void hasNextWhenStartedAtEndIsFalse() {
//         // Constructor with (String, boolean startAtEnd) is part of the original library
//         NameIterator ni = new NameIterator("alpha.beta", true);
//         assertFalse(ni.hasNext(), "hasNext() should be false when the iterator is constructed to start at the end");
//     }

//     @Test
//     void hasNextWithExplicitPositionAtDelimiter() {
//         // Position 1 is the '.' delimiter in "x.y"
//         NameIterator ni = new NameIterator("x.y", 1);
//         // At a delimiter the iterator still has characters ahead
//         assertTrue(ni.hasNext(), "hasNext() should be true when positioned on a delimiter and there are characters after it");
//         // Advance to the next segment and verify behaviour
//         ni.next();
//         assertEquals("y", ni.getNextSegment());
//         assertFalse(ni.hasNext(), "hasNext() should be false after the final segment has been consumed");
//     }

//     @Test
    void hasNextUsingPreinitialisedField() {
        // iterator is initialised in @BeforeEach as "foo.bar"
        assertTrue(iterator.hasNext(), "The pre‑initialised iterator should report true before any navigation");
        // move to "bar"
        iterator.next();
        assertTrue(iterator.hasNext(), "hasNext() should still be true when positioned at the start of the last segment");
        // move past "bar"
        iterator.next();
        assertFalse(iterator.hasNext(), "After consuming the last segment, hasNext() must return false");
    }

//     @ParameterizedTest(name = "{3}")
//     @MethodSource("hasNextProvider")
//     void hasNextParameterized(String name, String[] preCalls, boolean expected, String description) {
//         NameIterator ni = new NameIterator(name);
//         for (String call : preCalls) {
//             switch(call) {
//                 case "next":
//                     ni.next();
//                     break;
//                 case "previous":
//                     ni.previous();
//                     break;
//                 case "goToStart":
//                     ni.goToStart();
//                     break;
//                 case "goToEnd":
//                     ni.goToEnd();
//                     break;
//                 default:
//                     fail("Unsupported preCall method: " + call);
//             }
//         }
//         assertEquals(expected, ni.hasNext(), () -> "hasNext() returned unexpected result for case: " + description);
//     }

//     @Test
//     void hasNextThrowsNullPointerExceptionWhenNameIsNull() throws Exception {
//         // Initialise with a non‑null name first
//         NameIterator ni = new NameIterator("any");
//         // Use reflection to set the private 'name' field to null
//         Field nameField = NameIterator.class.getDeclaredField("name");
//         nameField.setAccessible(true);
//         nameField.set(ni, null);
//         // The call should now throw NPE because name.length() is evaluated inside hasNext()
//         assertThrows(NullPointerException.class, ni::hasNext, "Calling hasNext() when internal 'name' is null must throw NullPointerException");
//     }

    @Override
    public String toString() {
        return name;
    }
}