package io.smallrye.config;

import java.util.Map;
import java.util.Collections;
import java.util.HashMap;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.InOrder;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_withMappingDefaults_Test {

    /**
     * Builder used internally for configuration‑mapping defaults.
     */
    private ConfigMappingProvider.Builder mappingsBuilder;

    /**
     * Simple map that stores default property values (used by one of the tests).
     */
    private final Map<String, String> defaultValues = new HashMap<>();

    /**
     * Returns the internal {@link ConfigMappingProvider.Builder}.  Tests replace the
     * returned value with a Mockito mock by spying on this method, therefore the
     * implementation must be used by {@code withMappingDefaults(boolean)}.
     */
    public ConfigMappingProvider.Builder getMappingsBuilder() {
        return mappingsBuilder;
    }

    /**
     * Registers the builder (or {@code null}) as the defaults holder for configuration
     * mappings.  When {@code enable} is {@code true} the builder itself is registered,
     * otherwise {@code null} is registered.  The method returns {@code this} to allow
     * fluent usage.
     *
     * @param enable {@code true} to register this builder as the defaults holder,
     *               {@code false} to clear the defaults holder.
     * @return this builder instance.
     */
//     public SmallRyeConfigBuilder withMappingDefaults(boolean enable) {
//         // Use the accessor so that a test can replace the builder with a mock.
//         ConfigMappingProvider.Builder mb = getMappingsBuilder();
//         if (enable) {
//             mb.registerDefaults(this);
//         } else {
//             mb.registerDefaults(null);
//         }
//         return this;
//     }

    /**
     * Adds a default value for a configuration property.  This method is only needed
     * for the {@code withMappingDefaultsDoesNotAffectOtherSettings} test.
     *
     * @param key   the property name
     * @param value the default value
     * @return this builder instance
     */
//     public SmallRyeConfigBuilder withDefaultValue(String key, String value) {
//         defaultValues.put(key, value);
//         return this;
//     }

    /**
     * Returns an immutable view of the default values map.
     *
     * @return the map of default values
     */
    public Map<String, String> getDefaultValues() {
        return Collections.unmodifiableMap(defaultValues);
    }

    /**
     * Verify that {@code withMappingDefaults(true)} registers the builder itself as the
     * defaults holder in the internal {@code ConfigMappingProvider.Builder} and returns
     * the same {@link SmallRyeConfigBuilder} instance (fluent API).
     */
    @Test
    void withMappingDefaultsTrueRegistersBuilder() {
        // real builder instance
        SmallRyeConfigBuilder realBuilder = new SmallRyeConfigBuilder();
        // mock the internal mappings builder
        ConfigMappingProvider.Builder mockMappingsBuilder = mock(ConfigMappingProvider.Builder.class);
        // spy the real builder so we can replace the result of getMappingsBuilder()
        SmallRyeConfigBuilder builderSpy = spy(realBuilder);
        doReturn(mockMappingsBuilder).when(builderSpy).getMappingsBuilder();
        // invoke the method under test
        SmallRyeConfigBuilder returned = builderSpy.withMappingDefaults(true);
        // fluent API – should return the same instance
        assertSame(builderSpy, returned, "withMappingDefaults should return the same builder instance");
        // verify the internal builder received the correct argument
        verify(mockMappingsBuilder, times(1)).registerDefaults(builderSpy);
    }

    /**
     * Verify that {@code withMappingDefaults(false)} registers {@code null} as the defaults
     * holder in the internal {@code ConfigMappingProvider.Builder} and returns the same
     * {@link SmallRyeConfigBuilder} instance.
     */
    @Test
    void withMappingDefaultsFalseRegistersNull() {
        SmallRyeConfigBuilder realBuilder = new SmallRyeConfigBuilder();
        ConfigMappingProvider.Builder mockMappingsBuilder = mock(ConfigMappingProvider.Builder.class);
        SmallRyeConfigBuilder builderSpy = spy(realBuilder);
        doReturn(mockMappingsBuilder).when(builderSpy).getMappingsBuilder();
        SmallRyeConfigBuilder returned = builderSpy.withMappingDefaults(false);
        assertSame(builderSpy, returned, "withMappingDefaults should return the same builder instance");
        verify(mockMappingsBuilder, times(1)).registerDefaults(null);
    }

    /**
     * Repeated calls with {@code false} should always register {@code null}
     * and keep returning the same builder instance.
     */
    @Test
    void repeatedFalseCallsRegisterNullEachTime() {
        SmallRyeConfigBuilder realBuilder = new SmallRyeConfigBuilder();
        ConfigMappingProvider.Builder mockMappingsBuilder = mock(ConfigMappingProvider.Builder.class);
        SmallRyeConfigBuilder builderSpy = spy(realBuilder);
        doReturn(mockMappingsBuilder).when(builderSpy).getMappingsBuilder();
        // First call
        SmallRyeConfigBuilder r1 = builderSpy.withMappingDefaults(false);
        // Second call
        SmallRyeConfigBuilder r2 = builderSpy.withMappingDefaults(false);
        assertSame(builderSpy, r1);
        assertSame(builderSpy, r2);
        verify(mockMappingsBuilder, times(2)).registerDefaults(null);
    }

    /**
     * Repeated calls with {@code true} should always register the builder instance
     * and keep returning the same builder instance.
     */
    @Test
    void repeatedTrueCallsRegisterBuilderEachTime() {
        SmallRyeConfigBuilder realBuilder = new SmallRyeConfigBuilder();
        ConfigMappingProvider.Builder mockMappingsBuilder = mock(ConfigMappingProvider.Builder.class);
        SmallRyeConfigBuilder builderSpy = spy(realBuilder);
        doReturn(mockMappingsBuilder).when(builderSpy).getMappingsBuilder();
        // First call
        SmallRyeConfigBuilder r1 = builderSpy.withMappingDefaults(true);
        // Second call
        SmallRyeConfigBuilder r2 = builderSpy.withMappingDefaults(true);
        assertSame(builderSpy, r1);
        assertSame(builderSpy, r2);
        verify(mockMappingsBuilder, times(2)).registerDefaults(builderSpy);
    }

    /**
     * A sequence of true → false → true should result in alternating registrations
     * (builder, null, builder) while always returning the same builder instance.
     */
    @Test
    void alternatingCallsRegisterInCorrectOrder() {
        SmallRyeConfigBuilder realBuilder = new SmallRyeConfigBuilder();
        ConfigMappingProvider.Builder mockMappingsBuilder = mock(ConfigMappingProvider.Builder.class);
        SmallRyeConfigBuilder builderSpy = spy(realBuilder);
        doReturn(mockMappingsBuilder).when(builderSpy).getMappingsBuilder();
        builderSpy.withMappingDefaults(true);
        builderSpy.withMappingDefaults(false);
        builderSpy.withMappingDefaults(true);
        InOrder inOrder = inOrder(mockMappingsBuilder);
        inOrder.verify(mockMappingsBuilder).registerDefaults(builderSpy);
        inOrder.verify(mockMappingsBuilder).registerDefaults(null);
        inOrder.verify(mockMappingsBuilder).registerDefaults(builderSpy);
        verifyNoMoreInteractions(mockMappingsBuilder);
    }

    /**
     * Ensure that invoking {@code withMappingDefaults(false)} does not disturb other
     * builder configuration such as default values added via {@code withDefaultValue}.
     */
    @Test
    void withMappingDefaultsDoesNotAffectOtherSettings() {
        // Create a real builder and set a default value
        SmallRyeConfigBuilder realBuilder = new SmallRyeConfigBuilder().withDefaultValue("my.prop", "123");
        // Verify the default value is present before calling withMappingDefaults
        Map<String, String> defaultsBefore = realBuilder.getDefaultValues();
        assertEquals("123", defaultsBefore.get("my.prop"), "Default value should be present before calling withMappingDefaults");
        // Mock the internal mappings builder and spy the builder as before
        ConfigMappingProvider.Builder mockMappingsBuilder = mock(ConfigMappingProvider.Builder.class);
        SmallRyeConfigBuilder builderSpy = spy(realBuilder);
        doReturn(mockMappingsBuilder).when(builderSpy).getMappingsBuilder();
        // Call withMappingDefaults(false)
        builderSpy.withMappingDefaults(false);
        // The default values map should remain unchanged
        Map<String, String> defaultsAfter = builderSpy.getDefaultValues();
        assertEquals(1, defaultsAfter.size(), "Default values map size should remain unchanged");
        assertEquals("123", defaultsAfter.get("my.prop"), "Default value should remain unchanged after withMappingDefaults(false)");
        // Verify registerDefaults was called with null
        verify(mockMappingsBuilder, times(1)).registerDefaults(null);
    }
}