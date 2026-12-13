package io.smallrye.config;

import io.smallrye.config.PropertyName;
import org.junit.Test;
import static org.junit.Assert.*;

public class PropertyName_name_7_STest {

    @Test
    public void testName() {
        // Normal usage – a non‑null name should produce a non‑null PropertyName
        PropertyName pn = PropertyName.name("my.prop");
        assertNotNull("PropertyName should not be null for a valid input", pn);
        // The default string representation of PropertyName is the original name
        assertEquals("The PropertyName string representation should match the input", "my.prop", pn.toString());

        // Edge case – passing null should result in a NullPointerException
        try {
            PropertyName.name(null);
            fail("Expected NullPointerException when passing null to PropertyName.name");
        } catch (NullPointerException expected) {
            // Expected exception – test passes
        }
    }
}
