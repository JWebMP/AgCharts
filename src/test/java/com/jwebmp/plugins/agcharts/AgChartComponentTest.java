package com.jwebmp.plugins.agcharts;

import com.jwebmp.plugins.agcharts.options.AgChartOptions;
import com.jwebmp.plugins.agcharts.options.axes.AgNumberAxisOptions;
import com.jwebmp.plugins.agcharts.options.series.AgBarSeriesOptions;
import com.jwebmp.plugins.agcharts.options.series.AgLineSeriesOptions;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class AgChartComponentTest {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    private static JsonNode initial(AgChart<?> chart) {
        AgChartOptions<?> options = chart.getInitialOptions(null, null).await().indefinitely();
        return MAPPER.readTree(options.toJson());
    }

    @Test
    void barChartRendersAgChartsTagBoundToChartOptions() {
        AgBarChart<?> chart = new AgBarChart<>("salesChart", "month", "revenue");
        String html = chart.toString(true);

        assertTrue(html.contains("<ag-charts"), html);
        assertTrue(html.contains("[options]=\"chartOptions()\""), html);
        assertTrue(html.contains("id=\"salesChart\""), html);
        // the chart is wrapped so it only renders once its options have arrived over the websocket
        assertTrue(html.contains("chartReady() && chartOptions()"), html);
        assertTrue(html.indexOf("chartReady()") < html.indexOf("<ag-charts"), html);
    }

    @Test
    void barChartEmitsSingleBarSeriesWithKeysNamesAndData() {
        List<Map<String, Object>> data = List.of(Map.of("month", "Jan", "revenue", 10), Map.of("month", "Feb", "revenue", 20));
        AgBarChart<?> chart = new AgBarChart<>("bar1", "month", "revenue")
                .setXName("Month")
                .setYName("Revenue")
                .setData(data);

        JsonNode series = initial(chart).path("series");
        assertEquals(1, series.size());
        JsonNode bar = series.get(0);
        assertEquals("bar", bar.path("type").stringValue(null));
        assertEquals("month", bar.path("xKey").stringValue(null));
        assertEquals("revenue", bar.path("yKey").stringValue(null));
        assertEquals("Month", bar.path("xName").stringValue(null));
        assertEquals("Revenue", bar.path("yName").stringValue(null));
        assertTrue(bar.path("showInLegend").asBoolean());
        assertEquals(2, bar.path("data").size());
        assertEquals(20, bar.path("data").get(1).path("revenue").asInt());
    }

    @Test
    void emptyDataAndMissingOptionalNamesAreOmittedNotNulled() {
        JsonNode bar = initial(new AgBarChart<>("bar2", "x", "y").setData(List.of())).path("series").get(0);
        assertTrue(bar.path("data").isArray());
        assertEquals(0, bar.path("data").size());
        assertFalse(bar.has("xName"));
        assertFalse(bar.has("yName"));

        JsonNode noData = initial(new AgLineChart<>("line0", "x", "y")).path("series").get(0);
        assertFalse(noData.has("data"), "unset data must not be serialised");
    }

    @Test
    void eachConvenienceChartEmitsItsSeriesType() {
        assertEquals("line", initial(new AgLineChart<>("c1", "x", "y")).path("series").get(0).path("type").stringValue(null));
        assertEquals("area", initial(new AgAreaChart<>("c2", "x", "y")).path("series").get(0).path("type").stringValue(null));
        assertEquals("scatter", initial(new AgScatterChart<>("c3", "x", "y")).path("series").get(0).path("type").stringValue(null));

        JsonNode bubble = initial(new AgBubbleChart<>("c4", "x", "y", "size").setSizeName("Size")).path("series").get(0);
        assertEquals("bubble", bubble.path("type").stringValue(null));
        assertEquals("size", bubble.path("sizeKey").stringValue(null));
        assertEquals("Size", bubble.path("sizeName").stringValue(null));

        JsonNode pie = initial(new AgPieChart<>("c5", "amount").setCalloutLabelKey("label").setLegendItemKey("label"))
                .path("series").get(0);
        assertEquals("pie", pie.path("type").stringValue(null));
        assertEquals("amount", pie.path("angleKey").stringValue(null));
        assertEquals("label", pie.path("calloutLabelKey").stringValue(null));
        assertEquals("label", pie.path("legendItemKey").stringValue(null));

        JsonNode donut = initial(new AgDonutChart<>("c6", "amount")).path("series").get(0);
        assertEquals("donut", donut.path("type").stringValue(null));
        assertEquals("amount", donut.path("angleKey").stringValue(null));
    }

    @Test
    void combinationChartKeepsHeterogeneousSeriesInOrderAndAxes() {
        AgCombinationChart<?> chart = new AgCombinationChart<>("combo")
                .addSeries(new AgBarSeriesOptions<>().setXKey("year").setYKey("men"))
                .addSeries(new AgLineSeriesOptions<>().setXKey("year").setYKey("portions"))
                .addSeries(null); // a null series is ignored rather than failing later during serialisation
        chart.getAxes().setNumber(new AgNumberAxisOptions<>().setMin(0.0));

        JsonNode options = initial(chart);
        assertEquals(2, options.path("series").size());
        assertEquals("bar", options.path("series").get(0).path("type").stringValue(null));
        assertEquals("line", options.path("series").get(1).path("type").stringValue(null));
        assertEquals("portions", options.path("series").get(1).path("yKey").stringValue(null));
        assertEquals("number", options.path("axes").path("number").path("type").stringValue(null));
    }

    @Test
    void combinationChartWithNoSeriesProducesEmptyOptionsObject() {
        AgCombinationChart<?> chart = new AgCombinationChart<>("combo2");
        JsonNode options = initial(chart);
        assertTrue(options.isObject());
        assertFalse(options.has("series"), "no series configured must not emit a series key");
        assertFalse(options.has("axes"));

        chart.setSeries(null);
        assertTrue(chart.getSeries().isEmpty());
    }

    @Test
    void chartStylesFillTheHostElement() {
        List<String> styles = new AgBarChart<>("styled", "x", "y").styles();
        assertTrue(styles.stream().anyMatch(s -> s.contains(":host") && s.contains("display: block")), styles.toString());
    }
}
