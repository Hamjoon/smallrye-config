package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.ConfigSourceInterceptor;
import io.smallrye.config.ConfigSourceInterceptorContext;
import org.eclipse.microprofile.config.spi.ConfigSource;   // <-- corrected import
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.Collections;
import java.util.Map;

/**
 * Tests for {@link SmallRyeConfigBuilder#withInterceptors(ConfigSourceInterceptor...)}.
 */
public class SmallRyeConfigBuilder_withInterceptors_22_STest {

    @Test
    public void testWithInterceptors() {
        // a simple config source that provides a single property
        ConfigSource source = new ConfigSource() {
            @Override
            public Map<String, String> getProperties() {
                return Collections.singletonMap("my.prop", "original");
            }

            @Override
            public String getValue(String name) {
                return getProperties().get(name);
            }

            @Override
            public String getName() {
                return "test-source";
            }

            @Override
            public int getOrdinal() {
                return 100;
            }
        };

        // a mock interceptor that overrides any value with "intercepted"
        ConfigSourceInterceptor interceptor = Mockito.mock(ConfigSourceInterceptor.class);
        Mockito.when(interceptor.getValue(Mockito.any(ConfigSourceInterceptorContext.class), Mockito.eq("my.prop")))
                .thenReturn("intercepted");

        // build the configuration with the source and the interceptor
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder()
                .withSources(source)
                .withInterceptors(interceptor);

        SmallRyeConfig config = builder.build();

        // the value should be the one returned by the interceptor, not the original source
        String value = config.getValue("my.prop", String.class);
        assertEquals("intercepted", value);

        // verify that the interceptor was actually invoked
        Mockito.verify(interceptor).getValue(Mockito.any(ConfigSourceInterceptorContext.class), Mockito.eq("my.prop"));
    }
}
