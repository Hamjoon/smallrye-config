package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

public class PropertyNameTest {

    /* ----------------------------------------------------------------------
     *  Basic accessors and factory
     * ---------------------------------------------------------------------- */

    @Test
    public void testGetName() {
        PropertyName pn = new PropertyName("my.property");
        assertEquals("my.property", pn.getName());
    }

    @Test
    public void testFactoryMethod() {
        PropertyName pn = PropertyName.name("factory.created");
        assertNotNull(pn);
        assertEquals("factory.created", pn.getName());
    }

    @Test
    public void testToStringReturnsName() {
        PropertyName pn = new PropertyName("some.name");
        assertEquals("some.name", pn.toString());
    }

    /* ----------------------------------------------------------------------
     *  equals(Object) – basic contract
     * ---------------------------------------------------------------------- */

    @Test
    public void testEqualsSameInstance() {
        PropertyName pn = new PropertyName("a.b");
        assertTrue(pn.equals(pn));
    }

    @Test
    public void testEqualsNull() {
        PropertyName pn = new PropertyName("a.b");
        assertFalse(pn.equals(null));
    }

    @Test
    public void testEqualsDifferentClass() {
        PropertyName pn = new PropertyName("a.b");
        assertFalse(pn.equals("a.b"));
    }

    @Test
    public void testEqualsIdenticalNames() {
        PropertyName pn1 = new PropertyName("my.prop");
        PropertyName pn2 = new PropertyName("my.prop");
        assertTrue(pn1.equals(pn2));
        assertTrue(pn2.equals(pn1));
    }

    /* ----------------------------------------------------------------------
     *  Pattern‑matching equals – wild‑cards, brackets, quotes, numeric indexes
     * ---------------------------------------------------------------------- */

    @Test
    public void testEqualsWildcardMatchesSimple() {
        PropertyName pattern = new PropertyName("quarkus.*");
        PropertyName concrete = new PropertyName("quarkus.datasource");
        assertTrue(pattern.equals(concrete));
        // reverse order must also succeed because the implementation checks both ways
        assertTrue(concrete.equals(pattern));
    }

    @Test
    public void testEqualsWildcardStarOnlyDoesNotMatchEmptyOrQuotes() {
        PropertyName star = new PropertyName("*");
        PropertyName empty = new PropertyName("");
        PropertyName quotedEmpty = new PropertyName("\"\"");
        assertFalse(star.equals(empty));
        assertFalse(star.equals(quotedEmpty));
    }

    @Test
    public void testEqualsBracketWildcardMatchesAnyIndex() {
        PropertyName pattern = new PropertyName("my.list[*]");
        PropertyName concreteZero = new PropertyName("my.list[0]");
        PropertyName concreteHundred = new PropertyName("my.list[100]");
        assertTrue(pattern.equals(concreteZero));
        assertTrue(pattern.equals(concreteHundred));
        // reverse order also true
        assertTrue(concreteZero.equals(pattern));
        assertTrue(concreteHundred.equals(pattern));
    }

    @Test
    public void testEqualsBracketNumericMatchesWhenIndexIsNumeric() {
        PropertyName pattern = new PropertyName("servers[*.].host");
        PropertyName concrete = new PropertyName("servers[12].host");
        assertTrue(pattern.equals(concrete));
        assertTrue(concrete.equals(pattern));
    }

    @Test
    public void testEqualsBracketNumericDoesNotMatchNonNumeric() {
        PropertyName pattern = new PropertyName("servers[*.].host");
        PropertyName concrete = new PropertyName("servers[abc].host");
        assertFalse(pattern.equals(concrete));
        assertFalse(concrete.equals(pattern));
    }

    @Test
    public void testEqualsHandlesQuotesSkippingWildcard() {
        // The wildcard should skip a quoted segment in the *other* string.
        PropertyName pattern = new PropertyName("my.*");
        PropertyName quoted = new PropertyName("my.\"some.quoted.part\"");
        assertTrue(pattern.equals(quoted));
        assertTrue(quoted.equals(pattern));
    }

    @Test
    public void testEqualsComplexPatternWithMultipleWildcardsAndQuotes() {
        PropertyName pattern = new PropertyName("root.*.list[*].\"*\"");
        PropertyName concrete = new PropertyName("root.section.list[5].\"any.value\"");
        assertTrue(pattern.equals(concrete));
        assertTrue(concrete.equals(pattern));
    }

    /* ----------------------------------------------------------------------
     *  hashCode – only '.', '[', ']' outside quotes influence the result
     * ---------------------------------------------------------------------- */

    @Test
    public void testHashCodeIgnoresNonSpecialCharacters() {
        PropertyName pn1 = new PropertyName("abc.def");
        PropertyName pn2 = new PropertyName("xyz.def");
        assertEquals(pn1.hashCode(), pn2.hashCode());
    }

    @Test
    public void testHashCodeConsidersDotsAndBracketsOnly() {
        PropertyName pnDot = new PropertyName("a.b.c");
        PropertyName pnBracket = new PropertyName("a[0]b[1]c");
        // Compute expected hash manually: start with 0, then for each '.' '[' or ']'
        int expected = 0;
        for (char c : "a.b.c".toCharArray()) {
            if (c == '.' || c == '[' || c == ']') {
                expected = 31 * expected + c;
            }
        }
        assertEquals(expected, pnDot.hashCode());

        // For the bracket version we recalculate
        expected = 0;
        for (char c : "a[0]b[1]c".toCharArray()) {
            if (c == '.' || c == '[' || c == ']') {
                expected = 31 * expected + c;
            }
        }
        assertEquals(expected, pnBracket.hashCode());
    }

    @Test
    public void testHashCodeIgnoresCharactersInsideQuotes() {
        PropertyName pn = new PropertyName("pre.\"ignore.this\".post");
        // Only the two '.' characters outside quotes should be counted
        int expected = 0;
        expected = 31 * expected + '.'; // first dot
        expected = 31 * expected + '.'; // second dot
        assertEquals(expected, pn.hashCode());
    }

    @Test
    public void testHashCodeWithOnlyQuotedContent() {
        PropertyName pn = new PropertyName("\"just.quotes\"");
        // No '.' '[' ']' outside quotes → hash should stay 0
        assertEquals(0, pn.hashCode());
    }

    /* ----------------------------------------------------------------------
     *  Additional sanity checks
     * ---------------------------------------------------------------------- */

    @Test
    public void testEqualsWithEmptyNames() {
        PropertyName empty1 = new PropertyName("");
        PropertyName empty2 = new PropertyName("");
        assertTrue(empty1.equals(empty2));
        assertEquals(empty1.hashCode(), empty2.hashCode());
    }

    @Test
    public void testEqualsComplexReversedOrder() {
        PropertyName pattern = new PropertyName("a.b[*].c");
        PropertyName concrete = new PropertyName("a.b[12].c");
        // pattern.equals(concrete) is true; also concrete.equals(pattern) must be true
        assertTrue(pattern.equals(concrete));
        assertTrue(concrete.equals(pattern));
    }
}
