package io.smallrye.config;

import io.smallrye.config.PropertyName;
import org.junit.Test;
import static org.junit.Assert.*;

public class PropertyName_hashCode_3_STest {

    @Test
    public void testHashCode() {
        // Create PropertyName instances with the same logical name
        PropertyName nameA1 = new PropertyName("my.service.timeout");
        PropertyName nameA2 = new PropertyName("my.service.timeout");

        // Create a PropertyName instance with a different logical name
        PropertyName nameB = new PropertyName("my.service.retries");

        // hashCode must be consistent across multiple invocations
        int firstHash = nameA1.hashCode();
        assertEquals("hashCode should be stable across calls", firstHash, nameA1.hashCode());

        // Equal PropertyName objects must have identical hashCodes
        assertEquals("Equal PropertyName instances should have the same hashCode",
                nameA1.hashCode(), nameA2.hashCode());

        // Different PropertyName objects should (very likely) have different hashCodes
        // This is not a strict requirement of the contract, but it is the expected behaviour
        // for the current implementation and helps catch regressions.
        assertNotEquals("Different PropertyName instances should have different hashCodes",
                nameA1.hashCode(), nameB.hashCode());
    }
}
