package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigSources;
import io.smallrye.config.SmallRyeConfig;
import org.eclipse.microprofile.config.spi.ConfigSourceInterceptorContext;
import org.eclipse.microprofile.config.spi.ConfigValue;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.Collections;
import java.util.List;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class SmallRyeConfigSources_getValue_1_SBTest {

    @Test
    public void testGetValue() throws Exception {
        // ----- Arrange -------------------------------------------------------
        // Mock the ConfigValue that a ConfigSource would return
        ConfigValue originalValue = mock(ConfigValue.class);
        // Mock the builder returned by ConfigValue.from()
        ConfigValue.Builder builder = mock(ConfigValue.Builder.class);
        // Mock the final ConfigValue that should be returned after the builder finishes
        ConfigValue finalValue = mock(ConfigValue.class);

        // Stub the builder chain: from() -> withConfigSourcePosition(i) -> build()
        when(originalValue.from()).thenReturn(builder);
        when(builder.withConfigSourcePosition(0)).thenReturn(builder);
        when(builder.build()).thenReturn(finalValue);

        // Mock a ConfigValueConfigSource (the internal wrapper used by SmallRyeConfigSources)
        // The real type is package‑private, so we refer to it via its name.
        // Using a generic mock is sufficient for the test.
        Object configSourceMock = mock(Class.forName("io.smallrye.config.ConfigValueConfigSource"));
        // The method we need to stub is getConfigValue(String)
        when(configSourceMock.getClass()
                .getMethod("getConfigValue", String.class)
                .invoke(configSourceMock, "my.prop"))
                .thenReturn(originalValue);

        // Mock the interceptor context – it should NOT be called because the value is found
        ConfigSourceInterceptorContext context = mock(ConfigSourceInterceptorContext.class);
        when(context.proceed("my.prop")).thenReturn(null); // just in case

        // Create a SmallRyeConfigSources instance (the constructor expects a SmallRyeConfig)
        SmallRyeConfig config = mock(SmallRyeConfig.class);
        SmallRyeConfigSources sources = new SmallRyeConfigSources(config);

        // Inject the mocked ConfigValueConfigSource list via reflection
        @SuppressWarnings("unchecked")
        List<Object> configSources = Collections.singletonList(configSourceMock);
        Field field = SmallRyeConfigSources.class.getDeclaredField("configSources");
        field.setAccessible(true);
        field.set(sources, configSources);

        // ----- Act -----------------------------------------------------------
        ConfigValue result = sources.getValue(context, "my.prop");

        // ----- Assert --------------------------------------------------------
        // The result must be the value produced by the builder
        assertSame("The returned ConfigValue should be the one built by the builder", finalValue, result);
        // Verify that the builder was asked to set the correct source position (0 for the first source)
        verify(builder).withConfigSourcePosition(0);
        // Verify that the interceptor context was never consulted
        verify(context, never()).proceed(anyString());
    }
}
