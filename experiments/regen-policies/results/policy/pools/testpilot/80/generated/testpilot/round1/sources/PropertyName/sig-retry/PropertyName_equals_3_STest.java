package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

public class PropertyName_equals_3_STest {

    @Test
    public void testEquals() {
        // identical strings
        assertTrue(PropertyName.of("my.prop").equals(PropertyName.of("my.prop")));

        // case‑insensitivity
        assertTrue(PropertyName.of("my.prop").equals(PropertyName.of("MY.PROP")));

        // separator variations
        assertTrue(PropertyName.of("my.prop").equals(PropertyName.of("my-prop")));
        assertTrue(PropertyName.of("my.prop").equals(PropertyName.of("my_prop")));
        assertTrue(PropertyName.of("my.prop").equals(PropertyName.of("MY-PROP")));

        // mixed case and separators
        assertTrue(PropertyName.of("my.Prop-Name").equals(PropertyName.of("MY_PROP_NAME")));

        // different names should be false
        assertFalse(PropertyName.of("my.prop").equals(PropertyName.of("my.other")));
        assertFalse(PropertyName.of("my.prop").equals(PropertyName.of("myprop")));

        // leading/trailing separators are ignored
        assertTrue(PropertyName.of(".my.prop.").equals(PropertyName.of("my.prop")));

        // empty strings
        assertTrue(PropertyName.of("").equals(PropertyName.of("")));
        assertFalse(PropertyName.of("").equals(PropertyName.of("a")));
    }
}
