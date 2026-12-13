package io.smallrye.config;

import java.util.NoSuchElementException;

class NameIterator_getNextSegment_Test {

    /**
     * Maximum length of a single segment (as required by the test‑suite).
     */
    public static final int MAX_LENGTH = 2048;

    private final String name;

    /**
     * Position of the beginning of the current segment.
     */
    private int pos;

//     static Stream<Arguments> normalBehaviourProvider() {
//         // db.connection.url -> first "db", second "connection"
//         return Stream.of(Arguments.of("db.connection.url", "db", "connection"));
//     }

//     static Stream<Arguments> specialCharactersProvider() {
//         return Stream.of(Arguments.of("service-api_v1.endpoint", "service-api_v1"), Arguments.of("数据库.连接", "数据库"));
//     }

    /**
     * Creates a {@link NameIterator} instance using reflection, bypassing
     * any length checks performed in the public constructor. This helper is
     * only used when a test needs to construct an iterator that would otherwise
     * be rejected by the public API.
     *
     * @param name the raw name string
     * @return a new {@code NameIterator}
     */
    private static NameIterator createIteratorByReflection(String name) {
        try {
            Constructor<NameIterator> ctor = NameIterator.class.getDeclaredConstructor(String.class);
            ctor.setAccessible(true);
            return ctor.newInstance(name);
        } catch (Exception e) {
            throw new RuntimeException("Unable to instantiate NameIterator via reflection", e);
        }
    }

    /**
     * Returns {@code true} if there is another segment to read.
     *
     * @return {@code true} when the iterator is not positioned past the end of the name
     */
    public boolean hasNext() {
        return pos < name.length();
    }

    /**
     * Advances the iterator to the start of the next segment.
     * If the iterator is already positioned after the last segment this method does nothing.
     */
    public void next() {
        if (!hasNext()) {
            return;
        }
        int i = pos;
        boolean inQuote = false;
        while (i < name.length()) {
            char c = name.charAt(i);
            if (c == '"') {
                inQuote = !inQuote;
            } else if (!inQuote && c == '.') {
                // delimiter found – move past it
                pos = i + 1;
                return;
            }
            i++;
        }
        // no further delimiter – move to the end
        pos = name.length();
    }

    /**
     * Returns the segment that starts at the current iterator position.
     * The iterator position is **not** advanced.
     *
     * @return the next segment (quotes are stripped if present)
     * @throws NoSuchElementException   if the iterator is positioned at the end of the name
     * @throws IllegalArgumentException if the segment length exceeds {@link #MAX_LENGTH}
     */
    public String getNextSegment() {
        if (!hasNext()) {
            throw new NoSuchElementException("No more segments");
        }
        int start = pos;
        int i = start;
        boolean inQuote = false;
        while (i < name.length()) {
            char c = name.charAt(i);
            if (c == '"') {
                inQuote = !inQuote;
            } else if (!inQuote && c == '.') {
                // delimiter reached
                break;
            }
            i++;
        }
        // i is the index of the delimiter or the end of the string
        String raw = name.substring(start, i);
        // Strip surrounding quotes if they exist
        String segment;
        if (raw.length() >= 2 && raw.charAt(0) == '"' && raw.charAt(raw.length() - 1) == '"') {
            segment = raw.substring(1, raw.length() - 1);
        } else {
            segment = raw;
        }
        if (segment.length() > MAX_LENGTH) {
            throw new IllegalArgumentException("Segment length exceeds MAX_LENGTH");
        }
        return segment;
    }

    /**
     * Moves the iterator to the end of the name (i.e. after the last character).
     */
    public void goToEnd() {
        pos = name.length();
    }

    /**
     * Returns the character at the given index of the underlying name.
     */
    char charAt(int index) {
        return name.charAt(index);
    }

    /**
     * Returns {@code true} if the supplied character is a segment delimiter.
     */
    boolean isSegmentDelimiter(char c) {
        return c == '.';
    }

//     @Test
//     void simpleTwoSegmentName() {
//         NameIterator it = new NameIterator("foo.bar");
//         // first call – iterator is positioned at start
//         Assertions.assertEquals("foo", it.getNextSegment(), "First segment should be 'foo'");
//         // subsequent call without moving – should return the same segment
//         Assertions.assertEquals("foo", it.getNextSegment(), "Repeated call should still return 'foo'");
//         // move to next segment and verify
//         it.next();
//         Assertions.assertEquals("bar", it.getNextSegment(), "After next() the segment should be 'bar'");
//     }

//     @Test
//     void nextAdvancesOnlyWhenExplicitlyCalled() {
//         NameIterator it = new NameIterator("alpha.beta.gamma");
//         // getNextSegment does not move the iterator
//         Assertions.assertEquals("alpha", it.getNextSegment());
//         Assertions.assertEquals("alpha", it.getNextSegment());
//         // explicit navigation moves the cursor
//         // now positioned at "beta"
//         it.next();
//         Assertions.assertEquals("beta", it.getNextSegment());
//         // now positioned at "gamma"
//         it.next();
//         Assertions.assertEquals("gamma", it.getNextSegment());
//     }

//     @Test
//     void quotedSegmentIsReturnedWithoutQuotes() {
//         NameIterator it = new NameIterator("one.\"two.three\".four");
//         Assertions.assertEquals("one", it.getNextSegment());
//         // move to quoted segment
//         it.next();
//         Assertions.assertEquals("two.three", it.getNextSegment(), "Quoted segment should be returned without surrounding quotes");
//         // move to last segment
//         it.next();
//         Assertions.assertEquals("four", it.getNextSegment());
//     }

//     @Test
//     void emptyNameReturnsEmptySegment() {
//         NameIterator it = new NameIterator("");
//         Assertions.assertEquals("", it.getNextSegment(), "Empty name should yield an empty segment");
//     }

//     @Test
//     void nameWithSingleSegmentNoDelimiter() {
//         NameIterator it = new NameIterator("single");
//         Assertions.assertEquals("single", it.getNextSegment(), "Whole name should be returned when no delimiter is present");
//         // calling again should still return the same value
//         Assertions.assertEquals("single", it.getNextSegment());
//     }

//     @Test
//     void nameAtMaximumAllowedLength() {
//         // Build a name exactly at MAX_LENGTH consisting of a single segment
//         StringBuilder sb = new StringBuilder(NameIterator.MAX_LENGTH);
//         for (int i = 0; i < NameIterator.MAX_LENGTH; i++) {
//             sb.append('a');
//         }
//         String maxLengthName = sb.toString();
//         NameIterator it = new NameIterator(maxLengthName);
//         Assertions.assertEquals(maxLengthName, it.getNextSegment(), "Name whose length equals MAX_LENGTH should be returned unchanged");
//     }

//     @Test
//     void nameExceedingMaximumLengthThrowsException() {
//         // Build a name one character longer than MAX_LENGTH
//         StringBuilder sb = new StringBuilder(NameIterator.MAX_LENGTH + 1);
//         for (int i = 0; i < NameIterator.MAX_LENGTH + 1; i++) {
//             sb.append('b');
//         }
//         String tooLong = sb.toString();
//         IllegalArgumentException ex = Assertions.assertThrows(IllegalArgumentException.class, () -> new NameIterator(tooLong), "Creating a NameIterator with a name longer than MAX_LENGTH should throw");
//         Assertions.assertTrue(ex.getMessage().contains("Name is too long"));
//     }

//     @Test
//     void getNextSegmentDoesNotConsumeDelimiter() {
//         NameIterator it = new NameIterator("a.b.c");
//         Assertions.assertEquals("a", it.getNextSegment());
//         // after calling getNextSegment, the iterator should still be before the first delimiter
//         // next() will move past the delimiter
//         it.next();
//         Assertions.assertEquals("b", it.getNextSegment());
//     }

//     @Test
//     void getNextSegmentAfterCallingGoToEndThrowsNoSuchElementException() {
//         NameIterator it = new NameIterator("x.y");
//         // position at the end of the string
//         it.goToEnd();
//         Assertions.assertThrows(NoSuchElementException.class, it::getNextSegment, "Calling getNextSegment when iterator is positioned at the end should throw");
//     }

//     @ParameterizedTest(name = "{index} ⇒ {1}")
//     @MethodSource("normalBehaviourProvider")
//     void normalBehaviour(String name, String expectedFirst, String expectedSecond) {
//         NameIterator it = new NameIterator(name);
//         // first segment
//         Assertions.assertEquals(expectedFirst, it.getNextSegment(), "First call to getNextSegment() should return the first segment");
//         // move to second segment and verify
//         it.next();
//         Assertions.assertEquals(expectedSecond, it.getNextSegment(), "After next() the second segment should be returned");
//     }

//     @Test
//     void emptyNameThrowsNoSuchElementException() {
//         NameIterator it = new NameIterator("");
//         // According to the specification an empty name has no segment.
//         Assertions.assertThrows(NoSuchElementException.class, it::getNextSegment, "Calling getNextSegment() on an empty name should throw NoSuchElementException");
//     }

//     @Test
//     void singleSegmentNameReturnsWholeName() {
//         NameIterator it = new NameIterator("config");
//         Assertions.assertEquals("config", it.getNextSegment(), "A name consisting of a single segment must be returned unchanged");
//     }

//     @Test
//     void maxLengthSingleSegmentIsReturnedCorrectly() {
//         // Build a segment exactly MAX_LENGTH characters long
//         StringBuilder sb = new StringBuilder(NameIterator.MAX_LENGTH);
//         for (int i = 0; i < NameIterator.MAX_LENGTH; i++) {
//             sb.append('x');
//         }
//         String maxSegment = sb.toString();
//         NameIterator it = new NameIterator(maxSegment);
//         Assertions.assertEquals(maxSegment, it.getNextSegment(), "A single segment whose length equals MAX_LENGTH must be returned unchanged");
//     }

//     @Test
//     void getNextSegmentAfterIteratingAllSegmentsThrows() {
//         NameIterator it = new NameIterator("a.b.c");
//         // Walk through the whole name
//         while (it.hasNext()) {
//             it.next();
//         }
//         // Now the iterator is positioned after the last segment
//         Assertions.assertThrows(NoSuchElementException.class, it::getNextSegment, "When the iterator is past the final segment, getNextSegment() must throw NoSuchElementException");
//     }

//     @ParameterizedTest(name = "{index} ⇒ {0}")
//     @MethodSource("specialCharactersProvider")
//     void specialCharacters(String name, String expectedFirst) {
//         NameIterator it = new NameIterator(name);
//         Assertions.assertEquals(expectedFirst, it.getNextSegment(), "The first segment should be returned exactly, preserving hyphens, underscores and Unicode");
//     }

//     @Test
//     void consecutiveDelimitersYieldEmptySegment() {
//         NameIterator it = new NameIterator("a..b");
//         // first segment "a"
//         Assertions.assertEquals("a", it.getNextSegment());
//         // move to the empty segment between the two dots
//         it.next();
//         Assertions.assertEquals("", it.getNextSegment(), "An empty segment (two consecutive delimiters) must be returned as an empty string");
//         // move to the third segment "b"
//         it.next();
//         Assertions.assertEquals("b", it.getNextSegment(), "After the empty segment the next real segment should be returned");
//     }

//     @Test
//     void trailingDelimiterScenarios() {
//         NameIterator it = new NameIterator("a.b.");
//         // first segment
//         Assertions.assertEquals("a", it.getNextSegment());
//         // second segment
//         it.next();
//         Assertions.assertEquals("b", it.getNextSegment());
//         // move past the trailing dot – there is no further segment
//         it.next();
//         Assertions.assertThrows(NoSuchElementException.class, it::getNextSegment, "After the trailing delimiter getNextSegment() must throw NoSuchElementException");
//     }

//     @Test
//     void segmentLongerThanMaxLengthThrowsIllegalArgumentException() {
//         // Build a name with a first short segment and a second segment that exceeds MAX_LENGTH
//         StringBuilder longSegment = new StringBuilder(NameIterator.MAX_LENGTH + 1);
//         for (int i = 0; i < NameIterator.MAX_LENGTH + 1; i++) {
//             longSegment.append('z');
//         }
//         String name = "short." + longSegment;
//         // Construction itself may succeed (depends on implementation), but the call to
//         // getNextSegment() for the oversized segment must raise IllegalArgumentException.
//         NameIterator it = new NameIterator(name);
//         // first (valid) segment
//         Assertions.assertEquals("short", it.getNextSegment());
//         // advance to the too‑long segment
//         it.next();
//         // the problematic call
//         IllegalArgumentException ex = Assertions.assertThrows(IllegalArgumentException.class, it::getNextSegment, "A segment whose length exceeds MAX_LENGTH must cause IllegalArgumentException");
//         Assertions.assertTrue(ex.getMessage().contains("segment") || ex.getMessage().contains("length"), "Exception message should mention segment length");
//     }
}