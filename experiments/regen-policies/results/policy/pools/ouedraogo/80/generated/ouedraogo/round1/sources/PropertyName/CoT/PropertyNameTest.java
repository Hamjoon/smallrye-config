package io.smallrye.config;

import io.smallrye.config.PropertyName;
import org.junit.Test;

import static org.junit.Assert.*;

public class PropertyNameTest {

    /* -------------------------------------------------
     *  Public methods of PropertyName (extracted)
     * -------------------------------------------------
     * 1. PropertyName(String name)
     * 2. String getName()
     * 3. boolean equals(Object o)
     * 4. static boolean equals(String name, String other)
     * 5. int hashCode()
     * 6. String toString()
     * 7. static PropertyName name(String name)
     * ------------------------------------------------- */

    /* -------------------------------------------------
     *  Basic functionality tests
     * ------------------------------------------------- */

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
    public void testFactoryMethodCreatesInstance() {
        PropertyName pn = PropertyName.name("factory.created");
        assertNotNull(pn);
        assertEquals("factory.created", pn.getName());
    }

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
    public void testEqualsSameName() {
        PropertyName pn1 = new PropertyName("a.b");
        PropertyName pn2 = new PropertyName("a.b");
        assertTrue(pn1.equals(pn2));
        assertTrue(pn2.equals(pn1));
    }

    @Test
    public void testEqualsDifferentName() {
        PropertyName pn1 = new PropertyName("a.b");
        PropertyName pn2 = new PropertyName("a.c");
        assertFalse(pn1.equals(pn2));
    }

    @Test
    public void testStaticEqualsSimpleTrue() {
        assertTrue(PropertyName.equals("foo.bar", "foo.bar"));
    }

    @Test
    public void testStaticEqualsSimpleFalse() {
        assertFalse(PropertyName.equals("foo.bar", "foo.baz"));
    }

    @Test
    public void testHashCodeConsistencyWithEquals() {
        PropertyName pn1 = new PropertyName("alpha.beta");
        PropertyName pn2 = new PropertyName("alpha.beta");
        assertEquals(pn1.hashCode(), pn2.hashCode());

        PropertyName pn3 = new PropertyName("alpha.gamma");
        assertNotEquals(pn1.hashCode(), pn3.hashCode());
    }

    /* -------------------------------------------------
     *  Edge case & exception handling tests
     * ------------------------------------------------- */

    @Test
    public void testConstructorWithNullName() {
        PropertyName pn = new PropertyName(null);
        assertNull(pn.getName());
        // equals should handle null safely (it will NPE inside static equals, so we test that it returns false)
        assertFalse(pn.equals(new PropertyName("anything")));
    }

    @Test
    public void testStaticEqualsWithNullArguments() {
        // According to implementation, passing null will cause NPE.
        // We verify that a NullPointerException is thrown.
        try {
            PropertyName.equals(null, "test");
            fail("Expected NullPointerException");
        } catch (NullPointerException expected) {
            // expected
        }

        try {
            PropertyName.equals("test", null);
            fail("Expected NullPointerException");
        } catch (NullPointerException expected) {
            // expected
        }
    }

    @Test
    public void testWildcardStarDoesNotMatchEmptyOrQuotedEmpty() {
        assertFalse(PropertyName.equals("*", ""));
        assertFalse(PropertyName.equals("*", "\"\""));
        // but star matches a normal token
        assertTrue(PropertyName.equals("*", "anything"));
    }

    @Test
    public void testWildcardStarWithBracketAndQuoteSkipping() {
        // pattern: foo.*.bar should match foo."some.value".bar
        assertTrue(PropertyName.equals("foo.*.bar", "foo.\"some.value\".bar"));
        // pattern: foo.* should match foo."any".baz (because * consumes until previous dot)
        assertTrue(PropertyName.equals("foo.*", "foo.\"any\".baz"));
    }

    @Test
    public void testBracketWildcardAndNumericIndexMatching() {
        // pattern with wildcard index: config[*] matches config[0], config[123]
        assertTrue(PropertyName.equals("config[*]", "config[0]"));
        assertTrue(PropertyName.equals("config[*]", "config[123]"));
        // pattern with explicit index: config[5] matches only config[5]
        assertTrue(PropertyName.equals("config[5]", "config[5]"));
        assertFalse(PropertyName.equals("config[5]", "config[6]"));
    }

    @Test
    public void testBracketWildcardWithQuotesInside() {
        // pattern: list[*] should match list["a"] (quotes are ignored for wildcard)
        assertTrue(PropertyName.equals("list[*]", "list[\"a\"]"));
    }

    @Test
    public void testComplexPatternWithMultipleWildcards() {
        // pattern: a.*.c[*].e should match a.x.c[42].e
        assertTrue(PropertyName.equals("a.*.c[*].e", "a.x.c[42].e"));
        // mismatch due to extra segment
        assertFalse(PropertyName.equals("a.*.c[*].e", "a.x.c[42].e.extra"));
    }

    @Test
    public void testHashCodeIgnoresNonStructuralCharacters() {
        PropertyName pn1 = new PropertyName("a.b.c");
        PropertyName pn2 = new PropertyName("a\"quoted\".b.c");
        // quotes are ignored, so hashCodes should be equal
        assertEquals(pn1.hashCode(), pn2.hashCode());
    }

    @Test
    public void testHashCodeConsidersStructuralCharactersOnly() {
        PropertyName pnDot = new PropertyName("a.b");
        PropertyName pnBracket = new PropertyName("a[b]");
        // '.' and '[' ']' are the only characters that affect hashCode
        assertNotEquals(pnDot.hashCode(), pnBracket.hashCode());
    }

    @Test
    public void testEqualsSymmetryWithWildcardAndQuotes() {
        PropertyName pnPattern = new PropertyName("service.*.endpoint");
        PropertyName pnConcrete = new PropertyName("service.\"my.service\".endpoint");
        // The instance equals method uses static equals in both directions
        assertTrue(pnPattern.equals(pnConcrete));
        assertTrue(pnConcrete.equals(pnPattern));
    }

    @Test
    public void testEqualsWhenBothNamesContainWildcardStarAtEnd() {
        PropertyName pn1 = new PropertyName("config.*");
        PropertyName pn2 = new PropertyName("config.*");
        assertTrue(pn1.equals(pn2));
    }

    @Test
    public void testEqualsWhenPatternHasTrailingStarAndOtherHasLongerTail() {
        PropertyName pnPattern = new PropertyName("root.*");
        PropertyName pnOther = new PropertyName("root.sub.part");
        // According to algorithm, star consumes up to previous dot, so this should be true
        assertTrue(pnPattern.equals(pnOther));
    }

    @Test
    public void testEqualsFailsWhenStarCannotConsumeClosingBracket() {
        // pattern: arr[*] should not match arr["]"] (closing bracket inside quotes is illegal for the algorithm)
        assertFalse(PropertyName.equals("arr[*]", "arr[\"]\"]"));
    }

    @Test
    public void testStaticEqualsHandlesComplexQuoteSkipping() {
        // pattern: abc.*.def should match abc."x.y".def
        assertTrue(PropertyName.equals("abc.*.def", "abc.\"x.y\".def"));
        // pattern with two quoted sections
        assertTrue(PropertyName.equals("abc.*.*.def", "abc.\"first.part\".\"second.part\".def"));
    }

    @Test
    public void testHashCodeWithOpenQuoteIgnored() {
        PropertyName pn = new PropertyName("a.\"b.c");
        // The open quote should be ignored, the '.' after the quote is also ignored because we are inside quotes.
        // Therefore hashCode should be same as for "a."
        PropertyName pnReference = new PropertyName("a.");
        assertEquals(pnReference.hashCode(), pn.hashCode());
    }
}
