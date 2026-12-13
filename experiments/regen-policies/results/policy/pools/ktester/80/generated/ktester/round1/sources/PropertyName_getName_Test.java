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
class PropertyName_getName_Test {

    /**
     * Supplies the exhaustive list of inputs described in the JSON test data.
     *
     * @return a stream of {@link Arguments} where each argument contains:
     *         <ul>
     *         <li>the raw name to pass to {@link PropertyName#name(String)}</li>
     *         <li>the expected result of {@code getName()}</li>
     *         <li>a human‑readable description for the assertion message</li>
     *         </ul>
     */
    static Stream<Arguments> nameProvider() {
        return Stream.of(// simple literal
        Arguments.of("example", "example", "basic literal"), // empty string
        Arguments.of("", "", "empty string"), // null handling – the factory does not guard against null
        Arguments.of(null, null, "null value"), // numeric string
        Arguments.of("12345", "12345", "numeric string"), // special characters
        Arguments.of("name-with-special_chars!@#", "name-with-special_chars!@#", "special characters"), // leading whitespace
        Arguments.of("   leadingSpace", "   leadingSpace", "leading whitespace"), // trailing whitespace
        Arguments.of("trailingSpace   ", "trailingSpace   ", "trailing whitespace"), // both leading and trailing whitespace
        Arguments.of("   both   ", "   both   ", "both leading and trailing whitespace"), // dotted name
        Arguments.of("name.with.dots", "name.with.dots", "dot separators"), // Unicode characters
        Arguments.of("unicode-π-λ-Ω", "unicode-π-λ-Ω", "Unicode Greek letters"), // newline character
        Arguments.of("line1\nline2", "line1\nline2", "embedded newline"), // tab character
        Arguments.of("col1\tcol2", "col1\tcol2", "embedded tab"), // emoji (surrogate pair)
        Arguments.of("emoji-😀-test", "emoji-😀-test", "emoji character"), // underscores and hyphens
        Arguments.of("a_b-c", "a_b-c", "underscores and hyphens"), // path‑like string
        Arguments.of("/path/to/property", "/path/to/property", "file‑system style path"), // percent‑encoded characters
        Arguments.of("%20encoded%20space", "%20encoded%20space", "percent‑encoded spaces"), // mixed alphanumeric
        Arguments.of("abc123XYZ", "abc123XYZ", "mixed alphanumeric"), // string consisting only of spaces
        Arguments.of("   ", "   ", "string of only spaces"), // string starting with a NUL character
        Arguments.of("\u0000nullChar", "\u0000nullChar", "leading null character"), // single‑character strings
        Arguments.of("L", "L", "single character L"), Arguments.of("x", "x", "single character x"), // very long string (>200 chars)
        Arguments.of("aVeryLongString.................................................................................................................................................................................................................................................", "aVeryLongString.................................................................................................................................................................................................................................................", "very long string"));
    }

    @Test
    void getNameReturnsExactStringProvidedToConstructor() {
        String[] samples = { "foo", "foo.bar", "foo.*", "*", "foo.*.bar", "foo.\"bar\".bar", "foo.\"bar-baz\".bar", "foo.bar[*]", "foo.bar[0]", "foo.*[*]", "foo.baz[1]", "foo.*[*].bar[*]", "", // test null handling – the class does not guard against it, so we expect the stored value to be null
        null };
        for (String sample : samples) {
            PropertyName pn = new PropertyName(sample);
            assertSame(sample, pn.getName(), () -> "PropertyName.getName() should return the exact reference passed to the constructor for value: " + sample);
        }
    }

    @Test
    void getNameWorksWithFactoryMethodName() {
        // The static factory method `name(String)` should behave the same as the constructor
        String[] values = { "alpha", "beta.gamma", "gamma.*", "*", "delta.*.epsilon", "delta.\"epsilon\".zeta", "delta.\"epsilon-eta\".zeta", "theta[0]", "theta[*]", "" };
        for (String v : values) {
            PropertyName fromFactory = PropertyName.name(v);
            PropertyName fromCtor = new PropertyName(v);
            assertEquals(v, fromFactory.getName(), () -> "Factory method should store the same name as provided: " + v);
            // Ensure both instances hold identical values
            assertEquals(fromCtor.getName(), fromFactory.getName(), () -> "Both constructor and factory should produce identical getName() results for: " + v);
        }
    }

    @Test
    void getNameDoesNotAlterContent() {
        // Verify that special characters, quotes and wildcards are preserved verbatim
        String complex = "foo.\"bar-baz\".qux[*].\"inner\"";
        PropertyName pn = PropertyName.name(complex);
        assertEquals(complex, pn.getName(), "The name should be returned exactly as it was supplied, including quotes and wildcards.");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("nameProvider")
    void getNameReturnsProvidedValue(String input, String expected, String description) {
        // Use the public factory method – it should behave exactly like the constructor.
        PropertyName pn = PropertyName.name(input);
        if (expected == null) {
            assertNull(pn.getName(), () -> "Expected getName() to return null for input: " + description);
        } else {
            assertEquals(expected, pn.getName(), () -> "getName() should return the exact value for case: " + description);
        }
    }

    @Test
    void getName_nullInstance_throwsNullPointerException() {
        PropertyName nullRef = null;
        assertThrows(NullPointerException.class, () -> {
            // This line will throw NPE because the reference is null.
            nullRef.getName();
        }, "Calling getName() on a null PropertyName reference must throw NullPointerException");
    }
}
