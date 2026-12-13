package io.smallrye.config;

import org.eclipse.microprofile.config.Config;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.eclipse.microprofile.config.spi.ConfigSource;
import java.util.Optional;
import org.eclipse.microprofile.config.ConfigValue;
import org.eclipse.microprofile.config.spi.Converter;
// import org.eclipse.microprofile.config.ConfigException;

class SmallRyeConfig_unwrap_Test {

    private SmallRyeConfig config;

    // Subclass of SmallRyeConfig – the instance we have is *not* an instance of this subclass
    static class SubSmallRyeConfig extends SmallRyeConfig {

        // SmallRyeConfig does not have a no‑arg constructor; it expects a builder.
        SubSmallRyeConfig() {
            super(new SmallRyeConfigBuilder());
        }
    }

    // Simple sub‑interface of Config – not implemented by SmallRyeConfig
    interface MyConfigSubInterface extends Config {
    }

    // Concrete class implementing Config – not a subclass of SmallRyeConfig
    static class MyConfigImpl implements Config {

        @Override
        public <T> T getValue(String name, Class<T> propertyType) {
            return null;
        }

        @Override
        public <T> T getValue(String name, Converter<T> converter) {
            return null;
        }

        @Override
        public Iterable<String> getPropertyNames() {
            return null;
        }

        @Override
        public Iterable<ConfigSource> getConfigSources() {
            return null;
        }

        @Override
        public ConfigValue getConfigValue(String name) {
            return null;
        }

        @Override
        public <T> Optional<T> getOptionalValue(String name, Class<T> propertyType) {
            return Optional.empty();
        }

        @Override
        public <T> Optional<T> getOptionalValue(String name, Converter<T> converter) {
            return Optional.empty();
        }

        @Override
        public <T> Optional<Converter<T>> getConverter(Class<T> type) {
            return Optional.empty();
        }

        @Override
        public <T> T unwrap(Class<T> type) {
            // This implementation is only needed so the class compiles; the tests never
            // call this method on MyConfigImpl instances.
            throw new ConfigException("unwrap not supported");
        }
    }

    // Interface extending another Config sub‑interface
    interface ExtendedConfigInterface extends MyConfigSubInterface {
    }

    // Config sub‑interface that SmallRyeConfig does not implement
    interface UnimplementedConfigInterface extends Config {
    }

    // Another concrete Config implementation
    static class OtherConfigImpl implements Config {

        @Override
        public <T> T getValue(String name, Class<T> propertyType) {
            return null;
        }

        @Override
        public <T> T getValue(String name, Converter<T> converter) {
            return null;
        }

        @Override
        public Iterable<String> getPropertyNames() {
            return null;
        }

        @Override
        public Iterable<ConfigSource> getConfigSources() {
            return null;
        }

        @Override
        public ConfigValue getConfigValue(String name) {
            return null;
        }

        @Override
        public <T> Optional<T> getOptionalValue(String name, Class<T> propertyType) {
            return Optional.empty();
        }

        @Override
        public <T> Optional<T> getOptionalValue(String name, Converter<T> converter) {
            return Optional.empty();
        }

        @Override
        public <T> Optional<Converter<T>> getConverter(Class<T> type) {
            return Optional.empty();
        }

        @Override
        public <T> T unwrap(Class<T> type) {
            throw new ConfigException("unwrap not supported");
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Build a minimal configuration instance that can be used in each test
        config = new SmallRyeConfigBuilder().build();
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up for the current implementation
        config = null;
    }

    private static Stream<Class<?>> successTypes() {
        return Stream.of(Config.class, SmallRyeConfig.class);
    }

    private static Stream<Class<?>> unsupportedTypes() {
        return Stream.of(String.class, Integer.class, int.class, String[].class, Object.class, Void.class);
    }

    private static Stream<Class<?>> classCastExceptionTypes() {
        // SubSmallRyeConfig removed because it cannot be instantiated without a suitable constructor.
        return Stream.of(UnimplementedConfigInterface.class, OtherConfigImpl.class, MyConfigSubInterface.class, ExtendedConfigInterface.class, MyConfigImpl.class);
    }

    @Test
    void unwrapConfigReturnsSelf() {
        Config unwrapped = config.unwrap(Config.class);
        assertSame(config, unwrapped, "unwrap(Config.class) should return the original instance");
    }

    @Test
    void unwrapUnsupportedTypeThrowsException() {
        assertThrows(ConfigException.class, () -> config.unwrap(String.class), "unwrap with an unsupported type must throw ConfigException");
    }

    @ParameterizedTest(name = "unwrap({0}) should return the original SmallRyeConfig instance")
    @MethodSource("successTypes")
    void unwrapSuccessReturnsSelf(Class<?> type) {
        Object result = config.unwrap(type);
        assertSame(config, result, "Expected unwrap to return the original instance for type " + type.getName());
    }

    @ParameterizedTest(name = "unwrap({0}) should throw ConfigException")
    @MethodSource("unsupportedTypes")
    void unwrapUnsupportedTypesThrowConfigException(Class<?> type) {
        ConfigException ex = assertThrows(ConfigException.class, () -> config.unwrap(type), "Expected ConfigException for unsupported type " + type);
        assertTrue(ex.getMessage().contains(type.getSimpleName()), "Exception message should contain the type name");
    }

    @Test
    void unwrapNullThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> config.unwrap(null), "Calling unwrap with null should throw NullPointerException");
    }

    @ParameterizedTest(name = "unwrap({0}) should throw ClassCastException")
    @MethodSource("classCastExceptionTypes")
    void unwrapClassCastExceptionCases(Class<?> type) {
        // The method first checks assignability, which is true for all Config sub‑types,
        // then attempts the cast, which must fail.
        assertThrows(ClassCastException.class, () -> config.unwrap(type), "Expected ClassCastException when unwrapping to " + type.getName());
    }
}