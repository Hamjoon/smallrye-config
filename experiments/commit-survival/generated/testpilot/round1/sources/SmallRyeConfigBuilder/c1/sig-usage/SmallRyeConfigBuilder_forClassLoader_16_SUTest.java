package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.IOException;
import java.net.URL;
import java.util.Collections;
import java.util.Enumeration;

/**
 * Tests for {@link SmallRyeConfigBuilder#forClassLoader(ClassLoader)}.
 */
public class SmallRyeConfigBuilder_forClassLoader_16_SUTest {

    /**
     * A {@link ClassLoader} that records whether {@code getResources} has been invoked.
     */
    private static class TestClassLoader extends ClassLoader {
        boolean getResourcesCalled = false;

        @Override
        public Enumeration<URL> getResources(String name) throws IOException {
            getResourcesCalled = true;
            // Return an empty enumeration – we are only interested in the fact that the method was called.
            return Collections.emptyEnumeration();
        }
    }

    @Test
    public void testForClassLoader() {
        // Arrange: create a test class loader that records calls to getResources()
        TestClassLoader testClassLoader = new TestClassLoader();

        // Act: build a SmallRyeConfig using the test class loader.
        // Adding the default sources forces the builder to look for class‑path resources
        // (e.g. META-INF/microprofile-config.properties) via the supplied ClassLoader.
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .forClassLoader(testClassLoader)
                .addDefaultSources()          // triggers class‑loader resource lookup
                .addDefaultInterceptors()     // not strictly required for this test
                .build();

        // Assert: the builder should have used the supplied ClassLoader.
        assertTrue("The custom ClassLoader should have been used to load resources",
                testClassLoader.getResourcesCalled);

        // Also verify that a non‑null config instance was produced.
        assertNotNull("Config should not be null after building", config);
    }
}
