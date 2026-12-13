package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class KeyMap_putAnyIfAbsent_Test {

    /**
     * When the {@code any} child is not present, {@code putAnyIfAbsent}
     * should store the supplied map and return {@code null}.
     */
    @Test
    void shouldStoreAnyWhenAbsentAndReturnNull() {
        // given
        KeyMap<String> root = new KeyMap<>();
        KeyMap<String> any = new KeyMap<>();
        // when
        KeyMap<String> result = root.putAnyIfAbsent(any);
        // then
        assertNull(result, "Result should be null when 'any' was previously absent");
        assertSame(any, root.getAny(), "The stored 'any' map should be the one that was supplied");
    }

    /**
     * When the {@code any} child is already present, {@code putAnyIfAbsent}
     * must leave the existing map untouched and return it.
     */
    @Test
    void shouldReturnExistingAnyWhenAlreadyPresent() {
        // given
        KeyMap<String> root = new KeyMap<>();
        KeyMap<String> firstAny = new KeyMap<>();
        // establish the initial 'any'
        root.putAnyIfAbsent(firstAny);
        KeyMap<String> secondAny = new KeyMap<>();
        // when
        KeyMap<String> result = root.putAnyIfAbsent(secondAny);
        // then
        assertSame(firstAny, result, "Result should be the previously stored 'any' map");
        assertSame(firstAny, root.getAny(), "The stored 'any' map must remain unchanged");
        assertNotSame(secondAny, root.getAny(), "The new map must not replace the existing one");
    }

    /**
     * Passing {@code null} as the argument should not replace an existing {@code any}
     * and must return the current {@code any} (or {@code null} if none is set).
     * This behaviour follows the implementation which simply assigns the argument.
     */
    @Test
    void shouldHandleNullArgumentGracefully() {
        // given
        KeyMap<String> root = new KeyMap<>();
        KeyMap<String> any = new KeyMap<>();
        // set a non‑null any
        root.putAnyIfAbsent(any);
        // when
        KeyMap<String> result = root.putAnyIfAbsent(null);
        // then
        assertSame(any, result, "Result should be the existing 'any' map even when null is supplied");
        assertSame(any, root.getAny(), "The stored 'any' map must remain unchanged after a null call");
    }

    /**
     * Passing {@code null} as the argument should not replace an existing {@code any}
     * and must return the current {@code any} (or {@code null} if none is set).
     */
    @Test
    void shouldHandleNullArgumentWhenAnyAlreadySet() {
        // given
        KeyMap<String> root = new KeyMap<>();
        KeyMap<String> any = new KeyMap<>();
        // set a non‑null any
        root.putAnyIfAbsent(any);
        // when
        KeyMap<String> result = root.putAnyIfAbsent(null);
        // then
        assertSame(any, result, "Result should be the existing 'any' map even when null is supplied");
        assertSame(any, root.getAny(), "The stored 'any' map must remain unchanged after a null call");
    }

    /**
     * When {@code null} is supplied and no {@code any} is currently stored,
     * the method should simply return {@code null} and keep the state unchanged.
     */
    @Test
    void shouldReturnNullWhenNullArgumentAndNoAnyPresent() {
        // given
        KeyMap<String> root = new KeyMap<>();
        // when
        KeyMap<String> result = root.putAnyIfAbsent(null);
        // then
        assertNull(result, "Result should be null when null is supplied and no 'any' existed");
        assertNull(root.getAny(), "The 'any' field must remain null after a null call on an empty map");
    }
}
