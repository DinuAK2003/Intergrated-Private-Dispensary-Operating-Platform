# Understanding the Code – Simple English (Member 2)

**CareFlow · Group 19 · COSC 32133 · Patient-facing module**

This note explains **how the code is written, what each file does, and how the important parts work**, step by step. The code also has simple English comments inside it. Read this note together with the code.

---

## 1. Folder structure

```
careflow-member2/
├── index.html                 ← Start page (links to portal, kiosk, tools)
├── portal/                    ← Public web portal (Figma 02 + 03)
│   ├── index.html             ← Home (+ "Doctor unavailable" view)
│   ├── find-queue.html        ← Find your queue
│   ├── services.html          ← Services & prices
│   └── 404.html               ← Page not found
├── kiosk/
│   └── index.html             ← Registration kiosk, all 6 steps (Figma 04)
├── tools/
│   └── demo-tools.html        ← For testing only (not in Figma)
├── assets/
│   ├── css/
│   │   ├── fonts.css          ← Loads the font files
│   │   ├── tokens.css         ← Colours, fonts, spacing (Design System)
│   │   ├── base.css           ← Buttons, inputs, status badges, cards
│   │   ├── portal.css         ← Layout of the portal pages
│   │   ├── carebot.css        ← The CareBot panel
│   │   ├── kiosk.css          ← Layout of the kiosk
│   │   └── tools.css          ← Demo tools page
│   ├── js/
│   │   ├── theme-init.js      ← Sets theme/language before the page is drawn
│   │   ├── i18n.js            ← All words in English + Sinhala
│   │   ├── mock-api.js        ← Queue + Notification service (fake back-end)
│   │   ├── common.js          ← Helpers used by every page
│   │   ├── portal-home.js     ← Live data on the Home page
│   │   ├── find-queue.js      ← Find your queue page
│   │   ├── services.js        ← Doctor status on the Services page
│   │   ├── carebot.js         ← CareBot chat
│   │   ├── kiosk.js           ← Kiosk wizard (6 steps)
│   │   └── demo-tools.js      ← Demo tools page
│   └── fonts/                 ← Inter, Plus Jakarta Sans, Noto Sans Sinhala
└── docs/                      ← These notes
```

**Main idea:** HTML = the **structure** of the page. CSS = how it **looks**. JavaScript = how it **behaves**. They are in separate files, so changes are easy.

---

## 2. CSS files – the load order matters

Every HTML page loads CSS in this order inside `<head>`:

```html
<link rel="stylesheet" href="../assets/css/fonts.css">   <!-- 1. fonts -->
<link rel="stylesheet" href="../assets/css/tokens.css">  <!-- 2. colours/sizes -->
<link rel="stylesheet" href="../assets/css/base.css">    <!-- 3. shared parts -->
<link rel="stylesheet" href="../assets/css/portal.css">  <!-- 4. page-specific -->
```

A rule in a later file wins over a rule in an earlier file (when they are equally specific). So: **shared things first, special things last.**

### 2.1 `tokens.css` – design tokens (CSS variables)

The colours from the Figma Design System are saved as **CSS variables**:

```css
:root {
  --care-blue: #1769C4;
  --patient: #FF6B57;
  --bg: #F6F8FB;
  --ink: #142D48;
}
```

- `:root` means the `<html>` element. A variable here can be used anywhere on the page.
- We use it like this: `var(--care-blue)`.
- **Benefit:** to change a colour, change it in **one place** and the whole site changes.

**How does dark theme work?**

```css
[data-theme="dark"] {
  --bg: #0F1420;
  --ink: #F2F5F9;
}
```

When `<html data-theme="dark">` is set, these values replace the light ones. **No other CSS needs to change** – it all uses `var(--bg)` etc., so it picks up the dark colours automatically.

### 2.2 `base.css` – parts we use again and again

| Class | What it does |
|---|---|
| `.btn`, `.btn-primary`, `.btn-secondary` | Buttons (Figma "Primary button feedback": normal, hover, pressed, disabled) |
| `.input`, `.field`, `.field-error` | Input boxes (normal, focus = blue border, error = red border) |
| `.status`, `.status--waiting` … | A coloured dot + a word (Waiting, Called, Completed, Cancelled, Available…) |
| `.card`, `.card--blue` … | White or tinted boxes |
| `.notice--ok`, `.notice--error` | Green / red message boxes |
| `.visually-hidden` | Not visible on screen, but screen readers can still read it |

**How is the status dot made?**

```css
.status::before {
  content: "";
  width: 9px; height: 9px;
  border-radius: 50%;
  background: currentColor;  /* same colour as the text */
}
.status--waiting { color: var(--warn); }
```

`::before` makes a small "fake" element at the start. `currentColor` means "use the text colour". So when we change the class, the dot and the word change colour together.

**Error border:** when JavaScript sets `aria-invalid="true"` on an input, this CSS rule works:

```css
.input[aria-invalid="true"] { border-color: var(--danger); }
```

`aria-invalid` also tells screen readers "this is wrong" – one attribute, two jobs.

### 2.3 `portal.css` – responsive design (media queries)

```css
@media (max-width: 900px) {
  .grid-2-1 { grid-template-columns: 1fr; }   /* 2 columns → 1 */
  .menu-toggle { display: inline-flex; }      /* show the Menu button */
  .site-nav { display: none; }                /* hide the menu */
  .site-header.is-open .site-nav { display: flex; }
}
```

- Screens **narrower than 900px** (tablet portrait 834) put columns under each other.
- **Below 600px** (phones): stats stack, buttons become full width.
- When the Menu button is clicked, JavaScript adds the `is-open` class to the header, so the menu shows.

**Grid layout:** `display: grid; grid-template-columns: 2fr 1fr;` = two columns, the first is twice as wide as the second. (`fr` = "fraction" of the free space.)

### 2.4 `kiosk.css` – important parts

- **64px buttons:** `.k-btn { min-height: 64px; }` – Figma rule for kiosk main buttons.
- **Buttons at the bottom:** each step is `display: flex; flex-direction: column;` and the button row has `margin-top: auto;`. The free space goes above the buttons, so they sit at the bottom.
- **Selected card turns coral:**
  ```css
  .k-choice:has(input:checked) { background: var(--soft-coral); border-color: var(--patient); }
  ```
  `:has()` = "the label that **has** a checked radio inside". No JavaScript is needed.
- **Only the ticket is printed:**
  ```css
  @media print {
    body * { visibility: hidden; }
    .ticket, .ticket * { visibility: visible; }
  }
  ```

---

## 3. JavaScript files

### 3.1 Script load order

At the end of a page (before `</body>`):

```html
<script src="../assets/js/i18n.js"></script>        <!-- 1. words (CF_WORDS) -->
<script src="../assets/js/mock-api.js"></script>    <!-- 2. CareFlowAPI -->
<script src="../assets/js/common.js"></script>      <!-- 3. CF helpers -->
<script src="../assets/js/portal-home.js"></script> <!-- 4. this page's script -->
```

The order matters: `common.js` uses `CF_WORDS`; page scripts use `CF` and `CareFlowAPI`. So those must load first.

Only `theme-init.js` loads in `<head>`, so the theme is set **before** the page is drawn. Otherwise a dark-mode user would see a white "flash" first.

### 3.2 What is `(function () { ... })();`? (IIFE)

Every script starts like this:

```js
(function () {
  const form = document.getElementById("find-form");
  ...
})();
```

This is an **IIFE** (Immediately Invoked Function Expression): we make a function and **run it at once**. Benefit: variables inside (like `form`) do not clash with variables in other scripts.

### 3.3 `i18n.js` – two languages

```js
const CF_WORDS = {
  en: { "home.title1": "Good care.", ... },
  si: { "home.title1": "හොඳ සත්කාරයක්.", ... }
};
```

In the HTML:

```html
<span data-i18n="home.title1">Good care.</span>
```

`applyWords()` in `common.js` finds every element with `data-i18n` and puts in the text for the chosen language. **To add a new word:** add the same key to both `en` and `si`, then put `data-i18n="key"` in the HTML.

Gaps like `{n}` are filled by JavaScript:

```js
CF.t("find.ahead", { n: 6 })   // → "6 patients ahead of you"
                               // → "ඔබට පෙර රෝගීන් 6 දෙනෙක්"
```

### 3.4 `common.js` – the `CF` object

| Function | What it does |
|---|---|
| `CF.t(key, vars)` | Get a word in the current language |
| `CF.applyWords()` | Translate every `data-i18n` on the page |
| `CF.lang()` | Current language: `"en"` or `"si"` |
| `CF.money(1250)` | `"LKR 1,250.00"` |
| `CF.dateText(date, true)` | `"22 NOV 2026"` |
| `CF.statusClass("Waiting")` | `"status--waiting"` |
| `CF.onDataChange(fn, 15)` | Run `fn` when the data changes (live updates) |

**When the language button is pressed:** `<html lang="si">` is set → saved in localStorage → `applyWords()` → a **custom event** called `cf:language` is sent. Page scripts "listen" for it and redraw text that JavaScript made (e.g. "6 patients ahead"):

```js
document.addEventListener("cf:language", draw);
```

**How do live updates work?**

```js
window.addEventListener("storage", function (event) { ... callback(); });
setInterval(callback, 15 * 1000);
```

- `storage` event: when **another tab** (e.g. the kiosk) changes localStorage, this tab is told at once → instant update.
- `setInterval`: fetch the data again every 15 seconds (like polling a real server).

### 3.5 `mock-api.js` – Member 2's back-end (the fake one)

This holds the logic of Member 2's **Queue Management service** and **Notification service**. The real back-end (Node.js + Express + PostgreSQL) is not ready yet, so the data is saved in the browser's **localStorage**.

**Tables (from the proposal):**

| Proposal table | In `mock-api.js` |
|---|---|
| `queue_entries` | `db.queueEntries` (array) |
| `queue_settings` | `SETTINGS` object |
| `notification_templates` | `TEMPLATES` object |
| `notifications` | `db.notifications` |
| `notification_logs` | `db.notificationLogs` |

**Every function returns a Promise:**

```js
function respond(value) {
  return new Promise(function (resolve) {
    setTimeout(function () { resolve(value); }, 250);
  });
}
```

So pages use `await`:

```js
const summary = await CareFlowAPI.getQueueSummary();
```

`fetch()` also returns a Promise. So when the real API is ready, **the page code does not change** – only the inside of `mock-api.js`:

```js
// Now (mock):
getQueueSummary: function () { const db = load(); ... return respond({...}); }

// Later (real API):
getQueueSummary: async function () {
  const res = await fetch("/api/queue/summary");
  return res.json();
}
```

**Important functions:**

| Function | Real endpoint | What it does |
|---|---|---|
| `getDoctorAvailability()` | `GET /api/doctor-availability` | Only status + updatedAt (public) |
| `getQueueSummary()` | `GET /api/queue/summary` | Now seeing, waiting count, estimate (no names) |
| `findMyQueue(mobile, number)` | `GET /api/queue/lookup` | A result only if BOTH numbers match |
| `findPatientByMobile(mobile)` | Member 1's Patient service | First name, sex, area (no date of birth) |
| `verifyPatientDob(id, dob)` | Member 1's Patient service | Only `true` / `false` |
| `createQueueEntry(form)` | `POST /api/queue/entries` | New number + SMS |
| `callNext(type)` | `PATCH /api/queue/entries/:id/call` | Calls the next patient + SMS |
| `cancelEntry(id)` | `PATCH /api/queue/entries/:id` | Marks as Cancelled |
| `sendNotification(...)` | `POST /api/notifications` | Called by the Lab service (Member 4) |
| `listNotifications()` | `GET /api/notifications` | SMS history |

**How do we count people ahead? (`countAhead`)**

```
ahead = Waiting people with a smaller number + (1 if someone is with the doctor)
estimated time = ahead × 4 minutes, rounded UP to the next 5
example: 6 × 4 = 24 → 25 minutes
```

**Next number (`nextQueueNumber`):** the biggest number used today for that visit type + 1, padded to 3 digits (`"A-" + "027"`). When the day changes (`db.date !== todayText()`), numbers start from 001 again.

**How is an SMS sent? (`queueSms` → `finishSms`)**

1. Pick the template and fill gaps like `{number}` (`fillTemplate`)
2. Add it to `notifications` with `status: "Pending"` + a log line
3. After 1.5 seconds, `finishSms` → `"Sent"` if the number is valid, otherwise `"Failed"` + a log line

The SMS has **no patient name and no medical details** – only the number and where to go.

**"Turn soon" reminder (`sendTurnSoonReminders`):** every time the queue moves, the person with **exactly 2 people ahead** gets an SMS. `reminderSent = true` makes sure it is sent only once.

### 3.6 `portal-home.js`

```js
const [doctor, queue] = await Promise.all([
  CareFlowAPI.getDoctorAvailability(),
  CareFlowAPI.getQueueSummary()
]);
```

`Promise.all` sends both requests **at the same time** (not one after the other) → faster.

```js
const away = doctor.status === "Unavailable";
viewOpen.hidden = away;
viewAway.hidden = !away;
```

If the doctor is away, hide the normal view and show "Your care can still move forward". Because of `try { } catch { }`, the page does not break if data fails to load – it shows a red error message.

### 3.7 `find-queue.js`

1. `form.addEventListener("submit", ...)` – runs when the form is sent
2. `event.preventDefault()` – stops the page from reloading
3. `normaliseMobile()` – turns `"0771234567"`, `"+94 77 123 4567"` etc. into `"+94771234567"`; returns `null` if wrong
4. `normaliseQueueNumber()` – `"a24"` → `"A-024"`
5. If wrong → `setError()` – red border + message
6. Button shows "Searching…" and is disabled (stops double clicks)
7. `drawResult()` – different text for each status (Waiting / Called / Completed / Cancelled)
8. The search is saved in `sessionStorage` – it survives a page refresh, but **is deleted when the tab closes** (privacy)

### 3.8 `kiosk.js` – the wizard

**The state object:** everything the patient enters is in **one object**:

```js
let visit = {
  step: 1, visitType: null, mobileDigits: "", patient: null,
  fullName: "", dob: "", sex: "", area: "", smsOptIn: true, ticket: null
};
```

**Changing steps (`goTo`):**

```js
steps.forEach(function (section) {
  section.hidden = Number(section.dataset.step) !== stepNumber;
});
```

The HTML has all 6 steps as `<section class="k-step" data-step="3">`. `goTo(3)` shows only step 3. `dataset.step` = the value of the `data-step` attribute.

**Number pad:** each button has `data-key="7"` etc. A click adds the digit to `visit.mobileDigits`. At 10 digits we call `findPatientByMobile()`.

**Why `lookupCounter`?** If the patient changes the number quickly, an old answer could arrive late and show the wrong name. So each lookup gets a number, and we only use the answer of the **newest** one.

**Step 4 – date of birth check:**

```js
const ok = await CareFlowAPI.verifyPatientDob(visit.patient.id, dobInput.value);
if (!ok) { setFieldError(dobInput, "k.s4.dobWrong"); return; }
```

**Step 5 – confirm:** `confirmBtn.disabled = true` stops a double tap making two tickets. `try / catch / finally` – the button is turned back on even if there is an error.

**Two timers:**
- Ticket countdown: `setInterval` counts down each second; at 0 → `resetKiosk()`
- Idle timer: `pointerdown`, `keydown`, `input` events set `idleSeconds = 0`. On steps 2–5: 60 s → warning, 75 s → reset

### 3.9 `carebot.js`

1. `TOPICS` – key words (English + Sinhala) for each topic
2. `findTopic()` – the **first** topic that matches. **Emergency topics are checked first**
3. `makeAnswer()` – a `switch` gives the answer. The `queue` and `doctor` topics get **live data** with `await CareFlowAPI…`
4. `addBubble()` uses `textContent`, so if a patient types HTML or a script, it does not run (**protects against XSS**)

---

## 4. Accessibility (usable by everyone)

| What | Where |
|---|---|
| `aria-live="polite"` | Screen readers read the live queue numbers when they change |
| `aria-current="page"` | The current page in the menu |
| `aria-invalid="true"` | A wrong input (red border + screen reader) |
| `role="progressbar"` + `aria-valuenow` | The progress bar on Find your queue |
| `:focus-visible` outline | Blue box when using the keyboard |
| Status = colour + **word** | Works for colour-blind people |
| `<label for="…">` | The input's name for screen readers |
| `prefers-reduced-motion` | Turns off animation for people who don't want it |

---

## 5. How to make changes (quick guide)

| You want to change | Where |
|---|---|
| A colour | `assets/css/tokens.css` |
| Consultation fee | `mock-api.js` → `SETTINGS.consultationFee` (+ the text in the HTML) |
| Lab test prices | `portal/services.html` and `carebot.js` → `LAB_PRICES` |
| Minutes per patient | `mock-api.js` → `SETTINGS.minutesPerPatient` |
| "2 ahead" reminder → 3 | `mock-api.js` → `SETTINGS.remindWhenAhead` |
| SMS text | `mock-api.js` → `TEMPLATES` |
| A Sinhala word | `assets/js/i18n.js` → the `si` part |
| Kiosk timeout | `kiosk.js` → `IDLE_WARNING_SECONDS`, `IDLE_RESET_SECONDS` |

---

## 6. Possible viva questions

**Q: Why not React? The proposal says React.**
A: This part was built with HTML, CSS and JavaScript. The design tokens, i18n words and API functions are kept separate, so they can be moved into React later. (Agree this with the team.)

**Q: Where is the data saved?**
A: For now, in the browser's `localStorage` (`careflow.member2.db.v1`). In the real system it will be in the `queue_db` and `notification_db` PostgreSQL databases.

**Q: How does the portal update when the kiosk gives a number?**
A: The kiosk saves to localStorage → the browser sends a `storage` event to other tabs → the portal's `CF.onDataChange` runs `refresh()`.

**Q: Is a real SMS sent?**
A: No. `finishSms` acts like a gateway. In the real system only the Notification service talks to the Notify.lk API.

**Q: Can someone look up another person's queue?**
A: No – you need the mobile number **and** the queue number, and only the first name is shown.
