package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Stream;
// <-- added import for Mockito.mock
import org.mockito.Mockito;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_withSecretKeyHandlerFactories_Test {

    /**
     * Returns the {@code SecretKeysHandlerFactory} wrapped inside a {@code SecretKeysHandlerWithName}
     *  instance via reflection. The inner class name is known, but its field name is not, so we
     *  search for the first field of type {@code SecretKeysHandlerFactory}.
     */
    private static SecretKeysHandlerFactory getFactoryFromWrapper(Object wrapper) {
        try {
            Class<?> inner = Arrays.stream(SmallRyeConfigBuilder.class.getDeclaredClasses()).filter(c -> c.getSimpleName().equals("SecretKeysHandlerWithName")).findFirst().orElseThrow(() -> new IllegalStateException("Inner class SecretKeysHandlerWithName not found"));
            for (Field f : inner.getDeclaredFields()) {
                if (SecretKeysHandlerFactory.class.isAssignableFrom(f.getType())) {
                    f.setAccessible(true);
                    return (SecretKeysHandlerFactory) f.get(wrapper);
                }
            }
            throw new IllegalStateException("Factory field not found in SecretKeysHandlerWithName");
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void withSecretKeyHandlerFactoriesReturnsSameBuilderWhenNoFactoriesProvided() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        SmallRyeConfigBuilder returned = builder.withSecretKeyHandlerFactories();
        assertSame(builder, returned, "The builder should return itself when no factories are supplied");
    }

    @Test
    void withSecretKeyHandlerFactoriesReturnsSameBuilderWhenOneFactoryProvided(@Mock SecretKeysHandlerFactory factory) {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        SmallRyeConfigBuilder returned = builder.withSecretKeyHandlerFactories(factory);
        assertSame(builder, returned, "The builder should return itself when a single factory is supplied");
    }

    @Test
    void withSecretKeyHandlerFactoriesReturnsSameBuilderWhenMultipleFactoriesProvided(@Mock SecretKeysHandlerFactory factory1, @Mock SecretKeysHandlerFactory factory2) {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        SmallRyeConfigBuilder returned = builder.withSecretKeyHandlerFactories(factory1, factory2);
        assertSame(builder, returned, "The builder should return itself when multiple factories are supplied");
    }

    @Test
    void withSecretKeyHandlerFactoriesDoesNotThrowWhenFactoriesAreNull() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        // Passing a null element inside the var‑args array is allowed by the method signature,
        // but the implementation will attempt to create a SecretKeysHandlerWithName with a null,
        // which results in a NullPointerException. This test confirms the current behaviour.
        assertThrows(NullPointerException.class, () -> builder.withSecretKeyHandlerFactories((SecretKeysHandlerFactory) null));
    }

    /**
     * Returns the private {@code secretKeysHandlers} list via reflection.
     */
    @SuppressWarnings("unchecked")
    private static List<Object> getSecretKeysHandlersList(SmallRyeConfigBuilder builder) {
        try {
            Field f = SmallRyeConfigBuilder.class.getDeclaredField("secretKeysHandlers");
            f.setAccessible(true);
            return (List<Object>) f.get(builder);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void emptyVarargsDoesNotModifyInternalList() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        List<Object> before = new ArrayList<>(getSecretKeysHandlersList(builder));
        // empty var‑args
        builder.withSecretKeyHandlerFactories();
        List<Object> after = getSecretKeysHandlersList(builder);
        assertEquals(before.size(), after.size(), "List size should remain unchanged");
        assertTrue(after.isEmpty(), "Internal secretKeysHandlers list must stay empty");
    }

    @Test
    void singleFactoryAddsOneHandler(@Mock SecretKeysHandlerFactory dummyFactory1) {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        builder.withSecretKeyHandlerFactories(dummyFactory1);
        List<Object> handlers = getSecretKeysHandlersList(builder);
        assertEquals(1, handlers.size(), "List size must become 1");
        SecretKeysHandlerFactory wrapped = getFactoryFromWrapper(handlers.get(0));
        assertSame(dummyFactory1, wrapped, "The stored factory must be the one supplied");
    }

    @Test
    void multipleFactoriesAddAllInOrder(@Mock SecretKeysHandlerFactory dummyFactory1, @Mock SecretKeysHandlerFactory dummyFactory2, @Mock SecretKeysHandlerFactory dummyFactory3) {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        builder.withSecretKeyHandlerFactories(dummyFactory1, dummyFactory2, dummyFactory3);
        List<Object> handlers = getSecretKeysHandlersList(builder);
        assertEquals(3, handlers.size(), "List size must become 3");
        assertSame(dummyFactory1, getFactoryFromWrapper(handlers.get(0)));
        assertSame(dummyFactory2, getFactoryFromWrapper(handlers.get(1)));
        assertSame(dummyFactory3, getFactoryFromWrapper(handlers.get(2)));
    }

    @Test
    void nullVarargsArrayThrowsNPE() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        assertThrows(NullPointerException.class, () -> builder.withSecretKeyHandlerFactories((SecretKeysHandlerFactory[]) null));
    }

    @Test
    void nullElementInVarargsThrowsNPEAndDoesNotAddAnyHandler(@Mock SecretKeysHandlerFactory dummyFactory) {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        // capture size before the call
        int sizeBefore = getSecretKeysHandlersList(builder).size();
        assertThrows(NullPointerException.class, () -> builder.withSecretKeyHandlerFactories(dummyFactory, null, dummyFactory));
        // ensure no new handlers were added
        assertEquals(sizeBefore, getSecretKeysHandlersList(builder).size(), "No handlers should be added after a NPE caused by a null element");
    }

    @Test
    void duplicateFactoriesAreBothAdded(@Mock SecretKeysHandlerFactory dummyFactory) {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        builder.withSecretKeyHandlerFactories(dummyFactory, dummyFactory);
        List<Object> handlers = getSecretKeysHandlersList(builder);
        assertEquals(2, handlers.size(), "Both duplicate factories should be added");
        assertSame(dummyFactory, getFactoryFromWrapper(handlers.get(0)));
        assertSame(dummyFactory, getFactoryFromWrapper(handlers.get(1)));
    }

    @Test
    void cumulativeCallsAccumulateHandlers(@Mock SecretKeysHandlerFactory dummyFactory1, @Mock SecretKeysHandlerFactory dummyFactory2, @Mock SecretKeysHandlerFactory dummyFactory3) {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        builder.withSecretKeyHandlerFactories(dummyFactory1);
        assertEquals(1, getSecretKeysHandlersList(builder).size(), "After first call size should be 1");
        builder.withSecretKeyHandlerFactories(dummyFactory2, dummyFactory3);
        List<Object> handlers = getSecretKeysHandlersList(builder);
        assertEquals(3, handlers.size(), "After second call total size should be 3");
        assertSame(dummyFactory1, getFactoryFromWrapper(handlers.get(0)));
        assertSame(dummyFactory2, getFactoryFromWrapper(handlers.get(1)));
        assertSame(dummyFactory3, getFactoryFromWrapper(handlers.get(2)));
    }

    @Test
    void manyFactoriesPreserveOrder() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        // create ten distinct mock factories
        List<SecretKeysHandlerFactory> factories = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            // use Mockito.mock
            factories.add(Mockito.mock(SecretKeysHandlerFactory.class));
        }
        builder.withSecretKeyHandlerFactories(factories.toArray(new SecretKeysHandlerFactory[0]));
        List<Object> handlers = getSecretKeysHandlersList(builder);
        assertEquals(10, handlers.size(), "List size must be 10");
        for (int i = 0; i < 10; i++) {
            assertSame(factories.get(i), getFactoryFromWrapper(handlers.get(i)), "Factory at position " + i + " must be preserved");
        }
    }

    @Test
    void mixedNullAndNonNullElementsThrowsNPEAndLeavesListUnchanged(@Mock SecretKeysHandlerFactory dummyFactory1, @Mock SecretKeysHandlerFactory dummyFactory2) {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        // pre‑populate with a known handler to verify that the call does not truncate it
        builder.withSecretKeyHandlerFactories(dummyFactory1);
        int sizeBefore = getSecretKeysHandlersList(builder).size();
        assertThrows(NullPointerException.class, () -> builder.withSecretKeyHandlerFactories(dummyFactory1, null, dummyFactory2));
        // list should stay exactly as before the failing call
        assertEquals(sizeBefore, getSecretKeysHandlersList(builder).size(), "List size must remain unchanged after NPE");
    }
}
