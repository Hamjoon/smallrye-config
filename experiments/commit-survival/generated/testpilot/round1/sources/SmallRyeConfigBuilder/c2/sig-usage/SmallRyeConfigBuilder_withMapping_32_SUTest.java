package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.ConfigMapping;
import org.junit.Test;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_withMapping_32_SUTest {

    @ConfigMapping(prefix = "") // the prefix will be supplied via withMapping(...)
    public interface MyConfig {
        int port();
    }

    @Test
    public void testWithMapping() {
        // arrange – set a system property that will be read by the default sources
        System.setProperty("my.port", "1234");
        try {
            // act – build a config that registers the mapping with an explicit prefix
            SmallRyeConfig config = new SmallRyeConfigBuilder()
                    .addDefaultSources()               // include system properties
                    .withMapping(MyConfig.class, "my") // explicit prefix
                    .build();

            // assert – the mapping is present and the value is correctly bound
            MyConfig mapping = config.getConfigMapping(MyConfig.class);
            assertNotNull("Mapping should not be null", mapping);
            assertEquals("Port value should be read from the supplied property", 1234, mapping.port());
        } finally {
            // clean up the system property to avoid side‑effects for other tests
            System.clearProperty("my.port");
        }
    }
}
