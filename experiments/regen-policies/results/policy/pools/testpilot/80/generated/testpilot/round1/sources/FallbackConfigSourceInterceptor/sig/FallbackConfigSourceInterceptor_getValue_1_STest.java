package io.smallrye.config;

import io.smallrye.config.FallbackConfigSourceInterceptor;
import io.smallrye.config.ConfigValue;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.eclipse.microprofile.config.spi.ConfigSourceInterceptorContext;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link FallbackConfigSourceInterceptor#getValue(ConfigSourceInterceptorContext, String)}.
 */
public class FallbackConfigSourceInterceptor_getValue_1_STest {

    @Test
    public void testGetValue() {
        // ----- Arrange -------------------------------------------------------
        // Mock the interceptor context – this is what the interceptor will call first.
        ConfigSourceInterceptorContext context = Mockito.mock(ConfigSourceInterceptorContext.class);

        // Primary (non‑fallback) value that should be returned unchanged.
        ConfigValue primaryValue = ConfigValue.builder()
                .withName("primary.prop")
                .withValue("primaryValue")
                .withConfigSourceName("primarySource")
                .withConfigSourceOrdinal(200)
                .build();

        // Configure the mock to return the primary value for "primary.prop"
        // and null for "fallback.prop".
        Mockito.when(context.proceed("primary.prop")).thenReturn(primaryValue);
        Mockito.when(context.proceed("fallback.prop")).thenReturn(null);

        // Mock a fallback ConfigSource – this will be consulted only when the
        // context returns null (or a ConfigValue with a null value).
        ConfigSource fallbackSource = Mockito.mock(ConfigSource.class);
        ConfigValue fallbackValue = ConfigValue.builder()
                .withName("fallback.prop")
                .withValue("fallbackValue")
                .withConfigSourceName("fallbackSource")
                .withConfigSourceOrdinal(100)
                .build();
        Mockito.when(fallbackSource.getValue("fallback.prop")).thenReturn(fallbackValue);
        // For any other key the fallback source returns null.
        Mockito.when(fallbackSource.getValue(Mockito.anyString())).thenAnswer(invocation -> null);
        Mockito.when(fallbackSource.getName()).thenReturn("fallbackSource");
        Mockito.when(fallbackSource.getOrdinal()).thenReturn(100);

        // Create the interceptor under test.
        FallbackConfigSourceInterceptor interceptor = new FallbackConfigSourceInterceptor(fallbackSource);

        // ----- Act & Assert ---------------------------------------------------
        // 1. When the underlying context supplies a non‑null ConfigValue,
        //    the interceptor must return it unchanged (no fallback used).
        ConfigValue resultPrimary = interceptor.getValue(context, "primary.prop");
        assertThat(resultPrimary, notNullValue());
        assertThat(resultPrimary.getName(), is("primary.prop"));
        assertThat(resultPrimary.getValue(), is("primaryValue"));
        assertThat(resultPrimary.getConfigSourceName(), is("primarySource"));
        assertThat(resultPrimary.getConfigSourceOrdinal(), is(200));

        // 2. When the underlying context returns null, the interceptor should
        //    obtain the value from the fallback ConfigSource.
        ConfigValue resultFallback = interceptor.getValue(context, "fallback.prop");
        assertThat(resultFallback, notNullValue());
        assertThat(resultFallback.getName(), is("fallback.prop"));
        assertThat(resultFallback.getValue(), is("fallbackValue"));
        assertThat(resultFallback.getConfigSourceName(), is("fallbackSource"));
        assertThat(resultFallback.getConfigSourceOrdinal(), is(100));
    }
}
