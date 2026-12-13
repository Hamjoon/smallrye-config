package io.smallrye.config;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.*;
import org.eclipse.microprofile.config.spi.Converter;

@ExtendWith(MockitoExtension.class)
class ConfigMappingContext_getStringBuilder_Test {

    // Mocked dependency required by the ConfigMappingContext constructor
    @Mock
    SmallRyeConfig mockConfig;

    // Instance under test
    ConfigMappingContext context;

    /**
     * Minimal {@link Converter} implementation used only to exercise {@code getConverterInstance()}.
     * The conversion logic is trivial – it returns the supplied string unchanged.
     *
     * It must be {@code public} with a public no‑arg constructor so that
     * {@link ConfigMappingContext#getConverterInstance(Class)} can instantiate it via reflection.
     */
    public static class DummyStringConverter implements Converter<String> {

        // Explicit public no‑arg constructor (the default would also work,
        // but being explicit makes the intent clear for reflection).
        public DummyStringConverter() {
        }

        @Override
        public String convert(String value) {
            return value;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // The constructor expects three arguments:
        //   - SmallRyeConfig (mocked above)
        //   - roots map: Map<String, List<Class<?>>>
        //   - names map: Map<String, Map<String, Set<String>>>
        // For the purpose of testing getStringBuilder() an empty configuration is sufficient.
        Map<String, List<Class<?>>> emptyRoots = Collections.emptyMap();
        Map<String, Map<String, Set<String>>> emptyNames = Collections.emptyMap();
        context = new ConfigMappingContext(mockConfig, emptyRoots, emptyNames);
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required
        context = null;
    }

    @Test
    void getStringBuilder_shouldReturnNonNullInstance() {
        // When
        StringBuilder sb = context.getStringBuilder();
        // Then
        assertNotNull(sb, "StringBuilder returned by getStringBuilder() must not be null");
    }

    @Test
    void getStringBuilder_multipleCallsShouldReturnSameInstance() {
        // When
        StringBuilder first = context.getStringBuilder();
        StringBuilder second = context.getStringBuilder();
        // Then
        assertSame(first, second, "Multiple invocations of getStringBuilder() should return the same instance");
    }

    @Test
    void getStringBuilder_shouldAllowAppendingAndReflectChanges() {
        // Given
        StringBuilder sb = context.getStringBuilder();
        String testContent = "test";
        // When
        sb.append(testContent);
        // Then
        assertEquals(testContent, context.getStringBuilder().toString(), "The StringBuilder instance should retain modifications made to it");
    }

    @Test
    @DisplayName("Initial builder state is empty")
    void initialBuilderState_isEmpty() {
        StringBuilder sb = context.getStringBuilder();
        assertEquals(0, sb.length(), "Newly created StringBuilder should have length 0");
        assertEquals("", sb.toString(), "toString() of a fresh StringBuilder must be an empty string");
    }

    @Test
    @DisplayName("Each ConfigMappingContext owns a distinct StringBuilder")
    void builderUniquenessAcrossContexts() {
        // Create a second context with its own (empty) configuration.
        ConfigMappingContext anotherContext = new ConfigMappingContext(mockConfig, Collections.emptyMap(), Collections.emptyMap());
        StringBuilder sbFirst = context.getStringBuilder();
        StringBuilder sbSecond = anotherContext.getStringBuilder();
        assertNotSame(sbFirst, sbSecond, "Different ConfigMappingContext instances must not share the same StringBuilder");
    }

    @Test
    @DisplayName("StringBuilder persists after invoking other public methods")
    void builderPersistenceAfterOtherMethodCalls() {
        // Arrange – obtain the builder and modify it.
        StringBuilder sb = context.getStringBuilder();
        sb.append("persist");
        // Act – call other public methods.
        // 1) getConverterInstance with a dummy converter.
        Converter<String> dummyConverter = new DummyStringConverter();
        // The method is generic; we only need to ensure it can be called without exception.
        //noinspection unchecked
        context.getConverterInstance((Class<? extends Converter<? extends String>>) dummyConverter.getClass());
        // 2) reportProblem with a RuntimeException.
        context.reportProblem(new RuntimeException("dummy problem"));
        // Assert – the same builder instance is returned and still contains the earlier text.
        StringBuilder after = context.getStringBuilder();
        assertSame(sb, after, "StringBuilder instance must remain the same after other method calls");
        assertEquals("persist", after.toString(), "Content previously appended to the builder must still be present");
    }

    @Test
    @DisplayName("External modifications (clearing) are reflected on subsequent calls")
    void builderReflectsExternalModifications() {
        StringBuilder sb = context.getStringBuilder();
        sb.append("will be cleared");
        // Clear the builder via the public API.
        sb.setLength(0);
        // Subsequent call should return the same (now empty) instance.
        StringBuilder afterClear = context.getStringBuilder();
        assertSame(sb, afterClear, "StringBuilder instance should be the same after external clear");
        assertEquals(0, afterClear.length(), "After setLength(0) the builder must report length 0");
        assertEquals("", afterClear.toString(), "After clearing, toString() must return an empty string");
    }
}
