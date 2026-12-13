package io.smallrye.config;

import static org.junit.Assert.*;
import org.junit.Test;

/**
 * Comprehensive unit tests for {@link PropertyName}.
 */
public class PropertyNameTest {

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

    @Test
    public void testEqualsReflexiveAndNullAndDifferentClass() {
        PropertyName pn = new PropertyName("same");
        // reflexive
        assertTrue(pn.equals(pn));

        // null
        assertFalse(pn.equals(null));

        // different class
        assertFalse(pn.equals("same"));
    }

    @Test
    public void testInstanceEqualsUsesStaticEqualsLogic() {
        PropertyName a = new PropertyName("config.*");
        PropertyName b = new PropertyName("config.database");

        // The static method says they match, so instance equals should be true
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));
    }

    @Test
    public void testStaticEqualsSimpleExactMatch() {
        assertTrue(PropertyName.equals("alpha", "alpha"));
        assertFalse(PropertyName.equals("alpha", "beta"));
    }

    @Test
    public void testStaticEqualsReferenceEquality() {
        String s = "reference";
        String same = s;
        assertTrue(PropertyName.equals(s, same));
    }

    @Test
    public void testStaticEqualsWildcardSimple() {
        // name contains a wildcard that should match any suffix after the dot
        assertTrue(PropertyName.equals("foo.*", "foo.bar"));
        assertTrue(PropertyName.equals("foo.*", "foo.bar.baz"));
        // wildcard does NOT match when there is no dot separating the suffix
        assertFalse(PropertyName.equals("foo.*", "foobar"));
    }

    @Test
    public void testStaticEqualsWildcardWithQuotedSegment() {
        // The wildcard should skip a quoted segment as a whole
        assertTrue(PropertyName.equals("cfg.*", "cfg.\"some.value\""));
        // quoted part with a dot inside should still be consumed by the wildcard
        assertTrue(PropertyName.equals("cfg.*", "cfg.\"inner.dot\".extra"));
        // without a closing quote the wildcard behaves like a normal wildcard
        assertFalse(PropertyName.equals("cfg.*", "cfg.\"unclosed"));
    }

    @Test
    public void testStaticEqualsAsteriskSpecialCase() {
        // The special rule: name == "*" does NOT match empty string nor "\"\""
        assertFalse(PropertyName.equals("*", ""));
        assertFalse(PropertyName.equals("*", "\"\""));
        // Normal behaviour for other strings
        assertTrue(PropertyName.equals("*", "*"));
        assertTrue(PropertyName.equals("prefix*", "prefixvalue"));
    }

    @Test
    public void testStaticEqualsBracketWildcard() {
        // "[*]" only matches another "[*]"
        assertTrue(PropertyName.equals("[*]", "[*]"));
        assertFalse(PropertyName.equals("[*]", "[123]"));
    }

    @Test
    public void testStaticEqualsBracketNumericIndex() {
        // Numeric index should be accepted when name has a concrete index
        assertTrue(PropertyName.equals("list[0]", "list[0]"));
        // Different numeric values are NOT considered equal (the algorithm only checks structural match)
        assertFalse(PropertyName.equals("list[0]", "list[1]"));
        // Name with concrete numeric index can match another numeric index only if they are identical
        assertTrue(PropertyName.equals("array[123]", "array[123]"));
        assertFalse(PropertyName.equals("array[123]", "array[456]"));
    }

    @Test
    public void testStaticEqualsComplexPattern() {
        // Combination of brackets, wildcards and dots
        assertTrue(PropertyName.equals("servers[*].host", "servers[0].host"));
        assertTrue(PropertyName.equals("servers[*].host", "servers[99].host"));
        assertFalse(PropertyName.equals("servers[*].host", "servers[0].port"));
        // Wildcard before a quoted segment
        assertTrue(PropertyName.equals("services.*.\"name\"", "services.api.\"name\""));
    }

    @Test
    public void testHashCodeStructuralCharactersOnly() {
        // Names that differ only by characters that are ignored should have the same hash code
        PropertyName pn1 = new PropertyName("a.b.c");
        PropertyName pn2 = new PropertyName("a.\"ignored\".b.c");
        PropertyName pn3 = new PropertyName("a.b[0].c");
        PropertyName pn4 = new PropertyName("a.b[0].c"); // identical to pn3

        assertEquals(pn1.hashCode(), pn2.hashCode());
        assertEquals(pn3.hashCode(), pn4.hashCode());

        // Names without any structural characters produce hash code 0
        PropertyName emptyStructural = new PropertyName("plaintext");
        assertEquals(0, emptyStructural.hashCode());

        // Structural characters affect the hash code
        PropertyName withDot = new PropertyName("x.y");
        PropertyName withoutDot = new PropertyName("xy");
        assertNotEquals(withDot.hashCode(), withoutDot.hashCode());
    }

    @Test
    public void testHashCodeQuoteHandling() {
        // Quotes open and close toggle the ignore mode; characters inside quotes are ignored
        PropertyName quoted = new PropertyName("a.\"b.c\".d");
        PropertyName withoutQuotes = new PropertyName("a..d"); // two dots, same structural chars as quoted version
        assertEquals(quoted.hashCode(), withoutQuotes.hashCode());

        // Unbalanced quotes – the algorithm treats the opening quote as start of ignored region
        PropertyName unbalanced = new PropertyName("a.\"b.c.d");
        // Only the first dot before the quote is counted
        PropertyName expected = new PropertyName("a.");
        assertEquals(expected.hashCode(), unbalanced.hashCode());
    }
}
