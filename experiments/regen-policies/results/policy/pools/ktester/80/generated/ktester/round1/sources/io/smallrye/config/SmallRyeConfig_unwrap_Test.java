package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import org.eclipse.microprofile.config.Config;
import org.junit.jupiter.api.*;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import org.eclipse.microprofile.config.spi.Converter;
import java.util.Optional;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfig_unwrap_Test {

    /**
     * Instance used for the successful unwrap tests.
     */
    private static SmallRyeConfig config;

    /**
     * A user defined interface that extends {@link Config}.
     */
    interface MyConfig extends Config {
    }

    /**
     * A user defined interface that extends {@link Config}.
     */
//     interface MyConfig extends Config {
    }

    /**
     * Concrete class implementing {@link MyConfig}.
     */
//     static class MyConfigImpl implements MyConfig {

        @Override
        public <T> T unwrap(Class<T> type) {
            // The implementation is irrelevant for the tests – it just needs to compile.
            throw new UnsupportedOperationException();
        }

        @Override
        public <T> Optional<Converter<T>> getConverter(Class<T> type) {
            // Not required for the tests – just a stub.
            return Optional.empty();
        }
    }

    /**
     * Subclass of {@link SmallRyeConfig}. It does not add any behaviour – we only need the class literal.
     */
    static class CustomSmallRyeConfig extends SmallRyeConfig {

        CustomSmallRyeConfig() {
            super(new SmallRyeConfigBuilder());
        }
    }

    /**
     * Another Config sub‑interface not implemented by {@link SmallRyeConfig}.
     */
    interface OtherConfigInterface extends Config {
    }

    /**
     * Concrete implementation of {@link OtherConfigInterface}.
     */
//     static class OtherConfigImpl implements OtherConfigInterface {

        @Override
        public <T> T unwrap(Class<T> type) {
            // The implementation is irrelevant for the tests – it just needs to compile.
            throw new UnsupportedOperationException();
        }

        @Override
        public <T> Optional<Converter<T>> getConverter(Class<T> type) {
            // Not required for the tests – just a stub.
            return Optional.empty();
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // Build a minimal configuration – no sources are required for the unwrap logic.
        config = new SmallRyeConfigBuilder().build();
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release the static reference – helps the GC in long test suites.
        config = null;
    }

    private static Stream<Arguments> provideSuccessfulUnwrapTypes() {
        return Stream.of(Arguments.of(Config.class), Arguments.of(SmallRyeConfig.class));
    }

    private static Stream<Arguments> provideUnsupportedUnwrapTypes() {
        return Stream.of(// primitive and array types
        Arguments.of(int.class), Arguments.of(String[].class), // unrelated concrete types
        Arguments.of(String.class), Arguments.of(java.util.List.class), Arguments.of(java.io.Serializable.class), // a super‑type that is not assignable from Config
        Arguments.of(Object.class));
    }

    private static Stream<Arguments> provideClassCastExceptionTypes() {
        return Stream.of(// custom Config sub‑interface – not implemented by SmallRyeConfig
        Arguments.of(MyConfig.class), // concrete class implementing the custom sub‑interface
        Arguments.of(MyConfigImpl.class), // subclass of SmallRyeConfig – the instance is *not* of that subclass
        Arguments.of(CustomSmallRyeConfig.class), // another user defined Config sub‑type
        Arguments.of(OtherConfigInterface.class), Arguments.of(OtherConfigImpl.class));
    }

    /**
     * The {@code unwrap} method should return the same instance when the requested type
     * is {@link Config} (or any super‑type of it).
     */
    @Test
    void unwrapConfigInterface() {
        Config result = config.unwrap(Config.class);
        assertSame(config, result, "unwrap(Config.class) must return the original instance");
    }

    /**
     * Verify that a custom interface extending {@link Config} is also supported,
     * because {@code Config.class.isAssignableFrom(type)} evaluates to {@code true}.
     */
    @Test
    void unwrapSubInterfaceOfConfig() {
        MyConfig result = config.unwrap(MyConfig.class);
        assertSame(config, result, "unwrap(MyConfig.class) must return the original instance");
    }

    /**
     * When an unsupported type is supplied, the method must throw the exception
     * created by {@code ConfigMessages.msg.getTypeNotSupportedForUnwrapping(type)}.
     * The exact exception type is not part of the public API, but it is a
     * {@link RuntimeException}. The test therefore asserts that *some* runtime
     * exception is thrown and that its message contains the name of the
     * unsupported type.
     */
    @Test
    void unwrapUnsupportedTypeThrows() {
        RuntimeException exception = assertThrows(RuntimeException.class, () -> config.unwrap(String.class), "unwrap(String.class) must throw a RuntimeException");
        // The message produced by ConfigMessages usually contains the class name.
        assertTrue(exception.getMessage().contains(String.class.getName()), "Exception message should mention the unsupported type");
    }

    /**
     * Types that are assignable from {@link Config} **and** for which the
     * current {@code SmallRyeConfig} instance can be cast successfully.
     *
     * <p>Only {@link Config} itself and {@link SmallRyeConfig} satisfy this
     * condition; any other sub‑interface or subclass will trigger a
     * {@link ClassCastException} (tested separately).</p>
     */
    @ParameterizedTest(name = "[{index}] unwrap({0}) succeeds")
    @MethodSource("provideSuccessfulUnwrapTypes")
    <T> void unwrapSuccessful(Class<T> type) {
        T result = config.unwrap(type);
        assertSame(config, result, "unwrap should return the original instance");
    }

    @ParameterizedTest(name = "[{index}] unwrap({0}) throws RuntimeException")
    @MethodSource("provideUnsupportedUnwrapTypes")
    void unwrapUnsupported(Class<?> type) {
        RuntimeException ex = assertThrows(RuntimeException.class, () -> config.unwrap(type), "Expected a runtime exception for unsupported type");
        // The message generated by ConfigMessages contains the fully qualified class name.
        assertTrue(ex.getMessage().contains(type.getName()), "Exception message should mention the unsupported type");
    }

    @Test
    void unwrapNullThrowsNPE() {
        assertThrows(NullPointerException.class, () -> config.unwrap(null), "Passing null should result in NullPointerException");
    }

    @ParameterizedTest(name = "[{index}] unwrap({0}) throws ClassCastException")
    @MethodSource("provideClassCastExceptionTypes")
    void unwrapClassCastException(Class<?> type) {
        assertThrows(ClassCastException.class, () -> config.unwrap(type), "Expected ClassCastException for type that cannot be cast to the instance");
    }
}