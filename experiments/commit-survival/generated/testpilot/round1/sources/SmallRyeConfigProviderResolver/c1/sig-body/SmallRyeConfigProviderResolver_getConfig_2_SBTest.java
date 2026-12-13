package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigProviderResolver;
import org.eclipse.microprofile.config.Config;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class SmallRyeConfigProviderResolver_getConfig_2_SBTest {

    @Test
    public void testGetConfig() throws Exception {
        // Create the resolver instance
        SmallRyeConfigProviderResolver resolver = new SmallRyeConfigProviderResolver();

        // Prepare a mock Config instance
        Config mockConfig = org.mockito.Mockito.mock(Config.class);

        // Use the current thread's context class loader as the test class loader
        ClassLoader testClassLoader = Thread.currentThread().getContextClassLoader();

        // --------------------------------------------------------------------
        // Inject a pre‑populated map into the resolver so that the call to
        // getConfig(ClassLoader) will find the mock Config without invoking the
        // internal factory logic (which would require a full SmallRye setup).
        // --------------------------------------------------------------------
        // The field name in SmallRyeConfigProviderResolver is "configsForClassLoader".
        Field mapField = SmallRyeConfigProviderResolver.class.getDeclaredField("configsForClassLoader");
        mapField.setAccessible(true);

        @SuppressWarnings("unchecked")
        Map<ClassLoader, Config> injectedMap = new HashMap<>();
        injectedMap.put(testClassLoader, mockConfig);
        mapField.set(resolver, injectedMap);

        // --------------------------------------------------------------------
        // Invoke the method under test
        // --------------------------------------------------------------------
        Config returned = resolver.getConfig(testClassLoader);

        // --------------------------------------------------------------------
        // Verify that the resolver returned the exact Config instance we injected.
        // --------------------------------------------------------------------
        assertSame("The resolver should return the Config that was cached for the given ClassLoader",
                mockConfig, returned);
    }
}
