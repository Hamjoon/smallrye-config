package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.Config;
import org.eclipse.microprofile.config.ConfigException;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;

public class SmallRyeConfig_unwrap_43_SBUTest {

    @Test
    public void testUnwrap() {
        // Build a minimal SmallRyeConfig instance
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .addDefaultSources()
                .build();

        // 1. Unwrap to SmallRyeConfig – should return the same instance
        SmallRyeConfig unwrappedSelf = config.unwrap(SmallRyeConfig.class);
        assertSame("Unwrapping to SmallRyeConfig should return the same instance", config, unwrappedSelf);

        // 2. Unwrap to the Config interface – should also return the same instance
        Config unwrappedConfig = config.unwrap(Config.class);
        assertSame("Unwrapping to Config should return the same instance", config, unwrappedConfig);

        // 3. Attempt to unwrap to an unsupported type – should throw ConfigException
        try {
            config.unwrap(String.class);
            fail("Expected ConfigException when unwrapping to an unsupported type");
        } catch (ConfigException e) {
            // Verify that the exception message mentions the unsupported type
            assertThat(e.getMessage(), containsString(String.class.getName()));
        }
    }
}
