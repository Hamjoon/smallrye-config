package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class PropertyNameTest {

    /* -------------------------------------------------------------
     *  Public API of PropertyName (extracted)
     * -------------------------------------------------------------
     *  public PropertyName(String name)
     *  public boolean equals(Object o)
     *  public int hashCode()
     *
     *  package‑private static boolean equals(String name, String other)
     * ------------------------------------------------------------- */

    /** Helper to call the package‑private static method from the test class. */
    private static boolean staticEquals(String name, String other) {
        return PropertyName.equals(name, other);
    }

    /* --------------------------- Constructor --------------------------- */

    @Test
    public void constructorShouldCreateInstance() {
        PropertyName pn = new PropertyName("my.prop");
        assertNotNull(pn);
    }

    /* --------------------------- equals(Object) --------------------------- */

    @Test
    public void equalsShouldBeReflexive() {
        PropertyName pn = new PropertyName("my.prop");
        assertTrue(pn.equals(pn));
    }

    @Test
    public void equalsShouldReturnFalseForNull() {
        PropertyName pn = new PropertyName("my.prop");
        assertFalse(pn.equals(null));
    }

    @Test
    public void equalsShouldReturnFalseForDifferentClass() {
        PropertyName pn = new PropertyName("my.prop");
        assertFalse(pn.equals("my.prop"));
    }

    @Test
    public void equalsShouldWorkForExactMatch() {
        PropertyName a = new PropertyName("my.prop");
        PropertyName b = new PropertyName("my.prop");
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));
    }

    @Test
    public void equalsShouldWorkWithWildcardAtEnd() {
        PropertyName pattern = new PropertyName("my.*");
        PropertyName actual = new PropertyName("my.prop");
        assertTrue(pattern.equals(actual));
        // commutative check – the implementation tries both directions
        assertTrue(actual.equals(pattern));
    }

    @Test
    public void equalsShouldHandleWildcardBeforeQuotedSegment() {
        // The algorithm skips the whole quoted segment when a wildcard precedes the quote
        PropertyName pattern = new PropertyName("my.*");
        PropertyName actual = new PropertyName("my.\"prop.with.dots\"");
        assertTrue(pattern.equals(actual));
        assertTrue(actual.equals(pattern));
    }

    @Test
    public void equalsShouldHandleWildcardBeforeUnquotedSegment() {
        PropertyName pattern = new PropertyName("my.*");
        PropertyName actual = new PropertyName("my.prop.with.dots");
        assertTrue(pattern.equals(actual));
        assertTrue(actual.equals(pattern));
    }

    @Test
    public void equalsShouldMatchBracketWildcard() {
        PropertyName pattern = new PropertyName("my[*]");
        PropertyName actual = new PropertyName("my[0]");
        assertTrue(pattern.equals(actual));
        assertTrue(actual.equals(pattern));
    }

    @Test
    public void equalsShouldMatchBracketNumeric() {
        PropertyName a = new PropertyName("my[123]");
        PropertyName b = new PropertyName("my[123]");
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));
    }

    @Test
    public void equalsShouldRejectDifferentBracketIndices() {
        PropertyName a = new PropertyName("my[1]");
        PropertyName b = new PropertyName("my[2]");
        assertFalse(a.equals(b));
        assertFalse(b.equals(a));
    }

    @Test
    public void equalsShouldReturnFalseWhenPatternIsLongerThanActual() {
        PropertyName pattern = new PropertyName("my.prop.extra");
        PropertyName actual = new PropertyName("my.prop");
        assertFalse(pattern.equals(actual));
    }

    /* --------------------------- static equals(String,String) --------------------------- */

    @Test
    public void staticEqualsShouldReturnTrueWhenSameReference() {
        String s = "same";
        assertTrue(staticEquals(s, s));
    }

    @Test
    public void staticEqualsShouldMatchSimpleStrings() {
        assertTrue(staticEquals("abc", "abc"));
        assertFalse(staticEquals("abc", "ab"));
    }

    @Test
    public void staticEqualsWildcardShouldSkipToPreviousDot() {
        // pattern: "my.*", other: "my.prop.sub"
        assertTrue(staticEquals("my.*", "my.prop.sub"));
    }

    @Test
    public void staticEqualsWildcardWithQuotedSegment() {
        // pattern: "my.*", other: my."prop.with.dots".sub
        assertTrue(staticEquals("my.*", "my.\"prop.with.dots\".sub"));
    }

    @Test
    public void staticEqualsBracketWildcard() {
        assertTrue(staticEquals("my[*]", "my[42]"));
    }

    @Test
    public void staticEqualsBracketNumericMatch() {
        assertTrue(staticEquals("my[42]", "my[42]"));
    }

    @Test
    public void staticEqualsBracketNumericMismatch() {
        assertFalse(staticEquals("my[42]", "my[43]"));
    }

    @Test
    public void staticEqualsBracketWildcardWithNonNumericFails() {
        // other contains non‑numeric index, pattern expects numeric => should be false
        assertFalse(staticEquals("my[42]", "my[foo]"));
    }

    /* --------------------------- hashCode() --------------------------- */

    @Test
    public void hashCodeShouldBeConsistentWithEquals() {
        PropertyName a = new PropertyName("my.prop");
        PropertyName b = new PropertyName("my.prop");
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    public void hashCodeIgnoresCharactersOtherThanDelimiters() {
        PropertyName a = new PropertyName("my.prop");
        PropertyName b = new PropertyName("my\"ignored\".prop");
        PropertyName c = new PropertyName("my[0].prop");
        // All three have the same structural delimiters: '.' only (quotes are ignored)
        assertEquals(a.hashCode(), b.hashCode());
        // The third adds a bracket pair, so its hash differs
        assertNotEquals(a.hashCode(), c.hashCode());
    }

    @Test
    public void hashCodeHandlesEmptyName() {
        PropertyName empty = new PropertyName("");
        assertEquals(0, empty.hashCode());
    }

    @Test
    public void hashCodeHandlesOnlyQuotes() {
        PropertyName onlyQuotes = new PropertyName("\"\"\"\"");
        // No structural delimiters outside quotes -> hash stays 0
        assertEquals(0, onlyQuotes.hashCode());
    }

    /* --------------------------- Edge Cases --------------------------- */

    @Test(expected = NullPointerException.class)
    public void equalsShouldThrowNPEWhenOtherNameIsNull() {
        PropertyName pn = new PropertyName(null);
        // The constructor accepts null, but any method that accesses the field will NPE.
        // Trigger it via equals(Object)
        pn.equals(new PropertyName("anything"));
    }

    @Test(expected = NullPointerException.class)
    public void staticEqualsShouldThrowNPEWhenFirstArgumentIsNull() {
        staticEquals(null, "nonNull");
    }

    @Test(expected = NullPointerException.class)
    public void staticEqualsShouldThrowNPEWhenSecondArgumentIsNull() {
        staticEquals("nonNull", null);
    }
}
