package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.net.URI;
import java.util.*;

import org.eclipse.microprofile.config.spi.ConfigSource;

/**
 * Tests for {@link AbstractLocationConfigSourceFactory}.
 */
public class AbstractLocationConfigSourceFactoryTest {

    /**
     * Minimal concrete implementation of {@link AbstractLocationConfigSourceFactory}
     * that records the arguments passed to {@code loadConfigSources(String[],int)}.
     */
    private static class TestFactory extends AbstractLocationConfigSourceFactory {
        String[] capturedLocations;
        int capturedOrdinal;

        @Override
        protected String[] getFileExtensions() {
            // Not used in the tests
            return new String[0];
        }

        @Override
        protected ConfigSource loadConfigSource(java.net.URL url, int ordinal) {
            // Not used in the tests
            throw new UnsupportedOperationException();
        }

        @Override
        protected List<ConfigSource> loadConfigSources(String[] locations, int ordinal) {
            // Capture arguments for verification and return a dummy list
            this.capturedLocations = locations;
            this.capturedOrdinal = ordinal;
            return Collections.singletonList(new DummyConfigSource("generated-" + Arrays.toString(locations)));
        }

        // The other overloads are inherited and delegate to the above method,
        // which is sufficient for our test scenario.
    }

    /**
     * Simple {@link ConfigSource} implementation used in the tests.
     */
    private static class DummyConfigSource implements ConfigSource {
        private final String name;

        DummyConfigSource(String name) {
            this.name = name;
        }

        @Override
        public Map<String, String> getProperties() {
            return Collections.emptyMap();
        }

        @Override
        public String getValue(String propertyName) {
            return null;
        }

        @Override
        public String getName() {
            return name;
        }

        @Override
        public int getOrdinal() {
            return 0;
        }
    }

    /**
     * Simple {@link ConfigSourceContext} implementation that returns a pre‑configured {@link ConfigValue}
     * for a given property name.
     */
    private static class SimpleConfigSourceContext implements ConfigSourceContext {
        private final Map<String, ConfigValue> values = new HashMap<>();

        void addValue(String name, ConfigValue value) {
            values.put(name, value);
        }

        @Override
        public ConfigValue getValue(String name) {
            return values.get(name);
        }

        @Override
        public Iterator<String> iterateNames() {
            return values.keySet().iterator();
        }

        // The default methods defined in the interface are sufficient for the test.
    }

    /**
     * Helper method to create a {@link ConfigValue} proxy that returns the supplied
     * {@code value} and {@code ordinal}.
     */
    private static ConfigValue configValue(final String value, final int ordinal) {
        InvocationHandler handler = new InvocationHandler() {
            @Override
            public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
                switch (method.getName()) {
                    case "getValue":
                        return value;
                    case "getConfigSourceOrdinal":
                        return ordinal;
                    // Provide reasonable defaults for any other method that might be called.
                    default:
                        // For methods returning primitives return zero/false, otherwise null.
                        Class<?> returnType = method.getReturnType();
                        if (returnType.isPrimitive()) {
                            if (returnType == boolean.class) return false;
                            if (returnType == byte.class) return (byte) 0;
                            if (returnType == short.class) return (short) 0;
                            if (returnType == int.class) return 0;
                            if (returnType == long.class) return 0L;
                            if (returnType == float.class) return 0f;
                            if (returnType == double.class) return 0d;
                            if (returnType == char.class) return '\0';
                        }
                        return null;
                }
            }
        };
        return (ConfigValue) Proxy.newProxyInstance(
                ConfigValue.class.getClassLoader(),
                new Class<?>[]{ConfigValue.class},
                handler);
    }

    @Test
    public void testFailOnMissingFileIsTrue() {
        TestFactory factory = new TestFactory();
        assertTrue("failOnMissingFile should return true", factory.failOnMissingFile());
    }

    @Test
    public void testGetConfigSourcesReturnsEmptyWhenNoValue() {
        TestFactory factory = new TestFactory();

        SimpleConfigSourceContext ctx = new SimpleConfigSourceContext();
        // No value is put into the context -> getValue will return null
        ctx.addValue(SmallRyeConfig.SMALLRYE_CONFIG_LOCATIONS, configValue(null, 0));

        Iterable<ConfigSource> sources = factory.getConfigSources(ctx);
        assertNotNull(sources);
        assertThat(sources, is(emptyIterable()));
    }

    @Test
    public void testGetConfigSourcesDelegatesToLoadConfigSources() {
        TestFactory factory = new TestFactory();

        SimpleConfigSourceContext ctx = new SimpleConfigSourceContext();
        // Provide a comma‑separated list of locations and a specific ordinal
        ctx.addValue(SmallRyeConfig.SMALLRYE_CONFIG_LOCATIONS, configValue("classpath:/app.properties, file:/etc/app.properties", 123));

        Iterable<ConfigSource> sources = factory.getConfigSources(ctx);
        assertNotNull(sources);

        // Verify that the factory captured the parsed locations and ordinal correctly
        assertArrayEquals(new String[] { "classpath:/app.properties", "file:/etc/app.properties" },
                factory.capturedLocations);
        assertEquals(123, factory.capturedOrdinal);

        // The returned iterable should contain the dummy ConfigSource produced by our override
        List<ConfigSource> sourceList = new ArrayList<>();
        sources.forEach(sourceList::add);
        assertThat(sourceList, hasSize(1));
        assertThat(sourceList.get(0).getName(),
                is("generated-[classpath:/app.properties, file:/etc/app.properties]"));
    }
}
