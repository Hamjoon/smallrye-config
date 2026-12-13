package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.Config;
import org.junit.Test;

import static org.junit.Assert.*;

public class SmallRyeConfig_unwrap_48_SUTest {

    @Test
    public void testUnwrap() {
        // Build a minimal SmallRyeConfig instance
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();

        // Unwrap to its own concrete type – should return the same instance
        SmallRyeConfig unwrappedSelf = config.unwrap(SmallRyeConfig.class);
        assertSame("unwrap(SmallRyeConfig.class) must return the same instance", config, unwrappedSelf);

        // Unwrap to the Config interface – SmallRyeConfig implements Config, so should also return the same instance
        Config unwrappedConfig = config.unwrap(Config.class);
        assertSame("unwrap(Config.class) must return the same instance", config, unwrappedConfig);

        // Unwrap to a super‑type (Object) – should also succeed and return the same instance
        Object unwrappedObject = config.unwrap(Object.class);
        assertSame("unwrap(Object.class) must return the same instance", config, unwrappedObject);

        // Unwrap to an unrelated type – should return null
        String unwrappedString = config.unwrap(String.class);
        assertNull("unwrap(String.class) must return null for unrelated type", unwrappedString);
    }
}
