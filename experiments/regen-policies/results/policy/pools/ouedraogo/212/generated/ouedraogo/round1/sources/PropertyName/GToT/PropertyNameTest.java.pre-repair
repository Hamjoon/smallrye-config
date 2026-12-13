package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

public class PropertyNameTest {

    /* ---------------------------------------------------------------------- */
    /*  Public instance methods                                               */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testConstructorAndGetName() {
        PropertyName pn = new PropertyName("foo.bar");
        assertEquals("foo.bar", pn.getName());
    }

    @Test(expected = NullPointerException.class)
    public void testConstructorNullNameThrowsNPE() {
        // name is stored directly and used in buildHashCode(), which will NPE on null
        new PropertyName(null);
    }

    @Test
    public void testToStringReturnsName() {
        PropertyName pn = new PropertyName("my.prop");
        assertEquals("my.prop", pn.toString());
    }

    @Test
    public void testHashCodeConsistencyWithEquals() {
        PropertyName a = new PropertyName("foo.bar");
        PropertyName b = new PropertyName("foo.bar");
        PropertyName c = new PropertyName("foo.*");
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
        // a does NOT equal c, hashCodes may differ – we just verify they are not forced equal
        assertNotEquals(a, c);
    }

    @Test
    public void testEqualsObject() {
        PropertyName pn = new PropertyName("foo.bar");
        assertTrue(pn.equals(pn)); // same instance
        assertFalse(pn.equals(null));
        assertFalse(pn.equals("foo.bar")); // different class
        PropertyName same = new PropertyName("foo.bar");
        PropertyName diff = new PropertyName("foo.baz");
        assertTrue(pn.equals(same));
        assertFalse(pn.equals(diff));
    }

    /* ---------------------------------------------------------------------- */
    /*  Static factory method                                                  */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testFactoryMethod() {
        PropertyName pn = PropertyName.name("factory.test");
        assertNotNull(pn);
        assertEquals("factory.test", pn.getName());
    }

    /* ---------------------------------------------------------------------- */
    /*  Static equals(String, String)                                          */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testStaticEqualsSimpleMatch() {
        assertTrue(PropertyName.equals("foo.bar", "foo.bar"));
        assertTrue(PropertyName.equals("foo.*", "foo.bar"));
        assertTrue(PropertyName.equals("foo.bar", "foo.*"));
        assertFalse(PropertyName.equals("foo.bar", "bar.foo"));
    }

    @Test
    public void testStaticEqualsWithQuotes() {
        // quoted segment should be treated as a single token
        assertTrue(PropertyName.equals("foo.\"bar.baz\"", "foo.*"));
        assertTrue(PropertyName.equals("foo.*", "foo.\"bar.baz\""));
        // mismatched quotes
        assertFalse(PropertyName.equals("foo.\"bar.baz\"", "foo.bar"));
    }

    @Test
    public void testStaticEqualsWithArrayIndices() {
        assertTrue(PropertyName.equals("foo.bar[0]", "foo.bar[*]"));
        assertTrue(PropertyName.equals("foo.bar[*]", "foo.bar[123]"));
        assertFalse(PropertyName.equals("foo.bar[0]", "foo.bar"));
    }

    @Test
    public void testStaticEqualsWildcardOnly() {
        assertTrue(PropertyName.equals("*", "any.segment"));
        // wildcard does NOT match empty or empty quoted string per implementation
        assertFalse(PropertyName.equals("*", ""));
        assertFalse(PropertyName.equals("*", "\"\""));
    }

    @Test
    public void testStaticEqualsEmptyStrings() {
        assertTrue(PropertyName.equals("", ""));
        assertFalse(PropertyName.equals("", "nonempty"));
        assertFalse(PropertyName.equals("nonempty", ""));
    }

    /* ---------------------------------------------------------------------- */
    /*  Static equals with region parameters                                    */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testRegionEqualsExactRegion() {
        String name = "foo.bar.baz";
        String other = "foo.qux.baz";
        // compare only the first three characters (foo) and last three (baz)
        assertTrue(PropertyName.equals(name, 0, 3, other, 0, 3)); // "foo" vs "foo"
        assertTrue(PropertyName.equals(name, 8, 3, other, 8, 3)); // "baz" vs "baz"
    }

    @Test
    public void testRegionEqualsWithWildcardInRegion() {
        String name = "foo.*.baz";
        String other = "foo.bar.baz";
        assertTrue(PropertyName.equals(name, 0, name.length(), other, 0, other.length()));
        // compare only the wildcard segment region
        assertTrue(PropertyName.equals(name, 4, 1, other, 4, 3)); // "*" vs "bar"
    }

    @Test
    public void testRegionEqualsMismatchedLengths() {
        // region that exceeds string length should simply result in false
        assertFalse(PropertyName.equals("abc", 0, 5, "abc", 0, 3));
    }

    @Test
    public void testRegionEqualsEmptyRegions() {
        assertTrue(PropertyName.equals("any", 0, 0, "other", 0, 0));
    }

    /* ---------------------------------------------------------------------- */
    /*  Edge cases that exercise internal matching logic                       */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testEqualsInternalQuotesSkipping() {
        // name contains quoted segment with dot inside, wildcard should skip whole quoted part
        assertTrue(PropertyName.equals("foo.\"bar.baz\".qux", "foo.*.qux"));
        assertTrue(PropertyName.equals("foo.*.qux", "foo.\"bar.baz\".qux"));
    }

    @Test
    public void testEqualsInternalArrayIndexNumeric() {
        // numeric index should match wildcard inside brackets
        assertTrue(PropertyName.equals("list[123]", "list[*]"));
        assertTrue(PropertyName.equals("list[*]", "list[0]"));
    }

    @Test
    public void testEqualsInternalArrayIndexNonNumericFails() {
        // non‑numeric inside brackets should not be considered a match for '*'
        assertFalse(PropertyName.equals("list[abc]", "list[*]"));
    }

    @Test
    public void testEqualsInternalStarBeforeClosingBracketFails() {
        // pattern "*]" should not match a closing bracket directly
        assertFalse(PropertyName.equals("*]", "foo]"));
    }

    @Test
    public void testEqualsInternalStarAndQuotesCombination() {
        // star before a quoted segment should consume the whole quoted part
        assertTrue(PropertyName.equals("a.*.c", "a.\"b.d\".c"));
        assertTrue(PropertyName.equals("a.\"b.d\".c", "a.*.c"));
    }

    /* ---------------------------------------------------------------------- */
    /*  Hash code generation edge cases                                        */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testHashCodeIgnoresNonStructuralChars() {
        PropertyName pn1 = new PropertyName("foo.bar");
        PropertyName pn2 = new PropertyName("foo.bar");
        PropertyName pn3 = new PropertyName("foo\".\"bar"); // quotes are ignored in hash calculation
        assertEquals(pn1.hashCode(), pn2.hashCode());
        assertEquals(pn1.hashCode(), pn3.hashCode());
    }

    @Test
    public void testHashCodeWithOnlyIgnoredChars() {
        PropertyName pn = new PropertyName("....[[[]]]");
        // No structural chars other than '.' '[' ']' are considered, but they are all ignored,
        // resulting in hash 0 (since h is never updated)
        assertEquals(0, pn.hashCode());
    }

    @Test
    public void testHashCodeDifferentStructureDifferentHash() {
        PropertyName pn1 = new PropertyName("foo.bar");
        PropertyName pn2 = new PropertyName("foo[0]");
        assertNotEquals(pn1.hashCode(), pn2.hashCode());
    }
}
