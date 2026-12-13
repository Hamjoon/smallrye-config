package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class SmallRyeConfigBuilder_addDefaultSources_12_STest {

    @Test
    public void testAddDefaultSources() {
        // Create a new builder and add the default configuration sources
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        SmallRyeConfigBuilder returned = builder.addDefaultSources();

        // The method should be fluent – it must return the same builder instance
        assertSame("addDefaultSources() should return the same builder instance", builder, returned);

        // Build the configuration
        SmallRyeConfig config = builder.build();

        // Verify that a well‑known system property (added by the default SystemPropertiesConfigSource)
        // is present in the resulting configuration
        String javaVersion = config.getValue("java.version", String.class);
        assertNotNull("System property 'java.version' should be present after adding default sources", javaVersion);
        assertThat("System property 'java.version' should not be empty", javaVersion,
                Matchers.not(Matchers.isEmptyOrNullString()));
    }
}
