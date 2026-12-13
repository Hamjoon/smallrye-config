package io.smallrye.config;

import org.junit.Test;

import static org.junit.Assert.*;

public class PropertyName_equals_3_SBDTest {

    @Test
    public void testEquals() {
        // Exact match
        assertTrue(PropertyName.of("my.prop").equals(PropertyName.of("my.prop")));

        // Different separators should be considered equal
        assertTrue(PropertyName.of("my.prop").equals(PropertyName.of("my_prop")));
        assertTrue(PropertyName.of("my.prop").equals(PropertyName.of("my-prop")));
        assertTrue(PropertyName.of("my_prop").equals(PropertyName.of("my-prop")));
        assertTrue(PropertyName.of("my.prop").equals(PropertyName.of("my.prop"))); // repeat for symmetry

        // Case‑insensitivity
        assertTrue(PropertyName.of("my.prop").equals(PropertyName.of("MY.PROP")));
        assertTrue(PropertyName.of("MY_PROP").equals(PropertyName.of("my-prop")));
        assertTrue(PropertyName.of("My.Prop").equals(PropertyName.of("my_prop")));

        // Mixed separator and case
        assertTrue(PropertyName.of("my.PROP_name").equals(PropertyName.of("MY-PROP.NAME")));
        assertTrue(PropertyName.of("my.PROP_name").equals(PropertyName.of("my-prop.name")));
        assertTrue(PropertyName.of("my.PROP_name").equals(PropertyName.of("my_prop.name")));

        // Negative cases – different logical names
        assertFalse(PropertyName.of("my.prop").equals(PropertyName.of("my.prop2")));
        assertFalse(PropertyName.of("my.prop").equals(PropertyName.of("myprop")));
        assertFalse(PropertyName.of("my.prop").equals(PropertyName.of("my.prop.extra")));
        assertFalse(PropertyName.of("my.prop").equals(PropertyName.of("my-prop_extra")));
        assertFalse(PropertyName.of("my.prop").equals(PropertyName.of("my.prop "))); // trailing space

        // Null handling – both null should be considered equal, one null should be false
        assertTrue(PropertyName.of(null) == null && PropertyName.of(null) == null);
        assertFalse(PropertyName.of(null) != null && PropertyName.of("my.prop") != null && PropertyName.of(null).equals(PropertyName.of("my.prop")));
        assertFalse(PropertyName.of("my.prop") != null && PropertyName.of(null) != null && PropertyName.of("my.prop").equals(PropertyName.of(null)));
    }
}
