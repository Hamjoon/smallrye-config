package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.eclipse.microprofile.config.spi.ConfigSource;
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

        // Mock a standard ConfigSource (the inner ConfigValueConfigSource class no longer exists)
        ConfigSource mockSource = Mockito.mock(ConfigSource.class);
        Mockito.when(mockSource.getName()).thenReturn("mySource");
        Mockito.when(mockSource.getOrdinal()).thenReturn(275);
        Mockito.when(mockSource.getValue("my.prop")).thenReturn("myValue");
        // any other property name returns null
        Mockito.when(mockSource.getValue(Mockito.anyString()))
                .thenAnswer(invocation -> {
                    String name = invocation.getArgument(0);
                    return "my.prop".equals(name) ? "myValue" : null;
                });

        // Create the SmallRyeConfigSources instance via reflection (no public ctor)
        Constructor<SmallRyeConfigSources> ctor = SmallRyeConfigSources.class.getDeclaredConstructor();
        ctor.setAccessible(true);
        SmallRyeConfigSources sources = ctor.newInstance();

        // Inject the mocked config source list into the private field 'configSources'
        Field field = SmallRyeConfigSources.class.getDeclaredField("configSources");
        field.setAccessible(true);
        List<ConfigSource> list = Collections.singletonList(mockSource);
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
