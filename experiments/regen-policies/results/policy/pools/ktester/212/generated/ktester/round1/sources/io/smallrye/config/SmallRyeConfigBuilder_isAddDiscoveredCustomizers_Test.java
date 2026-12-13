package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_isAddDiscoveredCustomizers_Test {

    private SmallRyeConfigBuilder builder;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder for each test
        builder = new SmallRyeConfigBuilder();
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required
        builder = null;
    }

    /**
     * Helper that uses reflection to set the private {@code addDiscoveredCustomizers} field.
     *
     * @param builder the builder whose flag should be changed
     * @param value   the value to set
     */
    private static void setAddDiscoveredCustomizers(SmallRyeConfigBuilder builder, boolean value) {
        try {
            Field field = SmallRyeConfigBuilder.class.getDeclaredField("addDiscoveredCustomizers");
            field.setAccessible(true);
            field.setBoolean(builder, value);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            throw new RuntimeException("Unable to set addDiscoveredCustomizers via reflection", e);
        }
    }

    @Test
    void isAddDiscoveredCustomizers_defaultIsFalse() {
        // given – a newly created builder (handled in @BeforeEach)
        // when
        boolean result = builder.isAddDiscoveredCustomizers();
        // then
        assertFalse(result, "addDiscoveredCustomizers should be false by default");
    }

    @Test
    void isAddDiscoveredCustomizers_afterCallingAddDiscoveredCustomizers_isTrue() {
        // given – a newly created builder (handled in @BeforeEach)
        // when
        // this method is expected to enable the flag
        builder.addDiscoveredCustomizers();
        boolean result = builder.isAddDiscoveredCustomizers();
        // then
        assertTrue(result, "addDiscoveredCustomizers should be true after invoking addDiscoveredCustomizers()");
    }

    @Test
    void setAddDiscoveredCustomizers_true_makesGetterReturnTrue() {
        // given – builder with default flag (false)
        // when
        setAddDiscoveredCustomizers(builder, true);
        boolean result = builder.isAddDiscoveredCustomizers();
        // then
        assertTrue(result, "Setter should turn the flag true");
    }

    @Test
    void setAddDiscoveredCustomizers_falseAfterTrue_returnsFalse() {
        // given – flag set to true first
        setAddDiscoveredCustomizers(builder, true);
        assertTrue(builder.isAddDiscoveredCustomizers(), "Pre‑condition: flag must be true");
        // when
        setAddDiscoveredCustomizers(builder, false);
        boolean result = builder.isAddDiscoveredCustomizers();
        // then
        assertFalse(result, "Setter should be able to turn the flag back to false");
    }

    @Test
    void addDiscoveredCustomizers_isIdempotent() {
        // given – flag initially false
        assertFalse(builder.isAddDiscoveredCustomizers(), "Pre‑condition: default flag is false");
        // when – invoke the method twice
        builder.addDiscoveredCustomizers();
        builder.addDiscoveredCustomizers();
        boolean result = builder.isAddDiscoveredCustomizers();
        // then
        assertTrue(result, "Calling addDiscoveredCustomizers() multiple times must keep the flag true");
    }

    @Test
    void setAddDiscoveredCustomizers_true_thenAddDiscoveredCustomizers_staysTrue() {
        // given – flag set to true via reflection
        setAddDiscoveredCustomizers(builder, true);
        assertTrue(builder.isAddDiscoveredCustomizers(), "Pre‑condition: flag must be true");
        // when – call the convenience method
        builder.addDiscoveredCustomizers();
        boolean result = builder.isAddDiscoveredCustomizers();
        // then
        assertTrue(result, "Flag should remain true after addDiscoveredCustomizers() when already true");
    }

    @Test
    void setAddDiscoveredCustomizers_false_thenAddDiscoveredCustomizers_becomesTrue() {
        // given – explicitly set flag to false (even though default is false)
        setAddDiscoveredCustomizers(builder, false);
        assertFalse(builder.isAddDiscoveredCustomizers(), "Pre‑condition: flag must be false");
        // when – call the convenience method
        builder.addDiscoveredCustomizers();
        boolean result = builder.isAddDiscoveredCustomizers();
        // then
        assertTrue(result, "Calling addDiscoveredCustomizers() after setting false must turn the flag true");
    }
}
