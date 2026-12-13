package io.smallrye.config;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;
import java.util.List;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.stream.IntStream;
import io.smallrye.config.SmallRyeConfigBuilder.InterceptorWithPriority;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_withInterceptorFactories_Test {

    private SmallRyeConfigBuilder builder;

    @Mock
    ConfigSourceInterceptorFactory mockFactory1;

    @Mock
    ConfigSourceInterceptorFactory mockFactory2;

    @BeforeEach
    void setupBeforeEach() {
        // Each test gets a fresh builder instance.
        builder = new SmallRyeConfigBuilder();
    }

    /* --------------------------------------------------------------
     * Helper to extract the encapsulated factory from InterceptorWithPriority
     * -------------------------------------------------------------- */
    private ConfigSourceInterceptorFactory getFactoryFromInterceptor(SmallRyeConfigBuilder.InterceptorWithPriority interceptor) throws Exception {
        Field factoryField = SmallRyeConfigBuilder.InterceptorWithPriority.class.getDeclaredField("factory");
        factoryField.setAccessible(true);
        return (ConfigSourceInterceptorFactory) factoryField.get(interceptor);
    }

    @Test
    void withInterceptorFactoriesAddsFactories() {
        // given – builder is fresh, no interceptors yet
        List<InterceptorWithPriority> before = builder.getInterceptors();
        assertTrue(before.isEmpty(), "Builder should start with no interceptors");
        // when – add two factories
        SmallRyeConfigBuilder returned = builder.withInterceptorFactories(mockFactory1, mockFactory2);
        // then – the same builder instance is returned (method chaining)
        assertSame(builder, returned, "Method should return the same builder instance");
        // and – the interceptors list now contains exactly two entries
        List<InterceptorWithPriority> after = builder.getInterceptors();
        assertEquals(2, after.size(), "Two interceptors should have been added");
        // The order of insertion follows the order of the var‑args array.
        // We cannot directly inspect the stored factory (it is encapsulated), but
        // we can verify that the builder interacted with the factories when they are later used.
        // For this unit test, confirming the count and chaining behaviour is sufficient.
    }

    @Test
    void withInterceptorFactoriesReturnsSameBuilder() {
        // given
        SmallRyeConfigBuilder original = builder;
        // when
        SmallRyeConfigBuilder result = builder.withInterceptorFactories(mockFactory1);
        // then
        assertSame(original, result, "withInterceptorFactories should return the same builder for chaining");
    }

    @Test
    void withInterceptorFactoriesEmptyArrayDoesNotChangeInterceptors() {
        // given – builder already has no interceptors
        assertTrue(builder.getInterceptors().isEmpty(), "Pre‑condition: no interceptors");
        // when – call with an empty var‑args array
        SmallRyeConfigBuilder result = builder.withInterceptorFactories();
        // then – builder instance is unchanged and interceptors list is still empty
        assertSame(builder, result, "Returned builder should be the same instance");
        assertTrue(builder.getInterceptors().isEmpty(), "Empty array should not add any interceptors");
    }

    /* --------------------------------------------------------------
     * Normal behaviour – single, multiple, duplicate factories
     * -------------------------------------------------------------- */
    @Test
    void withInterceptorFactoriesSingleFactoryIsWrapped() throws Exception {
        ConfigSourceInterceptorFactory factoryA = mock(ConfigSourceInterceptorFactory.class);
        builder.withInterceptorFactories(factoryA);
        List<SmallRyeConfigBuilder.InterceptorWithPriority> list = builder.getInterceptors();
        assertEquals(1, list.size(), "One interceptor should be added");
        assertSame(factoryA, getFactoryFromInterceptor(list.get(0)), "The stored factory should be the one supplied");
    }

    @Test
    void withInterceptorFactoriesMultipleFactoriesPreserveOrder() throws Exception {
        ConfigSourceInterceptorFactory factoryA = mock(ConfigSourceInterceptorFactory.class);
        ConfigSourceInterceptorFactory factoryB = mock(ConfigSourceInterceptorFactory.class);
        ConfigSourceInterceptorFactory factoryC = mock(ConfigSourceInterceptorFactory.class);
        builder.withInterceptorFactories(factoryA, factoryB, factoryC);
        List<SmallRyeConfigBuilder.InterceptorWithPriority> list = builder.getInterceptors();
        assertEquals(3, list.size(), "Three interceptors should be added");
        assertSame(factoryA, getFactoryFromInterceptor(list.get(0)));
        assertSame(factoryB, getFactoryFromInterceptor(list.get(1)));
        assertSame(factoryC, getFactoryFromInterceptor(list.get(2)));
    }

    @Test
    void withInterceptorFactoriesAllowsDuplicateFactories() throws Exception {
        ConfigSourceInterceptorFactory factoryA = mock(ConfigSourceInterceptorFactory.class);
        builder.withInterceptorFactories(factoryA, factoryA);
        List<SmallRyeConfigBuilder.InterceptorWithPriority> list = builder.getInterceptors();
        assertEquals(2, list.size(), "Two interceptors should be added even if factories are identical");
        assertSame(factoryA, getFactoryFromInterceptor(list.get(0)));
        assertSame(factoryA, getFactoryFromInterceptor(list.get(1)));
    }

    /* --------------------------------------------------------------
     * Edge cases – null var‑args and null elements
     * -------------------------------------------------------------- */
    @Test
    void withInterceptorFactoriesNullArrayThrowsNPE() {
        assertThrows(NullPointerException.class, () -> builder.withInterceptorFactories((ConfigSourceInterceptorFactory[]) null), "Passing a null array should throw NullPointerException");
    }

    @Test
    void withInterceptorFactoriesArrayContainingNullThrowsNPE() {
        ConfigSourceInterceptorFactory factoryA = mock(ConfigSourceInterceptorFactory.class);
        ConfigSourceInterceptorFactory[] array = new ConfigSourceInterceptorFactory[] { factoryA, null };
        assertThrows(NullPointerException.class, () -> builder.withInterceptorFactories(array), "Array containing a null element should cause NullPointerException");
    }

    /* --------------------------------------------------------------
     * Accumulation across multiple calls
     * -------------------------------------------------------------- */
    @Test
    void withInterceptorFactoriesAccumulatesAcrossCalls() throws Exception {
        ConfigSourceInterceptorFactory factoryA = mock(ConfigSourceInterceptorFactory.class);
        ConfigSourceInterceptorFactory factoryB = mock(ConfigSourceInterceptorFactory.class);
        ConfigSourceInterceptorFactory factoryC = mock(ConfigSourceInterceptorFactory.class);
        builder.withInterceptorFactories(factoryA);
        builder.withInterceptorFactories(factoryB, factoryC);
        List<SmallRyeConfigBuilder.InterceptorWithPriority> list = builder.getInterceptors();
        assertEquals(3, list.size(), "All factories from both calls should be present");
        assertSame(factoryA, getFactoryFromInterceptor(list.get(0)));
        assertSame(factoryB, getFactoryFromInterceptor(list.get(1)));
        assertSame(factoryC, getFactoryFromInterceptor(list.get(2)));
    }

    /* --------------------------------------------------------------
     * Fluent chaining with other builder methods
     * -------------------------------------------------------------- */
    @Test
    void withInterceptorFactoriesAllowsFluentChaining() {
        ConfigSourceInterceptorFactory factoryA = mock(ConfigSourceInterceptorFactory.class);
        SmallRyeConfigBuilder returned = builder.withInterceptorFactories(factoryA).withDefaultValue("my.key", "myValue");
        assertSame(builder, returned, "Method should return the same builder for chaining");
        assertEquals("myValue", builder.getDefaultValues().get("my.key"), "Subsequent builder calls must operate on the same instance");
    }

    /* --------------------------------------------------------------
     * Large number of factories
     * -------------------------------------------------------------- */
    @Test
    void withInterceptorFactoriesHandlesLargeNumberOfFactories() throws Exception {
        final int COUNT = 100;
        ConfigSourceInterceptorFactory[] factories = new ConfigSourceInterceptorFactory[COUNT];
        for (int i = 0; i < COUNT; i++) {
            factories[i] = mock(ConfigSourceInterceptorFactory.class);
        }
        builder.withInterceptorFactories(factories);
        List<SmallRyeConfigBuilder.InterceptorWithPriority> list = builder.getInterceptors();
        assertEquals(COUNT, list.size(), "All 100 factories should be added");
        for (int i = 0; i < COUNT; i++) {
            assertSame(factories[i], getFactoryFromInterceptor(list.get(i)), "Factory at index " + i + " should be stored correctly");
        }
    }

    /* --------------------------------------------------------------
     * Original array mutability – builder must not keep a reference
     * -------------------------------------------------------------- */
    @Test
    void withInterceptorFactoriesDoesNotKeepReferenceToOriginalArray() throws Exception {
        ConfigSourceInterceptorFactory factoryX = mock(ConfigSourceInterceptorFactory.class);
        ConfigSourceInterceptorFactory factoryY = mock(ConfigSourceInterceptorFactory.class);
        ConfigSourceInterceptorFactory[] factoryArray = new ConfigSourceInterceptorFactory[] { factoryX, factoryY };
        builder.withInterceptorFactories(factoryArray);
        // Mutate the original array after the call
        factoryArray[0] = null;
        factoryArray[1] = null;
        List<SmallRyeConfigBuilder.InterceptorWithPriority> list = builder.getInterceptors();
        assertEquals(2, list.size(), "Two interceptors should still be present after mutating the source array");
        assertSame(factoryX, getFactoryFromInterceptor(list.get(0)));
        assertSame(factoryY, getFactoryFromInterceptor(list.get(1)));
    }
}