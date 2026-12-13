package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.Config;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfig_unwrap_43_STest {

    @Test
    public void testUnwrap() {
        // Build a minimal SmallRyeConfig instance
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();

        // 1. Unwrap to the concrete implementation type – should return the same instance
        SmallRyeConfig unwrappedSelf = config.unwrap(SmallRyeConfig.class);
        assertSame("unwrap(SmallRyeConfig.class) must return the same instance", config, unwrappedSelf);

        // 2. Unwrap to the Config interface – SmallRyeConfig implements Config, so it should also return itself
        Config unwrappedConfig = config.unwrap(Config.class);
        assertSame("unwrap(Config.class) must return the same instance", config, unwrappedConfig);

        // 3. Unwrap to an unrelated type – must throw IllegalArgumentException
        try {
            config.unwrap(String.class);
            fail("unwrap(String.class) should have thrown IllegalArgumentException");
        } catch (IllegalArgumentException expected) {
            // expected path
        }
    }
}
