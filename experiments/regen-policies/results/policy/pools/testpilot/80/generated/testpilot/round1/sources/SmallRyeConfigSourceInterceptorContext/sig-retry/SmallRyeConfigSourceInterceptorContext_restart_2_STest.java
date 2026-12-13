package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigSourceInterceptorContext;
import org.eclipse.microprofile.config.ConfigValue;
import org.eclipse.microprofile.config.spi.ConfigSourceInterceptor;
import org.eclipse.microprofile.config.spi.ConfigSourceInterceptorContext;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * Fixed test for {@link SmallRyeConfigSourceInterceptorContext#restart(String)}.
 *
 * <p>The original test failed because {@code SmallRyeConfigSourceInterceptorContext}
 * does not have a no‑arg constructor any more. The constructor now requires a
 * {@code ConfigSourceInterceptor}, a {@code ConfigSourceInterceptorContext}
 * and a {@code SmallRyeConfig} instance.  We provide simple Mockito mocks for
 * those dependencies and stub the {@code SmallRyeConfig#getConfigValue(String)}
 * call so that {@code restart(..)} returns a non‑null {@link ConfigValue}
 * with the expected name and a non‑null {@link String} value.</p>
 */
public class SmallRyeConfigSourceInterceptorContext_restart_2_STest {

    @Test
    public void testRestart() {
        // ----- arrange -------------------------------------------------------
        // Mock the three constructor arguments.
        ConfigSourceInterceptor interceptor = mock(ConfigSourceInterceptor.class);
        ConfigSourceInterceptorContext interceptorContext = mock(ConfigSourceInterceptorContext.class);
        SmallRyeConfig config = mock(SmallRyeConfig.class);

        // The property name we will ask the context to restart.
        final String propertyName = "my.test.property";

        // Create a stub ConfigValue that the mock config will return.
        ConfigValue stubValue = mock(ConfigValue.class);
        when(stubValue.getName()).thenReturn(propertyName);
        when(stubValue.getValue()).thenReturn("someStringValue");
        when(config.getConfigValue(propertyName)).thenReturn(stubValue);

        // Build the context with the mocked collaborators.
        SmallRyeConfigSourceInterceptorContext context =
                new SmallRyeConfigSourceInterceptorContext(interceptor, interceptorContext, config);

        // ----- act -----------------------------------------------------------
        ConfigValue result = context.restart(propertyName);

        // ----- assert --------------------------------------------------------
        assertNotNull("restart(String) must not return null", result);
        assertEquals("The ConfigValue name must match the requested property name",
                propertyName, result.getName());

        // The value is implementation‑specific; we only assert that it is a non‑null string.
        assertNotNull("The ConfigValue value should not be null", result.getValue());
        assertTrue("The ConfigValue value should be a String", result.getValue() instanceof String);
    }
}
