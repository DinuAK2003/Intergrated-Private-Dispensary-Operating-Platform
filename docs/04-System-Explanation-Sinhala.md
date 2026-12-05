# System එක තේරුම් ගැනීම – සිංහලෙන් (Member 2)

**CareFlow · Group 19 · COSC 32133**
**Member 2 – Patient-facing module: Queue Management + Notification services, Registration kiosk, Public web portal**

---

## 1. CareFlow කියන්නේ මොකක්ද?

CareFlow කියන්නේ පුද්ගලික බෙහෙත් ශාලාවක (private dispensary) දවසේ වැඩ ඔක්කොම digital කරන system එකක්. රෝගියා **පෝලිම් අංකයක් ගන්න මොහොතේ ඉඳන්**, **ගෙවීම ledger එකේ සටහන් වෙනකල්** ඔක්කොම මේකෙන් කරනවා.

System එකේ **microservices 7ක්** තියෙනවා. ඒවා ඔක්කොම **API gateway** එකක් හරහා apps වලට සම්බන්ධ වෙනවා. Team එකේ හැම member කෙනෙක්ම database එකේ ඉඳන් screen එක දක්වා එක "slice" එකක් හදනවා.

| Member | කොටස |
|---|---|
| Member 1 (Team lead) | Patient & Medical Record, Authentication, API gateway, Doctor app |
| **Member 2 (මේ කොටස)** | **Queue Management, Notification, Registration kiosk, Public portal** |
| Member 3 | Inventory, Finance, Mobile app (Assistant) |
| Member 4 | Laboratory & Sample, Lab technician screens |

---

## 2. Member 2 ගේ කොටස – එක බැල්මකින්

```
              රෝගියා (Patient)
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
               SMS gateway (Notify.lk)  ──►  රෝගියාගේ phone එක
```

**මේ project එකේ:** Back-end services දෙක (Queue + Notification) `assets/js/mock-api.js` එකේ **browser එක ඇතුළේ** ලියලා තියෙන්නේ. Data save වෙන්නේ browser එකේ localStorage එකේ. Real Node.js services හැදුවම `mock-api.js` එකේ ඇතුළ විතරක් `fetch()` calls වලට මාරු කළාම ඇති.

---

## 3. කොටස් එකින් එක

### 3.1 Registration Kiosk (`kiosk/index.html`)

බෙහෙත් ශාලාවේ waiting room එකේ තියෙන **tablet එකක්** (768 × 1024). රෝගියා තමන්ම check-in වෙනවා.

| Step | Screen | වෙන දේ |
|---|---|---|
| 1 | Welcome | "Start check-in" – EN / සිං තෝරන්න පුළුවන් |
| 2 | What brings you in today? | See a doctor / Collect medicine / Lab test |
| 3 | Mobile number | Number pad එකෙන් 07X XXX XXXX. පරණ රෝගියෙක් නම් "Welcome back, Kasun" |
| 4 | A few details | නම, උපන් දිනය, sex, area, SMS කැමැත්ත. පරණ රෝගියා **උපන් දිනය type කරලා තහවුරු කරන්න ඕන** |
| 5 | Everything look right? | සාරාංශය + "Confirm check-in" |
| 6 | Ticket | **A-024** වගේ අංකය, ඉස්සරහින් කී දෙනෙක්, කාලය, "Print my ticket". තත්පර 10කින් Welcome එකට |

**Visit type අනුව අංකයේ මුල් අකුර:**
- **A** = See a doctor (A-024)
- **M** = Collect medicine (M-003)
- **L** = Lab test – walk-in (L-002) → Proposal Journey B

### 3.2 Public Web Portal (`portal/`)

ඕනම කෙනෙක්ට, login නැතුව, phone එකෙන් හෝ computer එකෙන් බලන්න පුළුවන් website එක.

| Page | පෙන්නන්නේ |
|---|---|
| **Home** | Doctor ඉන්නවද (Available / Busy / Unavailable), දැන් පරීක්ෂා කරන අංකය, රැඳී සිටින ගණන, අලුතින් ආවොත් කාලය, consultation fee |
| **Home – Doctor unavailable** | Doctor නැති දවසට: "Your care can still move forward" – lab එක විවෘතයි (Journey B) |
| **Find your queue** | Mobile number + queue number දාලා තමන්ගේ ස්ථානය, ඉස්සරහින් කී දෙනෙක්, කාලය, SMS reminder on/off |
| **Services & prices** | Consultation fee, lab test මිල, doctor ළඟ කරන checks (ECG, eye), සූදානම් වෙන්න tips |
| **CareBot** | ගාස්තු, පෝලිම, doctor ඉන්නවද, වේලාවන් ගැන ප්‍රශ්න වලට උත්තර. Emergency නම් **1990** |
| **404** | වැරදි link එකක් නම් |

**වැදගත්:** Portal එක **කිසිම වෛද්‍ය තොරතුරක් (clinical record) පෙන්නන්නේ නැහැ.** Doctor availability API එක return කරන්නේ status එක සහ වෙනස් වුණ වෙලාව **විතරයි** (proposal එකේ කියන විදිහටම).

### 3.3 Queue Management service

**Queue entry එකක ජීවන චක්‍රය (Figma "Queue lifecycle"):**

```
  Kiosk එකෙන් අංකය ගන්නවා
            │
            ▼
       ┌─────────┐   Doctor "Call next"   ┌────────┐   ඊළඟ "Call next"   ┌───────────┐
       │ Waiting │ ─────────────────────► │ Called │ ───────────────────► │ Completed │
       └────┬────┘                         └───┬────┘                      └───────────┘
            │  Reception / රෝගියා අවලංගු කළොත්   │
            └──────────────┬───────────────────┘
                           ▼
                     ┌───────────┐
                     │ Cancelled │
                     └───────────┘
```

**Queue service කරන වැඩ:**
1. **අංකය දෙනවා** – අද දවසට, visit type එකට, ඊළඟ අංකය (A-001, A-002 …). අලුත් දවසක 001 සිට.
2. **ඉස්සරහින් ගණන** = මට කලින් Waiting අය + doctor ළඟ කෙනෙක් ඉන්නවා නම් 1
3. **කාලය** = ඉස්සරහින් × විනාඩි 4 → ඊළඟ 5 ට round up (6 දෙනෙක් → විනාඩි 25)
4. **Call next** – දැන් ඇතුළේ ඉන්න කෙනා Completed, ඊළඟ Waiting කෙනා Called + SMS
5. **"2 ahead" reminder** – හරියටම 2 දෙනෙක් ඉස්සරහින් ඉන්න කෙනාට එක පාරක් SMS
6. **Duplicate check-in නවත්වනවා** – එකම දවසේ, එකම phone, එකම visit type → පරණ ticket එකම

### 3.4 Notification service

**SMS යවන්නේ මේ service එක විතරයි** (proposal: "Only one service sends SMS").

| Template | කවදාද | කවුද ඉල්ලන්නේ |
|---|---|---|
| `QUEUE_ISSUED` | Kiosk එකෙන් අංකය ගත්තාම | Queue service (M2) |
| `TURN_SOON` | 2 දෙනෙක් ඉස්සරහින් ඉන්නකොට | Queue service (M2) |
| `TURN_CALLED` | Doctor call කළාම | Queue service (M2) |
| `REPORT_READY` | Lab report එක සූදානම් වුණාම | Laboratory service (M4) |

**SMS එකක ගමන:** `Pending` → (gateway එක උත්තර දුන්නම) → `Sent` හෝ `Failed`. හැම පියවරක්ම `notification_logs` එකේ සටහන් වෙනවා (delivery history – FR7.3).

**SMS එකේ රෝගියාගේ නම හෝ ලෙඩේ ගැන කිසිවක් නැහැ.** උදා:
> CareFlow: A-024 - it is your turn now. Please go to the doctor's room.

රෝගියා kiosk එකේ සිංහල තෝරලා තිබුණොත් SMS එකත් සිංහලෙන් යනවා.

---

## 4. Patient journeys දෙක – Member 2 ගේ screens හරහා

### Journey A – සාමාන්‍ය වෛද්‍ය හමුවීම

```
1. ගෙදර ඉඳන් Portal Home → "Dr. Nimal Perera · Available", 8 waiting, ~35 min
2. බෙහෙත් ශාලාවට ඇවිත් Kiosk → See a doctor → mobile → details → Confirm
3. Ticket: A-027 + SMS "Your number is A-027 …"                      [Queue + Notification]
4. ටිකක් එළියට ගිහින් ඉඳන් → Portal "Find your queue" → 3 patients ahead
5. 2 දෙනෙක් ඉස්සරහින් → SMS "only 2 patients are ahead of you"     [TURN_SOON]
6. Doctor "Call next" (Member 1 app) → SMS "it is your turn now"     [TURN_CALLED]
7. → ඉතුරු ටික Member 1 (consultation), Member 3 (medicine + payment)
```

### Journey B – Doctor නැති දවසක lab test

```
1. Portal Home → "Your care can still move forward. Our lab is open."
2. "Continue to lab walk-in" → Services page → lab මිල සහ වේලාව
3. Kiosk → "See a doctor" අළු පාටයි → Lab test තෝරනවා → L-002 ticket
4. Lab counter එකේ ගෙවලා සාම්පලය දෙනවා                         [Member 4 + 3]
5. Report එක ආවම Lab service → Notification → SMS "Your lab report is ready"  [REPORT_READY]
```

---

## 5. අනිත් members එක්ක සම්බන්ධ වෙන තැන් (Integration points)

| කාගෙන් → කාටද | මොකක්ද යන්නේ | දැනට මේ project එකේ |
|---|---|---|
| Queue (M2) → Patient & Medical (M1) | Patient called (queue_entry_id, patient_id) | `callNext()` – Demo tools එකෙන් |
| Queue (M2) → Notification (M2) | Number issued / turn called SMS | ✅ හදලා තියෙනවා |
| Patient & Medical (M1) → Portal (M2) | Doctor availability (read-only) | `getDoctorAvailability()` – mock |
| Laboratory (M4) → Notification (M2) | Report-ready SMS | `sendNotification()` – Demo tools එකෙන් |
| Authentication (M1) → All | Token + role | Portal එකේ "Staff login" link එක විතරයි (M1 ගේ) |

**Week 4 API contract එකට** මේ functions වල නම්, inputs, outputs (`mock-api.js` එකේ comments වල තියෙනවා) team එකට දෙන්න පුළුවන්.

---

## 6. ආරක්ෂාව සහ Privacy

| අවදානම | අපි කරපු දේ |
|---|---|
| කෙනෙක් වෙන කෙනෙක්ගේ phone number එකෙන් තොරතුරු බලනවා | Portal: phone **+ queue number** දෙකම ඕන. Kiosk: **උපන් දිනය type කරලා** තහවුරු කරන්න ඕන |
| Public screen එකේ සම්පූර්ණ නම පේනවා | **මුල් නම විතරයි** |
| Kiosk එකේ කෙනෙක් අතහැරලා ගියාම තොරතුරු පේනවා | තත්පර 75කින් auto reset; ticket එකට තත්පර 10 |
| SMS එකක් වැරදි කෙනෙකුට ගියොත් | SMS එකේ නමක් හෝ වෛද්‍ය තොරතුරක් නැහැ |
| CareBot එකෙන් වැරදි වෛද්‍ය උපදෙස් | Diagnosis දෙන්නේ නැහැ; emergency → 1990 |
| CareBot එකට HTML/script type කිරීම (XSS) | `textContent` පාවිච්චි කරනවා |
| Doctor availability API එකෙන් data leak | Status + updatedAt **විතරයි** return කරන්නේ |
| Search එක browser එකේ ඉතුරු වීම | `sessionStorage` – tab එක වැහුවම මැකෙනවා |
| Test data | **Dummy data විතරයි** (Kasun Silva වගේ බොරු නම්) |

---

## 7. Run කරන්නේ කොහොමද?

1. Zip එක extract කරන්න.
2. **ලේසිම විදිහ:** VS Code එකේ folder එක open කරලා **Live Server** extension එකෙන් `index.html` open කරන්න.
   (නැත්නම් Chrome එකෙන් `index.html` file එක double-click කරලා open කරන්නත් පුළුවන්.)
3. Start page එකෙන් Portal, Kiosk, Demo tools open කරන්න.
4. Internet ඕන නැහැ – fonts පවා project එක ඇතුළේ.

> **සටහන:** Kiosk එක සහ portal එක එකම browser එකේ open කරන්න (data share වෙන්නේ එකම browser එකේ localStorage එක හරහා).

---

## 8. Viva demo එකට පියවර (විනාඩි 5)

1. **Demo tools** → "Reset demo data" (A-018 doctor ළඟ, 8 waiting).
2. **Portal Home** – live queue පෙන්නන්න. EN ↔ සිං, Light ↔ Dark මාරු කරන්න. Browser එක පොඩි කරලා phone layout එක පෙන්නන්න.
3. **Kiosk** (වෙනත් tab එකක) → See a doctor → `0771234567` (Kasun – පරණ රෝගියා) → උපන් දිනය **වැරදියට** (උදා: 01/01/1990) දාලා error එක පෙන්නන්න → හරි එක **14 Feb 1992** → Confirm → ticket. (Kasun ට දැනටමත් A-024 තියෙන නිසා A-024 ticket එකම ආයෙත් එනවා – duplicate check එක.)
4. අලුත් රෝගියෙක්: `0719998888` → අලුත් details → **A-027**.
5. **Portal Home** – waiting count එක වැඩි වෙලා (refresh නොකර).
6. **Demo tools** → SMS outbox එකේ `QUEUE_ISSUED` → `Sent`.
7. Demo tools → "Call next – Doctor" කිහිප පාරක් → `TURN_CALLED`, `TURN_SOON` SMS.
8. **Find your queue** → `0771234567` + `A-024` → ඉස්සරහින් ගණන අඩු වෙලා.
9. Demo tools → Doctor **Unavailable** → Portal Home එක "Your care can still move forward" වෙනවා; Kiosk එකේ "See a doctor" අළු පාටයි.
10. **CareBot** → "How long is the queue?" (live), "I have chest pain" (1990).

---

## 9. ඊළඟට කරන්න තියෙන දේ (Next steps)

- Real **Queue service** සහ **Notification service** Node.js + Express + TypeScript + PostgreSQL (Prisma) වලින් හදන්න; `mock-api.js` එකේ functions `fetch()` calls වලට මාරු කරන්න.
- Notify.lk / Twilio sandbox එක Notification service එකට සම්බන්ධ කරන්න.
- Jest + Supertest tests (proposal: 70% coverage).
- Member 1 ගෙන් real "Staff login" link එක සහ doctor-availability endpoint එක ගන්න.
- සිංහල text ටික කෙනෙක් ලවා review කරගන්න.
