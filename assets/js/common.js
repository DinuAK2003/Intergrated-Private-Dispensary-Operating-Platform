/* =========================================================
   CareFlow – Common helpers (used by every page)
   ---------------------------------------------------------
   - CF.t()          : get a word in the current language
   - CF.applyWords() : put translated words into the page
   - Language button (EN | සිං) and theme button (Light/Dark)
   - Mobile menu button
   - Small format helpers (money, date)
   - CF.onDataChange(): run a function when queue data changes
   ========================================================= */

const CF = (function () {
  const root = document.documentElement;

  /* ---------- 1. Language ---------- */

  // Current language: "en" or "si" (read from <html lang="...">).
  function lang() {
    return root.getAttribute("lang") === "si" ? "si" : "en";
  }

  // Get one word/sentence. "vars" fills {name} style gaps.
  // Example: CF.t("find.ahead", { n: 6 }) -> "6 patients ahead of you"
  function t(key, vars) {
    const words = CF_WORDS[lang()] || CF_WORDS.en;
    let text = words[key];
    if (text === undefined) text = CF_WORDS.en[key];   // fall back to English
    if (text === undefined) return key;                 // show the key if missing
    if (vars) {
      Object.keys(vars).forEach(function (name) {
        text = text.split("{" + name + "}").join(vars[name]);
      });
    }
    return text;
  }

  // Find every element with data-i18n="key" and set its text.
  // Also handles placeholders and aria-labels.
  function applyWords() {
    document.querySelectorAll("[data-i18n]").forEach(function (el) {
      el.textContent = t(el.getAttribute("data-i18n"));
    });
    document.querySelectorAll("[data-i18n-placeholder]").forEach(function (el) {
      el.setAttribute("placeholder", t(el.getAttribute("data-i18n-placeholder")));
    });
    document.querySelectorAll("[data-i18n-aria]").forEach(function (el) {
      el.setAttribute("aria-label", t(el.getAttribute("data-i18n-aria")));
    });

    // Show which language is active on the EN | සිං button.
    document.querySelectorAll(".lang-switch").forEach(function (btn) {
      btn.querySelector(".lang-en").classList.toggle("is-active", lang() === "en");
      btn.querySelector(".lang-si").classList.toggle("is-active", lang() === "si");
    });
  }

  // Switch EN <-> SI, save it, and redraw the words.
  function toggleLanguage() {
    const next = lang() === "en" ? "si" : "en";
    root.setAttribute("lang", next);
    try { localStorage.setItem("careflow.lang", next); } catch (e) { /* ignore */ }
    applyWords();
    // Tell the page's own script that the language changed,
    // so it can redraw text that JavaScript made (e.g. "6 patients ahead").
    document.dispatchEvent(new CustomEvent("cf:language"));
  }

  /* ---------- 2. Theme (light / dark) ---------- */

  function theme() {
    return root.getAttribute("data-theme") === "dark" ? "dark" : "light";
  }

  function toggleTheme() {
    const next = theme() === "dark" ? "light" : "dark";
    root.setAttribute("data-theme", next);
    try { localStorage.setItem("careflow.theme", next); } catch (e) { /* ignore */ }
    updateThemeButtons();
  }

  // The button shows the theme you will switch TO (like Figma: "Dark" / "Light").
  function updateThemeButtons() {
    document.querySelectorAll(".theme-switch").forEach(function (btn) {
      const label = btn.querySelector("[data-theme-label]");
      if (label) label.textContent = theme() === "dark" ? t("theme.light") : t("theme.dark");
      btn.setAttribute("aria-pressed", theme() === "dark" ? "true" : "false");
    });
  }

  /* ---------- 3. Format helpers ---------- */

  // 1250 -> "LKR 1,250.00"
  function money(amount) {
    return "LKR " + Number(amount).toLocaleString("en-LK", { minimumFractionDigits: 2, maximumFractionDigits: 2 });
  }

  // Today's date like Figma: "11 NOV 2026" (upper = true) or "11 Nov 2026".
  function dateText(date, upper) {
    const d = date || new Date();
    const months = ["Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"];
    const text = d.getDate() + " " + months[d.getMonth()] + " " + d.getFullYear();
    return upper ? text.toUpperCase() : text;
  }

  // "Available" -> "status--available" (CSS class for the coloured dot)
  function statusClass(status) {
    return "status--" + String(status).toLowerCase();
  }

  /* ---------- 4. Live updates ---------- */

  // Run "callback" when queue data changes:
  //  a) right away when another tab (e.g. the kiosk) saves new data
  //  b) every "seconds" seconds anyway (like a real live page)
  function onDataChange(callback, seconds) {
    window.addEventListener("storage", function (event) {
      if (event.key === CareFlowAPI.storageKey) callback();
    });
    setInterval(callback, (seconds || 15) * 1000);
  }

  /* ---------- 5. Wire up buttons that exist on many pages ---------- */

  function init() {
    applyWords();
    updateThemeButtons();

    document.querySelectorAll(".lang-switch").forEach(function (btn) {
      btn.addEventListener("click", toggleLanguage);
    });
    document.querySelectorAll(".theme-switch").forEach(function (btn) {
      btn.addEventListener("click", toggleTheme);
    });
    document.addEventListener("cf:language", updateThemeButtons);

    // Mobile menu: open/close the navigation on small screens.
    const menuBtn = document.querySelector(".menu-toggle");
    const header = document.querySelector(".site-header");
    if (menuBtn && header) {
      menuBtn.addEventListener("click", function () {
        const open = header.classList.toggle("is-open");
        menuBtn.setAttribute("aria-expanded", open ? "true" : "false");
      });
    }
  }

  // Start when the HTML is ready.
  if (document.readyState === "loading") {
    document.addEventListener("DOMContentLoaded", init);
  } else {
    init();
  }

  // Things other scripts may use.
  return {
    t: t,
    lang: lang,
    applyWords: applyWords,
    money: money,
    dateText: dateText,
    statusClass: statusClass,
    onDataChange: onDataChange
  };
})();
