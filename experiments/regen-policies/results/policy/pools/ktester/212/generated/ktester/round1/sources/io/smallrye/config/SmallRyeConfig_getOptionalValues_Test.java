package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.*;
import org.junit.jupiter.params.provider.*;

// <-- static factory method
@ExtendWith(MockitoExtension.class)
class SmallRyeConfig_getOptionalValues_Test {

    /**
     * Dummy class without a registered {@link Converter}.
     */
    static class NoConverter {
    }

    /**
     * Supplies arguments for {@link #normalBehavior(String, String, Class, Optional)}.
     */
    private static Stream<Arguments> normalBehaviorProvider() {
        return Stream.of(// Indexed property with two values
        Arguments.of("Indexed property 'my.prop' with values a,b", "my.prop", String.class, Optional.of(Arrays.asList("a", "b"))), // Single non‑indexed property
        Arguments.of("Single non‑indexed property 'my.single'", "my.single", String.class, Optional.of(Collections.singletonList("value"))), // Missing property
        Arguments.of("Missing property 'missing.prop'", "missing.prop", String.class, Optional.empty()));
    }

    /**
     * Creates a {@link KeyValuesConfigSource} containing the required entries for a given test case.
     * The method recognises the property name and its type to decide which key/value pairs to emit.
     */
//     private static KeyValuesConfigSource buildSourceForProperty(String name, Class<?> type) {
//         // Helper to create a map of key/value pairs.
//         Map<String, String> entries = new LinkedHashMap<>();
//         switch(name) {
//             case "my.prop":
//                 entries.put("my.prop.0", "a");
//                 entries.put("my.prop.1", "b");
//                 break;
//             case "my.single":
//                 entries.put("my.single", "value");
//                 break;
//             case "missing.prop":
//                 // No entries – empty source
//                 break;
//             case "int.list":
//                 entries.put("int.list.0", "10");
//                 entries.put("int.list.1", "20");
//                 entries.put("int.list.2", "30");
//                 break;
//             case "single.int":
//                 entries.put("single.int", "42");
//                 break;
//             case "bool.list":
//                 entries.put("bool.list.0", "true");
//                 entries.put("bool.list.1", "false");
//                 entries.put("bool.list.2", "true");
//                 break;
//             case "color.prop":
//                 entries.put("color.prop.0", "RED");
//                 entries.put("color.prop.1", "GREEN");
//                 break;
//             case "empty.value":
//                 entries.put("empty.value", "");
//                 break;
//             case "gap.list":
//                 entries.put("gap.list.0", "first");
//                 entries.put("gap.list.2", "third");
//                 break;
//             case "unordered.list":
//                 entries.put("unordered.list.2", "two");
//                 entries.put("unordered.list.0", "zero");
//                 entries.put("unordered.list.1", "one");
//                 break;
//             case "bad.int":
//                 entries.put("bad.int", "notANumber");
//                 break;
//             case "bad.bool":
//                 entries.put("bad.bool", "maybe");
//                 break;
//             case "bad.enum":
//                 entries.put("bad.enum", "PURPLE");
//                 break;
//             case "custom.obj":
//                 entries.put("custom.obj", "someValue");
//                 break;
//             default:
//                 // For any other property we simply put the name as a non‑indexed entry.
//                 entries.put(name, "default");
//         }
//         // Convert the map back to a var‑args array.
//         List<String> varArgs = new ArrayList<>();
//         entries.forEach((k, v) -> {
//             varArgs.add(k);
//             varArgs.add(v);
//         });
//         // uses the static factory method of KeyValuesConfigSource
//         return KeyValuesConfigSource.config(varArgs.toArray(new String[0]));
//     }

    @Test
    void getOptionalValuesWhenPropertyExists() {
        // given
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(KeyValuesConfigSource.config("my.list", "1,2,3,4")).build();
        // when
        Optional<List<Integer>> optionalValues = config.getOptionalValues("my.list", Integer.class);
        // then
        assertTrue(optionalValues.isPresent(), "Optional should be present for existing property");
        assertEquals(Arrays.asList(1, 2, 3, 4), optionalValues.get(), "The list returned should contain the converted integer values");
    }

    @Test
    void getOptionalValuesWhenPropertyDoesNotExist() {
        // given
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        // when
        Optional<List<Integer>> optionalValues = config.getOptionalValues("non.existent", Integer.class);
        // then
        assertFalse(optionalValues.isPresent(), "Optional should be empty when property is missing");
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("normalBehaviorProvider")
    void normalBehavior(String description, String propertyName, Class<?> propertyType, Optional<List<?>> expected) {
        // Build a config source that contains the property under test.
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(buildSourceForProperty(propertyName, propertyType)).build();
        // Invoke the method under test.
        @SuppressWarnings("unchecked")
        Optional<List<?>> result = (Optional<List<?>>) config.getOptionalValues(propertyName, propertyType);
        // Verify the outcome.
        assertEquals(expected.isPresent(), result.isPresent(), description + " – presence of Optional does not match");
        expected.ifPresent(exp -> assertEquals(exp, result.get(), description + " – returned list does not match"));
    }

    @Test
    void conversionToIntegerIndexedValues() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(buildSourceForProperty("int.list", Integer.class)).build();
        Optional<List<Integer>> result = config.getOptionalValues("int.list", Integer.class);
        assertTrue(result.isPresent());
        assertEquals(Arrays.asList(10, 20, 30), result.get());
    }

    @Test
    void conversionToIntegerSingleValue() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(buildSourceForProperty("single.int", Integer.class)).build();
        Optional<List<Integer>> result = config.getOptionalValues("single.int", Integer.class);
        assertTrue(result.isPresent());
        assertEquals(Collections.singletonList(42), result.get());
    }

    @Test
    void conversionToBooleanIndexedValues() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(buildSourceForProperty("bool.list", Boolean.class)).build();
        Optional<List<Boolean>> result = config.getOptionalValues("bool.list", Boolean.class);
        assertTrue(result.isPresent());
        assertEquals(Arrays.asList(true, false, true), result.get());
    }

    @Test
    void enumConversion() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(buildSourceForProperty("color.prop", Color.class)).build();
        Optional<List<Color>> result = config.getOptionalValues("color.prop", Color.class);
        assertTrue(result.isPresent());
        assertEquals(Arrays.asList(Color.RED, Color.GREEN), result.get());
    }

    @Test
    void emptyStringValue() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(buildSourceForProperty("empty.value", String.class)).build();
        Optional<List<String>> result = config.getOptionalValues("empty.value", String.class);
        assertTrue(result.isPresent());
        assertEquals(Collections.singletonList(""), result.get());
    }

    @Test
    void nonConsecutiveIndexedProperties() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(buildSourceForProperty("gap.list", String.class)).build();
        Optional<List<String>> result = config.getOptionalValues("gap.list", String.class);
        assertTrue(result.isPresent());
        assertEquals(Arrays.asList("first", "third"), result.get(), "Missing indexes should be ignored, preserving order of present indexes");
    }

    @Test
    void outOfOrderIndexedProperties() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(buildSourceForProperty("unordered.list", String.class)).build();
        Optional<List<String>> result = config.getOptionalValues("unordered.list", String.class);
        assertTrue(result.isPresent());
        assertEquals(Arrays.asList("zero", "one", "two"), result.get(), "Values must be sorted by index before being returned");
    }

    @Test
    void nullPropertyNameThrowsNPE() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        assertThrows(NullPointerException.class, () -> config.getOptionalValues(null, String.class), "Calling with a null property name should raise NullPointerException");
    }

    @Test
    void nullPropertyTypeThrowsNPE() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        assertThrows(NullPointerException.class, () -> config.getOptionalValues("some.prop", null), "Calling with a null property type should raise NullPointerException");
    }

    @Test
    void primitivePropertyTypeThrowsIllegalArgument() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        assertThrows(IllegalArgumentException.class, () -> config.getOptionalValues("int.prop", int.class), "Primitive types are not supported as propertyType");
    }

    @Test
    void missingConverterForCustomTypeThrowsConfigException() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(buildSourceForProperty("custom.obj", NoConverter.class)).build();
        assertThrows(ConfigException.class, () -> config.getOptionalValues("custom.obj", NoConverter.class), "When no converter is registered for the target type a ConfigException must be thrown");
    }

    @Test
    void conversionFailureInvalidIntegerThrowsConfigException() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(buildSourceForProperty("bad.int", Integer.class)).build();
        assertThrows(ConfigException.class, () -> config.getOptionalValues("bad.int", Integer.class), "Invalid integer value should cause ConfigException");
    }

    @Test
    void conversionFailureInvalidBooleanThrowsConfigException() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(buildSourceForProperty("bad.bool", Boolean.class)).build();
        assertThrows(ConfigException.class, () -> config.getOptionalValues("bad.bool", Boolean.class), "Invalid boolean value should cause ConfigException");
    }

    @Test
    void conversionFailureInvalidEnumThrowsConfigException() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(buildSourceForProperty("bad.enum", Color.class)).build();
        assertThrows(ConfigException.class, () -> config.getOptionalValues("bad.enum", Color.class), "Invalid enum constant should cause ConfigException");
    }

    @Test
    void emptyPropertyNameReturnsEmptyOptional() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(buildSourceForProperty("", String.class)).build();
        Optional<List<String>> result = config.getOptionalValues("", String.class);
        assertFalse(result.isPresent(), "Empty property name should yield Optional.empty()");
    }
}