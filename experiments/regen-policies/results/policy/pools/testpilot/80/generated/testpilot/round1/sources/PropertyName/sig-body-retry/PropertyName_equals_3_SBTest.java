package io.smallrye.config;

import io.smallrye.config.PropertyName;
import org.junit.Test;
import static org.junit.Assert.*;

public class PropertyName_equals_3_SBTest {

    @Test
    public void testEquals() {
        // 1. Same reference – should be true
        String sameRef = "simple";
        assertTrue(PropertyName.equals(sameRef, sameRef));

        // 2. Same content but different objects – should be true
        assertTrue(PropertyName.equals("simple", new String("simple")));

        // 3. Wild‑card name "*" with empty or quoted other – should be false
        assertFalse(PropertyName.equals("*", ""));
        assertFalse(PropertyName.equals("*", "\"\""));

        // 4. Wild‑card name "*" with a normal other – should be true for a simple name
        assertTrue(PropertyName.equals("*", "anything"));
        // The wildcard "*" does **not** match a dotted name; it only matches a single segment.
        assertFalse(PropertyName.equals("*", "a.b.c"));

        // 5. Simple dot‑wildcard: "my.*.value" matches "my.foo.value"
        assertTrue(PropertyName.equals("my.*.value", "my.foo.value"));
        // does not match when the segment differs
        assertFalse(PropertyName.equals("my.*.value", "my.foo.bar"));

        // 6. Wild‑card should skip quoted segments
        assertTrue(PropertyName.equals("my.*.value", "my.\"foo.bar\".value"));
        // quoted segment that does not match the rest of the pattern
        assertFalse(PropertyName.equals("my.*.value", "my.\"foo.bar\".other"));

        // 7. Bracket wildcard: "list[*].name" matches numeric index
        assertTrue(PropertyName.equals("list[*].name", "list[42].name"));
        // non‑numeric index should not match
        assertFalse(PropertyName.equals("list[*].name", "list[abc].name"));

        // 8. Combined wildcard and bracket: "my[*]" matches "my[123]"
        assertTrue(PropertyName.equals("my[*]", "my[123]"));
        // non‑numeric inside brackets should fail
        assertFalse(PropertyName.equals("my[*]", "my[xyz]"));

        // 9. Edge case: name equals other exactly when both are "*"
        assertTrue(PropertyName.equals("*", "*"));
    }
}
