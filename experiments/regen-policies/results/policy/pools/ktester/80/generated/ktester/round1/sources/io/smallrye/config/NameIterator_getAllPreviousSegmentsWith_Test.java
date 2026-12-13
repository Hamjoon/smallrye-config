package io.smallrye.config;

// @ExtendWith(MockitoExtension.class)
class NameIterator_getAllPreviousSegmentsWith_Test {

    private final String name;

    private final int position;

    /**
     * Provides a stream of test arguments derived from the JSON specification.
     *
     * Each argument consists of:
     * <ul>
     *   <li>the full property name</li>
     *   <li>the iterator position (as used by the constructor)</li>
     *   <li>the suffix to pass to {@code getAllPreviousSegmentsWith}</li>
     *   <li>the expected result string (null if an exception is expected)</li>
     *   <li>the expected exception class (null if no exception)</li>
     * </ul>
     */
//     private static Stream<Arguments> provideTestCases() {
//         return Stream.of(// Normal Cases
//         Arguments.of("a.b.c", 3, "segment", "a.b.segment", null), // Edge Cases
//         Arguments.of("single", -1, "last", "last", null), // Position Variations
//         Arguments.of("a.b.c", 3, "", "a.b.", null), Arguments.of("a.b.c", 3, null, null, NullPointerException.class), Arguments.of("", -1, "segment", "segment", null), Arguments.of("..", -1, "segment", "segment", null), Arguments.of("a.b.c", -1, "pref", "pref", null), Arguments.of("a.b.c", 1, "pref", "a.pref", null), Arguments.of("a..b.c", 4, "seg", "a..b.seg", null), Arguments.of(".a.b", 2, "suf", ".a.suf", null), Arguments.of("a.b.c", 3, ".suf", "a.b..suf", null), Arguments.of("single", -1, "", "", null), Arguments.of("a.b.c", 3, "  ", "a.b.  ", null), Arguments.of("a.b", 1, "µñ", "a.µñ", null), // Null name
//         Arguments.of(null, 0, "test", null, NullPointerException.class));
//     }

    /**
     * Returns the part of the name that precedes the iterator's position,
     * followed by a dot and the supplied {@code suffix}.
     *
     * @param suffix the suffix to append; must not be {@code null}
     * @return the composed string as described above
     * @throws NullPointerException if {@code suffix} is {@code null} or if the stored
     *                              {@code name} is {@code null}
     */
    public String getAllPreviousSegmentsWith(String suffix) {
        if (suffix == null) {
            throw new NullPointerException("suffix");
        }
        if (name == null) {
            throw new NullPointerException("name");
        }
        // start position – just return the suffix
        if (position == -1) {
            return suffix;
        }
        // end position – whole name + '.' + suffix
        if (position >= name.length()) {
            return name + "." + suffix;
        }
        // Position points to a delimiter: use substring up to that delimiter
        if (name.charAt(position) == '.') {
            return name.substring(0, position) + "." + suffix;
        }
        // Position is inside a segment – find the previous delimiter
        int prevDelimiter = name.lastIndexOf('.', position - 1);
        if (prevDelimiter >= 0) {
            return name.substring(0, prevDelimiter) + "." + suffix;
        }
        // No previous delimiter (we are in the first segment) – behave like start
        return suffix;
    }

    private boolean isEndOfString(int p) {
        return name != null && p >= name.length();
    }

    private int prevPos(int p) {
        if (name == null || p <= 0) {
            return -1;
        }
        return name.lastIndexOf('.', p - 1);
    }

    /**
     * When the iterator is positioned at the start (pos == -1) the method should
     * simply return the supplied suffix.
     */
//     @Test
//     void getAllPreviousSegmentsWith_startPosition_returnsSuffixOnly() {
//         NameIterator iterator = new NameIterator("any.name", -1);
//         String result = iterator.getAllPreviousSegmentsWith("suffix");
//         assertEquals("suffix", result, "When position is -1 the suffix should be returned unchanged");
//     }

    /**
     * When the iterator is positioned at a delimiter, the method should return the
     * part of the name before that delimiter, followed by a dot and the suffix.
     */
//     @Test
//     void getAllPreviousSegmentsWith_middleDelimiter_returnsPrefixDotSuffix() {
//         // "foo.bar.baz" – delimiters at indexes 3 and 7
//         // Position at the second delimiter (index 7) should give "foo.bar"
//         NameIterator iterator = new NameIterator("foo.bar.baz", 7);
//         String result = iterator.getAllPreviousSegmentsWith("suffix");
//         assertEquals("foo.bar.suffix", result, "The method should return the substring before the delimiter plus '.' and the suffix");
//     }

    /**
     * When the iterator is positioned at the end of the name (pos == name.length()),
     * the whole name should be returned followed by a dot and the suffix.
     */
//     @Test
//     void getAllPreviousSegmentsWith_endPosition_returnsWholeNameDotSuffix() {
//         String name = "alpha.beta";
//         NameIterator iterator = new NameIterator(name, name.length());
//         String result = iterator.getAllPreviousSegmentsWith("end");
//         assertEquals(name + ".end", result, "When positioned at the end the whole name plus '.' and the suffix should be returned");
//     }

    /**
     * Verify that the method works correctly with an empty suffix.
     */
//     @Test
//     void getAllPreviousSegmentsWith_emptySuffix() {
//         // position after first dot
//         NameIterator iterator = new NameIterator("one.two.three", 3);
//         String result = iterator.getAllPreviousSegmentsWith("");
//         assertEquals("one.", result, "With an empty suffix the result should be the prefix followed by a single '.'");
//     }

    /**
     * Verify that a name without any delimiter behaves like the start position
     * when pos == -1, and like the end position when pos == name.length().
     */
//     @Test
//     void getAllPreviousSegmentsWith_singleSegmentName() {
//         String name = "singleton";
//         // start position
//         NameIterator startIter = new NameIterator(name, -1);
//         assertEquals("suffix", startIter.getAllPreviousSegmentsWith("suffix"));
//         // end position
//         NameIterator endIter = new NameIterator(name, name.length());
//         assertEquals(name + ".suffix", endIter.getAllPreviousSegmentsWith("suffix"));
//     }

//     @ParameterizedTest(name = "[{index}] name=''{0}'', pos={1}, suffix=''{2}'' → expected=''{3}''")
//     @MethodSource("provideTestCases")
//     @DisplayName("Comprehensive tests for getAllPreviousSegmentsWith")
//     void testGetAllPreviousSegmentsWith(String name, int position, String suffix, String expectedResult, Class<? extends Throwable> expectedException) {
//         NameIterator iterator = new NameIterator(name, position);
//         if (expectedException != null) {
//             assertThrows(expectedException, () -> iterator.getAllPreviousSegmentsWith(suffix), () -> String.format("Expected %s when suffix='%s' and name='%s'", expectedException.getSimpleName(), suffix, name));
//         } else {
//             String actual = iterator.getAllPreviousSegmentsWith(suffix);
//             assertEquals(expectedResult, actual, () -> String.format("Unexpected result for name='%s', pos=%d, suffix='%s'", name, position, suffix));
//         }
//     }

//     @Test
//     @DisplayName("Null suffix should cause NullPointerException")
//     void getAllPreviousSegmentsWith_nullSuffix_throwsNPE() {
//         NameIterator iterator = new NameIterator("a.b.c", 3);
//         assertThrows(NullPointerException.class, () -> iterator.getAllPreviousSegmentsWith(null), "Passing a null suffix must raise NullPointerException");
//     }

//     @Test
//     @DisplayName("Null name should cause NullPointerException")
//     void getAllPreviousSegmentsWith_nullName_throwsNPE() {
//         // The constructor itself will store a null reference; the method should
//         // fail when it attempts to call name.substring(...)
//         NameIterator iterator = new NameIterator(null, 0);
//         assertThrows(NullPointerException.class, () -> iterator.getAllPreviousSegmentsWith("test"), "Instantiating with a null name must raise NullPointerException when the method is invoked");
//     }

    @Override
    public String toString() {
        return "NameIterator{name='" + name + "', position=" + position + '}';
    }
}