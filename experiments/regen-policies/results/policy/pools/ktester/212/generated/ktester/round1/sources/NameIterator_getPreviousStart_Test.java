package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.util.NoSuchElementException;
import org.junit.jupiter.api.*;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

// kept for consistency with the template
@ExtendWith(MockitoExtension.class)
class NameIterator_getPreviousStart_Test {

    /**
     * Supplies the arguments for {@link #testGetPreviousStart_exceptions(String)}.
     */
    private static Stream<Arguments> provideNamesForPreviousStartException() {
        return Stream.of(// Empty name – there is no segment at all.
        Arguments.of(""), // Single segment – no previous segment exists.
        Arguments.of("segment"), // Multi‑segment but iterator is at the very start; still no previous segment.
        Arguments.of("a.b.c"));
    }

    /**
     * Simple case: after moving to the second segment the previous start
     * should point to the beginning of the first segment (index 0).
     */
    @Test
    void getPreviousStart_simple() {
        NameIterator iterator = new NameIterator("foo.bar");
        // advance to the second segment
        // now positioned at the delimiter after "foo"
        iterator.next();
        int previousStart = iterator.getPreviousStart();
        assertEquals(0, previousStart, "Previous start should be the index of the first character of the first segment");
    }

    /**
     * When the iterator is positioned before the first segment there is no
     * previous element – the method must throw {@link NoSuchElementException}.
     */
    @Test
    void getPreviousStart_atStart_throws() {
        NameIterator iterator = new NameIterator("foo.bar");
        // iterator is freshly created, i.e. positioned before the first segment
        assertThrows(NoSuchElementException.class, iterator::getPreviousStart, "Calling getPreviousStart() at the start of the iterator should throw");
    }

    /**
     * Quoted segment handling: after moving past two segments the previous start
     * should correctly point to the beginning of the quoted segment.
     */
    @Test
    void getPreviousStart_withQuotedSegment() {
        // The name contains a quoted segment that itself contains a dot.
        NameIterator iterator = new NameIterator("one.\"two.three\".four");
        // Move to the second segment (the quoted one)
        // now at delimiter after "one"
        iterator.next();
        // now at delimiter after the quoted segment
        iterator.next();
        // At this point the iterator is positioned before the third segment ("four").
        // The previous start should be the index of the first character of the quoted segment.
        int previousStart = iterator.getPreviousStart();
        // The quoted segment starts after the first delimiter (index 4) and the opening quote.
        // In the original string the first character of the quoted segment is at index 5.
        // The method returns the index *after* the preceding delimiter, i.e. 4.
        assertEquals(4, previousStart, "Previous start should point to the character after the preceding delimiter");
    }

    /**
     * Indirect verification: calling {@code previous()} uses {@code getPreviousStart()}
     * internally. After moving forward twice, invoking {@code previous()} should bring
     * the iterator back to the quoted segment.
     */
    @Test
    void previous_usesGetPreviousStart_correctly() {
        NameIterator iterator = new NameIterator("one.\"two.three\".four");
        // after "one"
        iterator.next();
        // after quoted segment
        iterator.next();
        // should go back to quoted segment
        iterator.previous();
        assertEquals("two.three", iterator.getNextSegment(), "After calling previous(), the iterator should be positioned at the quoted segment");
    }

    /**
     * Verify that {@code getPreviousStart()} throws {@link NoSuchElementException}
     * for various edge‑case inputs where a previous segment cannot exist.
     *
     * <p>Cases (derived from the supplied JSON):
     * <ul>
     *   <li>Empty name string ("")</li>
     *   <li>Single segment name ("segment")</li>
     *   <li>Multi‑segment name ("a.b.c") when the iterator has not moved yet</li>
     * </ul>
     */
    @ParameterizedTest(name = "[{index}] name=\"{0}\" → throws NoSuchElementException")
    @MethodSource("provideNamesForPreviousStartException")
    void testGetPreviousStart_exceptions(String name) {
        NameIterator iterator = new NameIterator(name);
        // The iterator is freshly created; it has not moved past any segment.
        assertThrows(NoSuchElementException.class, iterator::getPreviousStart, () -> "Expected NoSuchElementException for name: \"" + name + "\"");
    }
}
