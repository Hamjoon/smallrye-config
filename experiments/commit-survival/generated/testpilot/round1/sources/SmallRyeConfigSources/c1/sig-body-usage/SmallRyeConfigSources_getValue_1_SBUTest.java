package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigSources;
import io.smallrye.config.ConfigValue;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

public class SmallRyeConfigSources_getValue_1_SBUTest {

    @Test
    public void testGetValue() throws Exception {
        // ----- Arrange -------------------------------------------------------
        // Mock the interceptor context (not used by the implementation)
        ConfigSourceInterceptorContext ctx = Mockito.mock(ConfigSourceInterceptorContext.class);

        // Build a real ConfigValue that will be returned by the mocked ConfigSource
        ConfigValue original = ConfigValue.builder()
                .withName("my.prop")
                .withValue("myValue")
                .withConfigSourceName("mySource")
                .withConfigSourceOrdinal(275)
                .build();

        // Mock the inner ConfigValueConfigSource used by SmallRyeConfigSources
        SmallRyeConfigSources.ConfigValueConfigSource mockSource =
                Mockito.mock(SmallRyeConfigSources.ConfigValueConfigSource.class);
        Mockito.when(mockSource.getConfigValue("my.prop")).thenReturn(original);
        // any other property name returns null
        Mockito.when(mockSource.getConfigValue(Mockito.anyString()))
                .thenAnswer(invocation -> {
                    String name = invocation.getArgument(0);
                    return "my.prop".equals(name) ? original : null;
                });

        // Create the SmallRyeConfigSources instance via reflection (no public ctor)
        Constructor<SmallRyeConfigSources> ctor = SmallRyeConfigSources.class.getDeclaredConstructor();
        ctor.setAccessible(true);
        SmallRyeConfigSources sources = ctor.newInstance();

        // Inject the mocked config source list into the private field 'configSources'
        Field field = SmallRyeConfigSources.class.getDeclaredField("configSources");
        field.setAccessible(true);
        List<SmallRyeConfigSources.ConfigValueConfigSource> list = Collections.singletonList(mockSource);
        field.set(sources, list);

        // ----- Act -----------------------------------------------------------
        ConfigValue result = sources.getValue(ctx, "my.prop");

        // ----- Assert --------------------------------------------------------
        assertNotNull("Resulting ConfigValue must not be null", result);
        assertEquals("my.prop", result.getName());
        assertEquals("myValue", result.getValue());
        assertEquals("mySource", result.getConfigSourceName());
        assertEquals(275, result.getConfigSourceOrdinal());
        // The position should be 0 because the mock source is the first (and only) entry
        assertEquals(0, result.getConfigSourcePosition());
    }
}
