package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

public class PropertyNameTest {

    /* ----------------------------------------------------------------------
     *  Public API extraction (for reference)
     * ----------------------------------------------------------------------
     *  public PropertyName(String name)
     *  public String getName()
     *  public boolean equals(Object o)
     *  public int hashCode()
     *  public String toString()
     *  public static PropertyName name(String name)
     *
     *  Package‑private static helpers (accessible from same package)
     *  static boolean equals(String name, String other)
     * ---------------------------------------------------------------------- */

    /* -------------------------- Basic usage tests ----------------------- */

    @Test
    public void testConstructorAndGetName() {
        PropertyName pn = new PropertyName("my.property");
        assertEquals("my.property", pn.getName());
    }

    @Test
    public void testToStringReturnsName() {
        PropertyName pn = new PropertyName("some.name");
        assertEquals("some.name", pn.toString());
    }

    @Test
    public void testFactoryMethod() {
        PropertyName pn = PropertyName.name("factory.created");
        assertNotNull(pn);
        assertEquals("factory.created", pn.getName());
    }

    /* -------------------------- Equality basic tests --------------------- */

    @Test
    public void testEqualsSameInstance() {
        PropertyName pn = new PropertyName("same");
        assertTrue(pn.equals(pn));
    }

    @Test
    public void testEqualsSameContent() {
        PropertyName a = new PropertyName("identical");
        PropertyName b = new PropertyName("identical");
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));
    }

    @Test
    public void testEqualsDifferentClass() {
        PropertyName pn = new PropertyName("foo");
        assertFalse(pn.equals("foo"));
    }

    @Test
    public void testEqualsNull() {
        PropertyName pn = new PropertyName("bar");
        assertFalse(pn.equals(null));
    }

    /* -------------------------- Wildcard matching tests ----------------- */

    @Test
    public void testWildcardMatchesAnySegment() {
        PropertyName pattern = new PropertyName("config.*.value");
        PropertyName actual  = new PropertyName("config.database.value");
        assertTrue(pattern.equals(actual));
        assertTrue(actual.equals(pattern));
    }

    @Test
    public void testSingleAsteriskMatchesWholeName() {
        PropertyName any = new PropertyName("*");
        PropertyName specific = new PropertyName("anything.really");
        assertTrue(any.equals(specific));
        assertTrue(specific.equals(any));
    }

    @Test
    public void testWildcardDoesNotMatchEmptyOrQuotedEmpty() {
        PropertyName star = new PropertyName("*");
        PropertyName empty = new PropertyName("");
        PropertyName quotedEmpty = new PropertyName("\"\"");

        // According to the implementation, "*" vs "" or "\"\"" returns false
        assertFalse(star.equals(empty));
        assertFalse(star.equals(quotedEmpty));
        // The reverse direction uses the same logic, also false
        assertFalse(empty.equals(star));
        assertFalse(quotedEmpty.equals(star));
    }

    @Test
    public void testWildcardSkipsQuotedSegment() {
        // quoted segment must be treated as a single unit
        PropertyName pattern = new PropertyName("service.*.endpoint");
        PropertyName actual  = new PropertyName("service.\"my.service\".endpoint");
        assertTrue(pattern.equals(actual));
        assertTrue(actual.equals(pattern));
    }

    /* -------------------------- Array / index matching tests ------------ */

    @Test
    public void testArrayWildcardMatchesAnyNumericIndex() {
        PropertyName pattern = new PropertyName("list[*]");
        PropertyName actual0 = new PropertyName("list[0]");
        PropertyName actual42 = new PropertyName("list[42]");

        assertTrue(pattern.equals(actual0));
        assertTrue(pattern.equals(actual42));
        // reverse direction
        assertTrue(actual0.equals(pattern));
        assertTrue(actual42.equals(pattern));
    }

    @Test
    public void testArrayExactIndexMatchesOnlySameIndex() {
        PropertyName exact = new PropertyName("array[5]");
        PropertyName same  = new PropertyName("array[5]");
        PropertyName other = new PropertyName("array[3]");

        assertTrue(exact.equals(same));
        assertFalse(exact.equals(other));
        assertFalse(other.equals(exact));
    }

    @Test
    public void testArrayWildcardWithQuotedSegment() {
        PropertyName pattern = new PropertyName("config.*[ *].value");
        PropertyName actual  = new PropertyName("config.\"some.key\"[7].value");
        // The pattern contains a '*' before the index wildcard; both should be ignored correctly.
        assertTrue(pattern.equals(actual));
        assertTrue(actual.equals(pattern));
    }

    /* -------------------------- hashCode consistency -------------------- */

    @Test
    public void testHashCodeConsistentWithEquals() {
        PropertyName a = new PropertyName("a.*.c");
        PropertyName b = new PropertyName("a.b.c");
        assertTrue(a.equals(b));
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    public void testHashCodeDifferentForDifferentNames() {
        PropertyName a = new PropertyName("different.one");
        PropertyName b = new PropertyName("different.two");
        // Not required to be different, but very likely.
        if (!a.equals(b)) {
            assertNotEquals(a.hashCode(), b.hashCode());
        }
    }

    /* -------------------------- Direct static equals tests ------------- */

    @Test
    public void testStaticEqualsSimpleMatch() {
        assertTrue(PropertyName.equals("alpha", "alpha"));
    }

    @Test
    public void testStaticEqualsWildcardMatch() {
        assertTrue(PropertyName.equals("env.*", "env.prod"));
        assertTrue(PropertyName.equals("env.*", "env.dev"));
    }

    @Test
    public void testStaticEqualsArrayWildcard() {
        assertTrue(PropertyName.equals("servers[*]", "servers[10]"));
        assertFalse(PropertyName.equals("servers[5]", "servers[6]"));
    }

    @Test
    public void testStaticEqualsQuotedSegment() {
        assertTrue(PropertyName.equals("svc.*", "svc.\"my.service\""));
        assertFalse(PropertyName.equals("svc.*", "svc.unquoted"));
    }

    @Test
    public void testStaticEqualsEdgeEmptyAndQuotedEmpty() {
        assertFalse(PropertyName.equals("*", ""));
        assertFalse(PropertyName.equals("*", "\"\""));
    }

    @Test
    public void testStaticEqualsNullArguments() {
        // The public API never passes null, but the static helper should behave sensibly.
        // Since the implementation dereferences arguments, a NullPointerException is expected.
        try {
            PropertyName.equals(null, "anything");
            fail("Expected NullPointerException for null first argument");
        } catch (NullPointerException expected) {
            // expected
        }

        try {
            PropertyName.equals("anything", null);
            fail("Expected NullPointerException for null second argument");
        } catch (NullPointerException expected) {
            // expected
        }
    }
}
