package io.smallrye.config;

import io.smallrye.config.ConfigMappingContext;
import io.smallrye.config.ConfigValidationException;
import org.eclipse.microprofile.config.Config;
import org.eclipse.microprofile.config.ConfigProvider;
import org.junit.Test;

import static org.junit.Assert.fail;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;

/**
 * Tests for {@link ConfigMappingContext#constructGroup(Class)}.
 */
public class ConfigMappingContext_constructGroup_2_STest {

    // A plain interface that is NOT a config‑mapping interface.
    interface NotAConfigMapping {
        String something();
    }

    @Test
    public void testConstructGroup() {
        // Build a minimal ConfigMappingContext – no special configuration is required
        Config config = ConfigProvider.getConfig();
        ConfigMappingContext context = ConfigMappingContext.builder(config).build();

        try {
            // This should fail because the supplied type is not annotated with @ConfigMapping
            context.constructGroup(NotAConfigMapping.class);
            fail("Expected ConfigValidationException to be thrown");
        } catch (ConfigValidationException e) {
            // Verify that the exception message mentions the offending interface name
            assertThat("Exception message should contain the interface name",
                    e.getMessage(), containsString("NotAConfigMapping"));
        }
    }
}
