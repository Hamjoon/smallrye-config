package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import java.util.List;
import org.eclipse.microprofile.config.spi.ConfigSourceProvider;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_getSourceProviders_44_STest {

    @Test
    public void testGetSourceProviders() {
        // Create a new builder instance
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // Retrieve the source providers list for the first time
        List<ConfigSourceProvider> firstCall = builder.getSourceProviders();

        // The list must never be null
        assertNotNull("The source providers list should not be null", firstCall);

        // By default the builder does not contain any providers
        assertTrue("The source providers list should be empty by default", firstCall.isEmpty());

        // Retrieve the list a second time and verify that the same instance is returned
        List<ConfigSourceProvider> secondCall = builder.getSourceProviders();
        assertSame("Subsequent calls should return the same list instance", firstCall, secondCall);
    }
}
