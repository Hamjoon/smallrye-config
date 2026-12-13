package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.lang.reflect.Constructor;
import java.util.NoSuchElementException;
import java.util.stream.Stream;

class NameIterator_getNextSegment_Test {

    static Stream<Arguments> normalBehaviourProvider() {
        return Stream.of(// db.connection.url -> first "db", second "connection"
        Arguments.of("db.connection.url", "db", "connection"));
    }

    static Stream<Arguments> specialCharactersProvider() {
        return Stream.of(Arguments.of("service-api_v1.endpoint", "service-api_v1"), Arguments.of("数据库.连接", "数据库"));
    }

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

    @Test
    void simpleTwoSegmentName() {
        NameIterator it = new NameIterator("foo.bar");
        // first call – iterator is positioned at start
        assertEquals("foo", it.getNextSegment(), "First segment should be 'foo'");
        // subsequent call without moving – should return the same segment
        assertEquals("foo", it.getNextSegment(), "Repeated call should still return 'foo'");
        // move to next segment and verify
        it.next();
        assertEquals("bar", it.getNextSegment(), "After next() the segment should be 'bar'");
    }

    @Test
    void nextAdvancesOnlyWhenExplicitlyCalled() {
        NameIterator it = new NameIterator("alpha.beta.gamma");
        // getNextSegment does not move the iterator
        assertEquals("alpha", it.getNextSegment());
        assertEquals("alpha", it.getNextSegment());
        // explicit navigation moves the cursor
        // now positioned at "beta"
        it.next();
        assertEquals("beta", it.getNextSegment());
        // now positioned at "gamma"
        it.next();
        assertEquals("gamma", it.getNextSegment());
    }

    @Test
    void quotedSegmentIsReturnedWithoutQuotes() {
        NameIterator it = new NameIterator("one.\"two.three\".four");
        assertEquals("one", it.getNextSegment());
        // move to quoted segment
        it.next();
        assertEquals("two.three", it.getNextSegment(), "Quoted segment should be returned without surrounding quotes");
        // move to last segment
        it.next();
        assertEquals("four", it.getNextSegment());
    }

    @Test
    void emptyNameReturnsEmptySegment() {
        NameIterator it = new NameIterator("");
        assertEquals("", it.getNextSegment(), "Empty name should yield an empty segment");
    }

    @Test
    void nameWithSingleSegmentNoDelimiter() {
        NameIterator it = new NameIterator("single");
        assertEquals("single", it.getNextSegment(), "Whole name should be returned when no delimiter is present");
        // calling again should still return the same value
        assertEquals("single", it.getNextSegment());
    }

    @Test
    void nameAtMaximumAllowedLength() {
        // Build a name exactly at MAX_LENGTH consisting of a single segment
        StringBuilder sb = new StringBuilder(NameIterator.MAX_LENGTH);
        for (int i = 0; i < NameIterator.MAX_LENGTH; i++) {
            sb.append('a');
        }
        String maxLengthName = sb.toString();
        NameIterator it = new NameIterator(maxLengthName);
        assertEquals(maxLengthName, it.getNextSegment(), "Name whose length equals MAX_LENGTH should be returned unchanged");
    }

    @Test
    void nameExceedingMaximumLengthThrowsException() {
        // Build a name one character longer than MAX_LENGTH
        StringBuilder sb = new StringBuilder(NameIterator.MAX_LENGTH + 1);
        for (int i = 0; i < NameIterator.MAX_LENGTH + 1; i++) {
            sb.append('b');
        }
        String tooLong = sb.toString();
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> new NameIterator(tooLong), "Creating a NameIterator with a name longer than MAX_LENGTH should throw");
        assertTrue(ex.getMessage().contains("Name is too long"));
    }

    @Test
    void getNextSegmentDoesNotConsumeDelimiter() {
        NameIterator it = new NameIterator("a.b.c");
        assertEquals("a", it.getNextSegment());
        // after calling getNextSegment, the iterator should still be before the first delimiter
        // next() will move past the delimiter
        it.next();
        assertEquals("b", it.getNextSegment());
    }

    @Test
    void getNextSegmentAfterCallingGoToEndThrowsNoSuchElementException() {
        NameIterator it = new NameIterator("x.y");
        // position at the end of the string
        it.goToEnd();
        assertThrows(NoSuchElementException.class, it::getNextSegment, "Calling getNextSegment when iterator is positioned at the end should throw");
    }

    @ParameterizedTest(name = "{index} ⇒ {1}")
    @MethodSource("normalBehaviourProvider")
    void normalBehaviour(String name, String expectedFirst, String expectedSecond) {
        NameIterator it = new NameIterator(name);
        // first segment
        assertEquals(expectedFirst, it.getNextSegment(), "First call to getNextSegment() should return the first segment");
        // move to second segment and verify
        it.next();
        assertEquals(expectedSecond, it.getNextSegment(), "After next() the second segment should be returned");
    }

    @Test
    void emptyNameThrowsNoSuchElementException() {
        NameIterator it = new NameIterator("");
        // According to the specification an empty name has no segment.
        assertThrows(NoSuchElementException.class, it::getNextSegment, "Calling getNextSegment() on an empty name should throw NoSuchElementException");
    }

    @Test
    void singleSegmentNameReturnsWholeName() {
        NameIterator it = new NameIterator("config");
        assertEquals("config", it.getNextSegment(), "A name consisting of a single segment must be returned unchanged");
    }

    @Test
    void maxLengthSingleSegmentIsReturnedCorrectly() {
        // Build a segment exactly MAX_LENGTH characters long
        StringBuilder sb = new StringBuilder(NameIterator.MAX_LENGTH);
        for (int i = 0; i < NameIterator.MAX_LENGTH; i++) {
            sb.append('x');
        }
        String maxSegment = sb.toString();
        NameIterator it = new NameIterator(maxSegment);
        assertEquals(maxSegment, it.getNextSegment(), "A single segment whose length equals MAX_LENGTH must be returned unchanged");
    }

    @Test
    void getNextSegmentAfterIteratingAllSegmentsThrows() {
        NameIterator it = new NameIterator("a.b.c");
        // Walk through the whole name
        while (it.hasNext()) {
            it.next();
        }
        // Now the iterator is positioned after the last segment
        assertThrows(NoSuchElementException.class, it::getNextSegment, "When the iterator is past the final segment, getNextSegment() must throw NoSuchElementException");
    }

    @ParameterizedTest(name = "{index} ⇒ {0}")
    @MethodSource("specialCharactersProvider")
    void specialCharacters(String name, String expectedFirst) {
        NameIterator it = new NameIterator(name);
        assertEquals(expectedFirst, it.getNextSegment(), "The first segment should be returned exactly, preserving hyphens, underscores and Unicode");
    }

    @Test
    void consecutiveDelimitersYieldEmptySegment() {
        NameIterator it = new NameIterator("a..b");
        // first segment "a"
        assertEquals("a", it.getNextSegment());
        // move to the empty segment between the two dots
        it.next();
        assertEquals("", it.getNextSegment(), "An empty segment (two consecutive delimiters) must be returned as an empty string");
        // move to the third segment "b"
        it.next();
        assertEquals("b", it.getNextSegment(), "After the empty segment the next real segment should be returned");
    }

    @Test
    void trailingDelimiterScenarios() {
        NameIterator it = new NameIterator("a.b.");
        // first segment
        assertEquals("a", it.getNextSegment());
        // second segment
        it.next();
        assertEquals("b", it.getNextSegment());
        // move past the trailing dot – there is no further segment
        it.next();
        assertThrows(NoSuchElementException.class, it::getNextSegment, "After the trailing delimiter getNextSegment() must throw NoSuchElementException");
    }

    @Test
    void segmentLongerThanMaxLengthThrowsIllegalArgumentException() {
        // Build a name with a first short segment and a second segment that exceeds MAX_LENGTH
        StringBuilder longSegment = new StringBuilder(NameIterator.MAX_LENGTH + 1);
        for (int i = 0; i < NameIterator.MAX_LENGTH + 1; i++) {
            longSegment.append('z');
        }
        String name = "short." + longSegment;
        // Construction itself may succeed (depends on implementation), but the call to
        // getNextSegment() for the oversized segment must raise IllegalArgumentException.
        NameIterator it = new NameIterator(name);
        // first (valid) segment
        assertEquals("short", it.getNextSegment());
        // advance to the too‑long segment
        it.next();
        // the problematic call
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, it::getNextSegment, "A segment whose length exceeds MAX_LENGTH must cause IllegalArgumentException");
        assertTrue(ex.getMessage().contains("segment") || ex.getMessage().contains("length"), "Exception message should mention segment length");
    }
}
