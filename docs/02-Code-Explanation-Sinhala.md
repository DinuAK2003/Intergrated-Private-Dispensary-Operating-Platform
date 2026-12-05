# Code එක තේරුම් ගැනීම – සිංහලෙන් (Member 2)

**CareFlow · Group 19 · COSC 32133 · Patient-facing module**

මේ note එකෙන් **code එක ලියලා තියෙන්නේ කොහොමද, හැම file එකක්ම කරන්නේ මොකක්ද, වැදගත් කොටස් වැඩ කරන්නේ කොහොමද** කියලා පියවරෙන් පියවර පැහැදිලි කරනවා. Code එකේ ඇතුළෙත් simple English comments තියෙනවා – මේ note එක ඒවා එක්ක එකට කියවන්න.

---

## 1. Folder structure එක

```
careflow-member2/
├── index.html                 ← Start page (portal, kiosk, tools වලට links)
├── portal/                    ← Public web portal (Figma 02 + 03)
│   ├── index.html             ← Home (+ "Doctor unavailable" view)
│   ├── find-queue.html        ← Find your queue
│   ├── services.html          ← Services & prices
│   └── 404.html               ← Page not found
├── kiosk/
│   └── index.html             ← Registration kiosk, steps 6ම (Figma 04)
├── tools/
│   └── demo-tools.html        ← Testing වලට විතරයි (Figma එකේ නැහැ)
├── assets/
│   ├── css/
│   │   ├── fonts.css          ← Font files load කරන තැන
│   │   ├── tokens.css         ← පාටවල්, අකුරු, spacing (Design System)
│   │   ├── base.css           ← Buttons, inputs, status badges, cards
│   │   ├── portal.css         ← Portal pages වල layout
│   │   ├── carebot.css        ← CareBot panel එක
│   │   ├── kiosk.css          ← Kiosk එකේ layout
│   │   └── tools.css          ← Demo tools page එක
│   ├── js/
│   │   ├── theme-init.js      ← Page එක draw වෙන්න කලින් theme/language set කරනවා
│   │   ├── i18n.js            ← English + සිංහල වචන ඔක්කොම
│   │   ├── mock-api.js        ← Queue + Notification service (බොරු back-end)
│   │   ├── common.js          ← හැම page එකටම පොදු functions
│   │   ├── portal-home.js     ← Home page එකේ live data
│   │   ├── find-queue.js      ← Find your queue page එක
│   │   ├── services.js        ← Services page එකේ doctor status
│   │   ├── carebot.js         ← CareBot chat එක
│   │   ├── kiosk.js           ← Kiosk wizard එක (steps 6)
│   │   └── demo-tools.js      ← Demo tools page එක
│   └── fonts/                 ← Inter, Plus Jakarta Sans, Noto Sans Sinhala
└── docs/                      ← මේ notes
```

**ප්‍රධාන අදහස:** HTML = page එකේ **ව්‍යුහය (structure)**, CSS = **පෙනුම (look)**, JavaScript = **හැසිරීම (behaviour)**. මේ තුන වෙන වෙනම files වල තියෙන නිසා වෙනස්කම් කරන්න ලේසියි.

---

## 2. CSS files – load වෙන පිළිවෙළ වැදගත්

හැම HTML page එකකම `<head>` එකේ CSS මේ පිළිවෙළට load වෙනවා:

```html
<link rel="stylesheet" href="../assets/css/fonts.css">   <!-- 1. fonts -->
<link rel="stylesheet" href="../assets/css/tokens.css">  <!-- 2. පාටවල්/ප්‍රමාණ -->
<link rel="stylesheet" href="../assets/css/base.css">    <!-- 3. පොදු කොටස් -->
<link rel="stylesheet" href="../assets/css/portal.css">  <!-- 4. page එකට විශේෂ -->
```

පසුව load වෙන file එකේ rule එක, කලින් එකේ rule එකට උඩින් යනවා (same specificity නම්). ඒ නිසා **පොදු දේවල් මුලින්, විශේෂ දේවල් අන්තිමට.**

### 2.1 `tokens.css` – Design tokens (CSS variables)

Figma Design System එකේ පාටවල් මෙතන **CSS variables** විදිහට තියෙනවා:

```css
:root {
  --care-blue: #1769C4;
  --patient: #FF6B57;
  --bg: #F6F8FB;
  --ink: #142D48;
}
```

- `:root` = `<html>` element එක. මෙතන දාන variable එක page එකේ ඕනම තැනක පාවිච්චි කරන්න පුළුවන්.
- පාවිච්චි කරන්නේ `var(--care-blue)` කියලා.
- **වාසිය:** පාටක් වෙනස් කරන්න ඕන නම් **එක තැනක** වෙනස් කළාම ඇති – website එක පුරාම වෙනස් වෙනවා.

**Dark theme එක වැඩ කරන්නේ කොහොමද?**

```css
[data-theme="dark"] {
  --bg: #0F1420;
  --ink: #F2F5F9;
}
```

`<html data-theme="dark">` වුණාම මේ අගයන් light ඒවා වෙනුවට යනවා. **අනිත් CSS එක වෙනස් කරන්න ඕන නැහැ** – ඒවා `var(--bg)` පාවිච්චි කරන නිසා automatically dark පාටවල් ගන්නවා.

### 2.2 `base.css` – නැවත නැවත පාවිච්චි වෙන කොටස්

| Class | කරන්නේ |
|---|---|
| `.btn`, `.btn-primary`, `.btn-secondary` | Buttons (Figma "Primary button feedback": normal, hover, pressed, disabled) |
| `.input`, `.field`, `.field-error` | Input boxes (normal, focus = නිල් border, error = රතු border) |
| `.status`, `.status--waiting` … | පාට තිතක් + වචනයක් (Waiting, Called, Completed, Cancelled, Available…) |
| `.card`, `.card--blue` … | සුදු/පාට කොටු |
| `.notice--ok`, `.notice--error` | කොළ/රතු පණිවිඩ කොටු |
| `.visually-hidden` | Screen එකේ පේන්නේ නැහැ, නමුත් screen reader එකට කියවන්න පුළුවන් |

**Status badge එකේ තිත හැදෙන්නේ කොහොමද?**

```css
.status::before {
  content: "";
  width: 9px; height: 9px;
  border-radius: 50%;
  background: currentColor;  /* අකුරේ පාටම ගන්නවා */
}
.status--waiting { color: var(--warn); }
```

`::before` කියන්නේ element එක ඇතුළේ මුලින්ම හැදෙන "බොරු" element එකක්. `currentColor` නිසා තිතේ පාට අකුරේ පාටමයි. ඒ නිසා class එක මාරු කළාම තිතයි අකුරයි දෙකම පාට මාරු වෙනවා.

**Error border එක:** JavaScript එකෙන් input එකට `aria-invalid="true"` දැම්මාම, CSS එකේ මේ rule එක වැඩ කරනවා:

```css
.input[aria-invalid="true"] { border-color: var(--danger); }
```

`aria-invalid` screen reader එකටත් "මේක වැරදියි" කියලා කියනවා – එක attribute එකකින් වැඩ දෙකක්.

### 2.3 `portal.css` – Responsive design (media queries)

```css
@media (max-width: 900px) {
  .grid-2-1 { grid-template-columns: 1fr; }   /* columns 2 → 1 */
  .menu-toggle { display: inline-flex; }      /* Menu button එක පෙන්නන්න */
  .site-nav { display: none; }                /* menu එක හංගන්න */
  .site-header.is-open .site-nav { display: flex; }
}
```

- Screen එක **900px ට අඩු** නම් (Tablet portrait 834) columns එක යට එක එනවා.
- `600px ට අඩු` (phone) – stats එක යට එක, buttons full width.
- Menu button එක click කළාම JavaScript එකෙන් header එකට `is-open` class එක දානවා → menu එක පේනවා.

**Grid layout:** `display: grid; grid-template-columns: 2fr 1fr;` = columns දෙකක්, පළමු එක දෙවැන්න වගේ දෙගුණයක් පළලයි. (`fr` = "fraction" – ඉතුරු ඉඩෙන් කොටසක්.)

### 2.4 `kiosk.css` – වැදගත් කොටස්

- **64px buttons:** `.k-btn { min-height: 64px; }` – Figma rule: kiosk එකේ ප්‍රධාන buttons 64px.
- **Buttons පහළටම:** Step එක `display: flex; flex-direction: column;` සහ buttons row එකට `margin-top: auto;` – ඉතුරු ඉඩ ඔක්කොම උඩින් ගන්නවා, buttons පහළට තල්ලු වෙනවා.
- **තෝරපු card එක coral පාට:**
  ```css
  .k-choice:has(input:checked) { background: var(--soft-coral); border-color: var(--patient); }
  ```
  `:has()` = "ඇතුළේ checked radio එකක් **තියෙන** label එක". JavaScript නැතුවම පාට වෙනස් වෙනවා.
- **Print කරන්නේ ticket එක විතරයි:**
  ```css
  @media print {
    body * { visibility: hidden; }
    .ticket, .ticket * { visibility: visible; }
  }
  ```

---

## 3. JavaScript files

### 3.1 Scripts load වෙන පිළිවෙළ

Page එකක් අන්තිමට (`</body>` ට කලින්):

```html
<script src="../assets/js/i18n.js"></script>      <!-- 1. වචන (CF_WORDS) -->
<script src="../assets/js/mock-api.js"></script>  <!-- 2. CareFlowAPI -->
<script src="../assets/js/common.js"></script>    <!-- 3. CF helpers -->
<script src="../assets/js/portal-home.js"></script> <!-- 4. මේ page එකේ script -->
```

පිළිවෙළ වැදගත්: `common.js` එක `CF_WORDS` පාවිච්චි කරනවා, page scripts `CF` සහ `CareFlowAPI` පාවිච්චි කරනවා. ඒ නිසා ඒවා කලින් load වෙන්න ඕන.

`theme-init.js` විතරක් `<head>` එකේ load වෙනවා – page එක draw වෙන්න **කලින්** theme එක set කරන්න. නැත්නම් dark mode user කෙනෙක්ට මුලින් සුදු screen එකක් "flash" වෙලා පේනවා.

### 3.2 `(function () { ... })();` – IIFE කියන්නේ මොකක්ද?

හැම script එකක්ම මේ විදිහට පටන් ගන්නවා:

```js
(function () {
  const form = document.getElementById("find-form");
  ...
})();
```

මේකට **IIFE** (Immediately Invoked Function Expression) කියනවා. Function එකක් හදලා **වහාම run කරනවා**. වාසිය: ඇතුළේ හදන variables (`form` වගේ) අනිත් scripts වල variables එක්ක ගැටෙන්නේ නැහැ.

### 3.3 `i18n.js` – භාෂා දෙක

```js
const CF_WORDS = {
  en: { "home.title1": "Good care.", ... },
  si: { "home.title1": "හොඳ සත්කාරයක්.", ... }
};
```

HTML එකේ:

```html
<span data-i18n="home.title1">Good care.</span>
```

`common.js` එකේ `applyWords()` function එක `data-i18n` තියෙන හැම element එකක්ම හොයලා, තෝරපු භාෂාවේ text එක දානවා. **අලුත් වචනයක් එකතු කරන්න:** `en` සහ `si` දෙකටම එකම key එකෙන් දාන්න, HTML එකේ `data-i18n="key"` දාන්න.

`{n}` වගේ හිඩැස් JavaScript එකෙන් පුරවනවා:

```js
CF.t("find.ahead", { n: 6 })   // → "6 patients ahead of you"
                               // → "ඔබට පෙර රෝගීන් 6 දෙනෙක්"
```

### 3.4 `common.js` – `CF` object එක

| Function | කරන්නේ |
|---|---|
| `CF.t(key, vars)` | වචනයක් තෝරපු භාෂාවෙන් ගන්නවා |
| `CF.applyWords()` | Page එකේ `data-i18n` ඔක්කොම translate කරනවා |
| `CF.lang()` | දැන් භාෂාව `"en"` ද `"si"` ද |
| `CF.money(1250)` | `"LKR 1,250.00"` |
| `CF.dateText(date, true)` | `"22 NOV 2026"` |
| `CF.statusClass("Waiting")` | `"status--waiting"` |
| `CF.onDataChange(fn, 15)` | Data වෙනස් වුණාම `fn` run කරනවා (live update) |

**Language button එබුවම:** `<html lang="si">` වෙනවා → localStorage එකේ save වෙනවා → `applyWords()` → `cf:language` කියන **custom event** එකක් යවනවා. Page scripts මේ event එකට "අහගෙන" ඉඳලා, JavaScript එකෙන් හදපු text (උදා: "6 patients ahead") නැවත draw කරනවා:

```js
document.addEventListener("cf:language", draw);
```

**Live update වෙන්නේ කොහොමද?**

```js
window.addEventListener("storage", function (event) { ... callback(); });
setInterval(callback, 15 * 1000);
```

- `storage` event: **වෙනත් tab එකක** (උදා: kiosk) localStorage වෙනස් කළ ගමන් මේ tab එකට දැනුම් දෙනවා → වහාම update.
- `setInterval`: තත්පර 15න් 15ට නැවත data ගන්නවා (real server එකක් එක්ක polling වගේ).

### 3.5 `mock-api.js` – Member 2 ගේ back-end (බොරු එක)

මේක තමයි Member 2 ගේ **Queue Management service** සහ **Notification service** වල logic එක. Real back-end එක (Node.js + Express + PostgreSQL) තාම නැති නිසා, data **browser එකේ localStorage** එකේ save කරනවා.

**Tables (proposal එකෙන්):**

| Proposal table | `mock-api.js` එකේ |
|---|---|
| `queue_entries` | `db.queueEntries` (array) |
| `queue_settings` | `SETTINGS` object |
| `notification_templates` | `TEMPLATES` object |
| `notifications` | `db.notifications` |
| `notification_logs` | `db.notificationLogs` |

**හැම function එකක්ම Promise එකක් return කරනවා:**

```js
function respond(value) {
  return new Promise(function (resolve) {
    setTimeout(function () { resolve(value); }, 250);
  });
}
```

ඒ නිසා pages වල `await` පාවිච්චි කරනවා:

```js
const summary = await CareFlowAPI.getQueueSummary();
```

`fetch()` එකත් Promise එකක් return කරන නිසා, real API එක ආවම **page code එක වෙනස් කරන්න ඕන නැහැ** – `mock-api.js` එක ඇතුළ විතරක් වෙනස් කරන්න:

```js
// දැන් (mock):
getQueueSummary: function () { const db = load(); ... return respond({...}); }

// පසුව (real API):
getQueueSummary: async function () {
  const res = await fetch("/api/queue/summary");
  return res.json();
}
```

**වැදගත් functions:**

| Function | Real endpoint එක | කරන්නේ |
|---|---|---|
| `getDoctorAvailability()` | `GET /api/doctor-availability` | Status + updatedAt විතරයි (public) |
| `getQueueSummary()` | `GET /api/queue/summary` | Now seeing, waiting count, estimate (නම් නැහැ) |
| `findMyQueue(mobile, number)` | `GET /api/queue/lookup` | අංක දෙකම ගැළපුණොත් විතරක් result |
| `findPatientByMobile(mobile)` | Member 1 ගේ Patient service | මුල් නම, sex, area (DOB නැහැ) |
| `verifyPatientDob(id, dob)` | Member 1 ගේ Patient service | `true` / `false` විතරයි |
| `createQueueEntry(form)` | `POST /api/queue/entries` | අලුත් අංකය + SMS |
| `callNext(type)` | `PATCH /api/queue/entries/:id/call` | ඊළඟ කෙනා කැඳවනවා + SMS |
| `cancelEntry(id)` | `PATCH /api/queue/entries/:id` | Cancelled කරනවා |
| `sendNotification(...)` | `POST /api/notifications` | Lab service (Member 4) එකෙන් call කරන්නේ |
| `listNotifications()` | `GET /api/notifications` | SMS history |

**ඉස්සරහින් ඉන්න ගණන ගණනය කරන්නේ කොහොමද? (`countAhead`)**

```
ඉස්සරහින් = මට වඩා අඩු අංකයක් තියෙන Waiting අය + (doctor ළඟ කෙනෙක් ඉන්නවා නම් 1)
ඇස්තමේන්තු කාලය = ඉස්සරහින් × විනාඩි 4, ඊළඟ 5 ට round up
උදා: 6 × 4 = 24 → 25 minutes
```

**ඊළඟ අංකය (`nextQueueNumber`):** ඒ visit type එකේ අද පාවිච්චි කරපු ලොකුම අංකය + 1, ඉලක්කම් 3කට pad කරනවා (`"A-" + "027"`). දවස මාරු වුණාම (`db.date !== todayText()`) අංක 001 සිට ආයෙත් පටන් ගන්නවා.

**SMS යවන්නේ කොහොමද? (`queueSms` → `finishSms`)**

1. Template එක තෝරලා `{number}` වගේ හිඩැස් පුරවනවා (`fillTemplate`)
2. `status: "Pending"` කියලා `notifications` එකට දානවා + log එකක්
3. තත්පර 1.5කට පස්සේ `finishSms` → number එක හරි නම් `"Sent"`, නැත්නම් `"Failed"` + log එකක්

SMS එකේ **රෝගියාගේ නම හෝ වෛද්‍ය තොරතුරු නැහැ** – අංකය සහ යන්න ඕන තැන විතරයි.

**"Turn soon" reminder (`sendTurnSoonReminders`):** Queue එක ඉස්සරහට ගිය හැම වෙලාවකම, හරියටම **2 දෙනෙක් ඉස්සරහින්** ඉන්න කෙනාට SMS එකක් යවනවා. `reminderSent = true` කරන නිසා එක පාරයි යන්නේ.

### 3.6 `portal-home.js`

```js
const [doctor, queue] = await Promise.all([
  CareFlowAPI.getDoctorAvailability(),
  CareFlowAPI.getQueueSummary()
]);
```

`Promise.all` = requests දෙකම **එකවර** යවනවා (එකකට පස්සේ අනිත් එක නොවේ) → වේගවත්.

```js
const away = doctor.status === "Unavailable";
viewOpen.hidden = away;
viewAway.hidden = !away;
```

Doctor නැත්නම් normal view එක හංගලා "Your care can still move forward" view එක පෙන්නනවා. `try { } catch { }` නිසා data එන්නේ නැත්නම් page එක කැඩෙන්නේ නැහැ – රතු error පණිවිඩයක් පෙන්නනවා.

### 3.7 `find-queue.js`

1. `form.addEventListener("submit", ...)` – form එක send කළාම
2. `event.preventDefault()` – page එක reload වෙන එක නවත්වනවා
3. `normaliseMobile()` – `"0771234567"`, `"+94 77 123 4567"` ඔක්කොම `"+94771234567"` කරනවා; වැරදි නම් `null`
4. `normaliseQueueNumber()` – `"a24"` → `"A-024"`
5. වැරදි නම් `setError()` – රතු border + පණිවිඩය
6. Button එක "Searching…" කරලා disable කරනවා (දෙපාරක් click කරන එක නවත්වන්න)
7. Result එක `drawResult()` – status එක අනුව වෙනස් text (Waiting / Called / Completed / Cancelled)
8. Search එක `sessionStorage` එකේ save – page refresh කළත් තියෙනවා, **tab එක වැහුවම මැකෙනවා** (privacy)

### 3.8 `kiosk.js` – Wizard එක

**State object එක:** Kiosk එකේ රෝගියා දාන ඔක්කොම **එක object එකක**:

```js
let visit = {
  step: 1, visitType: null, mobileDigits: "", patient: null,
  fullName: "", dob: "", sex: "", area: "", smsOptIn: true, ticket: null
};
```

**Step මාරු කරන්නේ (`goTo`):**

```js
steps.forEach(function (section) {
  section.hidden = Number(section.dataset.step) !== stepNumber;
});
```

HTML එකේ `<section class="k-step" data-step="3">` කියලා steps 6ම තියෙනවා. `goTo(3)` කළාම step 3 විතරක් පේනවා. `dataset.step` = `data-step` attribute එකේ අගය.

**Number pad එක:** හැම button එකකම `data-key="7"` වගේ තියෙනවා. Click කළාම `visit.mobileDigits` එකට එකතු කරනවා. ඉලක්කම් 10ක් වුණාම `findPatientByMobile()`.

**`lookupCounter` ඇයි?** රෝගියා ඉක්මනට අංක වෙනස් කළොත්, පරණ lookup එකේ උත්තරය පස්සේ ආවොත් වැරදි නමක් පේන්න පුළුවන්. ඒ නිසා හැම lookup එකකටම අංකයක් දීලා, **අලුත්ම එකේ** උත්තරය විතරක් පාවිච්චි කරනවා.

**Step 4 – DOB check:**

```js
const ok = await CareFlowAPI.verifyPatientDob(visit.patient.id, dobInput.value);
if (!ok) { setFieldError(dobInput, "k.s4.dobWrong"); return; }
```

**Step 5 – Confirm:** `confirmBtn.disabled = true` – දෙපාරක් tap කරලා tickets දෙකක් හැදෙන එක නවත්වනවා. `try / catch / finally` – error එකක් ආවත් button එක ආයෙත් enable වෙනවා.

**Timers දෙක:**
- Ticket countdown: `setInterval` – තත්පරයෙන් තත්පරයට අඩු කරලා 0 වුණාම `resetKiosk()`
- Idle timer: `pointerdown`, `keydown`, `input` events වලින් `idleSeconds = 0`. Step 2–5 දී 60s → warning, 75s → reset

### 3.9 `carebot.js`

1. `TOPICS` list එකේ හැම topic එකකටම key words (English + සිංහල)
2. `findTopic()` – ප්‍රශ්නයේ තියෙන **පළමු** ගැළපෙන topic එක. **Emergency topics මුලින්ම check කරනවා**
3. `makeAnswer()` – `switch` එකකින් උත්තරය. `queue` සහ `doctor` topics `await CareFlowAPI…` එකෙන් **live data** ගන්නවා
4. `addBubble()` – `textContent` පාවිච්චි කරන නිසා රෝගියා HTML/script type කළත් run වෙන්නේ නැහැ (**XSS ආරක්ෂාව**)

---

## 4. Accessibility (සියලු දෙනාටම පාවිච්චි කළ හැකි වීම)

| දේ | කොහෙද |
|---|---|
| `aria-live="polite"` | Live queue numbers වෙනස් වුණාම screen reader එක කියවනවා |
| `aria-current="page"` | Menu එකේ දැන් ඉන්න page එක |
| `aria-invalid="true"` | වැරදි input (රතු border + screen reader) |
| `role="progressbar"` + `aria-valuenow` | Find your queue progress bar එක |
| `:focus-visible` outline | Keyboard එකෙන් යද්දී නිල් කොටුව |
| Status = පාට + **වචනය** | පාට අඳුනගන්න බැරි අයටත් තේරෙනවා |
| `<label for="…">` | Input එකේ නම screen reader එකට |
| `prefers-reduced-motion` | Animation අකමැති අයට animations නවත්වනවා |

---

## 5. වෙනස්කම් කරන්නේ කොහොමද? (ඉක්මන් මඟපෙන්වීම)

| ඕන දේ | කොහෙද වෙනස් කරන්නේ |
|---|---|
| පාටක් වෙනස් කරන්න | `assets/css/tokens.css` |
| Consultation fee එක | `mock-api.js` → `SETTINGS.consultationFee` (+ HTML එකේ text) |
| Lab test මිල | `portal/services.html` සහ `carebot.js` → `LAB_PRICES` |
| රෝගියෙකුට විනාඩි ගණන | `mock-api.js` → `SETTINGS.minutesPerPatient` |
| "2 ahead" reminder එක 3 කරන්න | `mock-api.js` → `SETTINGS.remindWhenAhead` |
| SMS text එක | `mock-api.js` → `TEMPLATES` |
| සිංහල වචනයක් | `assets/js/i18n.js` → `si` කොටස |
| Kiosk timeout | `kiosk.js` → `IDLE_WARNING_SECONDS`, `IDLE_RESET_SECONDS` |

---

## 6. Viva එකට ඇහෙන්න පුළුවන් ප්‍රශ්න

**ප්‍ර: React පාවිච්චි නොකළේ ඇයි? Proposal එකේ React කියලා තියෙනවා.**
උ: මේ කොටස HTML/CSS/JavaScript වලින් හැදුවා. Design එක, CSS tokens, i18n words, සහ API functions ඔක්කොම React එකට ගෙනියන්න පුළුවන් විදිහට වෙන් කරලා තියෙන්නේ. (Team එකත් එක්ක මේ ගැන කතා කරලා තීරණය කරන්න.)

**ප්‍ර: Data save වෙන්නේ කොහෙද?**
උ: දැනට browser එකේ `localStorage` එකේ (`careflow.member2.db.v1`). Real system එකේ `queue_db` සහ `notification_db` PostgreSQL databases වල.

**ප්‍ර: Kiosk එකෙන් අංකයක් ගත්තාම portal එක update වෙන්නේ කොහොමද?**
උ: Kiosk එක localStorage එකට save කරනවා → browser එක අනිත් tabs වලට `storage` event එකක් යවනවා → portal එකේ `CF.onDataChange` එක `refresh()` run කරනවා.

**ප්‍ර: SMS ඇත්තටම යනවද?**
උ: නැහැ. `finishSms` එකෙන් gateway එකක් වගේ හැසිරෙනවා. Real system එකේ Notification service එක විතරක් Notify.lk API එකට කතා කරනවා.

**ප්‍ර: කෙනෙක්ට වෙන කෙනෙක්ගේ queue එක බලන්න පුළුවන්ද?**
උ: බැහැ – mobile number **සහ** queue number දෙකම ඕන, පෙන්නන්නේ මුල් නම විතරයි.
