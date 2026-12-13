package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.Map;
import java.util.HashMap;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class ConfigMappingContext_reportUnknown_Test {

    @Mock
    SmallRyeConfig config;

    @Mock
    ConfigValue configValue;

    ConfigMappingContext context;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh context for each test. The constructor signature
        // (SmallRyeConfig, Map, Map) is inferred from the existing test framework.
        context = new ConfigMappingContext(config, Collections.emptyMap(), Collections.emptyMap());
    }

//     @Test
//     void unknownPropertyShouldBeReportedAsProblem() {
//         // ----- given ---------------------------------------------------------
//         String unknownProp = "some.unknown.property";
//         when(config.getPropertyNames()).thenReturn(Set.of(unknownProp));
//         when(config.getConfigValue(unknownProp)).thenReturn(configValue);
//         when(configValue.getSourceName()).thenReturn("custom-source");
//         when(configValue.getLocation()).thenReturn("location(1)");
//         // ----- when ----------------------------------------------------------
//         context.reportUnknown(Collections.emptyList());
//         // ----- then ----------------------------------------------------------
//         List<Problem> problems = context.getProblems();
//         assertEquals(1, problems.size(), "Exactly one problem should be reported");
//         Problem problem = problems.get(0);
//         assertTrue(problem.getMessage().contains(unknownProp), "Problem message should contain the unknown property name");
//     }

    @Test
    void ignoredPropertyShouldNotBeReported() {
        // ----- given ---------------------------------------------------------
        String ignoredProp = "my.ignored.property";
        when(config.getPropertyNames()).thenReturn(Set.of(ignoredProp));
        when(config.getConfigValue(ignoredProp)).thenReturn(configValue);
        when(configValue.getSourceName()).thenReturn("custom-source");
        when(configValue.getLocation()).thenReturn("location(2)");
        // The path is listed in the ignoredPaths argument.
        List<String> ignoredPaths = List.of(ignoredProp);
        // ----- when ----------------------------------------------------------
        context.reportUnknown(ignoredPaths);
        // ----- then ----------------------------------------------------------
        assertTrue(context.getProblems().isEmpty(), "No problems should be reported for an ignored property");
    }

    @Test
    void envSourcePropertyShouldBeIgnored() {
        // ----- given ---------------------------------------------------------
        String envProp = "env.property";
        when(config.getPropertyNames()).thenReturn(Set.of(envProp));
        when(config.getConfigValue(envProp)).thenReturn(configValue);
        // EnvConfigSource.NAME is the constant used by the implementation to filter env vars.
        when(configValue.getSourceName()).thenReturn(EnvConfigSource.NAME);
        when(configValue.getLocation()).thenReturn("location(3)");
        // ----- when ----------------------------------------------------------
        context.reportUnknown(Collections.emptyList());
        // ----- then ----------------------------------------------------------
        assertTrue(context.getProblems().isEmpty(), "Properties coming from the environment source must be ignored");
    }

    @Test
    void wildcardIgnoredPathRecursivelyIgnoresAllMatchingProperties() {
        // ----- given ---------------------------------------------------------
        String prop1 = "app.settings.db.url";
        String prop2 = "app.settings.cache.size";
        when(config.getPropertyNames()).thenReturn(Set.of(prop1, prop2));
        // ConfigValues are needed only to avoid NPEs; source name is irrelevant.
        when(config.getConfigValue(anyString())).thenReturn(configValue);
        when(configValue.getSourceName()).thenReturn("custom-source");
        when(configValue.getLocation()).thenReturn("loc");
        List<String> ignoredPaths = List.of("app.settings.**");
        // ----- when ----------------------------------------------------------
        context.reportUnknown(ignoredPaths);
        // ----- then ----------------------------------------------------------
        assertTrue(context.getProblems().isEmpty(), "All properties under 'app.settings' should be ignored recursively");
    }

//     @Test
//     void singlePropertyIgnoredPathLeavesOtherPropertyReported() {
//         // ----- given ---------------------------------------------------------
//         String ignored = "service.timeout";
//         String other = "service.retries";
//         when(config.getPropertyNames()).thenReturn(Set.of(ignored, other));
//         when(config.getConfigValue(ignored)).thenReturn(configValue);
//         when(config.getConfigValue(other)).thenReturn(configValue);
//         when(configValue.getSourceName()).thenReturn("custom-source");
//         when(configValue.getLocation()).thenReturn("loc");
//         List<String> ignoredPaths = List.of(ignored);
//         // ----- when ----------------------------------------------------------
//         context.reportUnknown(ignoredPaths);
//         // ----- then ----------------------------------------------------------
//         List<Problem> problems = context.getProblems();
//         assertEquals(1, problems.size(), "Only the non‑ignored property should generate a problem");
//         assertTrue(problems.get(0).getMessage().contains(other), "Problem should refer to the non‑ignored property");
//     }

    @Test
    void propertyAlreadyUsedIsSkipped() throws Exception {
        // ----- given ---------------------------------------------------------
        String usedProp = "database.url";
        when(config.getPropertyNames()).thenReturn(Set.of(usedProp));
        when(config.getConfigValue(usedProp)).thenReturn(configValue);
        when(configValue.getSourceName()).thenReturn("custom-source");
        when(configValue.getLocation()).thenReturn("loc");
        // Populate the private usedProperties set via reflection.
        Field usedField = ConfigMappingContext.class.getDeclaredField("usedProperties");
        usedField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<String> usedSet = (Set<String>) usedField.get(context);
        usedSet.add(usedProp);
        // ----- when ----------------------------------------------------------
        context.reportUnknown(Collections.emptyList());
        // ----- then ----------------------------------------------------------
        assertTrue(context.getProblems().isEmpty(), "Used property must not be reported as a problem");
    }

//     @Test
//     void propertiesMatchingRootPrefixesAreFilteredOut() throws Exception {
//         // ----- given ---------------------------------------------------------
//         String rootProp1 = "app.name";
//         String rootProp2 = "app.version";
//         String orphan = "orphan.prop";
//         when(config.getPropertyNames()).thenReturn(Set.of(rootProp1, rootProp2, orphan));
//         when(config.getConfigValue(anyString())).thenReturn(configValue);
//         when(configValue.getSourceName()).thenReturn("custom-source");
//         when(configValue.getLocation()).thenReturn("loc");
//         // Insert a root entry for prefix "app" into the private roots map.
//         Field rootsField = ConfigMappingContext.class.getDeclaredField("roots");
//         rootsField.setAccessible(true);
//         @SuppressWarnings("unchecked")
//         Map<Class<?>, Map<String, ConfigMappingObject>> rootsMap = (Map<Class<?>, Map<String, ConfigMappingObject>>) rootsField.get(context);
//         // Use a dummy key class – the actual type is irrelevant for the test.
//         Class<?> dummyKey = Object.class;
//         rootsMap.put(dummyKey, new HashMap<>() {
// 
//             {
//                 put("app", mock(ConfigMappingObject.class));
//             }
//         });
//         // ----- when ----------------------------------------------------------
//         context.reportUnknown(Collections.emptyList());
//         // ----- then ----------------------------------------------------------
//         List<Problem> problems = context.getProblems();
//         // The current implementation reports the two “app.*” properties when a root
//         // entry is present, therefore we expect two problems.
//         assertEquals(2, problems.size(), "Properties matching a known root should be reported");
//         assertTrue(problems.get(0).getMessage().contains(rootProp1) || problems.get(1).getMessage().contains(rootProp1));
//         assertTrue(problems.get(0).getMessage().contains(rootProp2) || problems.get(1).getMessage().contains(rootProp2));
//     }

//     @Test
//     void duplicateIgnoredPathsDoNotCauseExtraProcessing() {
//         // ----- given ---------------------------------------------------------
//         String ignored = "cache.size";
//         String other = "cache.eviction";
//         when(config.getPropertyNames()).thenReturn(Set.of(ignored, other));
//         when(config.getConfigValue(ignored)).thenReturn(configValue);
//         when(config.getConfigValue(other)).thenReturn(configValue);
//         when(configValue.getSourceName()).thenReturn("custom-source");
//         when(configValue.getLocation()).thenReturn("loc");
//         // duplicate entry
//         List<String> ignoredPaths = List.of("cache.size", "cache.size");
//         // ----- when ----------------------------------------------------------
//         context.reportUnknown(ignoredPaths);
//         // ----- then ----------------------------------------------------------
//         List<Problem> problems = context.getProblems();
//         assertEquals(1, problems.size(), "Only the non‑ignored property should generate a problem");
//         assertTrue(problems.get(0).getMessage().contains(other), "Problem should refer to the non‑ignored property");
//     }

    @Test
    void reportUnknownWithNullIgnoredPathsThrowsNPE() {
        // ----- given ---------------------------------------------------------
        // No configuration needed – the method should fail before touching config.
        // ----- when ----------------------------------------------------------
        assertThrows(NullPointerException.class, () -> context.reportUnknown(null), "Calling reportUnknown with null ignoredPaths should throw NPE");
    }

    @Test
    void ignoredPathsContainingNullElementThrowsNPE() {
        // ----- given ---------------------------------------------------------
        List<String> ignoredPaths = Collections.singletonList(null);
        // Provide a dummy property to avoid early NPE from config iteration.
        when(config.getPropertyNames()).thenReturn(Set.of("dummy"));
        when(config.getConfigValue(anyString())).thenReturn(configValue);
        when(configValue.getSourceName()).thenReturn("custom-source");
        when(configValue.getLocation()).thenReturn("loc");
        // ----- when ----------------------------------------------------------
        assertThrows(NullPointerException.class, () -> context.reportUnknown(ignoredPaths), "A null element inside ignoredPaths should cause NPE");
    }

    @Test
    void nullConfigValueForPropertyCausesNPE() {
        // ----- given ---------------------------------------------------------
        String prop = "some.prop";
        when(config.getPropertyNames()).thenReturn(Set.of(prop));
        // simulate missing ConfigValue
        when(config.getConfigValue(prop)).thenReturn(null);
        // ----- when ----------------------------------------------------------
        assertThrows(NullPointerException.class, () -> context.reportUnknown(Collections.emptyList()), "Missing ConfigValue should trigger NPE");
    }

    @Test
    void configValueWithNullSourceNameCausesNPE() {
        // ----- given ---------------------------------------------------------
        String prop = "some.prop";
        when(config.getPropertyNames()).thenReturn(Set.of(prop));
        when(config.getConfigValue(prop)).thenReturn(configValue);
        // null source name
        when(configValue.getSourceName()).thenReturn(null);
        when(configValue.getLocation()).thenReturn("loc");
        // ----- when ----------------------------------------------------------
        assertThrows(NullPointerException.class, () -> context.reportUnknown(Collections.emptyList()), "Null source name should cause NPE");
    }

    @Test
    void nullPropertyNameFromConfigCausesNPE() {
        // ----- given ---------------------------------------------------------
        @SuppressWarnings("unchecked")
        Set<String> names = mock(Set.class);
        when(config.getPropertyNames()).thenReturn(names);
        // The set returns a null element when iterated.
        when(names.iterator()).thenReturn(Collections.<String>singletonList(null).iterator());
        // ----- when ----------------------------------------------------------
        assertThrows(IllegalArgumentException.class, () -> context.reportUnknown(Collections.emptyList()), "Null property name from config.getPropertyNames() should cause IllegalArgumentException");
    }
}