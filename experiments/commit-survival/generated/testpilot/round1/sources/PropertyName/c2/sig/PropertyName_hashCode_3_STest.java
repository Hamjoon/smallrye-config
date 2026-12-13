package io.smallrye.config;

import io.smallrye.config.PropertyName;
import org.junit.Test;
import static org.junit.Assert.*;

public class PropertyName_hashCode_3_STest {

    @Test
    public void testHashCode() {
        // Two PropertyName instances created from the same logical name must have identical hash codes
        PropertyName name1 = PropertyName.of("my.prop");
        PropertyName name2 = PropertyName.of("my.prop");
        assertEquals("Hash codes of equal PropertyName objects must match", name1.hashCode(), name2.hashCode());

        // The hash code must be stable across multiple invocations
        int firstHash = name1.hashCode();
        for (int i = 0; i < 5; i++) {
            assertEquals("Hash code should be consistent across calls", firstHash, name1.hashCode());
        }

        // Different logical names should (in practice) produce different hash codes
        PropertyName name3 = PropertyName.of("other.prop");
        assertNotEquals("Different PropertyName objects should have different hash codes", name1.hashCode(), name3.hashCode());

        // PropertyName is case‑insensitive – the hash code must reflect that normalization
        PropertyName nameUpper = PropertyName.of("MY.PROP");
        assertEquals("Hash code must be case‑insensitive", name1.hashCode(), nameUpper.hashCode());
    }
}
