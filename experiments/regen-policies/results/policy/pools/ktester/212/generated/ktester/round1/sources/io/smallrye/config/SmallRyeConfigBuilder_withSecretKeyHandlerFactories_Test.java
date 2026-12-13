package io.smallrye.config;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_withSecretKeyHandlerFactories_Test {

    private SmallRyeConfigBuilder builder;

    @BeforeEach
    void setupBeforeEach() {
        // Each test gets a fresh builder instance.
        builder = new SmallRyeConfigBuilder();
    }

    /**
     * Helper that extracts the underlying {@link SecretKeysHandlerFactory} from a
     * {@code SecretKeysHandlerWithName} instance via reflection.
     * Returns {@code null} if the wrapper does not contain such a field (or if the field value is null).
     */
    private SecretKeysHandlerFactory extractFactory(Object wrapper) {
        try {
            Field f = wrapper.getClass().getDeclaredField("factory");
            f.setAccessible(true);
            return (SecretKeysHandlerFactory) f.get(wrapper);
        } catch (Exception e) {
            // If the internal structure changes, we simply return null – the tests that need the factory
            // will treat a null as “unknown” but still verify size and order.
            return null;
        }
    }

    @Test
    void withSingleSecretKeyHandlerFactory_returnsSameBuilder() {
        // GIVEN
        SecretKeysHandlerFactory factory = mock(SecretKeysHandlerFactory.class);
        // WHEN
        SmallRyeConfigBuilder result = builder.withSecretKeyHandlerFactories(factory);
        // THEN
        assertSame(builder, result, "Method should return the same builder instance for fluent usage");
    }

    @Test
    void withMultipleSecretKeyHandlerFactories_returnsSameBuilder() {
        // GIVEN
        SecretKeysHandlerFactory factory1 = mock(SecretKeysHandlerFactory.class);
        SecretKeysHandlerFactory factory2 = mock(SecretKeysHandlerFactory.class);
        SecretKeysHandlerFactory factory3 = mock(SecretKeysHandlerFactory.class);
        // WHEN
        SmallRyeConfigBuilder result = builder.withSecretKeyHandlerFactories(factory1, factory2, factory3);
        // THEN
        assertSame(builder, result, "Method should return the same builder instance even with several factories");
    }

    @Test
    void withNullArray_throwsNullPointerException() {
        // GIVEN
        SecretKeysHandlerFactory[] nullArray = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> builder.withSecretKeyHandlerFactories(nullArray), "Passing a null array should result in NullPointerException because the method iterates over it");
    }

    @Test
    void withEmptyArray_returnsSameBuilderAndDoesNotFail() {
        // GIVEN
        SecretKeysHandlerFactory[] empty = new SecretKeysHandlerFactory[0];
        // WHEN
        SmallRyeConfigBuilder result = builder.withSecretKeyHandlerFactories(empty);
        // THEN
        assertSame(builder, result, "Even an empty var‑args array must return the same builder instance");
    }

    /**
     * Helper that uses reflection to obtain the private {@code secretKeysHandlers} list.
     */
    @SuppressWarnings("unchecked")
    private List<Object> getSecretHandlersList() {
        try {
            Field f = SmallRyeConfigBuilder.class.getDeclaredField("secretKeysHandlers");
            f.setAccessible(true);
            return (List<Object>) f.get(builder);
        } catch (Exception e) {
            throw new AssertionError("Unable to access secretKeysHandlers via reflection", e);
        }
    }

    @Test
    void withSingleSecretKeyHandlerFactory_returnsSameBuilder_andAddsOneHandler() {
        // GIVEN
        SecretKeysHandlerFactory mockFactory = mock(SecretKeysHandlerFactory.class);
        List<Object> before = getSecretHandlersList();
        int beforeSize = before.size();
        // WHEN
        SmallRyeConfigBuilder result = builder.withSecretKeyHandlerFactories(mockFactory);
        // THEN
        assertSame(builder, result, "Method should return the same builder instance for fluent usage");
        List<Object> after = getSecretHandlersList();
        assertEquals(beforeSize + 1, after.size(), "List size should increase by one");
        assertSame(mockFactory, extractFactory(after.get(after.size() - 1)), "The last added wrapper should contain the supplied factory");
    }

    @Test
    void withMultipleSecretKeyHandlerFactories_returnsSameBuilder_andAddsAllHandlers() {
        // GIVEN
        SecretKeysHandlerFactory f1 = mock(SecretKeysHandlerFactory.class);
        SecretKeysHandlerFactory f2 = mock(SecretKeysHandlerFactory.class);
        SecretKeysHandlerFactory f3 = mock(SecretKeysHandlerFactory.class);
        List<Object> before = getSecretHandlersList();
        int beforeSize = before.size();
        // WHEN
        SmallRyeConfigBuilder result = builder.withSecretKeyHandlerFactories(f1, f2, f3);
        // THEN
        assertSame(builder, result);
        List<Object> after = getSecretHandlersList();
        assertEquals(beforeSize + 3, after.size(), "List size should increase by three");
        assertSame(f1, extractFactory(after.get(beforeSize)));
        assertSame(f2, extractFactory(after.get(beforeSize + 1)));
        assertSame(f3, extractFactory(after.get(beforeSize + 2)));
    }

    @Test
    void withEmptyArray_returnsSameBuilderAndDoesNotModifyList() {
        // GIVEN
        List<Object> before = getSecretHandlersList();
        int beforeSize = before.size();
        // WHEN
        SmallRyeConfigBuilder result = builder.withSecretKeyHandlerFactories(new SecretKeysHandlerFactory[0]);
        // THEN
        assertSame(builder, result);
        List<Object> after = getSecretHandlersList();
        assertEquals(beforeSize, after.size(), "Empty var‑args must not change the internal list");
    }

    @Test
    void withArrayContainingNullElement_wrapsNullFactory() {
        // GIVEN
        SecretKeysHandlerFactory f1 = mock(SecretKeysHandlerFactory.class);
        SecretKeysHandlerFactory f2 = mock(SecretKeysHandlerFactory.class);
        List<Object> before = getSecretHandlersList();
        int beforeSize = before.size();
        // WHEN
        builder.withSecretKeyHandlerFactories(f1, null, f2);
        // THEN
        List<Object> after = getSecretHandlersList();
        assertEquals(beforeSize + 3, after.size(), "Three wrappers should be added even if one factory is null");
        assertSame(f1, extractFactory(after.get(beforeSize)));
        assertNull(extractFactory(after.get(beforeSize + 1)), "Wrapper for null factory should contain null");
        assertSame(f2, extractFactory(after.get(beforeSize + 2)));
    }

    @Test
    void cumulativeAdditionAcrossCalls_preservesOrderAndSize() {
        // FIRST CALL
        SecretKeysHandlerFactory f1 = mock(SecretKeysHandlerFactory.class);
        builder.withSecretKeyHandlerFactories(f1);
        List<Object> afterFirst = getSecretHandlersList();
        assertEquals(1, afterFirst.size());
        assertSame(f1, extractFactory(afterFirst.get(0)));
        // SECOND CALL
        SecretKeysHandlerFactory f2 = mock(SecretKeysHandlerFactory.class);
        SecretKeysHandlerFactory f3 = mock(SecretKeysHandlerFactory.class);
        builder.withSecretKeyHandlerFactories(f2, f3);
        List<Object> afterSecond = getSecretHandlersList();
        assertEquals(3, afterSecond.size());
        assertSame(f1, extractFactory(afterSecond.get(0)));
        assertSame(f2, extractFactory(afterSecond.get(1)));
        assertSame(f3, extractFactory(afterSecond.get(2)));
    }

    @Test
    void duplicateFactories_areBothAdded() {
        // GIVEN
        SecretKeysHandlerFactory dup = mock(SecretKeysHandlerFactory.class);
        // WHEN
        builder.withSecretKeyHandlerFactories(dup, dup);
        // THEN
        List<Object> after = getSecretHandlersList();
        assertEquals(2, after.size(), "Both duplicate factories should be added");
        assertSame(dup, extractFactory(after.get(0)));
        assertSame(dup, extractFactory(after.get(1)));
    }

    @Test
    void singleNullElementArray_addsWrapperForNull() {
        // GIVEN
        List<Object> before = getSecretHandlersList();
        int beforeSize = before.size();
        // WHEN
        builder.withSecretKeyHandlerFactories((SecretKeysHandlerFactory) null);
        // THEN
        List<Object> after = getSecretHandlersList();
        assertEquals(beforeSize + 1, after.size());
        assertNull(extractFactory(after.get(after.size() - 1)), "Wrapper should contain null factory");
    }

    @Test
    void largeNumberOfFactories_preservesAllAndOrder() {
        // GIVEN 10 distinct mock factories
        SecretKeysHandlerFactory[] factories = new SecretKeysHandlerFactory[10];
        for (int i = 0; i < 10; i++) {
            factories[i] = mock(SecretKeysHandlerFactory.class, "factory" + i);
        }
        // WHEN
        builder.withSecretKeyHandlerFactories(factories);
        // THEN
        List<Object> after = getSecretHandlersList();
        assertEquals(10, after.size(), "All ten factories should be added");
        for (int i = 0; i < 10; i++) {
            assertSame(factories[i], extractFactory(after.get(i)), "Factory at position " + i + " should be preserved");
        }
    }

    @Test
    void methodChaining_multipleCallsReturnSameBuilder() {
        // GIVEN
        SecretKeysHandlerFactory f1 = mock(SecretKeysHandlerFactory.class);
        SecretKeysHandlerFactory f2 = mock(SecretKeysHandlerFactory.class);
        // WHEN
        SmallRyeConfigBuilder result1 = builder.withSecretKeyHandlerFactories(f1);
        SmallRyeConfigBuilder result2 = builder.withSecretKeyHandlerFactories(f2);
        // THEN
        assertSame(builder, result1, "First call should return the same builder");
        assertSame(builder, result2, "Second call should also return the same builder");
        List<Object> after = getSecretHandlersList();
        assertEquals(2, after.size());
        assertSame(f1, extractFactory(after.get(0)));
        assertSame(f2, extractFactory(after.get(1)));
    }

    @Test
    void orderPreservationAcrossMultipleInvocations() {
        // FIRST INVOCATION
        SecretKeysHandlerFactory f1 = mock(SecretKeysHandlerFactory.class);
        SecretKeysHandlerFactory f2 = mock(SecretKeysHandlerFactory.class);
        builder.withSecretKeyHandlerFactories(f1, f2);
        // SECOND INVOCATION
        SecretKeysHandlerFactory f3 = mock(SecretKeysHandlerFactory.class);
        builder.withSecretKeyHandlerFactories(f3);
        // VERIFY
        List<Object> after = getSecretHandlersList();
        assertEquals(3, after.size());
        assertSame(f1, extractFactory(after.get(0)));
        assertSame(f2, extractFactory(after.get(1)));
        assertSame(f3, extractFactory(after.get(2)));
    }
}
