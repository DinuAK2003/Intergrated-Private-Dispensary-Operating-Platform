/* =========================================================
   CareFlow – Theme and language start-up
   ---------------------------------------------------------
   This tiny file is loaded inside <head>, BEFORE the page is
   drawn. It sets the saved theme (light/dark) and language
   straight away, so the page does not "flash" white first.
   ========================================================= */
(function () {
  var root = document.documentElement; // the <html> element

  // 1. Theme: use the saved choice, otherwise follow the computer's setting.
  var savedTheme = null;
  try { savedTheme = localStorage.getItem("careflow.theme"); } catch (e) { /* storage blocked */ }
  var systemPrefersDark = window.matchMedia && window.matchMedia("(prefers-color-scheme: dark)").matches;
  root.setAttribute("data-theme", savedTheme || (systemPrefersDark ? "dark" : "light"));

  // 2. Language: "en" (English) or "si" (Sinhala). English is the default.
  var savedLang = null;
  try { savedLang = localStorage.getItem("careflow.lang"); } catch (e) { /* storage blocked */ }
  root.setAttribute("lang", savedLang === "si" ? "si" : "en");
})();
