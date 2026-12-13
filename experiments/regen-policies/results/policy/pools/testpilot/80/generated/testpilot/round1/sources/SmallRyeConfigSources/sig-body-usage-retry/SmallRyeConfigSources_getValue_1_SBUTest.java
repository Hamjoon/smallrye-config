package io.smallrye.config;

import io.smallrye.config.ConfigSourceInterceptorContext;
import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigValueConfigSource;
import io.smallrye.config.ConfigSourceWithPriority;
import org.junit.Test;
import static org.junit.Assert.assertSame;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.List;

/**
 * Tests for {@link SmallRyeConfigSources#getValue(ConfigSourceInterceptorContext, String)}.
 */
public class SmallRyeConfigSources_getValue_1_SBUTest {

    @Test
    public void testGetValue() {
        // ---------- Scenario 1: a ConfigSource returns a ConfigValue ----------
        ConfigSourceInterceptorContext ctx1 = Mockito.mock(ConfigSourceInterceptorContext.class);

        // Mock the ConfigSourceWithPriority objects that delegate to ConfigValueConfigSource behaviour
        ConfigSourceWithPriority src0 = Mockito.mock(ConfigSourceWithPriority.class);
        ConfigSourceWithPriority src1 = Mockito.mock(ConfigSourceWithPriority.class);

        // original ConfigValue returned by the source (deep stub to mock the builder chain)
        ConfigValue original = Mockito.mock(ConfigValue.class, Mockito.RETURNS_DEEP_STUBS);
        ConfigValue built = Mockito.mock(ConfigValue.class);

        // Simulate: original.from().withConfigSourcePosition(1).build() -> built
        Mockito.when(original.from().withConfigSourcePosition(1).build()).thenReturn(built);

        // src0 yields nothing, src1 yields the original ConfigValue
        Mockito.when(src0.getConfigValue("my.prop")).thenReturn(null);
        Mockito.when(src1.getConfigValue("my.prop")).thenReturn(original);

        List<ConfigSourceWithPriority> sources = new ArrayList<>();
        sources.add(src0);
        sources.add(src1);
        // The second argument (includeOrdinal) is not relevant for this test – use false
        SmallRyeConfigSources configSources = new SmallRyeConfigSources(sources, false);

        ConfigValue result1 = configSources.getValue(ctx1, "my.prop");
        assertSame("The built ConfigValue should be returned when a source provides a value", built, result1);
        // The interceptor context must not be consulted when a value is found
        Mockito.verify(ctx1, Mockito.never()).proceed(Mockito.anyString());

        // ---------- Scenario 2: no ConfigSource provides a value, delegate to context ----------
        ConfigSourceInterceptorContext ctx2 = Mockito.mock(ConfigSourceInterceptorContext.class);
        ConfigValue delegated = Mockito.mock(ConfigValue.class);
        Mockito.when(ctx2.proceed("other.prop")).thenReturn(delegated);

        // Both sources return null for the new property name
        Mockito.when(src0.getConfigValue("other.prop")).thenReturn(null);
        Mockito.when(src1.getConfigValue("other.prop")).thenReturn(null);

        ConfigValue result2 = configSources.getValue(ctx2, "other.prop");
        assertSame("When no source supplies a value, the result should come from the interceptor context",
                delegated, result2);
        Mockito.verify(ctx2).proceed("other.prop");
    }
}
