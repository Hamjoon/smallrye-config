package io.smallrye.config;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.Mock;
import java.lang.reflect.Field;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;
import java.util.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_withSecretKeysHandlers_Test {

    private SmallRyeConfigBuilder builder;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder for each test
        builder = new SmallRyeConfigBuilder();
    }

    static Stream<SecretKeysHandler> singleHandlerProvider() {
        return Stream.of(Mockito.mock(SecretKeysHandler.class, "single1"), Mockito.mock(SecretKeysHandler.class, "single2"));
    }

    /**
     * Extracts the {@code handler} field from a {@code SecretKeysHandlerWithName}
     * instance (the actual type is hidden, so we use reflection).
     */
    private SecretKeysHandler extractHandler(Object wrapper) throws Exception {
        Field f = wrapper.getClass().getDeclaredField("handler");
        f.setAccessible(true);
        return (SecretKeysHandler) f.get(wrapper);
    }

    /**
     * Returns {@code true} if the supplied list contains an entry whose
     * {@code handler} field equals {@code target}.
     */
    private boolean listContainsHandler(List<?> list, SecretKeysHandler target) throws Exception {
        for (Object o : list) {
            if (extractHandler(o) == target) {
                return true;
            }
        }
        return false;
    }

    @Test
    void withSecretKeysHandlers_shouldAddAllHandlersAndReturnBuilder(@Mock SecretKeysHandler handler1, @Mock SecretKeysHandler handler2) throws Exception {
        SmallRyeConfigBuilder returned = builder.withSecretKeysHandlers(handler1, handler2);
        assertSame(builder, returned, "withSecretKeysHandlers should return the same builder instance");
        List<?> list = getInternalHandlerList();
        assertEquals(2, list.size(), "Two secret key handlers should have been added");
        assertTrue(listContainsHandler(list, handler1), "First handler should be present");
        assertTrue(listContainsHandler(list, handler2), "Second handler should be present");
    }

    @Test
    void withSecretKeysHandlers_withNoArguments_shouldLeaveListEmpty() throws Exception {
        SmallRyeConfigBuilder returned = builder.withSecretKeysHandlers();
        assertSame(builder, returned, "Builder should be returned even when no handlers are supplied");
        List<?> list = getInternalHandlerList();
        assertTrue(list.isEmpty(), "Secret keys handlers list should be empty when no handlers are passed");
    }

    /**
     * Helper to read the private {@code secretKeysHandlers} list via reflection.
     */
//     @SuppressWarnings("unchecked")
//     private List<SecretKeysHandlerWithName> getInternalHandlerList() throws Exception {
//         Field field = SmallRyeConfigBuilder.class.getDeclaredField("secretKeysHandlers");
//         field.setAccessible(true);
//         return (List<SmallRyeConfigBuilder.SecretKeysHandlerWithName>) field.get(builder);
//     }

    @Test
    void withSecretKeysHandlers_nullArrayArgument_throwsNPE() {
        assertThrows(NullPointerException.class, () -> builder.withSecretKeysHandlers((SecretKeysHandler[]) null), "Expected NullPointerException when passing a null array");
    }

    @Test
    void withSecretKeysHandlers_nullElement_throwsNPE(@Mock SecretKeysHandler nullHandler) {
        assertThrows(NullPointerException.class, () -> builder.withSecretKeysHandlers((SecretKeysHandler) null), "Expected NullPointerException when a null handler is supplied");
    }

    @Test
    void withSecretKeysHandlers_mixedNullAndNonNull_throwsNPE_andLeavesListUnchanged(@Mock SecretKeysHandler valid, @Mock SecretKeysHandler another) throws Exception {
        List<?> before = getInternalHandlerList();
        int sizeBefore = before.size();
        assertThrows(NullPointerException.class, () -> builder.withSecretKeysHandlers(valid, null, another), "Expected NullPointerException when a null element appears among valid handlers");
        List<?> after = getInternalHandlerList();
        assertEquals(sizeBefore, after.size(), "Internal list must remain unchanged after failure");
    }

    @Test
    void withSecretKeysHandlers_cumulativeCallsPreserveOrder(@Mock SecretKeysHandler first, @Mock SecretKeysHandler second, @Mock SecretKeysHandler third) throws Exception {
        builder.withSecretKeysHandlers(first);
        builder.withSecretKeysHandlers(second, third);
        List<?> list = getInternalHandlerList();
        assertEquals(3, list.size(), "Three handlers should be present after two calls");
        assertSame(first, extractHandler(list.get(0)), "First handler should be at index 0");
        assertSame(second, extractHandler(list.get(1)), "Second handler should be at index 1");
        assertSame(third, extractHandler(list.get(2)), "Third handler should be at index 2");
    }

    @Test
    void withSecretKeysHandlers_duplicateHandlers_areBothAdded(@Mock SecretKeysHandler dup) throws Exception {
        builder.withSecretKeysHandlers(dup, dup);
        List<?> list = getInternalHandlerList();
        assertEquals(2, list.size(), "Both duplicate entries should be added");
        assertSame(dup, extractHandler(list.get(0)), "First duplicate should be present");
        assertSame(dup, extractHandler(list.get(1)), "Second duplicate should be present");
    }

    @Test
    void withSecretKeysHandlers_largeNumberPreservesOrder() throws Exception {
        SecretKeysHandler[] handlers = new SecretKeysHandler[10];
        for (int i = 0; i < 10; i++) {
            handlers[i] = Mockito.mock(SecretKeysHandler.class, "handler" + (i + 1));
        }
        builder.withSecretKeysHandlers(handlers);
        List<?> list = getInternalHandlerList();
        assertEquals(10, list.size(), "All ten handlers should be added");
        for (int i = 0; i < 10; i++) {
            assertSame(handlers[i], extractHandler(list.get(i)), "Handler order must be preserved at position " + i);
        }
    }

    @Test
    void withSecretKeysHandlers_fluentChainingReturnsSameInstance(@Mock SecretKeysHandler handlerA, @Mock SecretKeysHandler handlerB) throws Exception {
        SmallRyeConfigBuilder returned1 = builder.withSecretKeysHandlers(handlerA);
        SmallRyeConfigBuilder returned2 = builder.withSecretKeysHandlers(handlerB);
        assertSame(builder, returned1, "First call should return the original builder");
        assertSame(builder, returned2, "Second call should also return the original builder");
        List<?> list = getInternalHandlerList();
        assertEquals(2, list.size(), "Both handlers should be present after chaining");
        assertSame(handlerA, extractHandler(list.get(0)), "First handler should be at index 0");
        assertSame(handlerB, extractHandler(list.get(1)), "Second handler should be at index 1");
    }

    @Test
    void withSecretKeysHandlers_sizeIncrementVerification() throws Exception {
        List<?> baseline = getInternalHandlerList();
        int initialSize = baseline.size();
        SecretKeysHandler handlerX = Mockito.mock(SecretKeysHandler.class);
        SecretKeysHandler handlerY = Mockito.mock(SecretKeysHandler.class);
        builder.withSecretKeysHandlers(handlerX, handlerY);
        List<?> after = getInternalHandlerList();
        assertEquals(initialSize + 2, after.size(), "List size should increase exactly by the number of added handlers");
    }

    /**
     * Simulates a handler that throws {@link IllegalArgumentException} during the wrapping
     * process. The exact trigger depends on the implementation of {@code SecretKeysHandlerWithName};
     * we assume that calling {@code getName()} (or a similar method) is performed in the constructor.
     */
    @Test
    void withSecretKeysHandlers_handlerThrowsIllegalArgumentException_propagatesException() {
        SecretKeysHandler invalidHandler = Mockito.mock(SecretKeysHandler.class);
        Mockito.doThrow(new IllegalArgumentException("invalid handler")).when(invalidHandler).toString();
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> builder.withSecretKeysHandlers(invalidHandler), "Expected IllegalArgumentException to be propagated");
        assertEquals("invalid handler", thrown.getMessage());
        assertDoesNotThrow(() -> {
            List<?> list = getInternalHandlerList();
            assertTrue(list.isEmpty(), "Internal list must stay empty after exception");
        });
    }

    @ParameterizedTest(name = "[{index}] single handler addition")
    @MethodSource("singleHandlerProvider")
    void withSecretKeysHandlers_singleHandlerAddsCorrectly(SecretKeysHandler singleHandler) throws Exception {
        SmallRyeConfigBuilder returned = builder.withSecretKeysHandlers(singleHandler);
        assertSame(builder, returned, "Method should return the same builder instance");
        List<?> list = getInternalHandlerList();
        assertEquals(1, list.size(), "Exactly one handler should be present");
        assertSame(singleHandler, extractHandler(list.get(0)), "The stored handler must be the one supplied");
    }
}