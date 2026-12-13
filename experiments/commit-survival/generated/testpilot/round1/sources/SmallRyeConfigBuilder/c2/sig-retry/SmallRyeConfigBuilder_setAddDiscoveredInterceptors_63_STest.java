package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import org.eclipse.microprofile.config.spi.ConfigSourceInterceptorFactory;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.Assert.assertSame;

/**
 * Tests for {@link SmallRyeConfigBuilder#setAddDiscoveredInterceptors(boolean)}.
 */
public class SmallRyeConfigBuilder_setAddDiscoveredInterceptors_63_STest {

    @Test
    public void testSetAddDiscoveredInterceptors() throws Exception {
        // -----------------------------------------------------------------
        // 1. Build a config with the default behaviour (discovered interceptors enabled)
        // -----------------------------------------------------------------
        SmallRyeConfig defaultConfig = (SmallRyeConfig) new SmallRyeConfigBuilder()
                .build();

        List<?> defaultFactories = getInterceptorFactories(defaultConfig);
        // At least one discovered interceptor (e.g. ProfileConfigSourceInterceptor) should be present
        assertThat("Default config should contain at least one discovered interceptor",
                defaultFactories, hasSize(greaterThanOrEqualTo(1)));

        // -----------------------------------------------------------------
        // 2. Build a config with discovered interceptors disabled and a single custom factory
        // -----------------------------------------------------------------
        ConfigSourceInterceptorFactory customFactory = Mockito.mock(ConfigSourceInterceptorFactory.class);

        SmallRyeConfig disabledConfig = (SmallRyeConfig) new SmallRyeConfigBuilder()
                .setAddDiscoveredInterceptors(false)               // the method under test
                .addConfigSourceInterceptorFactory(customFactory) // add our own factory explicitly
                .build();

        List<?> disabledFactories = getInterceptorFactories(disabledConfig);
        // Only the custom factory should be present
        assertThat("Config with discovery disabled should contain exactly the custom factory",
                disabledFactories, hasSize(1));
        assertSame("The factory present must be the custom one we added",
                customFactory, disabledFactories.get(0));
    }

    /**
     * Uses reflection to obtain the list of {@code ConfigSourceInterceptorFactory}
     * instances that a {@link SmallRyeConfig} holds internally.
     *
     * @param config the config instance
     * @return the list of interceptor factories
     * @throws Exception if reflection fails
     */
    @SuppressWarnings("unchecked")
    private static List<?> getInterceptorFactories(SmallRyeConfig config) throws Exception {
        Field field = SmallRyeConfig.class.getDeclaredField("configSourceInterceptorFactories");
        field.setAccessible(true);
        return (List<?>) field.get(config);
    }
}
