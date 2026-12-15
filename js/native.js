// Wanro 15 Dec 2026: Fibraco Field as its own Android app (no Chrome, no DuckDuckGo, no Firefox).
// Inside the app the page has no browser share menu, so this gives the app's Share buttons the phone's own share sheet
// (WhatsApp, email, Drive) through the app. In a normal browser this file does nothing.
(function () {
  var isApp = /FibracoFieldApp/.test(navigator.userAgent || "");
  window.FIB_NATIVE = isApp;
  // Fibraco Master: Wanro's own view-only app that shows each person's app in turn
  window.FIB_MASTER = isApp && /FibracoMasterApp/.test(navigator.userAgent || "");
  window.FIB_SITE = "https://fibracoptyltd.github.io/fibraco-field/"; // only for the setup file and the voice engine
  window.FIB_APP_BUILD = "dev";
  if (!isApp) return;
  var P = function () { return (window.Capacitor && window.Capacitor.Plugins) || {}; };
  var b64 = function (f) { return new Promise(function (res, rej) { var r = new FileReader(); r.onload = function () { res(String(r.result).split(",")[1]); }; r.onerror = rej; r.readAsDataURL(f); }); };
  navigator.canShare = function () { return !!P().Share; };
  navigator.share = async function (d) {
    d = d || {}; var pl = P();
    if (!pl.Share) throw new Error("Share is not available");
    var uris = [];
    if (d.files && d.files.length) {
      if (!pl.Filesystem) throw new Error("Share is not available");
      for (var i = 0; i < d.files.length; i++) {
        var f = d.files[i], name = String(f.name || ("file-" + i)).replace(/[\\/:*?"<>|]+/g, "-");
        var w = await pl.Filesystem.writeFile({ path: name, data: await b64(f), directory: "CACHE" });
        uris.push(w.uri);
      }
    }
    try {
      await pl.Share.share({ title: d.title || "", text: d.text || undefined, files: uris.length ? uris : undefined, dialogTitle: "Share" });
    } catch (e) {
      if (/cancel/i.test((e && e.message) || "")) { var x = new Error("Share cancelled"); x.name = "AbortError"; throw x; }
      throw e;
    }
  };
})();
