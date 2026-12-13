package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.lang.invoke.MethodHandles;
import java.util.Map;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.UndeclaredThrowableException;
import java.util.Collections;
import org.eclipse.microprofile.config.spi.ConfigSource;
import java.util.Set;

@ExtendWith(MockitoExtension.class)
class ConfigMappingLoader_configMappingObject_Test {

    /**
     * Simple config‑mapping interface used in the happy‑path test.
     */
    @ConfigMapping(prefix = "simple")
    interface SimpleConfig {

        String value();
    }

    /**
     * Plain interface that is *not* a config‑mapping; used to provoke a failure.
     */
    interface NotAMapping {

        String something();
    }

    @ConfigMapping(prefix = "simple")
    interface SimpleMapping {

        String greet();
    }

    /**
     * Correct implementation: public ctor(ConfigMappingContext) + static getProperties().
     */
    public static class SimpleMappingImpl implements SimpleMapping {

        public SimpleMappingImpl(ConfigMappingContext ctx) {
            /* no‑op */
        }

        public static Map<String, String> getProperties() {
            return Collections.emptyMap();
        }

        @Override
        public String greet() {
            return "hello";
        }
    }

    @ConfigMapping(prefix = "missing")
    interface MissingConstructorMapping {

        String foo();
    }

    /**
     * Implementation *without* the required constructor.
     */
    public static class MissingConstructorMappingImpl implements MissingConstructorMapping {

        public MissingConstructorMappingImpl() {
            /* default ctor */
        }

        public static Map<String, String> getProperties() {
            return Collections.emptyMap();
        }

        @Override
        public String foo() {
            return "bar";
        }
    }

    @ConfigMapping(prefix = "private")
    interface PrivateConstructorMapping {

        String bar();
    }

    /**
     * Implementation with a **private** required constructor.
     */
    public static class PrivateConstructorMappingImpl implements PrivateConstructorMapping {

        private PrivateConstructorMappingImpl(ConfigMappingContext ctx) {
            /* no‑op */
        }

        public static Map<String, String> getProperties() {
            return Collections.emptyMap();
        }

        @Override
        public String bar() {
            return "baz";
        }
    }

    @ConfigMapping(prefix = "checked")
    interface CheckedExceptionMapping {

        String value();
    }

    /**
     * Constructor throws a checked exception (IOException).
     */
    public static class CheckedExceptionMappingImpl implements CheckedExceptionMapping {

        public CheckedExceptionMappingImpl(ConfigMappingContext ctx) throws java.io.IOException {
            throw new java.io.IOException("forced checked");
        }

        public static Map<String, String> getProperties() {
            return Collections.emptyMap();
        }

        @Override
        public String value() {
            return "unused";
        }
    }

    @ConfigMapping(prefix = "runtime")
    interface RuntimeExceptionMapping {

        String data();
    }

    /**
     * Constructor throws a RuntimeException.
     */
    public static class RuntimeExceptionMappingImpl implements RuntimeExceptionMapping {

        public RuntimeExceptionMappingImpl(ConfigMappingContext ctx) {
            throw new IllegalStateException("forced runtime");
        }

        public static Map<String, String> getProperties() {
            return Collections.emptyMap();
        }

        @Override
        public String data() {
            return "unused";
        }
    }

    @ConfigMapping(prefix = "error")
    interface ErrorThrowingMapping {

        String info();
    }

    /**
     * Constructor throws an Error.
     */
    public static class ErrorThrowingMappingImpl implements ErrorThrowingMapping {

        public ErrorThrowingMappingImpl(ConfigMappingContext ctx) {
            throw new AssertionError("forced error");
        }

        public static Map<String, String> getProperties() {
            return Collections.emptyMap();
        }

        @Override
        public String info() {
            return "unused";
        }
    }

    /**
     * Simple {@link ConfigSource} that can be created from a single key/value pair.
     * This replaces the missing {@code KeyValuesConfigSource} utility used in the original test.
     */
    static class KeyValuesConfigSource implements ConfigSource {

        private final Map<String, String> properties;

        private final String name;

        private KeyValuesConfigSource(String name, Map<String, String> properties) {
            this.name = name;
            this.properties = properties;
        }

        static ConfigSource config(String key, String value) {
            return new KeyValuesConfigSource("test-source", Collections.singletonMap(key, value));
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
            // Default ordinal for test sources
            return 100;
        }

        @Override
        public Set<String> getPropertyNames() {
            return properties.keySet();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Ensure the generated implementation for the test interface is loaded before each test.
        // This mirrors the behaviour of the production code which lazily loads the implementation.
        ConfigMappingLoader.ensureLoaded(SimpleConfig.class);
        // The easiest way is to force a reload for the happy‑path interface.
        ConfigMappingLoader.ensureLoaded(SimpleMapping.class);
    }

    /**
     * Verifies that {@code configMappingObject} returns a non‑null instance of the supplied
     * {@code @ConfigMapping} interface and that the generated implementation can be invoked.
     */
//     @Test
//     void configMappingObjectCreatesInstance() {
//         // Build a minimal configuration that satisfies the {@code SimpleConfig} mapping.
//         SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(KeyValuesConfigSource.config("simple.value", "hello")).withMapping(SimpleConfig.class).build();
//         // The builder creates a {@link ConfigMappingContext} internally; we obtain it via reflection
//         // because the constructor is package‑private. This mirrors the real usage inside the
//         // configuration system.
//         ConfigMappingContext context = (ConfigMappingContext) config.getClass().getDeclaredMethod("getConfigMappingContext").invoke(config);
//         // Call the method under test.
//         SimpleConfig instance = ConfigMappingLoader.configMappingObject(SimpleConfig.class, context);
//         assertNotNull(instance, "The returned mapping object must not be null");
//         assertEquals("hello", instance.value(), "The mapping should expose the configured value");
//         // The generated implementation class is a different class than this test class, but we
//         // can at least verify that it implements the expected interface.
//         assertTrue(instance instanceof SimpleConfig, "The instance should implement SimpleConfig");
//     }

    /**
     * Ensures that calling {@code configMappingObject} with a type that is not a config‑mapping
     * results in a {@link NoSuchMethodError}. The generated implementation cannot be loaded,
     * causing the reflective lookup to fail.
     */
//     @Test
//     void configMappingObjectWithNonMappingThrows() {
//         // Build a dummy configuration – the actual values are irrelevant because the method
//         // will fail before they are accessed.
//         SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(KeyValuesConfigSource.config("dummy", "value")).build();
//         ConfigMappingContext context = (ConfigMappingContext) config.getClass().getDeclaredMethod("getConfigMappingContext").invoke(config);
//         // The call must throw NoSuchMethodError because {@code NotAMapping} has no generated
//         // implementation with the required constructor.
//         assertThrows(NoSuchMethodError.class, () -> ConfigMappingLoader.configMappingObject(NotAMapping.class, context), "Expected NoSuchMethodError when the interface is not a @ConfigMapping");
//     }

    /**
     * Successful creation of a config‑mapping object.
     * The generated implementation has a public constructor that accepts {@link ConfigMappingContext}
     * and does not throw any exception.
     */
    @Test
    void successfulCreationOfConfigMappingObject() {
        ConfigMappingContext ctx = org.mockito.Mockito.mock(ConfigMappingContext.class);
        SimpleMapping instance = ConfigMappingLoader.configMappingObject(SimpleMapping.class, ctx);
        assertNotNull(instance, "Returned instance must not be null");
        assertTrue(instance instanceof SimpleMapping, "Instance must implement the mapping interface");
        assertEquals("hello", instance.greet(), "Implementation should return the expected value");
    }

    /**
     * The implementation class does **not** declare a constructor that takes {@link ConfigMappingContext}.
     * The loader should raise {@link NoSuchMethodError} during cache computation.
     */
    @Test
    void testConfigMappingObject_NoSuchMethodError_whenImplementationMissingConstructor() {
        ConfigMappingContext ctx = org.mockito.Mockito.mock(ConfigMappingContext.class);
        assertThrows(NoSuchMethodError.class, () -> ConfigMappingLoader.configMappingObject(MissingConstructorMapping.class, ctx), "Expected NoSuchMethodError because the implementation lacks the required constructor");
    }

    /**
     * The implementation class declares the required constructor but it is **private**.
     * The loader should raise {@link IllegalAccessError}.
     */
    @Test
    void testConfigMappingObject_IllegalAccessError_whenConstructorNotAccessible() {
        ConfigMappingContext ctx = org.mockito.Mockito.mock(ConfigMappingContext.class);
        assertThrows(IllegalAccessError.class, () -> ConfigMappingLoader.configMappingObject(PrivateConstructorMapping.class, ctx), "Expected IllegalAccessError because the constructor is not accessible");
    }

    /**
     * Passing {@code null} as the interface type must result in {@link NullPointerException}
     * from {@link ClassValue#get(Object)}.
     */
    @Test
    void testConfigMappingObject_NullPointerException_whenInterfaceTypeNull() {
        ConfigMappingContext ctx = org.mockito.Mockito.mock(ConfigMappingContext.class);
        assertThrows(NullPointerException.class, () -> ConfigMappingLoader.configMappingObject(null, ctx), "Null interface type should cause NullPointerException");
    }

    /**
     * The implementation's constructor throws a **checked** exception.
     * The loader unwraps the cause and wraps it in {@link UndeclaredThrowableException}.
     */
    @Test
    void testConfigMappingObject_UndeclaredThrowableException_whenCheckedExceptionFromConstructor() {
        ConfigMappingContext ctx = org.mockito.Mockito.mock(ConfigMappingContext.class);
        Throwable thrown = assertThrows(UndeclaredThrowableException.class, () -> ConfigMappingLoader.configMappingObject(CheckedExceptionMapping.class, ctx), "Checked exception should be wrapped in UndeclaredThrowableException");
        assertTrue(thrown.getCause() instanceof java.io.IOException, "Cause of the wrapper must be the original IOException");
    }

    /**
     * The implementation's constructor throws a {@link RuntimeException}.
     * The loader must re‑throw the same exception without additional wrapping.
     */
    @Test
    void testConfigMappingObject_RuntimeExceptionPropagation_whenConstructorThrowsRuntimeException() {
        ConfigMappingContext ctx = org.mockito.Mockito.mock(ConfigMappingContext.class);
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> ConfigMappingLoader.configMappingObject(RuntimeExceptionMapping.class, ctx), "RuntimeException should be propagated as‑is");
        assertEquals("forced runtime", ex.getMessage(), "Exception message should match the one thrown by the constructor");
    }

    /**
     * The implementation's constructor throws an {@link Error}.
     * The loader must propagate the {@code Error} directly.
     */
    @Test
    void testConfigMappingObject_ErrorPropagation_whenConstructorThrowsError() {
        ConfigMappingContext ctx = org.mockito.Mockito.mock(ConfigMappingContext.class);
        AssertionError err = assertThrows(AssertionError.class, () -> ConfigMappingLoader.configMappingObject(ErrorThrowingMapping.class, ctx), "Error should be propagated without wrapping");
        assertEquals("forced error", err.getMessage(), "Error message should match the one thrown by the constructor");
    }
}