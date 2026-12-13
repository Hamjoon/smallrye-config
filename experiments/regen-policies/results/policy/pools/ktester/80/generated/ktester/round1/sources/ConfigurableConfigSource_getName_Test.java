package io.smallrye.config;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import java.util.Collections;
import org.eclipse.microprofile.config.spi.ConfigSource;

@ExtendWith(MockitoExtension.class)
class ConfigurableConfigSource_getName_Test {

    @Mock
    private ConfigSourceFactory factoryMock;

    private ConfigurableConfigSource configSource;

    /**
     * Minimal concrete implementation of {@link ConfigSourceFactory}.
     */
    static class SimpleFactory implements ConfigSourceFactory {

        @Override
        public Iterable<ConfigSource> getConfigSources(ConfigSourceContext context) {
            // No behaviour required for the test – return an empty iterable.
            return Collections.emptyList();
        }
    }

    /**
     * Base factory used to demonstrate anonymous subclass handling.
     */
    static class BaseFactory implements ConfigSourceFactory {

        @Override
        public Iterable<ConfigSource> getConfigSources(ConfigSourceContext context) {
            // No behaviour required for the test – return an empty iterable.
            return Collections.emptyList();
        }
    }

    /**
     * Subclass of {@link BaseFactory} to verify that subclass names are returned.
     */
    static class SubFactory extends BaseFactory {
        // No additional behaviour required.
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise mocks (handled by @ExtendWith(MockitoExtension.class))
        // Create the instance under test with the mocked factory.
        configSource = new ConfigurableConfigSource(factoryMock);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the mock to avoid interference between tests.
        reset(factoryMock);
    }

    /**
     * Supplies the factories and the expected class names for the parameterised test.
     */
    static Stream<Arguments> factoryProvider() {
        // Simple concrete factory
        ConfigSourceFactory simpleFactory = new SimpleFactory();
        // Anonymous subclass of BaseFactory – the class name contains "$1"
        ConfigSourceFactory anonymousFactory = new BaseFactory() {
        };
        // SubFactory extends BaseFactory
        ConfigSourceFactory subFactory = new SubFactory();
        return Stream.of(Arguments.of(simpleFactory, SimpleFactory.class.getName(), "Concrete factory SimpleFactory"), Arguments.of(anonymousFactory, anonymousFactory.getClass().getName(), "Anonymous subclass of BaseFactory (BaseFactory$1)"), Arguments.of(subFactory, SubFactory.class.getName(), "Subclass SubFactory extending BaseFactory"));
    }

    @Test
    void getName_returnsFactoryClassName() {
        // given – the factoryMock is already created by MockitoExtension
        // when
        String name = configSource.getName();
        // then
        assertEquals(factoryMock.getClass().getName(), name, "ConfigurableConfigSource#getName() should return the fully qualified class name of its factory");
    }

    /**
     * Baseline test using the Mockito mock – ensures the method delegates to
     * {@code factory.getClass().getName()}.
     */
    @Test
    void getName_returnsFactoryClassName_usingMock() {
        // when
        String name = configSource.getName();
        // then
        assertEquals(factoryMock.getClass().getName(), name, "ConfigurableConfigSource#getName() should return the fully qualified class name of its factory");
    }

    /**
     * Verifies that {@link ConfigurableConfigSource#getName()} returns the exact
     * fully‑qualified class name for a variety of {@link ConfigSourceFactory}
     * implementations:
     * <ul>
     *   <li>a plain concrete class (SimpleFactory)</li>
     *   <li>an anonymous subclass of a concrete class (BaseFactory$1)</li>
     *   <li>a subclass that extends another factory (SubFactory)</li>
     * </ul>
     */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("factoryProvider")
    void getName_returnsFactoryClassName_forVariousFactories(ConfigSourceFactory factory, String expectedClassName, String description) {
        // given
        ConfigurableConfigSource source = new ConfigurableConfigSource(factory);
        // when
        String actual = source.getName();
        // then
        assertEquals(expectedClassName, actual, () -> "Unexpected name for factory scenario: " + description);
    }

    /**
     * Ensures that a {@link NullPointerException} is thrown when the
     * {@link ConfigurableConfigSource} is constructed with a {@code null}
     * factory and {@code getName()} is invoked.
     */
    @Test
    void getName_nullFactory_throwsNullPointerException() {
        // given – a ConfigurableConfigSource with a null factory
        ConfigurableConfigSource source = new ConfigurableConfigSource(null);
        // when / then
        assertThrows(NullPointerException.class, source::getName, "Calling getName() with a null factory should throw NullPointerException");
    }
}