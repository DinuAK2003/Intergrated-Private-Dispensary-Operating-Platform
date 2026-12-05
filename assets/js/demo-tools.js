/* =========================================================
   CareFlow – Demo tools script (testing only)
   ---------------------------------------------------------
   Lets us act as the other members' apps, and shows the
   queue table and the SMS outbox. It refreshes every 2 s.
   ========================================================= */

(function () {
  const queueBody = document.getElementById("queue-body");
  const smsBody = document.getElementById("sms-body");
  const statusNow = document.getElementById("status-now");

  // Make text safe before putting it into HTML (stops HTML injection).
  function safe(text) {
    const div = document.createElement("div");
    div.textContent = text == null ? "" : String(text);
    return div.innerHTML;
  }

  function time(iso) {
    return iso ? new Date(iso).toLocaleTimeString([], { hour: "2-digit", minute: "2-digit", second: "2-digit" }) : "";
  }

  function badge(status) {
    return '<span class="status ' + CF.statusClass(status) + '">' + safe(status) + "</span>";
  }

  /* ---------- Draw everything ---------- */
  async function refresh() {
    const [doctor, queue, sms] = await Promise.all([
      CareFlowAPI.getDoctorAvailability(),
      CareFlowAPI.listQueue(),
      CareFlowAPI.listNotifications()
    ]);

    // 1. Doctor status buttons
    statusNow.innerHTML = "Now: " + badge(doctor.status);
    document.querySelectorAll("[data-status]").forEach(function (btn) {
      btn.setAttribute("aria-pressed", btn.dataset.status === doctor.status ? "true" : "false");
    });

    // 2. Queue table (completed rows are hidden to keep it short)
    queueBody.innerHTML = queue
      .filter(function (e) { return e.status !== "Completed"; })
      .map(function (e) {
        const canCancel = e.status === "Waiting" || e.status === "Called";
        return "<tr>" +
          "<td><strong>" + safe(e.queueNumber) + "</strong></td>" +
          "<td>" + safe(e.visitType) + "</td>" +
          "<td>" + safe(e.patientName) + "</td>" +
          "<td>" + safe(CareFlowAPI.formatMobile(e.mobile)) + "</td>" +
          "<td>" + (e.smsOptIn ? "Yes" : "No") + "</td>" +
          "<td>" + badge(e.status) + "</td>" +
          "<td>" + (canCancel ? '<button class="mini-btn" type="button" data-cancel="' + safe(e.id) + '">Cancel</button>' : "") + "</td>" +
          "</tr>";
      }).join("");

    // 3. SMS outbox
    smsBody.innerHTML = sms.notifications.length
      ? sms.notifications.map(function (n) {
          const statusClass = n.status === "Sent" ? "completed" : n.status === "Failed" ? "cancelled" : "waiting";
          return "<tr>" +
            "<td>" + time(n.createdAt) + "</td>" +
            "<td>" + safe(n.template) + "</td>" +
            "<td>" + safe(CareFlowAPI.formatMobile(n.to)) + "</td>" +
            '<td class="msg">' + safe(n.message) + "</td>" +
            '<td><span class="status status--' + statusClass + '">' + safe(n.status) + "</span></td>" +
            "</tr>";
        }).join("")
      : '<tr><td colspan="5" class="muted">No SMS yet. Check in at the kiosk or press “Call next”.</td></tr>';
  }

  /* ---------- Buttons ---------- */
  document.querySelectorAll("[data-status]").forEach(function (btn) {
    btn.addEventListener("click", async function () {
      await CareFlowAPI.setDoctorAvailability(btn.dataset.status);
      refresh();
    });
  });

  document.querySelectorAll("[data-call]").forEach(function (btn) {
    btn.addEventListener("click", async function () {
      await CareFlowAPI.callNext(btn.dataset.call);
      refresh();
    });
  });

  // Cancel buttons are made later, so we listen on the table instead.
  queueBody.addEventListener("click", async function (event) {
    const id = event.target.getAttribute("data-cancel");
    if (!id) return;
    await CareFlowAPI.cancelEntry(id);
    refresh();
  });

  document.getElementById("report-form").addEventListener("submit", async function (event) {
    event.preventDefault();
    const mobile = document.getElementById("report-mobile").value;
    await CareFlowAPI.sendNotification(mobile, "REPORT_READY", "en", {});
    refresh();
  });

  document.getElementById("reset-btn").addEventListener("click", async function () {
    await CareFlowAPI.resetDemoData();
    try { sessionStorage.clear(); } catch (e) { /* ignore */ }
    refresh();
  });

  refresh();
  setInterval(refresh, 2000);
})();
