package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.Config;
import io.smallrye.config.ConfigException; // Fixed import
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class SmallRyeConfig_unwrap_43_SBTest {

    @Test
    public void testUnwrap() {
        // Build a minimal SmallRyeConfig instance
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();

        // -----------------------------------------------------------------
        // Positive case: unwrap to Config.class should return the same instance
        // -----------------------------------------------------------------
        Config unwrapped = config.unwrap(Config.class);
        assertSame("unwrap(Config.class) should return the original config instance", config, unwrapped);

        // -----------------------------------------------------------------
        // Negative case: unwrap to an unsupported type should throw ConfigException
        // -----------------------------------------------------------------
        try {
            config.unwrap(String.class);
            fail("Expected ConfigException when unwrapping to an unsupported type");
        } catch (Exception e) {
            // Verify the exception type
            assertTrue("Exception should be a ConfigException", e instanceof ConfigException);
            // Verify the message mentions the unsupported type
            assertThat(e.getMessage(), Matchers.containsString(String.class.getName()));
        }
    }
}
