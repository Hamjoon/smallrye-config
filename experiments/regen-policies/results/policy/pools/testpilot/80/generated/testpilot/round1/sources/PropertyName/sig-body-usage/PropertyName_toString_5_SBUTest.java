package io.smallrye.config;

import io.smallrye.config.PropertyName;
import org.junit.Test;
import static org.junit.Assert.*;

public class PropertyName_toString_5_SBUTest {

    @Test
    public void testToString() {
        // Simple property name
        PropertyName simple = PropertyName.of("my.prop");
        assertEquals("my.prop", simple.toString());

        // Property name containing hyphens and underscores
        PropertyName complex = PropertyName.of("my-config_value");
        assertEquals("my-config_value", complex.toString());

        // Empty property name (edge case)
        PropertyName empty = PropertyName.of("");
        assertEquals("", empty.toString());
    }
}
