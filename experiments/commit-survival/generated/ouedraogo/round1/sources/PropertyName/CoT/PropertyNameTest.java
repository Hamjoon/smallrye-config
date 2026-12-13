package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * JUnit‑4 test suite for {@link PropertyName}.
 *
 * The tests are organised as follows:
 * <ul>
 *   <li>Listing of the public (and package‑private static) methods.</li>
 *   <li>Basic functional tests for each public method.</li>
 *   <li>Edge‑case and exception tests that exercise the different branches of the
 *       {@code equals(String, String)} implementation and the {@code hashCode()} logic.</li>
 *   <li>Utility method {@code expectedHash(String)} that reproduces the algorithm used in
 *       {@link PropertyName#hashCode()} so that the expected value can be asserted.</li>
 * </ul>
 */
public class PropertyNameTest {

    /* ----------------------------------------------------------------------
     *  1. List of public (and package‑private static) methods in PropertyName
     * ----------------------------------------------------------------------
     *
     *  public PropertyName(String name)
     *  public boolean equals(Object o)
     *  public int hashCode()
     *
     *  // package‑private (visible to this test because it is in the same package)
     *  static boolean equals(String name, String other)
     */

    /* ----------------------------------------------------------------------
     *  2. Basic functional tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testConstructorAndReflexiveEquals() {
        PropertyName p = new PropertyName("some.name");
        assertTrue("An instance must be equal to itself", p.equals(p));
    }

    @Test
    public void testSymmetricEquals() {
        PropertyName p1 = new PropertyName("foo.bar");
        PropertyName p2 = new PropertyName("foo.bar");
        assertTrue(p1.equals(p2));
        assertTrue(p2.equals(p1));
    }

    @Test
    public void testEqualsWithNull() {
        PropertyName p = new PropertyName("anything");
        assertFalse(p.equals(null));
    }

    @Test
    public void testEqualsWithDifferentClass() {
        PropertyName p = new PropertyName("something");
        assertFalse(p.equals("something"));
    }

    @Test
    public void testExactMatchEquals() {
        PropertyName p1 = new PropertyName("alpha.beta");
        PropertyName p2 = new PropertyName("alpha.beta");
        assertTrue(p1.equals(p2));
    }

    @Test
    public void testDifferentNamesEquals() {
        PropertyName p1 = new PropertyName("alpha.beta");
        PropertyName p2 = new PropertyName("alpha.gamma");
        assertFalse(p1.equals(p2));
    }

    @Test
    public void testWildcardMatchesSingleSegment() {
        PropertyName pattern = new PropertyName("config.*");
        PropertyName target = new PropertyName("config.value");
        assertTrue(pattern.equals(target));
    }

    @Test
    public void testWildcardMatchesMultipleSegments() {
        PropertyName pattern = new PropertyName("config.*");
        PropertyName target = new PropertyName("config.sub.section.value");
        assertTrue(pattern.equals(target));
    }

    @Test
    public void testWildcardDoesNotMatchWhenPrefixDiffers() {
        PropertyName pattern = new PropertyName("config.*");
        PropertyName target = new PropertyName("other.config");
        assertFalse(pattern.equals(target));
    }

    @Test
    public void testBracketWildcardNumericMatch() {
        PropertyName pattern = new PropertyName("list[*]");
        PropertyName target = new PropertyName("list[12345]");
        assertTrue(pattern.equals(target));
    }

    @Test
    public void testBracketWildcardNonNumericDoesNotMatch() {
        PropertyName pattern = new PropertyName("list[*]");
        PropertyName target = new PropertyName("list[abc]");
        assertFalse(pattern.equals(target));
    }

    @Test
    public void testExactBracketIndexMatch() {
        PropertyName pattern = new PropertyName("list[2]");
        PropertyName target = new PropertyName("list[2]");
        assertTrue(pattern.equals(target));
    }

    @Test
    public void testExactBracketIndexMismatch() {
        PropertyName pattern = new PropertyName("list[2]");
        PropertyName target = new PropertyName("list[3]");
        assertFalse(pattern.equals(target));
    }

    @Test
    public void testBracketWildcardWithStarAndClosingBracket() {
        // This exercises the special case where both pattern and target have "[*]" before the closing ']'
        PropertyName pattern = new PropertyName("map[*]");
        PropertyName target = new PropertyName("map[*]");
        assertTrue(pattern.equals(target));
    }

    @Test
    public void testHashCodeWithNoDelimiters() {
        PropertyName p = new PropertyName("plainName");
        // No '.' '[' ']' characters → hash should be 0
        assertEquals(0, p.hashCode());
    }

    @Test
    public void testHashCodeWithDelimitersOnly() {
        PropertyName p = new PropertyName(".[]");
        int expected = expectedHash(".[]");
        assertEquals(expected, p.hashCode());
    }

    @Test
    public void testHashCodeWithMixedContent() {
        PropertyName p = new PropertyName("a.b[c].d");
        int expected = expectedHash("a.b[c].d");
        assertEquals(expected, p.hashCode());
    }

    @Test
    public void testHashCodeIgnoresQuotes() {
        PropertyName p = new PropertyName("a.\"b.c\"[d]");
        int expected = expectedHash("a.\"b.c\"[d]");
        assertEquals(expected, p.hashCode());
    }

    /* ----------------------------------------------------------------------
     *  3. Edge‑case / exception tests
     * ---------------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void testEqualsThrowsWhenThisNameIsNull() {
        PropertyName pNull = new PropertyName(null);
        PropertyName other = new PropertyName("something");
        // The call should trigger a NPE inside PropertyName.equals(String,String)
        pNull.equals(other);
    }

    @Test(expected = NullPointerException.class)
    public void testEqualsThrowsWhenOtherNameIsNull() {
        PropertyName p = new PropertyName("something");
        PropertyName otherNull = new PropertyName(null);
        p.equals(otherNull);
    }

    @Test(expected = NullPointerException.class)
    public void testHashCodeThrowsWhenNameIsNull() {
        PropertyName p = new PropertyName(null);
        p.hashCode(); // NPE expected because name.length() will be called
    }

    @Test
    public void testStaticEqualsHandlesSameReference() {
        String s = "identical";
        assertTrue(PropertyName.equals(s, s));
    }

    @Test
    public void testStaticEqualsHandlesStarBeforeQuote() {
        // Pattern: *"foo.bar"
        // Target:  "foo.bar"
        String pattern = "*\"foo.bar\"";
        String target = "\"foo.bar\"";
        assertTrue(PropertyName.equals(pattern, target));
    }

    @Test
    public void testStaticEqualsStarBeforeQuoteWithLeadingDot() {
        // Pattern: *"foo.bar"
        // Target:  "prefix.\"foo.bar\""
        String pattern = "*\"foo.bar\"";
        String target = "prefix.\"foo.bar\"";
        // The algorithm should skip back to the opening quote because a dot precedes it
        assertTrue(PropertyName.equals(pattern, target));
    }

    @Test
    public void testStaticEqualsStarBeforeQuoteWithoutLeadingDotFails() {
        // Pattern: *"foo.bar"
        // Target:  "prefix\"foo.bar\""
        String pattern = "*\"foo.bar\"";
        String target = "prefix\"foo.bar\"";
        // No dot before the opening quote → the star does NOT skip the quote block
        assertFalse(PropertyName.equals(pattern, target));
    }

    /* ----------------------------------------------------------------------
     *  4. Helper to compute expected hash code (mirrors PropertyName#hashCode)
     * ---------------------------------------------------------------------- */
    private static int expectedHash(String name) {
        int h = 0;
        boolean quotesOpen = false;
        for (int i = 0; i < name.length(); i++) {
            char c = name.charAt(i);
            if (quotesOpen) {
                if (c == '"') {
                    quotesOpen = false;
                }
                continue;
            } else if (c == '"') {
                quotesOpen = true;
                continue;
            } else if (c != '.' && c != '[' && c != ']') {
                continue;
            }
            h = 31 * h + c;
        }
        return h;
    }
}
