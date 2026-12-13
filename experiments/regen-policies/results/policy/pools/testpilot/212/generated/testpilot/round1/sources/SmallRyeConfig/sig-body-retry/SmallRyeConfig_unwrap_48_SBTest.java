package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.ConfigException;               // <-- fixed import
import org.eclipse.microprofile.config.Config;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class SmallRyeConfig_unwrap_48_SBTest {

    @Test
    public void testUnwrap() {
        // Build a SmallRyeConfig instance using the builder (default sources are sufficient for this test)
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .addDefaultSources()
                .addDiscoveredSources()
                .addDiscoveredConverters()
                .build();

        // ---- Successful unwrapping -------------------------------------------------
        // When the requested type is Config (or a super‑type of Config), unwrap should return the
        // config instance itself.
        Config unwrapped = config.unwrap(Config.class);
        assertSame("unwrap should return the original config instance for Config.class", config, unwrapped);

        // ---- Unwrapping an unsupported type ----------------------------------------
        // Any type that is not assignable from Config must cause a ConfigException.
        try {
            config.unwrap(String.class);
            fail("Expected ConfigException when unwrapping an unsupported type");
        } catch (Exception e) {
            // The implementation throws a ConfigException (via ConfigMessages)
            assertTrue("Exception should be a ConfigException", e instanceof ConfigException);
            // The message should contain the name of the unsupported type
            assertThat(e.getMessage(), Matchers.containsString(String.class.getName()));
        }
    }
}
