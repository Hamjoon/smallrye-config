package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class NameIterator_getName_Test {

    /**
     * Simple holder for {@code @MethodSource} arguments.
     */
    private static final class ArgumentsHolder {

        final String input;

        final String expected;

        final String description;

        ArgumentsHolder(String input, String expected, String description) {
            this.input = input;
            this.expected = expected;
            this.description = description;
        }
    }

    /**
     * Supplies a stream of simple test data: normal string, empty string,
     * Unicode emoji, embedded null character, whitespace control characters,
     * dot‑separated name and the literal string "null".
     */
    static Stream<ArgumentsHolder> basicCases() {
        return Stream.of(new ArgumentsHolder("SimpleName", "SimpleName", "Verify that getName() returns the exact string that was supplied to the NameIterator constructor for a typical non‑empty name."), new ArgumentsHolder("", "", "Verify that getName() correctly returns an empty string when the iterator is constructed with an empty name."), new ArgumentsHolder("😀", "😀", "Verify that getName() correctly returns a string containing a Unicode emoji (surrogate pair)."), new ArgumentsHolder("a\u0000b", "a\u0000b", "Verify that getName() returns a string that includes an embedded null character."), new ArgumentsHolder("\t\n\r", "\t\n\r", "Verify that getName() returns a string consisting solely of whitespace control characters (tab, newline, carriage return)."), new ArgumentsHolder("prefix.suffix", "prefix.suffix", "Verify that getName() returns a string containing a dot separator, ensuring no special handling interferes."), new ArgumentsHolder("null", "null", "Validate that a literal string \"null\" (not a null reference) is returned unchanged by getName()."));
    }

    /**
     * Supplies edge‑case data: maximum allowed length, very large string,
     * reference‑equality test, and a {@code null} internal name (set via reflection).
     */
    static Stream<ArgumentsHolder> edgeCases() {
        // name with exactly MAX_LENGTH characters
        String maxLen = "a".repeat(NameIterator.MAX_LENGTH);
        // distinct String instance for reference‑equality test
        String immutable = new String("Immutable");
        return Stream.of(new ArgumentsHolder(maxLen, maxLen, "Verify that getName() returns a string whose length equals the defined maximum (2048 characters)."), new ArgumentsHolder(immutable, immutable, "Confirm that getName() returns the exact String instance that was passed to the constructor (no defensive copy)."), new ArgumentsHolder(null, null, "When the internal field is null (set via reflection), getName() should return null."));
    }

    /**
     * Sets the private final {@code name} field of {@link NameIterator} via reflection.
     *
     * @param iterator the instance whose field is to be modified
     * @param value    the new value (may be {@code null})
     */
    private static void setPrivateNameField(NameIterator iterator, String value) throws Exception {
        Field nameField = NameIterator.class.getDeclaredField("name");
        nameField.setAccessible(true);
        // Directly set the field; removing the {@code final} modifier via the
        // non‑existent "modifiers" field is no longer required on modern JDKs.
        nameField.set(iterator, value);
    }

    @Test
    void getName_returnsOriginalName() {
        String original = "foo.bar.baz";
        NameIterator iterator = new NameIterator(original);
        assertEquals(original, iterator.getName(), "getName() should return the name supplied to the constructor");
    }

    @Test
    void getName_isUnchangedAfterNavigation() {
        String original = "one.two.three";
        NameIterator iterator = new NameIterator(original);
        // move to "two"
        iterator.next();
        // move to "three"
        iterator.next();
        // back to "two"
        iterator.previous();
        assertEquals(original, iterator.getName(), "Navigation methods must not alter the underlying name");
    }

    @Test
    void getName_withEmptyString() {
        String original = "";
        NameIterator iterator = new NameIterator(original);
        assertEquals(original, iterator.getName(), "Empty string name should be returned unchanged");
    }

    @Test
    void getName_withStartAtEndConstructor() {
        String original = "a.b.c";
        // startAtEnd = true positions the iterator at the end of the string
        NameIterator iterator = new NameIterator(original, true);
        assertEquals(original, iterator.getName(), "Constructor with startAtEnd flag must preserve the original name");
    }

    @Test
    void getName_withCustomPositionConstructor() {
        String original = "x.y.z";
        // Position set to the delimiter after the first segment (index of '.')
        int pos = original.indexOf('.');
        NameIterator iterator = new NameIterator(original, pos);
        assertEquals(original, iterator.getName(), "Constructor with explicit position must preserve the original name");
    }

    @Test
    void getName_throwsWhenNameIsNull() {
        // The constructor validates the parameter, so we expect an exception before getName can be called
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> {
            new NameIterator(null);
        });
        assertTrue(thrown.getMessage().contains("name"), "Constructor should reject null name with an informative message");
    }

    @Test
    void getName_throwsWhenNameTooLong() {
        // Build a name longer than the allowed MAX_LENGTH (2048)
        StringBuilder sb = new StringBuilder(NameIterator.MAX_LENGTH + 1);
        for (int i = 0; i <= NameIterator.MAX_LENGTH; i++) {
            sb.append('a');
        }
        String tooLong = sb.toString();
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> {
            new NameIterator(tooLong);
        });
        assertTrue(thrown.getMessage().contains("too long"), "Constructor should reject names longer than MAX_LENGTH");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("basicCases")
    void getName_basicScenarios(ArgumentsHolder holder) {
        NameIterator iterator = new NameIterator(holder.input);
        assertEquals(holder.expected, iterator.getName(), holder.description);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("edgeCases")
    void getName_edgeScenarios(ArgumentsHolder holder) throws Exception {
        // Normal construction for non‑null inputs
        NameIterator iterator;
        if (holder.input != null) {
            iterator = new NameIterator(holder.input);
        } else {
            // For the null‑field case we need to bypass the constructor validation.
            // Construct with a harmless non‑null value and then replace the field via reflection.
            iterator = new NameIterator("placeholder");
            setPrivateNameField(iterator, null);
        }
        // For the reference‑equality case we must ensure the same object is returned.
        if (holder.input != null && holder.input == holder.expected && holder.input instanceof String) {
            assertSame(holder.input, iterator.getName(), holder.description);
        } else {
            assertEquals(holder.expected, iterator.getName(), holder.description);
        }
    }
}
