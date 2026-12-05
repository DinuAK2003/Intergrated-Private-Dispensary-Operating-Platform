# CareFlow – Member 2 (Patient-facing module)

**Group 19 · COSC 32133 Full-Stack Software Development · University of Kelaniya**
**Member 2 – K. Dinujaya Akalanka (PS/2022/130)**

Built from the Figma file *CareFlow / Group 19* (sections **02 Public Portal**, **03 CareBot AI**, **04 Kiosk**) and the *CareFlow Project Proposal v1.1*.

| Part | Folder | Figma |
|---|---|---|
| Public web portal (Home, Find your queue, Services & prices, 404) | `portal/` | 02 Public Portal, 11 States |
| CareBot panel (inside the portal) | `assets/js/carebot.js` | 03 CareBot AI |
| Registration kiosk (6 steps) | `kiosk/` | 04 Kiosk |
| Queue Management + Notification services (mock, in the browser) | `assets/js/mock-api.js` | – |
| Demo tools (testing only, not a Figma screen) | `tools/` | – |

## How to run / Run කරන්නේ කොහොමද

1. Extract the zip. / Zip එක extract කරන්න.
2. Open the folder in **VS Code** → right-click `index.html` → **Open with Live Server**.
   (Or double-click `index.html` to open it in Chrome.)
3. Open the **Portal**, **Kiosk** and **Demo tools** from the start page, in the same browser.

No internet and no install is needed. Fonts are inside `assets/fonts/`.
Internet හෝ install කිරීම් ඕන නැහැ.

**Sample patient for testing:** mobile `077 123 4567`, date of birth `14 Feb 1992`, queue number `A-024`.

## Notes / සටහන් (`docs/`)

| File | Language | About |
|---|---|---|
| `01-Figma-Changes-Sinhala.md` | සිංහල | What was changed from Figma, and why |
| `02-Code-Explanation-Sinhala.md` | සිංහල | How the code works |
| `03-Code-Explanation-English.md` | Simple English | How the code works |
| `04-System-Explanation-Sinhala.md` | සිංහල | How the system works + viva demo steps |
| `05-System-Explanation-English.md` | Simple English | How the system works + viva demo steps |

The same notes are in `docs/html/` as web pages (open `docs/index.html`).

## Fonts

Inter, Plus Jakarta Sans and Noto Sans Sinhala – SIL Open Font License 1.1 (see `assets/fonts/LICENSE-*.txt`).
