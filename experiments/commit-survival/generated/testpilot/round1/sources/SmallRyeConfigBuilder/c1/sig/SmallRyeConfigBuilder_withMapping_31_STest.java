package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.ConfigMapping;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_withMapping_31_STest {

    @ConfigMapping(prefix = "my")
    public interface MyConfig {
        String value();
    }

    @Test
    public void testWithMapping() {
        // set a system property that the mapping will read
        System.setProperty("my.value", "hello-world");
        try {
            SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

            // verify fluent API – withMapping should return the same builder instance
            SmallRyeConfigBuilder returned = builder.withMapping(MyConfig.class);
            assertSame("withMapping must return the same builder instance", builder, returned);

            // build the configuration using the default sources (which include system properties)
            SmallRyeConfig config = builder
                    .addDefaultSources()
                    .build();

            // obtain the mapping and verify it reflects the supplied property
            MyConfig mapping = config.getConfigMapping(MyConfig.class);
            assertNotNull("Config mapping should not be null", mapping);
            assertEquals("Mapping should return the system property value", "hello-world", mapping.value());
        } finally {
            System.clearProperty("my.value");
        }
    }
}
