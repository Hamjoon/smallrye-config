package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.Config;
import io.smallrye.config.ConfigException;   // Fixed import
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SmallRyeConfig_unwrap_43_SBTest {

    @Test
    public void testUnwrap() {
        // Build a SmallRyeConfig instance using the default builder
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .addDefaultSources()
                .addDefaultInterceptors()
                .build();

        // Successful unwrapping: request the Config type – should return the same instance
        Config unwrapped = config.unwrap(Config.class);
        assertSame("unwrap(Config.class) should return the original config instance", config, unwrapped);

        // Unsuccessful unwrapping: request an unsupported type – should throw ConfigException
        try {
            config.unwrap(String.class);
            fail("Expected ConfigException when unwrapping an unsupported type");
        } catch (ConfigException e) {
            // Verify that the exception message mentions the unsupported type
            assertThat(e.getMessage(), containsString(String.class.getName()));
        }
    }
}
