package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigValueBuilder;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.assertSame;
import static org.mockito.Mockito.*;

public class ConfigValue_withProfile_17_SBTest {

    @Test
    public void testWithProfile() {
        // Create a mock ConfigValue that calls real methods (so withProfile() is executed)
        ConfigValue configValue = Mockito.mock(ConfigValue.class, Mockito.CALLS_REAL_METHODS);

        // Mock the builder returned by ConfigValue.from()
        ConfigValueBuilder builder = Mockito.mock(ConfigValueBuilder.class);
        // Mock the ConfigValue that the builder will finally produce
        ConfigValue builtValue = Mockito.mock(ConfigValue.class);

        // Stub the interactions
        when(configValue.from()).thenReturn(builder);
        when(builder.withProfile("dev")).thenReturn(builder);
        when(builder.build()).thenReturn(builtValue);

        // Call the method under test
        ConfigValue result = configValue.withProfile("dev");

        // Verify that the builder was used correctly and the result is the one produced by build()
        verify(builder, times(1)).withProfile("dev");
        verify(builder, times(1)).build();
        assertSame("withProfile should return the ConfigValue produced by the builder", builtValue, result);
    }
}
