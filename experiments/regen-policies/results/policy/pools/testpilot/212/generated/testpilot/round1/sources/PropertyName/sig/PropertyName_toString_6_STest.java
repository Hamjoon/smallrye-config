package io.smallrye.config;

import io.smallrye.config.PropertyName;
import org.junit.Test;
import static org.junit.Assert.*;

public class PropertyName_toString_6_STest {

    @Test
    public void testToString() {
        // Simple dot‑separated name
        PropertyName simple = PropertyName.of("my.prop.name");
        assertEquals("my.prop.name", simple.toString());

        // Name containing hyphens and mixed case
        PropertyName mixed = PropertyName.of("My-Prop-Name");
        assertEquals("My-Prop-Name", mixed.toString());

        // Upper‑case name with underscores
        PropertyName upperUnderscore = PropertyName.of("MY_PROP_NAME");
        assertEquals("MY_PROP_NAME", upperUnderscore.toString());
    }
}
