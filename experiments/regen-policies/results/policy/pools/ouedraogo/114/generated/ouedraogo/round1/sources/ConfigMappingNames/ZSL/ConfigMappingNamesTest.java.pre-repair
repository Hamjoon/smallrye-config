package io.smallrye.config;

import io.smallrye.config.ConfigMappingNames;
import io.smallrye.config.PropertyName;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Unit tests for {@link ConfigMappingNames}.
 *
 * The tests cover:
 * <ul>
 *   <li>Constructor conversion from {@code Map<String, Map<String, Set<String>>>}</li>
 *   <li>{@link ConfigMappingNames#getNames()}</li>
 *   <li>Both overloads of {@code hasAnyName}</li>
 *   <li>Edge‑cases such as {@code rootPath} handling, star‑key priority and empty paths</li>
 * </ul>
 */
public class ConfigMappingNamesTest {

    /**
     * Helper to build the raw input map used by the {@link ConfigMappingNames} constructor.
     */
    private Map<String, Map<String, Set<String>>> buildRawMap() {
        Map<String, Map<String, Set<String>>> raw = new HashMap<>();

        // Mapping for class "com.example.MyConfig"
        Map<String, Set<String>> inner = new HashMap<>();
        inner.put("server.host", new HashSet<>(Arrays.asList("localhost", "127.0.0.1")));
        inner.put("server.port", new HashSet<>(Collections.singleton("8080")));
        // Star key – should be given priority (moved to the end in the internal map)
        inner.put("*", new HashSet<>(Collections.singleton("any")));
        raw.put("com.example.MyConfig", inner);

        // Another mapping class to test multiple entries
        Map<String, Set<String>> inner2 = new HashMap<>();
        inner2.put("feature.enabled", new HashSet<>(Collections.singleton("true")));
        raw.put("com.example.FeatureConfig", inner2);

        return raw;
    }

    @Test
    public void testConstructorAndGetNames() {
        Map<String, Map<String, Set<String>>> raw = buildRawMap();
        ConfigMappingNames cmn = new ConfigMappingNames(raw);

        Map<String, Map<PropertyName, List<PropertyName>>> names = cmn.getNames();

        // Verify top‑level keys
        assertThat(names.keySet(), containsInAnyOrder("com.example.MyConfig", "com.example.FeatureConfig"));

        // Verify conversion for "com.example.MyConfig"
        Map<PropertyName, List<PropertyName>> myConfigMap = names.get("com.example.MyConfig");
        assertNotNull(myConfigMap);
        // Expected keys: "server.host", "server.port", "*"
        assertThat(myConfigMap.keySet(),
                containsInAnyOrder(name("server.host"), name("server.port"), name("*")));

        // Verify values for each key
        List<PropertyName> hostValues = myConfigMap.get(name("server.host"));
        assertThat(hostValues, containsInAnyOrder(name("localhost"), name("127.0.0.1")));

        List<PropertyName> portValues = myConfigMap.get(name("server.port"));
        assertThat(portValues, contains(name("8080")));

        List<PropertyName> starValues = myConfigMap.get(name("*"));
        assertThat(starValues, contains(name("any")));

        // Verify conversion for "com.example.FeatureConfig"
        Map<PropertyName, List<PropertyName>> featureConfigMap = names.get("com.example.FeatureConfig");
        assertNotNull(featureConfigMap);
        assertThat(featureConfigMap.keySet(), contains(name("feature.enabled")));
        List<PropertyName> enabledValues = featureConfigMap.get(name("feature.enabled"));
        assertThat(enabledValues, contains(name("true")));
    }

    @Test
    public void testHasAnyNameSimple_NoRootPath_Matching() {
        // Build a simple mapping: path "database" -> ["url", "username"]
        Map<PropertyName, List<PropertyName>> mappings = new HashMap<>();
        mappings.put(name("database"), new ArrayList<>(Arrays.asList(name("url"), name("username"))));

        ConfigMappingNames cmn = new ConfigMappingNames(Collections.emptyMap());

        // Names that contain the prefix "database."
        List<String> runtimeNames = Arrays.asList(
                "database.url",
                "database.password", // not in mapping list
                "other.prop"
        );

        boolean result = cmn.hasAnyName(mappings, "database", runtimeNames);
        assertTrue("Should find a matching name (database.url)", result);
    }

    @Test
    public void testHasAnyNameSimple_NoRootPath_NoMatch() {
        Map<PropertyName, List<PropertyName>> mappings = new HashMap<>();
        mappings.put(name("service"), new ArrayList<>(Collections.singletonList(name("endpoint"))));

        ConfigMappingNames cmn = new ConfigMappingNames(Collections.emptyMap());

        List<String> runtimeNames = Arrays.asList(
                "service.port",   // prefix matches but value not in list
                "other.service.endpoint"
        );

        boolean result = cmn.hasAnyName(mappings, "service", runtimeNames);
        assertFalse("Should not find a matching name", result);
    }

    @Test
    public void testHasAnyNameWithRootPath_MatchingExactRoot() {
        // Mapping for empty path (rootPath == path)
        Map<PropertyName, List<PropertyName>> mappings = new HashMap<>();
        mappings.put(name(""), new ArrayList<>(Collections.singletonList(name("global"))));

        ConfigMappingNames cmn = new ConfigMappingNames(Collections.emptyMap());

        String mappingClass = "com.example.RootConfig";
        // Build the internal structure manually to avoid re‑parsing via constructor
        cmn.getNames().put(mappingClass, mappings);

        // rootPath == path == "app"
        String rootPath = "app";
        String path = "app";
        List<String> runtimeNames = Arrays.asList(
                "app.global",     // should match
                "app.other"
        );

        boolean result = cmn.hasAnyName(mappingClass, rootPath, path, runtimeNames);
        assertTrue("Should match when path equals rootPath and property exists", result);
    }

    @Test
    public void testHasAnyNameWithRootPath_MatchingNestedPath() {
        // Mapping for path "module.sub" -> ["value"]
        Map<PropertyName, List<PropertyName>> mappings = new HashMap<>();
        mappings.put(name("sub"), new ArrayList<>(Collections.singletonList(name("value"))));

        ConfigMappingNames cmn = new ConfigMappingNames(Collections.emptyMap());

        String mappingClass = "com.example.NestedConfig";
        cmn.getNames().put(mappingClass, mappings);

        String rootPath = "app";
        String path = "app.module.sub";
        List<String> runtimeNames = Arrays.asList(
                "app.module.sub.value", // matches
                "app.module.sub.other"
        );

        boolean result = cmn.hasAnyName(mappingClass, rootPath, path, runtimeNames);
        assertTrue("Should match nested path after rootPath", result);
    }

    @Test
    public void testHasAnyNameWithRootPath_PathDoesNotStartWithRoot() {
        ConfigMappingNames cmn = new ConfigMappingNames(Collections.emptyMap());

        String mappingClass = "any.Class";
        // No internal mapping needed because method should return false early
        boolean result = cmn.hasAnyName(mappingClass, "root", "other.path", Collections.emptyList());
        assertFalse("Should return false when path does not start with rootPath", result);
    }

    @Test
    public void testHasAnyNameWithRootPath_NextCharNotSeparator() {
        ConfigMappingNames cmn = new ConfigMappingNames(Collections.emptyMap());

        String mappingClass = "any.Class";
        // Path starts with rootPath but the next character is 'X' (neither '.' nor '[')
        boolean result = cmn.hasAnyName(mappingClass, "root", "rootXsub", Collections.emptyList());
        assertFalse("Should return false when character after rootPath is not a separator", result);
    }

    @Test
    public void testHasAnyNameWithRootPath_NoMatchingProperty() {
        // Mapping for "sub" -> ["expected"]
        Map<PropertyName, List<PropertyName>> mappings = new HashMap<>();
        mappings.put(name("sub"), new ArrayList<>(Collections.singletonList(name("expected"))));

        ConfigMappingNames cmn = new ConfigMappingNames(Collections.emptyMap());
        String mappingClass = "com.example.NoMatch";
        cmn.getNames().put(mappingClass, mappings);

        String rootPath = "root";
        String path = "root.sub";
        List<String> runtimeNames = Arrays.asList(
                "root.sub.unexpected" // prefix matches but property does not
        );

        boolean result = cmn.hasAnyName(mappingClass, rootPath, path, runtimeNames);
        assertFalse("Should return false when property name is not present in mapping list", result);
    }

    @Test
    public void testHasAnyName_NoRootPath_DelegatesToSimpleVersion() {
        // Build a mapping that will be used both by the constructor and the simple version
        Map<String, Map<String, Set<String>>> raw = new HashMap<>();
        Map<String, Set<String>> inner = new HashMap<>();
        inner.put("service", new HashSet<>(Collections.singleton("endpoint")));
        raw.put("com.example.Delegate", inner);

        ConfigMappingNames cmn = new ConfigMappingNames(raw);

        // rootPath null => should delegate to the simple overload
        List<String> runtimeNames = Arrays.asList("service.endpoint");
        boolean result = cmn.hasAnyName("com.example.Delegate", null, "service", runtimeNames);
        assertTrue("Delegation to simple overload should succeed", result);
    }

    /**
     * Utility shortcut to avoid static import conflicts.
     */
    private static PropertyName name(String n) {
        return PropertyName.name(n);
    }
}
