package io.smallrye.config;

import io.smallrye.config.PropertyName;
import org.junit.Test;
import static org.junit.Assert.*;

public class PropertyName_hashCode_5_STest {

    @Test
    public void testHashCode() {
        // Create PropertyName instances with the same logical name
        PropertyName name1 = PropertyName.of("my.prop");
        PropertyName name2 = PropertyName.of("my.prop");
        // Create a different PropertyName instance
        PropertyName name3 = PropertyName.of("my.other");

        // hashCode must be consistent on repeated calls
        int hash1First = name1.hashCode();
        int hash1Second = name1.hashCode();
        assertEquals("hashCode should be consistent across invocations", hash1First, hash1Second);

        // Equal PropertyName objects must have the same hashCode
        assertEquals("Equal PropertyName instances must have identical hashCodes",
                name1.hashCode(), name2.hashCode());

        // Different PropertyName objects should (very likely) have different hashCodes
        // We don't assert inequality strictly (hash collisions are possible) but we check that they are not equal in this typical case
        assertNotEquals("Different PropertyName instances should have different hashCodes",
                name1.hashCode(), name3.hashCode());
    }
}
