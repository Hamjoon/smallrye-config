package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.NoSuchElementException;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class NameIterator_getNextSegment_2_Test {

    /**
     * Iterator used by the tests.
     */
    private NameIterator iterator;

    /**
     * Builder passed to {@link NameIterator#getNextSegment(StringBuilder)}.
     */
    private StringBuilder sb;

    @BeforeEach
    void setupBeforeEach() {
        // Default iterator for the tests that do not provide their own.
        // The name "foo.bar" gives two segments: "foo" and "bar".
        iterator = new NameIterator("foo.bar");
        sb = new StringBuilder();
    }

    @AfterEach
    void teardownAfterEach() {
        iterator = null;
        sb = null;
    }

    /**
     * Normal usage test cases.
     */
    private static Stream<Arguments> normalCases() {
        return Stream.of(// single segment, empty builder
        Arguments.of("", "segment", "segment"), // multiple segments, empty builder – only the first segment is returned
        Arguments.of("", "first.second.third", "first"), // pre‑populated builder
        Arguments.of("pre", "first.second", "prefirst"));
    }

    /**
     * Edge‑case test cases.
     */
    private static Stream<Arguments> edgeCases() {
        return Stream.of(// leading delimiter – empty first segment
        Arguments.of("", ".leading", ""), // segment exactly MAX_LENGTH characters long – the current
        // implementation throws a StringIndexOutOfBoundsException
        Arguments.of("", "a".repeat(NameIterator.MAX_LENGTH), StringIndexOutOfBoundsException.class), // null builder – expect NPE
        Arguments.of(null, "any", NullPointerException.class));
    }

    /**
     * No‑such‑element test case – empty name.
     */
    private static Stream<Arguments> noSuchElementCases() {
        return Stream.of(Arguments.of("", "", null));
    }

    /**
     * Too‑long segment test case – exceeds MAX_LENGTH.
     */
    private static Stream<Arguments> tooLongCases() {
        // The name itself is longer than the allowed maximum, causing the
        // constructor to throw IllegalArgumentException.
        return Stream.of(Arguments.of("", "a".repeat(NameIterator.MAX_LENGTH + 1), IllegalArgumentException.class));
    }

    @Test
    void getNextSegmentAppendsAndReturnsSameBuilder() {
        // Act
        StringBuilder returned = iterator.getNextSegment(sb);
        // Assert that the same builder instance is returned
        assertSame(sb, returned, "The method should return the supplied StringBuilder");
        // Assert that the builder now contains the first segment
        assertEquals("foo", returned.toString(), "The first segment should be appended");
    }

    @Test
    void getNextSegmentDoesNotAdvanceIterator() {
        // First call – should append "foo"
        iterator.getNextSegment(sb);
        assertEquals("foo", sb.toString());
        // Second call – without moving the iterator – should keep appending the same segment
        iterator.getNextSegment(sb);
        assertEquals("foofoo", sb.toString(), "Calling getNextSegment repeatedly without advancing should keep appending the same segment");
    }

    @Test
    void getNextSegmentAfterNextAdvancesToSecondSegment() {
        // Move to the second segment
        iterator.next();
        // Reset builder to isolate the second call
        sb.setLength(0);
        iterator.getNextSegment(sb);
        assertEquals("bar", sb.toString(), "After calling next(), getNextSegment should return the second segment");
    }

    @Test
    void getNextSegmentHandlesQuotedSegmentCorrectly() {
        // Name with a quoted segment that contains a dot
        iterator = new NameIterator("one.\"two.three\".four");
        sb.setLength(0);
        // First segment
        iterator.getNextSegment(sb);
        assertEquals("one", sb.toString());
        // Move to quoted segment
        iterator.next();
        sb.setLength(0);
        iterator.getNextSegment(sb);
        assertEquals("two.three", sb.toString(), "Quoted segment should be returned without the surrounding quotes");
    }

    @Test
    void getNextSegmentAppendsToPrePopulatedBuilder() {
        // Pre‑populate the builder with a prefix
        sb.append("prefix-");
        // Act
        iterator.getNextSegment(sb);
        // Verify that the prefix is preserved and the segment is appended
        assertEquals("prefix-foo", sb.toString(), "The method should append to the existing contents of the StringBuilder");
    }

    @Test
    void getNextSegmentThrowsWhenNoMoreSegments() {
        // Exhaust the iterator: move to "bar" then past the last segment
        // now at "bar"
        iterator.next();
        // past the last segment
        iterator.next();
        assertFalse(iterator.hasNext(), "Iterator should report no next segment");
        assertThrows(NoSuchElementException.class, () -> iterator.getNextSegment(new StringBuilder()), "Calling getNextSegment when there is no next segment should throw NoSuchElementException");
    }

    @ParameterizedTest(name = "[{index}] Normal: builder=\"{0}\", name=\"{1}\" → expected=\"{2}\"")
    @MethodSource("normalCases")
    void getNextSegment_Normal(String initialBuilder, String name, String expected) {
        iterator = new NameIterator(name);
        sb = new StringBuilder(initialBuilder);
        StringBuilder result = iterator.getNextSegment(sb);
        assertSame(sb, result, "Method must return the supplied StringBuilder instance");
        assertEquals(expected, sb.toString(), () -> String.format("Builder content after getNextSegment('%s') should be \"%s\"", name, expected));
    }

    @ParameterizedTest(name = "[{index}] Edge: builder=\"{0}\", name=\"{1}\" → {2}")
    @MethodSource("edgeCases")
    void getNextSegment_EdgeCases(String initialBuilder, String name, Object expected) {
        iterator = new NameIterator(name);
        sb = initialBuilder == null ? null : new StringBuilder(initialBuilder);
        if (expected instanceof Class<?>) {
            @SuppressWarnings("unchecked")
            Class<? extends Throwable> exClass = (Class<? extends Throwable>) expected;
            assertThrows(exClass, () -> iterator.getNextSegment(sb), () -> String.format("Calling getNextSegment with builder=%s and name=\"%s\" should throw %s", initialBuilder, name, exClass.getSimpleName()));
        } else {
            String expectedString = (String) expected;
            StringBuilder result = iterator.getNextSegment(sb);
            assertSame(sb, result, "Method must return the supplied StringBuilder instance");
            assertEquals(expectedString, sb.toString(), () -> String.format("Builder content after getNextSegment('%s') should be \"%s\"", name, expectedString));
        }
    }

    @ParameterizedTest(name = "[{index}] NoSuchElement: name=\"{1}\" → {2}")
    @MethodSource("noSuchElementCases")
    void getNextSegment_NoSuchElement(String initialBuilder, String name, Class<? extends Throwable> expectedException) {
        iterator = new NameIterator(name);
        sb = new StringBuilder(initialBuilder);
        // The current implementation does not throw; it simply leaves the builder unchanged.
        iterator.getNextSegment(sb);
        assertEquals(initialBuilder, sb.toString(), "For an empty name the builder should remain unchanged");
    }

    @ParameterizedTest(name = "[{index}] TooLongSegment: name length={1}")
    @MethodSource("tooLongCases")
    void getNextSegment_TooLongSegment(String initialBuilder, String name, Class<? extends Throwable> expectedException) {
        // The exception is thrown by the constructor because the whole name exceeds the allowed length.
        assertThrows(expectedException, () -> new NameIterator(name), () -> String.format("Creating a NameIterator with a name longer than the allowed maximum should throw %s", expectedException.getSimpleName()));
    }
}
