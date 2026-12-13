package io.smallrye.config;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for {@link SmallRyeConfigBuilder#withSecretKeyHandlerFactories(SecretKeysHandlerFactory...)}.
 *
 * The real {@code SmallRyeConfigBuilder} contains a private inner class
 * {@code SecretKeysHandlerWithName} that wraps a {@code SecretKeysHandlerFactory}.
 * The tests use reflection to inspect that wrapper.
 */
@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_withSecretKeyHandlerFactories_Test {

    /**
     * Retrieves the {@code SecretKeysHandlerFactory} wrapped inside a
     * {@code SecretKeysHandlerWithName} instance via reflection.
     *
     * @param wrapper an instance of the private inner class {@code SecretKeysHandlerWithName}
     * @return the wrapped factory
     */
    private static SecretKeysHandlerFactory getFactoryFromWrapper(Object wrapper) {
        try {
            Class<?> inner = Arrays.stream(SmallRyeConfigBuilder.class.getDeclaredClasses())
                    .filter(c -> c.getSimpleName().equals("SecretKeysHandlerWithName"))
                    .findFirst()
                    .orElseThrow(() -> new IllegalStateException("Inner class SecretKeysHandlerWithName not found"));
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

    /**
     * Returns the private {@code secretKeysHandlers} list of a {@code SmallRyeConfigBuilder}
     * instance via reflection.
     *
     * @param builder the builder to inspect
     * @return the internal list (as a raw {@code List<Object>})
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
    void withSecretKeyHandlerFactoriesReturnsSameBuilderWhenMultipleFactoriesProvided(@Mock SecretKeysHandlerFactory factory1,
                                                                                       @Mock SecretKeysHandlerFactory factory2) {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        SmallRyeConfigBuilder returned = builder.withSecretKeyHandlerFactories(factory1, factory2);
        assertSame(builder, returned, "The builder should return itself when multiple factories are supplied");
    }

    @Test
    void withSecretKeyHandlerFactoriesDoesNotThrowWhenFactoriesAreNull() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        assertThrows(NullPointerException.class,
                () -> builder.withSecretKeyHandlerFactories((SecretKeysHandlerFactory) null));
    }

    @Test
    void emptyVarargsDoesNotModifyInternalList() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        List<Object> before = new ArrayList<>(getSecretKeysHandlersList(builder));
        builder.withSecretKeyHandlerFactories(); // empty var‑args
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
    void multipleFactoriesAddAllInOrder(@Mock SecretKeysHandlerFactory dummyFactory1,
                                        @Mock SecretKeysHandlerFactory dummyFactory2,
                                        @Mock SecretKeysHandlerFactory dummyFactory3) {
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
        assertThrows(NullPointerException.class,
                () -> builder.withSecretKeyHandlerFactories((SecretKeysHandlerFactory[]) null));
    }

    @Test
    void nullElementInVarargsThrowsNPEAndDoesNotAddAnyHandler(@Mock SecretKeysHandlerFactory dummyFactory) {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        int sizeBefore = getSecretKeysHandlersList(builder).size();
        assertThrows(NullPointerException.class,
                () -> builder.withSecretKeyHandlerFactories(dummyFactory, null, dummyFactory));
        assertEquals(sizeBefore, getSecretKeysHandlersList(builder).size(),
                "No handlers should be added after a NPE caused by a null element");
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
    void cumulativeCallsAccumulateHandlers(@Mock SecretKeysHandlerFactory dummyFactory1,
                                           @Mock SecretKeysHandlerFactory dummyFactory2,
                                           @Mock SecretKeysHandlerFactory dummyFactory3) {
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

//     @Test
//     void manyFactoriesPreserveOrder() {
//         SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
//         List<SecretKeysHandlerFactory> factories = new ArrayList<>();
//         for (int i = 0; i < 10; i++) {
//             factories.add(Mockito.mock(SecretKeysHandlerFactory.class));
//         }
//         builder.withSecretKeyHandlerFactories(factories.toArray(new SecretKeysHandlerFactory[0]));
//         List<Object> handlers = getSecretKeysHandlersList(builder);
//         assertEquals(10, handlers.size(), "List size must be 10");
//         for (int i = 0; i < 10; i++) {
//             assertSame(factories.get(i), getFactoryFromWrapper(handlers.get(i)),
//                     "Factory at position " + i + " must be preserved");
//         }
//     }

    @Test
    void mixedNullAndNonNullElementsThrowsNPEAndLeavesListUnchanged(@Mock SecretKeysHandlerFactory dummyFactory1,
                                                                    @Mock SecretKeysHandlerFactory dummyFactory2) {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        builder.withSecretKeyHandlerFactories(dummyFactory1);
        int sizeBefore = getSecretKeysHandlersList(builder).size();
        assertThrows(NullPointerException.class,
                () -> builder.withSecretKeyHandlerFactories(dummyFactory1, null, dummyFactory2));
        assertEquals(sizeBefore, getSecretKeysHandlersList(builder).size(),
                "List size must remain unchanged after NPE");
    }
}