package io.smallrye.config;

import io.smallrye.config.PropertyName;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class PropertyNameTest {

    /* -----------------------------------------------------------------------
     * Basic accessor tests
     * ----------------------------------------------------------------------- */

    @Test
    public void testGetNameReturnsConstructorValue() {
        PropertyName pn = new PropertyName("my.prop");
        assertEquals("my.prop", pn.getName());
    }

    @Test
    public void testToStringReturnsName() {
        PropertyName pn = new PropertyName("some.name");
        assertEquals("some.name", pn.toString());
    }

    @Test
    public void testFactoryMethodCreatesEquivalentInstance() {
        PropertyName pn = PropertyName.name("factory.created");
        assertNotNull(pn);
        assertEquals("factory.created", pn.getName());
    }

    /* -----------------------------------------------------------------------
     * Equality tests – instance equals(Object)
     * ----------------------------------------------------------------------- */

    @Test
    public void testEqualsSameInstance() {
        PropertyName pn = new PropertyName("same");
        assertTrue(pn.equals(pn));
    }

    @Test
    public void testEqualsNullAndDifferentClass() {
        PropertyName pn = new PropertyName("value");
        assertFalse(pn.equals(null));
        assertFalse(pn.equals("a string"));
    }

    @Test
    public void testEqualsExactSameName() {
        PropertyName a = new PropertyName("exact.match");
        PropertyName b = new PropertyName("exact.match");
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));
    }

    @Test
    public void testEqualsWildcardSpecialCase() {
        // According to the implementation, "*" does NOT match empty string or "\"\""
        PropertyName wildcard = new PropertyName("*");
        PropertyName empty = new PropertyName("");
        PropertyName quotedEmpty = new PropertyName("\"\"");

        assertFalse(wildcard.equals(empty));
        assertFalse(wildcard.equals(quotedEmpty));

        // Any non‑empty value should match
        PropertyName nonEmpty = new PropertyName("something");
        assertTrue(wildcard.equals(nonEmpty));
        assertTrue(nonEmpty.equals(wildcard));
    }

    @Test
    public void testEqualsSymmetryAndTransitivityWithWildcard() {
        PropertyName pattern = new PropertyName("config.*");
        PropertyName target = new PropertyName("config.value");
        assertTrue(pattern.equals(target));
        assertTrue(target.equals(pattern));

        PropertyName anotherTarget = new PropertyName("config.another");
        assertTrue(pattern.equals(anotherTarget));
        assertTrue(anotherTarget.equals(pattern));
    }

    @Test
    public void testEqualsWithQuotesAndWildcard() {
        // The pattern contains a wildcard that should skip the quoted segment in the other string
        PropertyName pattern = new PropertyName("service.*.endpoint");
        PropertyName quoted = new PropertyName("service.\"my.special.endpoint\".endpoint");

        assertTrue(pattern.equals(quoted));
        assertTrue(quoted.equals(pattern));
    }

    @Test
    public void testEqualsBracketWildcardWithNumericIndex() {
        // Pattern uses [*] which matches any numeric index
        PropertyName pattern = new PropertyName("list.[*]");
        PropertyName numeric = new PropertyName("list.[12345]");

        assertTrue(pattern.equals(numeric));
        assertTrue(numeric.equals(pattern));
    }

    @Test
    public void testEqualsBracketWildcardWithNonNumericIndex() {
        PropertyName pattern = new PropertyName("list.[*]");
        PropertyName nonNumeric = new PropertyName("list.[abc]");

        assertFalse(pattern.equals(nonNumeric));
        assertFalse(nonNumeric.equals(pattern));
    }

    @Test
    public void testEqualsComplexPattern() {
        // Combination of dots, brackets and quoted parts
        PropertyName pattern = new PropertyName("root.*.items.[*].\"*\"");
        PropertyName target = new PropertyName("root.section.items.[42].\"any.value\"");

        assertTrue(pattern.equals(target));
        assertTrue(target.equals(pattern));
    }

    @Test
    public void testEqualsUsesStaticHelperWhenNamesAreSameReference() {
        // The static equals method returns true when the two references are identical
        String name = "same.ref";
        assertTrue(PropertyName.equals(name, name));
    }

    /* -----------------------------------------------------------------------
     * hashCode tests – ensure only structural characters are considered
     * ----------------------------------------------------------------------- */

    @Test
    public void testHashCodeConsidersOnlyStructuralCharacters() {
        // Name contains letters, quotes and structural characters (., [, ])
        PropertyName pn = new PropertyName("a.\"b\".c[1]");
        // Expected structural sequence: . . [ ]
        int expected = 0;
        // first '.'
        expected = 31 * expected + '.';
        // second '.'
        expected = 31 * expected + '.';
        // '['
        expected = 31 * expected + '[';
        // ']'
        expected = 31 * expected + ']';
        assertEquals(expected, pn.hashCode());
    }

    @Test
    public void testHashCodeIsDeterministicAndConsistent() {
        PropertyName p1 = new PropertyName("some.prop[10].\"quoted\"");
        PropertyName p2 = new PropertyName("some.prop[10].\"quoted\"");
        assertEquals(p1.hashCode(), p2.hashCode());
        assertEquals(p1, p2);
    }

    @Test
    public void testHashCodeIgnoresCharactersInsideQuotes() {
        PropertyName withQuotes = new PropertyName("pre.\"ignore.this\".post");
        // Structural characters: '.' before quote, '.' after quote
        int expected = 0;
        expected = 31 * expected + '.'; // first dot
        expected = 31 * expected + '.'; // second dot
        assertEquals(expected, withQuotes.hashCode());
    }

    @Test
    public void testHashCodeIgnoresNonStructuralCharacters() {
        PropertyName pn = new PropertyName("alphaBetaGamma");
        // No structural characters → hash should stay 0
        assertEquals(0, pn.hashCode());
    }

    /* -----------------------------------------------------------------------
     * Direct tests of the static equals helper for edge‑case paths
     * ----------------------------------------------------------------------- */

    @Test
    public void testStaticEqualsSimpleMatch() {
        assertTrue(PropertyName.equals("simple", "simple"));
    }

    @Test
    public void testStaticEqualsDifferentLengths() {
        assertFalse(PropertyName.equals("short", "longer"));
    }

    @Test
    public void testStaticEqualsWildcardSkipsQuotedSection() {
        // Pattern ends with '*', other contains a quoted segment that should be skipped
        assertTrue(PropertyName.equals("prefix.*", "prefix.\"any.value\""));
    }

    @Test
    public void testStaticEqualsWildcardSkipsUntilPreviousDot() {
        // The wildcard should consume everything up to the previous dot
        assertTrue(PropertyName.equals("a.*.c", "a.b.d.c"));
    }

    @Test
    public void testStaticEqualsBracketWildcardNumeric() {
        assertTrue(PropertyName.equals("arr.[*]", "arr.[987]"));
    }

    @Test
    public void testStaticEqualsBracketWildcardNonNumericFails() {
        assertFalse(PropertyName.equals("arr.[*]", "arr.[xyz]"));
    }

    @Test
    public void testStaticEqualsBracketWildcardExactMatch() {
        // When the pattern does not contain '*', a literal match is required
        assertTrue(PropertyName.equals("arr.[2]", "arr.[2]"));
        assertFalse(PropertyName.equals("arr.[2]", "arr.[3]"));
    }
}
