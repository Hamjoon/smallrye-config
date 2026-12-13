package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.Config;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class SmallRyeConfig_unwrap_43_SBUTest {

    @Test
    public void testUnwrap() {
        // Build a minimal SmallRyeConfig instance
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .addDefaultSources()
                .addDiscoveredSources()
                .addDiscoveredConverters()
                .build();

        // 1. Unwrap to SmallRyeConfig – should return the same instance
        SmallRyeConfig unwrappedSmallRye = config.unwrap(SmallRyeConfig.class);
        assertSame("Unwrapping to SmallRyeConfig should return the same instance", config, unwrappedSmallRye);

        // 2. Unwrap to the generic Config interface – should also return the same instance
        Config unwrappedConfig = config.unwrap(Config.class);
        assertSame("Unwrapping to Config should return the same instance", config, unwrappedConfig);

        // 3. Attempt to unwrap to an unsupported type – should throw the expected exception
        try {
            config.unwrap(String.class);
            fail("Expected an IllegalArgumentException when unwrapping to an unsupported type");
        } catch (IllegalArgumentException e) {
            // Verify that the exception message mentions the unsupported type
            assertThat(e.getMessage(),
                    Matchers.containsString("type not supported for unwrapping"));
        }
    }
}
