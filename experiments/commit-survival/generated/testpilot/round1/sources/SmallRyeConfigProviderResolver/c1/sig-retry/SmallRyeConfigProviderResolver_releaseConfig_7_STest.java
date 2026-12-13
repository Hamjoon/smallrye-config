package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigProviderResolver;
import org.eclipse.microprofile.config.Config;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class SmallRyeConfigProviderResolver_releaseConfig_7_STest {

    @Test
    public void testReleaseConfig() throws Exception {
        // Obtain the singleton resolver instance and cast it to the concrete class
        SmallRyeConfigProviderResolver resolver = (SmallRyeConfigProviderResolver) SmallRyeConfigProviderResolver.instance();

        // --------------------------------------------------------------------
        // 1) Release a config that is explicitly stored for a custom ClassLoader
        // --------------------------------------------------------------------
        ClassLoader customCl = new ClassLoader() {
        };
        // a mock Config instance – we only need a placeholder object
        Config mockConfig = Mockito.mock(Config.class);

        // Access the private static map that holds the ClassLoader → Config mapping
        Field configsField = SmallRyeConfigProviderResolver.class.getDeclaredField("CONFIGS");
        configsField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<ClassLoader, Config> configs = (Map<ClassLoader, Config>) configsField.get(null);

        // Preserve the original state so we can restore it after the test
        Config previous = configs.remove(customCl);
        try {
            // Put the mock config into the map
            configs.put(customCl, mockConfig);
            assertTrue("Pre‑condition: map must contain the custom ClassLoader",
                    configs.containsKey(customCl));

            // Invoke the method under test
            resolver.releaseConfig(customCl);

            // Verify that the entry has been removed
            assertFalse("After releaseConfig the map must no longer contain the custom ClassLoader",
                    configs.containsKey(customCl));
        } finally {
            // Clean‑up: restore any previous value that might have existed
            if (previous != null) {
                configs.put(customCl, previous);
            } else {
                configs.remove(customCl);
            }
        }

        // --------------------------------------------------------------------
        // 2) Release a config when the supplied ClassLoader is null
        //    (the implementation should fall back to the thread context CL)
        // --------------------------------------------------------------------
        ClassLoader contextCl = Thread.currentThread().getContextClassLoader();
        Config mockContextConfig = Mockito.mock(Config.class);

        // Save and replace any existing entry for the context ClassLoader
        Config previousContext = configs.remove(contextCl);
        try {
            configs.put(contextCl, mockContextConfig);
            assertTrue("Pre‑condition: map must contain the context ClassLoader",
                    configs.containsKey(contextCl));

            // Call releaseConfig with a null argument – it should use the context CL
            resolver.releaseConfig((ClassLoader) null);

            // Verify removal
            assertFalse("After releaseConfig(null) the map must no longer contain the context ClassLoader",
                    configs.containsKey(contextCl));
        } finally {
            // Restore original state
            if (previousContext != null) {
                configs.put(contextCl, previousContext);
            } else {
                configs.remove(contextCl);
            }
        }
    }
}
