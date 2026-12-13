package io.smallrye.config;

import java.util.Collections;
import java.util.Map;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;

import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.params.provider.Arguments.arguments;

/**
 * Unit tests for {@link ConfigMappingContext#constructObject(String)}.
 */
@ExtendWith(MockitoExtension.class)
class ConfigMappingContext_constructObject_Test {

    /**
     * Mocked configuration used only to satisfy the constructor requirements.
     */
    @Mock
    SmallRyeConfig mockConfig;

    /**
     * Instance under test.
     */
    ConfigMappingContext context;

    // -------------------------------------------------------------------------
    /**
     * Minimal stub of the configuration interface required by the constructor.
     */
    public interface SmallRyeConfig {
        // No methods are required for the current test suite.
    }

    @BeforeEach
    void setupBeforeEach() {
        // The constructor needs three arguments: config, roots and names.
        // For the purpose of this unit‑test we can safely pass empty maps.
        Map<String, List<Class<?>>> emptyRoots = Collections.emptyMap();
        Map<String, Map<String, Set<String>>> emptyNames = Collections.emptyMap();
        // The SmallRyeConfig instance is mocked – its behaviour is irrelevant for constructObject().
//         context = new ConfigMappingContext(mockConfig, emptyRoots, emptyNames);
    }

    /**
     * Provides a variety of path arguments, including null, empty, whitespace,
     * array‑style notation, Unicode characters and an extremely long string.
     */
    private static Stream<Arguments> edgeCasePaths() {
        // 5 KB string to stress the method
        String longString = "a".repeat(5000);
        return Stream.of(
                arguments((String) null, "null"),
                arguments("", "empty string"),
                arguments("   ", "whitespace only"),
                arguments("config[0].value", "array‑style notation"),
                arguments("🚀✨", "Unicode characters"),
                arguments(longString, "very long string")
        );
    }

    @Test
    void constructObject_returnsNonNullObjectCreatorWithGivenPath() {
        // given
        String expectedPath = "my.custom.path";
        // when
        ConfigMappingContext.ObjectCreator<?> creator = context.constructObject(expectedPath);
        // then
        assertNotNull(creator, "ObjectCreator should not be null");
        // Verify that the creator's string representation contains the supplied path.
        assertTrue(creator.toString().contains(expectedPath),
                "ObjectCreator's string representation should contain the supplied path");
    }

    @ParameterizedTest(name = "[{index}] path = {1}")
    @MethodSource("edgeCasePaths")
    void constructObject_handlesEdgeCasePaths(String path, String description) {
        // when
        ConfigMappingContext.ObjectCreator<?> creator = context.constructObject(path);
        // then
        assertNotNull(creator, "ObjectCreator should never be null even for " + description);
        // For a real null we expect the string "null" to be present because
        // ObjectCreator's toString() prints the field value via String.valueOf().
        String pathInString = (path == null) ? "null" : path;
        assertTrue(creator.toString().contains(pathInString),
                "ObjectCreator's string representation should contain the path for " + description);
    }

    @Test
    void constructObject_returnsDistinctInstancesForSamePath() {
        // given
        String duplicatePath = "duplicate.path";
        // when
        ConfigMappingContext.ObjectCreator<?> first = context.constructObject(duplicatePath);
        ConfigMappingContext.ObjectCreator<?> second = context.constructObject(duplicatePath);
        // then
        assertNotNull(first);
        assertNotNull(second);
        assertNotSame(first, second, "Two calls with the same path must return different ObjectCreator objects");
    }

    @Test
    void constructObject_genericTypePropagation() {
        // The method is generic; we can explicitly specify a type argument.
        ConfigMappingContext.ObjectCreator<Integer> creator = context.<Integer>constructObject("generic.path");
        assertNotNull(creator, "ObjectCreator<Integer> should not be null");
        // The runtime class is still ObjectCreator (the generic type is erased).
        assertEquals(ConfigMappingContext.ObjectCreator.class, creator.getClass(),
                "Runtime class should be ObjectCreator irrespective of the generic type argument");
        // Verify that the path is stored correctly (using toString()).
        assertTrue(creator.toString().contains("generic.path"),
                "ObjectCreator's string representation should contain the supplied path");
    }
}