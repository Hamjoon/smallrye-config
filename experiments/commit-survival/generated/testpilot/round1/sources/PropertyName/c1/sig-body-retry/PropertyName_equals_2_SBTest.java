package io.smallrye.config;

import org.junit.Test;

import static org.junit.Assert.*;

public class PropertyName_equals_2_SBTest {

    @Test
    public void testEquals() {
        // same content – should be true (the implementation does not treat identical
        // references as a special case)
        assertTrue(PropertyName.equals("simple.name", new String("simple.name")));

        // exact match without wildcards
        assertTrue(PropertyName.equals("foo.bar", "foo.bar"));
        assertFalse(PropertyName.equals("foo.bar", "foo.baz"));

        // simple wildcard – matches exactly one segment after the dot
        assertTrue(PropertyName.equals("foo.*", "foo.bar"));
        // the wildcard does NOT consume multiple segments, so this must be false
        assertFalse(PropertyName.equals("foo.*", "foo.bar.baz"));
        assertFalse(PropertyName.equals("foo.*", "foox.bar"));

        // wildcard should NOT match a closing bracket
        assertFalse(PropertyName.equals("foo.*]", "foo.]"));
        assertFalse(PropertyName.equals("foo.*", "foo]"));

        // wildcard with quoted property name – the algorithm skips the quoted part
        assertTrue(PropertyName.equals("foo.*", "foo.\"bar.baz\""));
        assertTrue(PropertyName.equals("foo.*", "foo.\"complex.name\".sub"));

        // indexed wildcard – matches any numeric index
        assertTrue(PropertyName.equals("list[*]", "list[0]"));
        assertTrue(PropertyName.equals("list[*]", "list[12345]"));
        // non‑numeric index should not match the wildcard
        assertFalse(PropertyName.equals("list[*]", "list[abc]"));

        // mismatched brackets – should be false
        assertFalse(PropertyName.equals("array[*]", "array[0].extra"));
        assertFalse(PropertyName.equals("array[*].item", "array.item"));
    }
}
