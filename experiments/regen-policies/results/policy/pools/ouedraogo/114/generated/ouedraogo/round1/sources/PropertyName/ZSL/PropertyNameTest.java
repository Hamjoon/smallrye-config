package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

public class PropertyNameTest {

    /* ---------------------------------------------------------------------- */
    /*  Basic getters and factory method                                      */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testGetName() {
        PropertyName pn = new PropertyName("my.prop");
        assertEquals("my.prop", pn.getName());
    }

    @Test
    public void testFactoryMethod() {
        PropertyName pn = PropertyName.name("factory.created");
        assertNotNull(pn);
        assertEquals("factory.created", pn.getName());
    }

    @Test
    public void testToString() {
        PropertyName pn = new PropertyName("string.representation");
        assertEquals("string.representation", pn.toString());
    }

    /* ---------------------------------------------------------------------- */
    /*  equals(Object) – reflexive, symmetric, null handling, different class */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testEqualsSameInstance() {
        PropertyName pn = new PropertyName("same");
        assertTrue(pn.equals(pn));
    }

    @Test
    public void testEqualsNull() {
        PropertyName pn = new PropertyName("notnull");
        assertFalse(pn.equals(null));
    }

    @Test
    public void testEqualsDifferentClass() {
        PropertyName pn = new PropertyName("different");
        assertFalse(pn.equals("a string"));
    }

    @Test
    public void testEqualsSameName() {
        PropertyName pn1 = new PropertyName("identical");
        PropertyName pn2 = new PropertyName("identical");
        assertTrue(pn1.equals(pn2));
        assertTrue(pn2.equals(pn1));
    }

    @Test
    public void testEqualsDifferentName() {
        PropertyName pn1 = new PropertyName("first");
        PropertyName pn2 = new PropertyName("second");
        assertFalse(pn1.equals(pn2));
    }

    /* ---------------------------------------------------------------------- */
    /*  PropertyName.equals(String, String) – static helper                     */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testStaticEqualsSameReference() {
        String s = "reference";
        assertTrue(PropertyName.equals(s, s));
    }

    @Test
    public void testWildcardSimple() {
        assertTrue(PropertyName.equals("*", "anything"));
        assertTrue(PropertyName.equals("prefix.*", "prefix.suffix"));
        assertFalse(PropertyName.equals("*", "")); // special rule for empty string
    }

    @Test
    public void testWildcardWithQuotes() {
        // Pattern: *"*"  – the leading * may consume everything up to the opening quote,
        // the quoted * may consume any quoted content.
        String pattern = "*\"*\"";
        String other = "\"quotedValue\"";
        assertTrue(PropertyName.equals(pattern, other));
    }

    @Test
    public void testBracketWildcard() {
        // name contains a wildcard inside brackets: [*]
        assertTrue(PropertyName.equals("list[*]", "list[123]"));
        assertTrue(PropertyName.equals("map.entry[*].value", "map.entry[42].value"));
    }

    @Test
    public void testBracketNumericIndex() {
        // name has a concrete index, other has a numeric index – should match
        assertTrue(PropertyName.equals("array[0]", "array[0]"));
        assertTrue(PropertyName.equals("array[0]", "array[123]")); // numeric matching path
    }

    @Test
    public void testMismatchingNames() {
        assertFalse(PropertyName.equals("foo.bar", "foo.baz"));
        assertFalse(PropertyName.equals("config[*].value", "config[abc].value")); // non‑numeric inside brackets
        assertFalse(PropertyName.equals("simple", "different"));
    }

    /* ---------------------------------------------------------------------- */
    /*  hashCode – only delimiter characters (., [, ]) outside quotes count   */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testHashCodeSameDelimitersDifferentContent() {
        PropertyName pn1 = new PropertyName("a.b[c]");
        PropertyName pn2 = new PropertyName("x.y[z]");
        assertEquals(pn1.hashCode(), pn2.hashCode());
    }

    @Test
    public void testHashCodeIgnoresDelimitersInsideQuotes() {
        // Dots inside quotes must be ignored for the hash calculation
        PropertyName pn1 = new PropertyName("a.\"b.c\"[d]");
        PropertyName pn2 = new PropertyName("a.x[y]");
        assertEquals(pn1.hashCode(), pn2.hashCode());
    }

    @Test
    public void testHashCodeDifferentDelimiterStructure() {
        PropertyName pn1 = new PropertyName("a.b[c]");
        PropertyName pn2 = new PropertyName("a.bc[d]"); // missing dot before '['
        assertNotEquals(pn1.hashCode(), pn2.hashCode());
    }

    /* ---------------------------------------------------------------------- */
    /*  Integration test – equals(Object) uses static equals(String,String)  */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testObjectEqualsUsesStaticLogic() {
        PropertyName pattern = new PropertyName("service.*.endpoint");
        PropertyName candidate = new PropertyName("service.myservice.endpoint");
        assertTrue(pattern.equals(candidate));
        assertTrue(candidate.equals(pattern));
    }

    @Test
    public void testObjectEqualsWildcardBracket() {
        PropertyName pattern = new PropertyName("servers[*].host");
        PropertyName candidate = new PropertyName("servers[10].host");
        assertTrue(pattern.equals(candidate));
    }

    @Test
    public void testObjectEqualsQuotesAndWildcard() {
        PropertyName pattern = new PropertyName("config.\"*\".value");
        PropertyName candidate = new PropertyName("config.\"dynamicPart\".value");
        assertTrue(pattern.equals(candidate));
    }
}
