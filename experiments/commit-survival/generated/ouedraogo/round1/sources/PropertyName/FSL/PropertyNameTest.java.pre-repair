package io.smallrye.config;

import io.smallrye.config.PropertyName;
import org.junit.Test;
import static org.junit.Assert.*;

public class PropertyNameTest {

    /* -------------------------------------------------
     *  Tests for the instance equals(Object) method
     * ------------------------------------------------- */

    @Test
    public void equalsShouldBeReflexive() {
        PropertyName pn = new PropertyName("foo.bar");
        assertTrue(pn.equals(pn));
    }

    @Test
    public void equalsShouldBeSymmetric() {
        PropertyName a = new PropertyName("foo.bar");
        PropertyName b = new PropertyName("foo.bar");
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));
    }

    @Test
    public void equalsShouldReturnFalseForNullOrDifferentClass() {
        PropertyName pn = new PropertyName("test");
        assertFalse(pn.equals(null));
        assertFalse(pn.equals("test"));
    }

    @Test
    public void equalsShouldUseWildcardMatching() {
        PropertyName pattern = new PropertyName("*");
        PropertyName value1 = new PropertyName("anything");
        PropertyName value2 = new PropertyName("foo.bar");
        assertTrue(pattern.equals(value1));
        assertTrue(pattern.equals(value2));
    }

    @Test
    public void equalsShouldMatchBracketWildcardWithNumericIndex() {
        PropertyName pattern = new PropertyName("[*]");
        PropertyName indexed = new PropertyName("[123]");
        assertTrue(pattern.equals(indexed));
    }

    @Test
    public void equalsShouldRejectBracketWildcardWithNonNumericIndex() {
        PropertyName pattern = new PropertyName("[*]");
        PropertyName bad = new PropertyName("[abc]");
        assertFalse(pattern.equals(bad));
    }

    @Test
    public void equalsShouldMatchExactBracketIndexes() {
        PropertyName p1 = new PropertyName("[0]");
        PropertyName p2 = new PropertyName("[0]");
        PropertyName p3 = new PropertyName("[1]");
        assertTrue(p1.equals(p2));
        assertFalse(p1.equals(p3));
    }

    @Test
    public void equalsShouldHandleQuotedSegmentsCorrectly() {
        // pattern with wildcard before a quoted segment
        PropertyName pattern = new PropertyName("*\"foo\".bar");
        PropertyName value = new PropertyName("any\"foo\".bar");
        assertTrue(pattern.equals(value));

        // quoted segment that contains a dot – wildcard must stop at the opening quote
        PropertyName pattern2 = new PropertyName("*\"a.b\".c");
        PropertyName value2 = new PropertyName("xyz\"a.b\".c");
        assertTrue(pattern2.equals(value2));
    }

    /* -------------------------------------------------
     *  Tests for the package‑private static equals(String, String) helper
     * ------------------------------------------------- */

    @Test
    public void staticEqualsSameReferenceReturnsTrue() {
        String s = "same";
        assertTrue(PropertyName.equals(s, s));
    }

    @Test
    public void staticEqualsSimpleExactMatch() {
        assertTrue(PropertyName.equals("foo.bar", "foo.bar"));
        assertFalse(PropertyName.equals("foo.bar", "foo.baz"));
    }

    @Test
    public void staticEqualsWildcardMatchesUntilDot() {
        assertTrue(PropertyName.equals("*", "anything"));
        assertTrue(PropertyName.equals("*", "foo.bar"));
        assertTrue(PropertyName.equals("pre.*", "pre.foo.bar"));
        assertFalse(PropertyName.equals("pre.*", "other.foo"));
    }

    @Test
    public void staticEqualsWildcardSkipsQuotedSegment() {
        // other contains a quoted part; the wildcard should jump to the opening quote
        assertTrue(PropertyName.equals("*", "\"quoted\""));
        assertTrue(PropertyName.equals("*", "abc\"quoted\"def"));
        // after the quote the remaining pattern is empty, therefore it matches
    }

    @Test
    public void staticEqualsBracketWildcardMatchesNumericIndex() {
        assertTrue(PropertyName.equals("[*]", "[0]"));
        assertTrue(PropertyName.equals("[*].name", "[42].name"));
        assertFalse(PropertyName.equals("[*].name", "[x].name"));
    }

    @Test
    public void staticEqualsBracketExactMatch() {
        assertTrue(PropertyName.equals("[12]", "[12]"));
        assertFalse(PropertyName.equals("[12]", "[13]"));
    }

    @Test
    public void staticEqualsComplexPattern() {
        // pattern: foo.*[ * ]."bar".baz
        String pattern = "foo.*[*].\"bar\".baz";
        String matching = "foo.qux[7].\"bar\".baz";
        assertTrue(PropertyName.equals(pattern, matching));

        String nonMatching = "foo.qux[seven].\"bar\".baz";
        assertFalse(PropertyName.equals(pattern, nonMatching));
    }

    /* -------------------------------------------------
     *  Tests for hashCode()
     * ------------------------------------------------- */

    @Test
    public void hashCodeIgnoresCharactersOutsideDelimiters() {
        PropertyName withQuotes = new PropertyName("\"foo\".bar");
        PropertyName withoutQuotes = new PropertyName("foo.bar");
        assertEquals(withQuotes.hashCode(), withoutQuotes.hashCode());
    }

    @Test
    public void hashCodeConsidersDotsAndBracketsOnly() {
        PropertyName pn1 = new PropertyName("a.b[c].d");
        PropertyName pn2 = new PropertyName("x.y[z].w");
        // Both have the same sequence of delimiters: . [ ] .
        assertEquals(pn1.hashCode(), pn2.hashCode());
    }

    @Test
    public void hashCodeDiffersWhenDelimiterSequenceDiffers() {
        PropertyName pn1 = new PropertyName("a.b.c");
        PropertyName pn2 = new PropertyName("a.b[c]");
        assertNotEquals(pn1.hashCode(), pn2.hashCode());
    }

    @Test
    public void hashCodeIsConsistentWithEquals() {
        PropertyName p1 = new PropertyName("*");
        PropertyName p2 = new PropertyName("anything");
        // They are equal according to the wildcard logic
        assertTrue(p1.equals(p2));
        // hashCode contract only requires equal objects to have same hash when they are the same logical name.
        // Since hashCode depends only on delimiters, both have no delimiters → hash 0.
        assertEquals(p1.hashCode(), p2.hashCode());
    }
}
