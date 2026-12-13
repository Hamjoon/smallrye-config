package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.ConfigSourceInterceptor;
import io.smallrye.config.ConfigSourceInterceptorContext;
import io.smallrye.config.ConfigValue;
import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.MapConfigSource;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Collections;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_withInterceptors_22_STest {

    @Test
    public void testWithInterceptors() {
        // Prepare a mock interceptor that will override the value of "my.prop"
        ConfigSourceInterceptor mockInterceptor = Mockito.mock(ConfigSourceInterceptor.class);
        ConfigValue interceptedValue = ConfigValue.builder()
                .withName("my.prop")
                .withValue("intercepted")
                .withConfigSourceName("mock")
                .build();

        // When the interceptor is asked for "my.prop" it returns the intercepted value,
        // otherwise it returns null so the normal lookup can continue.
        Mockito.when(mockInterceptor.getValue(Mockito.any(ConfigSourceInterceptorContext.class), Mockito.eq("my.prop")))
                .thenReturn(interceptedValue);
        Mockito.when(mockInterceptor.getValue(Mockito.any(ConfigSourceInterceptorContext.class),
                Mockito.argThat(name -> !"my.prop".equals(name))))
                .thenReturn(null);

        // Build a config with a simple property source that contains the original value.
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder()
                .withSources(new MapConfigSource(
                        Collections.singletonMap("my.prop", "original"),
                        100,
                        "test-source"));

        // Verify fluent API: withInterceptors should return the same builder instance.
        SmallRyeConfigBuilder returnedBuilder = builder.withInterceptors(mockInterceptor);
        assertSame("withInterceptors should return the same builder instance", builder, returnedBuilder);

        // Build the config after adding the interceptor.
        SmallRyeConfig config = builder.build();

        // The interceptor should have overridden the value.
        String value = config.getValue("my.prop", String.class);
        assertEquals("intercepted", value);

        // Verify that the interceptor's getValue method was indeed invoked.
        Mockito.verify(mockInterceptor, Mockito.atLeastOnce())
                .getValue(Mockito.any(ConfigSourceInterceptorContext.class), Mockito.eq("my.prop"));
    }
}
