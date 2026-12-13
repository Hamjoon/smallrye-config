package io.smallrye.config;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.HashMap;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ConfigMappingContext_applyRootPath_Test {

    @Mock
    SmallRyeConfig // mocked to avoid heavy initialization
    mockConfig;

    ConfigMappingContext context;

    private static final class ArgumentsHolder {

        final String input;

        final String expected;

        final String description;

        ArgumentsHolder(String input, String expected, String description) {
            this.input = input;
            this.expected = expected;
            this.description = description;
        }

        @Override
        public String toString() {
            return description;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Use the package‑private constructor that accepts the pre‑computed name map.
        // Empty maps are sufficient because we are only interested in the behaviour of applyRootPath().
        var emptyNames = new java.util.HashMap<String, java.util.Map<String, java.util.Set<String>>>();
        var emptyRoots = new java.util.HashMap<Class<?>, java.util.Set<String>>();
        context = new ConfigMappingContext(mockConfig, emptyNames, emptyRoots);
    }

    /**
     * Helper to read the private {@code rootPath} field via reflection.
     */
    private static String getRootPathField(ConfigMappingContext ctx) throws Exception {
        Field f = ConfigMappingContext.class.getDeclaredField("rootPath");
        f.setAccessible(true);
        return (String) f.get(ctx);
    }

    private static Stream<ArgumentsHolder> simpleCases() {
        return Stream.of(new ArgumentsHolder("my.config.path", "my.config.path", "Typical non‑empty string"), new ArgumentsHolder("", "", "Empty string"), new ArgumentsHolder("   ", "   ", "String containing only whitespace"), new ArgumentsHolder("!@#$%^&*()_+-=[]{}|;':\",./<>?", "!@#$%^&*()_+-=[]{}|;':\",./<>?", "String with many punctuation / special characters"), new ArgumentsHolder("路径.配置", "路径.配置", "Unicode (Chinese) characters"), new ArgumentsHolder("my.config.", "my.config.", "String that ends with a dot"));
    }

    @Test
    void applyRootPath_returnsProvidedPath() {
        // given
        String expected = "my.root.path";
        // when
        String actual = context.applyRootPath(expected);
        // then
        assertEquals(expected, actual, "applyRootPath should return the exact path that was supplied");
    }

    @Test
    void applyRootPath_canBeCalledMultipleTimes_withDifferentValues() {
        // given
        String firstPath = "first.path";
        String secondPath = "second.path";
        // when
        String firstResult = context.applyRootPath(firstPath);
        String secondResult = context.applyRootPath(secondPath);
        // then
        assertEquals(firstPath, firstResult, "First call should return its argument");
        assertEquals(secondPath, secondResult, "Second call should return its argument");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("simpleCases")
    void applyRootPath_simpleValues(ArgumentsHolder holder) throws Exception {
        // when
        String returned = context.applyRootPath(holder.input);
        // then
        assertEquals(holder.expected, returned, "applyRootPath should return the exact argument");
        assertEquals(holder.expected, getRootPathField(context), "Internal field rootPath must be set to the same value");
    }

    @Test
    void applyRootPath_nullValue() throws Exception {
        // when
        String returned = context.applyRootPath(null);
        // then
        assertNull(returned, "applyRootPath should return null when supplied null");
        assertNull(getRootPathField(context), "Internal field rootPath must be null");
    }

    @Test
    void applyRootPath_canBeOverwritten() throws Exception {
        // first call
        String first = "first.path";
        String result1 = context.applyRootPath(first);
        assertEquals(first, result1);
        assertEquals(first, getRootPathField(context));
        // second call with a different value
        String second = "second.path";
        String result2 = context.applyRootPath(second);
        assertEquals(second, result2);
        assertEquals(second, getRootPathField(context), "Second call should overwrite the previously stored rootPath");
    }

    @Test
    void applyRootPath_sameValueTwice() throws Exception {
        String value = "my.config.path";
        // first call
        String r1 = context.applyRootPath(value);
        assertEquals(value, r1);
        assertEquals(value, getRootPathField(context));
        // second call with the same value
        String r2 = context.applyRootPath(value);
        assertEquals(value, r2);
        assertEquals(value, getRootPathField(context), "Calling with the same value must leave the field unchanged");
    }

    @Test
    void applyRootPath_veryLongString() throws Exception {
        // Build a 10 000‑character string (e.g., repeated 'a')
        StringBuilder sb = new StringBuilder(10_000);
        for (int i = 0; i < 10_000; i++) {
            sb.append('a');
        }
        String longString = sb.toString();
        // when
        String returned = context.applyRootPath(longString);
        // then
        assertEquals(longString, returned, "Returned value must match the long input");
        assertEquals(longString, getRootPathField(context), "Internal rootPath must store the full long string");
    }
}
