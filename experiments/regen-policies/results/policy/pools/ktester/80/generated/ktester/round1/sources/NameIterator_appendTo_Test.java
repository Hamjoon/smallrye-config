package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.*;
import org.junit.jupiter.params.provider.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class NameIterator_appendTo_Test {

    private static Stream<Arguments> normalStringProvider() {
        return Stream.of(// 1️⃣ Empty previous segments -> no change
        Arguments.of(// stubbed return
        "", // initial StringBuilder
        new StringBuilder(), // expected result
        "", "When getAllPreviousSegments() returns an empty string, appendTo should leave the StringBuilder unchanged (still empty)."), // 2️⃣ Single segment “foo”
        Arguments.of("foo", new StringBuilder(), "foo", "When getAllPreviousSegments() returns a single segment \"foo\", appendTo should append exactly that value."), // 3️⃣ Existing content with a prefix
        Arguments.of("foo.bar.baz", new StringBuilder("prefix-"), "prefix-foo.bar.baz", "When getAllPreviousSegments() returns a dotted name \"foo.bar.baz\", appendTo should append it to the existing content of the StringBuilder."), // 4️⃣ String exactly at MAX_LENGTH (2048 'a's)
        Arguments.of(repeat('a', NameIterator.MAX_LENGTH), new StringBuilder(), repeat('a', NameIterator.MAX_LENGTH), "When getAllPreviousSegments() returns a string exactly at MAX_LENGTH (2048 characters), appendTo must correctly append the full string without truncation."));
    }

    /**
     * Utility to repeat a character {@code count} times.
     *
     * @param c     the character to repeat
     * @param count how many times to repeat it
     * @return a {@link String} consisting of {@code c} repeated {@code count} times
     */
    private static String repeat(char c, int count) {
        char[] arr = new char[count];
        java.util.Arrays.fill(arr, c);
        return new String(arr);
    }

    @Test
    void appendToWhenAtStartShouldAppendEmptyString() {
        NameIterator iterator = new NameIterator("foo.bar");
        StringBuilder sb = new StringBuilder();
        iterator.appendTo(sb);
        assertEquals("", sb.toString(), "When the iterator is at the start, no previous segments should be appended");
    }

    @Test
    void appendToAfterFirstSegmentShouldAppendFirstSegment() {
        NameIterator iterator = new NameIterator("foo.bar");
        // move to the second segment, so the first segment becomes “previous”
        iterator.next();
        StringBuilder sb = new StringBuilder();
        iterator.appendTo(sb);
        assertEquals("foo", sb.toString(), "After moving once, only the first segment should be appended");
    }

    @Test
    void appendToAtEndShouldAppendAllSegments() {
        NameIterator iterator = new NameIterator("foo.bar");
        // now at second segment
        iterator.next();
        // move to the end (pos == name.length())
        iterator.next();
        StringBuilder sb = new StringBuilder();
        iterator.appendTo(sb);
        assertEquals("foo.bar", sb.toString(), "When the iterator is positioned at the end, all segments should be appended");
    }

    @Test
    void appendToWithQuotedSegmentShouldHandleQuotesCorrectly() {
        // The iterator treats quoted segments as a single logical segment without the surrounding quotes.
        NameIterator iterator = new NameIterator("one.\"two.three\".four");
        // points to quoted segment "two.three"
        iterator.next();
        // now after the quoted segment, previous segments are "one.two.three"
        iterator.next();
        StringBuilder sb = new StringBuilder();
        iterator.appendTo(sb);
        assertEquals("one.two.three", sb.toString(), "Quoted segments should be unquoted when appended as previous segments");
    }

    @Test
    void appendToAfterMultipleAdvancesShouldAccumulateCorrectly() {
        NameIterator iterator = new NameIterator("a.b.c.d");
        // after "a"
        iterator.next();
        // after "b"
        iterator.next();
        // At this point previous segments are "a.b"
        StringBuilder sb = new StringBuilder();
        iterator.appendTo(sb);
        assertEquals("a.b", sb.toString(), "Previous segments after two advances should be \"a.b\"");
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("normalStringProvider")
    void appendToNormalStrings(String stubReturn, StringBuilder initialSb, String expected, String description) {
        // Arrange – spy the iterator and stub getAllPreviousSegments()
        NameIterator iterator = spy(new NameIterator("dummy"));
        doReturn(stubReturn).when(iterator).getAllPreviousSegments();
        // Act
        iterator.appendTo(initialSb);
        // Assert
        assertEquals(expected, initialSb.toString(), description);
    }

    @Test
    void appendToWhenPreviousSegmentsAreNull() {
        // Stub getAllPreviousSegments() to return null
        NameIterator iterator = spy(new NameIterator("dummy"));
        doReturn(null).when(iterator).getAllPreviousSegments();
        StringBuilder sb = new StringBuilder("start");
        iterator.appendTo(sb);
        // Java's StringBuilder.append(null) appends the literal "null"
        assertEquals("startnull", sb.toString(), "If getAllPreviousSegments() returns null, StringBuilder.append(null) appends the literal \"null\".");
    }

    @Test
    void appendToWithNullStringBuilderThrowsNPE() {
        NameIterator iterator = new NameIterator("dummy");
        assertThrows(NullPointerException.class, () -> iterator.appendTo(null), "Calling appendTo with a null StringBuilder should result in a NullPointerException because the method dereferences sb without a null‑check.");
    }

    @Test
    void appendToEmptyPreviousSegmentsLeavesExistingContentUntouched() {
        NameIterator iterator = spy(new NameIterator("dummy"));
        doReturn("").when(iterator).getAllPreviousSegments();
        StringBuilder sb = new StringBuilder("already‑here-");
        iterator.appendTo(sb);
        assertEquals("already‑here-", sb.toString(), "Stub getAllPreviousSegments() to return an empty string. The method should leave the existing content untouched.");
    }

    @Test
    void appendToWhenPreviousSegmentsLongerThanMaxLength() {
        // 2050 characters
        String longString = repeat('b', NameIterator.MAX_LENGTH + 2);
        NameIterator iterator = spy(new NameIterator("dummy"));
        doReturn(longString).when(iterator).getAllPreviousSegments();
        StringBuilder sb = new StringBuilder();
        iterator.appendTo(sb);
        assertEquals(2050, sb.length(), "The method must append the whole string; there is no truncation logic in appendTo, so the final length should be 2050.");
        assertEquals(longString, sb.toString(), "Content should consist solely of the returned 'b' characters.");
    }

    @Test
    void appendToPreservesWhitespaceAndPunctuation() {
        String special = "  leading space,inner\tTab,comma,;semicolon!";
        NameIterator iterator = spy(new NameIterator("dummy"));
        doReturn(special).when(iterator).getAllPreviousSegments();
        StringBuilder sb = new StringBuilder();
        iterator.appendTo(sb);
        assertEquals(special, sb.toString(), "appendTo should forward the exact characters without alteration.");
    }

    @Test
    void appendToHandlesUnicodeCharacters() {
        String unicode = "😀🚀éß";
        NameIterator iterator = spy(new NameIterator("dummy"));
        doReturn(unicode).when(iterator).getAllPreviousSegments();
        StringBuilder sb = new StringBuilder("prefix-");
        iterator.appendTo(sb);
        assertEquals("prefix-" + unicode, sb.toString(), "appendTo should correctly handle emoji and non‑ASCII characters.");
    }

    @Test
    void appendToMultipleSequentialCallsConcatenateResults() {
        NameIterator iterator = spy(new NameIterator("dummy"));
        // Return different values on successive invocations
        doReturn("first", "second", "third").when(iterator).getAllPreviousSegments();
        StringBuilder sb = new StringBuilder();
        // appends "first"
        iterator.appendTo(sb);
        // appends "second"
        iterator.appendTo(sb);
        // appends "third"
        iterator.appendTo(sb);
        assertEquals("firstsecondthird", sb.toString(), "After three calls, the StringBuilder should contain the concatenation of all returned strings.");
    }
}