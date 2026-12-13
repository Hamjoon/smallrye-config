package io.smallrye.config;

import io.smallrye.config.PropertyName;
import org.junit.Test;

import static org.junit.Assert.*;

public class PropertyNameTest {

    /* ---------- Constructor & basic getters ---------- */

    @Test
    public void testConstructorAndGetName() {
        PropertyName pn = new PropertyName("foo.bar");
        assertEquals("foo.bar", pn.getName());
    }

    @Test
    public void testFactoryMethod() {
        PropertyName pn = PropertyName.name("my.name");
        assertNotNull(pn);
        assertEquals("my.name", pn.getName());
    }

    /* ---------- toString ---------- */

    @Test
    public void testToStringReturnsOriginalName() {
        String original = "a.b.c";
        PropertyName pn = new PropertyName(original);
        assertEquals(original, pn.toString());
    }

    /* ---------- equals(Object) ---------- */

    @Test
    public void testEqualsSameInstance() {
        PropertyName pn = new PropertyName("foo");
        assertTrue(pn.equals(pn));
    }

    @Test
    public void testEqualsDifferentClass() {
        PropertyName pn = new PropertyName("foo");
        assertFalse(pn.equals("foo"));
    }

    @Test
    public void testEqualsExactMatch() {
        PropertyName a = new PropertyName("foo.bar");
        PropertyName b = new PropertyName("foo.bar");
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));
    }

    @Test
    public void testEqualsWildcardMatch() {
        PropertyName pattern = new PropertyName("foo.*");
        PropertyName concrete = new PropertyName("foo.bar");
        assertTrue(pattern.equals(concrete));
        // symmetry is guaranteed by the implementation
        assertTrue(concrete.equals(pattern));
    }

    @Test
    public void testEqualsQuotedSegmentMatch() {
        PropertyName quoted = new PropertyName("foo.\"bar.baz\"");
        PropertyName wildcard = new PropertyName("foo.*");
        assertTrue(quoted.equals(wildcard));
        assertTrue(wildcard.equals(quoted));
    }

    @Test
    public void testEqualsArrayWildcardMatch() {
        PropertyName pattern = new PropertyName("foo.bar[*]");
        PropertyName concrete = new PropertyName("foo.bar[0]");
        assertTrue(pattern.equals(concrete));
        assertTrue(concrete.equals(pattern));
    }

    @Test
    public void testEqualsArraySpecificMismatch() {
        PropertyName a = new PropertyName("foo.bar[0]");
        PropertyName b = new PropertyName("foo.bar[1]");
        assertFalse(a.equals(b));
        assertFalse(b.equals(a));
    }

    @Test
    public void testEqualsStarWithEmptyOtherIsFalse() {
        assertFalse(PropertyName.equals("*", ""));
        assertFalse(PropertyName.equals("*", "\"\""));
    }

    /* ---------- static equals(String, String) ---------- */

    @Test
    public void testStaticEqualsExact() {
        assertTrue(PropertyName.equals("alpha.beta", "alpha.beta"));
    }

    @Test
    public void testStaticEqualsWildcard() {
        assertTrue(PropertyName.equals("alpha.*", "alpha.gamma"));
        assertTrue(PropertyName.equals("alpha.gamma", "alpha.*"));
    }

    @Test
    public void testStaticEqualsQuotedWildcardInteraction() {
        // quoted part contains a dot, which must be treated literally
        assertTrue(PropertyName.equals("alpha.*", "alpha.\"beta.gamma\""));
        assertTrue(PropertyName.equals("alpha.\"beta.gamma\"", "alpha.*"));
    }

    @Test
    public void testStaticEqualsArrayWildcard() {
        assertTrue(PropertyName.equals("list[*].item", "list[3].item"));
        assertTrue(PropertyName.equals("list[3].item", "list[*].item"));
    }

    @Test
    public void testStaticEqualsArraySpecific() {
        assertTrue(PropertyName.equals("list[5].item", "list[5].item"));
        assertFalse(PropertyName.equals("list[5].item", "list[6].item"));
    }

    @Test
    public void testStaticEqualsStarEmptyOtherIsFalse() {
        assertFalse(PropertyName.equals("*", ""));
        assertFalse(PropertyName.equals("*", "\"\""));
    }

    /* ---------- static equals with offsets ---------- */

    @Test
    public void testEqualsWithOffsetsSimple() {
        // Compare only the prefix "foo"
        assertTrue(PropertyName.equals("foo.bar.baz", 0, 3, "foo.qux", 0, 3));
    }

    @Test
    public void testEqualsWithOffsetsWildcardInRegion() {
        String name = "prefix.foo.*.suffix";
        // region covering "foo.*"
        int offset = "prefix.".length();
        int len = "foo.*".length();
        String other = "prefix.foo.bar.suffix";
        int ooffset = "prefix.".length();
        int olen = "foo.bar".length(); // same length as region
        assertTrue(PropertyName.equals(name, offset, len, other, ooffset, olen));
    }

    @Test
    public void testEqualsWithOffsetsMismatch() {
        // regions are different
        assertFalse(PropertyName.equals("abcde", 0, 2, "abxyz", 0, 2));
    }

    /* ---------- hashCode consistency ---------- */

    @Test
    public void testHashCodeStructureBased() {
        // The hash depends only on the structural characters '.' '[' ']'
        PropertyName a = new PropertyName("foo.bar[0]");
        PropertyName b = new PropertyName("any.other[7]");
        // Both have exactly one '.' and a pair of '[' ']'
        assertEquals(a.hashCode(), b.hashCode());

        // Compute expected hash manually: '.' (46), '[' (91), ']' (93)
        int expected = 0;
        expected = 31 * expected + '.';
        expected = 31 * expected + '[';
        expected = 31 * expected + ']';
        assertEquals(expected, a.hashCode());
    }

    @Test
    public void testHashCodeIgnoresCharactersInsideQuotes() {
        // Inside quotes, '.' '[' ']' are ignored
        PropertyName quoted = new PropertyName("foo.\"a.b[1]\".c");
        PropertyName plain = new PropertyName("foo.c");
        // Both have exactly one '.' (between foo and c) and no brackets
        int expected = 0;
        expected = 31 * expected + '.';
        assertEquals(expected, quoted.hashCode());
        assertEquals(expected, plain.hashCode());
    }

    @Test
    public void testHashCodeDifferentStructure() {
        PropertyName simple = new PropertyName("a");
        PropertyName dotted = new PropertyName("a.b");
        assertNotEquals(simple.hashCode(), dotted.hashCode());
    }

    /* ---------- toString ---------- */

    @Test
    public void testToStringIsIdentity() {
        String name = "complex.name[12].\"quoted.segment\"";
        PropertyName pn = new PropertyName(name);
        assertEquals(name, pn.toString());
    }
}
