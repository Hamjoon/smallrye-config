package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigSources_negative_3_STest {

    @Test
    public void testNegative() {
        // Create an instance of the class under test
        SmallRyeConfigSources configSources = new SmallRyeConfigSources();

        // Call the (non‑static) method under test
        boolean result = configSources.negative();

        // In a normal environment there are no config sources with a negative ordinal,
        // therefore the method should return false.
        assertFalse("negative() should return false when no negative ordinals are present", result);
    }
}
