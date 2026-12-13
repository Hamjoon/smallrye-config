package io.smallrye.config;

import org.junit.Test;

import static org.junit.Assert.*;

public class PropertyName_equals_2_STest {

    @Test
    public void testEqualsPositiveCases() {
        // Positive cases – different separators and case variations should be considered equal
        assertTrue(PropertyName.of("my.prop").equals(PropertyName.of("my.prop")));
        assertTrue(PropertyName.of("my.prop").equals(PropertyName.of("my-prop")));
        assertTrue(PropertyName.of("my.prop").equals(PropertyName.of("my_prop")));
        assertTrue(PropertyName.of("my-prop").equals(PropertyName.of("my_prop")));
        assertTrue(PropertyName.of("my.prop").equals(PropertyName.of("MY.PROP")));
        assertTrue(PropertyName.of("my-prop").equals(PropertyName.of("MY_PROP")));
        assertTrue(PropertyName.of("my_prop").equals(PropertyName.of("MY-PROP")));
    }

    @Test
    public void testEqualsNegativeCases() {
        // Negative cases – different logical names should not be equal
        assertFalse(PropertyName.of("my.prop").equals(PropertyName.of("my.prop2")));
        assertFalse(PropertyName.of("my.prop").equals(PropertyName.of("myprop")));
        assertFalse(PropertyName.of("my.prop").equals(PropertyName.of("my.prop.extra")));
        assertFalse(PropertyName.of("my.prop").equals(PropertyName.of("my-prop-")));

        // Comparisons with null should be false
        assertFalse(PropertyName.of("my.prop").equals(null));

        // PropertyName.of(null) is expected to throw a NullPointerException
        try {
            PropertyName.of(null);
            fail("PropertyName.of(null) should have thrown NullPointerException");
        } catch (NullPointerException expected) {
            // expected
        }
    }
}
