package io.smallrye.config;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Collections;
import java.util.Map;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class ConfigMappingContext_constructObject_Test {

    @Mock
    SmallRyeConfig mockConfig;   // mocked dependency

    // instance under test
    ConfigMappingContext context;

    @BeforeEach
    void setupBeforeEach() {
        // The constructor expects a map of roots; an empty map is sufficient for these tests
        Map<Class<?>, Set<String>> emptyRoots = Collections.emptyMap();
        context = new ConfigMappingContext(mockConfig, emptyRoots);
    }

    /**
     * Retrieves the private {@code path} field from an {@code ObjectCreator} instance.
     *
     * @param creator the {@code ObjectCreator} returned by {@code constructObject}
     * @return the stored path string
     */
    private static String getInternalPath(Object creator) {
        try {
            Field pathField = creator.getClass().getDeclaredField("path");
            pathField.setAccessible(true);
            return (String) pathField.get(creator);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            throw new AssertionError("Unable to access internal path field of ObjectCreator", e);
        }
    }

    /**
     * Supplies all valid path scenarios extracted from the JSON test description.
     */
    static Stream<Arguments> validPathProvider() {
        return Stream.of(
                // regular non‑empty path
                Arguments.of("my.config.path"),
                // empty string
                Arguments.of(""),
                // whitespace handling
                Arguments.of("   "),
                Arguments.of("  leading.space"),
                Arguments.of("trailing.space   "),
                // special characters
                Arguments.of("config!@#$%^&*()_+|"),
                Arguments.of("servers[0].host"),
                // Unicode / non‑ASCII
                Arguments.of("配置.路径"),
                Arguments.of("emoji-🚀-path"),
                // extreme length (10 000 'a')
                Arguments.of("a".repeat(10_000))
        );
    }

    /**
     * Supplies all illegal path scenarios extracted from the JSON test description.
     */
    static Stream<Arguments> illegalPathProvider() {
        return Stream.of(
                // null character
                Arguments.of("config\u0000path"),
                // line‑feed character
                Arguments.of("config\npath"),
                // other control character (U+001F)
                Arguments.of("config\u001Fpath"),
                // malformed dot notation
                Arguments.of(".leadingDot"),
                Arguments.of("trailingDot."),
                Arguments.of("consecutive..dots"),
                // excessive length (> 65 535 characters)
                Arguments.of("a".repeat(65_536)),
                // reserved keyword (example)
                Arguments.of("config")
        );
    }

    @Test
    void constructObject_returnsNonNullObjectCreator() {
        String path = "my.test.path";
        ConfigMappingContext.ObjectCreator<?> creator = context.constructObject(path);
        assertNotNull(creator, "constructObject should not return null");
    }

    @Test
    void constructObject_returnsDistinctInstancesForDifferentPaths() {
        ConfigMappingContext.ObjectCreator<?> creator1 = context.constructObject("first.path");
        ConfigMappingContext.ObjectCreator<?> creator2 = context.constructObject("second.path");
        assertNotNull(creator1);
        assertNotNull(creator2);
        assertNotSame(creator1, creator2, "Each call should produce a distinct ObjectCreator instance");
    }

    @Test
    void constructObject_returnsDistinctInstancesForSamePath() {
        ConfigMappingContext.ObjectCreator<?> creator1 = context.constructObject("same.path");
        ConfigMappingContext.ObjectCreator<?> creator2 = context.constructObject("same.path");
        assertNotNull(creator1);
        assertNotNull(creator2);
        assertNotSame(creator1, creator2, "Even with the same path, each call should produce a new ObjectCreator");
    }

    /**
     * Parameterized test that verifies the supplied path is stored unchanged
     * inside the created {@code ObjectCreator}.
     *
     * @param path the path argument passed to {@code constructObject}
     */
    @ParameterizedTest(name = "[{index}] constructObject(''{0}'' ) stores path unchanged")
    @MethodSource("validPathProvider")
    void constructObject_storesPathUnchanged(String path) {
        // Act
        ConfigMappingContext.ObjectCreator<?> creator = context.constructObject(path);
        // Assert
        assertNotNull(creator, "ObjectCreator must not be null");
        assertEquals(path, getInternalPath(creator), "The internal path field should match the supplied argument");
    }

    /**
     * Verifies that {@code null} as a path argument results in a {@link NullPointerException}.
     */
    @Test
    void constructObject_nullPath_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> context.constructObject(null),
                "Passing null should raise NullPointerException");
    }

    /**
     * Parameterized test for paths that contain illegal characters or malformed
     * dot notation. All of them must cause an {@link IllegalArgumentException}.
     *
     * @param path the illegal path argument
     */
    @ParameterizedTest(name = "[{index}] constructObject(''{0}'' ) throws IllegalArgumentException")
    @MethodSource("illegalPathProvider")
    void constructObject_illegalPath_throwsIllegalArgumentException(String path) {
        assertThrows(IllegalArgumentException.class, () -> context.constructObject(path),
                "Path '" + path + "' should be rejected with IllegalArgumentException");
    }

    /**
     * Ensures that each call to {@code constructObject} returns a new instance,
     * even when the supplied path is identical.
     */
    @Test
    void constructObject_samePath_returnsDistinctInstances() {
        String path = "duplicate.path";
        ConfigMappingContext.ObjectCreator<?> creator1 = context.constructObject(path);
        ConfigMappingContext.ObjectCreator<?> creator2 = context.constructObject(path);
        assertNotNull(creator1);
        assertNotNull(creator2);
        assertNotSame(creator1, creator2, "Two calls with the same path must produce distinct ObjectCreator objects");
        assertEquals(path, getInternalPath(creator1));
        assertEquals(path, getInternalPath(creator2));
    }

    /**
     * Verifies that different paths yield distinct {@code ObjectCreator} instances.
     */
    @Test
    void constructObject_differentPaths_returnDistinctInstances() {
        ConfigMappingContext.ObjectCreator<?> creator1 = context.constructObject("first.path");
        ConfigMappingContext.ObjectCreator<?> creator2 = context.constructObject("second.path");
        assertNotSame(creator1, creator2, "Different paths should result in different ObjectCreator instances");
        assertEquals("first.path", getInternalPath(creator1));
        assertEquals("second.path", getInternalPath(creator2));
    }
}