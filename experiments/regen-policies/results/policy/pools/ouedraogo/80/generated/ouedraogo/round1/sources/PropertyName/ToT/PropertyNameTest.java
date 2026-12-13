package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class PropertyNameTest {

    /* ----------------------------------------------------------------------
     * Basic getters / factory
     * ---------------------------------------------------------------------- */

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

    /* ----------------------------------------------------------------------
     * equals(Object) – basic contract
     * ---------------------------------------------------------------------- */

    @Test
    public void testEqualsReflexiveAndSymmetric() {
        PropertyName a = new PropertyName("a.b");
        PropertyName b = new PropertyName("a.b");
        assertTrue(a.equals(a));               // reflexive
        assertTrue(a.equals(b));               // symmetric
        assertTrue(b.equals(a));
    }

    @Test
    public void testEqualsNullAndDifferentClass() {
        PropertyName pn = new PropertyName("something");
        assertFalse(pn.equals(null));
        assertFalse(pn.equals("not a PropertyName"));
    }

    @Test
    public void testEqualsDifferentNames() {
        PropertyName p1 = new PropertyName("alpha");
        PropertyName p2 = new PropertyName("beta");
        assertFalse(p1.equals(p2));
    }

    @Test
    public void testEqualsWithWildcardAndQuotes() {
        // name = "*", other = "\"\""  -> should be false (special rule)
        PropertyName pnStar = new PropertyName("*");
        PropertyName pnEmptyQuotes = new PropertyName("\"\"");
        assertFalse(pnStar.equals(pnEmptyQuotes));

        // name = "*", other = "" -> also false
        PropertyName pnEmpty = new PropertyName("");
        assertFalse(pnStar.equals(pnEmpty));
    }

    /* ----------------------------------------------------------------------
     * static equals(String, String) – core matching logic
     * ---------------------------------------------------------------------- */

    @Test
    public void testStaticEqualsReferenceEquality() {
        String s = "same";
        // same reference should be true even if content equals
        assertTrue(PropertyName.equals(s, s));
    }

    @Test
    public void testStaticEqualsWildcardSimple() {
        // pattern with trailing wildcard
        assertTrue(PropertyName.equals("my.*", "my.prop"));
        assertTrue(PropertyName.equals("my.*", "my.prop.sub"));
        // wildcard should **not** match when the other string ends with ']'
        assertFalse(PropertyName.equals("array.*", "array]"));
    }

    @Test
    public void testStaticEqualsWildcardWithQuotes() {
        // quoted segment should be skipped correctly
        assertTrue(PropertyName.equals("my.*", "my.\"quoted.segment\""));
        // when the quoted part contains a dot, the wildcard must skip the whole quote
        assertTrue(PropertyName.equals("my.*", "my.\"inner.dot\".more"));
    }

    @Test
    public void testStaticEqualsBracketWildcardAndNumeric() {
        // pattern "[*]" should match any indexed numeric segment like "[123]"
        assertTrue(PropertyName.equals("[*]", "[123]"));
        // pattern "[*]" should also match a quoted numeric segment "[\"456\"]"
        assertTrue(PropertyName.equals("[*]", "[\"456\"]"));
        // pattern "[*]" must not match a non‑numeric indexed segment
        assertFalse(PropertyName.equals("[*]", "[abc]"));
    }

    @Test
    public void testStaticEqualsComplexMixedPattern() {
        // mixed pattern with dot, wildcard and indexed part
        String pattern = "servers[*].host";
        assertTrue(PropertyName.equals(pattern, "servers[0].host"));
        assertTrue(PropertyName.equals(pattern, "servers[123].host"));
        // mismatch in the indexed part
        assertFalse(PropertyName.equals(pattern, "servers[abc].host"));
        // mismatch after the wildcard
        assertFalse(PropertyName.equals(pattern, "servers[0].port"));
    }

    @Test
    public void testStaticEqualsEdgeCases() {
        // empty strings
        assertTrue(PropertyName.equals("", ""));
        // one empty, one non‑empty
        assertFalse(PropertyName.equals("", "nonempty"));
        assertFalse(PropertyName.equals("nonempty", ""));
        // pattern "*" vs single character
        assertTrue(PropertyName.equals("*", "x"));
        // pattern "*" vs longer string – should be false because matchPosition becomes -1 after first char
        assertFalse(PropertyName.equals("*", "xy"));
    }

    /* ----------------------------------------------------------------------
     * hashCode – consistency and delimiter handling
     * ---------------------------------------------------------------------- */

    @Test
    public void testHashCodeConsistentWithEquals() {
        PropertyName p1 = new PropertyName("a.b[0]");
        PropertyName p2 = new PropertyName("a.b[0]");
        assertEquals(p1, p2);
        assertEquals(p1.hashCode(), p2.hashCode());
    }

    @Test
    public void testHashCodeIgnoresNonDelimiterCharacters() {
        // Only '.', '[', ']' outside quotes influence the hash
        PropertyName withDelimiters = new PropertyName("a.b[0]");
        PropertyName withExtraChars = new PropertyName("xaybzb[0]c");
        assertEquals(withDelimiters.hashCode(), withExtraChars.hashCode());
    }

    @Test
    public void testHashCodeRespectsQuotes() {
        // Characters inside quotes are ignored for hash calculation
        PropertyName quoted = new PropertyName("a.\"b.c\"[0]");
        PropertyName withoutQuotes = new PropertyName("a..[0]"); // two dots, one will be ignored as delimiter
        // Both should produce the same hash because the dot inside quotes is not counted
        assertEquals(quoted.hashCode(), withoutQuotes.hashCode());
    }

    @Test
    public void testHashCodeDifferentWhenDelimitersDiffer() {
        PropertyName p1 = new PropertyName("a.b");
        PropertyName p2 = new PropertyName("a[b]");
        assertNotEquals(p1.hashCode(), p2.hashCode());
    }

    /* ----------------------------------------------------------------------
     * Additional sanity checks
     * ---------------------------------------------------------------------- */

    @Test
    public void testEqualsUsesStaticEqualsBothWays() {
        // The equals(Object) method calls static equals(name, other) and also the reverse.
        PropertyName p1 = new PropertyName("servers[*].host");
        PropertyName p2 = new PropertyName("servers[42].host");
        assertTrue(p1.equals(p2));
        assertTrue(p2.equals(p1));
    }

    @Test
    public void testEqualsWhenNamesDifferOnlyByQuotes() {
        PropertyName p1 = new PropertyName("a.\"b.c\".d");
        PropertyName p2 = new PropertyName("a.b.c.d");
        // Static equals should treat the quoted dot as a literal dot, so they are *not* equal
        assertFalse(p1.equals(p2));
    }
}
