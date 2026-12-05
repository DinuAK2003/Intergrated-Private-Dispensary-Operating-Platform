/* =========================================================
   CareFlow – Registration kiosk script
   ---------------------------------------------------------
   The kiosk is a "wizard": one step at a time, 6 steps.
   We keep everything the patient enters in ONE object called
   "visit". At step 5 we send it to the Queue service, which
   returns the queue number for the ticket (step 6).

   Privacy rules for a public screen:
   - Only the FIRST name is shown after typing a mobile number.
   - A returning patient must type their date of birth; we
     never show the saved date of birth on the screen.
   - The screen goes back to "Welcome" by itself if nobody
     touches it, and 10 seconds after the ticket is shown.
   ========================================================= */

(function () {
  /* -------------------------------------------------------
     1. Settings
     ------------------------------------------------------- */
  const TOTAL_STEPS = 6;
  const TICKET_SECONDS = 10;        // Figma: "Returns to welcome in 10 seconds"
  const IDLE_WARNING_SECONDS = 60;  // show "Are you still there?" after 60s
  const IDLE_RESET_SECONDS = 75;    // go back to Welcome after 75s

  /* -------------------------------------------------------
     2. The data for this visit (starts empty)
     ------------------------------------------------------- */
  let visit = emptyVisit();

  function emptyVisit() {
    return {
      step: 1,
      visitType: null,       // "doctor" | "medicine" | "lab"
      mobileDigits: "",      // what was typed, e.g. "0771234567"
      patient: null,         // returning patient found by mobile (or null)
      dobVerified: false,    // true after the date of birth matched
      fullName: "",
      dob: "",
      sex: "",
      area: "",
      smsOptIn: true,
      ticket: null           // answer from the Queue service
    };
  }

  /* -------------------------------------------------------
     3. Short helpers to find things on the page
     ------------------------------------------------------- */
  const $ = function (selector) { return document.querySelector(selector); };
  const steps = document.querySelectorAll(".k-step");
  const progressParts = document.querySelectorAll(".k-progress li");

  /* -------------------------------------------------------
     4. Moving between steps
     ------------------------------------------------------- */
  function goTo(stepNumber) {
    visit.step = stepNumber;

    // Show only the section for this step.
    steps.forEach(function (section) {
      section.hidden = Number(section.dataset.step) !== stepNumber;
    });

    // Progress bar: colour the parts up to this step.
    progressParts.forEach(function (part, index) {
      part.classList.toggle("is-done", index < stepNumber);
    });
    drawStepLabel();

    // The ticket screen has no progress bar (Figma).
    $("#progress-wrap").hidden = stepNumber === 6;

    // Prepare the step that is now on screen.
    if (stepNumber === 2) prepareStep2();
    if (stepNumber === 3) drawMobile();
    if (stepNumber === 4) prepareStep4();
    if (stepNumber === 5) drawSummary();

    // Move keyboard/screen-reader focus to the new title.
    const title = document.querySelector('.k-step[data-step="' + stepNumber + '"] h1');
    if (title) {
      title.setAttribute("tabindex", "-1");
      title.focus({ preventScroll: true });
    }
    window.scrollTo(0, 0);
  }

  function drawStepLabel() {
    $("#step-label").textContent = CF.t("k.step", { n: visit.step });
  }

  // Start again from the beginning (clears all personal data).
  function resetKiosk() {
    stopTicketCountdown();
    visit = emptyVisit();
    document.querySelectorAll('input[name="visitType"]').forEach(function (r) { r.checked = false; });
    $("#details-form").reset();
    clearAllErrors();
    $("#s2-next").disabled = true;
    $("#s5-error").hidden = true;
    $("#timeout-warning").hidden = true;
    goTo(1);
  }

  // Every "Back" button goes one step back.
  document.querySelectorAll("[data-back]").forEach(function (btn) {
    btn.addEventListener("click", function () { goTo(visit.step - 1); });
  });

  /* -------------------------------------------------------
     STEP 1 – Welcome
     ------------------------------------------------------- */
  $("#start-btn").addEventListener("click", function () { goTo(2); });

  /* -------------------------------------------------------
     STEP 2 – Visit type
     ------------------------------------------------------- */
  async function prepareStep2() {
    // If the doctor is unavailable today, "See a doctor" cannot be chosen.
    const doctorRadio = document.querySelector('input[name="visitType"][value="doctor"]');
    const sub = $("#doctor-sub");
    try {
      const doctor = await CareFlowAPI.getDoctorAvailability();
      const away = doctor.status === "Unavailable";
      doctorRadio.disabled = away;
      if (away && doctorRadio.checked) {
        doctorRadio.checked = false;
        visit.visitType = null;
        $("#s2-next").disabled = true;
      }
      sub.dataset.i18n = away ? "k.s2.doctorAway" : "k.s2.doctorSub";
      sub.textContent = CF.t(sub.dataset.i18n);
    } catch (error) {
      console.error(error); // if this fails, leave the option on; the API will check again
    }
  }

  document.querySelectorAll('input[name="visitType"]').forEach(function (radio) {
    radio.addEventListener("change", function () {
      visit.visitType = radio.value;
      $("#s2-next").disabled = false;   // a choice was made → Continue works
    });
  });

  $("#s2-next").addEventListener("click", function () {
    if (visit.visitType) goTo(3);
  });

  /* -------------------------------------------------------
     STEP 3 – Mobile number with number pad
     ------------------------------------------------------- */
  const mobileInput = $("#mobile");
  const mobileMsg = $("#mobile-msg");
  let lookupCounter = 0; // makes sure only the newest lookup is used

  // "0771234567" -> "077 123 4567" (easier to read)
  function groupDigits(d) {
    return [d.slice(0, 3), d.slice(3, 6), d.slice(6, 10)].filter(Boolean).join(" ");
  }

  // Number pad buttons
  document.querySelectorAll(".keypad button").forEach(function (key) {
    key.addEventListener("click", function () {
      const value = key.dataset.key;
      if (value === "clear") visit.mobileDigits = "";
      else if (value === "delete") visit.mobileDigits = visit.mobileDigits.slice(0, -1);
      else if (visit.mobileDigits.length < 10) visit.mobileDigits += value;
      onMobileChanged();
    });
  });

  // A real keyboard also works (useful for testing on a laptop).
  mobileInput.addEventListener("input", function () {
    visit.mobileDigits = mobileInput.value.replace(/\D/g, "").slice(0, 10);
    onMobileChanged();
  });

  function drawMobile() {
    mobileInput.value = groupDigits(visit.mobileDigits);
  }

  async function onMobileChanged() {
    drawMobile();
    visit.patient = null;
    visit.dobVerified = false;
    // A different number may be a different person, so empty the details form.
    $("#details-form").reset();
    clearAllErrors();
    $("#s3-next").disabled = true;
    mobileMsg.hidden = true;
    mobileInput.removeAttribute("aria-invalid");

    // Not finished typing yet → wait.
    if (visit.mobileDigits.length < 10) return;

    // 10 digits typed: is it a real Sri Lankan mobile number (07…)?
    const mobile = CareFlowAPI.normaliseMobile(visit.mobileDigits);
    if (!mobile || !visit.mobileDigits.startsWith("07")) {
      showMobileMessage("notice--error", CF.t("k.s3.invalid"));
      mobileInput.setAttribute("aria-invalid", "true");
      return;
    }

    // Ask: do we already know this patient?
    const myTurn = ++lookupCounter;
    const patient = await CareFlowAPI.findPatientByMobile(mobile);
    if (myTurn !== lookupCounter) return; // the number changed while we waited

    visit.patient = patient;
    if (patient) {
      // Returning patient: first name only (privacy).
      showMobileMessage("notice--ok", "✓ " + CF.t("k.s3.welcome", { name: patient.firstName }));
    } else {
      showMobileMessage("notice--info", CF.t("k.s3.new"));
    }
    $("#s3-next").disabled = false;
  }

  function showMobileMessage(type, text) {
    mobileMsg.className = "notice k-msg " + type;
    mobileMsg.textContent = text;
    mobileMsg.hidden = false;
  }

  $("#s3-next").addEventListener("click", function () { goTo(4); });

  /* -------------------------------------------------------
     STEP 4 – Details (+ date of birth check)
     ------------------------------------------------------- */
  const nameInput = $("#full-name");
  const dobInput = $("#dob");
  const sexInput = $("#sex");
  const areaInput = $("#area");
  const smsInput = $("#sms-opt-in");

  function prepareStep4() {
    const p = visit.patient;
    const lead = $("#s4-lead");
    lead.textContent = CF.t(p ? "k.s4.leadFound" : "k.s4.leadNew");

    // Returning patient: fill name, sex and area (they can change them).
    // The date of birth is NEVER filled in – they must type it.
    if (p && !nameInput.value) {
      nameInput.value = p.fullName;
      sexInput.value = p.sex || "";
      areaInput.value = p.area || "";
    }
    // No one can pick a birthday in the future.
    dobInput.max = new Date().toISOString().slice(0, 10);
  }

  // Show an error under one input.
  function setFieldError(input, key) {
    const errorEl = input.parentElement.querySelector(".field-error");
    if (key) {
      errorEl.textContent = CF.t(key);
      errorEl.hidden = false;
      input.setAttribute("aria-invalid", "true");
    } else {
      errorEl.hidden = true;
      input.removeAttribute("aria-invalid");
    }
  }

  function clearAllErrors() {
    [nameInput, dobInput, sexInput, areaInput].forEach(function (i) { setFieldError(i, null); });
  }

  $("#s4-next").addEventListener("click", async function () {
    clearAllErrors();

    // 1. Every field must be filled.
    let firstBad = null;
    [nameInput, dobInput, sexInput, areaInput].forEach(function (input) {
      if (!input.value.trim()) {
        setFieldError(input, "k.s4.required");
        firstBad = firstBad || input;
      }
    });
    if (firstBad) { firstBad.focus(); return; }

    // 2. Returning patient: the date of birth must match our record.
    if (visit.patient) {
      const ok = await CareFlowAPI.verifyPatientDob(visit.patient.id, dobInput.value);
      if (!ok) {
        setFieldError(dobInput, "k.s4.dobWrong");
        dobInput.focus();
        return;
      }
      visit.dobVerified = true;
    }

    // 3. Save the answers and continue.
    visit.fullName = nameInput.value.trim();
    visit.dob = dobInput.value;
    visit.sex = sexInput.value;
    visit.area = areaInput.value.trim();
    visit.smsOptIn = smsInput.checked;
    goTo(5);
  });

  /* -------------------------------------------------------
     STEP 5 – Review and confirm
     ------------------------------------------------------- */
  function drawSummary() {
    const type = visit.visitType;
    $("#sum-name").textContent = visit.fullName;
    $("#sum-mobile").textContent = CareFlowAPI.formatMobile(visit.mobileDigits);
    $("#sum-visit").textContent = CF.t("visit." + type);
    $("#sum-doctor").textContent = CareFlowAPI.settings.doctorName;
    $("#sum-date").textContent = CF.dateText(new Date(), false);
    $("#sum-fee").textContent = CF.money(CareFlowAPI.settings.consultationFee);

    // Doctor row and fee row only make sense for a doctor visit.
    $("#sum-doctor-row").hidden = type !== "doctor";
    $("#fee-row").hidden = type !== "doctor";

    const payKey = { doctor: "k.s5.payDoctor", medicine: "k.s5.payMedicine", lab: "k.s5.payLab" }[type];
    $("#pay-note").textContent = CF.t(payKey);
  }

  const confirmBtn = $("#confirm-btn");
  confirmBtn.addEventListener("click", async function () {
    // Stop double taps from making two tickets.
    confirmBtn.disabled = true;
    confirmBtn.textContent = CF.t("k.s5.working");
    $("#s5-error").hidden = true;

    try {
      // POST /api/queue/entries
      visit.ticket = await CareFlowAPI.createQueueEntry({
        visitType: visit.visitType,
        mobile: visit.mobileDigits,
        fullName: visit.fullName,
        dob: visit.dob,
        sex: visit.sex,
        area: visit.area,
        smsOptIn: visit.smsOptIn,
        language: CF.lang()       // SMS will be in the language the patient used
      });
      goTo(6);
      drawTicket();
      startTicketCountdown();
    } catch (error) {
      $("#s5-error").textContent = CF.t("k.s5.error");
      $("#s5-error").hidden = false;
    } finally {
      confirmBtn.disabled = false;
      confirmBtn.textContent = CF.t("k.s5.confirm");
    }
  });

  /* -------------------------------------------------------
     STEP 6 – Ticket
     ------------------------------------------------------- */
  function drawTicket() {
    const t = visit.ticket;
    if (!t) return;
    const type = t.visitType;

    $("#s6-title-text").textContent = CF.t("k.s6.title", { name: t.firstName });
    const subKey = { doctor: "k.s6.sub", medicine: "k.s6.subMedicine", lab: "k.s6.subLab" }[type];
    $("#s6-sub").textContent = CF.t(subKey);

    $("#t-date").textContent = CF.dateText(new Date(t.createdAt), true);
    $("#t-number").textContent = t.queueNumber;
    // Doctor visits show the doctor's name; other visits show the visit type.
    $("#t-title").textContent = type === "doctor" ? t.doctorName : CF.t("visit." + type);
    $("#t-visit").textContent = type === "doctor" ? CF.t("visit.doctor") : "";
    $("#t-visit").hidden = type !== "doctor";
    $("#t-ahead").textContent = CF.t("k.s6.ahead", { n: t.ahead });
    $("#t-wait").textContent = CF.t("about.minutes", { n: t.estimatedMinutes });
    $("#t-sms").textContent = t.smsOptIn
      ? CF.t("k.s6.smsTo", { mobile: CareFlowAPI.formatMobile(t.mobile) })
      : CF.t("k.s6.smsOff");
  }

  let countdownTimer = null;
  let secondsLeft = TICKET_SECONDS;

  function startTicketCountdown() {
    stopTicketCountdown();
    secondsLeft = TICKET_SECONDS;
    drawCountdown();
    countdownTimer = setInterval(function () {
      secondsLeft -= 1;
      if (secondsLeft <= 0) resetKiosk();
      else drawCountdown();
    }, 1000);
  }

  function stopTicketCountdown() {
    if (countdownTimer) clearInterval(countdownTimer);
    countdownTimer = null;
  }

  function drawCountdown() {
    $("#countdown").textContent = CF.t("k.s6.returns", { n: secondsLeft });
  }

  // Print: open the browser print window. Only the ticket is printed
  // (see @media print in kiosk.css). After printing, start the 10 s again.
  $("#print-btn").addEventListener("click", function () {
    stopTicketCountdown();
    window.print();
    startTicketCountdown();
  });

  /* -------------------------------------------------------
     5. Privacy timer: reset when nobody touches the screen
     ------------------------------------------------------- */
  let idleSeconds = 0;

  function userIsActive() {
    idleSeconds = 0;
    $("#timeout-warning").hidden = true;
  }

  ["pointerdown", "keydown", "input"].forEach(function (eventName) {
    document.addEventListener(eventName, userIsActive, true);
  });

  setInterval(function () {
    // Only on steps 2–5 (step 1 is empty, step 6 has its own timer).
    if (visit.step < 2 || visit.step > 5) { idleSeconds = 0; return; }
    idleSeconds += 1;
    if (idleSeconds >= IDLE_RESET_SECONDS) resetKiosk();
    else if (idleSeconds >= IDLE_WARNING_SECONDS) $("#timeout-warning").hidden = false;
  }, 1000);

  /* -------------------------------------------------------
     6. Language change: redraw text made by JavaScript
     ------------------------------------------------------- */
  document.addEventListener("cf:language", function () {
    drawStepLabel();
    if (visit.step === 2) prepareStep2();
    if (visit.step === 3 && visit.mobileDigits.length === 10) onMobileChanged();
    if (visit.step === 4) {
      $("#s4-lead").textContent = CF.t(visit.patient ? "k.s4.leadFound" : "k.s4.leadNew");
      // Translate error messages that are showing.
      [nameInput, dobInput, sexInput, areaInput].forEach(function (input) {
        const err = input.parentElement.querySelector(".field-error");
        if (!err.hidden) setFieldError(input, input === dobInput && visit.patient && input.value ? "k.s4.dobWrong" : "k.s4.required");
      });
    }
    if (visit.step === 5) drawSummary();
    if (visit.step === 6) { drawTicket(); drawCountdown(); }
  });

  /* -------------------------------------------------------
     7. Start on the Welcome screen
     ------------------------------------------------------- */
  goTo(1);
})();
