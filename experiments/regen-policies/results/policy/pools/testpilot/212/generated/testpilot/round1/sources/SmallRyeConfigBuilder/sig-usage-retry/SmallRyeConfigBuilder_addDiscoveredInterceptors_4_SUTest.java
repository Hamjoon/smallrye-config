package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.ConfigSourceInterceptorFactory;
import io.smallrye.config.ConfigSourceInterceptor;
import io.smallrye.config.ConfigSourceInterceptorContext;
import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigSource;
import org.junit.Test;
import org.junit.After;
import org.junit.Before;

import java.io.IOException;
import java.io.PrintWriter;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.Iterator;
import java.util.Map;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_addDiscoveredInterceptors_4_SUTest {

    private Path tempDir;
    private URLClassLoader testClassLoader;

    @Before
    public void setUp() throws IOException {
        // create a temporary directory that will act as a class‑path containing the service definition
        tempDir = Files.createTempDirectory("srye-test");
        Path metaInf = tempDir.resolve("META-INF/services");
        Files.createDirectories(metaInf);
        // write the service file for ConfigSourceInterceptorFactory
        Path serviceFile = metaInf.resolve(ConfigSourceInterceptorFactory.class.getName());
        try (PrintWriter out = new PrintWriter(Files.newBufferedWriter(serviceFile))) {
            out.println(TestInterceptorFactory.class.getName());
        }
        // a class‑loader that can load the service file and the test factory class
        testClassLoader = new URLClassLoader(new URL[] { tempDir.toUri().toURL() }, getClass().getClassLoader());
    }

    @After
    public void tearDown() throws IOException {
        if (testClassLoader != null) {
            testClassLoader.close();
        }
        if (tempDir != null) {
            Files.walk(tempDir)
                 .sorted((a, b) -> b.compareTo(a)) // delete children before parents
                 .forEach(p -> {
                     try { Files.deleteIfExists(p); } catch (IOException ignored) {}
                 });
        }
    }

    @Test
    public void testAddDiscoveredInterceptors() {
        // a simple config source with a single property
        ConfigSource source = new TestConfigSource("test-source",
                Collections.singletonMap("my.prop", "original"));

        // build the configuration using the custom class‑loader that contains our interceptor factory
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .forClassLoader(testClassLoader)          // make the builder use the test CL
                .withSources(source)                      // add the source
                .addDiscoveredInterceptors()              // discover and register our interceptor
                .build();

        // the interceptor prefixes the value with "intercepted-"
        String value = config.getValue("my.prop", String.class);
        assertEquals("intercepted-original", value);
    }

    // -------------------------------------------------------------------------
    // Simple ConfigSource implementation used by the test
    // -------------------------------------------------------------------------
    private static class TestConfigSource implements ConfigSource {
        private final String name;
        private final Map<String, String> properties;

        TestConfigSource(String name, Map<String, String> properties) {
            this.name = name;
            this.properties = properties;
        }

        @Override
        public Map<String, String> getProperties() {
            return properties;
        }

        @Override
        public String getValue(String propertyName) {
            return properties.get(propertyName);
        }

        @Override
        public String getName() {
            return name;
        }

        @Override
        public int getOrdinal() {
            // default ordinal for user‑provided sources
            return 100;
        }
    }

    // -------------------------------------------------------------------------
    // Test interceptor factory – discovered via ServiceLoader
    // -------------------------------------------------------------------------
    public static class TestInterceptorFactory implements ConfigSourceInterceptorFactory {
        @Override
        public ConfigSourceInterceptor getInterceptor(ConfigSourceInterceptorContext context) {
            return new ConfigSourceInterceptor() {
                @Override
                public ConfigValue getValue(ConfigSourceInterceptorContext ctx, String name) {
                    ConfigValue original = ctx.proceed(name);
                    if (original == null) {
                        return null;
                    }
                    // prepend a marker so the test can verify the interceptor was applied
                    return ConfigValue.builder()
                            .withName(original.getName())
                            .withValue("intercepted-" + original.getValue())
                            .withConfigSourceName(original.getConfigSourceName())
                            .build();
                }

                @Override
                public Iterator<ConfigValue> iterateValues(ConfigSourceInterceptorContext ctx) {
                    // delegate to the next interceptor without modification
                    return ctx.iterateValues();
                }
            };
        }
    }
}
