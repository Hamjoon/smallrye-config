package io.smallrye.config;

import io.smallrye.config.PropertyName;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class PropertyNameTest {

    /* ----------------------------------------------------------------------
     * Basic getters / toString / factory
     * ---------------------------------------------------------------------- */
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

    /* ----------------------------------------------------------------------
     * Equality – reference equality shortcut
     * ---------------------------------------------------------------------- */
    @Test
    public void testStaticEqualsReferenceEquality() {
        String s = "sameReference";
        // same object reference -> should be true without calling .equals()
        assertTrue(PropertyName.equals(s, s));
    }

    /* ----------------------------------------------------------------------
     * Equality – special wildcard rule with empty / quoted empty strings
     * ---------------------------------------------------------------------- */
    @Test
    public void testWildcardSpecialCases() {
        // name = "*", other = ""  -> false
        assertFalse(PropertyName.equals("*", ""));
        // name = "*", other = "\"\""  -> false (quoted empty string)
        assertFalse(PropertyName.equals("*", "\"\""));
        // name = "*", other = "anything" -> should fall through to normal matching and succeed
        assertTrue(PropertyName.equals("*", "anything"));
    }

    /* ----------------------------------------------------------------------
     * Equality – simple exact match and mismatches
     * ---------------------------------------------------------------------- */
    @Test
    public void testExactMatchAndMismatch() {
        assertTrue(PropertyName.equals("simple", "simple"));
        assertFalse(PropertyName.equals("simple", "different"));
        // different length, same prefix
        assertFalse(PropertyName.equals("prefix", "prefixExtra"));
    }

    /* ----------------------------------------------------------------------
     * Equality – wildcard skipping over quoted strings
     * ---------------------------------------------------------------------- */
    @Test
    public void testWildcardSkipsQuotedSection() {
        // name contains a wildcard before a quoted part that itself contains a dot
        String name = "a.*.c";
        String other = "a.\"b.d\".c";
        assertTrue(PropertyName.equals(name, other));
    }

    @Test
    public void testWildcardSkipsMultipleDotSegments() {
        // Wildcard should consume any number of dot‑separated segments
        String name = "root.*.leaf";
        String other = "root.one.two.three.leaf";
        assertTrue(PropertyName.equals(name, other));
    }

    @Test
    public void testWildcardFailsWhenEncounteringClosingBracket() {
        // According to the algorithm, a wildcard must not match a ']'
        String name = "arr.*";
        String other = "arr]";
        assertFalse(PropertyName.equals(name, other));
    }

    /* ----------------------------------------------------------------------
     * Equality – indexed wildcard "[*]" matching numeric index
     * ---------------------------------------------------------------------- */
    @Test
    public void testIndexedWildcardMatchesNumericIndex() {
        String name = "list[*]";
        String other = "list[12345]";
        assertTrue(PropertyName.equals(name, other));
    }

    @Test
    public void testIndexedWildcardRejectsNonNumericIndex() {
        String name = "list[*]";
        String other = "list[abc]";
        assertFalse(PropertyName.equals(name, other));
    }

    @Test
    public void testIndexedWildcardWithAdditionalSuffix() {
        // name: "map[*].value" should match "map[42].value"
        String name = "map[*].value";
        String other = "map[42].value";
        assertTrue(PropertyName.equals(name, other));
    }

    @Test
    public void testIndexedWildcardFailsWhenBracketMismatched() {
        // Missing closing bracket in the other string
        String name = "array[*]";
        String other = "array[12";
        assertFalse(PropertyName.equals(name, other));
    }

    /* ----------------------------------------------------------------------
     * Equality – PropertyName instance equals (delegates to static equals)
     * ---------------------------------------------------------------------- */
    @Test
    public void testPropertyNameEquals() {
        PropertyName pn1 = new PropertyName("config.item");
        PropertyName pn2 = new PropertyName("config.item");
        PropertyName pn3 = new PropertyName("config.*");
        PropertyName pn4 = new PropertyName("config.specific");

        // same content
        assertTrue(pn1.equals(pn2));
        assertTrue(pn2.equals(pn1));

        // wildcard match (config.* matches config.specific)
        assertTrue(pn3.equals(pn4));
        assertTrue(pn4.equals(pn3));

        // reflexive, symmetric, null and different class checks
        assertTrue(pn1.equals(pn1));
        assertFalse(pn1.equals(null));
        assertFalse(pn1.equals("not a PropertyName"));
    }

    /* ----------------------------------------------------------------------
     * hashCode – verify that only structural characters are considered
     * ---------------------------------------------------------------------- */
    @Test
    public void testHashCodeIgnoresNonStructuralCharacters() {
        // Name contains letters, dots, brackets and quotes.
        // Only '.', '[', ']' that are *outside* quotes affect the hash.
        String name = "a.b[\"c.d\"].e";
        PropertyName pn = new PropertyName(name);

        // Manually compute expected hash using the same algorithm
        int expected = 0;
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
            expected = 31 * expected + c;
        }

        assertEquals(expected, pn.hashCode());
    }

    @Test
    public void testHashCodeConsistencyWithEquals() {
        PropertyName pnA = new PropertyName("service.*");
        PropertyName pnB = new PropertyName("service.specific");

        // They are equal according to the matching rules
        assertTrue(pnA.equals(pnB));

        // Contract: equal objects must have same hashCode
        assertEquals(pnA.hashCode(), pnB.hashCode());
    }

    /* ----------------------------------------------------------------------
     * Edge Cases – empty string and quoted empty string handling
     * ---------------------------------------------------------------------- */
    @Test
    public void testEmptyAndQuotedEmptyNames() {
        PropertyName empty = new PropertyName("");
        PropertyName quotedEmpty = new PropertyName("\"\"");

        // Empty name matches empty name
        assertTrue(empty.equals(new PropertyName("")));
        // Quoted empty matches quoted empty
        assertTrue(quotedEmpty.equals(new PropertyName("\"\"")));

        // Empty does NOT match quoted empty (wildcard rule in static equals)
        assertFalse(PropertyName.equals("", "\"\""));
        assertFalse(PropertyName.equals("\"\"", ""));
    }
}
