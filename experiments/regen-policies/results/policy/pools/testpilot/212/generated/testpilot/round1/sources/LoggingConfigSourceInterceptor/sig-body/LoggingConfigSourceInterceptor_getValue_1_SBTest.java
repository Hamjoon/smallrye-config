package io.smallrye.config;

import io.smallrye.config.LoggingConfigSourceInterceptor;
import io.smallrye.config._private.ConfigLogging;
import org.eclipse.microprofile.config.spi.ConfigSourceInterceptorContext;
import org.eclipse.microprofile.config.spi.ConfigValue;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.function.Supplier;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class LoggingConfigSourceInterceptor_getValue_1_SBTest {

    @Test
    public void testGetValue() throws Exception {
        // ----- arrange ---------------------------------------------------------

        // mock the static logger (ConfigLogging.log)
        Field logField = ConfigLogging.class.getDeclaredField("log");
        logField.setAccessible(true);
        Object mockLog = mock(logField.getType());
        // make debug enabled
        when(((org.jboss.logging.Logger) mockLog).isDebugEnabled()).thenReturn(true);
        // replace the static logger with the mock
        logField.set(null, mockLog);

        // mock the ConfigSourceInterceptorContext
        ConfigSourceInterceptorContext ctx = mock(ConfigSourceInterceptorContext.class);
        String propName = "my.prop";

        // mock the ConfigValue that will be returned by the context
        ConfigValue returnedValue = mock(ConfigValue.class);
        when(returnedValue.getName()).thenReturn(propName);
        when(returnedValue.getLocation()).thenReturn("myLocation");
        when(returnedValue.getValue()).thenReturn("myValue");
        when(ctx.proceed(propName)).thenReturn(returnedValue);

        // create an interceptor that bypasses the security handling (doLocked just calls the supplier)
        LoggingConfigSourceInterceptor interceptor = new LoggingConfigSourceInterceptor() {
            @Override
            protected ConfigValue doLocked(Supplier<ConfigValue> supplier) {
                return supplier.get();
            }
        };

        // enable the interceptor (the field is private)
        Field enabledField = LoggingConfigSourceInterceptor.class.getDeclaredField("enabled");
        enabledField.setAccessible(true);
        enabledField.set(interceptor, true);

        // ----- act -------------------------------------------------------------

        ConfigValue result = interceptor.getValue(ctx, propName);

        // ----- assert ----------------------------------------------------------

        // the result must be the same ConfigValue the context returned
        assertSame(returnedValue, result);

        // verify that the logger was asked whether debug is enabled
        verify((org.jboss.logging.Logger) mockLog).isDebugEnabled();

        // verify that lookup was logged with the correct parameters
        verify((org.jboss.logging.Logger) mockLog).lookup(
                eq(returnedValue.getName()),
                eq(returnedValue.getLocation()),
                eq(returnedValue.getValue()));

        // verify that notFound was never called
        verify((org.jboss.logging.Logger) mockLog, never()).notFound(anyString());
    }
}
