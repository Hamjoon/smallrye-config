package io.smallrye.config;

import io.smallrye.config.PropertyName;
import org.junit.Test;
import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link PropertyName#toString()}.
 */
public class PropertyName_toString_6_SBUTest {

    @Test
    public void testToString() {
        // regular non‑empty name
        String regularName = "my.property.name";
        PropertyName regular = PropertyName.of(regularName);
        assertEquals("toString() should return the original name", regularName, regular.toString());

        // empty name – edge case
        String emptyName = "";
        PropertyName empty = PropertyName.of(emptyName);
        assertEquals("toString() should correctly handle empty strings", emptyName, empty.toString());
    }
}
