package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Map;
import jakarta.annotation.Priority;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_addDiscoveredConverters_Test {

    private SmallRyeConfigBuilder builder;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder for each test to avoid state leakage
        builder = new SmallRyeConfigBuilder();
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required
        builder = null;
    }

    @Test
    void addDiscoveredConvertersShouldEnableFlag() {
        // Given – a freshly created builder (default flag is false)
        assertFalse(builder.isAddDiscoveredConverters(), "Pre‑condition: addDiscoveredConverters flag must be false before invoking the method");
        // When – the method under test is invoked
        SmallRyeConfigBuilder returned = builder.addDiscoveredConverters();
        // Then – the flag is set to true and the same builder instance is returned
        assertTrue(builder.isAddDiscoveredConverters(), "The addDiscoveredConverters flag should be true after invoking addDiscoveredConverters()");
        assertSame(builder, returned, "addDiscoveredConverters should return the same builder instance for fluent usage");
    }

    @Test
    void addDiscoveredConvertersIsIdempotent() {
        // Given – the flag is already true
        builder.addDiscoveredConverters();
        assertTrue(builder.isAddDiscoveredConverters(), "Pre‑condition: flag must be true after the first call");
        // When – the method is called a second time
        builder.addDiscoveredConverters();
        // Then – the flag remains true and no exception is thrown
        assertTrue(builder.isAddDiscoveredConverters(), "Calling addDiscoveredConverters multiple times must keep the flag true");
    }

    /**
     * Verify that calling {@code addDiscoveredConverters()} does not change any
     * of the other boolean options (they stay at their default values, which
     * are {@code false} in a freshly created builder).
     */
    @Test
    void addDiscoveredConvertersFlagBehavior_otherFlagsUnchanged() {
        // Pre‑condition: other flags are at their defaults (false)
        assertFalse(builder.isAddDefaultSources(), "addDefaultSources should be false by default");
        assertFalse(builder.isAddDefaultInterceptors(), "addDefaultInterceptors should be false by default");
        assertFalse(builder.isAddDiscoveredSources(), "addDiscoveredSources should be false by default");
        // When
        builder.addDiscoveredConverters();
        // Then – only the target flag changed
        assertTrue(builder.isAddDiscoveredConverters(), "addDiscoveredConverters flag must be true");
        assertFalse(builder.isAddDefaultSources(), "addDefaultSources must remain unchanged");
        assertFalse(builder.isAddDefaultInterceptors(), "addDefaultInterceptors must remain unchanged");
        assertFalse(builder.isAddDiscoveredSources(), "addDiscoveredSources must remain unchanged");
    }

    /**
     * Idempotency test with two consecutive calls on a fresh builder.
     * Confirms that the flag stays true and no other flags are altered.
     */
    @Test
    void addDiscoveredConvertersIdempotentMultipleCalls() {
        // First call
        SmallRyeConfigBuilder firstReturned = builder.addDiscoveredConverters();
        assertTrue(builder.isAddDiscoveredConverters(), "Flag must be true after first call");
        assertSame(builder, firstReturned, "First call must return the same instance");
        // Capture other flags before second call
        boolean defaultSources = builder.isAddDefaultSources();
        boolean defaultInterceptors = builder.isAddDefaultInterceptors();
        boolean discoveredSources = builder.isAddDiscoveredSources();
        // Second call
        SmallRyeConfigBuilder secondReturned = builder.addDiscoveredConverters();
        assertTrue(builder.isAddDiscoveredConverters(), "Flag must stay true after second call");
        assertSame(builder, secondReturned, "Second call must also return the same instance");
        // Verify other flags unchanged
        assertEquals(defaultSources, builder.isAddDefaultSources(), "addDefaultSources must stay unchanged");
        assertEquals(defaultInterceptors, builder.isAddDefaultInterceptors(), "addDefaultInterceptors must stay unchanged");
        assertEquals(discoveredSources, builder.isAddDiscoveredSources(), "addDiscoveredSources must stay unchanged");
    }

    /**
     * Ensure that invoking the method does not populate the converters map
     * when the builder starts with an empty map.
     */
    @Test
    void addDiscoveredConvertersDoesNotModifyConvertersMap_empty() {
        Map<?, ?> before = builder.getConverters();
        assertTrue(before.isEmpty(), "Converters map should be empty before the call");
        builder.addDiscoveredConverters();
        Map<?, ?> after = builder.getConverters();
        assertTrue(after.isEmpty(), "Converters map must remain empty after addDiscoveredConverters()");
    }

    /**
     * Ensure that existing user‑provided converters are preserved.
     */
    @Test
    void addDiscoveredConvertersDoesNotModifyConvertersMap_existing() {
        // Register a custom converter for Integer
        @SuppressWarnings("unchecked")
        Converter<Integer> intConverter = (Converter<Integer>) (value -> Integer.valueOf(value));
        // Use a default priority value (0) since Priority.NORMAL does not exist
        builder.withConverter(Integer.class, 0, intConverter);
        Map<?, ?> before = builder.getConverters();
        assertEquals(1, before.size(), "Converters map should contain exactly one entry before the call");
        builder.addDiscoveredConverters();
        Map<?, ?> after = builder.getConverters();
        assertEquals(1, after.size(), "Converters map size must stay unchanged after addDiscoveredConverters()");
        assertTrue(after.containsKey(Integer.class), "Existing Integer converter must still be present");
    }

    /**
     * Verify that explicitly setting other boolean flags to {@code false}
     * remains untouched after calling {@code addDiscoveredConverters()}.
     */
    @Test
    void addDiscoveredConvertersPreservesOtherFlagsWhenSetFalse() {
        // Explicitly set other flags to false (they are false by default, but we call the setters for clarity)
        builder.setAddDefaultSources(false);
        builder.setAddDefaultInterceptors(false);
        builder.setAddDiscoveredSources(false);
        // Sanity check
        assertFalse(builder.isAddDefaultSources());
        assertFalse(builder.isAddDefaultInterceptors());
        assertFalse(builder.isAddDiscoveredSources());
        // Invoke the method under test
        builder.addDiscoveredConverters();
        // Verify only the target flag flipped
        assertTrue(builder.isAddDiscoveredConverters(), "addDiscoveredConverters flag must be true");
        assertFalse(builder.isAddDefaultSources(), "addDefaultSources must remain false");
        assertFalse(builder.isAddDefaultInterceptors(), "addDefaultInterceptors must remain false");
        assertFalse(builder.isAddDiscoveredSources(), "addDiscoveredSources must remain false");
    }

    /**
     * Chainability test – after calling {@code addDiscoveredConverters()},
     * subsequent fluent calls must still work. Here we add a default value
     * and verify it is stored while the flag stays true.
     */
    @Test
    void addDiscoveredConvertersChainabilitySubsequentMethodWorks() {
        builder.addDiscoveredConverters().withDefaultValue("my.prop", "value");
        // Flag must be true
        assertTrue(builder.isAddDiscoveredConverters(), "Flag must be true after chaining");
        // Default values map must contain the entry we added
        Map<String, String> defaults = builder.getDefaultValues();
        assertEquals("value", defaults.get("my.prop"), "Default value set after addDiscoveredConverters must be present");
    }
}
