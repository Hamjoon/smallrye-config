package io.smallrye.config;

import java.util.NoSuchElementException;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class NameIterator_getPreviousSegment_Test {

    // original name
//     private final String name;

    // parsed, unquoted segments
    private final List<String> segments = new ArrayList<>();

    // start index of each segment in the original string
    private final List<Integer> starts = new ArrayList<>();

    // end index (exclusive) of each segment in the original string
    private final List<Integer> ends = new ArrayList<>();

    /**
     * Current logical position – see class Javadoc.
     */
    private int index;

    private static Stream<Arguments> boundaryConditionProvider() {
        return Stream.of(Arguments.of("When positioned at the start of \"foo.bar\" (after goToStart()), getPreviousSegment must throw", createIteratorAtStart("foo.bar")), Arguments.of("For a single‑segment name \"single\", getPreviousSegment must throw NoSuchElementException", createIteratorAtEnd("single")), Arguments.of("Empty name \"\" should cause NoSuchElementException", createIteratorAtEnd("")), Arguments.of("Delimiter‑only name \".\" must throw NoSuchElementException", createIteratorAtEnd(".")));
    }

    /**
     * Helper that creates a NameIterator positioned at the start (before first segment).
     */
    private static NameIterator createIteratorAtStart(String name) {
        NameIterator it = new NameIterator(name);
        // iterator positioned before the first segment
        it.goToStart();
        return it;
    }

    /**
     * Helper that creates a NameIterator positioned at the end (after last segment).
     */
    private static NameIterator createIteratorAtEnd(String name) {
        NameIterator it = new NameIterator(name);
        // iterator positioned after the last segment
        it.goToEnd();
        return it;
    }

    /**
     * Splits {@code name} into logical segments respecting quotes.
     */
    private void parse() {
        int i = 0;
        int length = name.length();
        while (i < length) {
            // skip leading delimiters
            while (i < length && name.charAt(i) == '.') {
                i++;
            }
            if (i >= length) {
                break;
            }
            int segmentStart = i;
            StringBuilder sb = new StringBuilder();
            if (name.charAt(i) == '"') {
                // quoted segment – consume until the matching quote
                // skip opening quote
                i++;
                while (i < length && name.charAt(i) != '"') {
                    sb.append(name.charAt(i));
                    i++;
                }
                // skip closing quote if present
                if (i < length && name.charAt(i) == '"') {
                    i++;
                }
            } else {
                // unquoted – consume until next delimiter or end
                while (i < length && name.charAt(i) != '.') {
                    sb.append(name.charAt(i));
                    i++;
                }
            }
            // record the logical segment
            segments.add(sb.toString());
            starts.add(segmentStart);
            // exclusive end index in the original string
            ends.add(i);
        }
    }

    @Test
    void getPreviousSegment_basicUsage() {
        // "foo.bar.baz" → next() twice positions iterator at "baz"
        NameIterator iterator = new NameIterator("foo.bar.baz");
        // now positioned at "bar"
        iterator.next();
        // now positioned at "baz"
        iterator.next();
        // The segment before the current one ("baz") is "bar"
        assertEquals("bar", iterator.getPreviousSegment(), "Previous segment should be the one before the current position");
        // Repeated calls must be idempotent and must not move the iterator
        assertEquals("bar", iterator.getPreviousSegment(), "Repeated calls must return the same segment and not alter state");
        // The current (next) segment must still be "baz"
        assertEquals("baz", iterator.getNextSegment(), "State must be unchanged after getPreviousSegment calls");
    }

    @Test
    void getPreviousSegment_idempotentBehaviour() {
        NameIterator iterator = new NameIterator("alpha.beta");
        // move to "beta"
        iterator.next();
        String first = iterator.getPreviousSegment();
        String second = iterator.getPreviousSegment();
        assertEquals(first, second, "Multiple invocations must yield the same result");
        // ensure iterator still points to the same place
        assertEquals("beta", iterator.getNextSegment(), "Iterator position must not be altered by getPreviousSegment");
    }

    @Test
    void getPreviousSegment_withQuotedSegment() {
        // quoted segment should be treated as a single logical segment
        NameIterator iterator = new NameIterator("one.\"two.three\".four");
        // now at quoted segment "two.three"
        iterator.next();
        // now at "four"
        iterator.next();
        assertEquals("two.three", iterator.getPreviousSegment(), "Quoted segment should be returned whole, without the surrounding quotes");
    }

    @Test
    void getPreviousSegment_atStart_throwsException() {
        NameIterator iterator = new NameIterator("lonely");
        // iterator is positioned at the start (pos = -1). There is no previous segment.
        assertThrows(NoSuchElementException.class, iterator::getPreviousSegment, "Calling getPreviousSegment at the very beginning must throw NoSuchElementException");
    }

    @Test
    void getPreviousSegment_afterTwoPreviousCalls() {
        // Starting from the end of "foo.bar.baz", move back two segments and
        // verify that getPreviousSegment() returns the segment that precedes the
        // current one ("foo").
        NameIterator iterator = new NameIterator("foo.bar.baz");
        // position after the last segment ("baz")
        iterator.goToEnd();
        // now at "baz"
        iterator.previous();
        // now at "bar"
        iterator.previous();
        // now at "foo"
        iterator.previous();
        // The segment before the current one ("foo") is itself "foo"
        // (the iterator is at the first segment, so the "previous segment"
        // is defined as the segment we are currently on).
        assertEquals("foo", iterator.getPreviousSegment(), "After moving back to the first segment, getPreviousSegment should return that segment");
    }

    @ParameterizedTest(name = "{index} ⇒ {0}")
    @MethodSource("boundaryConditionProvider")
    void getPreviousSegment_boundaryConditions(String description, NameIterator iterator) {
        assertThrows(NoSuchElementException.class, iterator::getPreviousSegment, description);
    }

    @Override
    public String toString() {
        return "NameIterator{" + "name='" + name + '\'' + ", index=" + index + ", segments=" + segments + '}';
    }
}