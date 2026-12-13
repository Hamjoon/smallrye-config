package io.smallrye.config;

import io.smallrye.config.PropertyName;
import org.junit.Test;
import static org.junit.Assert.*;

public class PropertyNameTest {

    /* -------------------------------------------------
     *  Tests for PropertyName.equals(Object)
     * ------------------------------------------------- */

    @Test
    public void testEqualsSameInstance() {
        PropertyName pn = new PropertyName("foo.bar");
        assertTrue(pn.equals(pn));
    }

    @Test
    public void testEqualsDifferentObjectSameName() {
        PropertyName a = new PropertyName("my.prop");
        PropertyName b = new PropertyName("my.prop");
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));
    }

    @Test
    public void testEqualsDifferentObjectDifferentName() {
        PropertyName a = new PropertyName("my.prop");
        PropertyName b = new PropertyName("other.prop");
        assertFalse(a.equals(b));
        assertFalse(b.equals(a));
    }

    @Test
    public void testEqualsNull() {
        PropertyName pn = new PropertyName("something");
        assertFalse(pn.equals(null));
    }

    @Test
    public void testEqualsWildcardMatching() {
        // name uses wildcard '*', should match any single segment
        PropertyName pattern = new PropertyName("my.*.value");
        PropertyName target  = new PropertyName("my.foo.value");
        assertTrue(pattern.equals(target));
        assertTrue(target.equals(pattern));
    }

    @Test
    public void testEqualsWildcardWithQuoteSkipping() {
        // quoted segment should be skipped as a whole when wildcard appears before it
        PropertyName pattern = new PropertyName("my.*.end");
        PropertyName target  = new PropertyName("my.\"complex.segment\".end");
        assertTrue(pattern.equals(target));
        assertTrue(target.equals(pattern));
    }

    @Test
    public void testEqualsBracketWildcard() {
        // pattern contains "*]" which should match any indexed segment
        PropertyName pattern = new PropertyName("list[*].name");
        PropertyName target  = new PropertyName("list[12].name");
        assertTrue(pattern.equals(target));
        assertTrue(target.equals(pattern));
    }

    @Test
    public void testEqualsBracketNumericIndex() {
        // explicit numeric index should match the same numeric index
        PropertyName a = new PropertyName("array[5]");
        PropertyName b = new PropertyName("array[5]");
        assertTrue(a.equals(b));
    }

    @Test
    public void testEqualsBracketNonNumericIndex() {
        // non‑numeric index should cause a mismatch
        PropertyName a = new PropertyName("array[foo]");
        PropertyName b = new PropertyName("array[bar]");
        assertFalse(a.equals(b));
    }

    /* -------------------------------------------------
     *  Tests for static PropertyName.equals(String, String)
     * ------------------------------------------------- */

    @Test
    public void testStaticEqualsSameReference() {
        String s = "same";
        assertTrue(PropertyName.equals(s, s));
    }

    @Test
    public void testStaticEqualsSimpleMatch() {
        assertTrue(PropertyName.equals("abc", "abc"));
    }

    @Test
    public void testStaticEqualsWildcardStar() {
        assertTrue(PropertyName.equals("pre.*", "pre.value"));
        assertTrue(PropertyName.equals("pre.*", "pre.\"quoted.segment\""));
    }

    @Test
    public void testStaticEqualsWildcardWithQuotes() {
        // wildcard before a quoted segment should skip the whole quoted part
        assertTrue(PropertyName.equals("a.*.c", "a.\"b.d\".c"));
    }

    @Test
    public void testStaticEqualsBracketWildcard() {
        assertTrue(PropertyName.equals("list[*].item", "list[7].item"));
    }

    @Test
    public void testStaticEqualsBracketNumeric() {
        assertTrue(PropertyName.equals("map[12]", "map[12]"));
    }

    @Test
    public void testStaticEqualsBracketNonNumeric() {
        assertFalse(PropertyName.equals("map[foo]", "map[bar]"));
    }

    @Test
    public void testStaticEqualsMismatch() {
        assertFalse(PropertyName.equals("a.b", "a.c"));
    }

    /* -------------------------------------------------
     *  Tests for PropertyName.hashCode()
     * ------------------------------------------------- */

    @Test
    public void testHashCodeIgnoresNonStructuralChars() {
        PropertyName pn1 = new PropertyName("foo.bar");
        PropertyName pn2 = new PropertyName("fooXbar"); // no dot, should give different hash
        assertNotEquals(pn1.hashCode(), pn2.hashCode());

        PropertyName pn3 = new PropertyName("foo.bar");
        PropertyName pn4 = new PropertyName("foo.bar"); // identical structural chars
        assertEquals(pn3.hashCode(), pn4.hashCode());
    }

    @Test
    public void testHashCodeConsidersDotsAndBrackets() {
        PropertyName withDots = new PropertyName("a.b.c");
        PropertyName withBrackets = new PropertyName("a[b]c");
        assertNotEquals(withDots.hashCode(), withBrackets.hashCode());

        PropertyName mixed = new PropertyName("a.b[0].c");
        PropertyName mixed2 = new PropertyName("a.b[0].c");
        assertEquals(mixed.hashCode(), mixed2.hashCode());
    }

    @Test
    public void testHashCodeQuotesToggle() {
        // characters inside quotes are ignored for hashing
        PropertyName insideQuotes = new PropertyName("a.\"b.c\".d");
        PropertyName withoutQuotes = new PropertyName("a..d"); // two dots, same structural chars as above after ignoring quoted part
        assertEquals(insideQuotes.hashCode(), withoutQuotes.hashCode());
    }

    @Test
    public void testEqualsAndHashCodeConsistency() {
        PropertyName p1 = new PropertyName("config.*[0].value");
        PropertyName p2 = new PropertyName("config.foo[0].value");
        assertTrue(p1.equals(p2));
        assertEquals(p1.hashCode(), p2.hashCode());

        PropertyName p3 = new PropertyName("config.*[1].value");
        assertFalse(p1.equals(p3));
        // hash codes may differ but are not required to be different; we just ensure they are not forced equal
        // (no assertion here)
    }

    @Test
    public void testHashCodeEmptyName() {
        PropertyName empty = new PropertyName("");
        assertEquals(0, empty.hashCode());
    }
}
