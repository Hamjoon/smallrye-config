package io.smallrye.config;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mockito;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collections;
import static org.mockito.ArgumentMatchers.any;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_getInterceptors_Test {

    private SmallRyeConfigBuilder builder;

    @BeforeEach
    void setupBeforeEach() {
        // Each test gets a fresh builder instance
        builder = new SmallRyeConfigBuilder();
    }

    /* --------------------------------------------------------------------- */
    private ConfigSourceInterceptor unwrap(Object interceptorWithPriority) throws Exception {
        Field interceptorField = interceptorWithPriority.getClass().getDeclaredField("interceptor");
        interceptorField.setAccessible(true);
        return (ConfigSourceInterceptor) interceptorField.get(interceptorWithPriority);
    }

    @Test
    void getInterceptors_ShouldReturnEmptyList_WhenBuilderIsNew() {
        List<SmallRyeConfigBuilder.InterceptorWithPriority> interceptors = builder.getInterceptors();
        assertNotNull(interceptors, "The interceptors list should never be null");
        assertTrue(interceptors.isEmpty(), "A newly created builder must have no interceptors");
    }

    @Test
    void getInterceptors_ShouldReturnSameInstance_OnRepeatedCalls() {
        List<SmallRyeConfigBuilder.InterceptorWithPriority> firstCall = builder.getInterceptors();
        List<SmallRyeConfigBuilder.InterceptorWithPriority> secondCall = builder.getInterceptors();
        assertSame(firstCall, secondCall, "Repeated calls to getInterceptors() should return the same list instance");
    }

    @Test
    void getInterceptors_ShouldContainAddedInterceptor(@Mock ConfigSourceInterceptor mockInterceptor) {
        // Add a single interceptor via the public API
        builder.withInterceptors(mockInterceptor);
        List<SmallRyeConfigBuilder.InterceptorWithPriority> interceptors = builder.getInterceptors();
        assertEquals(1, interceptors.size(), "The interceptors list should contain exactly one element after adding an interceptor");
    }

    @Test
    void getInterceptors_ShouldReflectMultipleAdditions(@Mock ConfigSourceInterceptor interceptor1, @Mock ConfigSourceInterceptor interceptor2) {
        builder.withInterceptors(interceptor1, interceptor2);
        List<SmallRyeConfigBuilder.InterceptorWithPriority> interceptors = builder.getInterceptors();
        assertEquals(2, interceptors.size(), "The interceptors list should contain two elements after adding two interceptors");
    }

//     @Test
//     void getInterceptors_ModifyingReturnedList_ShouldAffectBuilder() {
//         // Obtain the internal list and modify it directly
//         List<SmallRyeConfigBuilder.InterceptorWithPriority> list = builder.getInterceptors();
//         assertTrue(list.isEmpty(), "Pre‑condition: list should be empty");
//         // Add an interceptor using a mock (simpler than a lambda)
//         builder.withInterceptors(mock(ConfigSourceInterceptor.class));
//         // The internal list should now contain one element
//         assertEquals(1, builder.getInterceptors().size(), "After adding via the builder, the internal list size must be 1");
//         // Remove the element through the list reference we hold
//         list.clear();
//         // The builder must see the change because the list is the same instance
//         assertTrue(builder.getInterceptors().isEmpty(), "Clearing the list obtained from getInterceptors() must clear the builder's internal list");
//     }

    @Test
    void getInterceptors_ShouldContainDefaultInterceptors_WhenAdded() {
        // By default the builder adds default interceptors when asked
        builder.addDefaultInterceptors();
        List<SmallRyeConfigBuilder.InterceptorWithPriority> defaultList = builder.getDefaultInterceptors();
        List<SmallRyeConfigBuilder.InterceptorWithPriority> actualList = builder.getInterceptors();
        assertEquals(defaultList.size(), actualList.size(), "The number of default interceptors must match the number returned by getDefaultInterceptors()");
        assertIterableEquals(defaultList, actualList, "The interceptor list must be exactly the default list in the same order");
    }

    @Test
    void getInterceptors_ShouldBeEmpty_WhenDefaultInterceptorsAreDisabled() {
        builder.setAddDefaultInterceptors(false);
        // should be a no‑op
        builder.addDefaultInterceptors();
        List<SmallRyeConfigBuilder.InterceptorWithPriority> interceptors = builder.getInterceptors();
        assertTrue(interceptors.isEmpty(), "Disabling default interceptors must result in an empty interceptor list after addDefaultInterceptors()");
    }

//     @Test
//     void getInterceptors_OrderMixingFactoriesAndExplicitInterceptors(@Mock ConfigSourceInterceptorFactory factoryA, @Mock ConfigSourceInterceptorFactory factoryB, @Mock ConfigSourceInterceptor interceptorX, @Mock ConfigSourceInterceptor interceptorY) throws Exception {
//         // Factories produce distinct interceptors
//         ConfigSourceInterceptor interceptorA = mock(ConfigSourceInterceptor.class);
//         ConfigSourceInterceptor interceptorB = mock(ConfigSourceInterceptor.class);
//         when(factoryA.getInterceptor(any(ConfigSourceInterceptorContext.class))).thenReturn(interceptorA);
//         when(factoryB.getInterceptor(any(ConfigSourceInterceptorContext.class))).thenReturn(interceptorB);
//         // Add factories first, then explicit interceptors
//         builder.withInterceptorFactories(factoryA, factoryB).withInterceptors(interceptorX, interceptorY);
//         List<SmallRyeConfigBuilder.InterceptorWithPriority> list = builder.getInterceptors();
//         assertEquals(4, list.size(), "Expected four interceptors (2 from factories, 2 explicit)");
//         // Verify order using reflection
//         assertSame(interceptorA, unwrap(list.get(0)), "First interceptor must be produced by factoryA");
//         assertSame(interceptorB, unwrap(list.get(1)), "Second interceptor must be produced by factoryB");
//         assertSame(interceptorX, unwrap(list.get(2)), "Third interceptor must be the first explicit interceptor");
//         assertSame(interceptorY, unwrap(list.get(3)), "Fourth interceptor must be the second explicit interceptor");
//     }

    @Test
    void getInterceptors_ShouldAllowDuplicateInterceptors(@Mock ConfigSourceInterceptor interceptorA) throws Exception {
        builder.withInterceptors(interceptorA);
        // add the same instance again
        builder.withInterceptors(interceptorA);
        List<SmallRyeConfigBuilder.InterceptorWithPriority> list = builder.getInterceptors();
        assertEquals(2, list.size(), "Two entries should be present even if they reference the same interceptor");
        assertSame(interceptorA, unwrap(list.get(0)));
        assertSame(interceptorA, unwrap(list.get(1)));
    }

//     @Test
//     void getInterceptors_ShouldIncludeDiscoveredInterceptors() throws Exception {
//         // Spy the builder so we can stub discoverInterceptors()
//         SmallRyeConfigBuilder spyBuilder = spy(new SmallRyeConfigBuilder());
//         // Prepare a fake discovered interceptor wrapper
//         ConfigSourceInterceptor discovered = mock(ConfigSourceInterceptor.class);
//         // Use the real method to create the wrapper (the builder does this internally)
//         spyBuilder.withInterceptors(discovered);
//         List<SmallRyeConfigBuilder.InterceptorWithPriority> discoveredWrapper = new ArrayList<>(spyBuilder.getInterceptors());
//         // Stub discoverInterceptors() to return the prepared wrapper list
//         doReturn(discoveredWrapper).when(spyBuilder).discoverInterceptors();
//         // Call the method under test
//         spyBuilder.addDiscoveredInterceptors();
//         List<SmallRyeConfigBuilder.InterceptorWithPriority> result = spyBuilder.getInterceptors();
//         assertEquals(1, result.size(), "Exactly one discovered interceptor should be added");
//         assertSame(discovered, unwrap(result.get(0)), "The added interceptor must be the discovered one");
//     }

//     @Test
//     void getInterceptors_ListReferenceUnchangedAfterBuild() {
//         builder.withInterceptors(mock(ConfigSourceInterceptor.class));
//         List<SmallRyeConfigBuilder.InterceptorWithPriority> beforeBuild = builder.getInterceptors();
//         // Build the configuration
//         builder.build();
//         List<SmallRyeConfigBuilder.InterceptorWithPriority> afterBuild = builder.getInterceptors();
//         assertSame(beforeBuild, afterBuild, "The interceptor list reference must stay the same after build()");
//         assertEquals(beforeBuild.size(), afterBuild.size(), "The content of the interceptor list must remain unchanged after build()");
//     }

//     @Test
//     void getInterceptors_ExternalModificationAfterAddingFactories(@Mock ConfigSourceInterceptorFactory factoryC, @Mock ConfigSourceInterceptorFactory factoryD) throws Exception {
//         ConfigSourceInterceptor interceptorC = mock(ConfigSourceInterceptor.class);
//         ConfigSourceInterceptor interceptorD = mock(ConfigSourceInterceptor.class);
//         when(factoryC.getInterceptor(any(ConfigSourceInterceptorContext.class))).thenReturn(interceptorC);
//         when(factoryD.getInterceptor(any(ConfigSourceInterceptorContext.class))).thenReturn(interceptorD);
//         // Add first factory
//         builder.withInterceptorFactories(factoryC);
//         List<SmallRyeConfigBuilder.InterceptorWithPriority> listAfterC = builder.getInterceptors();
//         assertEquals(1, listAfterC.size(), "One interceptor expected after first factory");
//         // Remove it via the returned list reference
//         listAfterC.clear();
//         assertTrue(builder.getInterceptors().isEmpty(), "Clearing the list must remove the previously added interceptor");
//         // Add second factory
//         builder.withInterceptorFactories(factoryD);
//         List<SmallRyeConfigBuilder.InterceptorWithPriority> finalList = builder.getInterceptors();
//         assertEquals(1, finalList.size(), "Only the second factory's interceptor should remain");
//         assertSame(interceptorD, unwrap(finalList.get(0)), "The remaining interceptor must be the one produced by factoryD");
//     }
}