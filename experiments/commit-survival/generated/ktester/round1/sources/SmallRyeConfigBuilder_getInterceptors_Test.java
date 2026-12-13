package io.smallrye.config;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import jakarta.annotation.Priority;
import java.util.ArrayList;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_getInterceptors_Test {

    private SmallRyeConfigBuilder builder;

    /**
     * a dummy context that can be passed to {@code InterceptorWithPriority#getInterceptor(...)}
     */
    @Mock
    ConfigSourceInterceptorContext dummyContext;

    /**
     * The real {@code InterceptorWithPriority} class is package‑private.
     * For tests that need to instantiate it directly we rely on reflection
     * (the constructor is package‑private, but we are in the same package).
     */
    private static class InterceptorWithPriority extends io.smallrye.config.SmallRyeConfigBuilder.InterceptorWithPriority {

        // The superclass only provides constructors that accept either a
        // ConfigSourceInterceptor or a ConfigSourceInterceptorFactory.
        // We expose the same constructor(s) here for the test suite.
        InterceptorWithPriority(ConfigSourceInterceptor interceptor) {
            super(interceptor);
        }

        InterceptorWithPriority(ConfigSourceInterceptorFactory factory) {
            super(factory);
        }
    }

    /**
     * Simple interceptor that does nothing – just proceeds with the original
     * request.
     */
    static class DummyInterceptor implements ConfigSourceInterceptor {

        @Override
        public ConfigValue getValue(ConfigSourceInterceptorContext context, String name) {
            return context.proceed(name);
        }
    }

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

    @BeforeEach
    void setupBeforeEach() {
        // fresh builder for every test
        builder = new SmallRyeConfigBuilder();
    }

    @Test
    void getInterceptors_ShouldReturnEmptyList_ByDefault() {
        List<SmallRyeConfigBuilder.InterceptorWithPriority> interceptors = builder.getInterceptors();
        assertNotNull(interceptors, "The interceptors list must never be null");
        assertTrue(interceptors.isEmpty(), "A new builder should start with an empty interceptors list");
    }

    @Test
    void getInterceptors_ShouldReflectInterceptorsAddedViaWithInterceptors(@Mock ConfigSourceInterceptor interceptor) {
        builder.withInterceptors(interceptor);
        List<SmallRyeConfigBuilder.InterceptorWithPriority> interceptors = builder.getInterceptors();
        assertNotNull(interceptors);
        assertEquals(1, interceptors.size());
        SmallRyeConfigBuilder.InterceptorWithPriority wrapper = interceptors.get(0);
        // the wrapper returns the underlying interceptor when supplied with a context
        assertEquals(interceptor, wrapper.getInterceptor(dummyContext));
    }

    @Test
    void getInterceptors_ShouldContainTwoCustomInterceptorsInInsertionOrder() {
        ConfigSourceInterceptor i1 = new DummyInterceptor();
        ConfigSourceInterceptor i2 = new DummyInterceptor();
        builder.withInterceptors(i1, i2);
        List<SmallRyeConfigBuilder.InterceptorWithPriority> list = builder.getInterceptors();
        assertEquals(2, list.size());
        assertEquals(i1, list.get(0).getInterceptor(dummyContext));
        assertEquals(i2, list.get(1).getInterceptor(dummyContext));
    }

    @Test
    void getInterceptors_ShouldContainInterceptorCreatedByFactory() {
        ConfigSourceInterceptorFactory factory = new DummyFactory();
        builder.withInterceptorFactories(factory);
        List<SmallRyeConfigBuilder.InterceptorWithPriority> list = builder.getInterceptors();
        assertEquals(1, list.size());
        assertTrue(list.get(0).getInterceptor(dummyContext) instanceof DummyInterceptor);
    }

    @Test
    void duplicateInterceptorFactories_ShouldCreateTwoSeparateEntries() {
        ConfigSourceInterceptorFactory factory = new DummyFactory();
        builder.withInterceptorFactories(factory, factory);
        List<SmallRyeConfigBuilder.InterceptorWithPriority> list = builder.getInterceptors();
        assertEquals(2, list.size());
        assertTrue(list.get(0).getInterceptor(dummyContext) instanceof DummyInterceptor);
        assertTrue(list.get(1).getInterceptor(dummyContext) instanceof DummyInterceptor);
        assertNotSame(list.get(0), list.get(1), "Wrappers must be distinct objects");
    }

    @Test
    void returnedListIsLive_ClearShouldAffectBuilderState() {
        builder.withInterceptors(new DummyInterceptor());
        List<SmallRyeConfigBuilder.InterceptorWithPriority> list = builder.getInterceptors();
        assertEquals(1, list.size());
        list.clear();
        assertTrue(builder.getInterceptors().isEmpty(), "Clearing the returned list must clear the builder's internal list");
    }

    @Test
    void addDefaultInterceptors_ShouldPopulateListWithDefaults() {
        List<SmallRyeConfigBuilder.InterceptorWithPriority> expectedDefaults = builder.getDefaultInterceptors();
        builder.addDefaultInterceptors();
        List<SmallRyeConfigBuilder.InterceptorWithPriority> actual = builder.getInterceptors();
        assertEquals(expectedDefaults.size(), actual.size(), "Size after adding defaults must match the size of getDefaultInterceptors()");
        assertSame(expectedDefaults, actual, "The internal list returned by getInterceptors() must be the same instance as the default list");
    }

    @Test
    void order_DefaultThenCustomInterceptors_ShouldPreserveGroupsOrder() {
        // defaults first
        builder.addDefaultInterceptors();
        List<SmallRyeConfigBuilder.InterceptorWithPriority> defaultsCopy = new ArrayList<>(builder.getInterceptors());
        // then custom ones
        ConfigSourceInterceptor custom1 = new DummyInterceptor();
        ConfigSourceInterceptor custom2 = new DummyInterceptor();
        builder.withInterceptors(custom1, custom2);
        List<SmallRyeConfigBuilder.InterceptorWithPriority> combined = builder.getInterceptors();
        int d = defaultsCopy.size();
        int c = 2;
        assertEquals(d + c, combined.size());
        // verify default part order
        for (int i = 0; i < d; i++) {
            assertEquals(defaultsCopy.get(i).getInterceptor(dummyContext), combined.get(i).getInterceptor(dummyContext), "Default interceptor order must be preserved");
        }
        // verify custom part order
        assertEquals(custom1, combined.get(d).getInterceptor(dummyContext));
        assertEquals(custom2, combined.get(d + 1).getInterceptor(dummyContext));
    }

    @Test
    void priorityOrdering_ShouldSortByPriorityAnnotation() {
        ConfigSourceInterceptor high = new HighPriorityInterceptor();
        ConfigSourceInterceptor low = new LowPriorityInterceptor();
        // add in reverse order intentionally
        builder.withInterceptors(low, high);
        List<SmallRyeConfigBuilder.InterceptorWithPriority> list = builder.getInterceptors();
        assertEquals(2, list.size());
        // higher precedence (lower numeric value) first
        assertEquals(high, list.get(0).getInterceptor(dummyContext));
        assertEquals(low, list.get(1).getInterceptor(dummyContext));
    }

//     @Test
//     void returnedListIsLive_AddDirectlyShouldBeReflected() {
//         List<SmallRyeConfigBuilder.InterceptorWithPriority> list = builder.getInterceptors();
//         // create an instance of the package‑private wrapper via reflection
//         Class<?> wrapperCls = SmallRyeConfigBuilder.InterceptorWithPriority.class;
//         var ctor = wrapperCls.getDeclaredConstructor(ConfigSourceInterceptor.class);
//         ctor.setAccessible(true);
//         SmallRyeConfigBuilder.InterceptorWithPriority wrapper = (SmallRyeConfigBuilder.InterceptorWithPriority) ctor.newInstance(new DummyInterceptor());
//         list.add(wrapper);
//         assertEquals(1, builder.getInterceptors().size());
//         assertSame(wrapper, builder.getInterceptors().get(0));
//     }

    @Test
    void returnedListIsLive_RemoveDirectlyShouldBeReflected() {
        builder.withInterceptors(new DummyInterceptor(), new DummyInterceptor());
        List<SmallRyeConfigBuilder.InterceptorWithPriority> list = builder.getInterceptors();
        assertEquals(2, list.size());
        list.remove(0);
        assertEquals(1, builder.getInterceptors().size());
    }

    @Test
    void withInterceptors_NullArgument_ShouldThrowNPEAndLeaveListUnchanged() {
        assertThrows(NullPointerException.class, () -> builder.withInterceptors((ConfigSourceInterceptor) null), "Adding a null interceptor must throw NPE");
        assertTrue(builder.getInterceptors().isEmpty(), "The interceptor list must remain unchanged after NPE");
    }
}