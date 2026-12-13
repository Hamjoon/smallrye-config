package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.ConfigSourceInterceptor;
import io.smallrye.config.ConfigSourceInterceptorContext;
import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SmallRyeConfig_getConfigValue_17_SBTest {

    @Test
    public void testGetConfigValue() {
        // Interceptor that supplies a ConfigValue for "my.key" and delegates otherwise
        ConfigSourceInterceptor testInterceptor = new ConfigSourceInterceptor() {
            @Override
            public ConfigValue getValue(ConfigSourceInterceptorContext context, String name) {
                if ("my.key".equals(name)) {
                    return ConfigValue.builder()
                            .withName(name)
                            .withValue("myValue")
                            .build();
                }
                // delegate to the next interceptor / config source chain
                return context.proceed(name);
            }

            @Override
            public int getPriority() {
                // default priority – not important for this test
                return 0;
            }
        };

        // Build a SmallRyeConfig that only contains the above interceptor
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withInterceptors(testInterceptor)
                .build();

        // 1. The key that the interceptor knows about should be resolved to the supplied value
        ConfigValue found = config.getConfigValue("my.key");
        assertThat(found, notNullValue());
        assertThat(found.getName(), is("my.key"));
        assertThat(found.getValue(), is("myValue"));

        // 2. An unknown key should result in a ConfigValue that only contains the name
        ConfigValue missing = config.getConfigValue("unknown.key");
        assertThat(missing, notNullValue());
        assertThat(missing.getName(), is("unknown.key"));
        assertThat(missing.getValue(), nullValue());

        // Ensure the two ConfigValue instances are distinct
        assertThat(found, not(sameInstance(missing)));
    }
}
