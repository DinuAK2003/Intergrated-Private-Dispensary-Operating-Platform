# Figma Design එකේ කළ වෙනස්කම් – Member 2

**CareFlow · Group 19 · COSC 32133**
**Member 2 – K. Dinujaya Akalanka (PS/2022/130) – Patient-facing module**

මේ note එකේ තියෙන්නේ Figma design එක code කරද්දී **මොනවද වෙනස් කළේ, ඇයි වෙනස් කළේ** කියන එක. Figma එකේ තියෙන හැම screen එකක්ම (Public Portal, CareBot AI, Kiosk) හැකි තරම් ඒ විදිහටම හැදුවා. වෙනස් කළේ පහත හේතු නිසා විතරයි:

- **Proposal එකට නොගැළපෙන තැන්** (උදා: proposal එකේ නැති දෙයක් Figma එකේ තිබීම)
- **රෝගියාගේ පෞද්ගලිකත්වය (privacy)** – Proposal එකේ Sri Lanka Personal Data Protection Act, No. 9 of 2022 ගැන කියනවා
- **කියවීමට අමාරු තැන් (accessibility / contrast)**
- **Figma එකේ නැති, නමුත් system එක වැඩ කරන්න අනිවාර්යයෙන් ඕන තත්ත්වයන් (states)**

හැම වෙනස්කමකටම code එකේ `CHANGE FROM FIGMA` කියලා comment එකක් තියෙනවා (ප්‍රධාන ඒවට).

---

## A. Public Web Portal (02 Public Portal)

### 1. Home page එකේ hero එකේ අකුරු සුදු පාටට හැරෙව්වා
- **Figma:** Light theme එකේ "Good care. Less waiting." අකුරු තද නිල් (navy) පාටයි. Background එකත් තද නිල් gradient එකක් නිසා අකුරු පේන්නේම නැති තරම්.
- **දැන්:** Light සහ Dark දෙකේම hero අකුරු **සුදු**. (Dark frame එකේ Figma එකෙත් සුදු.)
- **ඇයි:** Design System board එකේම "AA text colors" කියලා තියෙනවා. තද නිල් මත තද නිල් අකුරු AA contrast rule එක pass වෙන්නේ නැහැ.
- Services page එකේ "General consultation" gradient band එකටත් මේ වෙනසම කළා.

### 2. "Find your queue" – ජංගම අංකයට අමතරව **පෝලිම් අංකයත්** ඉල්ලනවා
- **Figma:** Mobile number එක විතරක් දාලා "Find my queue" එබුවම "Welcome back, Kasun Silva" කියලා සම්පූර්ණ නම පෙන්නනවා.
- **දැන්:** Mobile number **සහ** queue number (උදා: A-024) දෙකම ඕන. පෙන්නන්නේ **මුල් නම විතරයි** ("Welcome back, Kasun").
- **ඇයි:** මේක **public** page එකක්. කාගෙ හරි phone number එක දන්න ඕනම කෙනෙක්ට එයාගේ සම්පූර්ණ නම සහ බෙහෙත් ශාලාවට ආපු බව බලාගන්න පුළුවන් වෙනවා. Queue number එක තියෙන්නේ ticket එකේ සහ SMS එකේ විතරයි, ඒ නිසා එය අයිතිකාරයාට විතරයි දැනගන්න පුළුවන්.

### 3. Find your queue progress bar එක ඇත්ත progress එක පෙන්නනවා
- **Figma:** Progress bar එක සම්පූර්ණයෙන්ම පිරිලා (6 දෙනෙක් ඉස්සරහින් ඉන්නකොටත්).
- **දැන්:** ඔබට ඉස්සරහින් හිටපු අයගෙන් කී දෙනෙක් ඉවරද කියන ප්‍රමාණයට bar එක පිරෙනවා.

### 4. Find your queue page එකට අලුත් states 3ක්
Figma එකේ තිබුණේ "හොයාගත්තා" කියන state එක විතරයි. Code එකට මේවත් ඕන වුණා:
- **Empty state** – තාම search කරලා නැති විට "Your number will appear here"
- **Not found** – අංක දෙක ගැළපෙන්නේ නැත්නම් රතු පාට පණිවිඩයක්
- **Called / Completed / Cancelled** – වාරය ආවම "It's your turn – please go to the doctor's room" වගේ
- පිටුවේ පහළට "Haven't checked in yet? Use the kiosk…" කියන උදව් පණිවිඩයක් එකතු කළා.

### 5. "Plan your visit" button එක "Find your queue" page එකට යනවා
- **Figma:** Button එක කොහාටද යන්නේ කියලා නැහැ.
- **ඇයි:** Proposal එකේ **"Online appointment booking" out of scope**. ඒ නිසා booking page එකක් හදන්න බැහැ. ඒ වෙනුවට live queue එක සහ "kiosk එකෙන් check-in වෙන්න" කියන උපදෙස තියෙන Find your queue page එකට යවනවා.

### 6. Services page – "04 Results sent securely by SMS" වෙනස් කළා
- **දැන්:** "04 We'll SMS you when your report is ready"
- **ඇයි:** Proposal එකට අනුව SMS එකෙන් යවන්නේ **"report ready"** කියන දැනුම්දීම විතරයි (FR5.6). Test results SMS එකෙන් යවන්නේ නැහැ. Figma එකේම Doctor screens වල "No patient details appear in SMS" කියලත් තියෙනවා.

### 7. Services page – ECG සහ Eye screening වෙනම table එකකට දැම්මා
- **Figma:** ECG සහ Eye screening "Lab tests & diagnostics" table එක ඇතුළේ.
- **දැන්:** "Checks with the doctor" කියලා වෙනම table එකක්.
- **ඇයි:** Proposal එකට අනුව (FR2.4) ECG සහ eye checks කරන්නේ **doctor in-house**. External lab එකෙන් නොවේ. රෝගියා වැරදි තැනකට යන එක නවත්වන්න.
- Lab table එකට "Samples are collected here and tested at our partner lab. Lab hours: 8:00 AM–5:00 PM." කියන කෙටි note එකක් එකතු කළා.

### 8. "Doctor unavailable" page එක Home page එක ඇතුළටම දැම්මා
- **Figma:** වෙනම frame එකක්, ඒකේ navigation එක වෙනස් ("Your visit · Lab services · Contact" සහ අසම්පූර්ණ "EN | · Light").
- **දැන්:** Home page එකම doctor status එක "Unavailable" වුණාම automatically "Your care can still move forward" view එක පෙන්නනවා. Navigation එක අනිත් pages වගේමයි (එකම menu එක).
- "Continue to lab walk-in" button එක Services page එකේ Lab section එකට යනවා (Figma එකේ lab walk-in screen එකක් නැහැ; ලියාපදිංචිය kiosk එකේ හෝ lab counter එකේ වෙන්නේ – Journey B).

### 9. Light / Dark theme button එක හැම page එකකම
- Figma එකේ light සහ dark frames දෙකම තියෙනවා, සමහර frames වල "Dark"/"Light" text එකක් තිබුණා. දැන් හැම portal page එකකම header එකේ එකම theme button එකක් තියෙනවා. තෝරාගත්ත theme එක browser එකේ save වෙනවා.

### 10. Phone size එකක් (600px ට අඩු) එකතු කළා
- **Figma:** Desktop 1440, Tablet landscape 1194, Tablet portrait 834 විතරයි.
- **ඇයි:** Public portal එක රෝගීන් වැඩිපුරම open කරන්නේ **phone** එකෙන්. ඒ නිසා phone එකටත් ගැළපෙන විදිහට (stats එක යට එක, buttons full width, Menu button) හැදුවා.

### 11. Live numbers – Figma එකේ තිබුණ ස්ථිර අගයන් නොවේ
- "A-018", "8", "~35 min", "about 10 minutes" වගේ අගයන් දැන් Queue service එකෙන් ගණනය වෙනවා. (උදා: රෝගියෙකුට විනාඩි 4 × පෝලිමේ අය, ඊළඟ 5 ට round up කරලා.)

---

## B. CareBot AI (03 CareBot AI)

### 12. CareBot ඇත්ත AI එකක් නොවේ – keyword-based helper එකක්
- **ඇයි:** Proposal එකේ AI service එකක් නැහැ (microservices 7 ඇතුළේ නැහැ). AI එකකට රෝගීන්ගේ ප්‍රශ්න යැවීම privacy අවදානමක්. ඒ නිසා දැනට **key words** බලලා ලෑස්ති කරපු උත්තර දෙන helper එකක් හැදුවා (ගාස්තු, පෝලිම – live, doctor ඉන්නවද – live, පැය, report, fasting).
- රෝග ලක්ෂණ ගැන ඇහුවොත් **කිසිම diagnosis එකක් දෙන්නේ නැහැ**, doctor හමුවෙන්න කියනවා.
- "chest pain", "හුස්ම" වගේ වචන ආවොත් රතු පාටින් **1990 අමතන්න** කියනවා.
- සියදිවි නසාගැනීම ගැන වචන ආවොත් **1926 (National Mental Health Helpline)** අංකය දෙනවා.
- පසුව AI එකක් දාන්න ඕන නම් අලුත් service එකක් සහ lecturer ගේ අනුමැතිය ඕන – මේක team එකත් එක්ක කතා කරන්න.

### 13. Sinhala "Send" button එක හිස්ව තිබුණා
- **Figma:** Sinhala frames වල Send button එකේ අකුරක් නැහැ.
- **දැන්:** "යවන්න".

### 14. Close (×) button එකක් සහ sticky emergency banner එක
- Figma panel එකේ close කරන්න විදිහක් නැහැ. Header එකට × button එකක් දැම්මා (Esc key එකත් වැඩ).
- Chat එක දිග වුණාම emergency banner එක scroll වෙලා යන්නේ නැහැ – හැමවෙලේම උඩින්ම පේනවා.

---

## C. Registration Kiosk (04 Kiosk)

### 15. Step 3 – සම්පූර්ණ නම වෙනුවට මුල් නම විතරයි
- **Figma:** "✓ Welcome back, Kasun Silva"
- **දැන්:** "✓ Welcome back, Kasun"
- **ඇයි:** Kiosk එක waiting room එකේ තියෙන්නේ. පිටිපස්සේ ඉන්න අයටත් screen එක පේනවා.

### 16. Step 4 – උපන් දිනය auto-fill කරන්නේ නැහැ; රෝගියා type කරන්න ඕන
- **Figma:** Phone number එක දැම්ම ගමන් "14 Feb 1992", "Male", "Nugegoda" ඔක්කොම auto-fill වෙනවා.
- **දැන්:** නම, sex, area auto-fill වෙනවා, නමුත් **Date of birth හිස්**. රෝගියා තමන්ගේ උපන් දිනය type කරලා ඒක record එකට ගැළපුණොත් විතරයි ඉස්සරහට යන්න පුළුවන්.
- **ඇයි:** කාගෙ හරි phone number එක දන්න ඕනම කෙනෙක්ට එයාගේ උපන් දිනය බලාගන්න පුළුවන් වීම personal data leak එකක්. මේක **identity check** එකක් විදිහටත් වැඩ කරනවා.

### 17. "Collect medicine" සහ "Lab test" තේරුවොත් මොකද වෙන්නේ කියලා හැදුවා
- **Figma:** Step 2 එකේ option 3ක් තිබුණත්, step 5–6 පෙන්නලා තියෙන්නේ "See a doctor" flow එක විතරයි.
- **දැන්:**
  - See a doctor → **A-024** වගේ අංකයක්, doctor row + Consultation fee පෙන්නනවා
  - Collect medicine → **M-003** වගේ අංකයක්, "Medicine is paid for at the dispensing counter"
  - Lab test → **L-002** වගේ අංකයක්, "Test fees are paid at the lab counter…" (Proposal Journey B – doctor නැතුවත් lab test කරන්න පුළුවන්)
  - මේ දෙකේදී Doctor row සහ consultation fee row එක **පෙන්නන්නේ නැහැ**.

### 18. Doctor unavailable නම් "See a doctor" තෝරන්න බැහැ
- Option එක අළු පාට වෙලා "The doctor is unavailable today" කියලා පෙන්නනවා. Lab test සහ medicine තවමත් තෝරන්න පුළුවන්.

### 19. Privacy timer – කවුරුත් ස්පර්ශ නොකළොත් screen එක reset වෙනවා
- Step 2–5 අතර **තත්පර 60ක්** කිසිම touch එකක් නැත්නම් "Are you still there?" පණිවිඩය එනවා; **තත්පර 75** දී Welcome screen එකට යනවා (දාපු තොරතුරු මැකෙනවා).
- Ticket screen එකේ Figma එකේ තියෙන "Returns to welcome in 10 seconds" එලෙසම තියෙනවා. "Print my ticket" එබුවම තත්පර 10 නැවත පටන් ගන්නවා.

### 20. එකම දවසේ දෙපාරක් check-in වුණොත් එකම ticket එක
- එකම phone number එකෙන්, එකම visit type එකට දැනටමත් Waiting/Called අංකයක් තියෙනවා නම් **අලුත් අංකයක් දෙන්නේ නැහැ**; පරණ ticket එකම ආයෙත් පෙන්නනවා (දෙවෙනි SMS එකකුත් යන්නේ නැහැ).

### 21. Kiosk එකේ Step 2–6 සඳහා සිංහල text
- **Figma:** සිංහලෙන් තිබුණේ Step 1 විතරයි.
- **දැන්:** හැම step එකකටම සිංහල text දැම්මා (`assets/js/i18n.js`). **මේවා මම පරිවර්තනය කළ ඒවා – final demo එකට කලින් team එකේ කෙනෙක් හෝ සිංහල දන්න කෙනෙක් check කරන්න.** (Figma Design System එකේත් "Sinhala translations require local review" කියලා තියෙනවා.)

---

## D. පොදු වෙනස්කම් (Design System)

### 22. Sinhala font එක – Abhaya Libre වෙනුවට Noto Sans Sinhala
- Figma "Handoff" board එකේ කියනවා: "Noto Sans Sinhala is unavailable in this environment. Add Noto Sans Sinhala before final language QA." ඒ නිසා Noto Sans Sinhala දැම්මා.

### 23. Fonts ඔක්කොම project එක ඇතුළේම (offline)
- Inter, Plus Jakarta Sans, Noto Sans Sinhala files `assets/fonts/` folder එකේ තියෙනවා. Internet නැතත් kiosk එක හරි විදිහට පේනවා (clinic Wi-Fi කැඩුණත්). Fonts තුනම free (SIL Open Font License).

### 24. 404 page එක – "Back to workspace" → "Back to home"
- Figma "11 States" එකේ 404 එක staff අයට හදපු එකක්. Public portal එකට "Back to home" කළා.

---

## E. Figma එකේ තියෙන නමුත් Member 2 ට අයිති නැති දේවල් (හදලා නැහැ)

- **05 Login** – Authentication service = Member 1. Portal එකේ "Staff login" button එක `#staff-login` ට link කරලා තියෙන්නේ; Member 1 ගෙන් real link එක ලැබුණම මාරු කරන්න.
- **06 Doctor** – Doctor app එකේ "Live queue / Call next" screens Member 1 ගේ. ඒ screens පාවිච්චි කරන **Queue API** එක (call next, SMS reminders) Member 2 හැදුවා – `mock-api.js` එකේ `callNext()`.
- **07 Assistant, 08 Lab Technician, 09 Finance** – Member 3 සහ Member 4.

**Testing වලට විතරක්:** `tools/demo-tools.html` කියන page එක Figma එකේ නැහැ. අනිත් members ලගේ apps තාම connect කරලා නැති නිසා, viva එකේදී "doctor call next කරනවා", "doctor unavailable කරනවා", "lab report ready SMS යවනවා" වගේ දේවල් පෙන්නන්න හැදුවා. Final product එකේ කොටසක් නොවේ.
