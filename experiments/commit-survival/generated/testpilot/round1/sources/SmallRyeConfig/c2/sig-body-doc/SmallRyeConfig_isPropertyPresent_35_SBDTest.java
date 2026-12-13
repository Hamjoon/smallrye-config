package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import java.util.Collections;
import java.util.HashSet;
import java.util.Arrays;
import static org.junit.Assert.*;

import org.mockito.Mockito;

/**
 * Tests for {@link SmallRyeConfig#isPropertyPresent(String)}.
 */
public class SmallRyeConfig_isPropertyPresent_35_SBDTest {

    @Test
    public void testIsPropertyPresent() {
        // Mock a ConfigSource that contains a single property "test.prop"
        ConfigSource source = Mockito.mock(ConfigSource.class);
        Mockito.when(source.getOrdinal()).thenReturn(100);
        Mockito.when(source.getPropertyNames())
               .thenReturn(new HashSet<>(Collections.singletonList("test.prop")));
        Mockito.when(source.getValue("test.prop")).thenReturn("123");
        // Any other key returns null (property not present)
        Mockito.when(source.getValue(Mockito.anyString()))
               .thenAnswer(invocation -> {
                   String key = invocation.getArgument(0);
                   return "test.prop".equals(key) ? "123" : null;
               });

        // Build a SmallRyeConfig instance with the mocked source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .addConfigSource(source)
                .build();

        // Positive case – the property is present
        assertTrue("Property 'test.prop' should be reported as present",
                config.isPropertyPresent("test.prop"));

        // Negative case – the property is not present
        assertFalse("Property 'missing.prop' should be reported as absent",
                config.isPropertyPresent("missing.prop"));
    }
}
