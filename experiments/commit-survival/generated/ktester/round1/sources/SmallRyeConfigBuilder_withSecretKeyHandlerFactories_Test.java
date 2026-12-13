package io.smallrye.config;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_withSecretKeyHandlerFactories_Test {

    private SmallRyeConfigBuilder builder;

    /**
     * Reflection handle to the private {@code secretKeysHandlers} field.
     */
    private static Field secretHandlersField;

    @BeforeAll
    static void initReflection() throws NoSuchFieldException {
        secretHandlersField = SmallRyeConfigBuilder.class.getDeclaredField("secretKeysHandlers");
        secretHandlersField.setAccessible(true);
    }

    @BeforeEach
    void setupBeforeEach() {
        // Each test gets a fresh builder instance.
        builder = new SmallRyeConfigBuilder();
        builder = new SmallRyeConfigBuilder();
    }

    /**
     * Returns the wrapped {@link SecretKeysHandlerFactory} at the given index,
     *  or {@code null} if the wrapper holds a {@code null} factory.
     */
    private SecretKeysHandlerFactory getFactoryAt(int index) {
        Object wrapper = getSecretHandlersList().get(index);
        try {
            // The inner class has a single field of type SecretKeysHandlerFactory (or null)
            for (Field f : wrapper.getClass().getDeclaredFields()) {
                if (SecretKeysHandlerFactory.class.isAssignableFrom(f.getType())) {
                    f.setAccessible(true);
                    return (SecretKeysHandlerFactory) f.get(wrapper);
                }
            }
            fail("Could not find SecretKeysHandlerFactory field inside SecretKeysHandlerWithName");
            return null;
        } catch (IllegalAccessException e) {
            fail("Unable to read factory from wrapper", e);
            return null;
        }
    }

    @Test
    void withSecretKeyHandlerFactories_isFluent_andReturnsSameBuilder(@Mock SecretKeysHandlerFactory factory) {
        // Act
        SmallRyeConfigBuilder returned = builder.withSecretKeyHandlerFactories(factory);
        // Assert – the method must return the same builder instance (fluent API)
        assertSame(builder, returned, "withSecretKeyHandlerFactories should return the same builder instance");
    }

    @Test
    void withSecretKeyHandlerFactories_acceptsMultipleFactories(@Mock SecretKeysHandlerFactory factory1, @Mock SecretKeysHandlerFactory factory2) {
        // Act & Assert – the call must not throw any exception when multiple factories are supplied
        assertDoesNotThrow(() -> builder.withSecretKeyHandlerFactories(factory1, factory2), "withSecretKeyHandlerFactories should accept multiple factories without throwing");
    }

    @Test
    void withSecretKeyHandlerFactories_acceptsEmptyArray() {
        // Act & Assert – calling with an empty var‑args array must be a no‑op and not fail
        assertDoesNotThrow(() -> builder.withSecretKeyHandlerFactories(), "withSecretKeyHandlerFactories should handle an empty array gracefully");
    }

    /**
     * Returns the internal list of {@code SecretKeysHandlerWithName}.
     */
    @SuppressWarnings("unchecked")
    private List<Object> getSecretHandlersList() {
        try {
            return (List<Object>) secretHandlersField.get(builder);
        } catch (IllegalAccessException e) {
            fail("Unable to access secretKeysHandlers field", e);
            return new ArrayList<>();
        }
    }

    @Test
    void emptyVarArgs_shouldLeaveListEmpty_andReturnSameBuilder() {
        SmallRyeConfigBuilder returned = builder.withSecretKeyHandlerFactories();
        assertSame(builder, returned, "Method must be fluent");
        assertEquals(0, getSecretHandlersList().size(), "Calling with no arguments should not add any handlers");
    }

    @Test
    void singleFactory_isWrappedAndCountIsOne(@Mock SecretKeysHandlerFactory factoryA) {
        SmallRyeConfigBuilder returned = builder.withSecretKeyHandlerFactories(factoryA);
        assertSame(builder, returned);
        assertEquals(1, getSecretHandlersList().size(), "Exactly one handler expected");
        assertSame(factoryA, getFactoryAt(0), "The stored factory must be the one supplied");
    }

    @Test
    void multipleFactories_areAllWrappedInOrder(@Mock SecretKeysHandlerFactory factoryA, @Mock SecretKeysHandlerFactory factoryB, @Mock SecretKeysHandlerFactory factoryC) {
        builder.withSecretKeyHandlerFactories(factoryA, factoryB, factoryC);
        List<Object> list = getSecretHandlersList();
        assertEquals(3, list.size(), "Three handlers should be stored");
        assertSame(factoryA, getFactoryAt(0));
        assertSame(factoryB, getFactoryAt(1));
        assertSame(factoryC, getFactoryAt(2));
    }

    @Test
    void nullArray_shouldThrowNullPointerException() {
        assertThrows(NullPointerException.class, () -> builder.withSecretKeyHandlerFactories((SecretKeysHandlerFactory[]) null), "Passing a null array must result in NPE");
    }

    @Test
    void arrayContainingNullElement_isAccepted(@Mock SecretKeysHandlerFactory factoryA) {
        builder.withSecretKeyHandlerFactories(factoryA, null);
        assertEquals(2, getSecretHandlersList().size(), "Two handlers expected");
        assertSame(factoryA, getFactoryAt(0), "First factory must be the supplied mock");
        assertNull(getFactoryAt(1), "Second factory should be null");
    }

    @Test
    void explicitEmptyArray_isNoOp() {
        builder.withSecretKeyHandlerFactories(new SecretKeysHandlerFactory[0]);
        assertEquals(0, getSecretHandlersList().size(), "Explicit empty array must not add any handlers");
    }

    @Test
    void duplicateFactories_areBothStored(@Mock SecretKeysHandlerFactory factoryA) {
        builder.withSecretKeyHandlerFactories(factoryA, factoryA);
        assertEquals(2, getSecretHandlersList().size(), "Both occurrences should be stored");
        assertSame(factoryA, getFactoryAt(0));
        assertSame(factoryA, getFactoryAt(1));
    }

    @Test
    void mixedNullAndNonNullElements_areHandledCorrectly(@Mock SecretKeysHandlerFactory factoryA, @Mock SecretKeysHandlerFactory factoryB) {
        builder.withSecretKeyHandlerFactories(factoryA, null, factoryB);
        assertEquals(3, getSecretHandlersList().size(), "Three handlers expected");
        assertSame(factoryA, getFactoryAt(0));
        assertNull(getFactoryAt(1));
        assertSame(factoryB, getFactoryAt(2));
    }

    @Test
    void largeNumberOfFactories_isHandled() {
        // Create 20 distinct mock factories named f0 … f19
        SecretKeysHandlerFactory[] factories = IntStream.range(0, 20).mapToObj(i -> mock(SecretKeysHandlerFactory.class, "f" + i)).toArray(SecretKeysHandlerFactory[]::new);
        builder.withSecretKeyHandlerFactories(factories);
        assertEquals(20, getSecretHandlersList().size(), "All 20 factories should be stored");
        for (int i = 0; i < 20; i++) {
            assertSame(factories[i], getFactoryAt(i), "Factory at index " + i + " must match");
        }
    }

    @Test
    void cumulativeCalls_appendHandlers(@Mock SecretKeysHandlerFactory factoryA, @Mock SecretKeysHandlerFactory factoryB, @Mock SecretKeysHandlerFactory factoryC) {
        builder.withSecretKeyHandlerFactories(factoryA);
        builder.withSecretKeyHandlerFactories(factoryB, factoryC);
        assertEquals(3, getSecretHandlersList().size(), "Handlers must accumulate across calls");
        assertSame(factoryA, getFactoryAt(0));
        assertSame(factoryB, getFactoryAt(1));
        assertSame(factoryC, getFactoryAt(2));
    }

    @Test
    void varArgsSingleNull_isWrappedAsNullFactory() {
        builder.withSecretKeyHandlerFactories((SecretKeysHandlerFactory) null);
        assertEquals(1, getSecretHandlersList().size(), "One handler should be added");
        assertNull(getFactoryAt(0), "The stored factory must be null");
    }
}
