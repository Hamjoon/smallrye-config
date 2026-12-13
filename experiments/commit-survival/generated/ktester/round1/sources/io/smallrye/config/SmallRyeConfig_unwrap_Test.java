package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import org.eclipse.microprofile.config.Config;
import org.junit.jupiter.api.*;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.*;
import org.junit.jupiter.params.provider.*;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfig_unwrap_Test {

    // the Config instance created by the builder
    private Config config;

    /**
     * A custom Config sub‑type used to verify the behaviour when the requested type
     * is assignable from {@link Config} but not implemented by {@link SmallRyeConfig}.
     */
    interface CustomConfig extends Config {
        // No additional methods – this is just a marker interface for the test.
    }

    @BeforeEach
    void setupBeforeEach() {
        // Build a fresh SmallRyeConfig instance for each test
        config = new SmallRyeConfigBuilder().build();
    }

    @AfterEach
    void teardownAfterEach() {
        // Release the reference – helps the GC when many tests are run
        config = null;
    }

    /**
     * Supplies the supported target types for the parameterized test above.
     */
    private static Stream<Arguments> supportedTypes() {
        return Stream.of(Arguments.of(Config.class), Arguments.of(SmallRyeConfig.class));
    }

    /**
     * Supplies the unsupported target types for the parameterized test above.
     */
    private static Stream<Arguments> unsupportedTypes() {
        return Stream.of(Arguments.of(String.class), Arguments.of(Integer.class));
    }

    @Test
    void unwrapToConfigShouldReturnSameInstance() {
        // given – a Config instance (already created in @BeforeEach)
        // when
        Config unwrapped = config.unwrap(Config.class);
        // then
        assertSame(config, unwrapped, "Unwrapping to Config should return the original instance");
    }

    @Test
    void unwrapToSmallRyeConfigShouldReturnConcreteImplementation() {
        // given – a Config instance (already created in @BeforeEach)
        // when
        SmallRyeConfig unwrapped = config.unwrap(SmallRyeConfig.class);
        // then
        assertNotNull(unwrapped, "Unwrapping to SmallRyeConfig should not be null");
        assertTrue(unwrapped instanceof SmallRyeConfig, "Result should be an instance of SmallRyeConfig");
    }

    @Test
    void unwrapUnsupportedTypeShouldThrowException() {
        // given – a Config instance (already created in @BeforeEach)
        // when / then
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> config.unwrap(String.class), "Unwrapping to an unsupported type should throw a runtime exception");
        // The exact exception type is internal (ConfigException), but we can verify the message contains the class name
        assertTrue(thrown.getMessage().contains(String.class.getName()), "Exception message should contain the unsupported type name");
    }

    /**
     * Parameterized test for types that are supported by {@code unwrap}.
     * For each supported type we expect the returned object to be the same instance
     * (or a cast of it) and to be assignable to the requested type.
     */
    @ParameterizedTest(name = "[{index}] unwrap({0}) returns the config instance")
    @MethodSource("supportedTypes")
    void unwrapSupportedTypes(Class<?> targetType) {
        // when
        Object unwrapped = config.unwrap(targetType);
        // then
        assertSame(config, unwrapped, "Unwrapping to a supported type must return the original instance");
        assertTrue(targetType.isInstance(unwrapped), "Returned object must be assignable to the requested type");
    }

    /**
     * A user‑defined {@code Config} sub‑type.  The {@code unwrap} implementation checks only
     * {@code Config.class.isAssignableFrom(type)} and then casts {@code this} to {@code type}.
     * Since {@code SmallRyeConfig} does not implement {@code CustomConfig}, a {@link ClassCastException}
     * is expected.
     */
    @Test
    void unwrapCustomConfigShouldThrowClassCastException() {
        // when / then
        assertThrows(ClassCastException.class, () -> config.unwrap(CustomConfig.class), "Unwrapping to a custom Config sub‑type that SmallRyeConfig does not implement must fail");
    }

    /**
     * Parameterized test for types that do not implement {@link Config}.
     * The method must throw the {@code ConfigException} produced by {@link ConfigMessages},
     * which is a subclass of {@link RuntimeException}.
     */
    @ParameterizedTest(name = "[{index}] unwrap({0}) throws RuntimeException")
    @MethodSource("unsupportedTypes")
    void unwrapUnsupportedTypes(Class<?> targetType) {
        // when / then
        RuntimeException ex = assertThrows(RuntimeException.class, () -> config.unwrap(targetType), "Unwrapping to a non‑Config type must throw a runtime exception");
        // The message should contain the name of the unsupported type (as per ConfigMessages implementation)
        assertTrue(ex.getMessage().contains(targetType.getName()), "Exception message should mention the unsupported type");
    }

    /**
     * Passing {@code null} as the target type triggers a {@link NullPointerException}
     * because {@code Config.class.isAssignableFrom(null)} dereferences the argument.
     */
    @Test
    void unwrapNullTypeShouldThrowNullPointerException() {
        // when / then
        assertThrows(NullPointerException.class, () -> config.unwrap(null), "Calling unwrap(null) must throw NullPointerException");
    }
}
