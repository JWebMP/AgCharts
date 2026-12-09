import test from 'node:test';
import assert from 'node:assert/strict';
import { open, ready, assertCleanLoad, closeBrowser } from './support.mjs';

test.after(closeBrowser);

/**
 * What ag-charts-angular does with the options the component binds: AgCharts.create({ ...options, container }), then update(options)
 * when the bound options change and destroy() when the component is destroyed. The options are the plugin's own toJson() output.
 */
const INIT = `window.charts = {};
window.make = (id, extra = {}) => {
  const options = { ...structuredClone(window.chartOptions[id]), animation: { enabled: false }, ...extra, container: document.getElementById(id) };
  return window.charts[id] = window.AgCharts.create(options);
};
window.hash = async (id) => { const url = await window.charts[id].getImageDataURL({ width: 600, height: 260 }); let h = 0; for (let i = 0; i < url.length; i++) h = (h * 31 + url.charCodeAt(i)) | 0; return h; };`;

async function loaded(options) {
  const f = await open('agcharts-charts', options);
  await ready(f, 'agChartsReady');
  await f.page.evaluate(INIT);
  return f;
}
const agMessages = (f) => f.consoleMessages.filter((m) => /AG Charts|ag-charts/i.test(m) || /^(warning|error):/i.test(m));

test('the plugin boot block registers the community modules and every chart type the plugin ships renders from its own options', async () => {
  const f = await loaded();
  try {
    assertCleanLoad(f);
    const r = await f.page.evaluate(async () => {
      const out = {};
      for (const id of Object.keys(window.chartOptions)) {
        const chart = window.make(id);
        await chart.waitForUpdate();
        const o = chart.getOptions();
        out[id] = { canvases: document.querySelectorAll('#' + id + ' canvas').length, types: (o.series ?? []).map((s) => s.type), dataRows: (o.series?.[0]?.data ?? o.data ?? []).length };
      }
      return out;
    });
    for (const id of Object.keys(r)) assert.equal(r[id].canvases, 1, id + ' draws exactly one canvas');
    assert.deepEqual(r.bar.types, ['bar']);
    assert.deepEqual(r.line.types, ['line']);
    assert.deepEqual(r.area.types, ['area']);
    assert.deepEqual(r.scatter.types, ['scatter']);
    assert.deepEqual(r.bubble.types, ['bubble']);
    assert.deepEqual(r.pie.types, ['pie']);
    assert.deepEqual(r.donut.types, ['donut']);
    assert.deepEqual(r.combo.types, ['bar', 'line'], 'a combination keeps its series in order');
    assert.equal(r.bar.dataRows, 3);
    assert.equal(r.bubble.dataRows, 2);
    assert.equal(r.empty.dataRows, 0);
    assert.deepEqual(agMessages(f), [], 'AG Charts must not report any option the plugin renders: ' + JSON.stringify(agMessages(f)));
    assert.deepEqual(f.pageErrors, []);
    assert.deepEqual(f.consoleErrors, []);
  } finally { await f.close(); }
});

test('chart level data, axes and title the plugin renders are applied by AG Charts and not ignored', async () => {
  const f = await loaded();
  try {
    const r = await f.page.evaluate(async () => {
      const chart = window.make('combo');
      await chart.waitForUpdate();
      const o = chart.getOptions();
      // an axis limit only changes the picture if the axes option was understood: compare with a wider limit
      const same = await window.hash('combo');
      const wide = window.make('combo', { axes: { category: { type: 'category' }, number: { type: 'number', min: 0, max: 1000 } } });
      await wide.waitForUpdate();
      window.charts.wide = wide;
      return { dataIsArray: Array.isArray(o.data), rows: o.data?.length, title: o.title?.text, axes: Object.keys(o.axes ?? {}), max: o.axes?.number?.max,
        axisChangesPicture: same !== await (async () => { const u = await wide.getImageDataURL({ width: 600, height: 260 }); let h = 0; for (let i = 0; i < u.length; i++) h = (h * 31 + u.charCodeAt(i)) | 0; return h; })() };
    });
    assert.equal(r.dataIsArray, true, 'the chart level data must reach AG Charts as an array');
    assert.equal(r.rows, 3);
    assert.equal(r.title, 'Sales');
    assert.deepEqual(r.axes.sort(), ['category', 'number']);
    assert.equal(r.max, 40);
    assert.equal(r.axisChangesPicture, true);
    assert.deepEqual(agMessages(f), [], JSON.stringify(agMessages(f)));
  } finally { await f.close(); }
});

test('empty data and missing data draw an empty chart without any message or error', async () => {
  const f = await loaded();
  try {
    const r = await f.page.evaluate(async () => {
      const out = {};
      for (const id of ['empty', 'nodata']) {
        const chart = window.make(id); await chart.waitForUpdate();
        out[id] = { canvases: document.querySelectorAll('#' + id + ' canvas').length, series: chart.getOptions().series.length };
      }
      // the same chart gets rows later, as when the websocket delivers the data after the options
      const filled = structuredClone(window.chartOptions.bar);
      const before = await window.hash('empty');
      await window.charts.empty.update({ ...window.chartOptions.empty, animation: { enabled: false }, container: document.getElementById('empty'), series: [{ ...window.chartOptions.empty.series[0], data: filled.series[0].data }] });
      await window.charts.empty.waitForUpdate();
      out.changed = before !== await window.hash('empty');
      out.rows = window.charts.empty.getOptions().series[0].data.length;
      return out;
    });
    assert.deepEqual(r.empty, { canvases: 1, series: 1 });
    assert.deepEqual(r.nodata, { canvases: 1, series: 1 });
    assert.equal(r.changed, true, 'rows supplied after the first render are drawn');
    assert.equal(r.rows, 3);
    assert.deepEqual(agMessages(f), [], JSON.stringify(agMessages(f)));
    assert.deepEqual(f.pageErrors, []);
  } finally { await f.close(); }
});

test('updating the options after the first render, as the generated component does on every pushed payload', async () => {
  const f = await loaded();
  try {
    const r = await f.page.evaluate(async () => {
      const chart = window.make('bar'); await chart.waitForUpdate();
      const first = await window.hash('bar');
      const options = chart.getOptions();
      // handleDataEvent: replace the first series' data, keep everything else
      const rows = [{ month: 'Jan', revenue: 5 }, { month: 'Feb', revenue: 50 }];
      await chart.update({ ...window.chartOptions.bar, animation: { enabled: false }, container: document.getElementById('bar'), series: [{ ...window.chartOptions.bar.series[0], data: rows }] });
      await chart.waitForUpdate();
      const out = { rows: chart.getOptions().series[0].data.length, changed: first !== await window.hash('bar'), canvases: document.querySelectorAll('#bar canvas').length };
      // handleOptionsEvent: a new options object, here a different series type
      await chart.update({ ...window.chartOptions.line, animation: { enabled: false }, container: document.getElementById('bar') });
      await chart.waitForUpdate();
      out.type = chart.getOptions().series[0].type;
      out.canvasesAfterTypeChange = document.querySelectorAll('#bar canvas').length;
      return out;
    });
    assert.equal(r.rows, 2);
    assert.equal(r.changed, true);
    assert.equal(r.canvases, 1);
    assert.equal(r.type, 'line');
    assert.equal(r.canvasesAfterTypeChange, 1, 'updating reuses the one chart');
    assert.deepEqual(agMessages(f), [], JSON.stringify(agMessages(f)));
    assert.deepEqual(f.pageErrors, []);
  } finally { await f.close(); }
});

test('destroy removes the chart from its host, destroying twice is harmless and the host can be created again', async () => {
  const f = await loaded();
  try {
    const r = await f.page.evaluate(async () => {
      // destroy() returns at once; AG Charts removes its DOM on the next tick
      const tick = () => new Promise((r) => setTimeout(r, 150));
      const out = { before: 0 };
      const chart = window.make('pie'); await chart.waitForUpdate();
      out.before = document.querySelectorAll('#pie canvas').length;
      chart.destroy(); await tick();
      out.after = { canvases: document.querySelectorAll('#pie canvas').length, children: document.getElementById('pie').children.length };
      try { chart.destroy(); await tick(); out.second = 'no throw'; } catch (e) { out.second = 'threw ' + e.message; }
      const again = window.make('pie'); await again.waitForUpdate();
      out.recreated = document.querySelectorAll('#pie canvas').length;
      again.destroy(); await tick();
      // repeated initialisation: ten create/destroy cycles leave one chart and nothing behind
      for (let i = 0; i < 10; i++) { const c = window.make('pie'); await c.waitForUpdate(); c.destroy(); await tick(); }
      const last = window.make('pie'); await last.waitForUpdate();
      out.afterCycles = { canvases: document.querySelectorAll('#pie canvas').length, children: document.getElementById('pie').children.length };
      return out;
    });
    assert.equal(r.before, 1);
    assert.deepEqual(r.after, { canvases: 0, children: 0 });
    assert.equal(r.second, 'no throw');
    assert.equal(r.recreated, 1, JSON.stringify(r));
    assert.equal(r.afterCycles.canvases, 1, JSON.stringify(r));
    assert.deepEqual(agMessages(f), [], JSON.stringify(agMessages(f)));
    assert.deepEqual(f.pageErrors, []);
  } finally { await f.close(); }
});

test('series events fire: clicking a bar of the plugin chart reports the datum', async () => {
  const f = await loaded();
  try {
    await f.page.evaluate(async () => {
      window.clicks = [];
      const chart = window.make('bar', { listeners: { seriesNodeClick: (e) => window.clicks.push({ month: e.datum.month, revenue: e.datum.revenue }) } });
      await chart.waitForUpdate();
    });
    const box = await f.page.locator('#bar canvas').boundingBox();
    // the bars sit on the x axis in the lower part of the plot area: sweep it until a bar is hit
    outer: for (let y = box.y + box.height - 50; y > box.y + 20; y -= 12) {
      for (let x = box.x + 60; x < box.x + box.width - 20; x += 25) {
        await f.page.mouse.click(x, y);
        if ((await f.page.evaluate(() => window.clicks.length)) > 0) break outer;
      }
    }
    const clicks = await f.page.evaluate(() => window.clicks);
    assert.ok(clicks.length > 0, 'a click on a bar must reach the seriesNodeClick listener');
    assert.ok(['Jan', 'Feb', 'Mar'].includes(clicks[0].month), JSON.stringify(clicks));
    assert.deepEqual(f.pageErrors, []);
  } finally { await f.close(); }
});

test('malformed options are reported by AG Charts and do not throw or break the next chart', async () => {
  const f = await loaded();
  try {
    const r = await f.page.evaluate(async () => {
      const out = {};
      // the shape the plugin used to render for chart level data: an object wrapping the array
      const old = window.make('bar', { data: { value: [{ month: 'Jan', revenue: 1 }] } });
      await old.waitForUpdate();
      out.objectData = typeof old.getOptions().data;
      old.destroy();
      try { const unknown = window.make('line', { series: [{ type: 'nonsense', xKey: 'a', yKey: 'b' }] }); await unknown.waitForUpdate(); out.unknown = 'no throw'; unknown.destroy(); } catch (e) { out.unknown = 'threw'; }
      try { const noHost = window.AgCharts.create({ ...structuredClone(window.chartOptions.bar), container: null }); noHost.destroy(); out.noContainer = 'no throw'; } catch (e) { out.noContainer = 'threw'; }
      const ok = window.make('area'); await ok.waitForUpdate();
      out.next = document.querySelectorAll('#area canvas').length;
      return out;
    });
    assert.equal(r.next, 1, 'a chart created after malformed ones still renders');
    assert.ok(agMessages(f).some((m) => /expecting an array/.test(m)), 'the old {value: [...]} data shape is rejected by AG Charts: ' + JSON.stringify(agMessages(f)));
    assert.ok(agMessages(f).some((m) => /nonsense|series/i.test(m)) || r.unknown === 'threw', 'an unknown series type is reported: ' + JSON.stringify({ r, msgs: agMessages(f) }));
    assert.deepEqual(f.pageErrors, []);
  } finally { await f.close(); }
});

test('without the ag-charts-community module the plugin boot block fails loudly (regression guard)', async () => {
  const probe = await open('agcharts-charts');
  const entry = await probe.page.evaluate(() => JSON.parse(document.querySelector('script[type=importmap]').textContent).imports['ag-charts-community']);
  await probe.close();
  const f = await open('agcharts-charts', { extraRoutes: { [entry]: (req, res) => { res.writeHead(404); res.end('gone'); return true; } } });
  try {
    await f.page.waitForTimeout(1500);
    assert.equal(await f.page.evaluate(() => window.agChartsReady === true), false, 'the module must not run');
    assert.ok(f.failedRequests.length > 0 || f.pageErrors.length + f.consoleErrors.length > 0);
  } finally { await f.close(); }
});
