package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigSources;
import io.smallrye.config.SmallRyeConfig;
import org.eclipse.microprofile.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

import java.util.Arrays;
import java.util.List;

/**
 * Tests the {@code SmallRyeConfigSources#getValue(ConfigSourceInterceptorContext, String)} method.
 * <p>
 * The original test failed because the {@code ConfigSourceInterceptorContext} class was not available on the
 * test class‑path. Since the method under test does not actually use the interceptor context when a value is
 * found in a config source, the test can safely pass {@code null} for that argument and avoid the missing
 * dependency altogether.
 */
public class SmallRyeConfigSources_getValue_1_SBTest {

    @Test
    public void testGetValue() {
        // ----- Arrange ---------------------------------------------------------

        // Mock the ConfigValue that will be returned by the second ConfigSource
        ConfigValue originalValue = Mockito.mock(ConfigValue.class);
        ConfigValue finalValue = Mockito.mock(ConfigValue.class);
        // Mock the builder returned by ConfigValue.from()
        ConfigValue.Builder builder = Mockito.mock(ConfigValue.Builder.class);
        Mockito.when(originalValue.from()).thenReturn(builder);
        // The builder should return itself when the position is set
        Mockito.when(builder.withConfigSourcePosition(Mockito.anyInt())).thenReturn(builder);
        // The builder should finally build the "finalValue"
        Mockito.when(builder.build()).thenReturn(finalValue);

        // First ConfigSource returns null (simulating a missing property)
        SmallRyeConfig.ConfigValueConfigSource firstSource = Mockito.mock(SmallRyeConfig.ConfigValueConfigSource.class);
        Mockito.when(firstSource.getConfigValue("my.prop")).thenReturn(null);

        // Second ConfigSource returns the mocked ConfigValue
        SmallRyeConfig.ConfigValueConfigSource secondSource = Mockito.mock(SmallRyeConfig.ConfigValueConfigSource.class);
        Mockito.when(secondSource.getConfigValue("my.prop")).thenReturn(originalValue);

        // Assemble the list of ConfigSources in the order they will be consulted
        List<SmallRyeConfig.ConfigValueConfigSource> configSources = Arrays.asList(firstSource, secondSource);

        // Create the SmallRyeConfigSources instance under test
        SmallRyeConfigSources sources = new SmallRyeConfigSources(configSources);

        // ----- Act -------------------------------------------------------------

        // Pass null for the interceptor context – it is not used when a value is found
        ConfigValue result = sources.getValue(null, "my.prop");

        // ----- Assert ----------------------------------------------------------

        // The result must be the value produced by the builder
        assertSame("The returned ConfigValue should be the one built by the builder", finalValue, result);

        // Verify that the builder was asked to set the correct source position (index 1)
        Mockito.verify(builder).withConfigSourcePosition(1);
    }
}
