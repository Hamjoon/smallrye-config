package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfig_unwrap_45_STest {

    @Test
    public void testUnwrap() {
        // Build a minimal SmallRyeConfig instance
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();

        // Unwrap to its own concrete type – should return the same instance
        SmallRyeConfig unwrapped = config.unwrap(SmallRyeConfig.class);
        assertSame("unwrap should return the original config instance when the type matches", config, unwrapped);

        // Unwrap to an unrelated type – should throw IllegalArgumentException
        try {
            config.unwrap(String.class);
            fail("Expected IllegalArgumentException when unwrapping to an incompatible type");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }
    }
}
