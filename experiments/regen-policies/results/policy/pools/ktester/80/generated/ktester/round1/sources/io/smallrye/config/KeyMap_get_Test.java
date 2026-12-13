package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class KeyMap_get_Test {

    private KeyMap<String> map;

    @BeforeEach
    void setupBeforeEach() {
        // Fresh map for each test
        map = new KeyMap<>();
        // We use the display name of the test to decide which entries to add.
//         String displayName = testInfo.getDisplayName();
        // 1. "Valid substring \"bcd\" exists as a key"
        if (displayName.contains("Valid substring \"bcd\" exists as a key")) {
            // Add child under key "bcd"
            KeyMap<String> child = map.findOrAdd("bcd");
            child.putRootValue("childValue");
        }
        // 3. "Zero‑length substring with existing empty key"
        if (displayName.contains("Zero‑length substring with existing empty key")) {
            // Add entry for the empty string
            KeyMap<String> empty = map.findOrAdd("");
            empty.putRootValue("emptyRoot");
        }
        // 5. "Full key \"fullkey\" exists"
        if (displayName.contains("Full key \"fullkey\" exists")) {
            KeyMap<String> full = map.findOrAdd("fullkey");
            full.putRootValue("fullRoot");
        }
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC
        map = null;
    }

    /**
     * Provides arguments for {@link #get_SuccessfulLookup}.
     *
     * <p>Each {@code Arguments} consists of:
     * <ol>
     *   <li>Human‑readable description (used as the test name).</li>
     *   <li>Original key string.</li>
     *   <li>Offset.</li>
     *   <li>Length.</li>
     *   <li>The {@link KeyMap} instance that is expected to be returned
     *       (or {@code null} when the key is absent).</li>
     * </ol>
     */
    static Stream<Arguments> successfulLookupProvider() {
        // The expected maps will be resolved at test‑time based on the description,
        // therefore we can use {@code null} placeholders here.
        return Stream.of(// 1. Valid substring "bcd" exists as a key.
        arguments("Valid substring \"bcd\" exists as a key", "abcde", 1, 3, null), // 2. Substring equals full key "xyz" which is not present → null.
        arguments("Full key \"xyz\" not present → null", "xyz", 0, 3, null), // 3. Zero‑length substring results in "" which is present.
        arguments("Zero‑length substring with existing empty key", "empty", 5, 0, null), // 4. Zero‑length substring with no empty key → null.
        arguments("Zero‑length substring with no empty key stored", "nothing", 7, 0, null), // 5. Substring covers whole string and key exists.
        arguments("Full key \"fullkey\" exists", "fullkey", 0, 7, null));
    }

    static Stream<Arguments> errorHandlingProvider() {
        return Stream.of(arguments("Negative offset → StringIndexOutOfBoundsException", "negative", -1, 3, StringIndexOutOfBoundsException.class), arguments("Offset + length exceeds string length → StringIndexOutOfBoundsException", "overflow", 2, 10, StringIndexOutOfBoundsException.class), arguments("Null key → NullPointerException", null, 0, 0, NullPointerException.class), arguments("Negative length → StringIndexOutOfBoundsException", "test", 1, -1, StringIndexOutOfBoundsException.class), arguments("Offset greater than string length (even with zero length) → StringIndexOutOfBoundsException", "abc", 5, 0, StringIndexOutOfBoundsException.class));
    }

    /**
     * Verify that {@code get(String, int, int)} returns the same {@link KeyMap}
     * instance as a normal {@code get(String)} when the substring corresponds
     * to an existing key.
     */
    @Test
    void get_ValidSubstring_ReturnsChildMap() {
        // Arrange: create a child entry under the key "child"
        KeyMap<String> child = map.findOrAdd("child");
        child.putRootValue("value");
        // Act: request the child using a longer key and a valid offset/length
        // "prefixchild" -> substring(6, 5) == "child"
        KeyMap<String> result = map.get("prefixchild", 6, 5);
        // Assert
        assertNotNull(result, "Result should not be null for an existing key");
        assertSame(child, result, "Returned map should be the same instance as the stored child");
        assertEquals("value", result.getRootValue());
    }

    /**
     * Verify that {@code get(String, int, int)} returns {@code null}
     * when the calculated substring does not match any stored key.
     */
    @Test
    void get_NonExistingSubstring_ReturnsNull() {
        // Arrange: map is empty (no entries)
        // Act
        KeyMap<String> result = map.get("doesNotExist", 0, 12);
        // Assert
        assertNull(result, "Result should be null when the key is not present");
    }

    /**
     * Verify that an {@link StringIndexOutOfBoundsException} is thrown
     * when the supplied offset/length exceed the bounds of the original string.
     */
    @Test
    void get_InvalidRange_ThrowsException() {
        // Arrange
        String key = "short";
        // Act & Assert
        assertThrows(StringIndexOutOfBoundsException.class, () -> map.get(key, 2, 10));
    }

    /**
     * Edge case: request a zero‑length substring. According to the
     * implementation this will call {@code get("")}. The map does not contain
     * an entry for the empty string, so the result should be {@code null}.
     */
    @Test
    void get_ZeroLengthSubstring_ReturnsNull() {
        // Arrange
        map.findOrAdd("someKey").putRootValue("val");
        // Act
        KeyMap<String> result = map.get("anyString", 0, 0);
        // Assert
        assertNull(result, "Zero‑length substring should result in a lookup for \"\" which is not present");
    }

    /* -------------------------------------------------------------
     *  Successful look‑up test cases (parameterised)
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("successfulLookupProvider")
    void get_SuccessfulLookup(String description, String key, int offs, int len, KeyMap<String> expectedMap) {
        // Act
        KeyMap<String> result = map.get(key, offs, len);
        // Assert
        if (expectedMap == null) {
            assertNull(result, description);
        } else {
            assertNotNull(result, description);
            assertSame(expectedMap, result, description);
        }
    }

    /* -------------------------------------------------------------
     *  Error handling test cases (parameterised)
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("errorHandlingProvider")
    void get_ErrorHandling(String description, String key, int offs, int len, Class<? extends Throwable> expectedException) {
        // Act & Assert
        assertThrows(expectedException, () -> map.get(key, offs, len), description);
    }

    /**
     * Overridden version of the parameterised test for successful look‑ups that
     * resolves the expected {@link KeyMap} instance after the {@code @BeforeEach}
     * population step.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("successfulLookupProvider")
    void get_SuccessfulLookup_WithSetup(String description, String key, int offs, int len, KeyMap<String> ignored) {
        // Resolve the expected map based on the description after the map has been populated.
        KeyMap<String> expected;
        switch(description) {
            case "Valid substring \"bcd\" exists as a key":
                expected = map.get("bcd");
                break;
            case "Zero‑length substring with existing empty key":
                expected = map.get("");
                break;
            case "Full key \"fullkey\" exists":
                expected = map.get("fullkey");
                break;
            default:
                expected = null;
        }
        // Act
        KeyMap<String> result = map.get(key, offs, len);
        // Assert
        if (expected == null) {
            assertNull(result, description);
        } else {
            assertNotNull(result, description);
            assertSame(expected, result, description);
        }
    }
}