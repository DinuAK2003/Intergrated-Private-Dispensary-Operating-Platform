/* =========================================================
   CareFlow – "Find your queue" page script
   ---------------------------------------------------------
   1. Check the mobile number and queue number the patient typed.
   2. Ask the Queue service: GET /api/queue/lookup
   3. Show the result (or a friendly "not found" message).
   4. Keep the result live: refresh every 15 seconds.
   The last search is kept in sessionStorage, so it is still
   there if the patient refreshes the page (but it is gone when
   the browser tab is closed – good for privacy).
   ========================================================= */

(function () {
  const form = document.getElementById("find-form");
  const mobileInput = document.getElementById("mobile");
  const numberInput = document.getElementById("queue-number");
  const button = document.getElementById("find-button");

  const el = {
    mobileError: document.getElementById("mobile-error"),
    numberError: document.getElementById("number-error"),
    nowSeeing: document.getElementById("now-seeing"),
    doctorLine: document.getElementById("doctor-line"),
    empty: document.getElementById("result-empty"),
    error: document.getElementById("result-error"),
    found: document.getElementById("result-found"),
    welcome: document.getElementById("welcome"),
    status: document.getElementById("entry-status"),
    number: document.getElementById("my-number"),
    progress: document.getElementById("progress"),
    progressFill: document.getElementById("progress-fill"),
    ahead: document.getElementById("ahead"),
    waitLine: document.getElementById("wait-line"),
    visitLine: document.getElementById("visit-line"),
    smsLine: document.getElementById("sms-line")
  };

  const SAVED_SEARCH = "careflow.findQueue";
  let search = null;      // { mobile, number } the patient searched for
  let lastResult = null;  // last answer from the API
  let lastDoctor = null;  // last doctor status

  /* ---------- 1. Show / hide an error under an input ---------- */
  function setError(input, errorEl, messageKey) {
    if (messageKey) {
      errorEl.textContent = CF.t(messageKey);
      errorEl.hidden = false;
      input.setAttribute("aria-invalid", "true");   // red border (base.css)
    } else {
      errorEl.hidden = true;
      input.removeAttribute("aria-invalid");
    }
  }

  /* ---------- 2. When the form is sent ---------- */
  form.addEventListener("submit", async function (event) {
    event.preventDefault(); // stay on this page

    const mobile = CareFlowAPI.normaliseMobile(mobileInput.value);
    const number = CareFlowAPI.normaliseQueueNumber(numberInput.value);

    setError(mobileInput, el.mobileError, mobile ? null : "find.badMobile");
    setError(numberInput, el.numberError, number ? null : "find.badNumber");
    if (!mobile) { mobileInput.focus(); return; }
    if (!number) { numberInput.focus(); return; }

    // Show the numbers in a tidy way inside the inputs.
    mobileInput.value = CareFlowAPI.formatMobile(mobile);
    numberInput.value = number;

    search = { mobile: mobile, number: number };
    try { sessionStorage.setItem(SAVED_SEARCH, JSON.stringify(search)); } catch (e) { /* ignore */ }

    // Button "loading" state.
    button.disabled = true;
    button.textContent = CF.t("find.searching");
    await refreshResult();
    button.disabled = false;

    // On phones the result card is below the form, so scroll down to it.
    if (window.innerWidth < 900) {
      document.getElementById("result").scrollIntoView({ behavior: "smooth", block: "start" });
    }
    button.textContent = CF.t("find.button");
  });

  /* ---------- 3. Ask the API for the patient's place ---------- */
  async function refreshResult() {
    if (!search) return;
    try {
      lastResult = await CareFlowAPI.findMyQueue(search.mobile, search.number);
      drawResult();
    } catch (error) {
      showError("home.loadError");
    }
  }

  function showError(key) {
    el.empty.hidden = true;
    el.found.hidden = true;
    el.error.hidden = false;
    el.error.textContent = CF.t(key);
  }

  /* ---------- 4. Draw the result card ---------- */
  function drawResult() {
    if (!search) return;
    if (!lastResult) { showError("find.notFound"); return; }

    const r = lastResult;
    el.empty.hidden = true;
    el.error.hidden = true;
    el.found.hidden = false;

    el.welcome.textContent = CF.t("find.welcome", { name: r.firstName });
    el.status.textContent = CF.t("status." + r.status);
    el.status.className = "status status--pill " + CF.statusClass(r.status);
    el.number.textContent = r.queueNumber;

    // Progress bar: 0% = just joined, 100% = your turn.
    const percent = Math.round(r.progress * 100);
    el.progressFill.style.width = percent + "%";
    el.progress.setAttribute("aria-valuenow", String(percent));

    // The big line changes with the status.
    if (r.status === "Waiting") {
      if (r.ahead === 0) el.ahead.textContent = CF.t("find.aheadNone");
      else if (r.ahead === 1) el.ahead.textContent = CF.t("find.aheadOne");
      else el.ahead.textContent = CF.t("find.ahead", { n: r.ahead });
      el.waitLine.hidden = false;
      el.waitLine.textContent = CF.t("find.wait", { n: r.estimatedMinutes });
    } else if (r.status === "Called") {
      el.ahead.textContent = CF.t("find.calledTitle");
      el.waitLine.hidden = false;
      el.waitLine.textContent = CF.t("find.calledText", { place: CF.t("place." + r.visitType) });
    } else {
      el.ahead.textContent = CF.t("status." + r.status);
      el.waitLine.hidden = false;
      el.waitLine.textContent = CF.t(r.status === "Completed" ? "find.doneText" : "find.cancelText");
    }

    // Which visit? Doctor visits also show the doctor's name.
    const visitKey = { doctor: "find.consult", medicine: "find.medicine", lab: "find.lab" }[r.visitType];
    el.visitLine.textContent = r.visitType === "doctor"
      ? CareFlowAPI.settings.doctorName + " · " + CF.t(visitKey)
      : CF.t(visitKey);

    // SMS box: green when on, grey when off. Hidden when the visit is over.
    const visitOver = r.status === "Completed" || r.status === "Cancelled";
    el.smsLine.hidden = visitOver;
    el.smsLine.textContent = CF.t(r.smsOptIn ? "find.smsOn" : "find.smsOff");
    el.smsLine.className = "notice " + (r.smsOptIn ? "notice--ok" : "notice--info");
  }

  /* ---------- 5. "Now seeing" box (live) ---------- */
  async function refreshNowSeeing() {
    try {
      const [queue, doctor] = await Promise.all([
        CareFlowAPI.getQueueSummary(),
        CareFlowAPI.getDoctorAvailability()
      ]);
      el.nowSeeing.textContent = queue.nowSeeing || "—";
      lastDoctor = doctor;
      drawDoctorLine();
    } catch (error) {
      console.error(error);
    }
  }

  function drawDoctorLine() {
    if (!lastDoctor) return;
    const keys = { Available: "find.docAvailable", Busy: "find.docBusy", Unavailable: "find.docAway" };
    el.doctorLine.textContent = CF.t(keys[lastDoctor.status], { doctor: lastDoctor.doctorName });
    el.doctorLine.className = "status " + CF.statusClass(lastDoctor.status);
  }

  /* ---------- 6. Start ---------- */
  function refreshAll() {
    refreshNowSeeing();
    refreshResult();
  }

  // Bring back the last search (if the page was refreshed).
  try {
    search = JSON.parse(sessionStorage.getItem(SAVED_SEARCH));
  } catch (e) {
    search = null;
  }
  if (search) {
    mobileInput.value = CareFlowAPI.formatMobile(search.mobile);
    numberInput.value = search.number;
  }

  refreshAll();
  CF.onDataChange(refreshAll, 15);

  // When EN/SI changes, redraw the text made by JavaScript.
  document.addEventListener("cf:language", function () {
    button.textContent = CF.t("find.button");
    drawResult();
    drawDoctorLine();
    // Re-translate any error message that is showing.
    if (!el.mobileError.hidden) setError(mobileInput, el.mobileError, "find.badMobile");
    if (!el.numberError.hidden) setError(numberInput, el.numberError, "find.badNumber");
  });
})();
