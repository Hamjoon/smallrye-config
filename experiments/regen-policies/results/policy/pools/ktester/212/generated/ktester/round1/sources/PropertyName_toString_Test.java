package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import static io.smallrye.config.PropertyName.name;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class PropertyName_toString_Test {

    private static Stream<Arguments> standardValuesProvider() {
        return Stream.of(Arguments.of("database.url", "Verify that toString() returns the exact name value passed to the PropertyName factory method for a typical non‑empty string."), Arguments.of("", "Verify that toString() correctly returns an empty string when the PropertyName is created with an empty name."), Arguments.of("   leadingAndTrailingSpaces   ", "Verify that toString() preserves leading and trailing whitespace characters in the stored name."), Arguments.of("prop.name-with-dash_and_underscore.123", "Verify that toString() returns a name containing mixed alphanumeric characters, dashes, underscores and periods unchanged."));
    }

    private static Stream<Arguments> specialCharactersProvider() {
        return Stream.of(Arguments.of("\u0000\u0001\u0002", "Verify that toString returns a string containing control characters (null, start of heading, start of text) unchanged."), Arguments.of("こんにちは世界", "Verify that toString correctly returns a name composed of Unicode Japanese characters."), Arguments.of("line1\nline2\r\nline3", "Verify that toString preserves line‑feed, carriage‑return and mixed newline sequences within the stored name."), Arguments.of("emoji 🚀🔥💧", "Verify that toString returns a name containing emoji characters without alteration."));
    }

    @Test
    void toStringReturnsOriginalSimpleName() {
        PropertyName pn = name("foo");
        assertEquals("foo", pn.toString(), "toString() should return the original simple name");
    }

    @Test
    void toStringReturnsOriginalWildcardName() {
        PropertyName pn = name("foo.*");
        assertEquals("foo.*", pn.toString(), "toString() should preserve wildcard characters");
    }

    @Test
    void toStringReturnsOriginalQuotedSegment() {
        PropertyName pn = name("foo.\"bar.baz\"");
        assertEquals("foo.\"bar.baz\"", pn.toString(), "toString() should preserve quoted segments including embedded dots");
    }

    @Test
    void toStringReturnsOriginalArrayNotation() {
        PropertyName pn = name("foo.bar[0]");
        assertEquals("foo.bar[0]", pn.toString(), "toString() should preserve array‑style segment notation");
    }

    @Test
    void toStringHandlesComplexName() {
        String complex = "foo.*[\"*\"].\"bar.baz\"[3]";
        PropertyName pn = name(complex);
        assertEquals(complex, pn.toString(), "toString() should return the exact complex configuration name");
    }

    @Test
    void toStringConsistentWithGetName() {
        // getName() is part of the public API; ensure both accessors agree.
        PropertyName pn = name("some.name");
        assertEquals(pn.getName(), pn.toString(), "toString() and getName() should return the same value");
    }

    @Test
    void toStringDoesNotAlterInputString() {
        // Verify that the original string instance is not mutated (defensive copy behaviour).
        String original = new String("mutable");
        PropertyName pn = name(original);
        assertEquals("mutable", pn.toString());
        // Change the original reference – the PropertyName should remain unchanged.
        original = "changed";
        assertEquals("mutable", pn.toString(), "PropertyName should retain the value supplied at construction time");
    }

    @ParameterizedTest(name = "[{index}] {1}")
    @MethodSource("standardValuesProvider")
    void toStringStandardValues(String input, String description) {
        PropertyName pn = name(input);
        assertEquals(input, pn.toString(), description);
    }

    @Test
    void toStringReturnsNullWhenInternalNameIsNull() throws Exception {
        // Obtain the (likely) package‑private constructor that accepts a String.
        Constructor<PropertyName> ctor = PropertyName.class.getDeclaredConstructor(String.class);
        ctor.setAccessible(true);
        PropertyName pn = ctor.newInstance((String) null);
        // Verify that the internal field is indeed null (defensive check).
        Field nameField = PropertyName.class.getDeclaredField("name");
        nameField.setAccessible(true);
        assertNull(nameField.get(pn), "Internal field 'name' should be null");
        // The contract we are testing: toString() must return null, not throw NPE.
        assertNull(pn.toString(), "toString() should return null when the internal name is null");
    }

    @ParameterizedTest(name = "[{index}] {1}")
    @MethodSource("specialCharactersProvider")
    void toStringSpecialCharacters(String input, String description) {
        PropertyName pn = name(input);
        assertEquals(input, pn.toString(), description);
    }

    @Test
    void toStringHandlesVeryLargeInput() {
        // Build a 10 000‑character string consisting of repeating pattern "abc."
        StringBuilder sb = new StringBuilder(10_000);
        for (int i = 0; i < 2500; i++) {
            sb.append("abc.");
        }
        // length = 10 000
        String large = sb.toString();
        PropertyName pn = name(large);
        assertEquals(large.length(), pn.toString().length(), "Length of the result should match the length of the original large input");
        assertEquals(large, pn.toString(), "Content of toString() should be identical to the original large string");
    }

    @Test
    void toStringReturnsSameStringInstance() {
        String original = "referenceEqualityTest";
        PropertyName pn = name(original);
        // toString() should return the exact same object (not just an equal string)
        assertSame(original, pn.toString(), "toString() should return the same String instance that was supplied to PropertyName.name()");
    }
}