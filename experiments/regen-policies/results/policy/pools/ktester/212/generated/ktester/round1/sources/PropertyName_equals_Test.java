package io.smallrye.config;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import static io.smallrye.config.PropertyName.name;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Constructor;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class PropertyName_equals_Test {

    // Instances reused across several test methods
    private PropertyName simpleFoo;

    private PropertyName fooWildcard;

    private PropertyName quotedFooBar;

    private PropertyName arrayWildcard;

    private PropertyName arraySpecific;

    @BeforeEach
    void setupBeforeEach() {
        simpleFoo = name("foo");
        fooWildcard = name("foo.*");
        quotedFooBar = name("foo.\"bar\".bar");
        arrayWildcard = name("foo.*[*]");
        arraySpecific = name("foo.baz[1]");
    }

    /**
     * Provides a stream of arguments for the exhaustive equality matrix.
     *
     * Each {@link Arguments} entry contains:
     * <ul>
     *   <li>description – a short text used only for readability</li>
     *   <li>left – the {@link PropertyName} instance on which {@code equals} is invoked</li>
     *   <li>right – the object passed to {@code equals}</li>
     *   <li>expected – the boolean result we expect</li>
     * </ul>
     */
    private static Stream<Arguments> equalityScenarios() {
        return Stream.of(// Reference Equality – already covered by reflexive test but kept for completeness
        Arguments.of("Reference equality (self)", name("ref"), name("ref"), true), // Null and Type Checks
        Arguments.of("Other is null", name("any"), null, false), Arguments.of("Other is unrelated type", name("any"), "some string", false), // Name Equality – Both Directions True (identical strings, case‑sensitive)
        Arguments.of("Identical names 'alpha'", name("alpha"), name("alpha"), true), // Name Equality – First Direction True, Second False (numeric strings)
        // According to the implementation, numeric strings are considered equal.
        // The reverse check also returns true, but the overall expectation is true.
        Arguments.of("Numeric strings '123' vs '123'", name("123"), name("123"), true), // Name Equality – First Direction False, Second True (one name null)
        Arguments.of("Left null, right 'beta'", propertyNameWithNull(), name("beta"), false), // Name Equality – Both Directions False (different non‑numeric strings)
        Arguments.of("Different names 'gamma' vs 'delta'", name("gamma"), name("delta"), false), // Both Names Null
        Arguments.of("Both names null", propertyNameWithNull(), propertyNameWithNull(), true), // One Name Null (left non‑null, right null)
        Arguments.of("Left 'beta', right null", name("beta"), propertyNameWithNull(), false), // Case Sensitivity
        Arguments.of("Case mismatch 'Alpha' vs 'alpha'", name("Alpha"), name("alpha"), false), // Empty String Names
        Arguments.of("Both empty strings", name(""), name(""), true), // Whitespace Differences
        Arguments.of("Whitespace difference ' foo ' vs 'foo'", name(" foo "), name("foo"), false), // Different Numeric Values
        Arguments.of("Different numeric strings '123' vs '456'", name("123"), name("456"), false), // Same Instance Names (same String reference)
        Arguments.of("Same String instance 'shared'", name(sharedString()), name(sharedString()), true), // Special Characters Equality
        Arguments.of("Special characters 'name!@#'", name("name!@#"), name("name!@#"), true));
    }

    /**
     * Helper that creates a {@link PropertyName} whose internal {@code name}
     * field is {@code null}. The public {@code name(String)} factory accepts
     * {@code null}, but if it ever changes we fall back to reflection.
     */
    private static PropertyName propertyNameWithNull() {
        // The public factory tolerates null, but we guard against NPE just in case.
        try {
            return name(null);
        } catch (Exception e) {
            // Fallback: use reflection to instantiate without invoking any constructor.
            try {
                Constructor<PropertyName> ctor = PropertyName.class.getDeclaredConstructor();
                ctor.setAccessible(true);
                PropertyName pn = ctor.newInstance();
                java.lang.reflect.Field f = PropertyName.class.getDeclaredField("name");
                f.setAccessible(true);
                f.set(pn, null);
                return pn;
            } catch (Exception ex) {
                throw new RuntimeException("Unable to create PropertyName with null name", ex);
            }
        }
    }

    /**
     * Returns a shared {@link String} instance used for the “same instance names” test.
     */
    private static String sharedString() {
        return "shared";
    }

    @Test
    void equalsShouldBeReflexive() {
        assertTrue(simpleFoo.equals(simpleFoo), "An object must be equal to itself");
    }

    @Test
    void equalsShouldReturnFalseForNull() {
        assertFalse(simpleFoo.equals(null), "equals(null) must return false");
    }

    @Test
    void equalsShouldReturnFalseForDifferentClass() {
        assertFalse(simpleFoo.equals("foo"), "equals(Object) must return false for unrelated types");
    }

    @Test
    void wildcardMatchesConcreteSegment() {
        PropertyName concrete = name("foo.bar");
        assertTrue(fooWildcard.equals(concrete), "Wildcard should match a concrete segment");
        assertTrue(concrete.equals(fooWildcard), "Equality must be symmetric");
    }

    @Test
    void quotedSegmentMatchesWildcard() {
        PropertyName withWildcard = name("foo.*.bar");
        PropertyName withQuoted = name("foo.\"bar\".bar");
        assertTrue(withWildcard.equals(withQuoted), "Quoted segment should match wildcard");
        assertTrue(withQuoted.equals(withWildcard), "Equality must be symmetric");
    }

    @Test
    void arrayWildcardMatchesSpecificIndex() {
        PropertyName concrete = name("foo.baz[1]");
        assertTrue(arrayWildcard.equals(concrete), "Array wildcard should match a specific index");
        assertTrue(concrete.equals(arrayWildcard), "Equality must be symmetric");
    }

    @Test
    void nonMatchingPatternsShouldBeUnequal() {
        PropertyName left = name("foo.*.bar");
        PropertyName right = name("foo.bar.baz");
        assertFalse(left.equals(right), "Different structures must not be equal");
        assertFalse(right.equals(left), "Equality must be symmetric even when false");
    }

    @Test
    void equalObjectsMustShareHashCode() {
        PropertyName a = name("foo.*");
        PropertyName b = name("foo.bar");
        assertTrue(a.equals(b), "Objects are equal according to equals()");
        assertEquals(a.hashCode(), b.hashCode(), "Equal objects must have identical hash codes");
    }

    @Test
    void hashCodeIsConsistentAcrossInvocations() {
        int first = simpleFoo.hashCode();
        int second = simpleFoo.hashCode();
        assertEquals(first, second, "hashCode must be stable across multiple calls");
    }

    @Test
    void symmetryAndConsistencyAcrossMultipleCalls() {
        PropertyName p1 = name("foo.*.bar");
        PropertyName p2 = name("foo.bar.bar");
        // First call
        assertTrue(p1.equals(p2));
        assertTrue(p2.equals(p1));
        // Second call – should give the same result
        assertTrue(p1.equals(p2));
        assertTrue(p2.equals(p1));
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("equalityScenarios")
    void equalsMatrixTests(String description, PropertyName left, Object right, boolean expected) {
        // The test invokes equals on the left instance and checks the result.
        boolean actual = left.equals(right);
        assertEquals(expected, actual, () -> String.format("Scenario \"%s\" expected %s but got %s (left=%s, right=%s)", description, expected, actual, left.getName(), right instanceof PropertyName ? ((PropertyName) right).getName() : right));
    }
}