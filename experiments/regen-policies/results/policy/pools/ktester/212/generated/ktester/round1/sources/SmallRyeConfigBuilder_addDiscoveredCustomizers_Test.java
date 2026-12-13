package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_addDiscoveredCustomizers_Test {

    private SmallRyeConfigBuilder builder;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder for each test
        builder = new SmallRyeConfigBuilder();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and avoid accidental reuse
        builder = null;
    }

    /**
     * Helper that directly sets the {@code addDiscoveredCustomizers}
     * private field using reflection.  This replaces the missing
     * {@code setAddDiscoveredCustomizers(boolean)} method.
     */
    private void setAddDiscoveredCustomizers(boolean value) {
        try {
            Field field = SmallRyeConfigBuilder.class.getDeclaredField("addDiscoveredCustomizers");
            field.setAccessible(true);
            field.setBoolean(builder, value);
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException("Unable to set addDiscoveredCustomizers flag via reflection", e);
        }
    }

    @Test
    void addDiscoveredCustomizers_shouldEnableFlagAndReturnBuilderItself() {
        // given: a newly created builder where the flag is false by default
        assertFalse(builder.isAddDiscoveredCustomizers(), "Pre‑condition: addDiscoveredCustomizers flag must be false");
        // when: the method under test is invoked
        SmallRyeConfigBuilder returned = builder.addDiscoveredCustomizers();
        // then: the flag is set to true and the same builder instance is returned
        assertTrue(builder.isAddDiscoveredCustomizers(), "The addDiscoveredCustomizers flag should be true after invocation");
        assertSame(builder, returned, "The method should return the same builder instance for fluent usage");
    }

    @Test
    void addDiscoveredCustomizers_isIdempotentWhenCalledMultipleTimes() {
        // first call
        SmallRyeConfigBuilder first = builder.addDiscoveredCustomizers();
        // second and third calls
        SmallRyeConfigBuilder second = builder.addDiscoveredCustomizers();
        SmallRyeConfigBuilder third = builder.addDiscoveredCustomizers();
        assertAll(() -> assertTrue(builder.isAddDiscoveredCustomizers(), "Flag must stay true after repeated calls"), () -> assertSame(builder, first, "First call should return the original builder"), () -> assertSame(builder, second, "Second call should return the original builder"), () -> assertSame(builder, third, "Third call should return the original builder"));
    }

    @Test
    void addDiscoveredCustomizers_doesNotAffectOtherBooleanFlags() {
        builder.addDiscoveredCustomizers();
        assertAll(() -> assertFalse(builder.isAddDiscoveredConverters(), "isAddDiscoveredConverters should remain false"), () -> assertFalse(builder.isAddDiscoveredInterceptors(), "isAddDiscoveredInterceptors should remain false"), () -> assertFalse(builder.isAddDiscoveredSources(), "isAddDiscoveredSources should remain false"), () -> assertFalse(builder.isAddDiscoveredValidator(), "isAddDiscoveredValidator should remain false"), () -> assertFalse(builder.isAddDefaultInterceptors(), "isAddDefaultInterceptors should remain false"), () -> assertFalse(builder.isAddDefaultSources(), "isAddDefaultSources should remain false"), () -> assertFalse(builder.isAddPropertiesSources(), "isAddPropertiesSources should remain false"), () -> assertFalse(builder.isAddSystemSources(), "isAddSystemSources should remain false"));
    }

    @Test
    void setterFalse_thenAddDiscoveredCustomizers_overridesToTrue() {
        // explicitly set flag to false via reflection
        setAddDiscoveredCustomizers(false);
        assertFalse(builder.isAddDiscoveredCustomizers(), "Flag should be false after explicit setter");
        // invoke the method under test
        SmallRyeConfigBuilder returned = builder.addDiscoveredCustomizers();
        assertAll(() -> assertTrue(builder.isAddDiscoveredCustomizers(), "addDiscoveredCustomizers must set flag to true"), () -> assertSame(builder, returned, "Method must return the original builder instance"));
    }

    @Test
    void setterTrue_thenAddDiscoveredCustomizers_keepsTrue() {
        // explicitly set flag to true via reflection
        setAddDiscoveredCustomizers(true);
        assertTrue(builder.isAddDiscoveredCustomizers(), "Flag should be true after explicit setter");
        // invoke the method under test (should be a no‑op regarding the flag)
        SmallRyeConfigBuilder returned = builder.addDiscoveredCustomizers();
        assertAll(() -> assertTrue(builder.isAddDiscoveredCustomizers(), "Flag must stay true after calling addDiscoveredCustomizers"), () -> assertSame(builder, returned, "Method must still return the original builder"));
    }

    @Test
    void fluentChain_addDiscoveredCustomizers_thenAddDefaultSources() {
        // chain the calls
        SmallRyeConfigBuilder chained = builder.addDiscoveredCustomizers().addDefaultSources();
        assertAll(() -> assertSame(builder, chained, "Fluent chain must return the original builder instance"), () -> assertTrue(builder.isAddDiscoveredCustomizers(), "addDiscoveredCustomizers flag must be true after chain"), () -> assertTrue(builder.isAddDefaultSources(), "addDefaultSources flag must be true after chain"), () -> assertFalse(builder.isAddDefaultInterceptors(), "Other flags must remain false"));
    }

    @Test
    void fluentChain_addDefaultSources_thenAddDiscoveredCustomizers() {
        // reverse order
        SmallRyeConfigBuilder chained = builder.addDefaultSources().addDiscoveredCustomizers();
        assertAll(() -> assertSame(builder, chained, "Fluent chain must return the original builder instance"), () -> assertTrue(builder.isAddDefaultSources(), "addDefaultSources flag must be true after chain"), () -> assertTrue(builder.isAddDiscoveredCustomizers(), "addDiscoveredCustomizers flag must be true after chain"));
    }

    @Test
    void repeatedCallsMaintainReferenceEquality() {
        SmallRyeConfigBuilder first = builder.addDiscoveredCustomizers();
        SmallRyeConfigBuilder second = builder.addDiscoveredCustomizers().addDiscoveredCustomizers().addDiscoveredCustomizers();
        assertAll(() -> assertSame(builder, first, "First call returns original builder"), () -> assertSame(builder, second, "Subsequent chained calls return original builder"), () -> assertTrue(builder.isAddDiscoveredCustomizers(), "Flag must be true after many invocations"));
    }
}
