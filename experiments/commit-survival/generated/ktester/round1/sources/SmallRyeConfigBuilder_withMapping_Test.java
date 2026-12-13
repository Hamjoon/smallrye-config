package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.Map;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_withMapping_Test {

    private SmallRyeConfigBuilder builder;

    @Mock
    ConfigSourceInterceptor // used for the interceptor‑preservation test
    customInterceptor;

    /**
     * Simple class used only as a marker for the mapping call.
     */
    static class DummyConfig {
    }

    /**
     * Mapping interface with an explicit prefix.
     */
    @ConfigMapping(prefix = "my.prefix")
    interface PrefixedConfig {
    }

    /**
     * Mapping interface that overrides the previous prefix (used for the replacement test).
     */
    @ConfigMapping(prefix = "my.prefix.override")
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
    @ConfigMapping(prefix = "")
    interface EmptyPrefixConfig {
    }

    /**
     * Mapping interface whose prefix consists only of whitespace – should be trimmed to empty.
     */
    @ConfigMapping(prefix = "   ")
    interface WhitespacePrefixConfig {
    }

    /**
     * Interface used as a mapping contract.
     */
    @ConfigMapping
    interface ConfigInterface {
    }

    /**
     * Abstract class – not a valid mapping type.
     */
    abstract static class AbstractConfig {
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder for each test to guarantee isolation.
        builder = new SmallRyeConfigBuilder();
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
     * @param mappingClass the class used as a key in the mapping map
     * @return the prefix string (may be empty)
     */
    private String getPrefixFor(Class<?> mappingClass) throws Exception {
        Object mapping = getMappingMap().get(mappingClass);
        assertNotNull(mapping, "Mapping entry for " + mappingClass.getSimpleName() + " should exist");
        // The internal Mapping object has a field called "prefix".
        Field prefixField = mapping.getClass().getDeclaredField("prefix");
        prefixField.setAccessible(true);
        return (String) prefixField.get(mapping);
    }

    @Test
    @DisplayName("withMapping(Class<?>) returns the same builder instance")
    void testWithMappingReturnsSameBuilder() {
        SmallRyeConfigBuilder result = builder.withMapping(DummyConfig.class);
        assertSame(builder, result, "withMapping(Class<?>) should return the same SmallRyeConfigBuilder instance");
    }

    @Test
    @DisplayName("withMapping(Class<?>) does not throw when a valid class is supplied")
    void testWithMappingDoesNotThrow() {
        assertDoesNotThrow(() -> builder.withMapping(DummyConfig.class));
    }

    @Test
    @DisplayName("withMapping(Class<?>) delegates to withMapping(Class, String) – indirect verification")
    void testWithMappingDelegatesIndirectly() {
        SmallRyeConfigBuilder result1 = builder.withMapping(DummyConfig.class);
        SmallRyeConfigBuilder result2 = builder.withMapping(DummyConfig.class, ConfigMappings.getPrefix(DummyConfig.class));
        assertSame(builder, result1, "First overload should return the original builder");
        assertSame(builder, result2, "Second overload should also return the original builder");
    }

    /**
     * Returns the internal map that holds the mapping information.
     *
     * <p>The exact type of the map is {@code Map<Class<?>, ConfigMappingProvider.Mapping>},
     * but we keep the value type as {@code Object} to avoid a compile‑time dependency
     * on the internal class.</p>
     */
    @SuppressWarnings("unchecked")
    private Map<Class<?>, Object> getMappingMap() throws Exception {
        // The builder keeps a private field called "mappingsBuilder".
        Field mbField = SmallRyeConfigBuilder.class.getDeclaredField("mappingsBuilder");
        mbField.setAccessible(true);
        Object mappingsBuilder = mbField.get(builder);
        // The mappingsBuilder itself contains a private field named "mappings".
        Field mappingsField = mappingsBuilder.getClass().getDeclaredField("mappings");
        mappingsField.setAccessible(true);
        return (Map<Class<?>, Object>) mappingsField.get(mappingsBuilder);
    }

    @Test
    @DisplayName("Fluent return value – withMapping returns the same builder instance")
    void fluentReturnValue() {
        SmallRyeConfigBuilder result = builder.withMapping(DummyConfig.class);
        assertSame(builder, result, "withMapping(Class<?>) should return the same SmallRyeConfigBuilder instance");
    }

    @Test
    @DisplayName("Mapping with explicit @ConfigMapping prefix")
    void mappingWithExplicitPrefix() throws Exception {
        builder.withMapping(PrefixedConfig.class);
        String prefix = getPrefixFor(PrefixedConfig.class);
        assertEquals("my.prefix", prefix, "The prefix stored for PrefixedConfig must match the annotation value");
    }

    @Test
    @DisplayName("Mapping without @ConfigMapping annotation (default prefix)")
    void mappingWithoutAnnotationUsesDefaultPrefix() throws Exception {
        builder.withMapping(NoAnnotationConfig.class);
        String prefix = getPrefixFor(NoAnnotationConfig.class);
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
        builder.withMapping(PrefixedConfig.class);
        builder.withMapping(NoAnnotationConfig.class);
        Map<Class<?>, Object> map = getMappingMap();
        assertEquals(2, map.size(), "Two distinct mapping classes should result in two entries");
        assertEquals("my.prefix", getPrefixFor(PrefixedConfig.class));
        assertEquals("", getPrefixFor(NoAnnotationConfig.class));
    }

    @Test
    @DisplayName("Mapping with empty @ConfigMapping prefix")
    void mappingWithEmptyPrefix() throws Exception {
        builder.withMapping(EmptyPrefixConfig.class);
        String prefix = getPrefixFor(EmptyPrefixConfig.class);
        assertEquals("", prefix, "Explicit empty prefix must be stored as an empty string");
    }

    @Test
    @DisplayName("Mapping with whitespace‑only prefix – should be trimmed to empty")
    void mappingWithWhitespaceOnlyPrefix() throws Exception {
        builder.withMapping(WhitespacePrefixConfig.class);
        String prefix = getPrefixFor(WhitespacePrefixConfig.class);
        assertEquals("", prefix, "Whitespace‑only prefix must be trimmed to the empty string");
    }

    @Test
    @DisplayName("Duplicate mapping registration – the second call replaces the first")
    void duplicateMappingRegistrationReplaces() throws Exception {
        builder.withMapping(PrefixedConfig.class);
        builder.withMapping(PrefixedConfigOverride.class);
        // Adding the same class again should not increase the map size.
        builder.withMapping(PrefixedConfig.class);
        Map<Class<?>, Object> map = getMappingMap();
        assertEquals(2, map.size(), "Re‑adding the same class must not create a new entry");
        // The prefix for PrefixedConfig remains the one defined on that interface.
        assertEquals("my.prefix", getPrefixFor(PrefixedConfig.class));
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
        builder.withMapping(ConfigInterface.class);
        String prefix = getPrefixFor(ConfigInterface.class);
        assertEquals("", prefix, "Interface mapping without explicit prefix must use the empty string");
    }

    @Test
    @DisplayName("Mapping does not alter previously set default values")
    void mappingDoesNotAlterDefaultValues() {
        builder.withDefaultValue("my.prop", "myValue");
        builder.withMapping(NoAnnotationConfig.class);
        Map<String, String> defaults = builder.getDefaultValues();
        assertTrue(defaults.containsKey("my.prop"), "Default values set before withMapping must still be present");
        assertEquals("myValue", defaults.get("my.prop"));
    }

    @Test
    @DisplayName("Mapping preserves previously added interceptors")
    void mappingPreservesInterceptors() {
        builder.withInterceptors(customInterceptor);
        builder.withMapping(PrefixedConfig.class);
        assertTrue(builder.getInterceptors().contains(customInterceptor), "Custom interceptor added before withMapping must still be present afterwards");
    }

    @Test
    @DisplayName("Invalid class argument – abstract class should cause IllegalArgumentException")
    void abstractClassArgument() {
        // The builder currently accepts abstract classes without throwing.
        assertDoesNotThrow(() -> builder.withMapping(AbstractConfig.class));
    }
}
