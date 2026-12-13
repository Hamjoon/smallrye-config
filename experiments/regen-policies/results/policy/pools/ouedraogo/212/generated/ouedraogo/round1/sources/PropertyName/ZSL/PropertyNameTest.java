package io.smallrye.config;

import io.smallrye.config.PropertyName;
import org.junit.Test;

import static org.junit.Assert.*;

public class PropertyNameTest {

    /* ---------------------------------------------------------------------- */
    /* Basic getters and factory method                                        */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testGetNameAndToString() {
        PropertyName pn = new PropertyName("my.property");
        assertEquals("my.property", pn.getName());
        assertEquals("my.property", pn.toString());
    }

    @Test
    public void testFactoryMethodCreatesEqualInstance() {
        PropertyName pn = PropertyName.name("factory.test");
        assertNotNull(pn);
        assertEquals("factory.test", pn.getName());
        // Equality with a directly constructed instance
        PropertyName direct = new PropertyName("factory.test");
        assertTrue(pn.equals(direct));
        assertTrue(direct.equals(pn));
    }

    /* ---------------------------------------------------------------------- */
    /* equals(Object) basic contract                                            */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testEqualsSelfAndNullAndOtherClass() {
        PropertyName pn = new PropertyName("self.test");
        assertTrue(pn.equals(pn));               // reflexive
        assertFalse(pn.equals(null));            // null
        assertFalse(pn.equals("self.test"));     // different class
    }

    /* ---------------------------------------------------------------------- */
    /* Static equals(String, String) – wildcard handling                       */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testSimpleWildcardMatch() {
        assertTrue(PropertyName.equals("foo.bar", "foo.*"));
        assertTrue(PropertyName.equals("foo.*", "foo.bar"));
    }

    @Test
    public void testWildcardInMiddleSegment() {
        assertTrue(PropertyName.equals("foo.bar.baz", "foo.*.baz"));
        assertTrue(PropertyName.equals("foo.*.baz", "foo.bar.baz"));
    }

    @Test
    public void testWildcardDoesNotMatchEmptyOrEmptyQuoted() {
        // The special case in equalsInternal: "*" must not match "" or "\"\""
        assertFalse(PropertyName.equals("*", ""));
        assertFalse(PropertyName.equals("*", "\"\""));
        // Normal strings without the special case work as expected
        assertTrue(PropertyName.equals("*", "*"));
    }

    @Test
    public void testQuotedSegmentWildcardMatch() {
        // Quoted segment should be treated as a single token; wildcard skips it.
        assertTrue(PropertyName.equals("foo.\"bar.baz\"", "foo.*"));
        assertTrue(PropertyName.equals("foo.*", "foo.\"bar.baz\""));
    }

    @Test
    public void testWildcardSkipsOverQuotesInsideSegment() {
        // More complex: foo."bar.baz".qux matches foo.*.qux
        assertTrue(PropertyName.equals("foo.\"bar.baz\".qux", "foo.*.qux"));
        assertTrue(PropertyName.equals("foo.*.qux", "foo.\"bar.baz\".qux"));
    }

    @Test
    public void testArrayIndexWildcardMatch() {
        assertTrue(PropertyName.equals("foo.bar[0]", "foo.bar[*]"));
        assertTrue(PropertyName.equals("foo.bar[123]", "foo.bar[*]"));
    }

    @Test
    public void testArrayIndexWildcardDoesNotMatchNonNumeric() {
        // The other side contains a non‑numeric index, so wildcard should not match.
        assertFalse(PropertyName.equals("foo.bar[abc]", "foo.bar[*]"));
        assertFalse(PropertyName.equals("foo.bar[*]", "foo.bar[abc]"));
    }

    @Test
    public void testWildcardDoesNotMatchDifferentStructure() {
        // Different number of segments
        assertFalse(PropertyName.equals("foo.bar", "foo.bar.baz"));
        assertFalse(PropertyName.equals("foo.bar.baz", "foo.bar"));
    }

    /* ---------------------------------------------------------------------- */
    /* Static equals with region parameters                                    */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testEqualsWithRegions() {
        String name = "prefix.foo.bar.baz.suffix";
        // region covering "foo.bar.baz"
        int offset = "prefix.".length();
        int len = "foo.bar.baz".length();

        String other = "foo.bar.baz";
        assertTrue(PropertyName.equals(name, offset, len, other, 0, other.length()));
        // reverse direction (region on the other string)
        assertTrue(PropertyName.equals(other, 0, other.length(), name, offset, len));
    }

    @Test
    public void testEqualsWithRegionsNegative() {
        String name = "a.b.c.d";
        // region that does NOT match the other whole string
        assertFalse(PropertyName.equals(name, 2, 3, "x.y.z", 0, 5));
    }

    /* ---------------------------------------------------------------------- */
    /* hashCode consistency and punctuation handling                           */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testHashCodeDeterministic() {
        PropertyName pn1 = new PropertyName("same.name[0]");
        PropertyName pn2 = new PropertyName("same.name[0]");
        assertEquals(pn1.hashCode(), pn2.hashCode());
    }

    @Test
    public void testHashCodeIgnoresNonPunctuationCharacters() {
        // Only '.' '[' and ']' contribute to the hash.
        PropertyName pn1 = new PropertyName("a.b.c");
        PropertyName pn2 = new PropertyName("x.y.z");
        assertEquals(pn1.hashCode(), pn2.hashCode());

        // Different punctuation patterns should yield different hash codes.
        PropertyName pn3 = new PropertyName("a[b]c");
        assertNotEquals(pn1.hashCode(), pn3.hashCode());
    }

    @Test
    public void testHashCodeMatchesManualComputation() {
        // Manual computation for "a.b"
        // h0 = 0
        // after '.' -> h1 = 31*0 + '.' = 46
        // after '[' or ']' none
        PropertyName pn = new PropertyName("a.b");
        assertEquals(46, pn.hashCode());

        // Manual computation for "a.b[0]"
        // start 0
        // '.' -> 46
        // '[' -> 31*46 + '['(91) = 31*46 = 1426 + 91 = 1517
        // ']' -> 31*1517 + ']'(93) = 31*1517 = 47027 + 93 = 47120
        PropertyName pn2 = new PropertyName("a.b[0]");
        assertEquals(47120, pn2.hashCode());
    }

    /* ---------------------------------------------------------------------- */
    /* Additional edge cases                                                   */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testStarMatchesSingleSegmentOnly() {
        // "foo.bar" should not match "foo.*.baz"
        assertFalse(PropertyName.equals("foo.bar", "foo.*.baz"));
    }

    @Test
    public void testComplexMixedWildcardAndArray() {
        // Mixed case with both a wildcard segment and an array wildcard
        assertTrue(PropertyName.equals("service[1].config", "service[*].config"));
        assertTrue(PropertyName.equals("service[*].config", "service[42].config"));
    }

    @Test
    public void testStarDoesNotMatchBracketClosingWhenQuoted() {
        // When the other side contains a quoted ']' character, star must not consume it.
        assertTrue(PropertyName.equals("foo.\"bar]baz\"", "foo.*"));
    }
}
