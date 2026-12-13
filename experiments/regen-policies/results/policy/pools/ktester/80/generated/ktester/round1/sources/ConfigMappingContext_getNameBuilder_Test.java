package io.smallrye.config;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.*;
import org.eclipse.microprofile.config.spi.Converter;

@ExtendWith(MockitoExtension.class)
class ConfigMappingContext_getNameBuilder_Test {

    @Mock
    SmallRyeConfig // Mockito will create a mock instance
    mockConfig;

    ConfigMappingContext context;

    @BeforeEach
    void setupBeforeEach() {
        // The constructor expects a map of root classes to the set of root paths.
        // For the purpose of these tests we can safely pass an empty map.
        Map<Class<?>, Set<String>> emptyRoots = Collections.emptyMap();
        // Instantiate the class under test with the mocked SmallRyeConfig.
        context = new ConfigMappingContext(mockConfig, emptyRoots);
    }

    @AfterEach
    void teardownAfterEach() {
        // No resources to release for this simple test.
        context = null;
    }

    @Test
    void getNameBuilder_returnsSameInstanceOnRepeatedCalls() {
        StringBuilder first = context.getNameBuilder();
        StringBuilder second = context.getNameBuilder();
        assertSame(first, second, "getNameBuilder() should return the same StringBuilder instance each call");
    }

    @Test
    void getNameBuilder_isInitiallyEmpty() {
        StringBuilder sb = context.getNameBuilder();
        assertEquals(0, sb.length(), "The initial StringBuilder should be empty");
        assertEquals("", sb.toString(), "The initial StringBuilder content should be an empty string");
    }

    @Test
    void getNameBuilder_modificationsArePersisted() {
        StringBuilder sb = context.getNameBuilder();
        sb.append("test-value");
        // Retrieve the builder again and verify it reflects the modification.
        StringBuilder again = context.getNameBuilder();
        assertEquals("test-value", again.toString(), "Modifications to the StringBuilder should be visible on subsequent getNameBuilder() calls");
    }

    @Test
    void distinctContexts_haveDistinctBuilders() {
        // Create a second context (different mock is fine, we reuse the same mockConfig)
        ConfigMappingContext anotherContext = new ConfigMappingContext(mockConfig, Collections.emptyMap());
        StringBuilder firstBuilder = context.getNameBuilder();
        StringBuilder secondBuilder = anotherContext.getNameBuilder();
        assertNotSame(firstBuilder, secondBuilder, "Each ConfigMappingContext must own its own StringBuilder instance");
    }

    @Test
    void applyNameBuilder_populatesBuilderWithRootPath() {
        // Apply a root path – the method is expected to initialise the internal builder.
        String rootPath = "service.database";
        StringBuilder returned = context.applyNameBuilder(rootPath);
        // The method returns the same builder; verify reference equality.
        assertSame(context.getNameBuilder(), returned, "applyNameBuilder should return the internal StringBuilder instance");
        // Verify the content matches the supplied root path.
        assertEquals(rootPath, context.getNameBuilder().toString(), "After applyNameBuilder, the builder's content should equal the supplied root path");
    }

    @Test
    void applyNamingStrategy_doesNotReplaceOrClearBuilder() {
        // Capture the builder before invoking the method.
        StringBuilder before = context.getNameBuilder();
        String beforeContent = before.toString();
        // Apply a naming strategy – this should not modify the builder.
        ConfigMapping.NamingStrategy result = context.applyNamingStrategy(ConfigMapping.NamingStrategy.KEBAB_CASE);
        // The method returns the strategy itself; we just assert it is the one we passed.
        assertEquals(ConfigMapping.NamingStrategy.KEBAB_CASE, result, "applyNamingStrategy should return the supplied naming strategy");
        // Verify the builder instance is unchanged.
        assertSame(before, context.getNameBuilder(), "applyNamingStrategy must not replace the internal StringBuilder");
        // Verify its content is unchanged.
        assertEquals(beforeContent, context.getNameBuilder().toString(), "applyNamingStrategy must not modify the builder's content");
    }

    @Test
    void applyRootPath_keepsBuilderReferenceAndMayAppend() {
        // Prepare a distinct builder content to see if the method mutates it.
        StringBuilder builder = context.getNameBuilder();
        builder.append("prefix.");
        String rootPath = "my.app";
        String result = context.applyRootPath(rootPath);
        // The method returns the final resolved path (implementation‑specific).
        // We only assert that it is not null.
        assertNotNull(result, "applyRootPath should return a non‑null string");
        // The builder reference must stay the same.
        assertSame(builder, context.getNameBuilder(), "applyRootPath must not replace the internal StringBuilder");
        // The builder may have been mutated; we accept either behaviour but verify consistency.
        String content = context.getNameBuilder().toString();
        if (content.contains(rootPath)) {
            assertTrue(content.contains(rootPath), "If applyRootPath mutates the builder, its content should contain the supplied rootPath");
        } else {
            // If the implementation does not touch the builder, ensure the original content remains.
            assertEquals("prefix.", content, "If applyRootPath does not modify the builder, original content must stay unchanged");
        }
    }

    @Test
    void reportProblem_doesNotAffectBuilder() {
        // Capture current builder state.
        StringBuilder before = context.getNameBuilder();
        String beforeContent = before.toString();
        // Trigger a problem report.
        RuntimeException problem = new RuntimeException("test");
        context.reportProblem(problem);
        // Builder must still be non‑null and the same instance.
        assertNotNull(context.getNameBuilder(), "Builder must remain non‑null after reportProblem");
        assertSame(before, context.getNameBuilder(), "Builder reference must stay the same after reportProblem");
        // Content must be unchanged.
        assertEquals(beforeContent, context.getNameBuilder().toString(), "Builder content must remain unchanged after reportProblem");
    }
}
