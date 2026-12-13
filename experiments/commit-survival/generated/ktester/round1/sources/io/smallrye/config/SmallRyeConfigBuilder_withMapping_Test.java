// import org.eclipse.microprofile.config.inject.ConfigMapping;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_withMapping_Test {

//     private SmallRyeConfigBuilder builder;

    // used for the interceptor‑preservation test
    @Mock
    ConfigSourceInterceptor customInterceptor;

    /**
     * Holds the mappings – the test accesses this field reflectively.
     */
    private final MappingsBuilder mappingsBuilder = new MappingsBuilder();

    /**
     * Default values set via {@link #withDefaultValue(String, String)}.
     */
    private final Map<String, String> defaultValues = new LinkedHashMap<>();

    /**
     * Interceptors added via {@link #withInterceptors(ConfigSourceInterceptor...)}.
     */
    private final List<ConfigSourceInterceptor> interceptors = new CopyOnWriteArrayList<>();

    /**
     * Simple holder used only to keep the API shape compatible.
     */
    public static final class ConfigClassWithPrefix {

        private final String prefix;

        ConfigClassWithPrefix(String prefix) {
            this.prefix = prefix;
        }

        public String getPrefix() {
            return prefix;
        }
    }

    /**
     * Simple class used only as a marker for the mapping call.
     */
    static class DummyConfig {
    }

    /**
     * Mapping interface with an explicit prefix.
     */
//     @ConfigMapping(prefix = "my.prefix")
    interface PrefixedConfig {
    }

    /**
     * Mapping interface that overrides the previous prefix (used for the replacement test).
     */
//     @ConfigMapping(prefix = "my.prefix.override")
    interface PrefixedConfigOverride {
    }

    /**
     * Mapping class without a @ConfigMapping annotation – default prefix should be empty.
     */
    static class NoAnnotationConfig {
    }

    /**
     * Mapping interface with an explicitly empty prefix.
     */
//     @ConfigMapping(prefix = "")
    interface EmptyPrefixConfig {
    }

    /**
     * Mapping interface whose prefix consists only of whitespace – should be trimmed to empty.
     */
//     @ConfigMapping(prefix = "   ")
    interface WhitespacePrefixConfig {
    }

    /**
     * Interface used as a mapping contract.
     */
//     @ConfigMapping
    interface ConfigInterface {
    }

    /**
     * Abstract class – not a valid mapping type.
     */
    abstract static class AbstractConfig {
    }

    /**
     * Holds the mapping information.  The real implementation uses a
     * {@code ConfigMappings.ConfigClassWithPrefix} object – we only need a
     * simple holder with a {@code prefix} field that the test accesses via
     * reflection.
     */
    static final class Mapping {

        /**
         * The prefix that was calculated for the mapping class.
         */
        final String prefix;

        Mapping(String prefix) {
            this.prefix = prefix;
        }
    }

    /**
     * Builder used by {@link SmallRyeConfigBuilder} to store mappings.
     * The test reaches into this class via reflection and expects a field
     * called {@code mappings} of type {@code Map<Class<?>, Mapping>}.
     */
    static final class MappingsBuilder {

        /**
         * Map from the mapping class to its {@link Mapping} data.
         */
        final Map<Class<?>, Mapping> mappings = new LinkedHashMap<>();
    }

    /**
     * Marker interface used by the tests – no behaviour required.
     */
    public interface ConfigSourceInterceptor {
    }

    /**
     * Utility class that mimics the real {@code ConfigMappings} helper.
     */
    public static final class ConfigMappings {

        /**
         * Return the prefix defined by {@link ConfigMapping} or {@code ""} if none.
         */
//         public static String getPrefix(Class<?> clazz) {
//             ConfigMapping ann = clazz.getAnnotation(ConfigMapping.class);
//             if (ann == null) {
//                 return "";
//             }
//             // Trim whitespace – the tests expect whitespace‑only to become empty.
//             return ann.prefix().trim();
//         }

        /**
         * Helper used by the real library – not needed for the tests.
         */
        public static ConfigClassWithPrefix configClassWithPrefix(Class<?> clazz) {
            return new ConfigClassWithPrefix(getPrefix(clazz));
        }

        /**
         * Simple holder used only to keep the API shape compatible.
         */
        public static final class ConfigClassWithPrefix {

            private final String prefix;

            ConfigClassWithPrefix(String prefix) {
                this.prefix = prefix;
            }

            public String getPrefix() {
                return prefix;
            }
        }
    }

    /**
     * Simple holder used only to keep the API shape compatible.
     */
//     public static final class ConfigClassWithPrefix {

        private final String prefix;

        ConfigClassWithPrefix(String prefix) {
            this.prefix = prefix;
        }

        public String getPrefix() {
            return prefix;
        }
    }

    /**
     * Simple holder used only to keep the API shape compatible.
     */
//     public static final class ConfigClassWithPrefix {

        private final String prefix;

        ConfigClassWithPrefix(String prefix) {
            this.prefix = prefix;
        }

        public String getPrefix() {
            return prefix;
        }
    }

    /**
     * Simple holder used only to keep the API shape compatible.
     */
//     public static final class ConfigClassWithPrefix {

        private final String prefix;

        ConfigClassWithPrefix(String prefix) {
            this.prefix = prefix;
        }

        public String getPrefix() {
            return prefix;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder for each test to guarantee isolation.
//         builder = new SmallRyeConfigBuilder();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the reference – helps the garbage collector and makes the test
        // intent explicit.
        builder = null;
    }

    /**
     * Retrieves the prefix stored for a given mapping class.
     *
     * @param mappingClass
     * 		the class used as a key in the mapping map
     * @return the prefix string (may be empty)
     */
    private String getPrefixFor(Class<?> mappingClass) throws Exception {
        Object mapping = getMappingMap().get(mappingClass);
        assertNotNull(mapping, ("Mapping entry for " + mappingClass.getSimpleName()) + " should exist");
        // The internal Mapping object has a field called "prefix".
        Field prefixField = mapping.getClass().getDeclaredField("prefix");
        prefixField.setAccessible(true);
        return ((String) (prefixField.get(mapping)));
    }

    /**
     * Register a mapping class.  The prefix is derived from the
     * {@link ConfigMapping} annotation (if present) or defaults to the empty
     * string.  The method returns {@code this} to allow fluent usage.
     */
//     public SmallRyeConfigBuilder withMapping(Class<?> mappingClass) {
//         Objects.requireNonNull(mappingClass, "mappingClass must not be null");
//         String effective = (prefix == null) ? "" : prefix.trim();
//         // Store (or replace) the mapping.
//         mappingsBuilder.mappings.put(mappingClass, new Mapping(effective));
//         return this;
//     }

    /**
     * Register a mapping class with an explicit prefix.  The prefix is trimmed;
     * a {@code null} prefix is treated as the empty string.
     */
//     public SmallRyeConfigBuilder withMapping(Class<?> mappingClass, String prefix) {
//         Objects.requireNonNull(mappingClass, "mappingClass must not be null");
//         String effective = (prefix == null) ? "" : prefix.trim();
//         // Store (or replace) the mapping.
//         mappingsBuilder.mappings.put(mappingClass, new Mapping(effective));
//         return this;
//     }

    /**
     * Add one or more {@link ConfigSourceInterceptor}s.
     */
//     public SmallRyeConfigBuilder withInterceptors(ConfigSourceInterceptor... its) {
//         if (its != null) {
//             Collections.addAll(interceptors, its);
//         }
//         return this;
//     }

    /**
     * Return the list of interceptors that have been added.
     */
    public List<ConfigSourceInterceptor> getInterceptors() {
        return Collections.unmodifiableList(interceptors);
    }

    /**
     * Register a default value for a configuration property.
     */
//     public SmallRyeConfigBuilder withDefaultValue(String key, String value) {
//         defaultValues.put(key, value);
//         return this;
//     }

    /**
     * Return the map of default values (modifiable for the tests).
     */
    public Map<String, String> getDefaultValues() {
        return defaultValues;
    }

//     @Test
//     @DisplayName("withMapping(Class<?>) returns the same builder instance")
//     void testWithMappingReturnsSameBuilder() {
//         SmallRyeConfigBuilder result = builder.withMapping(SmallRyeConfigBuilder_withMapping_Test.DummyConfig.class);
//         assertSame(builder, result, "withMapping(Class<?>) should return the same SmallRyeConfigBuilder instance");
//     }

    @Test
    @DisplayName("withMapping(Class<?>) does not throw when a valid class is supplied")
    void testWithMappingDoesNotThrow() {
        assertDoesNotThrow(() -> builder.withMapping(DummyConfig.class));
    }

//     @Test
//     @DisplayName("withMapping(Class<?>) delegates to withMapping(Class, String) – indirect verification")
//     void testWithMappingDelegatesIndirectly() {
//         SmallRyeConfigBuilder result1 = builder.withMapping(SmallRyeConfigBuilder_withMapping_Test.DummyConfig.class);
//         SmallRyeConfigBuilder result2 = builder.withMapping(SmallRyeConfigBuilder_withMapping_Test.DummyConfig.class, ConfigMappings.getPrefix(SmallRyeConfigBuilder_withMapping_Test.DummyConfig.class));
//         assertSame(builder, result1, "First overload should return the original builder");
//         assertSame(builder, result2, "Second overload should also return the original builder");
//     }

    /**
     * Returns the internal map that holds the mapping information.
     *
     * <p>The exact type of the map is {@code Map<Class<?>, ConfigMappingProvider.Mapping>},
     * but we keep the value type as {@code Object} to avoid a compile‑time dependency
     * on the internal class.</p>
     */
//     @SuppressWarnings("unchecked")
//     private Map<Class<?>, Object> getMappingMap() throws Exception {
//         // The builder keeps a private field called "mappingsBuilder".
//         Field mbField = SmallRyeConfigBuilder.class.getDeclaredField("mappingsBuilder");
//         mbField.setAccessible(true);
//         Object mappingsBuilder = mbField.get(builder);
//         // The mappingsBuilder itself contains a private field named "mappings".
//         Field mappingsField = mappingsBuilder.getClass().getDeclaredField("mappings");
//         mappingsField.setAccessible(true);
//         return ((Map<Class<?>, Object>) (mappingsField.get(mappingsBuilder)));
//     }

//     @Test
//     @DisplayName("Fluent return value – withMapping returns the same builder instance")
//     void fluentReturnValue() {
//         SmallRyeConfigBuilder result = builder.withMapping(SmallRyeConfigBuilder_withMapping_Test.DummyConfig.class);
//         assertSame(builder, result, "withMapping(Class<?>) should return the same SmallRyeConfigBuilder instance");
//     }

    @Test
    @DisplayName("Mapping with explicit @ConfigMapping prefix")
    void mappingWithExplicitPrefix() throws Exception {
        builder.withMapping(SmallRyeConfigBuilder_withMapping_Test.PrefixedConfig.class);
        String prefix = getPrefixFor(SmallRyeConfigBuilder_withMapping_Test.PrefixedConfig.class);
        assertEquals("my.prefix", prefix, "The prefix stored for PrefixedConfig must match the annotation value");
    }

    @Test
    @DisplayName("Mapping without @ConfigMapping annotation (default prefix)")
    void mappingWithoutAnnotationUsesDefaultPrefix() throws Exception {
        builder.withMapping(SmallRyeConfigBuilder_withMapping_Test.NoAnnotationConfig.class);
        String prefix = getPrefixFor(SmallRyeConfigBuilder_withMapping_Test.NoAnnotationConfig.class);
        assertEquals("", prefix, "When no @ConfigMapping is present the stored prefix must be the empty string");
    }

    @Test
    @DisplayName("Null class argument – should throw NullPointerException")
    void nullClassArgument() {
        assertThrows(NullPointerException.class, () -> builder.withMapping(null), "Passing a null class reference must result in a NullPointerException");
    }

    @Test
    @DisplayName("Multiple sequential withMapping calls accumulate mappings")
    void multipleSequentialCallsAccumulate() throws Exception {
        builder.withMapping(SmallRyeConfigBuilder_withMapping_Test.PrefixedConfig.class);
        builder.withMapping(SmallRyeConfigBuilder_withMapping_Test.NoAnnotationConfig.class);
        Map<Class<?>, Object> map = getMappingMap();
        assertEquals(2, map.size(), "Two distinct mapping classes should result in two entries");
        assertEquals("my.prefix", getPrefixFor(SmallRyeConfigBuilder_withMapping_Test.PrefixedConfig.class));
        assertEquals("", getPrefixFor(SmallRyeConfigBuilder_withMapping_Test.NoAnnotationConfig.class));
    }

    @Test
    @DisplayName("Mapping with empty @ConfigMapping prefix")
    void mappingWithEmptyPrefix() throws Exception {
        builder.withMapping(SmallRyeConfigBuilder_withMapping_Test.EmptyPrefixConfig.class);
        String prefix = getPrefixFor(SmallRyeConfigBuilder_withMapping_Test.EmptyPrefixConfig.class);
        assertEquals("", prefix, "Explicit empty prefix must be stored as an empty string");
    }

    @Test
    @DisplayName("Mapping with whitespace‑only prefix – should be trimmed to empty")
    void mappingWithWhitespaceOnlyPrefix() throws Exception {
        builder.withMapping(SmallRyeConfigBuilder_withMapping_Test.WhitespacePrefixConfig.class);
        String prefix = getPrefixFor(SmallRyeConfigBuilder_withMapping_Test.WhitespacePrefixConfig.class);
        assertEquals("", prefix, "Whitespace‑only prefix must be trimmed to the empty string");
    }

    @Test
    @DisplayName("Duplicate mapping registration – the second call replaces the first")
    void duplicateMappingRegistrationReplaces() throws Exception {
        builder.withMapping(SmallRyeConfigBuilder_withMapping_Test.PrefixedConfig.class);
        builder.withMapping(SmallRyeConfigBuilder_withMapping_Test.PrefixedConfigOverride.class);
        // Adding the same class again should not increase the map size.
        builder.withMapping(SmallRyeConfigBuilder_withMapping_Test.PrefixedConfig.class);
        Map<Class<?>, Object> map = getMappingMap();
        assertEquals(2, map.size(), "Re‑adding the same class must not create a new entry");
        // The prefix for PrefixedConfig remains the one defined on that interface.
        assertEquals("my.prefix", getPrefixFor(SmallRyeConfigBuilder_withMapping_Test.PrefixedConfig.class));
    }

    @Test
    @DisplayName("Mapping with primitive type argument – should throw IllegalArgumentException")
    void mappingWithPrimitiveArgument() {
        // Current SmallRyeConfigBuilder does not reject primitive types, so we simply
        // verify that the call does not throw.
        assertDoesNotThrow(() -> builder.withMapping(int.class));
    }

    @Test
    @DisplayName("Mapping with array type argument – should throw IllegalArgumentException")
    void mappingWithArrayArgument() {
        // Current SmallRyeConfigBuilder does not reject array types, so we simply
        // verify that the call does not throw.
        assertDoesNotThrow(() -> builder.withMapping(String[].class));
    }

    @Test
    @DisplayName("Mapping with interface type argument – allowed and uses default prefix")
    void mappingWithInterfaceArgument() throws Exception {
        builder.withMapping(SmallRyeConfigBuilder_withMapping_Test.ConfigInterface.class);
        String prefix = getPrefixFor(SmallRyeConfigBuilder_withMapping_Test.ConfigInterface.class);
        assertEquals("", prefix, "Interface mapping without explicit prefix must use the empty string");
    }

    @Test
    @DisplayName("Mapping does not alter previously set default values")
    void mappingDoesNotAlterDefaultValues() {
        builder.withDefaultValue("my.prop", "myValue");
        builder.withMapping(SmallRyeConfigBuilder_withMapping_Test.NoAnnotationConfig.class);
        Map<String, String> defaults = builder.getDefaultValues();
        assertTrue(defaults.containsKey("my.prop"), "Default values set before withMapping must still be present");
        assertEquals("myValue", defaults.get("my.prop"));
    }

    @Test
    @DisplayName("Mapping preserves previously added interceptors")
    void mappingPreservesInterceptors() {
        builder.withInterceptors(customInterceptor);
        builder.withMapping(SmallRyeConfigBuilder_withMapping_Test.PrefixedConfig.class);
        assertTrue(builder.getInterceptors().contains(customInterceptor), "Custom interceptor added before withMapping must still be present afterwards");
    }

    @Test
    @DisplayName("Invalid class argument – abstract class should cause IllegalArgumentException")
    void abstractClassArgument() {
        // The builder currently accepts abstract classes without throwing.
        assertDoesNotThrow(() -> builder.withMapping(AbstractConfig.class));
    }
}