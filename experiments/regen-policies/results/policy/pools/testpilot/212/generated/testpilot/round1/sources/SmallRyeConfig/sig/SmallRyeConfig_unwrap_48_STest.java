package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfig_unwrap_48_STest {

    @Test
    public void testUnwrap() {
        // Build a SmallRyeConfig instance using the builder.
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();

        // The unwrap method should return the same instance when the requested type matches.
        SmallRyeConfig unwrapped = config.unwrap(SmallRyeConfig.class);
        assertSame("unwrap should return the original config instance for matching type", config, unwrapped);

        // When the requested type does not match, an IllegalArgumentException must be thrown.
        try {
            config.unwrap(String.class);
            fail("Expected IllegalArgumentException when unwrapping to an incompatible type");
        } catch (IllegalArgumentException expected) {
            // Expected path – the exception message should contain the requested type name.
            assertTrue(expected.getMessage().contains(String.class.getName()));
        }
    }
}
