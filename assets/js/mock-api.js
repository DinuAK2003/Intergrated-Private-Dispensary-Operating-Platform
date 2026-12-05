/* =========================================================
   CareFlow – Mock API (Member 2)
   ---------------------------------------------------------
   WHAT IS THIS FILE?
   In the real system, the kiosk and the portal talk to
   back-end micro-services through the API gateway, for example:
     POST /api/queue/entries          (Queue service – Member 2)
     PATCH /api/queue/entries/:id/call (Queue service – Member 2)
     POST /api/notifications          (Notification service – Member 2)
     GET  /api/doctor-availability    (Patient service – Member 1)

   The back-end is not ready yet, so this file PRETENDS to be
   those services. It keeps the data in the browser's
   localStorage, so all pages (kiosk, portal, demo tools)
   share the same data.

   Every function returns a Promise (it is "async"), exactly
   like a real fetch() call. Later we only need to change the
   inside of each function to call fetch(); the pages that use
   these functions do not need to change.

   TABLES WE COPY FROM THE PROPOSAL:
     queue_db:        queue_entries, queue_settings
     notification_db: notification_templates, notifications,
                      notification_logs
   ========================================================= */

const CareFlowAPI = (function () {
  /* -------------------------------------------------------
     1. Settings (like the "queue_settings" table)
     ------------------------------------------------------- */
  const SETTINGS = {
    minutesPerPatient: 4,       // average time the doctor spends per patient
    remindWhenAhead: 2,         // send "your turn is near" SMS when 2 are ahead
    prefixes: {                 // first letter of the queue number
      doctor: "A",              // A-024 = see a doctor
      medicine: "M",            // M-003 = collect medicine
      lab: "L"                  // L-002 = lab test (walk-in sample)
    },
    doctorName: "Dr. Nimal Perera",
    consultationFee: 1250,      // LKR – real value comes from Inventory (Member 3)
    clinicPhone: "+94 11 234 5678"
  };

  // Name of the box in localStorage where we keep everything.
  const STORAGE_KEY = "careflow.member2.db.v1";

  // A short wait (in ms) so it "feels" like a network call.
  const FAKE_NETWORK_DELAY = 250;

  /* -------------------------------------------------------
     2. Small helper functions
     ------------------------------------------------------- */

  // Wait for some milliseconds, then return the value.
  function respond(value) {
    return new Promise(function (resolve) {
      setTimeout(function () {
        // Return a copy, so pages cannot change our saved data by mistake.
        resolve(value === undefined ? value : JSON.parse(JSON.stringify(value)));
      }, FAKE_NETWORK_DELAY);
    });
  }

  // Today's date as text, e.g. "2026-11-22". Queue numbers restart every day.
  function todayText() {
    const d = new Date();
    const month = String(d.getMonth() + 1).padStart(2, "0");
    const day = String(d.getDate()).padStart(2, "0");
    return d.getFullYear() + "-" + month + "-" + day;
  }

  // Make a simple unique id, e.g. "qe_lx3k9a_17".
  let idCounter = 0;
  function makeId(prefix) {
    idCounter += 1;
    return prefix + "_" + Date.now().toString(36) + "_" + idCounter;
  }

  // Turn any Sri Lankan mobile number into one standard form: "+94771234567".
  // Accepts "0771234567", "771234567", "+94 77 123 4567" etc.
  // Returns null when the number is not a valid mobile number.
  function normaliseMobile(input) {
    let digits = String(input || "").replace(/\D/g, ""); // keep numbers only
    if (digits.startsWith("94")) digits = digits.slice(2);
    if (digits.startsWith("0")) digits = digits.slice(1);
    // Sri Lankan mobile numbers have 9 digits and start with 7.
    if (/^7\d{8}$/.test(digits)) return "+94" + digits;
    return null;
  }

  // Make a number easy to read: "+94771234567" -> "+94 77 123 4567".
  function formatMobile(mobile) {
    const m = normaliseMobile(mobile);
    if (!m) return mobile || "";
    const d = m.slice(3);
    return "+94 " + d.slice(0, 2) + " " + d.slice(2, 5) + " " + d.slice(5);
  }

  // Turn "a24", "A 24" or "A-024" into the standard form "A-024".
  // Returns "" when the text is not a queue number.
  function normaliseQueueNumber(input) {
    const match = String(input || "").toUpperCase().replace(/\s/g, "").match(/^([AML])-?(\d{1,3})$/);
    if (!match) return "";
    return match[1] + "-" + match[2].padStart(3, "0");
  }

  // Round minutes UP to the next 5, so the patient is not surprised.
  // Example: 24 -> 25, 32 -> 35.
  function roundUpToFive(minutes) {
    return Math.ceil(minutes / 5) * 5;
  }

  /* -------------------------------------------------------
     3. Message templates (like "notification_templates")
     IMPORTANT: SMS never contains the patient's name or any
     medical details. Figma says: "No patient details appear in SMS."
     ------------------------------------------------------- */
  const TEMPLATES = {
    QUEUE_ISSUED: {
      en: "CareFlow: Your number is {number}. {ahead} ahead of you, about {minutes} min. We will text you again when 2 are ahead.",
      si: "CareFlow: ඔබේ අංකය {number}. ඔබට පෙර {ahead} දෙනෙක්, මිනිත්තු {minutes}ක් පමණ. ඔබට පෙර 2 දෙනෙක් සිටින විට නැවත SMS කරමු."
    },
    TURN_SOON: {
      en: "CareFlow: {number} - only 2 patients are ahead of you. Please come back to the waiting area.",
      si: "CareFlow: {number} - ඔබට පෙර සිටින්නේ 2 දෙනෙක් පමණි. කරුණාකර රැඳී සිටින ස්ථානයට පැමිණෙන්න."
    },
    TURN_CALLED: {
      en: "CareFlow: {number} - it is your turn now. Please go to the {place}.",
      si: "CareFlow: {number} - දැන් ඔබේ වාරයයි. කරුණාකර {place} වෙත යන්න."
    },
    REPORT_READY: {
      en: "CareFlow: Your lab report is ready. Please collect it at the dispensary.",
      si: "CareFlow: ඔබේ රසායනාගාර වාර්තාව සූදානම්. කරුණාකර බෙහෙත් ශාලාවෙන් ලබා ගන්න."
    }
  };

  // Where the patient should go when called (used inside TURN_CALLED).
  const PLACES = {
    doctor: { en: "doctor's room", si: "වෛද්‍ය කාමරය" },
    medicine: { en: "dispensing counter", si: "ඖෂධ නිකුත් කරන කවුළුව" },
    lab: { en: "lab counter", si: "රසායනාගාර කවුළුව" }
  };

  // Replace {words} in a template with real values.
  function fillTemplate(text, data) {
    return text.replace(/\{(\w+)\}/g, function (match, key) {
      return data[key] !== undefined ? data[key] : match;
    });
  }

  /* -------------------------------------------------------
     4. Sample data (only dummy data – never real patients)
     ------------------------------------------------------- */

  // In the real system, patients live in the Patient & Medical
  // Record service (Member 1). The kiosk only needs a few fields.
  function samplePatients() {
    return [
      { id: "p_1024", fullName: "Kasun Silva", mobile: "+94771234567", dob: "1992-02-14", sex: "Male", area: "Nugegoda" },
      { id: "p_1025", fullName: "Dilini Senanayake", mobile: "+94712345678", dob: "1988-06-03", sex: "Female", area: "Kelaniya" },
      { id: "p_1026", fullName: "Ruwan Jayasinghe", mobile: "+94761112233", dob: "1975-11-21", sex: "Male", area: "Kiribathgoda" }
    ];
  }

  // Build today's sample queue: A-001…A-017 done, A-018 with the
  // doctor, and A-019…A-026 waiting (Kasun Silva is A-024).
  function sampleQueue(today) {
    const names = ["Nadeesha Perera", "Saman Kumara", "Ishara Fernando", "Chamari Dias",
      "Tharindu Bandara", "Kasun Silva", "Hiruni Wickrama", "Pradeep Rathnayake"];
    const entries = [];
    const start = new Date();
    start.setHours(8, 30, 0, 0);

    for (let i = 1; i <= 26; i++) {
      let status = "Completed";
      if (i === 18) status = "Called";
      if (i > 18) status = "Waiting";

      const isKasun = i === 24;
      entries.push({
        id: "qe_seed_" + i,
        queueDate: today,
        visitType: "doctor",
        queueNumber: "A-" + String(i).padStart(3, "0"),
        patientId: isKasun ? "p_1024" : null,
        patientName: i >= 19 ? names[i - 19] : "Sample patient " + i,
        mobile: isKasun ? "+94771234567" : "+9477000" + String(1000 + i).slice(-4),
        smsOptIn: true,
        language: "en",
        status: status,
        reminderSent: false,
        createdAt: new Date(start.getTime() + i * 6 * 60000).toISOString(),
        calledAt: status === "Called" ? new Date().toISOString() : null
      });
    }

    // Two people in the medicine queue and one walk-in lab patient.
    entries.push(makeSimpleEntry(today, "medicine", "M-001", "Completed"));
    entries.push(makeSimpleEntry(today, "medicine", "M-002", "Waiting"));
    entries.push(makeSimpleEntry(today, "lab", "L-001", "Waiting"));
    return entries;
  }

  function makeSimpleEntry(today, type, number, status) {
    return {
      id: makeId("qe"), queueDate: today, visitType: type, queueNumber: number,
      patientId: null, patientName: "Sample patient", mobile: "+94770009999",
      smsOptIn: false, language: "en", status: status, reminderSent: false,
      createdAt: new Date().toISOString(), calledAt: null
    };
  }

  // Create a completely fresh database for today.
  function freshDatabase() {
    const today = todayText();
    return {
      date: today,
      patients: samplePatients(),
      queueEntries: sampleQueue(today),
      // Doctor availability is owned by Member 1's service.
      // We keep a copy here only so the demo works.
      doctorAvailability: { status: "Available", updatedAt: new Date().toISOString() },
      notifications: [],
      notificationLogs: []
    };
  }

  /* -------------------------------------------------------
     5. Load and save
     ------------------------------------------------------- */

  function load() {
    let db = null;
    try {
      db = JSON.parse(localStorage.getItem(STORAGE_KEY));
    } catch (error) {
      db = null; // broken data -> start again
    }

    if (!db) {
      db = freshDatabase();
      save(db);
    } else if (db.date !== todayText()) {
      // A new day started: the queue starts again from 001,
      // but we keep the patients and the SMS history.
      const fresh = freshDatabase();
      fresh.patients = db.patients || fresh.patients;
      fresh.notifications = db.notifications || [];
      fresh.notificationLogs = db.notificationLogs || [];
      db = fresh;
      save(db);
    }
    return db;
  }

  function save(db) {
    try {
      localStorage.setItem(STORAGE_KEY, JSON.stringify(db));
    } catch (error) {
      // Storage can be full or blocked (e.g. private mode). We just log it.
      console.warn("CareFlow: could not save data", error);
    }
  }

  /* -------------------------------------------------------
     6. Queue calculations
     ------------------------------------------------------- */

  // All entries of one visit type for today, oldest first.
  function entriesOfType(db, type) {
    return db.queueEntries
      .filter(function (e) { return e.visitType === type; })
      .sort(function (a, b) { return a.queueNumber.localeCompare(b.queueNumber); });
  }

  // How many people are ahead of a waiting entry?
  // = waiting people with a smaller number + 1 if someone is
  //   with the doctor right now.
  function countAhead(db, entry) {
    const list = entriesOfType(db, entry.visitType);
    const waitingBefore = list.filter(function (e) {
      return e.status === "Waiting" && e.queueNumber < entry.queueNumber;
    }).length;
    const someoneInside = list.some(function (e) { return e.status === "Called"; });
    return waitingBefore + (someoneInside ? 1 : 0);
  }

  // Next number for a visit type, e.g. "A-027".
  function nextQueueNumber(db, type) {
    const prefix = SETTINGS.prefixes[type];
    const used = entriesOfType(db, type).map(function (e) {
      return parseInt(e.queueNumber.split("-")[1], 10);
    });
    const next = used.length ? Math.max.apply(null, used) + 1 : 1;
    return prefix + "-" + String(next).padStart(3, "0");
  }

  /* -------------------------------------------------------
     7. Notification service (Member 2)
     Only this service talks to the SMS gateway (Notify.lk).
     Here we pretend: Pending -> Sent (or Failed).
     ------------------------------------------------------- */

  function queueSms(db, mobile, templateKey, language, data) {
    const lang = language === "si" ? "si" : "en";
    const message = fillTemplate(TEMPLATES[templateKey][lang], data);
    const notification = {
      id: makeId("nt"),
      template: templateKey,
      to: mobile,
      message: message,
      status: "Pending",
      createdAt: new Date().toISOString(),
      sentAt: null
    };
    db.notifications.unshift(notification); // newest first
    db.notificationLogs.unshift({
      id: makeId("nl"), notificationId: notification.id, status: "Pending",
      gatewayResponse: "Queued for gateway", at: notification.createdAt
    });

    // Pretend the SMS gateway answers after 1.5 seconds.
    setTimeout(function () { finishSms(notification.id); }, 1500);
    return notification;
  }

  function finishSms(notificationId) {
    const db = load();
    const n = db.notifications.find(function (x) { return x.id === notificationId; });
    if (!n || n.status !== "Pending") return;

    // A real gateway fails for wrong numbers. We do the same check.
    const ok = normaliseMobile(n.to) !== null;
    n.status = ok ? "Sent" : "Failed";
    n.sentAt = ok ? new Date().toISOString() : null;
    db.notificationLogs.unshift({
      id: makeId("nl"), notificationId: n.id, status: n.status,
      gatewayResponse: ok ? "200 OK (simulated gateway)" : "400 Invalid number",
      at: new Date().toISOString()
    });
    save(db);
  }

  // After the queue moves, send "your turn is near" to the person
  // who now has exactly 2 people ahead (only once per person).
  function sendTurnSoonReminders(db, type) {
    entriesOfType(db, type).forEach(function (e) {
      if (e.status !== "Waiting" || e.reminderSent || !e.smsOptIn) return;
      if (countAhead(db, e) === SETTINGS.remindWhenAhead) {
        queueSms(db, e.mobile, "TURN_SOON", e.language, { number: e.queueNumber });
        e.reminderSent = true;
      }
    });
  }

  /* -------------------------------------------------------
     8. PUBLIC FUNCTIONS (what pages are allowed to call)
     ------------------------------------------------------- */

  return {
    settings: SETTINGS,
    normaliseMobile: normaliseMobile,
    normaliseQueueNumber: normaliseQueueNumber,
    formatMobile: formatMobile,

    /* GET /api/doctor-availability (read-only, public)
       Returns only the status and when it changed – nothing else. */
    getDoctorAvailability: function () {
      const db = load();
      return respond({
        status: db.doctorAvailability.status,          // Available | Busy | Unavailable
        updatedAt: db.doctorAvailability.updatedAt,
        doctorName: SETTINGS.doctorName
      });
    },

    /* PUT /api/doctor-availability
       In the real system only the Doctor (Member 1 app) or the
       Assistant (Member 3 app) can do this. We use it in the demo tools. */
    setDoctorAvailability: function (status) {
      const db = load();
      db.doctorAvailability = { status: status, updatedAt: new Date().toISOString() };
      save(db);
      return respond(db.doctorAvailability);
    },

    /* GET /api/queue/summary – numbers for the public home page.
       No names are returned, only counts and the current number. */
    getQueueSummary: function () {
      const db = load();
      const list = entriesOfType(db, "doctor");
      const called = list.filter(function (e) { return e.status === "Called"; }).pop();
      const waiting = list.filter(function (e) { return e.status === "Waiting"; }).length;
      return respond({
        nowSeeing: called ? called.queueNumber : null,
        waitingCount: waiting,
        // A new patient waits for everybody who is waiting now.
        estimatedNewVisitMinutes: roundUpToFive(waiting * SETTINGS.minutesPerPatient),
        updatedAt: new Date().toISOString()
      });
    },

    /* GET /api/queue/lookup?mobile=&number=
       The patient must give BOTH the mobile number and the queue
       number. This stops strangers looking up other people. */
    findMyQueue: function (mobileInput, queueNumberInput) {
      const db = load();
      const mobile = normaliseMobile(mobileInput);
      const number = normaliseQueueNumber(queueNumberInput);

      const entry = db.queueEntries.find(function (e) {
        return e.mobile === mobile && e.queueNumber === number;
      });
      if (!entry) return respond(null);

      const list = entriesOfType(db, entry.visitType);
      const total = list.length;
      const position = list.indexOf(entry) + 1;          // 1 = first of the day
      const done = list.filter(function (e) {
        return e.status === "Completed" || e.status === "Cancelled";
      }).length;
      const ahead = entry.status === "Waiting" ? countAhead(db, entry) : 0;
      const called = list.filter(function (e) { return e.status === "Called"; }).pop();

      return respond({
        queueNumber: entry.queueNumber,
        visitType: entry.visitType,
        status: entry.status,
        firstName: entry.patientName.split(" ")[0], // first name only, for privacy
        ahead: ahead,
        estimatedMinutes: roundUpToFive(ahead * SETTINGS.minutesPerPatient),
        smsOptIn: entry.smsOptIn,
        nowSeeing: called ? called.queueNumber : null,
        // Progress bar: how much of the line in front of you has moved.
        progress: position > 1 ? Math.min(1, done / (position - 1)) : 1,
        totalToday: total
      });
    },

    /* Patient lookup for the kiosk.
       In the real system: GET /api/patients?mobile= (Member 1).
       We only return the first name, NOT the date of birth. */
    findPatientByMobile: function (mobileInput) {
      const db = load();
      const mobile = normaliseMobile(mobileInput);
      const p = db.patients.find(function (x) { return x.mobile === mobile; });
      if (!p) return respond(null);
      return respond({ id: p.id, firstName: p.fullName.split(" ")[0], fullName: p.fullName, sex: p.sex, area: p.area });
    },

    /* The kiosk asks the patient to type their date of birth.
       We check it here and only answer "true" or "false". */
    verifyPatientDob: function (patientId, dob) {
      const db = load();
      const p = db.patients.find(function (x) { return x.id === patientId; });
      return respond(Boolean(p && p.dob === dob));
    },

    /* POST /api/queue/entries – the kiosk asks for a new number.
       1. save/update the patient (real system: Member 1's service)
       2. create the queue entry with the next number
       3. ask the Notification service to send the number by SMS */
    createQueueEntry: function (form) {
      const db = load();
      const mobile = normaliseMobile(form.mobile);
      if (!mobile) return Promise.reject(new Error("INVALID_MOBILE"));
      if (!SETTINGS.prefixes[form.visitType]) return Promise.reject(new Error("INVALID_VISIT_TYPE"));
      if (form.visitType === "doctor" && db.doctorAvailability.status === "Unavailable") {
        return Promise.reject(new Error("DOCTOR_UNAVAILABLE"));
      }

      // Step 0 – already in the queue today for the same visit? Then give the
      // same ticket again (no second number, no second SMS).
      const existing = db.queueEntries.find(function (e) {
        return e.mobile === mobile && e.visitType === form.visitType &&
          (e.status === "Waiting" || e.status === "Called");
      });
      if (existing) {
        const aheadNow = existing.status === "Waiting" ? countAhead(db, existing) : 0;
        return respond({
          id: existing.id,
          queueNumber: existing.queueNumber,
          visitType: existing.visitType,
          firstName: existing.patientName.split(" ")[0],
          ahead: aheadNow,
          estimatedMinutes: roundUpToFive(aheadNow * SETTINGS.minutesPerPatient),
          smsOptIn: existing.smsOptIn,
          mobile: mobile,
          doctorName: SETTINGS.doctorName,
          createdAt: existing.createdAt,
          alreadyCheckedIn: true
        });
      }

      // Step 1 – find or create the patient.
      let patient = db.patients.find(function (x) { return x.mobile === mobile; });
      if (!patient) {
        patient = { id: makeId("p"), fullName: form.fullName, mobile: mobile, dob: form.dob, sex: form.sex, area: form.area };
        db.patients.push(patient);
      } else {
        // A returning patient may correct their name or area.
        patient.fullName = form.fullName || patient.fullName;
        patient.area = form.area || patient.area;
      }

      // Step 2 – make the queue entry.
      const entry = {
        id: makeId("qe"),
        queueDate: db.date,
        visitType: form.visitType,
        queueNumber: nextQueueNumber(db, form.visitType),
        patientId: patient.id,
        patientName: patient.fullName,
        mobile: mobile,
        smsOptIn: Boolean(form.smsOptIn),
        language: form.language === "si" ? "si" : "en",
        status: "Waiting",
        reminderSent: false,
        createdAt: new Date().toISOString(),
        calledAt: null
      };
      db.queueEntries.push(entry);

      const ahead = countAhead(db, entry);
      const minutes = roundUpToFive(ahead * SETTINGS.minutesPerPatient);

      // If they are already close, the "2 ahead" reminder is not needed.
      if (ahead <= SETTINGS.remindWhenAhead) entry.reminderSent = true;

      // Step 3 – SMS (only if the patient said yes).
      if (entry.smsOptIn) {
        queueSms(db, mobile, "QUEUE_ISSUED", entry.language, { number: entry.queueNumber, ahead: ahead, minutes: minutes });
      }

      save(db);
      return respond({
        id: entry.id,
        queueNumber: entry.queueNumber,
        visitType: entry.visitType,
        firstName: patient.fullName.split(" ")[0],
        ahead: ahead,
        estimatedMinutes: minutes,
        smsOptIn: entry.smsOptIn,
        mobile: mobile,
        doctorName: SETTINGS.doctorName,
        createdAt: entry.createdAt
      });
    },

    /* PATCH /api/queue/entries/:id/call – "Call next patient".
       In the real system the Doctor app (Member 1) presses this button.
       1. the person inside is marked Completed
       2. the next waiting person is marked Called + gets an SMS
       3. the person who is now 2 places away gets a reminder SMS */
    callNext: function (visitType) {
      const db = load();
      const type = visitType || "doctor";
      const list = entriesOfType(db, type);

      list.forEach(function (e) { if (e.status === "Called") e.status = "Completed"; });
      const next = list.find(function (e) { return e.status === "Waiting"; });

      if (next) {
        next.status = "Called";
        next.calledAt = new Date().toISOString();
        if (next.smsOptIn) {
          queueSms(db, next.mobile, "TURN_CALLED", next.language, {
            number: next.queueNumber,
            place: PLACES[type][next.language === "si" ? "si" : "en"]
          });
        }
      }
      sendTurnSoonReminders(db, type);
      save(db);
      return respond(next || null);
    },

    /* PATCH /api/queue/entries/:id  { status: "Cancelled" } */
    cancelEntry: function (entryId) {
      const db = load();
      const e = db.queueEntries.find(function (x) { return x.id === entryId; });
      if (e && (e.status === "Waiting" || e.status === "Called")) e.status = "Cancelled";
      sendTurnSoonReminders(db, e ? e.visitType : "doctor");
      save(db);
      return respond(e || null);
    },

    /* Staff list of today's queue (used only by the demo tools page). */
    listQueue: function () {
      const db = load();
      return respond(db.queueEntries.slice().sort(function (a, b) {
        return a.visitType.localeCompare(b.visitType) || a.queueNumber.localeCompare(b.queueNumber);
      }));
    },

    /* POST /api/notifications – other services call this.
       Example: the Laboratory service (Member 4) asks us to send
       "report ready" to a patient. */
    sendNotification: function (mobile, templateKey, language, data) {
      const db = load();
      const n = queueSms(db, mobile, templateKey, language, data || {});
      save(db);
      return respond(n);
    },

    /* GET /api/notifications – SMS history with delivery status. */
    listNotifications: function () {
      const db = load();
      return respond({ notifications: db.notifications, logs: db.notificationLogs });
    },

    /* Start the demo again with fresh sample data. */
    resetDemoData: function () {
      localStorage.removeItem(STORAGE_KEY);
      load();
      return respond(true);
    },

    // Name of the storage key – pages listen for changes to refresh live.
    storageKey: STORAGE_KEY
  };
})();
