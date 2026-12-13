package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.Config;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class SmallRyeConfigBuilder_forClassLoader_19_SBUTest {

    @Test
    public void testForClassLoader() {
        // Create a mock ClassLoader to pass to the builder
        ClassLoader mockClassLoader = Mockito.mock(ClassLoader.class);

        // Build a Config using the mock ClassLoader
        Config config = new SmallRyeConfigBuilder()
                .forClassLoader(mockClassLoader) // method under test
                .addDefaultSources()            // required to make the builder build a config
                .build();

        // Verify that the resulting config uses the ClassLoader we supplied
        assertSame(
                "The config should retain the ClassLoader supplied via forClassLoader()",
                mockClassLoader,
                config.getClassLoader()
        );
    }
}
