package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigSourceInterceptor;
import io.smallrye.config.ConfigSourceInterceptorContext;
import org.eclipse.microprofile.config.spi.ConfigSource;   // <-- corrected import
import org.junit.Test;

import java.util.Collections;
import java.util.Map;

import static org.junit.Assert.*;

public class SmallRyeConfig_interceptorChain_47_STest {

    @Test
    public void testInterceptorChain() {
        // ----- a simple config source -------------------------------------------------
        ConfigSource source = new ConfigSource() {
            @Override
            public Map<String, String> getProperties() {
                return Collections.singletonMap("my.prop", "original");
            }

            @Override
            public String getValue(String name) {
                return "my.prop".equals(name) ? "original" : null;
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

        // ----- interceptor that upper‑cases the value ---------------------------------
        class UpperCaseInterceptor implements ConfigSourceInterceptor {
            @Override
            public ConfigValue getValue(ConfigSourceInterceptorContext context, String name) {
                ConfigValue value = context.proceed(name);
                if (value != null && value.getValue() != null) {
                    return ConfigValue.builder()
                            .withName(name)
                            .withValue(value.getValue().toUpperCase())
                            .withConfigSourceName("uppercase")
                            .build();
                }
                return value;
            }
        }

        // ----- interceptor that adds a prefix -----------------------------------------
        class PrefixInterceptor implements ConfigSourceInterceptor {
            @Override
            public ConfigValue getValue(ConfigSourceInterceptorContext context, String name) {
                ConfigValue value = context.proceed(name);
                if (value != null && value.getValue() != null) {
                    return ConfigValue.builder()
                            .withName(name)
                            .withValue("intercepted-" + value.getValue())
                            .withConfigSourceName("prefix")
                            .build();
                }
                return value;
            }
        }

        // Build the configuration with the source and the two interceptors.
        // Lower priority number runs first, so UpperCase (100) runs before Prefix (200).
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(source)
                .withInterceptors(
                        new SmallRyeConfigBuilder.InterceptorWithPriority(new UpperCaseInterceptor(), 100),
                        new SmallRyeConfigBuilder.InterceptorWithPriority(new PrefixInterceptor(), 200))
                .build();

        // Obtain the interceptor chain context and resolve the property.
        ConfigSourceInterceptorContext chain = config.interceptorChain();
        ConfigValue result = chain.getValue("my.prop");

        // Verify that both interceptors have been applied in the expected order.
        // UpperCase first -> "ORIGINAL", then Prefix -> "intercepted-ORIGINAL".
        assertNotNull("Resulting ConfigValue must not be null", result);
        assertEquals("intercepted-ORIGINAL", result.getValue());

        // Also verify that the regular config API yields the same transformed value.
        assertEquals("intercepted-ORIGINAL", config.getValue("my.prop"));
    }
}
