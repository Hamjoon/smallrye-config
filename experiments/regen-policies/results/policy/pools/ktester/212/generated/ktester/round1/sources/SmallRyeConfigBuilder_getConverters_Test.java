package io.smallrye.config;

import java.lang.reflect.Type;
import java.util.Map;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_getConverters_Test {

    private SmallRyeConfigBuilder builder;

    @Mock
    private Converter<String> mockStringConverter;

    @Mock
    private Converter<Integer> mockIntegerConverter;

    @Mock
    private Converter<Integer> mockIntegerConverterLow;

    @Mock
    private Converter<Integer> mockIntegerConverterHigh;

    @Mock
    private Converter<Boolean> mockBooleanConverter;

    @Mock
    private Converter<Integer> // used for primitive int.class
    mockIntConverter;

    @BeforeEach
    void setupBeforeEach() {
        builder = new SmallRyeConfigBuilder();
    }

    @Test
    void getConverters_ShouldReturnEmptyMapWhenBuilderIsNew() {
        Map<Type, ?> converters = builder.getConverters();
        assertNotNull(converters, "The converters map must not be null");
        assertTrue(converters.isEmpty(), "A freshly created builder should have no converters");
    }

    @Test
    void getConverters_ShouldContainAddedConverter() {
        // Add a converter for String.class
        builder.withConverter(String.class, 100, mockStringConverter);
        Map<Type, ?> converters = builder.getConverters();
        assertEquals(1, converters.size(), "Converters map should contain exactly one entry");
        assertTrue(converters.containsKey(String.class), "Converters map should contain the String type key");
    }

    @Test
    void getConverters_ShouldReturnLiveMapThatReflectsMutations() {
        // Add a converter for Integer.class
        builder.withConverter(Integer.class, 200, mockIntegerConverterLow);
        Map<Type, ?> converters = builder.getConverters();
        assertEquals(1, converters.size(), "Converters map should initially contain one entry");
        // Remove the entry via the returned map
        converters.remove(Integer.class);
        // The builder's view of the map must now be empty
        assertTrue(builder.getConverters().isEmpty(), "After removal, the builder should have no converters");
    }

    @Test
    void getConverters_ShouldContainTwoEntriesAfterWithConverters() {
        // Register two converters via the var‑args API
        builder.withConverters(new Converter<?>[] { mockIntegerConverterLow, mockBooleanConverter });
        Map<Type, ?> converters = builder.getConverters();
        assertEquals(2, converters.size(), "Map should contain two entries after withConverters");
        assertTrue(converters.containsKey(Integer.class), "Map should contain Integer.class key");
        assertTrue(converters.containsKey(Boolean.class), "Map should contain Boolean.class key");
    }

    @Test
    void getConverters_HigherPriorityReplacesLower() throws Exception {
        // Register a low‑priority converter first
        builder.withConverter(Integer.class, 100, mockIntegerConverterLow);
        // Register a higher‑priority converter for the same type
        builder.withConverter(Integer.class, 200, mockIntegerConverterHigh);
        Map<Type, ?> converters = builder.getConverters();
        assertEquals(1, converters.size(), "Only one entry should exist for Integer.class");
        Object entry = converters.get(Integer.class);
        // Use reflection to inspect the private ConverterWithPriority holder
        Class<?> holderClass = Class.forName("io.smallrye.config.SmallRyeConfigBuilder$ConverterWithPriority");
        Field priorityField = holderClass.getDeclaredField("priority");
        priorityField.setAccessible(true);
        int storedPriority = (int) priorityField.get(entry);
        assertEquals(200, storedPriority, "Stored priority must be the higher (200) value");
    }

    @Test
    void getConverters_LowerPriorityDoesNotReplaceHigher() throws Exception {
        // Register a higher‑priority converter first
        builder.withConverter(Integer.class, 200, mockIntegerConverterHigh);
        // Attempt to register a lower‑priority converter for the same type
        builder.withConverter(Integer.class, 100, mockIntegerConverterLow);
        Map<Type, ?> converters = builder.getConverters();
        assertEquals(1, converters.size(), "Only one entry should exist for Integer.class");
        Object entry = converters.get(Integer.class);
        Class<?> holderClass = Class.forName("io.smallrye.config.SmallRyeConfigBuilder$ConverterWithPriority");
        Field priorityField = holderClass.getDeclaredField("priority");
        priorityField.setAccessible(true);
        int storedPriority = (int) priorityField.get(entry);
        assertEquals(200, storedPriority, "Stored priority must remain the higher (200) value");
    }

    @Test
    void getConverters_StaticAddConverterAddsEntryWithExactPriority() throws Exception {
        Map<Type, ?> map = builder.getConverters();
        // Directly invoke the package‑private static helper (cast to raw Map to match the expected signature)
        SmallRyeConfigBuilder.addConverter(String.class, 150, mockStringConverter, (Map) map);
        assertTrue(map.containsKey(String.class), "Map must contain the String.class key added via addConverter");
        Object entry = map.get(String.class);
        Class<?> holderClass = Class.forName("io.smallrye.config.SmallRyeConfigBuilder$ConverterWithPriority");
        Field priorityField = holderClass.getDeclaredField("priority");
        priorityField.setAccessible(true);
        int storedPriority = (int) priorityField.get(entry);
        assertEquals(150, storedPriority, "Stored priority must match the supplied value (150)");
    }

    @Test
    void getConverters_ModificationsViaReturnedMapAreLive() {
        builder.withConverter(Boolean.class, 100, mockBooleanConverter);
        Map<Type, ?> map = builder.getConverters();
        // Clear the map through the live reference
        map.clear();
        assertTrue(builder.getConverters().isEmpty(), "Clearing the returned map must empty the builder's converters");
    }

    @Test
    void getConverters_ShouldAcceptPrimitiveTypeKey() {
        // Register a converter for the primitive int type
        builder.withConverter(int.class, 100, mockIntConverter);
        Map<Type, ?> converters = builder.getConverters();
        assertTrue(converters.containsKey(int.class), "Map must contain the primitive int.class key");
    }

    @Test
    void withConverter_NullType_ThrowsNPE() {
        assertThrows(NullPointerException.class, () -> builder.withConverter(null, 100, mockStringConverter), "withConverter should reject a null type");
    }

    @Test
    void withConverter_NullConverter_ThrowsNPE() {
        assertThrows(NullPointerException.class, () -> builder.withConverter(Integer.class, 100, null), "withConverter should reject a null converter");
    }

    @Test
    void withConverter_NegativePriority_ThrowsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> builder.withConverter(String.class, -1, mockStringConverter), "withConverter should reject a negative priority");
    }

    @Test
    void withConverters_NullArray_ThrowsNPE() {
        assertThrows(NullPointerException.class, () -> builder.withConverters(null), "withConverters should reject a null array");
    }

    @Test
    void withConverters_ArrayContainsNull_ThrowsNPE() {
        assertThrows(NullPointerException.class, () -> builder.withConverters(new Converter<?>[] { mockStringConverter, null }), "withConverters should reject an array containing a null element");
    }

    @Test
    void staticAddConverter_NullMap_ThrowsNPE() {
        assertThrows(NullPointerException.class, () -> SmallRyeConfigBuilder.addConverter(String.class, 100, mockStringConverter, null), "addConverter should reject a null target map");
    }

    @Test
    void staticAddConverter_NullType_ThrowsNPE() {
        assertThrows(NullPointerException.class, () -> SmallRyeConfigBuilder.addConverter(null, 100, mockStringConverter, builder.getConverters()), "addConverter should reject a null type argument");
    }

    @Test
    void staticAddConverter_NullConverter_ThrowsNPE() {
        assertThrows(NullPointerException.class, () -> SmallRyeConfigBuilder.addConverter(Integer.class, 100, null, builder.getConverters()), "addConverter should reject a null converter argument");
    }
}
