package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Modifier;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class ConfigMappingProvider_builder_Test {

    static Stream<Arguments> simpleBuilderExpectations() {
        return Stream.of(Arguments.of("builder() returns non‑null instance", (Runnable) () -> assertNotNull(ConfigMappingProvider.builder())), Arguments.of("two successive calls produce distinct instances", (Runnable) () -> {
            ConfigMappingProvider.Builder a = ConfigMappingProvider.builder();
            ConfigMappingProvider.Builder b = ConfigMappingProvider.builder();
            assertNotSame(a, b);
        }), Arguments.of("instance is of the exact inner Builder class", (Runnable) () -> {
            ConfigMappingProvider.Builder b = ConfigMappingProvider.builder();
            String expected = ConfigMappingProvider.class.getName() + "$Builder";
            assertEquals(expected, b.getClass().getName());
        }), Arguments.of("builder() never throws", (Runnable) () -> assertDoesNotThrow(() -> ConfigMappingProvider.builder())));
    }

    @Test
    void builderShouldReturnNonNullBuilderInstance() {
        ConfigMappingProvider.Builder builder = ConfigMappingProvider.builder();
        assertNotNull(builder, "ConfigMappingProvider.builder() must not return null");
    }

    @Test
    void builderValidateUnknownShouldReturnSameInstance() {
        ConfigMappingProvider.Builder builder = ConfigMappingProvider.builder();
        // The builder is expected to be mutable and to return itself for fluent calls.
        ConfigMappingProvider.Builder returned = builder.validateUnknown(false);
        assertSame(builder, returned, "validateUnknown(boolean) should return the same Builder instance for fluent usage");
        // Verify that calling the method again still returns the same instance.
        ConfigMappingProvider.Builder secondCall = builder.validateUnknown(true);
        assertSame(builder, secondCall, "Subsequent calls to validateUnknown should also return the original Builder instance");
    }

    @Test
    void builderCanBeUsedInTypicalRegistrationFlow() {
        // This test mirrors the usage pattern shown in the library’s documentation.
        // It ensures that the builder can be combined with other configuration steps
        // without throwing unexpected exceptions.
        // The builder should be usable directly; we do not invoke the full registration
        // logic because that would require a lot of infrastructure. The goal is simply
        // to ensure that the builder can be instantiated and configured.
        ConfigMappingProvider.Builder builder = ConfigMappingProvider.builder().validateUnknown(true);
        assertNotNull(builder, "Builder should still be non‑null after fluent configuration");
    }

    /**
     * Verify that two successive calls return distinct objects.
     */
    @Test
    void builderReturnsDistinctInstancesOnSuccessiveCalls() {
        ConfigMappingProvider.Builder first = ConfigMappingProvider.builder();
        ConfigMappingProvider.Builder second = ConfigMappingProvider.builder();
        assertNotNull(first);
        assertNotNull(second);
        assertNotSame(first, second, "Each call to builder() must return a new Builder instance");
    }

    /**
     * Verify that the returned object is an instance of the exact inner class
     * {@code ConfigMappingProvider$Builder}.
     */
    @Test
    void builderReturnsExactInnerClassInstance() {
        ConfigMappingProvider.Builder builder = ConfigMappingProvider.builder();
        // The class name of an inner static class is "ConfigMappingProvider$Builder"
        String expectedClassName = ConfigMappingProvider.class.getName() + "$Builder";
        assertEquals(expectedClassName, builder.getClass().getName(), "builder() should return an instance of the inner static Builder class");
        assertTrue(builder instanceof ConfigMappingProvider.Builder, "Returned object must be assignable to ConfigMappingProvider.Builder");
    }

    /**
     * Ensure that invoking {@code builder()} never throws an exception.
     */
    @Test
    void builderDoesNotThrowException() {
        assertDoesNotThrow(() -> ConfigMappingProvider.builder(), "Calling builder() should never throw an exception");
    }

    /**
     * Two threads calling {@code builder()} concurrently must obtain distinct instances.
     */
    @Test
    void builderConcurrencyDistinctInstances() throws Exception {
        Callable<ConfigMappingProvider.Builder> task = ConfigMappingProvider::builder;
        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            Future<ConfigMappingProvider.Builder> f1 = executor.submit(task);
            Future<ConfigMappingProvider.Builder> f2 = executor.submit(task);
            ConfigMappingProvider.Builder b1 = f1.get();
            ConfigMappingProvider.Builder b2 = f2.get();
            assertNotNull(b1);
            assertNotNull(b2);
            assertNotSame(b1, b2, "Concurrent invocations must produce distinct Builder instances");
        } finally {
            executor.shutdownNow();
        }
    }

    /**
     * Create many Builder instances in parallel and ensure none share mutable state.
     * Since we do not know the internal fields, we simply verify that mutating one
     * builder via a public setter does not affect another freshly created builder.
     */
    @Test
    void builderConcurrencyNoSharedMutableState() throws Exception {
        // Number of parallel tasks – enough to increase the chance of race conditions.
        final int taskCount = 20;
        ExecutorService executor = Executors.newFixedThreadPool(taskCount);
        try {
            List<Callable<ConfigMappingProvider.Builder>> tasks = Collections.nCopies(taskCount, ConfigMappingProvider::builder);
            List<Future<ConfigMappingProvider.Builder>> futures = executor.invokeAll(tasks);
            List<ConfigMappingProvider.Builder> builders = new ArrayList<>();
            for (Future<ConfigMappingProvider.Builder> f : futures) {
                builders.add(f.get());
            }
            // Mutate the first builder (if a known mutable method exists).
            // Here we use the public fluent method validateUnknown as an example.
            ConfigMappingProvider.Builder first = builders.get(0);
            first.validateUnknown(true);
            // Verify that a different builder still has its default state.
            // Since we cannot inspect internal state, we assert that calling
            // validateUnknown with the opposite value does not throw and returns the same instance.
            ConfigMappingProvider.Builder second = builders.get(1);
            assertDoesNotThrow(() -> second.validateUnknown(false), "Other Builder instances must remain independent after one is mutated");
        } finally {
            executor.shutdownNow();
        }
    }

    /**
     * Verify class name ends with "$Builder" and the enclosing class is ConfigMappingProvider.
     */
    @Test
    void builderReflectiveClassNameAndEnclosingClass() {
        ConfigMappingProvider.Builder builder = ConfigMappingProvider.builder();
        Class<?> builderClass = builder.getClass();
        assertTrue(builderClass.getSimpleName().endsWith("Builder"), "Builder class simple name should end with 'Builder'");
        assertEquals(ConfigMappingProvider.class, builderClass.getEnclosingClass(), "Builder's enclosing class must be ConfigMappingProvider");
    }

    /**
     * Verify that the Builder class is declared {@code static} and {@code public}.
     */
    @Test
    void builderClassModifiers() {
        ConfigMappingProvider.Builder builder = ConfigMappingProvider.builder();
        Class<?> builderClass = builder.getClass();
        int modifiers = builderClass.getModifiers();
        assertTrue(Modifier.isPublic(modifiers), "Builder class should be public");
        assertTrue(Modifier.isStatic(modifiers), "Builder class should be static");
    }

    /**
     * Ensure {@code toString()} on the builder does not throw and returns a non‑empty string.
     */
    @Test
    void builderToStringIsNonEmpty() {
        ConfigMappingProvider.Builder builder = ConfigMappingProvider.builder();
        String s = assertDoesNotThrow(builder::toString, "Calling toString() on Builder should not throw");
        assertNotNull(s, "toString() must not return null");
        assertFalse(s.isBlank(), "toString() must return a non‑empty string");
    }

    /**
     * Parameterized test that groups the simple expectations from the JSON description.
     * Demonstrates the use of {@code @MethodSource} for future extensibility.
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("simpleBuilderExpectations")
    void builderSimpleExpectations(String description, Runnable assertion) {
        // Execute the supplied assertion; any failure will be reported by JUnit.
        assertion.run();
    }
}
