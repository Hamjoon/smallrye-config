package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.function.IntFunction;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Collections;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.Map;
import org.eclipse.microprofile.config.spi.ConfigSource;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfig_getValues_3_Test {

    /**
     * Simple {@link ConfigSource} that contains a single property.
     */
    private static ConfigSource config(String key, String value) {
        return new ConfigSource() {

            @Override
            public Map<String, String> getProperties() {
                return Collections.singletonMap(key, value);
            }

            @Override
            public String getValue(String propertyName) {
                return getProperties().get(propertyName);
            }

            @Override
            public String getName() {
                return "test-config-" + key;
            }

            @Override
            public int getOrdinal() {
                return 100;
            }

            @Override
            public Set<String> getPropertyNames() {
                return Collections.singleton(key);
            }
        };
    }

    @Test
    void getValuesReturnsListUsingFactory() {
        // given
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("my.list", "1,2,3,4")).build();
        // when
        List<Integer> values = config.getValues("my.list", Integer.class, ArrayList::new);
        // then
        assertEquals(List.of(1, 2, 3, 4), values);
    }

    @Test
    void getValuesReturnsCustomCollection() {
        // given
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("my.list", "10,20,30")).build();
        IntFunction<LinkedHashSet<Integer>> factory = LinkedHashSet::new;
        // when
        Set<Integer> values = config.getValues("my.list", Integer.class, factory);
        // then
        assertTrue(values instanceof LinkedHashSet, "Factory should produce a LinkedHashSet");
        assertEquals(Set.of(10, 20, 30), values);
    }

    @Test
    void getValuesMissingPropertyThrowsException() {
        // given
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        // when / then
        assertThrows(NoSuchElementException.class, () -> config.getValues("non.existent", Integer.class, ArrayList::new));
    }

    @Test
    void indexedPropertiesAreResolvedInOrder() {
        // given indexed keys my.service.urls[0..2]
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("my.service.urls[0]", "http://host1"), config("my.service.urls[1]", "http://host2"), config("my.service.urls[2]", "http://host3")).build();
        // when
        List<String> values = config.getValues("my.service.urls", String.class, ArrayList::new);
        // then
        assertEquals(List.of("http://host1", "http://host2", "http://host3"), values);
    }

    @Test
    void commaSeparatedListIntoLinkedHashSet() {
        // given a simple CSV property
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("app.ports", "8080,8443")).build();
        // when
        Set<Integer> ports = config.getValues("app.ports", Integer.class, LinkedHashSet::new);
        // then
        assertEquals(Set.of(8080, 8443), ports);
        assertTrue(ports instanceof LinkedHashSet);
    }

    @Test
    void customCollectionCopyOnWriteArrayList() {
        // given a boolean CSV property
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("feature.flags", "true,false,true")).build();
        // when – CopyOnWriteArrayList does not have a size‑based constructor,
        // so we provide a factory that ignores the supplied size.
        IntFunction<CopyOnWriteArrayList<Boolean>> factory = size -> new CopyOnWriteArrayList<>();
        CopyOnWriteArrayList<Boolean> flags = config.getValues("feature.flags", Boolean.class, factory);
        // then
        assertEquals(List.of(true, false, true), flags);
        assertTrue(flags instanceof CopyOnWriteArrayList);
    }

    @Test
    void missingPropertyThrowsNoSuchElementException() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        assertThrows(NoSuchElementException.class, () -> config.getValues("non.existent.property", String.class, ArrayList::new));
    }

    @Test
    void missingConverterThrowsIllegalArgumentException() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("some.value", "2020-01-01")).build();
        assertThrows(IllegalArgumentException.class, () -> config.getValues("some.value", java.time.LocalDate.class, ArrayList::new));
    }

    @Test
    void collectionFactoryExceptionIsPropagated() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("app.ports", "8080,8443")).build();
        IntFunction<ArrayList<Integer>> badFactory = size -> {
            throw new RuntimeException("factory failed");
        };
        RuntimeException ex = assertThrows(RuntimeException.class, () -> config.getValues("app.ports", Integer.class, badFactory));
        assertEquals("factory failed", ex.getMessage());
    }

    @Test
    void emptyPropertyReturnsEmptyCollection() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("empty.list", "")).build();
        List<String> values = config.getValues("empty.list", String.class, ArrayList::new);
        assertTrue(values.isEmpty(), "Empty property should yield an empty collection");
    }

    @Test
    void whitespaceAroundTokensIsTrimmed() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("whitespace.list", " foo ,  bar ,baz ")).build();
        List<String> values = config.getValues("whitespace.list", String.class, ArrayList::new);
        assertEquals(List.of("foo", "bar", "baz"), values);
    }

    @Test
    void duplicateTokensAreRemovedBySet() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("duplicate.list", "a,b,a")).build();
        Set<String> values = config.getValues("duplicate.list", String.class, LinkedHashSet::new);
        assertEquals(Set.of("a", "b"), values);
        // verify order preservation (first occurrence kept)
        assertEquals(List.of("a", "b"), new ArrayList<>(values));
    }

//     @Test
//     void enumConversionWorks() {
//         SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("my.enum.list", "ONE,TWO,THREE")).build();
//         List<MyEnum> values = config.getValues("my.enum.list", MyEnum.class, ArrayList::new);
//         assertEquals(List.of(MyEnum.ONE, MyEnum.TWO, MyEnum.THREE), values);
//     }

    @Test
    void factoryReceivesCorrectSizeArgument() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("size.check", "x,y")).build();
        IntFunction<ArrayList<String>> verifyingFactory = size -> {
            assertEquals(2, size, "Factory must receive the number of resolved items");
            return new ArrayList<>(size);
        };
        List<String> values = config.getValues("size.check", String.class, verifyingFactory);
        assertEquals(List.of("x", "y"), values);
    }

    @Test
    void indexedTakesPrecedenceOverUnindexed() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("mixed.list[0]", "first"), config("mixed.list[1]", "second"), config("mixed.list", "shouldBeIgnored")).build();
        List<String> values = config.getValues("mixed.list", String.class, ArrayList::new);
        assertEquals(List.of("first", "second"), values);
    }

    @Test
    void quotedValueContainingCommaIsSingleToken() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("quoted.list", "\"a,b\",c")).build();
        List<String> values = config.getValues("quoted.list", String.class, ArrayList::new);
        assertEquals(List.of("a,b", "c"), values);
    }

    @Test
    void nullNameThrowsNullPointerException() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        assertThrows(NullPointerException.class, () -> config.getValues(null, String.class, ArrayList::new));
    }

    @Test
    void nullItemClassThrowsNullPointerException() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("some.prop", "value")).build();
        // Cast null to Class<?> to select the correct overload.
        assertThrows(NullPointerException.class, () -> config.getValues("some.prop", (Class<?>) null, ArrayList::new));
    }

    @Test
    void nullFactoryThrowsNullPointerException() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("some.prop", "value")).build();
        // Cast null to the appropriate IntFunction type.
        assertThrows(NullPointerException.class, () -> config.getValues("some.prop", String.class, (IntFunction<List<String>>) null));
    }

    @Test
    void blankPropertyNameIsRejected() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("", "value")).build();
        assertThrows(IllegalArgumentException.class, () -> config.getValues("", String.class, ArrayList::new));
    }

    @Test
    void conversionFailurePropagatesIllegalArgumentException() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("bad.int", "abc")).build();
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> config.getValues("bad.int", Integer.class, ArrayList::new));
        // The exact message is implementation‑dependent; we only verify the type.
        assertNotNull(ex.getMessage());
    }

    @Test
    void factoryReturningNullLeadsToNullPointerExceptionOnAdd() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("app.ports", "8080,8443")).build();
        IntFunction<ArrayList<Integer>> nullFactory = size -> null;
        NullPointerException ex = assertThrows(NullPointerException.class, () -> config.getValues("app.ports", Integer.class, nullFactory));
        // The NPE originates from trying to add to a null collection.
        assertNotNull(ex.getMessage());
    }

    @Test
    void unmodifiableCollectionFactoryTriggersUnsupportedOperationException() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("app.ports", "8080,8443")).build();
        IntFunction<List<Integer>> unmodifiableFactory = size -> Collections.unmodifiableList(new ArrayList<>(size));
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> config.getValues("app.ports", Integer.class, unmodifiableFactory));
        assertNotNull(ex.getMessage());
    }

    @Test
    void malformedQuotedValueThrowsIllegalArgumentException() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("malformed.quoted", "\"unclosed")).build();
        assertThrows(IllegalArgumentException.class, () -> config.getValues("malformed.quoted", String.class, ArrayList::new));
    }
}