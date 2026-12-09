package com.jwebmp.plugins.agcharts.options;

import com.jwebmp.core.htmlbuilder.javascript.JavaScriptPart;
import com.jwebmp.plugins.agcharts.options.axes.AgTimeInterval;
import com.jwebmp.plugins.agcharts.options.axes.AgTimeIntervalUnit;
import com.jwebmp.plugins.agcharts.options.axes.AgUnitTimeAxisOptions;
import com.jwebmp.plugins.agcharts.options.legend.AgChartLegendItemOptions;
import com.jwebmp.plugins.agcharts.options.legend.AgChartLegendOptions;
import com.jwebmp.plugins.agcharts.options.locale.AgLocaleOptions;
import com.jwebmp.plugins.agcharts.options.series.AgBubbleSeriesOptions;
import com.jwebmp.plugins.agcharts.options.series.AgMarkerShape;
import com.jwebmp.plugins.agcharts.options.series.AgScatterSeriesOptions;
import com.jwebmp.plugins.agcharts.options.series.AgSeriesMarkerOptions;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.lang.reflect.Modifier;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Guards the real serialisation path for every public options class, and the polymorphic
 * name-or-function properties (shape, localeText) that previously failed to serialise at all.
 */
class OptionsSerializationSweepTest {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    @Test
    void everyConcreteOptionsClassSerialisesWhenDefaultConstructed() throws Exception {
        Path classes = Path.of(AgChartOptions.class.getProtectionDomain().getCodeSource().getLocation().toURI());
        List<String> failures = new ArrayList<>();
        int checked = 0;
        try (Stream<Path> files = Files.walk(classes.resolve("com/jwebmp/plugins/agcharts/options"))) {
            for (Path file : (Iterable<Path>) files.filter(f -> f.toString().endsWith(".class"))::iterator) {
                String rel = classes.relativize(file).toString().replace('\\', '.').replace('/', '.');
                String name = rel.substring(0, rel.length() - ".class".length());
                Class<?> type = Class.forName(name);
                if (!JavaScriptPart.class.isAssignableFrom(type)
                        || Modifier.isAbstract(type.getModifiers())
                        || !Modifier.isPublic(type.getModifiers())) {
                    continue;
                }
                try {
                    var ctor = type.getConstructor();
                    String json = ((JavaScriptPart<?>) ctor.newInstance()).toJson();
                    JsonNode node = MAPPER.readTree(json);
                    assertTrue(node.isObject(), name + " -> " + json);
                    checked++;
                } catch (NoSuchMethodException skip) {
                    // options that need constructor arguments are covered by their own tests
                } catch (Exception e) {
                    failures.add(name + ": " + rootMessage(e));
                }
            }
        }
        assertTrue(checked > 100, "expected to sweep the options model, only checked " + checked);
        assertTrue(failures.isEmpty(), "classes that cannot be serialised:\n" + String.join("\n", failures));
    }

    private static String rootMessage(Throwable t) {
        while (t.getCause() != null) {
            t = t.getCause();
        }
        return t.getMessage();
    }

    @Test
    void scatterShapeIsEmittedAsNameFunctionOrOmitted() {
        JsonNode named = json(new AgScatterSeriesOptions<>().setShape("diamond"));
        assertEquals("diamond", named.path("shape").stringValue(null));

        JsonNode viaEnum = json(new AgScatterSeriesOptions<>().setShape(AgMarkerShape.CIRCLE));
        assertTrue(viaEnum.path("shape").isString(), viaEnum.toString());

        // a custom function is raw JavaScript and therefore appears unquoted in the generated options
        String raw = new AgScatterSeriesOptions<>().setShapeFunction("function({x,y,path,size}){ path.moveTo(x,y); }").toJson();
        assertTrue(raw.contains("\"shape\":function({x,y,path,size}){ path.moveTo(x,y); }")
                || raw.contains("\"shape\" : function({x,y,path,size}){ path.moveTo(x,y); }"), raw);

        // last writer wins: setting a name after a function clears the function
        String replaced = new AgScatterSeriesOptions<>().setShapeFunction("function(){}").setShape("square").toJson();
        assertFalse(replaced.contains("function"), replaced);
        assertTrue(replaced.contains("square"), replaced);

        assertFalse(json(new AgScatterSeriesOptions<>()).has("shape"));
    }

    @Test
    void bubbleAndMarkerShapeAlsoSerialise() {
        assertEquals("cross", json(new AgBubbleSeriesOptions<>().setShape("cross")).path("shape").stringValue(null));
        assertEquals("plus", json(new AgSeriesMarkerOptions<>().setShape("plus").setSize(8)).path("shape").stringValue(null));
        assertEquals(8, json(new AgSeriesMarkerOptions<>().setShape("plus").setSize(8)).path("size").asInt());
        assertFalse(json(new AgSeriesMarkerOptions<>()).has("shape"));
    }

    @Test
    void localeTextIsEmittedAsObjectOrRawReference() {
        Map<String, String> texts = new LinkedHashMap<>();
        texts.put("ariaLabelLegend", "Legende \"principale\"");
        texts.put("noData", "Pas de\ndonnées");
        JsonNode asMap = json(new AgLocaleOptions<>().setLocaleText(texts));
        assertEquals("Legende \"principale\"", asMap.path("localeText").path("ariaLabelLegend").stringValue(null));
        assertEquals("Pas de\ndonnées", asMap.path("localeText").path("noData").stringValue(null));

        String raw = new AgLocaleOptions<>().setLocaleTextJs("AG_CHARTS_LOCALE_FR_FR").toJson();
        assertTrue(raw.contains("\"localeText\":AG_CHARTS_LOCALE_FR_FR") || raw.contains("\"localeText\" : AG_CHARTS_LOCALE_FR_FR"), raw);

        assertFalse(json(new AgLocaleOptions<>()).has("localeText"));
        assertEquals(0, json(new AgLocaleOptions<>().setLocaleText(Map.of())).path("localeText").size());
    }

    @Test
    void legendItemSpacingUsesTheV14PaddingOption() {
        JsonNode uniform = json(new AgChartLegendOptions<>().setItem(new AgChartLegendItemOptions<>().setPadding(6)))
                .path("item");
        assertEquals(6, uniform.path("padding").asInt());

        // legacy paddingX/paddingY are folded into the padding object and never emitted as removed options
        JsonNode legacy = json(new AgChartLegendOptions<>()
                        .setItem(new AgChartLegendItemOptions<>().setPaddingX(12).setPaddingY(4)))
                .path("item");
        assertFalse(legacy.has("paddingX"), legacy.toString());
        assertFalse(legacy.has("paddingY"), legacy.toString());
        assertEquals(12, legacy.path("padding").path("left").asInt());
        assertEquals(12, legacy.path("padding").path("right").asInt());
        assertEquals(4, legacy.path("padding").path("top").asInt());
        assertEquals(4, legacy.path("padding").path("bottom").asInt());

        assertFalse(json(new AgChartLegendOptions<>().setItem(new AgChartLegendItemOptions<>())).path("item").has("padding"));
    }

    @Test
    void timeAxisIntervalsSerialiseWithFluentGenericSetters() {
        AgTimeInterval<?> interval = new AgTimeInterval<>(AgTimeIntervalUnit.DAY, 2).setStep(3).setCount(5);
        assertEquals(5, interval.getStep());
        JsonNode axis = json(new AgUnitTimeAxisOptions<>().setUnit(interval));
        assertEquals("day", axis.path("unit").path("unit").stringValue(null));
        assertEquals(5, axis.path("unit").path("step").asInt());
        assertFalse(axis.path("unit").has("epoch"));
    }

    private static JsonNode json(JavaScriptPart<?> part) {
        return MAPPER.readTree(part.toJson());
    }
}
