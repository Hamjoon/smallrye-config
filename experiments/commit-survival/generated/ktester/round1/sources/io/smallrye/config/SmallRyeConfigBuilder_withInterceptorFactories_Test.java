package io.smallrye.config;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Stream;
import io.smallrye.config.SmallRyeConfigBuilder.InterceptorWithPriority;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_withInterceptorFactories_Test {

    private SmallRyeConfigBuilder builder;

    @BeforeEach
    void setupBeforeEach() {
        // a fresh builder for each test
        builder = new SmallRyeConfigBuilder();
    }

    /**
     * Provides several argument sets:
     * <ul>
     *   <li>single factory</li>
     *   <li>multiple factories (3)</li>
     *   <li>duplicate factories (2 identical references)</li>
     *   <li>many factories (10)</li>
     * </ul>
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> interceptorFactoryArrays() {
        ConfigSourceInterceptorFactory f1 = mock(ConfigSourceInterceptorFactory.class);
        ConfigSourceInterceptorFactory f2 = mock(ConfigSourceInterceptorFactory.class);
        ConfigSourceInterceptorFactory f3 = mock(ConfigSourceInterceptorFactory.class);
        ConfigSourceInterceptorFactory f4 = mock(ConfigSourceInterceptorFactory.class);
        ConfigSourceInterceptorFactory f5 = mock(ConfigSourceInterceptorFactory.class);
        ConfigSourceInterceptorFactory f6 = mock(ConfigSourceInterceptorFactory.class);
        ConfigSourceInterceptorFactory f7 = mock(ConfigSourceInterceptorFactory.class);
        ConfigSourceInterceptorFactory f8 = mock(ConfigSourceInterceptorFactory.class);
        ConfigSourceInterceptorFactory f9 = mock(ConfigSourceInterceptorFactory.class);
        ConfigSourceInterceptorFactory f10 = mock(ConfigSourceInterceptorFactory.class);
        // single
        ConfigSourceInterceptorFactory[] single = new ConfigSourceInterceptorFactory[] { f1 };
        // multiple (3)
        ConfigSourceInterceptorFactory[] three = new ConfigSourceInterceptorFactory[] { f1, f2, f3 };
        // duplicate (same instance twice)
        ConfigSourceInterceptorFactory[] duplicate = new ConfigSourceInterceptorFactory[] { f4, f4 };
        // many (10)
        ConfigSourceInterceptorFactory[] ten = new ConfigSourceInterceptorFactory[] { f1, f2, f3, f4, f5, f6, f7, f8, f9, f10 };
        return Stream.of(org.junit.jupiter.params.provider.Arguments.of(single, 1, List.of(f1)), org.junit.jupiter.params.provider.Arguments.of(three, 3, List.of(f1, f2, f3)), org.junit.jupiter.params.provider.Arguments.of(duplicate, 2, List.of(f4, f4)), org.junit.jupiter.params.provider.Arguments.of(ten, 10, List.of(f1, f2, f3, f4, f5, f6, f7, f8, f9, f10)));
    }

    @Test
    void withInterceptorFactoriesAddsInterceptorsAndReturnsBuilder() {
        // given
        ConfigSourceInterceptorFactory factory1 = mock(ConfigSourceInterceptorFactory.class);
        ConfigSourceInterceptorFactory factory2 = mock(ConfigSourceInterceptorFactory.class);
        List<InterceptorWithPriority> before = builder.getInterceptors();
        assertTrue(before.isEmpty(), "Interceptors list should start empty");
        // when
        SmallRyeConfigBuilder returned = builder.withInterceptorFactories(factory1, factory2);
        // then
        assertSame(builder, returned, "Method should return the same builder instance (fluent API)");
        List<InterceptorWithPriority> after = builder.getInterceptors();
        assertEquals(2, after.size(), "Two interceptors should have been added");
    }

    @Test
    void withInterceptorFactoriesCanBeCalledMultipleTimes() {
        // given
        ConfigSourceInterceptorFactory factoryA = mock(ConfigSourceInterceptorFactory.class);
        ConfigSourceInterceptorFactory factoryB = mock(ConfigSourceInterceptorFactory.class);
        ConfigSourceInterceptorFactory factoryC = mock(ConfigSourceInterceptorFactory.class);
        // when – first call
        builder.withInterceptorFactories(factoryA);
        // and – second call
        builder.withInterceptorFactories(factoryB, factoryC);
        // then
        List<InterceptorWithPriority> interceptors = builder.getInterceptors();
        assertEquals(3, interceptors.size(), "All three factories should be present after two calls");
    }

    @Test
    void withInterceptorFactoriesHandlesEmptyArrayGracefully() {
        // given – builder already has no interceptors
        assertTrue(builder.getInterceptors().isEmpty(), "Pre‑condition: no interceptors");
        // when – called with an empty var‑args array
        SmallRyeConfigBuilder returned = builder.withInterceptorFactories();
        // then
        assertSame(builder, returned, "Should still return the same builder");
        assertTrue(builder.getInterceptors().isEmpty(), "Interceptor list should remain empty");
    }

    /**
     * Extracts the underlying {@link ConfigSourceInterceptorFactory} from each
     * {@code InterceptorWithPriority} instance using reflection.
     *
     * @param interceptors list returned by {@code builder.getInterceptors()}
     * @return list of factories in the same order
     */
    @SuppressWarnings("unchecked")
    private List<ConfigSourceInterceptorFactory> factoriesFromInterceptors(List<?> interceptors) {
        List<ConfigSourceInterceptorFactory> result = new ArrayList<>();
        try {
            Field factoryField = interceptors.get(0).getClass().getDeclaredField("factory");
            factoryField.setAccessible(true);
            for (Object wrapper : interceptors) {
                result.add((ConfigSourceInterceptorFactory) factoryField.get(wrapper));
            }
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Unable to access InterceptorWithPriority.factory field via reflection", e);
        }
        return result;
    }

    @ParameterizedTest(name = "withInterceptorFactories adds {1} factories preserving order")
    @MethodSource("interceptorFactoryArrays")
    void withInterceptorFactoriesAddsFactoriesInOrder(ConfigSourceInterceptorFactory[] factories, int expectedSize, List<ConfigSourceInterceptorFactory> expectedOrder) {
        // when
        SmallRyeConfigBuilder returned = builder.withInterceptorFactories(factories);
        // then
        assertSame(builder, returned, "Method must return the same builder instance");
        List<InterceptorWithPriority> wrappers = builder.getInterceptors();
        assertEquals(expectedSize, wrappers.size(), "Interceptor list size should match the number of factories supplied");
        // verify order via reflection
        List<ConfigSourceInterceptorFactory> actualOrder = factoriesFromInterceptors(wrappers);
        assertEquals(expectedOrder, actualOrder, "Factories should be wrapped in the exact order they appear in the var‑args array");
    }

    @Test
    void withInterceptorFactoriesRejectsNullArray() {
        // when / then
        assertThrows(NullPointerException.class, () -> builder.withInterceptorFactories((ConfigSourceInterceptorFactory[]) null), "Passing a null var‑args array must result in NullPointerException");
    }

    @Test
    void withInterceptorFactoriesRejectsArrayContainingNullElement() {
        // given
        ConfigSourceInterceptorFactory good = mock(ConfigSourceInterceptorFactory.class);
        ConfigSourceInterceptorFactory[] arrayWithNull = new ConfigSourceInterceptorFactory[] { good, null, good };
        // when / then
        assertThrows(NullPointerException.class, () -> builder.withInterceptorFactories(arrayWithNull), "An array that contains a null element must cause NullPointerException");
    }

    @Test
    void withInterceptorFactoriesCumulativeCallsPreservePreviousInterceptors() {
        // given
        ConfigSourceInterceptorFactory factoryA = mock(ConfigSourceInterceptorFactory.class);
        ConfigSourceInterceptorFactory factoryB = mock(ConfigSourceInterceptorFactory.class);
        // first call – one factory
        builder.withInterceptorFactories(factoryA);
        List<InterceptorWithPriority> afterFirst = builder.getInterceptors();
        assertEquals(1, afterFirst.size(), "After first call there should be exactly one interceptor");
        assertEquals(factoryA, factoriesFromInterceptors(afterFirst).get(0), "First interceptor must wrap factoryA");
        // second call – another factory
        builder.withInterceptorFactories(factoryB);
        List<InterceptorWithPriority> afterSecond = builder.getInterceptors();
        assertEquals(2, afterSecond.size(), "After second call there should be two interceptors");
        List<ConfigSourceInterceptorFactory> order = factoriesFromInterceptors(afterSecond);
        assertEquals(factoryA, order.get(0), "First interceptor must still be factoryA");
        assertEquals(factoryB, order.get(1), "Second interceptor must be factoryB");
    }

    @Test
    void withInterceptorFactoriesEmptyInputDoesNotChangeState() {
        // pre‑condition
        assertTrue(builder.getInterceptors().isEmpty(), "Builder should start with no interceptors");
        // act
        SmallRyeConfigBuilder returned = builder.withInterceptorFactories();
        // assert
        assertSame(builder, returned, "Returned builder must be the same instance");
        assertTrue(builder.getInterceptors().isEmpty(), "Interceptor list must remain empty after empty call");
    }
}