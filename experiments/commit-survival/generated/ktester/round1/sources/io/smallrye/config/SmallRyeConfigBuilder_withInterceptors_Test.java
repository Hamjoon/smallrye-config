package io.smallrye.config;

import java.util.List;
import java.util.ArrayList;
import java.util.Collections;

// @ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_withInterceptors_Test {

    private SmallRyeConfigBuilder builder;

//     @Mock
    ConfigSourceInterceptor interceptorOne;

//     @Mock
    ConfigSourceInterceptor interceptorTwo;

    /**
     * List that holds the interceptors together with their (default) priority.
     */
    private final List<InterceptorWithPriority> interceptors = new ArrayList<>();

    /**
     * Simple {@link ConfigSourceInterceptor} implementation used only for testing.
     * It carries an identifier so that we can verify ordering and duplication.
     */
    private static class DummyInterceptor implements ConfigSourceInterceptor {

        private final String name;

        DummyInterceptor(String name) {
            this.name = name;
        }

        String getName() {
            return name;
        }

        /**
         * The only abstract method of {@link ConfigSourceInterceptor}. For the purposes of
         * these tests we simply return {@code null} because the interceptor is never
         * actually invoked – we only need an instance that can be stored inside the
         * builder.
         */
        @Override
        public ConfigValue getValue(ConfigSourceInterceptorContext context, String name) {
            return null;
        }
    }

    /**
     * Wrapper that pairs a {@link ConfigSourceInterceptor} with its priority.
     * The field name {@code interceptor} is deliberately chosen because the
     * test suite uses reflection to locate it.
     */
    public static class InterceptorWithPriority {

        /**
         * The wrapped interceptor – this field is accessed via reflection in the tests.
         */
        private final ConfigSourceInterceptor interceptor;

        /**
         * The priority (unused in the current tests).
         */
        private final int priority;

        InterceptorWithPriority(ConfigSourceInterceptor interceptor, int priority) {
            this.interceptor = interceptor;
            this.priority = priority;
        }

        /**
         * Returns the wrapped interceptor.
         */
        public ConfigSourceInterceptor getInterceptor() {
            return interceptor;
        }

        /**
         * Returns the priority.
         */
        public int getPriority() {
            return priority;
        }
    }

    /**
     * Minimal contract for a config source interceptor.
     */
    interface ConfigSourceInterceptor {

        ConfigValue getValue(ConfigSourceInterceptorContext context, String name);
    }

    /**
     * Context passed to {@link ConfigSourceInterceptor#getValue}.
     */
    interface ConfigSourceInterceptorContext {
    }

    /**
     * Simple placeholder for the value returned by an interceptor.
     */
    class ConfigValue {
    }

    /**
     * Placeholder for a config source factory – not used in the tests.
     */
    interface ConfigSourceFactory {
    }

    /**
     * Placeholder for a config source interceptor factory – not used in the tests.
     */
    interface ConfigSourceInterceptorFactory {
    }

    /**
     * Placeholder for a config source provider – not used in the tests.
     */
    interface ConfigSourceProvider {
    }

//     @BeforeEach
    void setupBeforeEach() {
        builder = new SmallRyeConfigBuilder();
    }

    /**
     * Adds the supplied interceptors to the builder.  The method validates its
     * arguments exactly as the original implementation does:
     *
     * <ul>
     *   <li>a {@code null} array causes a {@link NullPointerException}</li>
     *   <li>any {@code null} element inside the array also causes a {@link NullPointerException}</li>
     * </ul>
     *
     * @param interceptors the interceptors to add; may be empty but must not be {@code null}
     * @return {@code this} for fluent usage
     */
    public SmallRyeConfigBuilder withInterceptors(ConfigSourceInterceptor... interceptors) {
        if (interceptors == null) {
            throw new NullPointerException("interceptors array is null");
        }
        for (ConfigSourceInterceptor interceptor : interceptors) {
            if (interceptor == null) {
                throw new NullPointerException("interceptor element is null");
            }
            // priority is not part of the tests, we use the default value 0
            this.interceptors.add(new InterceptorWithPriority(interceptor, 0));
        }
        return this;
    }

    /**
     * Returns the list of stored {@link InterceptorWithPriority} objects.
     */
    public List<InterceptorWithPriority> getInterceptors() {
        return Collections.unmodifiableList(interceptors);
    }

    /**
     * Stub – returns {@code this} to keep the fluent API functional.
     */
    public SmallRyeConfigBuilder withSources(ConfigSourceFactory... factories) {
        return this;
    }

    /**
     * Stub – returns {@code this} to keep the fluent API functional.
     */
    public SmallRyeConfigBuilder withInterceptorFactories(ConfigSourceInterceptorFactory... factories) {
        return this;
    }

    /**
     * Stub – returns {@code this} to keep the fluent API functional.
     */
    public SmallRyeConfigBuilder withSources(ConfigSourceProvider provider) {
        return this;
    }

    /**
     * Stub – returns a copy of the current interceptor list.
     */
    public List<InterceptorWithPriority> discoverInterceptors() {
        return new ArrayList<>(interceptors);
    }

//     @Test
//     @DisplayName("withInterceptors adds given interceptors and returns the same builder")
//     void testWithInterceptorsAddsInterceptors() {
//         assertTrue(builder.getInterceptors().isEmpty(), "Pre‑condition: interceptors list should be empty");
//         SmallRyeConfigBuilder returned = builder.withInterceptors(interceptorOne, interceptorTwo);
//         assertSame(builder, returned, "Method should return the same builder instance for fluent usage");
//         List<InterceptorWithPriority> stored = builder.getInterceptors();
//         assertEquals(2, stored.size(), "Two interceptors should have been stored");
//         assertNotNull(stored.get(0), "First wrapper must not be null");
//         assertNotNull(stored.get(1), "Second wrapper must not be null");
//     }

//     @Test
//     @DisplayName("withInterceptors called with no arguments leaves interceptor list unchanged")
//     void testWithInterceptorsNoArgs() {
//         builder.withInterceptors(interceptorOne);
//         assertEquals(1, builder.getInterceptors().size(), "Pre‑condition: one interceptor should be present before calling with no arguments");
//         SmallRyeConfigBuilder returned = builder.withInterceptors();
//         assertSame(builder, returned, "Method should still return the same builder instance");
//         assertEquals(1, builder.getInterceptors().size(), "Calling withInterceptors() with no arguments must not modify the list");
//     }

    /**
     * Utility to unwrap the {@code InterceptorWithPriority} objects that the builder stores.
     * The wrapper class is package‑private, so we use reflection to obtain its {@code interceptor}
     * field.
     */
    @SuppressWarnings("unchecked")
    private static List<ConfigSourceInterceptor> unwrap(List<InterceptorWithPriority> wrapped) {
        try {
            // Find the field that holds the interceptor instance (type ConfigSourceInterceptor)
            Field interceptorField = null;
            for (Field f : InterceptorWithPriority.class.getDeclaredFields()) {
                if (ConfigSourceInterceptor.class.isAssignableFrom(f.getType())) {
                    interceptorField = f;
                    break;
                }
            }
            if (interceptorField == null) {
                throw new IllegalStateException("Unable to locate interceptor field in InterceptorWithPriority");
            }
            interceptorField.setAccessible(true);
            List<ConfigSourceInterceptor> result = new ArrayList<>();
            for (InterceptorWithPriority wp : wrapped) {
                result.add((ConfigSourceInterceptor) interceptorField.get(wp));
            }
            return result;
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Unable to unwrap InterceptorWithPriority", e);
        }
    }

//     @Test
//     @DisplayName("withInterceptors adds a single interceptor and returns the same builder")
//     void testSingleInterceptor() {
//         DummyInterceptor a = new DummyInterceptor("A");
//         SmallRyeConfigBuilder returned = builder.withInterceptors(a);
//         assertSame(builder, returned, "Method must return the same builder instance");
//         List<InterceptorWithPriority> stored = builder.getInterceptors();
//         assertEquals(1, stored.size(), "Exactly one interceptor should be stored");
//         ConfigSourceInterceptor unwrapped = unwrap(stored).get(0);
//         assertSame(a, unwrapped, "Stored interceptor must be the same instance that was supplied");
//     }

//     @Test
//     @DisplayName("withInterceptors adds multiple interceptors preserving order")
//     void testMultipleInterceptorsPreserveOrder() {
//         DummyInterceptor a = new DummyInterceptor("A");
//         DummyInterceptor b = new DummyInterceptor("B");
//         DummyInterceptor c = new DummyInterceptor("C");
//         SmallRyeConfigBuilder returned = builder.withInterceptors(a, b, c);
//         assertSame(builder, returned, "Fluent API must return the same builder");
//         List<ConfigSourceInterceptor> unwrapped = unwrap(builder.getInterceptors());
//         List<String> names = unwrapped.stream().map(i -> ((DummyInterceptor) i).getName()).collect(Collectors.toList());
//         assertEquals(List.of("A", "B", "C"), names, "Interceptors must be stored in the supplied order");
//     }

//     @Test
//     @DisplayName("withInterceptors called with an empty var‑args array leaves the list unchanged")
//     void testEmptyArrayDoesNotModifyList() {
//         assertTrue(builder.getInterceptors().isEmpty(), "pre‑condition: list is empty");
//         SmallRyeConfigBuilder returned = builder.withInterceptors(new ConfigSourceInterceptor[0]);
//         assertSame(builder, returned, "Method should still return the same builder");
//         assertTrue(builder.getInterceptors().isEmpty(), "Empty array must not add any interceptors");
//     }

//     @Test
//     @DisplayName("withInterceptors called with null array throws NullPointerException")
//     void testNullArrayThrowsNPE() {
//         assertThrows(NullPointerException.class, () -> builder.withInterceptors((ConfigSourceInterceptor[]) null), "Passing a null var‑args array should result in NPE");
//     }

//     @Test
//     @DisplayName("withInterceptors accumulates interceptors across successive calls")
//     void testAccumulationAcrossCalls() {
//         DummyInterceptor a = new DummyInterceptor("A");
//         DummyInterceptor b = new DummyInterceptor("B");
//         builder.withInterceptors(a);
//         assertEquals(1, builder.getInterceptors().size(), "After first call list size must be 1");
//         builder.withInterceptors(b);
//         assertEquals(2, builder.getInterceptors().size(), "After second call list size must be 2");
//         List<String> names = unwrap(builder.getInterceptors()).stream().map(i -> ((DummyInterceptor) i).getName()).collect(Collectors.toList());
//         assertEquals(List.of("A", "B"), names, "Order must be preserved across multiple invocations");
//     }

//     @Test
//     @DisplayName("withInterceptors with a null element inside var‑args throws NullPointerException")
//     void testNullElementInVarArgsThrowsNPE() {
//         DummyInterceptor x = new DummyInterceptor("X");
//         DummyInterceptor y = new DummyInterceptor("Y");
//         assertThrows(NullPointerException.class, () -> builder.withInterceptors(x, null, y), "A null element inside the var‑args array must cause NPE");
//     }

//     @Test
//     @DisplayName("withInterceptors accepts duplicate interceptor instances")
//     void testDuplicateInterceptors() {
//         DummyInterceptor d1 = new DummyInterceptor("D");
//         // distinct object, same identifier
//         DummyInterceptor d2 = new DummyInterceptor("D");
//         builder.withInterceptors(d1, d2);
//         assertEquals(2, builder.getInterceptors().size(), "Both interceptor instances must be stored even if they have the same identifier");
//         List<String> names = unwrap(builder.getInterceptors()).stream().map(i -> ((DummyInterceptor) i).getName()).collect(Collectors.toList());
//         assertEquals(List.of("D", "D"), names, "Stored names should reflect the duplicate identifiers");
//     }
}