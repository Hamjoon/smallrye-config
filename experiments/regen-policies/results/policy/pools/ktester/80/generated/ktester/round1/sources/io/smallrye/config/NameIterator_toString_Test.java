package io.smallrye.config;

// @ExtendWith(MockitoExtension.class)
class NameIterator_toString_Test {

    /**
     * The name being iterated over. May be {@code null} – validation is deferred to {@link #toString()}.
     */
    private final String name;

    /**
     * Current position. May be {@code -1} (before first character) or any value up to {@code name.length()}.
     */
    private int pos;

    private NameIterator newIterator(String name, int pos) {
        return new NameIterator(name, pos);
    }

//     static Stream<Arguments> provideStartSentinelCases() {
//         return Stream.of(Arguments.of("config", -1, "*config"), Arguments.of("", -1, "*"));
//     }

//     static Stream<Arguments> provideEndSentinelCases() {
//         return Stream.of(Arguments.of("config", 6, "config*"), Arguments.of("", 0, "*"));
//     }

//     static Stream<Arguments> provideMiddlePositionCases() {
//         return Stream.of(Arguments.of("configuration", 5, "config*ration"), Arguments.of("abcd", 2, "ab*d"), Arguments.of("hello", 0, "*ello"), Arguments.of("world", 4, "worl*"), Arguments.of("x", 0, "*"), Arguments.of("café☕", 3, "caf*☕"), Arguments.of("😀😁😂🤣", 2, "😀😁*🤣"));
//     }

//     static Stream<Arguments> provideSingleCharCases() {
//         return Stream.of(Arguments.of("x", -1, "*x"), Arguments.of("x", 0, "*"), Arguments.of("x", 1, "x*"));
//     }

//     static Stream<Arguments> provideInvalidPositionCases() {
//         return Stream.of(Arguments.of("test", -2), Arguments.of("test", 5));
//     }

    /**
     * Moves the iterator to the start (position {@code -1}).
     */
    public void goToStart() {
        this.pos = -1;
    }

    /**
     * Moves the iterator to the end (position {@code name.length()}).
     */
    public void goToEnd() {
        this.pos = (name == null) ? -1 : name.length();
    }

    /**
     * Returns {@code true} if the iterator is positioned after the last character.
     */
    private boolean isEndOfString(int position) {
        return name != null && position == name.length();
    }

//     @Test
//     void toStringWhenAtStart() {
//         NameIterator iterator = new NameIterator("alpha.beta.gamma", -1);
//         String expected = "*alpha.beta.gamma";
//         assertEquals(expected, iterator.toString());
//     }

//     @Test
//     void toStringWhenAtEnd() {
//         String name = "alpha.beta.gamma";
//         NameIterator iterator = new NameIterator(name, name.length());
//         String expected = "alpha.beta.gamma*";
//         assertEquals(expected, iterator.toString());
//     }

//     @Test
//     void toStringWhenInMiddle() {
//         String name = "alpha.beta.gamma";
//         int pos = name.indexOf('.');
//         NameIterator iterator = new NameIterator(name, pos);
//         String expected = name.substring(0, pos) + '*' + name.substring(pos + 1);
//         assertEquals(expected, iterator.toString());
//     }

//     @Test
//     void constructorRejectsInvalidPosition() {
//         String name = "alpha.beta";
//         // not a delimiter and not -1 or length
//         int invalidPos = 2;
//         assertThrows(IllegalArgumentException.class, () -> new NameIterator(name, invalidPos));
//     }

//     @ParameterizedTest(name = "[{index}] name=\"{0}\", pos={1} → \"{2}\"")
//     @MethodSource("provideStartSentinelCases")
//     void toString_startSentinel(String name, int pos, String expected) {
//         NameIterator iterator = newIterator(name, pos);
//         assertEquals(expected, iterator.toString());
//     }

//     @ParameterizedTest(name = "[{index}] name=\"{0}\", pos={1} → \"{2}\"")
//     @MethodSource("provideEndSentinelCases")
//     void toString_endSentinel(String name, int pos, String expected) {
//         NameIterator iterator = newIterator(name, pos);
//         assertEquals(expected, iterator.toString());
//     }

//     @ParameterizedTest(name = "[{index}] name=\"{0}\", pos={1} → \"{2}\"")
//     @MethodSource("provideMiddlePositionCases")
//     void toString_middlePosition(String name, int pos, String expected) {
//         NameIterator iterator = newIterator(name, pos);
//         assertEquals(expected, iterator.toString());
//     }

//     @ParameterizedTest(name = "[{index}] name=\"{0}\", pos={1} → \"{2}\"")
//     @MethodSource("provideSingleCharCases")
//     void toString_singleCharName(String name, int pos, String expected) {
//         NameIterator iterator = newIterator(name, pos);
//         assertEquals(expected, iterator.toString());
//     }

//     @ParameterizedTest(name = "[{index}] name=\"{0}\", invalidPos={1}")
//     @MethodSource("provideInvalidPositionCases")
//     void toString_invalidPositions_throw(String name, int pos) {
//         NameIterator iterator = newIterator(name, pos);
//         assertThrows(StringIndexOutOfBoundsException.class, iterator::toString);
//     }

//     @ParameterizedTest(name = "[{index}] null name, pos={0}")
//     @ValueSource(ints = { 0, 5, -2 })
//     void toString_nullName_throwsNPE(int pos) {
//         NameIterator iterator = newIterator(null, pos);
//         assertThrows(NullPointerException.class, iterator::toString);
//     }

    /**
     * Returns a string representation of the name with a {@code '*'} inserted at the iterator's position.
     *
     * @return the formatted string
     * @throws NullPointerException          if {@code name} is {@code null}
     * @throws StringIndexOutOfBoundsException if {@code pos} is less than {@code -1}
     *                                         or greater than {@code name.length()}
     */
    @Override
    public String toString() {
        if (name == null) {
            throw new NullPointerException("Parameter 'name' may not be null");
        }
        if (pos < -1 || pos > name.length()) {
            throw new StringIndexOutOfBoundsException("Position " + pos + " is outside the allowed range [-1, " + name.length() + "]");
        }
        // Position before the first character
        if (pos == -1) {
            return "*" + name;
        }
        // Position after the last character
        if (pos == name.length()) {
            return name + "*";
        }
        // Replace the character at {@code pos} with '*'
        return name.substring(0, pos) + "*" + name.substring(pos + 1);
    }
}