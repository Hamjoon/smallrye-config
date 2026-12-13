package io.smallrye.config;

import io.smallrye.config.PropertiesLocationConfigSourceFactory;
import org.eclipse.microprofile.config.ConfigValue;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class PropertiesLocationConfigSourceFactory_getConfigSources_2_STest {

    @Test
    public void testGetConfigSources() throws Exception {
        // -----------------------------------------------------------------
        // 1. Create a temporary properties file with a known key/value pair
        // -----------------------------------------------------------------
        Path tempFile = Files.createTempFile("test-config", ".properties");
        Files.writeString(tempFile, "foo=bar\n");

        // Build the location string expected by the factory (file URI)
        String location = tempFile.toUri().toString(); // e.g. "file:/tmp/....properties"

        // -----------------------------------------------------------------
        // 2. Mock ConfigSourceContext (using reflection to avoid a compile‑time
        //    dependency on the class that may be missing from the test classpath)
        // -----------------------------------------------------------------
        // Load the ConfigSourceContext class by name
        Class<?> ctxClass = Class.forName("org.eclipse.microprofile.config.spi.ConfigSourceContext");

        // Mock ConfigValue that will be returned for the "smallrye.config.locations" key
        ConfigValue configValue = Mockito.mock(ConfigValue.class);
        Mockito.when(configValue.getValue()).thenReturn(location);

        // Create a mock ConfigSourceContext with a custom Answer that returns the
        // ConfigValue and the current thread's context ClassLoader when the
        // appropriate methods are invoked.
        Object context = Mockito.mock(ctxClass, invocation -> {
            String methodName = invocation.getMethod().getName();
            if ("getValue".equals(methodName) && invocation.getArguments().length == 1) {
                Object arg = invocation.getArgument(0);
                if ("smallrye.config.locations".equals(arg)) {
                    return configValue;
                }
            }
            if ("getClassLoader".equals(methodName) && invocation.getArguments().length == 0) {
                return Thread.currentThread().getContextClassLoader();
            }
            // Default behaviour for any other method
            return null;
        });

        // -----------------------------------------------------------------
        // 3. Invoke the factory via reflection (again to avoid compile‑time
        //    coupling to the missing type)
        // -----------------------------------------------------------------
        PropertiesLocationConfigSourceFactory factory = new PropertiesLocationConfigSourceFactory();
        Method getConfigSources = PropertiesLocationConfigSourceFactory.class
                .getMethod("getConfigSources", ctxClass);
        @SuppressWarnings("unchecked")
        Iterable<ConfigSource> iterable = (Iterable<ConfigSource>) getConfigSources.invoke(factory, context);

        // -----------------------------------------------------------------
        // 4. Collect the results and perform assertions
        // -----------------------------------------------------------------
        List<ConfigSource> sources = new ArrayList<>();
        iterable.forEach(sources::add);

        // At least one ConfigSource must be produced
        assertThat("No ConfigSource was produced", sources, is(not(empty())));

        // Find the ConfigSource that originates from our temporary file
        ConfigSource fileSource = sources.stream()
                .filter(cs -> cs.getName().contains(tempFile.getFileName().toString()))
                .findFirst()
                .orElse(null);

        assertNotNull("ConfigSource for the temporary file was not found", fileSource);
        assertEquals("Property value mismatch", "bar", fileSource.getValue("foo"));

        // Clean up the temporary file
        Files.deleteIfExists(tempFile);
    }
}
