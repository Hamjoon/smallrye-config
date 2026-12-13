package io.smallrye.config;

import io.smallrye.config.ConfigSourceInterceptorContext;
import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigValueConfigSource;
import io.smallrye.config.ConfigSourceWithPriority;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertSame;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.*;

public class SmallRyeConfigSources_getValue_1_SBUTest {

    @Test
    public void testGetValue() {
        // -----------------------------------------------------------------
        // Mock the ConfigSourceInterceptorContext – it will be used for the
        // fallback case where no ConfigSource supplies a value.
        // -----------------------------------------------------------------
        ConfigSourceInterceptorContext ctx = mock(ConfigSourceInterceptorContext.class);
        ConfigValue fallbackValue = mock(ConfigValue.class);
        when(ctx.proceed("missing.prop")).thenReturn(fallbackValue);

        // -----------------------------------------------------------------
        // Mock a ConfigValueConfigSource that *does* provide a value.
        // -----------------------------------------------------------------
        ConfigValueConfigSource source = mock(ConfigValueConfigSource.class);
        ConfigValue sourceValue = mock(ConfigValue.class);
        ConfigValue.ConfigValueBuilder builder = mock(ConfigValue.ConfigValueBuilder.class);

        // The builder chain: from() → withConfigSourcePosition(i) → build()
        when(sourceValue.from()).thenReturn(builder);
        when(builder.withConfigSourcePosition(anyInt())).thenReturn(builder);
        when(builder.build()).thenReturn(sourceValue);

        // The source returns the ConfigValue for the property "present.prop"
        when(source.getConfigValue("present.prop")).thenReturn(sourceValue);
        // For any other property the source returns null (default behaviour of a mock)

        // -----------------------------------------------------------------
        // Wrap the mocked source in a ConfigSourceWithPriority, as required by
        // SmallRyeConfigSources' constructor.
        // -----------------------------------------------------------------
        ConfigSourceWithPriority sourceWithPriority = mock(ConfigSourceWithPriority.class);
        when(sourceWithPriority.getConfigSource()).thenReturn(source);
        when(sourceWithPriority.getPriority()).thenReturn(0);
        List<ConfigSourceWithPriority> sourcesList = Collections.singletonList(sourceWithPriority);

        // -----------------------------------------------------------------
        // Build the SmallRyeConfigSources instance with the mocked source.
        // -----------------------------------------------------------------
        SmallRyeConfig config = mock(SmallRyeConfig.class);
        SmallRyeConfigSources sources = new SmallRyeConfigSources(
                config,
                sourcesList);

        // -----------------------------------------------------------------
        // 1) Property is found in the first ConfigSource.
        // -----------------------------------------------------------------
        ConfigValue resultPresent = sources.getValue(ctx, "present.prop");
        assertSame("The returned ConfigValue should be the one supplied by the source",
                sourceValue, resultPresent);
        // Verify that the builder was asked to record the correct source position (0)
        verify(builder).withConfigSourcePosition(0);
        verify(builder).build();

        // -----------------------------------------------------------------
        // 2) Property is NOT found – the interceptor should delegate to the context.
        // -----------------------------------------------------------------
        ConfigValue resultMissing = sources.getValue(ctx, "missing.prop");
        assertSame("When no source supplies a value, the result must be the one from context.proceed",
                fallbackValue, resultMissing);
        verify(ctx).proceed("missing.prop");
    }
}
