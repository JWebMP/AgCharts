package com.jwebmp.plugins.agcharts.options.series;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

/**
 * Line Series options for AG Charts (community).
 *
 * Covers x/y keys, stacking/normalisation, names, marker, interpolation, labels, tooltip,
 * connecting missing data, highlighting, segmentation, and stroke styling.
 * @param <J> the self-referencing generic type
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class AgLineSeriesOptions<J extends AgLineSeriesOptions<J>> extends AgSeriesBaseOptions<J> {

    // --- Required keys ---
    private String xKey; // DatumKey
    private String yKey; // DatumKey

    // --- Stacking & Normalisation ---
    private Boolean stacked; // whether to stack lines
    private String stackGroup; // ID grouping stacked items
    private Number normalizedTo; // normalise stacks to this value

    // --- Identity & linkage ---
    /** Primary identifier for the series (exposed to callbacks as seriesId). */
    @JsonProperty("id")
    private String id;

    private Object context; // user context object passed to callbacks

    // --- Data/visibility/legend ---
    private List<?> data; // TDatum[]
    private Boolean visible;
    private String cursor; // CSS cursor for hovered nodes
    private Object nodeClickRange; // 'nearest' | 'exact' | number
    private Boolean showInLegend;
    private AgSeriesListeners<?> listeners;

    // --- Names for display ---
    private String xName;
    private String yName;
    private String legendItemName;

    // --- Markers & Interpolation ---
    private AgSeriesMarkerOptions<?> marker; // markers config
    private AgSeriesInterpolationOptions<?> interpolation; // line interpolation

    // --- Labels & Tooltips ---
    private String title; // series title (defaults to yName or yKey)
    // Point labels are configured via base AgSeriesBaseOptions#setLabel(AgSeriesLabelOptions)
    // tooltip options are inherited from base via setTooltip/getTooltip

    // --- Error Bars ---
    private AgErrorBarOptions<?> errorBar;

    // --- Behaviour ---
    private Boolean connectMissingData; // connect across missing points

    // --- Styling ---
    private String stroke; // series stroke color
    private Integer strokeWidth; // pixels
    private Double strokeOpacity; // 0..1
    private java.util.List<Integer> lineDash; // dash pattern
    private Integer lineDashOffset; // pixels

    private Boolean showInMiniChart;

    public AgLineSeriesOptions() {
        setType("line");
    }

    // --- getters/setters ---
    public String getXKey() {
        return xKey;
    }

    public @org.jspecify.annotations.NonNull J setXKey(String xKey) {
        this.xKey = xKey;
        return (J) this;
    }

    public String getYKey() {
        return yKey;
    }

    public @org.jspecify.annotations.NonNull J setYKey(String yKey) {
        this.yKey = yKey;
        return (J) this;
    }

    public Boolean getStacked() {
        return stacked;
    }

    public @org.jspecify.annotations.NonNull J setStacked(Boolean stacked) {
        this.stacked = stacked;
        return (J) this;
    }

    public String getStackGroup() {
        return stackGroup;
    }

    public @org.jspecify.annotations.NonNull J setStackGroup(String stackGroup) {
        this.stackGroup = stackGroup;
        return (J) this;
    }

    public Number getNormalizedTo() {
        return normalizedTo;
    }

    public @org.jspecify.annotations.NonNull J setNormalizedTo(Number normalizedTo) {
        this.normalizedTo = normalizedTo;
        return (J) this;
    }

    public String getId() {
        return id;
    }
    /** Sets the primary identifier for the series. */
    public @org.jspecify.annotations.NonNull J setId(String id) {
        this.id = id;
        return (J) this;
    }

    public Object getContext() {
        return context;
    }

    public @org.jspecify.annotations.NonNull J setContext(Object context) {
        this.context = context;
        return (J) this;
    }

    public List<?> getData() {
        return data;
    }

    public @org.jspecify.annotations.NonNull J setData(List<?> data) {
        this.data = data;
        return (J) this;
    }

    public Boolean getVisible() {
        return visible;
    }

    public @org.jspecify.annotations.NonNull J setVisible(Boolean visible) {
        this.visible = visible;
        return (J) this;
    }

    public String getCursor() {
        return cursor;
    }

    public @org.jspecify.annotations.NonNull J setCursor(String cursor) {
        this.cursor = cursor;
        return (J) this;
    }

    public Object getNodeClickRange() {
        return nodeClickRange;
    }

    public @org.jspecify.annotations.NonNull J setNodeClickRange(String range) {
        this.nodeClickRange = range;
        return (J) this;
    }

    public @org.jspecify.annotations.NonNull J setNodeClickRange(Integer pixels) {
        this.nodeClickRange = pixels;
        return (J) this;
    }

    public Boolean getShowInLegend() {
        return showInLegend;
    }

    public @org.jspecify.annotations.NonNull J setShowInLegend(Boolean showInLegend) {
        this.showInLegend = showInLegend;
        return (J) this;
    }

    public AgSeriesListeners<?> getListeners() {
        return listeners;
    }

    public @org.jspecify.annotations.NonNull J setListeners(AgSeriesListeners<?> listeners) {
        this.listeners = listeners;
        return (J) this;
    }

    public String getXName() {
        return xName;
    }

    public @org.jspecify.annotations.NonNull J setXName(String xName) {
        this.xName = xName;
        return (J) this;
    }

    public String getYName() {
        return yName;
    }

    public @org.jspecify.annotations.NonNull J setYName(String yName) {
        this.yName = yName;
        return (J) this;
    }

    public String getLegendItemName() {
        return legendItemName;
    }

    public @org.jspecify.annotations.NonNull J setLegendItemName(String legendItemName) {
        this.legendItemName = legendItemName;
        return (J) this;
    }

    public AgSeriesMarkerOptions<?> getMarker() {
        return marker;
    }

    public @org.jspecify.annotations.NonNull J setMarker(AgSeriesMarkerOptions<?> marker) {
        this.marker = marker;
        return (J) this;
    }

    public AgSeriesInterpolationOptions<?> getInterpolation() {
        return interpolation;
    }

    public @org.jspecify.annotations.NonNull J setInterpolation(AgSeriesInterpolationOptions<?> interpolation) {
        this.interpolation = interpolation;
        return (J) this;
    }

    public String getTitle() {
        return title;
    }

    public @org.jspecify.annotations.NonNull J setTitle(String title) {
        this.title = title;
        return (J) this;
    }

    public AgErrorBarOptions<?> getErrorBar() {
        return errorBar;
    }

    public @org.jspecify.annotations.NonNull J setErrorBar(AgErrorBarOptions<?> errorBar) {
        this.errorBar = errorBar;
        return (J) this;
    }

    public Boolean getConnectMissingData() {
        return connectMissingData;
    }

    public @org.jspecify.annotations.NonNull J setConnectMissingData(Boolean connectMissingData) {
        this.connectMissingData = connectMissingData;
        return (J) this;
    }

    public String getStroke() {
        return stroke;
    }

    public @org.jspecify.annotations.NonNull J setStroke(String stroke) {
        this.stroke = stroke;
        return (J) this;
    }

    public Integer getStrokeWidth() {
        return strokeWidth;
    }

    public @org.jspecify.annotations.NonNull J setStrokeWidth(Integer strokeWidth) {
        this.strokeWidth = strokeWidth;
        return (J) this;
    }

    public Double getStrokeOpacity() {
        return strokeOpacity;
    }

    public @org.jspecify.annotations.NonNull J setStrokeOpacity(Double strokeOpacity) {
        this.strokeOpacity = strokeOpacity;
        return (J) this;
    }

    public java.util.List<Integer> getLineDash() {
        return lineDash;
    }

    public @org.jspecify.annotations.NonNull J setLineDash(java.util.List<Integer> lineDash) {
        this.lineDash = lineDash;
        return (J) this;
    }

    public Integer getLineDashOffset() {
        return lineDashOffset;
    }

    public @org.jspecify.annotations.NonNull J setLineDashOffset(Integer lineDashOffset) {
        this.lineDashOffset = lineDashOffset;
        return (J) this;
    }

    public Boolean getShowInMiniChart() {
        return showInMiniChart;
    }

    public @org.jspecify.annotations.NonNull J setShowInMiniChart(Boolean showInMiniChart) {
        this.showInMiniChart = showInMiniChart;
        return (J) this;
    }
}
