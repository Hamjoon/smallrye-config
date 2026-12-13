package io.smallrye.config;

import io.smallrye.config.PropertyName;
import org.junit.Test;

import static org.junit.Assert.*;

public class PropertyName_equals_2_SBTest {

    @Test
    public void testEquals() {
        // same reference – should be true without any processing
        String same = "simple.name";
        assertTrue(PropertyName.equals(same, same));

        // exact match without wildcards
        assertTrue(PropertyName.equals("foo.bar", "foo.bar"));
        assertFalse(PropertyName.equals("foo.bar", "foo.baz"));

        // simple wildcard – matches any suffix after the dot
        assertTrue(PropertyName.equals("foo.*", "foo.bar"));
        assertTrue(PropertyName.equals("foo.*", "foo.bar.baz"));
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

        // combination of wildcard and indexed wildcard
        assertTrue(PropertyName.equals("config.*[\"*\"]", "config.some[\"value\"].prop"));
        // the above pattern contains a quoted wildcard; ensure it still matches
        assertTrue(PropertyName.equals("config.*[\"*\"]", "config.any[\"anything\"].prop"));

        // mismatched brackets – should be false
        assertFalse(PropertyName.equals("array[*]", "array[0].extra"));
        assertFalse(PropertyName.equals("array[*].item", "array.item"));
    }
}
