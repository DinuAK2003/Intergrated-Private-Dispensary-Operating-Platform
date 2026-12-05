# Understanding the System – Simple English (Member 2)

**CareFlow · Group 19 · COSC 32133**
**Member 2 – Patient-facing module: Queue Management + Notification services, Registration kiosk, Public web portal**

---

## 1. What is CareFlow?

CareFlow is a system that runs the daily work of a small private dispensary. It covers everything **from the moment a patient takes a queue number** to **the moment the payment is saved in one ledger**.

The system has **7 microservices**. They all connect to the apps through **one API gateway**. Each team member builds one "slice", from the database to the screen.

| Member | Part |
|---|---|
| Member 1 (Team lead) | Patient & Medical Record, Authentication, API gateway, Doctor app |
| **Member 2 (this part)** | **Queue Management, Notification, Registration kiosk, Public portal** |
| Member 3 | Inventory, Finance, Mobile app (Assistant) |
| Member 4 | Laboratory & Sample, Lab technician screens |

---

## 2. Member 2's part at a glance

```
                  Patient
          ┌─────────┴──────────┐
          ▼                    ▼
 ┌─────────────────┐   ┌──────────────────────┐
 │ Registration    │   │ Public web portal    │
 │ Kiosk           │   │ Home · Find queue ·  │
 │ (6-step check-in)│  │ Services · CareBot   │
 └────────┬────────┘   └──────────┬───────────┘
          │  POST /queue/entries   │  GET /queue/summary
          │                        │  GET /queue/lookup
          ▼                        ▼  GET /doctor-availability (Member 1)
 ┌─────────────────────────────────────────────┐
 │        Queue Management service (M2)        │
 │   queue_db: queue_entries, queue_settings   │
 └──────────────────────┬──────────────────────┘
                        │ POST /notifications
                        ▼
 ┌─────────────────────────────────────────────┐
 │         Notification service (M2)           │◄── Lab service (M4): "report ready"
 │ notification_db: notification_templates,    │
 │   notifications, notification_logs          │
 └──────────────────────┬──────────────────────┘
                        ▼
               SMS gateway (Notify.lk)  ──►  patient's phone
```

**In this project:** the two back-end services (Queue + Notification) are written **inside the browser** in `assets/js/mock-api.js`. The data is saved in the browser's localStorage. When the real Node.js services are built, only the inside of `mock-api.js` needs to change to `fetch()` calls.

---

## 3. The parts, one by one

### 3.1 Registration Kiosk (`kiosk/index.html`)

A **tablet** (768 × 1024) in the waiting room. Patients check themselves in.

| Step | Screen | What happens |
|---|---|---|
| 1 | Welcome | "Start check-in" – choose EN / සිං |
| 2 | What brings you in today? | See a doctor / Collect medicine / Lab test |
| 3 | Mobile number | Number pad, 07X XXX XXXX. Returning patient: "Welcome back, Kasun" |
| 4 | A few details | Name, date of birth, sex, area, SMS consent. A returning patient **must type their date of birth** to confirm |
| 5 | Everything look right? | Summary + "Confirm check-in" |
| 6 | Ticket | Number like **A-024**, people ahead, time, "Print my ticket". Back to Welcome after 10 s |

**First letter of the number by visit type:**
- **A** = See a doctor (A-024)
- **M** = Collect medicine (M-003)
- **L** = Lab test – walk-in (L-002) → Proposal Journey B

### 3.2 Public Web Portal (`portal/`)

A website anyone can open without logging in, on a phone or a computer.

| Page | Shows |
|---|---|
| **Home** | Is the doctor in (Available / Busy / Unavailable), the number being seen now, how many are waiting, wait time for a new visit, consultation fee |
| **Home – doctor unavailable** | On days with no doctor: "Your care can still move forward" – the lab is open (Journey B) |
| **Find your queue** | Enter mobile number + queue number → your place, people ahead, time, SMS reminder on/off |
| **Services & prices** | Consultation fee, lab test prices, checks done by the doctor (ECG, eye), preparation tips |
| **CareBot** | Answers about fees, the queue, whether the doctor is in, opening hours. Emergency → **1990** |
| **404** | For a wrong link |

**Important:** the portal **never shows clinical records**. The doctor-availability API returns **only** the status and when it changed (exactly as the proposal says).

### 3.3 Queue Management service

**Life of a queue entry (Figma "Queue lifecycle"):**

```
  Patient gets a number at the kiosk
            │
            ▼
       ┌─────────┐   Doctor "Call next"   ┌────────┐   next "Call next"   ┌───────────┐
       │ Waiting │ ─────────────────────► │ Called │ ───────────────────► │ Completed │
       └────┬────┘                         └───┬────┘                      └───────────┘
            │   cancelled by reception/patient  │
            └──────────────┬───────────────────┘
                           ▼
                     ┌───────────┐
                     │ Cancelled │
                     └───────────┘
```

**What the Queue service does:**
1. **Gives a number** – the next number for today and that visit type (A-001, A-002 …). Starts from 001 each new day.
2. **People ahead** = Waiting people before me + 1 if someone is with the doctor
3. **Time** = people ahead × 4 minutes → rounded up to the next 5 (6 people → 25 minutes)
4. **Call next** – the person inside becomes Completed, the next Waiting person becomes Called + gets an SMS
5. **"2 ahead" reminder** – the person with exactly 2 people ahead gets one SMS
6. **Stops double check-in** – same day, same phone, same visit type → the same ticket again

### 3.4 Notification service

**Only this service sends SMS** (proposal: "Only one service sends SMS").

| Template | When | Who asks for it |
|---|---|---|
| `QUEUE_ISSUED` | A number is given at the kiosk | Queue service (M2) |
| `TURN_SOON` | 2 people are ahead | Queue service (M2) |
| `TURN_CALLED` | The doctor calls the patient | Queue service (M2) |
| `REPORT_READY` | The lab report is ready | Laboratory service (M4) |

**Journey of one SMS:** `Pending` → (gateway answers) → `Sent` or `Failed`. Every step is saved in `notification_logs` (delivery history – FR7.3).

**The SMS has no patient name and nothing about the illness.** Example:
> CareFlow: A-024 - it is your turn now. Please go to the doctor's room.

If the patient used Sinhala at the kiosk, the SMS is also in Sinhala.

---

## 4. The two patient journeys through Member 2's screens

### Journey A – normal doctor visit

```
1. At home: Portal Home → "Dr. Nimal Perera · Available", 8 waiting, ~35 min
2. At the dispensary: Kiosk → See a doctor → mobile → details → Confirm
3. Ticket: A-027 + SMS "Your number is A-027 …"                      [Queue + Notification]
4. Steps out for a while → Portal "Find your queue" → 3 patients ahead
5. 2 people ahead → SMS "only 2 patients are ahead of you"           [TURN_SOON]
6. Doctor presses "Call next" (Member 1 app) → SMS "it is your turn" [TURN_CALLED]
7. → the rest is Member 1 (consultation) and Member 3 (medicine + payment)
```

### Journey B – lab test on a day with no doctor

```
1. Portal Home → "Your care can still move forward. Our lab is open."
2. "Continue to lab walk-in" → Services page → lab prices and hours
3. Kiosk → "See a doctor" is greyed out → choose Lab test → L-002 ticket
4. Pays and gives the sample at the lab counter                    [Member 4 + 3]
5. Report arrives → Lab service → Notification → SMS "Your lab report is ready"  [REPORT_READY]
```

---

## 5. Where Member 2 connects to other members (integration points)

| From → To | What passes | In this project now |
|---|---|---|
| Queue (M2) → Patient & Medical (M1) | Patient called (queue_entry_id, patient_id) | `callNext()` – used from Demo tools |
| Queue (M2) → Notification (M2) | Number issued / turn called SMS | ✅ Built |
| Patient & Medical (M1) → Portal (M2) | Doctor availability (read-only) | `getDoctorAvailability()` – mock |
| Laboratory (M4) → Notification (M2) | Report-ready SMS | `sendNotification()` – used from Demo tools |
| Authentication (M1) → All | Token + role | Only the "Staff login" link on the portal (M1's) |

For the **week 4 API contract**, the names, inputs and outputs of these functions (see the comments in `mock-api.js`) can be shared with the team.

---

## 6. Security and privacy

| Risk | What we did |
|---|---|
| Someone uses another person's phone number to see their details | Portal: needs phone **+ queue number**. Kiosk: must **type the date of birth** to confirm |
| Full name shown on a public screen | **First name only** |
| Patient walks away from the kiosk and leaves details on screen | Auto reset after 75 s; 10 s on the ticket |
| SMS goes to the wrong person | The SMS has no name and no medical details |
| CareBot gives wrong medical advice | No diagnosis; emergency → 1990 |
| HTML/script typed into CareBot (XSS) | We use `textContent` |
| Data leak from the doctor-availability API | Returns **only** status + updatedAt |
| Search left in the browser | `sessionStorage` – deleted when the tab closes |
| Test data | **Dummy data only** (made-up names like Kasun Silva) |

---

## 7. How to run it

1. Extract the zip.
2. **Easiest way:** open the folder in VS Code and open `index.html` with the **Live Server** extension.
   (You can also just double-click `index.html` to open it in Chrome.)
3. From the start page, open Portal, Kiosk and Demo tools.
4. No internet is needed – even the fonts are inside the project.

> **Note:** open the kiosk and the portal in the same browser (they share data through that browser's localStorage).

---

## 8. Viva demo steps (5 minutes)

1. **Demo tools** → "Reset demo data" (A-018 with the doctor, 8 waiting).
2. **Portal Home** – show the live queue. Switch EN ↔ සිං and Light ↔ Dark. Make the browser narrow to show the phone layout.
3. **Kiosk** (another tab) → See a doctor → `0771234567` (Kasun – returning patient) → type a **wrong** date of birth (e.g. 01/01/1990) to show the error → the right one **14 Feb 1992** → Confirm → ticket. (Kasun already has A-024, so the same A-024 ticket comes back – the double check-in rule.)
4. New patient: `0719998888` → new details → **A-027**.
5. **Portal Home** – the waiting count goes up (without refreshing).
6. **Demo tools** → SMS outbox shows `QUEUE_ISSUED` → `Sent`.
7. Demo tools → press "Call next – Doctor" a few times → `TURN_CALLED` and `TURN_SOON` SMS.
8. **Find your queue** → `0771234567` + `A-024` → fewer people ahead.
9. Demo tools → doctor **Unavailable** → Portal Home changes to "Your care can still move forward"; on the kiosk "See a doctor" is greyed out.
10. **CareBot** → "How long is the queue?" (live), "I have chest pain" (1990).

---

## 9. Next steps

- Build the real **Queue service** and **Notification service** with Node.js + Express + TypeScript + PostgreSQL (Prisma); change the functions in `mock-api.js` to `fetch()` calls.
- Connect Notify.lk / the Twilio sandbox to the Notification service.
- Jest + Supertest tests (proposal: 70% coverage).
- Get the real "Staff login" link and the doctor-availability endpoint from Member 1.
- Ask someone to review the Sinhala text.
