package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

public class PropertyNameTest {

    /* ----------------------------------------------------------------------
     * Helper to compute the expected hash code using the same algorithm as
     * PropertyName.hashCode().  This mirrors the implementation but is kept
     * in the test so we can verify the behaviour without relying on the
     * production code itself.
     * ---------------------------------------------------------------------- */
    private int computeExpectedHash(String name) {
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

    /* ----------------------------------------------------------------------
     * Tests for the instance equals(Object) method
     * ---------------------------------------------------------------------- */

    @Test
    public void testEqualsSameReference() {
        PropertyName pn = new PropertyName("foo.bar");
        assertTrue("Object should be equal to itself", pn.equals(pn));
    }

    @Test
    public void testEqualsNullAndDifferentClass() {
        PropertyName pn = new PropertyName("foo.bar");
        assertFalse("Should not be equal to null", pn.equals(null));
        assertFalse("Should not be equal to a different class", pn.equals("foo.bar"));
    }

    @Test
    public void testEqualsExactString() {
        PropertyName a = new PropertyName("my.prop");
        PropertyName b = new PropertyName("my.prop");
        assertTrue("Identical names should be equal", a.equals(b));
        assertTrue("Equality should be symmetric", b.equals(a));
    }

    @Test
    public void testEqualsWithWildcardSimple() {
        PropertyName pattern = new PropertyName("config.*");
        PropertyName concrete = new PropertyName("config.value");
        assertTrue("Wildcard should match suffix", pattern.equals(concrete));
        assertTrue("Equality should be symmetric with wildcard", concrete.equals(pattern));
    }

    @Test
    public void testEqualsWithWildcardAndQuote() {
        // The wildcard should skip a quoted segment that contains dots.
        PropertyName pattern = new PropertyName("service.*");
        PropertyName quoted = new PropertyName("service.\"my.inner.value\"");
        assertTrue("Wildcard should correctly handle quoted dot segments", pattern.equals(quoted));
        assertTrue("Symmetric equality with quoted segment", quoted.equals(pattern));
    }

    @Test
    public void testEqualsBracketWildcardNumericIndex() {
        PropertyName pattern = new PropertyName("servers[*]");
        PropertyName concrete = new PropertyName("servers[42]");
        assertTrue("Bracket wildcard should match numeric index", pattern.equals(concrete));
        assertTrue("Symmetric equality for bracket wildcard", concrete.equals(pattern));
    }

    @Test
    public void testEqualsBracketWildcardNonNumericFails() {
        PropertyName pattern = new PropertyName("servers[*]");
        PropertyName nonNumeric = new PropertyName("servers[abc]");
        assertFalse("Bracket wildcard must not match non‑numeric index", pattern.equals(nonNumeric));
        assertFalse("Symmetric check for non‑numeric index", nonNumeric.equals(pattern));
    }

    @Test
    public void testEqualsExactBracketIndex() {
        PropertyName exact = new PropertyName("list[0]");
        PropertyName same = new PropertyName("list[0]");
        PropertyName different = new PropertyName("list[1]");
        assertTrue("Exact bracket index should match", exact.equals(same));
        assertFalse("Different numeric index should not match", exact.equals(different));
    }

    /* ----------------------------------------------------------------------
     * Direct tests for the static equals(String, String) helper.
     * ---------------------------------------------------------------------- */

    @Test
    public void testStaticEqualsSameReference() {
        String s = "some.name";
        assertTrue(PropertyName.equals(s, s));
    }

    @Test
    public void testStaticEqualsSimpleMatch() {
        assertTrue(PropertyName.equals("a.b.c", "a.b.c"));
    }

    @Test
    public void testStaticEqualsWildcardSimpleMatch() {
        assertTrue(PropertyName.equals("config.*", "config.value"));
    }

    @Test
    public void testStaticEqualsWildcardWithQuoteMatch() {
        // Pattern contains '*', other contains a quoted part with a dot.
        assertTrue(PropertyName.equals("service.*", "service.\"inner.part\""));
    }

    @Test
    public void testStaticEqualsBracketWildcardMatch() {
        assertTrue(PropertyName.equals("array[*]", "array[123]"));
    }

    @Test
    public void testStaticEqualsBracketWildcardNonNumericFails() {
        assertFalse(PropertyName.equals("array[*]", "array[xyz]"));
    }

    @Test
    public void testStaticEqualsBracketExactMatch() {
        assertTrue(PropertyName.equals("map[0]", "map[0]"));
    }

    @Test
    public void testStaticEqualsBracketExactMismatch() {
        assertFalse(PropertyName.equals("map[0]", "map[1]"));
    }

    @Test
    public void testStaticEqualsComplexMixed() {
        // Mixed case: wildcard before a quoted segment and after.
        String pattern = "root.*.child.*";
        String candidate = "root.\"a.b\".child.value";
        assertTrue(PropertyName.equals(pattern, candidate));
    }

    /* ----------------------------------------------------------------------
     * Tests for hashCode()
     * ---------------------------------------------------------------------- */

    @Test
    public void testHashCodeSimple() {
        String name = "foo.bar[0]";
        PropertyName pn = new PropertyName(name);
        int expected = computeExpectedHash(name);
        assertEquals("Hash code should match manual calculation", expected, pn.hashCode());
    }

    @Test
    public void testHashCodeIgnoresNonSeparatorCharacters() {
        String name = "abc.def[123].ghi";
        PropertyName pn = new PropertyName(name);
        int expected = computeExpectedHash(name);
        assertEquals("Only '.', '[' and ']' should affect hash", expected, pn.hashCode());
    }

    @Test
    public void testHashCodeIgnoresQuotedDots() {
        // Dots inside quotes must be ignored.
        String name = "\"a.b.c\".d.e[0]";
        PropertyName pn = new PropertyName(name);
        int expected = computeExpectedHash(name);
        assertEquals("Quoted dots must not contribute to hash", expected, pn.hashCode());
    }

    @Test
    public void testHashCodeEmptyString() {
        PropertyName pn = new PropertyName("");
        assertEquals("Empty name should produce hash 0", 0, pn.hashCode());
    }

    @Test
    public void testHashCodeConsistencyAcrossInstances() {
        String name = "conf.*[0].sub";
        PropertyName p1 = new PropertyName(name);
        PropertyName p2 = new PropertyName(name);
        assertEquals("Hash codes of identical names must be equal", p1.hashCode(), p2.hashCode());
    }
}
