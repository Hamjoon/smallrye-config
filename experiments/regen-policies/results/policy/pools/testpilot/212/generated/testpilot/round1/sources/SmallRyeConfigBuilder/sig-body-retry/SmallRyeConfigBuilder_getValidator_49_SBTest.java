package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.ConfigValidator;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.assertSame;

public class SmallRyeConfigBuilder_getValidator_49_SBTest {

    @Test
    public void testGetValidator() {
        // Mock a ConfigValidator instance
        ConfigValidator mockValidator = Mockito.mock(ConfigValidator.class);

        // Create a real builder and spy on it so we can stub protected methods
        SmallRyeConfigBuilder realBuilder = new SmallRyeConfigBuilder();
        SmallRyeConfigBuilder builder = Mockito.spy(realBuilder);

        // Make the builder think it should discover a validator only on the first call
        // (return true the first time, false thereafter)
        Mockito.doReturn(true).doReturn(false).when(builder).isAddDiscoveredValidator();

        // Stub the discovery to return our mock validator
        Mockito.doReturn(mockValidator).when(builder).discoverValidator();

        // First call should trigger discovery and return the mock
        ConfigValidator first = builder.getValidator();
        assertSame("First call should return the discovered validator", mockValidator, first);

        // Second call should return the same instance without invoking discovery again
        ConfigValidator second = builder.getValidator();
        assertSame("Second call should return the same validator instance", mockValidator, second);

        // Verify that discoverValidator was invoked exactly once
        Mockito.verify(builder, Mockito.times(1)).discoverValidator();
    }
}
