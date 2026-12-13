package io.smallrye.config;

import io.smallrye.config.PropertyName;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class PropertyNameTest {

    /* ----------------------------------------------------------------------
     * Basic getters and toString
     * ---------------------------------------------------------------------- */
    @Test
    public void testGetNameAndToString() {
        PropertyName pn = new PropertyName("foo.bar");
        assertEquals("foo.bar", pn.getName());
        assertEquals("foo.bar", pn.toString());
    }

    @Test
    public void testFactoryMethod() {
        PropertyName pn = PropertyName.name("my.prop");
        assertNotNull(pn);
        assertEquals("my.prop", pn.getName());
    }

    /* ----------------------------------------------------------------------
     * Equality – simple exact match
     * ---------------------------------------------------------------------- */
    @Test
    public void testExactEquality() {
        PropertyName a = new PropertyName("alpha.beta");
        PropertyName b = new PropertyName("alpha.beta");
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));
        assertTrue(PropertyName.equals("alpha.beta", "alpha.beta"));
        assertTrue(PropertyName.equals("alpha.beta", 0, 11, "alpha.beta", 0, 11));
    }

    @Test
    public void testInequalityDifferentNames() {
        PropertyName a = new PropertyName("alpha.beta");
        PropertyName b = new PropertyName("alpha.gamma");
        assertFalse(a.equals(b));
        assertFalse(PropertyName.equals("alpha.beta", "alpha.gamma"));
    }

    @Test
    public void testEqualsWithNullAndDifferentClass() {
        PropertyName pn = new PropertyName("foo");
        assertFalse(pn.equals(null));
        assertFalse(pn.equals("foo")); // different class
    }

    /* ----------------------------------------------------------------------
     * Wildcard matching on segments
     * ---------------------------------------------------------------------- */
    @Test
    public void testWildcardSegmentMatches() {
        // foo.* should match foo.bar and foo."any.segment"
        assertTrue(PropertyName.equals("foo.*", "foo.bar"));
        assertTrue(PropertyName.equals("foo.bar", "foo.*"));
        assertTrue(PropertyName.equals("foo.*", "foo.\"bar.baz\""));
        assertTrue(PropertyName.equals("foo.\"bar.baz\"", "foo.*"));
    }

    @Test
    public void testWildcardDoesNotMatchEmptyOrEmptyQuotes() {
        // "*" does NOT match empty string or empty quoted string
        assertFalse(PropertyName.equals("*", ""));
        assertFalse(PropertyName.equals("*", "\"\""));
    }

    @Test
    public void testMultipleWildcards() {
        assertTrue(PropertyName.equals("foo.*.baz", "foo.bar.baz"));
        assertTrue(PropertyName.equals("foo.*.*", "foo.bar.baz"));
        assertTrue(PropertyName.equals("*.bar.*", "foo.bar.baz"));
    }

    /* ----------------------------------------------------------------------
     * Indexed property matching (e.g., arrays)
     * ---------------------------------------------------------------------- */
    @Test
    public void testIndexWildcardMatchesNumericIndex() {
        // foo.bar[*] matches any numeric index
        assertTrue(PropertyName.equals("foo.bar[*]", "foo.bar[0]"));
        assertTrue(PropertyName.equals("foo.bar[*]", "foo.bar[123]"));
        assertTrue(PropertyName.equals("foo.bar[0]", "foo.bar[*]"));
    }

    @Test
    public void testIndexWildcardDoesNotMatchNonNumeric() {
        // Non‑numeric index should not be considered a match
        assertFalse(PropertyName.equals("foo.bar[*]", "foo.bar[abc]"));
        assertFalse(PropertyName.equals("foo.bar[abc]", "foo.bar[*]"));
    }

    @Test
    public void testBracketWildcardWithStarInsideName() {
        // The pattern foo[*] should match foo[42] and vice‑versa
        assertTrue(PropertyName.equals("foo[*]", "foo[42]"));
        assertTrue(PropertyName.equals("foo[42]", "foo[*]"));
    }

    /* ----------------------------------------------------------------------
     * Quote handling – quoted segments are treated as a single token
     * ---------------------------------------------------------------------- */
    @Test
    public void testQuotedSegmentIsTreatedAsOneSegment() {
        // The quoted part contains a dot, but it must be treated as a single segment
        assertTrue(PropertyName.equals("foo.\"bar.baz\"", "foo.*"));
        assertTrue(PropertyName.equals("foo.*", "foo.\"bar.baz\""));
    }

    @Test
    public void testQuotesAreIgnoredInHashCode() {
        PropertyName plain = new PropertyName("foo.bar");
        PropertyName quoted = new PropertyName("foo.\"bar\"");
        // buildHashCode only considers '.', '[', ']'; quotes are skipped,
        // therefore both instances should have the same hash code.
        assertEquals(plain.hashCode(), quoted.hashCode());
    }

    @Test
    public void testHashCodeConsidersStructuralCharactersOnly() {
        PropertyName withBrackets = new PropertyName("foo[0].bar");
        PropertyName withoutBrackets = new PropertyName("foo.bar");
        // Both contain a '.' but the first also contains '[' and ']'.
        // The hash codes will differ because '[' and ']' are taken into account.
        assertNotEquals(withBrackets.hashCode(), withoutBrackets.hashCode());
    }

    /* ----------------------------------------------------------------------
     * Region‑based equals overloads
     * ---------------------------------------------------------------------- */
    @Test
    public void testRegionBasedEqualsExactMatch() {
        String name = "config.server.port";
        // compare the whole strings via region overload
        assertTrue(PropertyName.equals(name, 0, name.length(),
                "config.server.port", 0, "config.server.port".length()));
    }

    @Test
    public void testRegionBasedEqualsWithWildcardInRegion() {
        String pattern = "config.*.port";
        String actual = "config.server.port";
        // compare only the region that contains the wildcard
        assertTrue(PropertyName.equals(pattern, 0, pattern.length(),
                actual, 0, actual.length()));
    }

    @Test
    public void testRegionBasedEqualsPartialMismatch() {
        String pattern = "config.*.port";
        String actual = "config.server.host";
        assertFalse(PropertyName.equals(pattern, 0, pattern.length(),
                actual, 0, actual.length()));
    }

    /* ----------------------------------------------------------------------
     * Instance equals delegating to static semantics
     * ---------------------------------------------------------------------- */
    @Test
    public void testInstanceEqualsUsesStaticSemantics() {
        PropertyName pnPattern = PropertyName.name("service.*.url");
        PropertyName pnActual = PropertyName.name("service.my-service.url");
        assertTrue(pnPattern.equals(pnActual));
        assertTrue(pnActual.equals(pnPattern));
    }

    @Test
    public void testInstanceEqualsFailsWhenNoWildcardMatch() {
        PropertyName pnPattern = PropertyName.name("service.*.url");
        PropertyName pnActual = PropertyName.name("service.my-service.host");
        assertFalse(pnPattern.equals(pnActual));
    }
}
