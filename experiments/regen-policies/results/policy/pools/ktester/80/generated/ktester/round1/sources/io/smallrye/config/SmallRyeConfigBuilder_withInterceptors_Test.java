package io.smallrye.config;

import java.util.List;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Objects;

// @ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_withInterceptors_Test {

    private SmallRyeConfigBuilder builder;

    /**
     * Holds the interceptor wrappers in insertion order.
     */
    private final List<InterceptorWithPriority> interceptors = new ArrayList<>();

    /* --------------------------------------------------------------------- */
    static class DummyInterceptor implements ConfigSourceInterceptor {

        @Override
        public ConfigValue getValue(ConfigSourceInterceptorContext context, String name) {
            // No real logic needed for the unit tests.
            return null;
        }
    }

    static class InterceptorA implements ConfigSourceInterceptor {

        @Override
        public ConfigValue getValue(ConfigSourceInterceptorContext context, String name) {
            return null;
        }
    }

    static class InterceptorB implements ConfigSourceInterceptor {

        @Override
        public ConfigValue getValue(ConfigSourceInterceptorContext context, String name) {
            return null;
        }
    }

    static class InterceptorC implements ConfigSourceInterceptor {

        @Override
        public ConfigValue getValue(ConfigSourceInterceptorContext context, String name) {
            return null;
        }
    }

    /**
     * Simple wrapper that mimics the real library's {@code InterceptorWithPriority}
     * class.  It stores the delegate interceptor and a priority (defaulted to 0).
     */
    public static final class InterceptorWithPriority {

        // The field name is deliberately generic – the test only cares that a
        // field of type {@link ConfigSourceInterceptor} exists.
        private final ConfigSourceInterceptor interceptor;

        private final int priority;

        InterceptorWithPriority(ConfigSourceInterceptor interceptor, int priority) {
            this.interceptor = interceptor;
            this.priority = priority;
        }

        public ConfigSourceInterceptor getInterceptor() {
            return interceptor;
        }

        public int getPriority() {
            return priority;
        }
    }

    /**
     * Marker interface for interceptor factories – not used in the tests.
     */
    public interface ConfigSourceInterceptorFactory {

        ConfigSourceInterceptor create();
    }

    /**
     * Marker interface for a source provider – not used in the tests.
     */
    public interface ConfigSourceProvider {
    }

    /**
     * Marker interface for a source factory – not used in the tests.
     */
    public interface ConfigSourceFactory {
    }

    /**
     * Minimal representation of a configuration source interceptor.
     */
    interface ConfigSourceInterceptor {

        ConfigValue getValue(ConfigSourceInterceptorContext context, String name);
    }

    /**
     * Minimal representation of the context passed to an interceptor.
     */
    class ConfigSourceInterceptorContext {
        // No behaviour needed for the tests.
    }

    /**
     * Minimal representation of a configuration value.
     */
    class ConfigValue {
        // No behaviour needed for the tests.
    }

//     @BeforeEach
    void setupBeforeEach() {
        // A fresh builder for each test ensures isolation.
        builder = new SmallRyeConfigBuilder();
        // The original test accidentally created a second instance; keep it
        // to preserve the original intent (no functional impact).
        builder = new SmallRyeConfigBuilder();
    }

    /**
     * Extracts the {@link ConfigSourceInterceptor} wrapped inside an
     * {@code InterceptorWithPriority} instance using reflection.
     *
     * @param wrapper the {@code InterceptorWithPriority} object
     * @return the underlying interceptor (may be {@code null})
     */
    private ConfigSourceInterceptor unwrapInterceptor(Object wrapper) {
        for (Field f : wrapper.getClass().getDeclaredFields()) {
            if (ConfigSourceInterceptor.class.isAssignableFrom(f.getType())) {
                f.setAccessible(true);
                try {
                    return (ConfigSourceInterceptor) f.get(wrapper);
                } catch (IllegalAccessException e) {
                    throw new RuntimeException(e);
                }
            }
        }
        fail("Unable to find wrapped ConfigSourceInterceptor in " + wrapper.getClass());
        // unreachable
        return null;
    }

    /**
     * Returns an immutable view of the stored interceptor wrappers.
     */
    public List<InterceptorWithPriority> getInterceptors() {
        return Collections.unmodifiableList(interceptors);
    }

    /**
     * Adds one or more {@link ConfigSourceInterceptor}s to the builder.
     *
     * @param interceptors the interceptors to add; may be empty but must not be {@code null}
     * @return this builder (fluent API)
     * @throws NullPointerException if the var‑args array itself is {@code null}
     *                              or if any element inside it is {@code null}
     */
    public SmallRyeConfigBuilder withInterceptors(ConfigSourceInterceptor... interceptors) {
        Objects.requireNonNull(interceptors, "The var‑args array must not be null");
        for (ConfigSourceInterceptor interceptor : interceptors) {
            Objects.requireNonNull(interceptor, "Interceptor elements must not be null");
            // In the real implementation a priority can be supplied; for the tests
            // a default of 0 is sufficient.
            this.interceptors.add(new InterceptorWithPriority(interceptor, 0));
        }
        return this;
    }

    /**
     * Stub – does nothing but returns {@code this}.
     */
    public SmallRyeConfigBuilder withInterceptorFactories(ConfigSourceInterceptorFactory... factories) {
        // No behaviour required for the tests.
        return this;
    }

    /**
     * Stub – does nothing but returns {@code this}.
     */
    public SmallRyeConfigBuilder withSources(ConfigSourceProvider provider) {
        // No behaviour required for the tests.
        return this;
    }

    /**
     * Stub – does nothing but returns {@code this}.
     */
    public SmallRyeConfigBuilder withSources(ConfigSourceFactory... factories) {
        // No behaviour required for the tests.
        return this;
    }

    /**
     * Stub – returns the current list (used internally by the tests).
     */
    public List<InterceptorWithPriority> discoverInterceptors() {
        return getInterceptors();
    }

//     @Test
//     void withSingleInterceptorAddsToListAndReturnsBuilder() {
//         ConfigSourceInterceptor interceptor = mock(ConfigSourceInterceptor.class);
//         SmallRyeConfigBuilder returned = builder.withInterceptors(interceptor);
//         // Fluent API: the same instance must be returned.
//         assertSame(builder, returned, "withInterceptors should return the same builder instance");
//         List<?> interceptors = builder.getInterceptors();
//         assertEquals(1, interceptors.size(), "Exactly one interceptor should be stored after a single call");
//         // The stored element is a wrapper (InterceptorWithPriority); we only verify its type name
//         // without accessing private fields.
//         assertTrue(interceptors.get(0).getClass().getSimpleName().contains("InterceptorWithPriority"), "Stored element should be an InterceptorWithPriority wrapper");
//     }

//     @Test
//     void withMultipleInterceptorsAddsAllInOrder() {
//         ConfigSourceInterceptor i1 = mock(ConfigSourceInterceptor.class);
//         ConfigSourceInterceptor i2 = mock(ConfigSourceInterceptor.class);
//         ConfigSourceInterceptor i3 = mock(ConfigSourceInterceptor.class);
//         builder.withInterceptors(i1, i2, i3);
//         List<?> stored = builder.getInterceptors();
//         assertEquals(3, stored.size(), "All provided interceptors should be stored");
//         // Verify order by checking that the wrappers are distinct objects (they are created per interceptor)
//         // and that the list size matches the number supplied.
//     }

//     @Test
//     void withEmptyVarArgsDoesNotChangeInterceptorsList() {
//         assertTrue(builder.getInterceptors().isEmpty(), "Builder should start with no interceptors");
//         SmallRyeConfigBuilder returned = builder.withInterceptors();
//         assertSame(builder, returned, "Method must return the same builder instance");
//         assertTrue(builder.getInterceptors().isEmpty(), "Calling withInterceptors() with no arguments must leave the list unchanged");
//     }

//     @Test
//     @DisplayName("Null element inside var‑args array causes NullPointerException")
//     void withNullElementThrowsNPE() {
//         ConfigSourceInterceptor valid = mock(ConfigSourceInterceptor.class);
//         ConfigSourceInterceptor[] array = new ConfigSourceInterceptor[] { valid, null, valid };
//         assertThrows(NullPointerException.class, () -> builder.withInterceptors(array), "A null element should cause NPE when the method tries to wrap it");
//     }

//     @Test
//     @DisplayName("Passing a null var‑args array throws NullPointerException")
//     void withNullVarArgsArrayThrowsNPE() {
//         assertThrows(NullPointerException.class, () -> builder.withInterceptors((ConfigSourceInterceptor[]) null), "A null var‑args array must cause NPE before the loop starts");
//     }

//     @Test
//     @DisplayName("Cumulative addition – second call appends to existing list")
//     void cumulativeAddition() {
//         ConfigSourceInterceptor first = mock(ConfigSourceInterceptor.class);
//         ConfigSourceInterceptor second = mock(ConfigSourceInterceptor.class);
//         // first call
//         builder.withInterceptors(first);
//         assertEquals(1, builder.getInterceptors().size(), "After first call the list size must be 1");
//         assertSame(first, unwrapInterceptor(builder.getInterceptors().get(0)));
//         // second call
//         builder.withInterceptors(second);
//         assertEquals(2, builder.getInterceptors().size(), "After second call the list size must be 2");
//         assertSame(first, unwrapInterceptor(builder.getInterceptors().get(0)));
//         assertSame(second, unwrapInterceptor(builder.getInterceptors().get(1)));
//     }

//     @Test
//     @DisplayName("Duplicate interceptor instances are stored twice (no deduplication)")
//     void duplicateInterceptorInstances() {
//         ConfigSourceInterceptor dup = mock(ConfigSourceInterceptor.class);
//         builder.withInterceptors(dup, dup);
//         List<?> stored = builder.getInterceptors();
//         assertEquals(2, stored.size(), "Both duplicate instances should be stored");
//         ConfigSourceInterceptor first = unwrapInterceptor(stored.get(0));
//         ConfigSourceInterceptor second = unwrapInterceptor(stored.get(1));
//         assertSame(dup, first, "First wrapper must contain the original instance");
//         assertSame(dup, second, "Second wrapper must contain the same original instance");
//     }

//     @Test
//     @DisplayName("Ordering with different interceptor implementation types")
//     void orderingWithDifferentTypes() {
//         InterceptorA a = new InterceptorA();
//         InterceptorB b = new InterceptorB();
//         InterceptorC c = new InterceptorC();
//         builder.withInterceptors(a, b, c);
//         List<?> stored = builder.getInterceptors();
//         assertEquals(3, stored.size(), "Three interceptors should be stored");
//         assertEquals(InterceptorA.class, unwrapInterceptor(stored.get(0)).getClass(), "First interceptor should be InterceptorA");
//         assertEquals(InterceptorB.class, unwrapInterceptor(stored.get(1)).getClass(), "Second interceptor should be InterceptorB");
//         assertEquals(InterceptorC.class, unwrapInterceptor(stored.get(2)).getClass(), "Third interceptor should be InterceptorC");
//     }

//     @Test
//     @DisplayName("Empty var‑args after existing interceptors does not clear the list")
//     void emptyArrayAfterExistingInterceptorsKeepsPrevious() {
//         ConfigSourceInterceptor first = mock(ConfigSourceInterceptor.class);
//         builder.withInterceptors(first);
//         assertEquals(1, builder.getInterceptors().size(), "Pre‑condition: list contains one interceptor");
//         // Call with an empty array – should be a no‑op.
//         builder.withInterceptors();
//         assertEquals(1, builder.getInterceptors().size(), "Empty call must not remove previously added interceptors");
//         assertSame(first, unwrapInterceptor(builder.getInterceptors().get(0)));
//     }
}