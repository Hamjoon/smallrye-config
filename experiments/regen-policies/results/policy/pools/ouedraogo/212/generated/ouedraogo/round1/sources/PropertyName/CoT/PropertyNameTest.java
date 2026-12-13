package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class PropertyNameTest {

    /* -----------------------------------------------------------------------
     *  List of public methods (including signatures) of PropertyName
     * -----------------------------------------------------------------------
     *
     * 1. public PropertyName(String name)
     * 2. public String getName()
     * 3. public boolean equals(Object o)
     * 4. public static boolean equals(String name, String other)
     * 5. public static boolean equals(String name, int offset, int len,
     *                                 String other, int ooffset, int olen)
     * 6. public int hashCode()
     * 7. public String toString()
     * 8. public static PropertyName name(String name)
     *
     */

    /* -----------------------------------------------------------------------
     *  Basic functionality tests
     * ----------------------------------------------------------------------- */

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
    public void testFactoryMethodName() {
        PropertyName pn = PropertyName.name("factory.created");
        assertNotNull(pn);
        assertEquals("factory.created", pn.getName());
    }

    @Test
    public void testEqualsSameInstance() {
        PropertyName pn = new PropertyName("same.instance");
        assertTrue(pn.equals(pn));
    }

    @Test
    public void testEqualsNull() {
        PropertyName pn = new PropertyName("not.null");
        assertFalse(pn.equals(null));
    }

    @Test
    public void testEqualsDifferentClass() {
        PropertyName pn = new PropertyName("different.class");
        assertFalse(pn.equals("some string"));
    }

    @Test
    public void testEqualsSameName() {
        PropertyName a = new PropertyName("exact.match");
        PropertyName b = new PropertyName("exact.match");
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));
    }

    @Test
    public void testEqualsWildcardSegment() {
        PropertyName pattern = new PropertyName("foo.*");
        PropertyName value = new PropertyName("foo.bar");
        assertTrue(pattern.equals(value));
        assertTrue(value.equals(pattern));
    }

    @Test
    public void testEqualsWildcardMiddleSegment() {
        PropertyName pattern = new PropertyName("foo.*.baz");
        PropertyName value = new PropertyName("foo.bar.baz");
        assertTrue(pattern.equals(value));
        assertTrue(value.equals(pattern));
    }

    @Test
    public void testEqualsWildcardDoesNotMatchMultipleSegments() {
        PropertyName pattern = new PropertyName("foo.*");
        PropertyName value = new PropertyName("foo.bar.baz");
        assertFalse(pattern.equals(value));
        assertFalse(value.equals(pattern));
    }

    @Test
    public void testStaticEqualsSimple() {
        assertTrue(PropertyName.equals("alpha.beta", "alpha.beta"));
        assertFalse(PropertyName.equals("alpha.beta", "alpha.gamma"));
    }

    @Test
    public void testStaticEqualsWithWildcard() {
        assertTrue(PropertyName.equals("config.*", "config.value"));
        assertTrue(PropertyName.equals("config.*.item", "config.section.item"));
    }

    @Test
    public void testStaticEqualsQuotedSegment() {
        // quoted segment should be treated as a single segment
        assertTrue(PropertyName.equals("foo.*", "foo.\"bar.baz\""));
        assertTrue(PropertyName.equals("foo.\"bar.baz\"", "foo.*"));
    }

    @Test
    public void testStaticEqualsIndexedWildcard() {
        // "[*]" matches any numeric index
        assertTrue(PropertyName.equals("list[*]", "list[0]"));
        assertTrue(PropertyName.equals("list[*]", "list[12345]"));
        assertFalse(PropertyName.equals("list[*]", "list[abc]"));
    }

    @Test
    public void testStaticEqualsRegionBased() {
        String name = "foo.bar.baz";
        // compare the region "bar.baz" (offset 4, len 7) with the whole "bar.baz"
        assertTrue(PropertyName.equals(name, 4, 7, "bar.baz", 0, 7));
        // mismatching region
        assertFalse(PropertyName.equals(name, 0, 3, "bar.baz", 0, 7));
    }

    @Test
    public void testHashCodeConsistency() {
        PropertyName a = new PropertyName("consistent.hash");
        PropertyName b = new PropertyName("consistent.hash");
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    public void testHashCodeDifferentNames() {
        PropertyName a = new PropertyName("hash.one");
        PropertyName b = new PropertyName("hash.two");
        // Not required to be different, but very likely
        assertNotEquals(a.hashCode(), b.hashCode());
    }

    /* -----------------------------------------------------------------------
     *  Edge‑case and exception‑handling tests
     * ----------------------------------------------------------------------- */

    @Test
    public void testEmptyStringsDoNotMatchWildcardStar() {
        // According to equalsInternal, "*" does NOT match empty string or "\"\""
        assertFalse(PropertyName.equals("*", ""));
        assertFalse(PropertyName.equals("*", "\"\""));
        // However empty strings match each other
        assertTrue(PropertyName.equals("", ""));
    }

    @Test
    public void testStarDoesNotMatchBracketClose() {
        // When star encounters ']' it must fail
        assertFalse(PropertyName.equals("foo.*", "foo.bar]"));
    }

    @Test
    public void testStarMatchesQuotedStringContainingDots() {
        // The quoted part should be consumed as a whole when a star meets a quote
        assertTrue(PropertyName.equals("service.*", "service.\"sub.service\""));
    }

    @Test
    public void testIndexedWildcardMatchesNumericIndexOnly() {
        assertTrue(PropertyName.equals("array[*]", "array[42]"));
        assertFalse(PropertyName.equals("array[*]", "array[4a]"));
        assertFalse(PropertyName.equals("array[*]", "array[]"));
    }

    @Test
    public void testEqualsWithOffsetsWhenOneSideIsWildcard() {
        String pattern = "config.*.value";
        // compare only the part after "config." (offset 7, len 7 => "*.value")
        assertTrue(PropertyName.equals(pattern, 7, 7, "*.value", 0, 7));
    }

    @Test
    public void testEqualsWithOffsetsMismatchingLengths() {
        assertFalse(PropertyName.equals("abc.def", 0, 3, "abc", 0, 5)); // len exceeds string
    }

    @Test
    public void testEqualsWhenBothStringsAreIdenticalObjectReference() {
        String s = "identical";
        // equalsInternal short‑circuits on reference equality
        assertTrue(PropertyName.equals(s, s));
    }

    @Test
    public void testEqualsWhenNameContainsNoSpecialChars() {
        // Names without '.' '[' or ']' should still be comparable
        assertTrue(PropertyName.equals("plainname", "plainname"));
        assertFalse(PropertyName.equals("plainname", "different"));
    }

    @Test
    public void testHashCodeIgnoresNonStructuralCharacters() {
        // Dots, brackets are the only characters that influence the hash
        PropertyName a = new PropertyName("a.b[c]");
        PropertyName b = new PropertyName("ab[c]");
        // Both have the same structural characters ('.' and '[' and ']')
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    public void testEqualsWhenQuotesAreOpenAndClosed() {
        // Ensure that quotes are correctly skipped in hash calculation and matching
        PropertyName quoted = new PropertyName("foo.\"bar.baz\"");
        PropertyName unquoted = new PropertyName("foo.bar.baz");
        // The quoted version does NOT match the unquoted version because the dot is inside quotes
        assertFalse(quoted.equals(unquoted));
        assertFalse(unquoted.equals(quoted));
    }

    @Test
    public void testEqualsWildcardAgainstQuotedEmptyString() {
        // "*" should not match an empty quoted string "\"\""
        assertFalse(PropertyName.equals("*", "\"\""));
    }

    @Test
    public void testEqualsWithComplexMixedPattern() {
        // Complex pattern mixing quotes, wildcards and indexed parts
        String pattern = "svc.\"my.service\".*[ * ]";
        // Normalising spaces is not part of the algorithm; use a realistic pattern
        String actual = "svc.\"my.service\".endpoint[12]";
        // The pattern above is not a valid syntax for the current implementation,
        // but we can test a realistic mixed case:
        String realisticPattern = "svc.\"my.service\".*[ * ]".replace(" ", ""); // "svc.\"my.service\".*[*]"
        String realisticActual = "svc.\"my.service\".endpoint[12]";
        assertTrue(PropertyName.equals(realisticPattern, realisticActual));
    }

    /* -----------------------------------------------------------------------
     *  Additional sanity checks for toString and factory method
     * ----------------------------------------------------------------------- */

    @Test
    public void testToStringEqualsGetName() {
        PropertyName pn = new PropertyName("sample.name");
        assertEquals(pn.getName(), pn.toString());
    }

    @Test
    public void testFactoryMethodEqualsBehaviour() {
        PropertyName a = PropertyName.name("factory.test");
        PropertyName b = new PropertyName("factory.test");
        assertTrue(a.equals(b));
        assertEquals(a.hashCode(), b.hashCode());
    }
}
