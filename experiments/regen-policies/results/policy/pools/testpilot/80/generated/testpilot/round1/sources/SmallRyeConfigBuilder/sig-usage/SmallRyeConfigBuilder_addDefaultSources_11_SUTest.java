package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_addDefaultSources_11_SUTest {

    @Test
    public void testAddDefaultSources() {
        // Arrange – set a system property that should be picked up by the default sources
        final String key = "smallrye.test.prop";
        final String expected = "testValue";
        System.setProperty(key, expected);

        try {
            // Act – build a config with the default sources added
            SmallRyeConfig config = new SmallRyeConfigBuilder()
                    .addDefaultSources()
                    .build();

            // Assert – the value from the system property is available via the config
            assertEquals("The value should be read from the default system‑properties source",
                    expected, config.getValue(key, String.class));
        } finally {
            // Clean up – remove the test property so it does not affect other tests
            System.clearProperty(key);
        }
    }
}
