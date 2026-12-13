package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.ConfigSourceInterceptor;
import org.eclipse.microprofile.config.spi.ConfigSourceInterceptorContext;
import org.eclipse.microprofile.config.spi.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SmallRyeConfig#getConfigValue(String)}.
 */
public class SmallRyeConfig_getConfigValue_18_SBTest {

    @Test
    public void testGetConfigValue() {
        // -----------------------------------------------------------------
        // Arrange – create a mock interceptor that returns a ConfigValue for
        // a known key and null for everything else.
        // -----------------------------------------------------------------
        ConfigSourceInterceptor mockInterceptor = Mockito.mock(ConfigSourceInterceptor.class);

        ConfigValue expected = ConfigValue.builder()
                .withName("my.key")
                .withValue("myValue")
                .build();

        // When the interceptor is asked for "my.key" return the prepared ConfigValue.
        Mockito.when(mockInterceptor.proceed(Mockito.eq("my.key"), Mockito.any(ConfigSourceInterceptorContext.class)))
                .thenReturn(expected);

        // For any other key return null (simulating “not found” in the chain).
        Mockito.when(mockInterceptor.proceed(Mockito.argThat(name -> !"my.key".equals(name)),
                Mockito.any(ConfigSourceInterceptorContext.class)))
                .thenReturn(null);

        // -----------------------------------------------------------------
        // Build a SmallRyeConfig that uses the mocked interceptor.
        // -----------------------------------------------------------------
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .addInterceptor(mockInterceptor)   // use the mocked interceptor
                .build();

        // -----------------------------------------------------------------
        // Act & Assert – key that exists in the interceptor chain.
        // -----------------------------------------------------------------
        ConfigValue found = config.getConfigValue("my.key");
        assertNotNull("ConfigValue should not be null for an existing key", found);
        assertThat(found.getName(), is("my.key"));
        assertThat(found.getValue(), is("myValue"));

        // -----------------------------------------------------------------
        // Act & Assert – key that does NOT exist in the interceptor chain.
        // The method must return a ConfigValue with the requested name and a null value.
        // -----------------------------------------------------------------
        ConfigValue missing = config.getConfigValue("missing.key");
        assertNotNull("ConfigValue should never be null even when the key is missing", missing);
        assertThat(missing.getName(), is("missing.key"));
        assertNull("Value should be null for a missing key", missing.getValue());
    }
}
