package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.lang.reflect.Field;
import java.util.List;
import org.eclipse.microprofile.config.spi.ConfigSource;

class ConfigurableConfigSource_getName_Test {

    private ConfigurableConfigSource configSource;

    private TestFactory testFactory;

    /**
     * Simple concrete implementation of {@link ConfigSourceFactory} used for testing.
     * Only the method required by the interface is provided because {@code ConfigurableConfigSource#getName()}
     * only relies on the runtime class of the factory instance.
     */
    private static class TestFactory implements ConfigSourceFactory {

        @Override
        public List<ConfigSource> getConfigSources(ConfigSourceContext context) {
            return Collections.emptyList();
        }
        // Additional helper methods (not part of the interface) are omitted – they are unnecessary for the test.
    }

    /**
     * Another concrete factory used to verify that the exact class name is returned.
     */
    private static class MyFactory implements ConfigSourceFactory {

        @Override
        public List<ConfigSource> getConfigSources(ConfigSourceContext context) {
            return Collections.emptyList();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a concrete factory and the ConfigurableConfigSource under test.
        testFactory = new TestFactory();
        configSource = new ConfigurableConfigSource(testFactory);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset references to help garbage collection; not strictly necessary.
        configSource = null;
        testFactory = null;
    }

    @Test
    void getName_returnsFactoryClassName() {
        // GIVEN the ConfigurableConfigSource was constructed with a TestFactory instance
        // WHEN getName() is invoked
        String name = configSource.getName();
        // THEN the returned name should be the fully‑qualified class name of the factory
        assertEquals(TestFactory.class.getName(), name, "ConfigurableConfigSource#getName() should return the factory's class name");
    }

    @Test
    void getName_returnsFactoryClassName_forConcreteFactory() {
        // GIVEN the ConfigurableConfigSource was constructed with a TestFactory instance
        // WHEN getName() is invoked
        String name = configSource.getName();
        // THEN the returned name should be the fully‑qualified class name of the factory
        assertEquals(TestFactory.class.getName(), name, "ConfigurableConfigSource#getName() should return the factory's class name");
    }

    @Test
    void getName_returnsFactoryClassName_forMyFactory() {
        // GIVEN a ConfigurableConfigSource created with a different concrete factory (MyFactory)
        ConfigurableConfigSource source = new ConfigurableConfigSource(new MyFactory());
        // WHEN getName() is invoked
        String name = source.getName();
        // THEN the name must be the fully‑qualified class name of MyFactory
        assertEquals(MyFactory.class.getName(), name, "ConfigurableConfigSource#getName() should return the exact class name of MyFactory");
    }

    @Test
    void getName_returnsAnonymousFactoryClassName() {
        // GIVEN an anonymous ConfigSourceFactory implementation
        ConfigSourceFactory anonymousFactory = new ConfigSourceFactory() {

            @Override
            public List<ConfigSource> getConfigSources(ConfigSourceContext context) {
                return Collections.emptyList();
            }
        };
        ConfigurableConfigSource source = new ConfigurableConfigSource(anonymousFactory);
        // WHEN getName() is invoked
        String name = source.getName();
        // THEN the name should be the generated anonymous class name.
        // It must contain "$1" and start with the test class's name (the enclosing class).
        String expectedSuffix = "$1";
        assertTrue(name.contains(expectedSuffix), "Anonymous class name should contain '" + expectedSuffix + "'");
        // Also verify that the name matches the runtime class name of the factory instance.
        assertEquals(anonymousFactory.getClass().getName(), name, "ConfigurableConfigSource#getName() must return the actual runtime class name of the anonymous factory");
    }

    @Test
    void getName_throwsNullPointerException_whenFactoryIsNull() throws Exception {
        // GIVEN a ConfigurableConfigSource whose internal factory field has been set to null via reflection
        Field factoryField = ConfigurableConfigSource.class.getDeclaredField("factory");
        factoryField.setAccessible(true);
        // corrupt the internal state
        factoryField.set(configSource, null);
        // WHEN getName() is invoked, THEN a NullPointerException is expected
        assertThrows(NullPointerException.class, configSource::getName, "Calling getName() with a null factory should throw NullPointerException");
    }
}
