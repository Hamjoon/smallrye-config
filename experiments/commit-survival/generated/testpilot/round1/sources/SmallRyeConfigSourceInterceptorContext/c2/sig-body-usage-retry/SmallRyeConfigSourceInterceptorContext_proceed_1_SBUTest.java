package io.smallrye.config;

import io.smallrye.config.ConfigSourceInterceptor;
import io.smallrye.config.ConfigSourceInterceptorContext;
import io.smallrye.config.ConfigValue;
import io.smallrye.config.SmallRyeConfigSourceInterceptorContext;
import io.smallrye.config.SmallRyeConfig;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.mockito.Mockito.*;

public class SmallRyeConfigSourceInterceptorContext_proceed_1_SBUTest {

    @Test
    public void testProceed() {
        // ----- Arrange -------------------------------------------------------
        // Mock the ConfigValue that the interceptor will return
        ConfigValue expectedValue = mock(ConfigValue.class);
        when(expectedValue.getName()).thenReturn("my.prop");
        when(expectedValue.getValue()).thenReturn("theValue");

        // Mock the next interceptor context (the one that would be called after this interceptor)
        ConfigSourceInterceptorContext nextContext = mock(ConfigSourceInterceptorContext.class);

        // Mock the interceptor itself
        ConfigSourceInterceptor interceptor = mock(ConfigSourceInterceptor.class);

        // Mock the SmallRyeConfig required by the constructor
        SmallRyeConfig config = mock(SmallRyeConfig.class);

        // Create the SmallRyeConfigSourceInterceptorContext under test
        SmallRyeConfigSourceInterceptorContext context =
                new SmallRyeConfigSourceInterceptorContext(interceptor, nextContext, config);

        // When the interceptor is asked for a value it should return the mocked ConfigValue
        when(interceptor.getValue(eq(context), eq("my.prop"))).thenReturn(expectedValue);

        // ----- Act -----------------------------------------------------------
        ConfigValue actual = context.proceed("my.prop");

        // ----- Assert --------------------------------------------------------
        // Verify that the interceptor was invoked with the correct arguments
        verify(interceptor, times(1)).getValue(eq(context), eq("my.prop"));

        // The result should be exactly the ConfigValue the interceptor returned
        assertSame("The returned ConfigValue should be the one supplied by the interceptor",
                expectedValue, actual);

        // Additional sanity checks using Hamcrest matchers
        assertThat(actual.getName(), is("my.prop"));
        assertThat(actual.getValue(), is("theValue"));
    }
}
