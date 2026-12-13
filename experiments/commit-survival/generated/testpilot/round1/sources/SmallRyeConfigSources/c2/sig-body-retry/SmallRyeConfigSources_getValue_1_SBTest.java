package io.smallrye.config;

import org.eclipse.microprofile.config.ConfigValue;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class SmallRyeConfigSources_getValue_1_SBTest {

    @Test
    public void testGetValue() throws Exception {
        // ----- Arrange -------------------------------------------------------
        // Mock two config sources
        ConfigSource source0 = mock(ConfigSource.class);
        ConfigSource source1 = mock(ConfigSource.class);

        // The property name we will query
        String propName = "my.prop";

        // source0 returns null → should be ignored
        when(source0.getConfigValue(propName)).thenReturn(null);

        // source1 returns a ConfigValue mock
        ConfigValue configValue = mock(ConfigValue.class);
        ConfigValue.ConfigValueBuilder builder = mock(ConfigValue.ConfigValueBuilder.class);

        // Simulate the builder chain: from() → builder, withConfigSourcePosition(i) → builder, build() → configValue
        when(configValue.from()).thenReturn(builder);
        when(builder.withConfigSourcePosition(1)).thenReturn(builder);
        when(builder.build()).thenReturn(configValue);

        // source1 returns the configValue mock
        when(source1.getConfigValue(propName)).thenReturn(configValue);

        // Assemble the list in the order the real class expects
        List<ConfigSource> sources = new ArrayList<>();
        sources.add(source0); // index 0
        sources.add(source1); // index 1

        // Create the SmallRyeConfigSources instance under test
        SmallRyeConfigSources configSources = new SmallRyeConfigSources(sources);

        // ----- Act -----------------------------------------------------------
        // Use reflection to avoid a direct dependency on ConfigSourceInterceptorContext
        Method getValueMethod = SmallRyeConfigSources.class.getMethod("getValue", Object.class, String.class);
        // Pass null for the interceptor context (it is not used by the implementation)
        ConfigValue result = (ConfigValue) getValueMethod.invoke(configSources, null, propName);

        // ----- Assert --------------------------------------------------------
        // The result should be the same ConfigValue that the second source supplied
        assertSame("The returned ConfigValue should be the one from the second source", configValue, result);

        // Verify that the builder was asked to set the correct source position (index 1)
        verify(builder, times(1)).withConfigSourcePosition(1);
        // Verify that build() was finally called
        verify(builder, times(1)).build();

        // Ensure that the first source was queried but its null result was ignored
        verify(source0, times(1)).getConfigValue(propName);
        verify(source1, times(1)).getConfigValue(propName);
    }
}
