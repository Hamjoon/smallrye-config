package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class PropertyNameTest {

    /* -------------------------------------------------
     *  List of public methods in PropertyName
     * -------------------------------------------------
     *  PropertyName(String name)               // constructor
     *  String getName()
     *  boolean equals(Object o)
     *  int hashCode()
     *  String toString()
     *  static PropertyName name(String name)
     *
     *  (Package‑private static helper)
     *  static boolean equals(String name, String other)
     * ------------------------------------------------- */

    /*** Basic tests for the public API ***/

    @Test
    public void testConstructorAndGetName() {
        PropertyName pn = new PropertyName("my.prop");
        assertEquals("my.prop", pn.getName());
    }

    @Test
    public void testToStringReturnsName() {
        PropertyName pn = new PropertyName("some.name");
        assertEquals("some.name", pn.toString());
    }

    @Test
    public void testFactoryMethodCreatesEqualInstance() {
        PropertyName pn1 = new PropertyName("factory.test");
        PropertyName pn2 = PropertyName.name("factory.test");
        assertEquals(pn1, pn2);
        assertEquals(pn1.hashCode(), pn2.hashCode());
    }

    @Test
    public void testEqualsSameInstance() {
        PropertyName pn = new PropertyName("same.instance");
        assertTrue(pn.equals(pn));
    }

    @Test
    public void testEqualsDifferentInstanceSameName() {
        PropertyName pn1 = new PropertyName("duplicate");
        PropertyName pn2 = new PropertyName("duplicate");
        assertTrue(pn1.equals(pn2));
        assertTrue(pn2.equals(pn1));
    }

    @Test
    public void testEqualsDifferentClass() {
        PropertyName pn = new PropertyName("different.class");
        assertFalse(pn.equals("different.class"));
    }

    @Test
    public void testEqualsNullObject() {
        PropertyName pn = new PropertyName("null.object");
        assertFalse(pn.equals(null));
    }

    /*** Tests for the static pattern‑matching helper ***/

    @Test
    public void testStaticEqualsExactMatch() {
        assertTrue(PropertyName.equals("foo", "foo"));
    }

    @Test
    public void testStaticEqualsWildcardMatch() {
        // pattern "foo.*" should match any suffix after the dot
        assertTrue(PropertyName.equals("foo.*", "foo.bar"));
        assertTrue(PropertyName.equals("foo.*", "foo.bar.baz"));
    }

    @Test
    public void testStaticEqualsWildcardNoMatch() {
        assertFalse(PropertyName.equals("foo.*", "bar.foo"));
    }

    @Test
    public void testStaticEqualsAsteriskOnlyDoesNotMatchEmptyOrQuoteEmpty() {
        assertFalse(PropertyName.equals("*", ""));
        assertFalse(PropertyName.equals("*", "\"\""));
    }

    @Test
    public void testStaticEqualsBracketWildcardNumericMatch() {
        // pattern list[*] should match any numeric index
        assertTrue(PropertyName.equals("list[*]", "list[0]"));
        assertTrue(PropertyName.equals("list[*]", "list[12345]"));
    }

    @Test
    public void testStaticEqualsBracketWildcardNonNumericDoesNotMatch() {
        assertFalse(PropertyName.equals("list[*]", "list[abc]"));
    }

    @Test
    public void testStaticEqualsQuotedSegmentSkipping() {
        // When a wildcard meets a quote, the whole quoted part is ignored.
        // Pattern: a.*.c   Other: a."ignored".c  -> should match
        assertTrue(PropertyName.equals("a.*.c", "a.\"ignored\".c"));
    }

    /*** Edge‑case and exception tests ***/

    @Test
    public void testConstructorWithNullName() {
        PropertyName pn = new PropertyName(null);
        assertNull(pn.getName());
        assertNull(pn.toString());
    }

    @Test(expected = NullPointerException.class)
    public void testEqualsThrowsWhenThisNameIsNull() {
        PropertyName pnNull = new PropertyName(null);
        PropertyName pnOther = new PropertyName("something");
        pnNull.equals(pnOther); // should NPE inside PropertyName.equals(String,String)
    }

    @Test(expected = NullPointerException.class)
    public void testStaticEqualsThrowsWhenFirstArgumentIsNull() {
        PropertyName.equals(null, "anything");
    }

    @Test(expected = NullPointerException.class)
    public void testStaticEqualsThrowsWhenSecondArgumentIsNull() {
        PropertyName.equals("anything", null);
    }

    @Test(expected = NullPointerException.class)
    public void testHashCodeThrowsWhenNameIsNull() {
        PropertyName pn = new PropertyName(null);
        pn.hashCode(); // NPE because name.length() is invoked
    }

    /*** Tests for hashCode implementation ***/

    @Test
    public void testHashCodeIgnoresNonDelimiterCharacters() {
        PropertyName pn1 = new PropertyName("a.b");
        PropertyName pn2 = new PropertyName("x.y");
        assertEquals(pn1.hashCode(), pn2.hashCode());
    }

    @Test
    public void testHashCodeConsidersDelimitersOnly() {
        PropertyName pnDot = new PropertyName("a.b.c");
        PropertyName pnBracket = new PropertyName("a[0]b");
        // both contain two delimiter characters (two dots vs '[' and ']')
        // they should produce different hash codes because the actual characters differ
        assertNotEquals(pnDot.hashCode(), pnBracket.hashCode());
    }

    @Test
    public void testHashCodeSkipsCharactersInsideQuotes() {
        PropertyName pnWithQuotes = new PropertyName("a.\"b.c\".d");
        PropertyName pnWithoutQuotes = new PropertyName("a..d"); // dots are delimiters, quotes removed
        assertEquals(pnWithQuotes.hashCode(), pnWithoutQuotes.hashCode());
    }

    @Test
    public void testHashCodeConsistentWithBracketWildcard() {
        PropertyName pnNumeric = new PropertyName("list[0]");
        PropertyName pnWildcard = new PropertyName("list[*]");
        // Both contain the same delimiters '[' and ']' so hash codes must be equal
        assertEquals(pnNumeric.hashCode(), pnWildcard.hashCode());
    }
}
