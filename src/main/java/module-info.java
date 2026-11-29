import com.guicedee.client.services.config.IGuiceScanModuleInclusions;
import com.jwebmp.core.services.IPageConfigurator;
import com.jwebmp.plugins.agcharts.AgChartsPageConfigurator;
import com.jwebmp.plugins.agcharts.implementations.AgChartsInclusionsModule;

module com.jwebmp.plugins.agcharts {
    exports com.jwebmp.plugins.agcharts;
    exports com.jwebmp.plugins.agcharts.options;
    exports com.jwebmp.plugins.agcharts.options.axes;
    exports com.jwebmp.plugins.agcharts.options.legend;
    exports com.jwebmp.plugins.agcharts.options.legend.gradient;
    exports com.jwebmp.plugins.agcharts.options.formatters;
    exports com.jwebmp.plugins.agcharts.options.series;
    exports com.jwebmp.plugins.agcharts.options.series.fills;
    exports com.jwebmp.plugins.agcharts.options.theme;
    exports com.jwebmp.plugins.agcharts.options.locale;
    exports com.jwebmp.plugins.agcharts.options.tooltip;
    exports com.jwebmp.plugins.agcharts.options.overlays;
    exports com.jwebmp.plugins.agcharts.options.navigator;
    exports com.jwebmp.plugins.agcharts.options.highlight;
    exports com.jwebmp.plugins.agcharts.options.animation;
    exports com.jwebmp.plugins.agcharts.options.zoom;
    exports com.jwebmp.plugins.agcharts.options.ranges;
    exports com.jwebmp.plugins.agcharts.options.sync;
    exports com.jwebmp.plugins.agcharts.options.contextmenu;
    exports com.jwebmp.plugins.agcharts.options.datasource;
    exports com.jwebmp.plugins.agcharts.options.keyboard;
    exports com.jwebmp.plugins.agcharts.options.touch;
    exports com.jwebmp.plugins.agcharts.options.listeners;
    exports com.jwebmp.plugins.agcharts.options.formatter;
    exports com.jwebmp.plugins.agcharts.options.container;
    exports com.jwebmp.plugins.agcharts.options.data;
    exports com.jwebmp.plugins.agcharts.options.annotations;
    exports com.jwebmp.plugins.agcharts.options.initialstate;
    exports com.jwebmp.plugins.agcharts.options.misc;

    requires com.jwebmp.core.angular;

    provides IPageConfigurator with
            AgChartsPageConfigurator;
    provides IGuiceScanModuleInclusions with
            AgChartsInclusionsModule;

    opens com.jwebmp.plugins.agcharts to
            com.google.guice,
            tools.jackson.databind,
            com.jwebmp.core;
    opens com.jwebmp.plugins.agcharts.options to
            com.google.guice,
            tools.jackson.databind,
            com.jwebmp.core;
    opens com.jwebmp.plugins.agcharts.options.axes to
            com.google.guice,
            tools.jackson.databind,
            com.jwebmp.core;
    opens com.jwebmp.plugins.agcharts.options.legend to
            com.google.guice,
            tools.jackson.databind,
            com.jwebmp.core;
    opens com.jwebmp.plugins.agcharts.options.legend.gradient to
            com.google.guice,
            tools.jackson.databind,
            com.jwebmp.core;
    opens com.jwebmp.plugins.agcharts.options.formatters to
            com.google.guice,
            tools.jackson.databind,
            com.jwebmp.core;
    opens com.jwebmp.plugins.agcharts.options.series to
            com.google.guice,
            tools.jackson.databind,
            com.jwebmp.core;
    opens com.jwebmp.plugins.agcharts.options.series.fills to
            com.google.guice,
            tools.jackson.databind,
            com.jwebmp.core;
    opens com.jwebmp.plugins.agcharts.options.theme to
            com.google.guice,
            tools.jackson.databind,
            com.jwebmp.core;
    opens com.jwebmp.plugins.agcharts.options.locale to
            com.google.guice,
            tools.jackson.databind,
            com.jwebmp.core;
    opens com.jwebmp.plugins.agcharts.options.tooltip to
            com.google.guice,
            tools.jackson.databind,
            com.jwebmp.core;
    opens com.jwebmp.plugins.agcharts.options.overlays to
            com.google.guice,
            tools.jackson.databind,
            com.jwebmp.core;
    opens com.jwebmp.plugins.agcharts.options.navigator to
            com.google.guice,
            tools.jackson.databind,
            com.jwebmp.core;
    opens com.jwebmp.plugins.agcharts.options.highlight to
            com.google.guice,
            tools.jackson.databind,
            com.jwebmp.core;
    opens com.jwebmp.plugins.agcharts.options.animation to
            com.google.guice,
            tools.jackson.databind,
            com.jwebmp.core;
    opens com.jwebmp.plugins.agcharts.options.zoom to
            com.google.guice,
            tools.jackson.databind,
            com.jwebmp.core;
    opens com.jwebmp.plugins.agcharts.options.ranges to
            com.google.guice,
            tools.jackson.databind,
            com.jwebmp.core;
    opens com.jwebmp.plugins.agcharts.options.sync to
            com.google.guice,
            tools.jackson.databind,
            com.jwebmp.core;
    opens com.jwebmp.plugins.agcharts.options.contextmenu to
            com.google.guice,
            tools.jackson.databind,
            com.jwebmp.core;
    opens com.jwebmp.plugins.agcharts.options.datasource to
            com.google.guice,
            tools.jackson.databind,
            com.jwebmp.core;
    opens com.jwebmp.plugins.agcharts.options.keyboard to
            com.google.guice,
            tools.jackson.databind,
            com.jwebmp.core;
    opens com.jwebmp.plugins.agcharts.options.touch to
            com.google.guice,
            tools.jackson.databind,
            com.jwebmp.core;
    opens com.jwebmp.plugins.agcharts.options.listeners to
            com.google.guice,
            tools.jackson.databind,
            com.jwebmp.core;
    opens com.jwebmp.plugins.agcharts.options.formatter to
            com.google.guice,
            tools.jackson.databind,
            com.jwebmp.core;
    opens com.jwebmp.plugins.agcharts.options.container to
            com.google.guice,
            tools.jackson.databind,
            com.jwebmp.core;
    opens com.jwebmp.plugins.agcharts.options.data to
            com.google.guice,
            tools.jackson.databind,
            com.jwebmp.core;
    opens com.jwebmp.plugins.agcharts.options.annotations to
            com.google.guice,
            tools.jackson.databind,
            com.jwebmp.core;
    opens com.jwebmp.plugins.agcharts.options.initialstate to
            com.google.guice,
            tools.jackson.databind,
            com.jwebmp.core;
    opens com.jwebmp.plugins.agcharts.options.misc to
            com.google.guice,
            tools.jackson.databind,
            com.jwebmp.core;
    opens com.jwebmp.plugins.agcharts.implementations to
            com.google.guice;
}
