/* =========================================================
   CareFlow – Portal HOME page script
   ---------------------------------------------------------
   1. Ask the API for the doctor's status.
   2. If "Unavailable" → show the "Your care can still move
      forward" view. Otherwise show the normal home view.
   3. Fill the live queue numbers (Now seeing, Patients waiting,
      Estimated wait).
   4. Do it again every 15 seconds, and right away when the
      kiosk (another tab) adds a new patient.
   ========================================================= */

(function () {
  // Find the parts of the page we will change.
  const viewOpen = document.getElementById("view-open");
  const viewAway = document.getElementById("view-away");
  const el = {
    date: document.getElementById("today-date"),
    doctorName: document.getElementById("doctor-name"),
    doctorStatus: document.getElementById("doctor-status"),
    nextConsult: document.getElementById("next-consult"),
    nowSeeing: document.getElementById("now-seeing"),
    waiting: document.getElementById("waiting-count"),
    newWait: document.getElementById("new-wait"),
    error: document.getElementById("load-error")
  };

  // Keep the last data, so we can redraw when the language changes.
  let last = null;

  // Get fresh data from the (mock) API.
  async function refresh() {
    try {
      // Ask for both things at the same time (faster).
      const [doctor, queue] = await Promise.all([
        CareFlowAPI.getDoctorAvailability(),
        CareFlowAPI.getQueueSummary()
      ]);
      last = { doctor: doctor, queue: queue };
      el.error.hidden = true;
      draw();
    } catch (error) {
      // Show the friendly error message instead of breaking the page.
      el.error.hidden = false;
      console.error(error);
    }
  }

  // Put the data on the screen.
  function draw() {
    if (!last) return;
    const doctor = last.doctor;
    const queue = last.queue;

    // 1. Which view? (the doctor-away view hides the queue)
    const away = doctor.status === "Unavailable";
    viewOpen.hidden = away;
    viewAway.hidden = !away;

    // 2. Doctor card
    el.date.textContent = CF.dateText(new Date(), true);
    el.doctorName.textContent = doctor.doctorName;
    el.doctorStatus.textContent = CF.t("status." + doctor.status);
    el.doctorStatus.className = "status status--pill " + CF.statusClass(doctor.status);

    // "Next consultation": about one patient's time. If the doctor
    // is busy (e.g. a long case) we add 10 extra minutes.
    const perPatient = Math.ceil(CareFlowAPI.settings.minutesPerPatient / 5) * 5;
    const nextMinutes = doctor.status === "Busy" ? perPatient + 10 : perPatient;
    el.nextConsult.textContent = CF.t("about.minutes", { n: nextMinutes });

    // 3. Live queue numbers
    el.nowSeeing.textContent = queue.nowSeeing || CF.t("home.noOne");
    el.waiting.textContent = queue.waitingCount;
    el.newWait.textContent = "~ " + queue.estimatedNewVisitMinutes + " min";
  }

  // Run now, then keep the page live.
  refresh();
  CF.onDataChange(refresh, 15);
  document.addEventListener("cf:language", draw);
})();
