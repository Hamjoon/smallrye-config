package io.smallrye.config;

import io.smallrye.config.PropertyName;
import org.junit.Test;
import static org.junit.Assert.*;

public class PropertyName_equals_2_SBTest {

    @Test
    public void testEquals() {
        // identical reference – should be true
        String sameRef = "simple";
        assertTrue(PropertyName.equals(sameRef, sameRef));

        // equal content but different objects – should be true
        assertTrue(PropertyName.equals(new String("simple"), new String("simple")));

        // simple wildcard matching
        assertTrue(PropertyName.equals("my.*.value", "my.foo.value"));
        assertFalse(PropertyName.equals("my.*.value", "my.foo.bar"));

        // wildcard must not match a closing bracket
        assertFalse(PropertyName.equals("my.*", "my]"));

        // wildcard for any indexed element
        assertTrue(PropertyName.equals("my[*]", "my[123]"));

        // numeric index is treated as a wildcard (any numeric value matches)
        assertTrue(PropertyName.equals("my[0]", "my[456]"));
        // non‑numeric index should not match the numeric‑wildcard pattern
        assertFalse(PropertyName.equals("my[0]", "my[abc]"));

        // quoted property handling – wildcard skips quoted segment
        assertTrue(PropertyName.equals("my.*", "my.\"foo.bar\""));
        assertTrue(PropertyName.equals("my.*.end", "my.\"foo.bar\".end"));
        // quoted segment does not satisfy the pattern
        assertFalse(PropertyName.equals("my.*.end", "my.\"foo\".different"));

        // multiple wildcards in a pattern
        assertTrue(PropertyName.equals("a.*.c.*", "a.b.c.d"));
        // extra segments beyond the pattern should cause a mismatch
        assertFalse(PropertyName.equals("a.*.c", "a.b.c.d"));
    }
}
