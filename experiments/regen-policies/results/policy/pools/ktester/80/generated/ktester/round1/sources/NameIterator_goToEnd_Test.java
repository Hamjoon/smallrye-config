package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import java.util.NoSuchElementException;

@ExtendWith(MockitoExtension.class)
class NameIterator_goToEnd_Test {

    /**
     * Provides the data for the normal‑behaviour tests of {@code goToEnd()}.
     *
     * Each {@link Arguments} contains:
     * <ul>
     *   <li>the name string to iterate over</li>
     *   <li>the expected position after {@code goToEnd()}</li>
     *   <li>whether {@code hasNext()} must be {@code false}</li>
     *   <li>a flag indicating whether we need to call {@code previous()}
     *       and then check {@code getPreviousSegment()}</li>
     *   <li>if the previous‑segment check is required, the expected segment</li>
     * </ul>
     */
    private static Stream<Arguments> goToEndBehaviorProvider() {
        return Stream.of(// Empty name
        Arguments.of("", 0, false, false, null), // Single‑character name
        Arguments.of("a", 1, false, false, null), // Multi‑segment name; after goToEnd() we call previous() and expect the last segment "def"
        Arguments.of("abc.def", "abc.def".length(), false, true, "def"), // Name whose length equals MAX_LENGTH (2048)
        Arguments.of(generateString(NameIterator.MAX_LENGTH), NameIterator.MAX_LENGTH, false, false, null));
    }

    /**
     * Generates a {@code String} consisting of the character {@code 'a'}
     * repeated {@code length} times.
     *
     * @param length the desired length
     * @return a string of the given length
     */
    private static String generateString(int length) {
        return "a".repeat(Math.max(0, length));
    }

    @Test
    void goToEndFromStart() {
        // Given a NameIterator positioned at the start (pos = -1)
        NameIterator iterator = new NameIterator("alpha.beta.gamma");
        // When goToEnd is invoked
        iterator.goToEnd();
        // Then the internal position should be at the end of the name
        assertEquals("alpha.beta.gamma".length(), iterator.getPosition(), "Position should be set to the length of the name");
        // And there must be no next segment
        assertFalse(iterator.hasNext(), "After moving to the end there should be no next segment");
        // getNextSegment() is defined to throw NoSuchElementException when no element is available,
        // therefore we only verify that the exception is thrown rather than expecting null.
        assertThrows(NoSuchElementException.class, iterator::getNextSegment, "getNextSegment() should throw when called at the end of the name");
    }

    @Test
    void goToEndFromMiddle() {
        // Given a NameIterator that has already moved forward one segment
        NameIterator iterator = new NameIterator("one.two.three");
        // now positioned at the start of "two"
        iterator.next();
        // Verify the pre‑condition
        assertEquals(3, iterator.getPosition(), "Pre‑condition: position should be after the first delimiter");
        // When goToEnd is invoked
        iterator.goToEnd();
        // Then the position should be at the end of the name
        assertEquals("one.two.three".length(), iterator.getPosition(), "Position should be set to the length of the name after goToEnd");
        // And there should be no next segment
        assertFalse(iterator.hasNext(), "No next segment should be available after moving to the end");
        // As above, verify that getNextSegment throws
        assertThrows(NoSuchElementException.class, iterator::getNextSegment, "getNextSegment() should throw when called at the end of the name");
    }

    @Test
    void goToEndWhenAlreadyAtEnd() {
        // Given a NameIterator constructed to start at the end
        // (the constructor with a boolean flag is part of the original library)
        // startAtEnd = true
        NameIterator iterator = new NameIterator("x.y", true);
        // Verify that it is already at the end
        assertEquals("x.y".length(), iterator.getPosition(), "Pre‑condition: iterator should already be at the end");
        // When goToEnd is invoked again (should be a no‑op)
        iterator.goToEnd();
        // Then the position should remain unchanged
        assertEquals("x.y".length(), iterator.getPosition(), "Position should remain at the end after repeated goToEnd calls");
    }

    @Test
    void goToEndWithEmptyName() {
        // Given an iterator for an empty name
        NameIterator iterator = new NameIterator("");
        // When goToEnd is invoked
        iterator.goToEnd();
        // Then the position should be zero (the length of the empty string)
        assertEquals(0, iterator.getPosition(), "Position should be zero for an empty name");
        // And there must be no next segment
        assertFalse(iterator.hasNext(), "hasNext() must be false for an empty name");
        // getNextSegment() should throw NoSuchElementException
        assertThrows(NoSuchElementException.class, iterator::getNextSegment, "getNextSegment() should throw when called on an empty name");
    }

    @ParameterizedTest(name = "[{index}] goToEnd on \"{0}\"")
    @MethodSource("goToEndBehaviorProvider")
    void goToEndBehavior(String name, int expectedPos, boolean expectedHasNext, boolean checkPreviousSegment, String expectedPrevSegment) {
        // Given
        NameIterator iterator = new NameIterator(name);
        // When
        iterator.goToEnd();
        // Then – position must be equal to the length of the name
        assertEquals(expectedPos, iterator.getPosition(), "Position should be set to the length of the name");
        // Then – hasNext must be false (no more segments after the end)
        assertEquals(expectedHasNext, iterator.hasNext(), "hasNext() should be false after moving to the end");
        // Optional additional verification for the previous segment
        if (checkPreviousSegment) {
            // Move one step back to the last segment
            iterator.previous();
            // After moving back, the next segment we encounter should be the
            // expected one (the iterator is now positioned *before* that segment)
            assertEquals(expectedPrevSegment, iterator.getNextSegment(), "After calling previous(), the next segment should match the expected previous segment");
        }
    }

    /**
     * Verifies that calling {@code goToEnd()} repeatedly does not change the
     * iterator state (idempotence) – this corresponds to the JSON case
     * *“Position remains 2048 after a second goToEnd() call”.*
     */
    @Test
    void goToEndIdempotentWhenAtMaxLength() {
        // Given a name whose length equals the defined MAX_LENGTH
        String maxLengthName = generateString(NameIterator.MAX_LENGTH);
        NameIterator iterator = new NameIterator(maxLengthName);
        // First call – move to the end
        iterator.goToEnd();
        assertEquals(NameIterator.MAX_LENGTH, iterator.getPosition(), "First goToEnd() should set position to MAX_LENGTH");
        // Second call – should leave the position unchanged
        iterator.goToEnd();
        assertEquals(NameIterator.MAX_LENGTH, iterator.getPosition(), "Second goToEnd() must keep the position at MAX_LENGTH");
        // No next element should be available
        assertFalse(iterator.hasNext(), "hasNext() must remain false after repeated goToEnd()");
    }

    @Test
    void goToEndThrowsNullPointerExceptionWhenNameIsNull() throws Exception {
        // Given a normal iterator (the constructor itself does not accept null)
        NameIterator iterator = new NameIterator("dummy");
        // Use reflection to corrupt the private 'name' field
        Field nameField = NameIterator.class.getDeclaredField("name");
        nameField.setAccessible(true);
        nameField.set(iterator, null);
        // When & Then – invoking goToEnd() must throw NPE
        assertThrows(NullPointerException.class, iterator::goToEnd, "goToEnd() should throw NullPointerException when internal name is null");
    }
}