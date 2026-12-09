package com.jwebmp.plugins.agcharts;

import com.jwebmp.core.Page;
import com.jwebmp.core.base.ajax.AjaxCall;
import com.jwebmp.core.base.ajax.AjaxResponse;
import com.jwebmp.core.base.angular.client.annotations.boot.NgBootConstructorBody;
import com.jwebmp.core.base.angular.client.annotations.boot.NgBootImportReference;
import com.jwebmp.core.base.angular.client.annotations.typescript.TsDependency;
import com.jwebmp.core.base.html.DivSimple;
import com.jwebmp.core.base.html.Script;
import com.jwebmp.plugins.agcharts.options.AgChartCaptionOptions;
import com.jwebmp.plugins.agcharts.options.AgChartOptions;
import com.jwebmp.plugins.agcharts.options.axes.AgAxesOptions;
import com.jwebmp.plugins.agcharts.options.axes.AgCategoryAxisOptions;
import com.jwebmp.plugins.agcharts.options.axes.AgNumberAxisOptions;
import com.jwebmp.plugins.agcharts.options.data.AgChartDataOptions;
import com.jwebmp.plugins.agcharts.options.series.AgBarSeriesOptions;
import com.jwebmp.plugins.agcharts.options.series.AgLineSeriesOptions;
import com.jwebmp.testing.BrowserFixture;
import io.smallrye.mutiny.Uni;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Writes the page the headless-browser specs in {@code src/test/browser} drive in Chrome (run them with
 * {@code node ../../testlib/browser/run.mjs .} after this test).
 * <p>
 * The AG Charts plugin only exists as a generated Angular component, {@code <ag-charts [options]="chartOptions()">}. The options the
 * component binds are what {@link AgChart#getInitialOptions} produces, serialised with {@code toJson()} and delivered over the
 * websocket. The fixture contains, for every chart, a host element and exactly that JSON, taken from the real chart classes, and the
 * packages the plugin declares on {@link AgChartsPageConfigurator}. The spec creates the charts with {@code AgCharts.create}, which
 * is what {@code ag-charts-angular} does with the same {@code options}.
 */
class AgChartsBrowserFixtureTest {

    private static final List<Map<String, Object>> SALES = List.of(row("month", "Jan", "revenue", 10), row("month", "Feb", "revenue", 25),
            row("month", "Mar", "revenue", 15));

    private static Map<String, Object> row(Object... kv) {
        Map<String, Object> row = new LinkedHashMap<>();
        for (int i = 0; i < kv.length; i += 2) {
            row.put((String) kv[i], kv[i + 1]);
        }
        return row;
    }

    /** A chart an application declares by overriding {@code getInitialOptions}: title, a bar and a line series and explicit axes. */
    static class SalesCombo extends AgChart<SalesCombo> {
        SalesCombo(String id) {
            super(id);
        }

        @Override
        public Uni<AgChartOptions<?>> getInitialOptions(AjaxCall<?> call, AjaxResponse<?> response) {
            return Uni.createFrom().item(() -> {
                AgBarSeriesOptions<?> bar = new AgBarSeriesOptions<>().setXKey("month").setYKey("revenue").setYName("Revenue");
                AgLineSeriesOptions<?> line = new AgLineSeriesOptions<>().setXKey("month").setYKey("target").setYName("Target");
                AgAxesOptions<?> axes = new AgAxesOptions<>();
                axes.setCategory(new AgCategoryAxisOptions<>());
                axes.setNumber(new AgNumberAxisOptions<>().setMin(0.0).setMax(40.0));
                return new AgChartOptions<>()
                        .setTitle(new AgChartCaptionOptions<>().setText("Sales"))
                        .setData(new AgChartDataOptions<>().setValue(List.of(row("month", "Jan", "revenue", 10, "target", 12),
                                row("month", "Feb", "revenue", 25, "target", 20), row("month", "Mar", "revenue", 15, "target", 22))))
                        .setSeries(List.of(bar, line))
                        .setAxes(axes);
            });
        }
    }

    @Test
    @DisplayName("Every chart type the plugin ships, empty and combined charts, for the browser")
    void chartsFixture() throws Exception {
        Map<String, AgChart<?>> charts = new LinkedHashMap<>();
        charts.put("bar", new AgBarChart<>("bar", "month", "revenue").setXName("Month").setYName("Revenue").setData(SALES));
        charts.put("line", new AgLineChart<>("line", "month", "revenue").setData(SALES));
        charts.put("area", new AgAreaChart<>("area", "month", "revenue").setData(SALES));
        charts.put("scatter", new AgScatterChart<>("scatter", "month", "revenue").setData(
                List.of(row("month", 1, "revenue", 10), row("month", 2, "revenue", 25), row("month", 3, "revenue", 15))));
        charts.put("bubble", new AgBubbleChart<>("bubble", "x", "y", "size").setData(
                List.of(row("x", 1, "y", 10, "size", 5), row("x", 2, "y", 25, "size", 15))));
        charts.put("pie", new AgPieChart<>("pie", "revenue").setCalloutLabelKey("month").setData(SALES));
        charts.put("donut", new AgDonutChart<>("donut", "revenue").setData(SALES));
        charts.put("empty", new AgBarChart<>("empty", "month", "revenue").setData(List.of()));
        charts.put("nodata", new AgLineChart<>("nodata", "month", "revenue"));
        charts.put("combo", new SalesCombo("combo"));

        Page<?> page = new Page<>();
        page.getOptions().setDynamicRender(false);
        page.getOptions().setTitle("AG Charts");
        DivSimple<?> body = new DivSimple<>();
        StringBuilder script = new StringBuilder("window.chartOptions = {");
        StringBuilder tags = new StringBuilder("window.chartTags = {");
        boolean first = true;
        for (Map.Entry<String, AgChart<?>> e : charts.entrySet()) {
            AgChart<?> chart = e.getValue();
            AgChartOptions<?> options = chart.getInitialOptions(null, null).await().indefinitely();
            String html = chart.toString(true);
            assertTrue(html.contains("<ag-charts") && html.contains("[options]=\"chartOptions()\""), html);
            script.append(first ? "" : ",").append('"').append(e.getKey()).append("\":").append(options.toJson());
            tags.append(first ? "" : ",").append('"').append(e.getKey()).append("\":true");
            first = false;
            body.add(new DivSimple<>().setID(e.getKey()).addStyle("height", "260px").addStyle("width", "600px"));
        }
        script.append("};\n").append(tags).append("};");
        page.getBody().add(body);
        page.getBody().add(new Script<>().setText(script.toString()));

        Map<String, String> dependencies = new TreeMap<>();
        for (TsDependency d : AgChartsPageConfigurator.class.getAnnotationsByType(TsDependency.class)) {
            dependencies.put(d.value(), d.version());
        }
        assertEquals("^14.3.0", dependencies.get("ag-charts-community"));

        // the page configurator's boot imports and boot statement, which register the community modules
        StringBuilder module = new StringBuilder("<script type=\"module\" id=\"plugin-imports\">\n");
        for (NgBootImportReference ref : AgChartsPageConfigurator.class.getAnnotationsByType(NgBootImportReference.class)) {
            module.append("import { ").append(ref.value()).append(" } from '").append(ref.reference()).append("';\n");
        }
        for (NgBootConstructorBody boot : AgChartsPageConfigurator.class.getAnnotationsByType(NgBootConstructorBody.class)) {
            module.append(boot.value()).append('\n');
        }
        // ag-charts-angular's AgCharts component creates its chart with the AgCharts facade of the community package
        module.append("import { AgCharts } from 'ag-charts-community';\nwindow.AgCharts = AgCharts;\nwindow.agChartsReady = true;\n</script>\n");
        assertTrue(module.toString().contains("AgChartsModuleRegistry.registerModules([AgChartsAllCommunityModule]);"), module.toString());

        String html = page.toString(true);
        assertTrue(html.indexOf("</head>") > 0 && html.indexOf("</head>") < html.indexOf("<body"), "head must precede the body: " + html);
        html = html.replace("</body>", module + "</body>");
        BrowserFixture.write("agcharts-charts", html, dependencies);
    }
}
