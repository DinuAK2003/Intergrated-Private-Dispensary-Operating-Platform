/* =========================================================
   CareFlow – "Services & prices" page script
   ---------------------------------------------------------
   The prices are plain HTML. This script only shows the
   live doctor status inside the blue band
   (e.g. "● Available today").
   ========================================================= */

(function () {
  const doctorEl = document.getElementById("band-doctor");
  const statusEl = document.getElementById("band-status");
  let last = null;

  async function refresh() {
    try {
      last = await CareFlowAPI.getDoctorAvailability();
      draw();
    } catch (error) {
      console.error(error);
    }
  }

  function draw() {
    if (!last) return;
    const keys = { Available: "svc.availableToday", Busy: "svc.busyToday", Unavailable: "svc.awayToday" };
    doctorEl.textContent = last.doctorName;
    statusEl.textContent = CF.t(keys[last.status]);
  }

  refresh();
  CF.onDataChange(refresh, 30);
  document.addEventListener("cf:language", draw);
})();
