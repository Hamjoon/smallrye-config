package io.smallrye.config;

import io.smallrye.config.PropertyName;
import org.junit.Test;
import static org.junit.Assert.*;

public class PropertyName_toString_5_SBTest {

    @Test
    public void testToString() {
        // Simple property name
        PropertyName simple = PropertyName.of("my.prop");
        assertEquals("my.prop", simple.toString());

        // Empty property name
        PropertyName empty = PropertyName.of("");
        assertEquals("", empty.toString());

        // Property name with mixed characters
        PropertyName complex = PropertyName.of("complex-name_123");
        assertEquals("complex-name_123", complex.toString());
    }
}
