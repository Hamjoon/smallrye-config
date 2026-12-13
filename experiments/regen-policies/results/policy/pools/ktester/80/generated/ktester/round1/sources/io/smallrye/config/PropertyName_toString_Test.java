package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Constructor;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class PropertyName_toString_Test {

    /**
     * Supplies a stream of arguments: the raw input string to be used for
     * constructing a {@link PropertyName} and the expected result of
     * {@code toString()}. The {@code null} case is also included.
     */
    private static Stream<Arguments> toStringProvider() {
        return Stream.of(// Regular non‑empty string
        Arguments.of("host.name", "host.name"), // Empty string
        Arguments.of("", ""), // Null value – the underlying field is allowed to be null
        Arguments.of(null, null), // Leading/trailing whitespace must be preserved
        Arguments.of("   leading and trailing spaces   ", "   leading and trailing spaces   "), // Unicode characters and emoji
        Arguments.of("名前-属性_🚀", "名前-属性_🚀"), // Very long mixed string
        Arguments.of("aVeryLongPropertyNameThatExceedsTypicalLengthsAndContains1234567890NumbersAndSymbols!@#", "aVeryLongPropertyNameThatExceedsTypicalLengthsAndContains1234567890NumbersAndSymbols!@#"));
    }

    @Test
    void toStringReturnsExactNameProvidedViaConstructor() {
        PropertyName pn = new PropertyName("simple");
        assertEquals("simple", pn.toString());
        pn = new PropertyName("foo.bar");
        assertEquals("foo.bar", pn.toString());
        pn = new PropertyName("foo.*");
        assertEquals("foo.*", pn.toString());
        pn = new PropertyName("*");
        assertEquals("*", pn.toString());
        pn = new PropertyName("foo.*.bar");
        assertEquals("foo.*.bar", pn.toString());
        pn = new PropertyName("foo.\"bar\".bar");
        assertEquals("foo.\"bar\".bar", pn.toString());
        pn = new PropertyName("foo.bar[*]");
        assertEquals("foo.bar[*]", pn.toString());
        pn = new PropertyName("foo.bar[0]");
        assertEquals("foo.bar[0]", pn.toString());
        pn = new PropertyName("foo.*[*]");
        assertEquals("foo.*[*]", pn.toString());
        pn = new PropertyName("foo.baz[1]");
        assertEquals("foo.baz[1]", pn.toString());
        pn = new PropertyName("foo.*[*].bar[*]");
        assertEquals("foo.*[*].bar[*]", pn.toString());
        pn = new PropertyName("");
        assertEquals("", pn.toString());
    }

    @Test
    void toStringReturnsExactNameProvidedViaFactoryMethod() {
        PropertyName pn = PropertyName.name("simple");
        assertEquals("simple", pn.toString());
        pn = PropertyName.name("foo.bar");
        assertEquals("foo.bar", pn.toString());
        pn = PropertyName.name("foo.*");
        assertEquals("foo.*", pn.toString());
        pn = PropertyName.name("*");
        assertEquals("*", pn.toString());
        pn = PropertyName.name("foo.*.bar");
        assertEquals("foo.*.bar", pn.toString());
        pn = PropertyName.name("foo.\"bar\".bar");
        assertEquals("foo.\"bar\".bar", pn.toString());
        pn = PropertyName.name("foo.bar[*]");
        assertEquals("foo.bar[*]", pn.toString());
        pn = PropertyName.name("foo.bar[0]");
        assertEquals("foo.bar[0]", pn.toString());
        pn = PropertyName.name("foo.*[*]");
        assertEquals("foo.*[*]", pn.toString());
        pn = PropertyName.name("foo.baz[1]");
        assertEquals("foo.baz[1]", pn.toString());
        pn = PropertyName.name("foo.*[*].bar[*]");
        assertEquals("foo.*[*].bar[*]", pn.toString());
        pn = PropertyName.name("");
        assertEquals("", pn.toString());
    }

    @Test
    void toStringHandlesSpecialCharactersAndQuotes() {
        PropertyName pn = PropertyName.name("foo.\"bar-baz\".bar");
        assertEquals("foo.\"bar-baz\".bar", pn.toString());
        pn = PropertyName.name("foo.bar[0].bar[0]");
        assertEquals("foo.bar[0].bar[0]", pn.toString());
        pn = PropertyName.name("*.bar");
        assertEquals("*.bar", pn.toString());
        pn = PropertyName.name("\"foo\"");
        assertEquals("\"foo\"", pn.toString());
    }

    @Test
    void toStringConsistencyBetweenInstances() {
        PropertyName pn1 = PropertyName.name("foo.*.bar");
        PropertyName pn2 = PropertyName.name("foo.bar.bar");
        // Even though they are equal according to PropertyName.equals,
        // toString should reflect the original string each instance was created with.
        assertEquals("foo.*.bar", pn1.toString());
        assertEquals("foo.bar.bar", pn2.toString());
    }

    /**
     * Verifies that {@link PropertyName#toString()} returns exactly the string
     * that was supplied during construction (or {@code null} when a {@code null}
     * value is used). The test creates the instance via the public constructor
     * when possible; for the {@code null} case we fall back to reflection because
     * the constructor may reject {@code null} at compile time.
     */
    @ParameterizedTest(name = "[{index}] toString should return \"{1}\" for input \"{0}\"")
    @MethodSource("toStringProvider")
    void toStringHandlesVariousInputs(String input, String expected) throws Exception {
        PropertyName pn;
        if (input != null) {
            // Normal path – use the public constructor
            pn = new PropertyName(input);
        } else {
            // For a null input we need to bypass compile‑time null‑check.
            // The class has a single‑arg constructor taking a String; we invoke it via reflection.
            Constructor<PropertyName> ctor = PropertyName.class.getDeclaredConstructor(String.class);
            ctor.setAccessible(true);
            pn = ctor.newInstance((Object) null);
        }
        // Verify the toString result matches the expectation
        assertEquals(expected, pn.toString(), () -> "toString() did not return the expected value for input: " + String.valueOf(input));
        // Additionally, ensure that getName() mirrors the same value (if the method exists)
        // This guards against accidental divergence between the two accessors.
        try {
            String nameViaGetter = pn.getName();
            assertEquals(expected, nameViaGetter, () -> "getName() should return the same value as toString() for input: " + String.valueOf(input));
        } catch (NoSuchMethodError | UnsupportedOperationException ignored) {
            // If getName() is not available in the current version, the test still passes.
        }
    }
}