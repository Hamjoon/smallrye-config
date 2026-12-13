package io.smallrye.config;

import io.smallrye.config.PropertyName;
import org.junit.Test;
import static org.junit.Assert.*;

public class PropertyName_name_6_STest {

    @Test
    public void testName() {
        // Normal, non‑null name
        String input = "my.prop";
        PropertyName pn = PropertyName.name(input);
        assertNotNull("PropertyName should not be null for a valid input", pn);
        // The PropertyName should expose the original string via toString()
        assertEquals("PropertyName.toString() should return the original name", input, pn.toString());
        // Equality: two instances created from the same string should be equal
        PropertyName pn2 = PropertyName.name(input);
        assertEquals("Two PropertyName instances with the same name should be equal", pn, pn2);

        // Null name should result in an IllegalArgumentException (as per current implementation)
        try {
            PropertyName.name(null);
            fail("Calling PropertyName.name(null) should throw IllegalArgumentException");
        } catch (IllegalArgumentException expected) {
            // Expected exception – test passes
        }
    }
}
