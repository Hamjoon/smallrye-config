package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.ConfigSourceInterceptorFactory;
import io.smallrye.config.ConfigSourceInterceptor;
import io.smallrye.config.ConfigSourceInterceptorContext;
import io.smallrye.config.SecretKeysHandler;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.*;
import java.lang.reflect.Field;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.*;
import java.util.List;

/**
 * Tests the {@code SmallRyeConfigBuilder#addDiscoveredSecretKeysHandlers()} method.
 *
 * The test creates a temporary {@code META-INF/services} file that registers a
 * custom {@code SecretKeysHandler}. By installing a {@link URLClassLoader}
 * containing that file as the thread‑context class loader, the builder's
 * {@code ServiceLoader} call discovers the handler. The test then verifies that
 * the handler has been added to the builder's internal list of
 * {@link ConfigSourceInterceptorFactory} instances and that the method returns
 * the same builder (fluent API).
 */
public class SmallRyeConfigBuilder_addDiscoveredSecretKeysHandlers_5_STest {

    // ----------------------------------------------------------------------
    // Test helper – a minimal SecretKeysHandler implementation
    // ----------------------------------------------------------------------
    public static class TestSecretKeysHandler implements SecretKeysHandler {
        @Override
        public ConfigSourceInterceptor getConfigSourceInterceptor(ConfigSourceInterceptorContext context) {
            // No‑op interceptor – the test only cares that the instance is registered.
            return null;
        }

        @Override
        public String getName() {
            // Simple name for the handler – required by the SecretKeysHandler contract.
            return "test-secret-keys-handler";
        }
    }

    @Test
    public void testAddDiscoveredSecretKeysHandlers() throws Exception {
        // --------------------------------------------------------------
        // 1. Prepare a temporary META-INF/services entry for SecretKeysHandler
        // --------------------------------------------------------------
        Path tempDir = Files.createTempDirectory("srye-test");
        Path metaInf = Files.createDirectories(tempDir.resolve("META-INF/services"));
        Path serviceFile = metaInf.resolve(SecretKeysHandler.class.getName());
        Files.write(serviceFile,
                (TestSecretKeysHandler.class.getName() + System.lineSeparator()).getBytes());

        // --------------------------------------------------------------
        // 2. Install a URLClassLoader that sees the temporary services file
        // --------------------------------------------------------------
        URLClassLoader testCl = new URLClassLoader(new URL[] { tempDir.toUri().toURL() },
                Thread.currentThread().getContextClassLoader());
        Thread.currentThread().setContextClassLoader(testCl);

        // --------------------------------------------------------------
        // 3. Create the builder and capture the interceptor list before the call
        // --------------------------------------------------------------
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        List<?> before = getInterceptorFactoryList(builder);

        // --------------------------------------------------------------
        // 4. Invoke the method under test
        // --------------------------------------------------------------
        SmallRyeConfigBuilder returned = builder.addDiscoveredSecretKeysHandlers();

        // --------------------------------------------------------------
        // 5. Verify fluent return value
        // --------------------------------------------------------------
        assertSame("addDiscoveredSecretKeysHandlers should return the same builder", builder, returned);

        // --------------------------------------------------------------
        // 6. Capture the interceptor list after the call and perform assertions
        // --------------------------------------------------------------
        List<?> after = getInterceptorFactoryList(builder);
        assertNotNull("Interceptor list must not be null", after);
        assertTrue("Interceptor list should have grown", after.size() > before.size());

        // The newly added element must be an instance of our test handler
        boolean found = after.stream()
                .anyMatch(o -> o != null && o.getClass().equals(TestSecretKeysHandler.class));
        assertTrue("Discovered SecretKeysHandler should be present in the interceptor factories", found);
    }

    /**
     * Retrieves the private {@code List<ConfigSourceInterceptorFactory>} from the builder
     * using reflection. The field name differs between SmallRye Config versions
     * (e.g., {@code configSourceInterceptorFactories} or {@code interceptorFactories}),
     * so this method tries both possibilities.
     */
    @SuppressWarnings("unchecked")
    private static List<?> getInterceptorFactoryList(SmallRyeConfigBuilder builder) throws Exception {
        Class<?> cls = builder.getClass();
        Field field = null;
        try {
            field = cls.getDeclaredField("configSourceInterceptorFactories");
        } catch (NoSuchFieldException ignored) {
            // try the alternative name used in older versions
            for (Field f : cls.getDeclaredFields()) {
                if (List.class.isAssignableFrom(f.getType())
                        && f.getName().toLowerCase().contains("interceptor")) {
                    field = f;
                    break;
                }
            }
        }
        if (field == null) {
            throw new IllegalStateException("Could not locate interceptor factories list in SmallRyeConfigBuilder");
        }
        field.setAccessible(true);
        return (List<?>) field.get(builder);
    }
}
