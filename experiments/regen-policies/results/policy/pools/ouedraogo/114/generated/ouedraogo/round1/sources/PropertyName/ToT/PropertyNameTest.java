package io.smallrye.config;

// ---------------------------------------------------------------------------
//  JUnit 4 test cases for io.smallrye.config.PropertyName
// ---------------------------------------------------------------------------

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class PropertyNameTest {

    // -----------------------------------------------------------------------
    //  Helper used by several tests to compute the expected hash code using the
    //  same algorithm that PropertyName.hashCode() implements.
    // -----------------------------------------------------------------------
    private static int expectedHash(String name) {
        int h = 0;
        boolean quotesOpen = false;
        for (int i = 0; i < name.length(); i++) {
            char c = name.charAt(i);
            if (quotesOpen) {
                if (c == '"') {
                    quotesOpen = false;
                }
                continue;
            } else if (c == '"') {
                quotesOpen = true;
                continue;
            } else if (c != '.' && c != '[' && c != ']') {
                continue;
            }
            h = 31 * h + c;
        }
        return h;
    }

    // -----------------------------------------------------------------------
    //  Basic accessor tests
    // -----------------------------------------------------------------------
    @Test
    public void testGetNameAndToString() {
        PropertyName pn = new PropertyName("my.prop");
        assertEquals("my.prop", pn.getName());
        assertEquals("my.prop", pn.toString());
    }

    @Test
    public void testFactoryMethod() {
        PropertyName pn = PropertyName.name("factory.created");
        assertNotNull(pn);
        assertEquals("factory.created", pn.getName());
    }

    // -----------------------------------------------------------------------
    //  equals(Object) – contract checks
    // -----------------------------------------------------------------------
    @Test
    public void testEqualsReflexive() {
        PropertyName pn = new PropertyName("a.b.c");
        assertTrue(pn.equals(pn));
    }

    @Test
    public void testEqualsSymmetricAndTransitive() {
        PropertyName p1 = new PropertyName("a.b.c");
        PropertyName p2 = new PropertyName("a.b.c");
        PropertyName p3 = new PropertyName("a.b.c");
        // symmetric
        assertTrue(p1.equals(p2));
        assertTrue(p2.equals(p1));
        // transitive
        assertTrue(p1.equals(p3));
        assertTrue(p2.equals(p3));
    }

    @Test
    public void testEqualsDifferentClassOrNull() {
        PropertyName pn = new PropertyName("x");
        assertFalse(pn.equals(null));
        assertFalse(pn.equals("x")); // different class
    }

    @Test
    public void testEqualsWildcardMatching() {
        // The static equals method implements the matching logic; the
        // instance equals delegates to it (both directions).  Verify several
        // patterns that should match.
        PropertyName pattern = new PropertyName("my.*");
        PropertyName concrete1 = new PropertyName("my.prop");
        PropertyName concrete2 = new PropertyName("my.prop.sub");

        // pattern matches concrete1 (suffix after '*')
        assertTrue(pattern.equals(concrete1));
        // concrete1 matches pattern (the reverse direction is also true)
        assertTrue(concrete1.equals(pattern));

        // pattern does NOT match a different root
        PropertyName other = new PropertyName("other.prop");
        assertFalse(pattern.equals(other));
        assertFalse(other.equals(pattern));
    }

    @Test
    public void testEqualsQuoteHandling() {
        PropertyName quoted = new PropertyName("\"my.prop\"");
        PropertyName plain = new PropertyName("my.prop");
        // According to the algorithm, characters inside quotes are ignored for
        // hash calculation but do affect matching.  The two names are NOT
        // equal because the literal strings differ.
        assertFalse(quoted.equals(plain));
        assertFalse(plain.equals(quoted));
    }

    @Test
    public void testEqualsArrayIndexAndWildcardIndex() {
        // Simple indexed property
        PropertyName indexed = new PropertyName("servers[0].host");
        PropertyName sameIndexed = new PropertyName("servers[0].host");
        PropertyName otherIndex = new PropertyName("servers[1].host");

        assertTrue(indexed.equals(sameIndexed));
        assertFalse(indexed.equals(otherIndex));

        // Wildcard index "[*]"
        PropertyName wildcard = new PropertyName("servers[*].host");
        assertTrue(wildcard.equals(indexed));
        assertTrue(wildcard.equals(otherIndex));
        // reverse direction
        assertTrue(indexed.equals(wildcard));
        assertTrue(otherIndex.equals(wildcard));
    }

    // -----------------------------------------------------------------------
    //  static equals(String,String) – exhaustive behavioural tests
    // -----------------------------------------------------------------------
    @Test
    public void testStaticEqualsSameReference() {
        String s = "same";
        assertTrue(PropertyName.equals(s, s)); // same reference shortcut
    }

    @Test
    public void testStaticEqualsStarSpecialCase() {
        // According to the code, "*" does NOT match empty string or "\"\""
        assertFalse(PropertyName.equals("*", ""));
        assertFalse(PropertyName.equals("*", "\"\""));
        // Normal matching still works
        assertTrue(PropertyName.equals("*", "anything"));
    }

    @Test
    public void testStaticEqualsWildcardDotMatching() {
        // Pattern ends with '*', should match any suffix after the last dot
        assertTrue(PropertyName.equals("my.*", "my.prop"));
        assertTrue(PropertyName.equals("my.*", "my.prop.sub"));
        assertFalse(PropertyName.equals("my.*", "other.prop"));
    }

    @Test
    public void testStaticEqualsWildcardQuoteSkipping() {
        // When '*' encounters a quote, it should skip the quoted segment.
        assertTrue(PropertyName.equals("config.*", "config.\"quoted.value\""));
        // The quoted part is treated as a unit.
        assertTrue(PropertyName.equals("config.*", "config.\"a.b.c\""));
        // If the quoted part does not close, normal matching applies.
        assertFalse(PropertyName.equals("config.*", "config.\"unclosed"));
    }

    @Test
    public void testStaticEqualsBracketedWildcardAndIndexes() {
        // Pattern with "[*]" should match any numeric index
        assertTrue(PropertyName.equals("servers[*].host", "servers[0].host"));
        assertTrue(PropertyName.equals("servers[*].host", "servers[123].host"));
        // Non‑numeric index does NOT match
        assertFalse(PropertyName.equals("servers[*].host", "servers[abc].host"));
        // Exact bracketed literal must match exactly
        assertTrue(PropertyName.equals("servers[0].host", "servers[0].host"));
        assertFalse(PropertyName.equals("servers[0].host", "servers[1].host"));
    }

    @Test
    public void testStaticEqualsComplexMixedPattern() {
        // Mixed pattern with dot, wildcard and indexed part
        String pattern = "db.*.servers[*].url";
        String candidate1 = "db.main.servers[0].url";
        String candidate2 = "db.backup.servers[42].url";
        String nonMatch   = "db.main.servers[abc].url";

        assertTrue(PropertyName.equals(pattern, candidate1));
        assertTrue(PropertyName.equals(pattern, candidate2));
        assertFalse(PropertyName.equals(pattern, nonMatch));
    }

    // -----------------------------------------------------------------------
    //  hashCode – verification against the expected algorithm
    // -----------------------------------------------------------------------
    @Test
    public void testHashCodeSimpleNames() {
        PropertyName pn1 = new PropertyName("simple");
        PropertyName pn2 = new PropertyName("simple");
        assertEquals(expectedHash("simple"), pn1.hashCode());
        assertEquals(pn1.hashCode(), pn2.hashCode());
    }

    @Test
    public void testHashCodeIgnoresNonStructuralChars() {
        // Characters other than '.', '[', ']' are ignored unless they appear
        // inside quotes.
        PropertyName pn = new PropertyName("a.b.c"); // only dots matter
        int expected = expectedHash("a.b.c");
        assertEquals(expected, pn.hashCode());

        PropertyName pnWithQuotes = new PropertyName("\"a.b.c\""); // quotes ignored
        assertEquals(expected, pnWithQuotes.hashCode());
    }

    @Test
    public void testHashCodeWithQuotesAndBrackets() {
        // The algorithm skips quoted text but counts structural chars.
        PropertyName pn = new PropertyName("servers[0].host");
        int expected = expectedHash("servers[0].host");
        assertEquals(expected, pn.hashCode());

        PropertyName pnWithQuotes = new PropertyName("\"servers\"[0].\"host\"");
        // Quotes are ignored, the structural characters are the same
        assertEquals(expected, pnWithQuotes.hashCode());
    }

    @Test
    public void testHashCodeConsistentWithEquals() {
        // Objects that are equal must have the same hash code.
        PropertyName pattern = new PropertyName("servers[*].host");
        PropertyName concrete = new PropertyName("servers[5].host");
        assertTrue(pattern.equals(concrete));
        assertEquals(pattern.hashCode(), concrete.hashCode());
    }

    // -----------------------------------------------------------------------
    //  Additional edge cases
    // -----------------------------------------------------------------------
    @Test
    public void testEmptyName() {
        PropertyName empty = new PropertyName("");
        assertEquals("", empty.getName());
        assertEquals("", empty.toString());
        // equals must work with another empty name
        assertTrue(empty.equals(new PropertyName("")));
        // hash code for empty string should be 0 (no structural chars)
        assertEquals(0, empty.hashCode());
    }

    @Test
    public void testNameWithOnlyStructuralChars() {
        PropertyName pn = new PropertyName(".[]");
        // All characters are structural, so they contribute to hash.
        int expected = expectedHash(".[]");
        assertEquals(expected, pn.hashCode());
        // Equality with same literal
        assertTrue(pn.equals(new PropertyName(".[]")));
    }
}
