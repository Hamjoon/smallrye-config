package io.smallrye.config;

import static io.smallrye.config.PropertyName.name;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class PropertyName_name_Test {

    private static Stream<Arguments> successfulNameFactoryProvider() {
        // 1. typical dot‑separated name
        // 2. empty string
        // 3. numeric‑only string
        // 4. leading whitespace
        // 5. special characters
        // 6. very long string (1000 'a's)
        String longString = "a".repeat(1000);
        return Stream.of(Arguments.of("my.property", "my.property"), Arguments.of("", ""), Arguments.of("12345", "12345"), Arguments.of("  leadingSpace", "  leadingSpace"), Arguments.of("!@#$%^&*()_+", "!@#$%^&*()_+"), Arguments.of(longString, longString));
    }

    private static Stream<Arguments> nullNameFactoryProvider() {
        // Only one case – null argument
        return Stream.of(Arguments.of("Passing null to the factory should throw NullPointerException"));
    }

    @Test
    void nameCreatesNonNullInstance() {
        PropertyName pn = name("foo.bar");
        assertNotNull(pn, "PropertyName.name should never return null");
    }

    @Test
    void namePreservesOriginalString() {
        String original = "my.config[0]";
        PropertyName pn = name(original);
        assertEquals(original, pn.getName(), "The PropertyName should expose the exact string passed to the factory");
    }

    @Test
    void nameEqualityWithSameLiteral() {
        PropertyName a = name("foo.bar");
        PropertyName b = name("foo.bar");
        assertEquals(a, b, "Two PropertyName objects built from the same literal must be equal");
        assertEquals(a.hashCode(), b.hashCode(), "Equal PropertyName objects must have identical hash codes");
    }

    @Test
    void nameEqualityWithWildcard() {
        PropertyName wildcard = name("foo.*");
        PropertyName concrete = name("foo.bar");
        assertEquals(wildcard, concrete, "Wildcard segment should match any concrete segment in the same position");
        assertEquals(wildcard.hashCode(), concrete.hashCode(), "Matching PropertyName objects must share the same hash code");
    }

    @Test
    void nameEqualityWithStarOnly() {
        PropertyName star = name("*");
        PropertyName any = name("anything");
        assertEquals(star, any, "A solitary star should match any configuration name");
        assertEquals(any, star, "Equality must be symmetric");
    }

    @Test
    void nameInequalityWhenSegmentsDiffer() {
        PropertyName a = name("foo.bar.baz");
        PropertyName b = name("foo.*.qux");
        assertNotEquals(a, b, "Different concrete segments should not be considered equal");
    }

    @Test
    void nameHandlesQuotedSegments() {
        PropertyName quoted = name("foo.\"bar.baz\"");
        PropertyName wildcard = name("foo.*");
        assertEquals(quoted, wildcard, "A quoted segment that contains a dot should be treated as a single segment and match a wildcard");
    }

    @Test
    void nameHandlesArrayWildcards() {
        PropertyName arrayWildcard = name("foo.bar[*]");
        PropertyName concreteIndex = name("foo.bar[3]");
        assertEquals(arrayWildcard, concreteIndex, "Array wildcard should match any numeric index inside the brackets");
    }

    @Test
    void nameRejectsNullArgument() {
        assertThrows(NullPointerException.class, () -> name(null), "Passing null to PropertyName.name should throw NullPointerException");
    }

    @Test
    void nameHashCodeConsistencyAcrossEqualObjects() {
        PropertyName p1 = name("foo.*[*].bar");
        PropertyName p2 = name("foo.baz[0].bar[0]");
        assertEquals(p1, p2, "Objects representing the same logical name must be equal");
        assertEquals(p1.hashCode(), p2.hashCode(), "Equal objects must produce the same hash code");
    }

    @Test
    void nameToStringReflectsOriginalName() {
        String original = "foo.*[5].\"quoted\"";
        PropertyName pn = name(original);
        assertEquals(original, pn.toString(), "toString() should return the original configuration name");
    }

    /**
     * Successful factory invocations – verifies that the returned
     * {@link PropertyName} instance stores the exact string supplied to
     * {@code name()}.
     */
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("successfulNameFactoryProvider")
    void nameFactoryCreatesCorrectInstance(String input, String expected) {
        PropertyName pn = name(input);
        assertNotNull(pn, "Factory must never return null for non‑null input");
        assertEquals(expected, pn.getName(), () -> "PropertyName.getName() should return the original string: " + expected);
    }

    /**
     * Null argument handling – the factory must throw {@link NullPointerException}.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("nullNameFactoryProvider")
    void nameFactoryRejectsNull(String description) {
        assertThrows(NullPointerException.class, () -> name(null), () -> "Factory should throw NPE when called with null: " + description);
    }
}