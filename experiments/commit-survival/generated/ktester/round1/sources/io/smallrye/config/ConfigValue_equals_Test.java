package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Collections;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.*;
import org.junit.jupiter.params.provider.*;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ConfigValue_equals_Test {

    private ConfigValue.ConfigValueBuilder builder;

    @BeforeEach
    void setupBeforeEach() {
        // Start each test with a fresh builder to avoid cross‑test contamination
        builder = ConfigValue.builder();
    }

    static Stream<Arguments> differentValueProvider() {
        return Stream.of(Arguments.of("Different non‑null values", ConfigValue.builder().withName("app.name").withValue("demo").build(), ConfigValue.builder().withName("app.name").withValue("different").build()), Arguments.of("One null value, the other non‑null", ConfigValue.builder().withName("app.name").withValue(null).build(), ConfigValue.builder().withName("app.name").withValue("notNull").build()));
    }

    static Stream<Arguments> nullNameProvider() {
        ConfigValue cvWithNullName = ConfigValue.builder().withName(null).withValue("demo").build();
        ConfigValue cvWithNonNullName = ConfigValue.builder().withName("app.name").withValue("demo").build();
        ConfigValue cvBothNullName = ConfigValue.builder().withName(null).withValue("demo").build();
        return Stream.of(Arguments.of("Null name vs non‑null name should throw NPE", cvWithNullName, cvWithNonNullName), Arguments.of("Both names null should throw NPE", cvBothNullName, cvBothNullName));
    }

    @Test
    void equalsSameInstance() {
        ConfigValue cv = builder.withName("prop.one").build();
        assertTrue(cv.equals(cv), "Object should be equal to itself");
    }

    @Test
    void equalsNull() {
        ConfigValue cv = builder.withName("prop.one").build();
        assertFalse(cv.equals(null), "Object should not be equal to null");
    }

    @Test
    void equalsDifferentClass() {
        ConfigValue cv = builder.withName("prop.one").build();
        assertFalse(cv.equals("some string"), "Object should not be equal to an instance of another class");
    }

    @Test
    void equalsAllRelevantFieldsEqual() {
        ConfigValue cv1 = builder.withName("my.prop").withValue("val").withRawValue("raw").withProfile("dev").withConfigSourceName("sourceA").withConfigSourceOrdinal(100).withConfigSourcePosition(1).withLineNumber(// lineNumber is *not* part of equals()
        10).build();
        ConfigValue cv2 = ConfigValue.builder().withName("my.prop").withValue("val").withRawValue("raw").withProfile("dev").withConfigSourceName("sourceA").withConfigSourceOrdinal(100).withConfigSourcePosition(1).withLineNumber(// different lineNumber – should still be equal
        99).build();
        assertEquals(cv1, cv2, "ConfigValues with identical relevant fields must be equal");
    }

    @Test
    void equalsDifferentConfigSourceOrdinal() {
        ConfigValue cv1 = builder.withName("my.prop").withConfigSourceOrdinal(100).build();
        ConfigValue cv2 = ConfigValue.builder().withName("my.prop").withConfigSourceOrdinal(200).build();
        assertNotEquals(cv1, cv2, "Different configSourceOrdinal should make objects unequal");
    }

    @Test
    void equalsDifferentConfigSourcePosition() {
        ConfigValue cv1 = builder.withName("my.prop").withConfigSourcePosition(1).build();
        ConfigValue cv2 = ConfigValue.builder().withName("my.prop").withConfigSourcePosition(2).build();
        assertNotEquals(cv1, cv2, "Different configSourcePosition should make objects unequal");
    }

    @Test
    void equalsDifferentProfile() {
        ConfigValue cv1 = builder.withName("my.prop").withProfile("dev").build();
        ConfigValue cv2 = ConfigValue.builder().withName("my.prop").withProfile("prod").build();
        assertNotEquals(cv1, cv2, "Different profile should make objects unequal");
    }

    @Test
    void equalsDifferentConfigSourceName() {
        ConfigValue cv1 = builder.withName("my.prop").withConfigSourceName("srcA").build();
        ConfigValue cv2 = ConfigValue.builder().withName("my.prop").withConfigSourceName("srcB").build();
        assertNotEquals(cv1, cv2, "Different configSourceName should make objects unequal");
    }

    @Test
    void equalsDifferentValue() {
        ConfigValue cv1 = builder.withName("my.prop").withValue("v1").build();
        ConfigValue cv2 = ConfigValue.builder().withName("my.prop").withValue("v2").build();
        assertNotEquals(cv1, cv2, "Different value should make objects unequal");
    }

    @Test
    void equalsDifferentRawValue() {
        ConfigValue cv1 = builder.withName("my.prop").withRawValue("raw1").build();
        ConfigValue cv2 = ConfigValue.builder().withName("my.prop").withRawValue("raw2").build();
        assertNotEquals(cv1, cv2, "Different rawValue should make objects unequal");
    }

    @Test
    void equalsIgnoresLineNumber() {
        ConfigValue cv1 = builder.withName("my.prop").withLineNumber(1).build();
        ConfigValue cv2 = ConfigValue.builder().withName("my.prop").withLineNumber(999).build();
        assertEquals(cv1, cv2, "Line number is not part of equals(), objects should be equal");
    }

    // ---------- Both value null ----------
    @Test
    void equalsBothValueNull() {
        ConfigValue cv1 = ConfigValue.builder().withName("app.name").withValue(null).withRawValue("raw").withProfile("dev").withConfigSourceName("source").withConfigSourceOrdinal(100).withConfigSourcePosition(1).build();
        ConfigValue cv2 = ConfigValue.builder().withName("app.name").withValue(null).withRawValue("raw").withProfile("dev").withConfigSourceName("source").withConfigSourceOrdinal(100).withConfigSourcePosition(1).build();
        assertEquals(cv1, cv2, "Both values null – objects should be equal");
    }

    // ---------- Both rawValue null ----------
    @Test
    void equalsBothRawValueNull() {
        ConfigValue cv1 = ConfigValue.builder().withName("app.name").withValue(// rawValue defaults to null
        "demo").build();
        ConfigValue cv2 = ConfigValue.builder().withName("app.name").withValue("demo").build();
        assertEquals(cv1, cv2, "Both rawValue null – objects should be equal");
    }

    // ---------- Both profile null ----------
    @Test
    void equalsBothProfileNull() {
        ConfigValue cv1 = ConfigValue.builder().withName("app.name").withValue("demo").withRawValue(// profile defaults to null
        "raw").build();
        ConfigValue cv2 = ConfigValue.builder().withName("app.name").withValue("demo").withRawValue("raw").build();
        assertEquals(cv1, cv2, "Both profile null – objects should be equal");
    }

    // ---------- Both configSourceName null ----------
    @Test
    void equalsBothConfigSourceNameNull() {
        ConfigValue cv1 = ConfigValue.builder().withName("app.name").withValue("demo").withRawValue("raw").withProfile("dev").withConfigSourceOrdinal(100).withConfigSourcePosition(// configSourceName defaults to null
        1).build();
        ConfigValue cv2 = ConfigValue.builder().withName("app.name").withValue("demo").withRawValue("raw").withProfile("dev").withConfigSourceOrdinal(100).withConfigSourcePosition(1).build();
        assertEquals(cv1, cv2, "Both configSourceName null – objects should be equal");
    }

    // ---------- Multiple null fields ----------
    @Test
    void equalsMultipleNullFields() {
        ConfigValue cv1 = ConfigValue.builder().withName("app.name").withValue(null).withRawValue(null).withProfile(null).withConfigSourceName(null).withConfigSourceOrdinal(100).withConfigSourcePosition(1).build();
        ConfigValue cv2 = ConfigValue.builder().withName("app.name").withValue(null).withRawValue(null).withProfile(null).withConfigSourceName(null).withConfigSourceOrdinal(100).withConfigSourcePosition(1).build();
        assertEquals(cv1, cv2, "All optional fields null – objects should be equal");
    }

    // ---------- Problems list ignored ----------
    @Test
    void equalsIgnoresProblemsList() {
        ConfigValue cv1 = ConfigValue.builder().withName("app.name").withValue("demo").withRawValue("raw").withProfile("dev").withConfigSourceName("source").withConfigSourceOrdinal(100).withConfigSourcePosition(1).withProblems(Collections.emptyList()).build();
        ConfigValue cv2 = ConfigValue.builder().withName("app.name").withValue("demo").withRawValue("raw").withProfile("dev").withConfigSourceName("source").withConfigSourceOrdinal(100).withConfigSourcePosition(1).withProblems(Collections.singletonList(// The Problem class only has a single‑argument constructor in this version of the library.
        new ConfigValidationException.Problem("msg"))).build();
        assertEquals(cv1, cv2, "Problems list is not part of equals(), objects should be equal");
    }

    // ---------- Profiled name equality ----------
    @Test
    void equalsProfiledNameEquality() {
        ConfigValue cv1 = ConfigValue.builder().withName("%dev.app.name").withValue("demo").withRawValue("raw").withProfile("dev").withConfigSourceName("source").withConfigSourceOrdinal(100).withConfigSourcePosition(1).build();
        ConfigValue cv2 = ConfigValue.builder().withName("%dev.app.name").withValue("demo").withRawValue("raw").withProfile("dev").withConfigSourceName("source").withConfigSourceOrdinal(100).withConfigSourcePosition(1).build();
        assertEquals(cv1, cv2, "Identical profiled names should be equal");
    }

    // ---------- Null name field – expecting NullPointerException ----------
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("nullNameProvider")
    void equalsNullNameThrows(String description, ConfigValue cv1, ConfigValue cv2) {
        assertThrows(NullPointerException.class, () -> cv1.equals(cv2), description);
    }

    // ---------- All fields equal (distinct instances) ----------
    @Test
    void equalsAllFieldsEqualDistinctInstances() {
        ConfigValue cv1 = ConfigValue.builder().withName("app.name").withValue("demo").withRawValue("demo").withProfile("dev").withConfigSourceName("source").withConfigSourceOrdinal(100).withConfigSourcePosition(1).build();
        ConfigValue cv2 = ConfigValue.builder().withName("app.name").withValue("demo").withRawValue("demo").withProfile("dev").withConfigSourceName("source").withConfigSourceOrdinal(100).withConfigSourcePosition(1).build();
        assertEquals(cv1, cv2, "Distinct instances with identical fields must be equal");
    }

    // ---------- Different name ----------
    @Test
    void equalsDifferentName() {
        ConfigValue cv1 = ConfigValue.builder().withName("app.name").withValue("demo").build();
        ConfigValue cv2 = ConfigValue.builder().withName("app.version").withValue("demo").build();
        assertNotEquals(cv1, cv2, "Different name should make objects unequal");
    }
}
