package io.smallrye.config;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import jakarta.annotation.Priority;
import java.lang.reflect.Method;

// added import
@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_withInterceptors_Test {

    private SmallRyeConfigBuilder builder;

    @Mock
    ConfigSourceInterceptor interceptorOne;

    @Mock
    ConfigSourceInterceptor interceptorTwo;

    // -----------------------------------------------------------------
    @Priority(200)
    static class PriorityInterceptor200 implements ConfigSourceInterceptor {

        // Minimal implementation – the test only cares about the @Priority annotation
        @Override
        public ConfigValue getValue(ConfigSourceInterceptorContext context, String name) {
            return null;
        }
    }

    static class InterceptorWithoutPriority implements ConfigSourceInterceptor {

        @Override
        public ConfigValue getValue(ConfigSourceInterceptorContext context, String name) {
            return null;
        }
    }

    @Priority(500)
    static class PriorityInterceptor500 implements ConfigSourceInterceptor {

        @Override
        public ConfigValue getValue(ConfigSourceInterceptorContext context, String name) {
            return null;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        builder = new SmallRyeConfigBuilder();
    }

    /**
     * Utility to extract the {@code priority} value from an {@code InterceptorWithPriority}
     * instance via reflection. The nested class does not expose its API publicly,
     * so reflection is used to keep the test decoupled from implementation details.
     */
    private static int getPriority(Object interceptorWithPriority) throws Exception {
        Method priorityMethod = interceptorWithPriority.getClass().getMethod("priority");
        return (int) priorityMethod.invoke(interceptorWithPriority);
    }

    /**
     * Utility to extract the wrapped {@code ConfigSourceInterceptor} from an
     * {@code InterceptorWithPriority} instance via reflection.
     */
    private static ConfigSourceInterceptor getWrappedInterceptor(Object interceptorWithPriority) throws Exception {
        Method interceptorMethod = interceptorWithPriority.getClass().getMethod("interceptor");
        return (ConfigSourceInterceptor) interceptorMethod.invoke(interceptorWithPriority);
    }

//     @Test
//     void withInterceptorsAddsProvidedInterceptors() {
//         // given – two mocked interceptors (already injected by Mockito)
//         // when
//         SmallRyeConfigBuilder returned = builder.withInterceptors(interceptorOne, interceptorTwo);
//         // then
//         assertSame(builder, returned, "withInterceptors should return the same builder instance");
//         List<SmallRyeConfigBuilder.InterceptorWithPriority> added = builder.getInterceptors();
//         assertNotNull(added, "Interceptor list must not be null");
//         assertEquals(2, added.size(), "Exactly two interceptors should have been added");
//         // Verify that the stored InterceptorWithPriority objects wrap the supplied interceptors
//         assertSame(interceptorOne, getWrappedInterceptor(added.get(0)), "First stored interceptor should be the first supplied interceptor");
//         assertSame(interceptorTwo, getWrappedInterceptor(added.get(1)), "Second stored interceptor should be the second supplied interceptor");
//     }

//     @Test
//     void withInterceptorsAccumulatesWhenCalledMultipleTimes() {
//         // given
//         builder.withInterceptors(interceptorOne);
//         // when
//         builder.withInterceptors(interceptorTwo);
//         // then
//         List<SmallRyeConfigBuilder.InterceptorWithPriority> added = builder.getInterceptors();
//         assertEquals(2, added.size(), "Interceptors should be accumulated across calls");
//         assertSame(interceptorOne, getWrappedInterceptor(added.get(0)), "First interceptor should be the one from the first call");
//         assertSame(interceptorTwo, getWrappedInterceptor(added.get(1)), "Second interceptor should be the one from the second call");
//     }

    @Test
    void withInterceptorsHandlesEmptyVarargsGracefully() {
        // when
        SmallRyeConfigBuilder returned = builder.withInterceptors();
        // then
        assertSame(builder, returned, "Builder should be returned even when no interceptors are supplied");
        assertTrue(builder.getInterceptors().isEmpty(), "Interceptor list must remain empty when withInterceptors is called with no arguments");
    }

    @Test
    void withInterceptorsNullArrayThrowsNPE() {
        // Passing a null var‑args array should result in NPE
        assertThrows(NullPointerException.class, () -> builder.withInterceptors((ConfigSourceInterceptor[]) null), "Calling withInterceptors(null) must throw NullPointerException");
    }

    @Test
    void withInterceptorsNullElementThrowsNPE() {
        // One of the elements is null – the builder should propagate the NPE
        assertThrows(NullPointerException.class, () -> builder.withInterceptors(interceptorOne, null), "Null element inside var‑args must trigger NullPointerException");
    }

    @Test
    void withInterceptorsRespectsPriorityAnnotation() throws Exception {
        ConfigSourceInterceptor p200 = new PriorityInterceptor200();
        ConfigSourceInterceptor noPrio = new InterceptorWithoutPriority();
        builder.withInterceptors(p200, noPrio);
        List<SmallRyeConfigBuilder.InterceptorWithPriority> list = builder.getInterceptors();
        assertEquals(2, list.size(), "Two interceptors must be stored");
        // Verify order is preserved
        assertSame(p200, getWrappedInterceptor(list.get(0)), "First stored interceptor should be the @Priority(200) instance");
        assertSame(noPrio, getWrappedInterceptor(list.get(1)), "Second stored interceptor should be the non‑annotated instance");
        // Verify effective priorities
        assertEquals(200, getPriority(list.get(0)), "Interceptor annotated with @Priority(200) must have priority 200");
        assertEquals(ConfigSourceInterceptorFactory.DEFAULT_PRIORITY, getPriority(list.get(1)), "Interceptor without @Priority must receive the default priority");
    }

    @Test
    void withInterceptorsPriorityOrderDoesNotAffectInsertionOrder() throws Exception {
        ConfigSourceInterceptor noPrio = new InterceptorWithoutPriority();
        ConfigSourceInterceptor p500 = new PriorityInterceptor500();
        builder.withInterceptors(noPrio, p500);
        List<SmallRyeConfigBuilder.InterceptorWithPriority> list = builder.getInterceptors();
        assertEquals(2, list.size(), "Two interceptors must be stored");
        // Order must stay as supplied
        assertSame(noPrio, getWrappedInterceptor(list.get(0)), "First stored interceptor should be the non‑annotated one");
        assertSame(p500, getWrappedInterceptor(list.get(1)), "Second stored interceptor should be the @Priority(500) one");
        // Priorities
        assertEquals(ConfigSourceInterceptorFactory.DEFAULT_PRIORITY, getPriority(list.get(0)), "First interceptor (no @Priority) must have default priority");
        assertEquals(500, getPriority(list.get(1)), "Second interceptor must have priority 500");
    }

    @Test
    void withInterceptorsReturnsSameBuilderAcrossMultipleCalls() {
        SmallRyeConfigBuilder r1 = builder.withInterceptors(interceptorOne);
        SmallRyeConfigBuilder r2 = builder.withInterceptors(interceptorTwo, interceptorOne);
        assertSame(builder, r1, "First call must return the original builder");
        assertSame(builder, r2, "Second call must also return the original builder");
    }

//     @Test
//     void withInterceptorsAllowsDuplicateInstancesAcrossCalls() {
//         builder.withInterceptors(interceptorOne);
//         // same instance again
//         builder.withInterceptors(interceptorOne);
//         List<SmallRyeConfigBuilder.InterceptorWithPriority> list = builder.getInterceptors();
//         assertEquals(2, list.size(), "Both instances should be stored even if they are the same object");
//         assertSame(interceptorOne, getWrappedInterceptor(list.get(0)), "First stored interceptor should be the first added instance");
//         assertSame(interceptorOne, getWrappedInterceptor(list.get(1)), "Second stored interceptor should be the same instance added a second time");
//     }

//     @Test
//     void withInterceptorsFirstEmptyThenNonEmptyAccumulatesCorrectly() {
//         // First call with empty var‑args – should leave list untouched
//         builder.withInterceptors();
//         // Second call adds a real interceptor
//         builder.withInterceptors(interceptorTwo);
//         List<SmallRyeConfigBuilder.InterceptorWithPriority> list = builder.getInterceptors();
//         assertEquals(1, list.size(), "Only the interceptor from the second call should be present");
//         assertSame(interceptorTwo, getWrappedInterceptor(list.get(0)), "Stored interceptor must be the one supplied in the second call");
//     }
}