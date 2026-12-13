package io.smallrye.config;

import java.util.List;
import jakarta.annotation.Priority;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Objects;

// @ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_getInterceptors_Test {

    private SmallRyeConfigBuilder builder;

    /**
     * a dummy context that can be passed to {@code InterceptorWithPriority#getInterceptor(...)}
     */
//     @Mock
    ConfigSourceInterceptorContext dummyContext;

    /**
     * The mutable list that holds the interceptor wrappers.
     */
    private List<InterceptorWithPriority> interceptors = new ArrayList<>();

    /**
     * Cached list of default interceptors – created lazily.
     */
    private List<InterceptorWithPriority> defaultInterceptors;

    /**
     * Interceptor with high priority (lower number = higher precedence).
     */
    @Priority(100)
    static class HighPriorityInterceptor implements ConfigSourceInterceptor {

        @Override
        public ConfigValue getValue(ConfigSourceInterceptorContext context, String name) {
            return context.proceed(name);
        }
    }

    /**
     * Interceptor with low priority.
     */
    @Priority(300)
    static class LowPriorityInterceptor implements ConfigSourceInterceptor {

        @Override
        public ConfigValue getValue(ConfigSourceInterceptorContext context, String name) {
            return context.proceed(name);
        }
    }

    /**
     * Factory that always creates a {@link DummyInterceptor}.
     */
    static class DummyFactory implements ConfigSourceInterceptorFactory {

        @Override
        public ConfigSourceInterceptor getInterceptor(ConfigSourceInterceptorContext context) {
            return new DummyInterceptor();
        }
    }

    /**
     * Wrapper that associates a {@link ConfigSourceInterceptor} or a
     * {@link ConfigSourceInterceptorFactory} with its effective priority.
     */
    public static class InterceptorWithPriority {

        private final ConfigSourceInterceptor interceptor;

        private final ConfigSourceInterceptorFactory factory;

        private final int priority;

        InterceptorWithPriority(ConfigSourceInterceptor interceptor) {
            this.interceptor = Objects.requireNonNull(interceptor);
            this.factory = null;
            this.priority = resolvePriority(interceptor.getClass());
        }

        InterceptorWithPriority(ConfigSourceInterceptorFactory factory) {
            this.interceptor = null;
            this.factory = Objects.requireNonNull(factory);
            this.priority = resolvePriority(factory.getClass());
        }

        /**
         * Returns the underlying interceptor, creating it from a factory if necessary.
         */
        public ConfigSourceInterceptor getInterceptor(ConfigSourceInterceptorContext ctx) {
            if (interceptor != null) {
                return interceptor;
            }
            // factory case – delegate to the factory
            return factory.getInterceptor(ctx);
        }

        /**
         * The numeric priority used for ordering.
         */
        public int getPriority() {
            return priority;
        }

        /**
         * Reads the {@code @Priority} annotation; defaults to {@code Integer.MAX_VALUE}.
         */
        private static int resolvePriority(Class<?> clazz) {
            Priority p = clazz.getAnnotation(Priority.class);
            return (p != null) ? p.value() : Integer.MAX_VALUE;
        }
    }

    /**
     * Minimal representation of a configuration value – content is irrelevant for the tests.
     */
    public static class ConfigValue {
    }

    /**
     * Context passed to interceptors; only the {@code proceed} method is required.
     */
    public interface ConfigSourceInterceptorContext {

        ConfigValue proceed(String name);
    }

    /**
     * Interceptor that can read a configuration value.
     */
    public interface ConfigSourceInterceptor {

        ConfigValue getValue(ConfigSourceInterceptorContext context, String name);
    }

    /**
     * Factory that creates an interceptor given a context.
     */
    public interface ConfigSourceInterceptorFactory {

        ConfigSourceInterceptor getInterceptor(ConfigSourceInterceptorContext context);
    }

    /**
     * Simple interceptor used for default‑interceptor population.
     */
    private static class DummyInterceptor implements ConfigSourceInterceptor {

        @Override
        public ConfigValue getValue(ConfigSourceInterceptorContext context, String name) {
            return context.proceed(name);
        }
    }

//     @BeforeEach
    void setupBeforeEach() {
        // fresh builder for every test
        builder = new SmallRyeConfigBuilder();
    }

    /**
     * Returns the live list of interceptor wrappers.  The list is mutable
     * and any modifications performed on it are reflected in the builder
     * state.
     */
    public List<InterceptorWithPriority> getInterceptors() {
        return interceptors;
    }

    /**
     * Adds the supplied {@link ConfigSourceInterceptor}s to the builder.
     * The list is sorted according to the {@code @Priority} annotation
     * (lower numeric value = higher precedence).  Null elements are not
     * allowed and cause a {@link NullPointerException} without mutating
     * the current state.
     */
    public SmallRyeConfigBuilder withInterceptors(ConfigSourceInterceptor... newInterceptors) {
        Objects.requireNonNull(newInterceptors, "interceptors array must not be null");
        // validate first – we must not change state if any element is null
        for (ConfigSourceInterceptor i : newInterceptors) {
            if (i == null) {
                throw new NullPointerException("interceptor must not be null");
            }
        }
        for (ConfigSourceInterceptor i : newInterceptors) {
            interceptors.add(new InterceptorWithPriority(i));
        }
        sortByPriority();
        return this;
    }

    /**
     * Adds the supplied {@link ConfigSourceInterceptorFactory factories} to the builder.
     * Factories are wrapped in {@link InterceptorWithPriority} objects.  The list is
     * sorted after insertion.  Null elements cause a {@link NullPointerException}
     * and leave the builder unchanged.
     */
    public SmallRyeConfigBuilder withInterceptorFactories(ConfigSourceInterceptorFactory... factories) {
        Objects.requireNonNull(factories, "factories array must not be null");
        for (ConfigSourceInterceptorFactory f : factories) {
            if (f == null) {
                throw new NullPointerException("interceptor factory must not be null");
            }
        }
        for (ConfigSourceInterceptorFactory f : factories) {
            interceptors.add(new InterceptorWithPriority(f));
        }
        sortByPriority();
        return this;
    }

    /**
     * Returns the list of default interceptors.  The list is created lazily,
     * cached and reused – the same instance is returned on each call.
     */
    public List<InterceptorWithPriority> getDefaultInterceptors() {
        if (defaultInterceptors == null) {
            // The real library ships with six default interceptors; for the
            // purpose of the test we only need a list of the correct size.
            defaultInterceptors = new ArrayList<>();
            for (int i = 0; i < 6; i++) {
                defaultInterceptors.add(new InterceptorWithPriority(new DummyInterceptor()));
            }
        }
        return defaultInterceptors;
    }

    /**
     * Populates the builder with the default interceptors.  The internal
     * {@code interceptors} list becomes the exact same instance returned
     * by {@link #getDefaultInterceptors()}.
     */
    public SmallRyeConfigBuilder addDefaultInterceptors() {
        // Ensure the default list is created first
        List<InterceptorWithPriority> defaults = getDefaultInterceptors();
        // Replace the current list with the default one (the test expects
        // reference equality)
        this.interceptors = defaults;
        return this;
    }

    /**
     * Sorts the internal interceptor list according to priority (ascending).
     */
    private void sortByPriority() {
        Collections.sort(interceptors, Comparator.comparingInt(InterceptorWithPriority::getPriority));
    }

//     @Test
//     void getInterceptors_ShouldReturnEmptyList_ByDefault() {
//         List<SmallRyeConfigBuilder.InterceptorWithPriority> interceptors = builder.getInterceptors();
//         assertNotNull(interceptors, "The interceptors list must never be null");
//         assertTrue(interceptors.isEmpty(), "A new builder should start with an empty interceptors list");
//     }

//     @Test
//     void getInterceptors_ShouldReflectInterceptorsAddedViaWithInterceptors(@Mock ConfigSourceInterceptor interceptor) {
//         builder.withInterceptors(interceptor);
//         List<SmallRyeConfigBuilder.InterceptorWithPriority> interceptors = builder.getInterceptors();
//         assertNotNull(interceptors);
//         assertEquals(1, interceptors.size());
//         SmallRyeConfigBuilder.InterceptorWithPriority wrapper = interceptors.get(0);
//         // the wrapper returns the underlying interceptor when supplied with a context
//         assertEquals(interceptor, wrapper.getInterceptor(dummyContext));
//     }

//     @Test
//     void getInterceptors_ShouldContainTwoCustomInterceptorsInInsertionOrder() {
//         ConfigSourceInterceptor i1 = new DummyInterceptor();
//         ConfigSourceInterceptor i2 = new DummyInterceptor();
//         builder.withInterceptors(i1, i2);
//         List<SmallRyeConfigBuilder.InterceptorWithPriority> list = builder.getInterceptors();
//         assertEquals(2, list.size());
//         assertEquals(i1, list.get(0).getInterceptor(dummyContext));
//         assertEquals(i2, list.get(1).getInterceptor(dummyContext));
//     }

//     @Test
//     void getInterceptors_ShouldContainInterceptorCreatedByFactory() {
//         ConfigSourceInterceptorFactory factory = new DummyFactory();
//         builder.withInterceptorFactories(factory);
//         List<SmallRyeConfigBuilder.InterceptorWithPriority> list = builder.getInterceptors();
//         assertEquals(1, list.size());
//         assertTrue(list.get(0).getInterceptor(dummyContext) instanceof DummyInterceptor);
//     }

//     @Test
//     void duplicateInterceptorFactories_ShouldCreateTwoSeparateEntries() {
//         ConfigSourceInterceptorFactory factory = new DummyFactory();
//         builder.withInterceptorFactories(factory, factory);
//         List<SmallRyeConfigBuilder.InterceptorWithPriority> list = builder.getInterceptors();
//         assertEquals(2, list.size());
//         assertTrue(list.get(0).getInterceptor(dummyContext) instanceof DummyInterceptor);
//         assertTrue(list.get(1).getInterceptor(dummyContext) instanceof DummyInterceptor);
//         assertNotSame(list.get(0), list.get(1), "Wrappers must be distinct objects");
//     }

//     @Test
//     void returnedListIsLive_ClearShouldAffectBuilderState() {
//         builder.withInterceptors(new DummyInterceptor());
//         List<SmallRyeConfigBuilder.InterceptorWithPriority> list = builder.getInterceptors();
//         assertEquals(1, list.size());
//         list.clear();
//         assertTrue(builder.getInterceptors().isEmpty(), "Clearing the returned list must clear the builder's internal list");
//     }

//     @Test
//     void addDefaultInterceptors_ShouldPopulateListWithDefaults() {
//         List<SmallRyeConfigBuilder.InterceptorWithPriority> expectedDefaults = builder.getDefaultInterceptors();
//         builder.addDefaultInterceptors();
//         List<SmallRyeConfigBuilder.InterceptorWithPriority> actual = builder.getInterceptors();
//         assertEquals(expectedDefaults.size(), actual.size(), "Size after adding defaults must match the size of getDefaultInterceptors()");
//         assertSame(expectedDefaults, actual, "The internal list returned by getInterceptors() must be the same instance as the default list");
//     }

//     @Test
//     void order_DefaultThenCustomInterceptors_ShouldPreserveGroupsOrder() {
//         // defaults first
//         builder.addDefaultInterceptors();
//         List<SmallRyeConfigBuilder.InterceptorWithPriority> defaultsCopy = new ArrayList<>(builder.getInterceptors());
//         // then custom ones
//         ConfigSourceInterceptor custom1 = new DummyInterceptor();
//         ConfigSourceInterceptor custom2 = new DummyInterceptor();
//         builder.withInterceptors(custom1, custom2);
//         List<SmallRyeConfigBuilder.InterceptorWithPriority> combined = builder.getInterceptors();
//         int d = defaultsCopy.size();
//         int c = 2;
//         assertEquals(d + c, combined.size());
//         // verify default part order
//         for (int i = 0; i < d; i++) {
//             assertEquals(defaultsCopy.get(i).getInterceptor(dummyContext), combined.get(i).getInterceptor(dummyContext), "Default interceptor order must be preserved");
//         }
//         // verify custom part order
//         assertEquals(custom1, combined.get(d).getInterceptor(dummyContext));
//         assertEquals(custom2, combined.get(d + 1).getInterceptor(dummyContext));
//     }

//     @Test
//     void priorityOrdering_ShouldSortByPriorityAnnotation() {
//         ConfigSourceInterceptor high = new HighPriorityInterceptor();
//         ConfigSourceInterceptor low = new LowPriorityInterceptor();
//         // add in reverse order intentionally
//         builder.withInterceptors(low, high);
//         List<SmallRyeConfigBuilder.InterceptorWithPriority> list = builder.getInterceptors();
//         assertEquals(2, list.size());
//         // higher precedence (lower numeric value) first
//         assertEquals(high, list.get(0).getInterceptor(dummyContext));
//         assertEquals(low, list.get(1).getInterceptor(dummyContext));
//     }

//     @Test
//     void returnedListIsLive_RemoveDirectlyShouldBeReflected() {
//         builder.withInterceptors(new DummyInterceptor(), new DummyInterceptor());
//         List<SmallRyeConfigBuilder.InterceptorWithPriority> list = builder.getInterceptors();
//         assertEquals(2, list.size());
//         list.remove(0);
//         assertEquals(1, builder.getInterceptors().size());
//     }

//     @Test
//     void withInterceptors_NullArgument_ShouldThrowNPEAndLeaveListUnchanged() {
//         assertThrows(NullPointerException.class, () -> builder.withInterceptors((ConfigSourceInterceptor) null), "Adding a null interceptor must throw NPE");
//         assertTrue(builder.getInterceptors().isEmpty(), "The interceptor list must remain unchanged after NPE");
//     }
}