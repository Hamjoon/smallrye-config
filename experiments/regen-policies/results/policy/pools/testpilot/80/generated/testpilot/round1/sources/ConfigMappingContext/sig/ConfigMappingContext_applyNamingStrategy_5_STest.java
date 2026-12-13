package io.smallrye.config;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.ConfigMappingContext;
import io.smallrye.config.ConfigMappingInterface;
import org.eclipse.microprofile.config.Config;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.function.Function;

import static org.junit.Assert.*;

public class ConfigMappingContext_applyNamingStrategy_5_STest {

    @Test
    public void testApplyNamingStrategy() throws Exception {
        // -----------------------------------------------------------------
        // Prepare a dummy ConfigMappingInterface (mock is sufficient)
        // -----------------------------------------------------------------
        ConfigMappingInterface dummyMapping = org.mockito.Mockito.mock(ConfigMappingInterface.class);

        // -----------------------------------------------------------------
        // Prepare a dummy Config (mock is sufficient)
        // -----------------------------------------------------------------
        Config dummyConfig = org.mockito.Mockito.mock(Config.class);

        // -----------------------------------------------------------------
        // Instantiate ConfigMappingContext via reflection.
        // The public API does not expose a simple constructor for tests,
        // therefore we locate any constructor that can accept the two
        // mocked arguments (or nulls) and make it accessible.
        // -----------------------------------------------------------------
        Constructor<ConfigMappingContext> ctor = null;
        for (Constructor<?> c : ConfigMappingContext.class.getDeclaredConstructors()) {
            Class<?>[] params = c.getParameterTypes();
            if (params.length == 2 &&
                ConfigMappingInterface.class.isAssignableFrom(params[0]) &&
                Config.class.isAssignableFrom(params[1])) {
                // found a suitable constructor
                //noinspection unchecked
                ctor = (Constructor<ConfigMappingContext>) c;
                break;
            }
        }
        // Fallback: try a no‑arg constructor (some implementations provide it)
        if (ctor == null) {
            for (Constructor<?> c : ConfigMappingContext.class.getDeclaredConstructors()) {
                if (c.getParameterCount() == 0) {
                    //noinspection unchecked
                    ctor = (Constructor<ConfigMappingContext>) c;
                    break;
                }
            }
        }
        assertNotNull("Unable to locate a suitable ConfigMappingContext constructor", ctor);
        ctor.setAccessible(true);
        ConfigMappingContext context;
        if (ctor.getParameterCount() == 2) {
            context = ctor.newInstance(dummyMapping, dummyConfig);
        } else {
            context = ctor.newInstance();
        }

        // -----------------------------------------------------------------
        // Locate the private NamingStrategy field inside the context.
        // -----------------------------------------------------------------
        Field namingStrategyField = null;
        for (Field f : ConfigMappingContext.class.getDeclaredFields()) {
            if (ConfigMapping.NamingStrategy.class.isAssignableFrom(f.getType())) {
                namingStrategyField = f;
                break;
            }
        }
        assertNotNull("NamingStrategy field not found in ConfigMappingContext", namingStrategyField);
        namingStrategyField.setAccessible(true);

        // Initially the field may be null or have a default value – we don't assert its state.

        // -----------------------------------------------------------------
        // Define a custom NamingStrategy that simply upper‑cases the supplied name.
        // -----------------------------------------------------------------
        ConfigMapping.NamingStrategy upperCaseStrategy = new ConfigMapping.NamingStrategy() {
            @Override
            public String apply(String name) {
                return name == null ? null : name.toUpperCase();
            }
        };

        // -----------------------------------------------------------------
        // Apply the custom strategy using the method under test.
        // -----------------------------------------------------------------
        ConfigMapping.NamingStrategy returned = context.applyNamingStrategy(upperCaseStrategy);

        // -----------------------------------------------------------------
        // Verify that the method returns exactly the strategy we passed.
        // -----------------------------------------------------------------
        assertSame("applyNamingStrategy should return the supplied strategy", upperCaseStrategy, returned);

        // -----------------------------------------------------------------
        // Verify that the internal field now holds the custom strategy.
        // -----------------------------------------------------------------
        Object fieldValue = namingStrategyField.get(context);
        assertSame("Internal namingStrategy field should be updated to the supplied strategy",
                upperCaseStrategy, fieldValue);

        // -----------------------------------------------------------------
        // Additional sanity check: the strategy should behave as expected.
        // -----------------------------------------------------------------
        assertEquals("HELLO", upperCaseStrategy.apply("hello"));
    }
}
