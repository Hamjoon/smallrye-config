package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class NameIterator_getAllPreviousSegmentsWith_Test {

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
    private static Stream<Arguments> provideTestCases() {
        return Stream.of(// ----- Normal Cases -----
        Arguments.of("a.b.c", 3, "segment", "a.b.segment", null), Arguments.of("single", -1, "last", "last", null), // ----- Edge Cases -----
        Arguments.of("a.b.c", 3, "", "a.b.", null), Arguments.of("a.b.c", 3, null, null, NullPointerException.class), Arguments.of("", -1, "segment", "segment", null), Arguments.of("..", -1, "segment", "segment", null), // ----- Position Variations -----
        Arguments.of("a.b.c", -1, "pref", "pref", null), Arguments.of("a.b.c", 1, "pref", "a.pref", null), // ----- Consecutive Dots -----
        Arguments.of("a..b.c", 4, "seg", "a..b.seg", null), // ----- Leading Dot -----
        Arguments.of(".a.b", 2, "suf", ".a.suf", null), // ----- Suffix With Dot -----
        Arguments.of("a.b.c", 3, ".suf", "a.b..suf", null), // ----- Empty Suffix with No Dot -----
        Arguments.of("single", -1, "", "", null), // ----- Whitespace Suffix -----
        Arguments.of("a.b.c", 3, "  ", "a.b.  ", null), // ----- Unicode Suffix -----
        Arguments.of("a.b", 1, "µñ", "a.µñ", null), // ----- Null Name -----
        Arguments.of(null, 0, "test", null, NullPointerException.class));
    }

    /**
     * When the iterator is positioned at the start (pos == -1) the method should
     * simply return the supplied suffix.
     */
    @Test
    void getAllPreviousSegmentsWith_startPosition_returnsSuffixOnly() {
        NameIterator iterator = new NameIterator("any.name", -1);
        String result = iterator.getAllPreviousSegmentsWith("suffix");
        assertEquals("suffix", result, "When position is -1 the suffix should be returned unchanged");
    }

    /**
     * When the iterator is positioned at a delimiter, the method should return the
     * part of the name before that delimiter, followed by a dot and the suffix.
     */
    @Test
    void getAllPreviousSegmentsWith_middleDelimiter_returnsPrefixDotSuffix() {
        // "foo.bar.baz" – delimiters at indexes 3 and 7
        // Position at the second delimiter (index 7) should give "foo.bar"
        NameIterator iterator = new NameIterator("foo.bar.baz", 7);
        String result = iterator.getAllPreviousSegmentsWith("suffix");
        assertEquals("foo.bar.suffix", result, "The method should return the substring before the delimiter plus '.' and the suffix");
    }

    /**
     * When the iterator is positioned at the end of the name (pos == name.length()),
     * the whole name should be returned followed by a dot and the suffix.
     */
    @Test
    void getAllPreviousSegmentsWith_endPosition_returnsWholeNameDotSuffix() {
        String name = "alpha.beta";
        NameIterator iterator = new NameIterator(name, name.length());
        String result = iterator.getAllPreviousSegmentsWith("end");
        assertEquals(name + ".end", result, "When positioned at the end the whole name plus '.' and the suffix should be returned");
    }

    /**
     * Verify that the method works correctly with an empty suffix.
     */
    @Test
    void getAllPreviousSegmentsWith_emptySuffix() {
        // position after first dot
        NameIterator iterator = new NameIterator("one.two.three", 3);
        String result = iterator.getAllPreviousSegmentsWith("");
        assertEquals("one.", result, "With an empty suffix the result should be the prefix followed by a single '.'");
    }

    /**
     * Verify that a name without any delimiter behaves like the start position
     * when pos == -1, and like the end position when pos == name.length().
     */
    @Test
    void getAllPreviousSegmentsWith_singleSegmentName() {
        String name = "singleton";
        // start position
        NameIterator startIter = new NameIterator(name, -1);
        assertEquals("suffix", startIter.getAllPreviousSegmentsWith("suffix"));
        // end position
        NameIterator endIter = new NameIterator(name, name.length());
        assertEquals(name + ".suffix", endIter.getAllPreviousSegmentsWith("suffix"));
    }

    @ParameterizedTest(name = "[{index}] name=''{0}'', pos={1}, suffix=''{2}'' → expected=''{3}''")
    @MethodSource("provideTestCases")
    @DisplayName("Comprehensive tests for getAllPreviousSegmentsWith")
    void testGetAllPreviousSegmentsWith(String name, int position, String suffix, String expectedResult, Class<? extends Throwable> expectedException) {
        // Construct the iterator – the constructor is public in the library and
        // accepts the name and the current position.
        NameIterator iterator = new NameIterator(name, position);
        if (expectedException != null) {
            // The method is expected to throw an exception (NPE for null suffix or null name)
            assertThrows(expectedException, () -> iterator.getAllPreviousSegmentsWith(suffix), () -> String.format("Expected %s when suffix='%s' and name='%s'", expectedException.getSimpleName(), suffix, name));
        } else {
            // Normal execution – verify the exact string result
            String actual = iterator.getAllPreviousSegmentsWith(suffix);
            assertEquals(expectedResult, actual, () -> String.format("Unexpected result for name='%s', pos=%d, suffix='%s'", name, position, suffix));
        }
    }

    @Test
    @DisplayName("Null suffix should cause NullPointerException")
    void getAllPreviousSegmentsWith_nullSuffix_throwsNPE() {
        NameIterator iterator = new NameIterator("a.b.c", 3);
        assertThrows(NullPointerException.class, () -> iterator.getAllPreviousSegmentsWith(null), "Passing a null suffix must raise NullPointerException");
    }

    @Test
    @DisplayName("Null name should cause NullPointerException")
    void getAllPreviousSegmentsWith_nullName_throwsNPE() {
        // The constructor itself will store a null reference; the method should
        // fail when it attempts to call name.substring(...)
        NameIterator iterator = new NameIterator(null, 0);
        assertThrows(NullPointerException.class, () -> iterator.getAllPreviousSegmentsWith("test"), "Instantiating with a null name must raise NullPointerException when the method is invoked");
    }
}
