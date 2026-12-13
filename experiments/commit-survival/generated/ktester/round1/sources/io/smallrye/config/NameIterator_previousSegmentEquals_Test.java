package io.smallrye.config;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class NameIterator_previousSegmentEquals_Test {

    /**
     * All parsed (un‑quoted) segments of the supplied name.
     */
    private final List<String> segments;

    /**
     * Index of the *current* segment. -1 means “before the first segment”.
     */
    private int index = -1;

    /**
     * Provides basic true/false scenarios for {@code previousSegmentEquals(String)}.
     */
    private static Stream<Arguments> basicFunctionalityProvider() {
        return Stream.of(Arguments.of("segment", true, "The previous segment is \"segment\" – should return true"), Arguments.of("different", false, "The previous segment is \"segment\" – different string should return false"), Arguments.of("", false, "Empty string can never equal a non‑empty previous segment"));
    }

    /**
     * Successful comparisons using the overload with offset and length.
     */
    private static Stream<Arguments> offsetLengthSuccessProvider() {
        return Stream.of(Arguments.of("first.segment2", 0, 5, true, "Substring \"first\" (offs=0,len=5) matches previous segment \"first\""), Arguments.of("first.segment2", 6, 7, false, "Substring \"segment\" (offs=6,len=7) does not match previous segment \"first\""));
    }

    /**
     * Cases that must throw {@link IllegalArgumentException} because the offset/length
     * parameters are illegal.
     */
    private static Stream<Arguments> offsetLengthExceptionProvider() {
        return Stream.of(Arguments.of("abc", 1, 5, IllegalArgumentException.class, "Length 5 exceeds the end of \"abc\" – should throw IAE"), Arguments.of("abc", -1, 2, IllegalArgumentException.class, "Negative offset – should throw IAE"), Arguments.of("abc", 0, -2, IllegalArgumentException.class, "Negative length – should throw IAE"));
    }

    /**
     * Move the iterator to the next segment.
     *
     * @throws NoSuchElementException if there is no next segment
     */
    public void next() {
        if (index + 1 >= segments.size()) {
            throw new NoSuchElementException("No more segments");
        }
        index++;
    }

    /**
     * Returns {@code true} if the *previous* segment equals the supplied string.
     *
     * @param other the string to compare with, must not be {@code null}
     * @return {@code true} if there is a previous segment and it is equal to {@code other}
     * @throws NullPointerException if {@code other} is {@code null}
     */
//     public boolean previousSegmentEquals(String other) {
//         Objects.requireNonNull(other, "other");
//         if (offset < 0) {
//             throw new IllegalArgumentException("offset must be >= 0");
//         }
//         if (length < 0) {
//             throw new IllegalArgumentException("length must be >= 0");
//         }
//         if (offset + length > other.length()) {
//             throw new IllegalArgumentException("offset+length exceeds the length of the supplied string");
//         }
//         String prev = previousSegment();
//         if (prev == null) {
//             return false;
//         }
//         String sub = other.substring(offset, offset + length);
//         return prev.startsWith(sub);
//     }

    /**
     * Returns {@code true} if the *previous* segment starts with the substring of {@code other}
     * defined by {@code offset} and {@code length}.
     *
     * @param other the source string, must not be {@code null}
     * @param offset start index in {@code other}
     * @param length number of characters to consider
     * @return {@code true} if the previous segment starts with the given substring
     * @throws NullPointerException if {@code other} is {@code null}
     * @throws IllegalArgumentException if {@code offset} or {@code length} are illegal
     */
    public boolean previousSegmentEquals(String other, int offset, int length) {
        Objects.requireNonNull(other, "other");
        if (offset < 0) {
            throw new IllegalArgumentException("offset must be >= 0");
        }
        if (length < 0) {
            throw new IllegalArgumentException("length must be >= 0");
        }
        if (offset + length > other.length()) {
            throw new IllegalArgumentException("offset+length exceeds the length of the supplied string");
        }
        String prev = previousSegment();
        if (prev == null) {
            return false;
        }
        String sub = other.substring(offset, offset + length);
        return prev.startsWith(sub);
    }

    /**
     * Returns the previous segment or {@code null} if there is none.
     */
    private String previousSegment() {
        int prevIdx = index - 1;
        return (prevIdx >= 0) ? segments.get(prevIdx) : null;
    }

    /**
     * Parses a dotted name into a list of segments, stripping surrounding double quotes
     * from quoted segments.
     *
     * @param name the raw name
     * @return immutable list of segment strings
     */
    private static List<String> parse(String name) {
        List<String> list = new ArrayList<>();
        StringBuilder sb = new StringBuilder();
        boolean inQuote = false;
        for (int i = 0; i < name.length(); i++) {
            char c = name.charAt(i);
            if (c == '"') {
                inQuote = !inQuote;
                continue;
            }
            if (c == '.' && !inQuote) {
                list.add(sb.toString());
                sb.setLength(0);
            } else {
                sb.append(c);
            }
        }
        list.add(sb.toString());
        return List.copyOf(list);
    }

    /**
     * Returns the total number of segments.
     */
    public int size() {
        return segments.size();
    }

    /**
     * Returns the current segment (or throws if the iterator is before the first).
     */
    public String current() {
        if (index < 0 || index >= segments.size()) {
            throw new NoSuchElementException("Iterator not positioned on a segment");
        }
        return segments.get(index);
    }

    @Test
    void previousSegmentEqualsWhenAtStartShouldReturnFalse() {
        NameIterator it = new NameIterator("foo.bar");
        assertFalse(it.previousSegmentEquals("foo"), "There is no previous segment at the start, so the method should return false");
    }

    @Test
    void previousSegmentEqualsAfterOneNextShouldMatchFirstSegment() {
        NameIterator it = new NameIterator("foo.bar");
        it.next();
        assertTrue(it.previousSegmentEquals("foo"), "After moving once, the previous segment should be \"foo\"");
    }

    @Test
    void previousSegmentEqualsWithOffsetAndLength() {
        NameIterator it = new NameIterator("alpha.beta.gamma");
        it.next();
        assertTrue(it.previousSegmentEquals("alphabet", 0, 3), "Only the first three characters of the supplied string should be compared");
    }

    @Test
    void previousSegmentEqualsWhenNotMatchingShouldReturnFalse() {
        NameIterator it = new NameIterator("foo.bar");
        it.next();
        assertFalse(it.previousSegmentEquals("bar"), "The previous segment is \"foo\", not \"bar\"");
    }

    @Test
    void previousSegmentEqualsWithQuotedSegment() {
        NameIterator it = new NameIterator("one.\"two.three\".four");
        // after "one"
        it.next();
        // after quoted segment
        it.next();
        assertTrue(it.previousSegmentEquals("two.three"), "The quoted segment should be returned without the surrounding quotes");
    }

    @Test
    void previousSegmentEqualsWithNullArgumentShouldThrowNPE() {
        NameIterator it = new NameIterator("foo.bar");
        it.next();
        assertThrows(NullPointerException.class, () -> it.previousSegmentEquals(null), "Passing a null argument should result in a NullPointerException");
    }

    @Test
    void previousSegmentEqualsWhenNoPreviousSegmentAndOffsetShouldReturnFalse() {
        NameIterator it = new NameIterator("single");
        assertFalse(it.previousSegmentEquals("single", 0, 6), "With no previous segment, the method must return false even when offsets are supplied");
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("basicFunctionalityProvider")
    void testPreviousSegmentEqualsBasic(String other, boolean expected, String description) {
        NameIterator it = new NameIterator("segment.other");
        it.next();
        assertEquals(expected, it.previousSegmentEquals(other), description);
    }

    @ParameterizedTest(name = "{4}")
    @MethodSource("offsetLengthSuccessProvider")
    void testPreviousSegmentEqualsOffsetLengthSuccess(String other, int offs, int len, boolean expected, String description) {
        NameIterator it = new NameIterator("first.segment2");
        it.next();
        assertEquals(expected, it.previousSegmentEquals(other, offs, len), description);
    }

    @ParameterizedTest(name = "{4}")
    @MethodSource("offsetLengthExceptionProvider")
    void testPreviousSegmentEqualsOffsetLengthExceptions(String other, int offs, int len, Class<? extends Throwable> expectedException, String description) {
        NameIterator it = new NameIterator("segment.rest");
        it.next();
        assertThrows(expectedException, () -> it.previousSegmentEquals(other, offs, len), description);
    }

    @Test
    void testPreviousSegmentEqualsNullArgumentThrowsNPE() {
        NameIterator it = new NameIterator("any.name");
        it.next();
        assertThrows(NullPointerException.class, () -> it.previousSegmentEquals(null), "Calling previousSegmentEquals(null) must throw NullPointerException");
    }
}