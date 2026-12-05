/* =========================================================
   CareFlow – CareBot (simple rule-based helper)
   ---------------------------------------------------------
   IMPORTANT: This CareBot is NOT a real AI.
   It looks for key words in the question (English or Sinhala)
   and gives a ready-made answer. This is safer for a clinic:
     - it never guesses a diagnosis
     - it never sends patient data to an outside AI company
     - it always shows the emergency number 1990

   It can answer: consultation fee, lab test prices, queue
   length (live), doctor availability (live), opening hours,
   reports, medicine collection and fasting.
   ========================================================= */

(function () {
  const panel = document.getElementById("carebot");
  if (!panel) return; // this page has no CareBot

  const messages = panel.querySelector(".carebot-messages");
  const form = panel.querySelector(".carebot-form");
  const input = panel.querySelector("#carebot-input");
  let lastOpener = null; // the button that opened CareBot (focus goes back to it)

  /* ---------- 1. Fixed information (keep same as services.html) ---------- */
  const LAB_PRICES = {
    en: "Full blood count (FBC) – LKR 650.00\nFasting blood sugar – LKR 450.00\nLipid profile – LKR 1,800.00\nUrine full report – LKR 550.00",
    si: "සම්පූර්ණ රුධිර ගණනය (FBC) – LKR 650.00\nනිරාහාර රුධිර සීනි – LKR 450.00\nලිපිඩ පැතිකඩ – LKR 1,800.00\nමුත්‍රා සම්පූර්ණ වාර්තාව – LKR 550.00"
  };

  /* ---------- 2. Key words for each topic ----------
     Order matters: emergencies are checked FIRST. */
  const TOPICS = [
    { id: "crisis",    words: ["suicide", "kill myself", "self harm", "self-harm", "end my life", "සියදිවි", "මැරෙන්න"] },
    { id: "emergency", words: ["emergency", "chest pain", "can't breathe", "cannot breathe", "breathing", "unconscious", "fainted", "bleeding", "stroke", "heart attack", "හදිසි", "පපුවේ", "හුස්ම", "සිහිය", "ලේ ගලන"] },
    { id: "symptom",   words: ["fever", "headache", "cough", "pain", "sick", "diagnos", "should i take", "dose", "tablet", "rash", "vomit", "උණ", "කැස්ස", "හිසරදය", "වේදනාව", "අසනීප", "බෙහෙත් බොන්න", "ලෙඩ"] },
    { id: "fasting",   words: ["fast", "fasting", "eat before", "නිරාහාර", "කන්න"] },
    { id: "lab",       words: ["lab", "test", "blood", "urine", "fbc", "sugar", "lipid", "sample", "රසායනාගාර", "පරීක්ෂණ", "රුධිර", "මුත්‍රා", "සාම්පල"] },
    { id: "fee",       words: ["fee", "price", "cost", "how much", "charge", "consultation", "ගාස්තු", "කීයද", "මුදල", "උපදේශන"] },
    { id: "queue",     words: ["queue", "wait", "turn", "number", "how long", "line", "පෝලිම", "වාරය", "අංකය", "කොච්චර"] },
    { id: "doctor",    words: ["doctor", "available", "in today", "dr", "දොස්තර", "වෛද්‍ය", "ඉන්නවද", "සිටීද"] },
    { id: "hours",     words: ["open", "hours", "time", "close", "when", "වේලාව", "විවෘත", "කීයටද", "වහන"] },
    { id: "report",    words: ["report", "result", "වාර්තාව", "ප්‍රතිඵල"] },
    { id: "medicine",  words: ["medicine", "pharmacy", "prescription", "ඖෂධ", "බෙහෙත්"] },
    { id: "hello",     words: ["hi", "hello", "hey", "good morning", "ආයුබෝවන්", "හලෝ", "හායි"] }
  ];

  // Find the first topic that has a key word inside the question.
  function findTopic(question) {
    const q = " " + question.toLowerCase() + " ";
    for (let i = 0; i < TOPICS.length; i++) {
      const found = TOPICS[i].words.some(function (w) {
        // Short English words like "hi" or "dr" must be a whole word.
        if (/^[a-z]{1,3}$/.test(w)) return new RegExp("[^a-z]" + w + "[^a-z]").test(q);
        return q.indexOf(w) !== -1;
      });
      if (found) return TOPICS[i].id;
    }
    return "unknown";
  }

  /* ---------- 3. Make the answer (some answers use live data) ---------- */
  async function makeAnswer(topic) {
    const si = CF.lang() === "si";

    switch (topic) {
      case "crisis":
        return { urgent: true, text: si
          ? "ඔබ තනි නොවේ. කරුණාකර දැන්ම 1926 (ජාතික මානසික සෞඛ්‍ය උපකාරක අංකය) අමතන්න. ජීවිත අවදානමක් ඇත්නම් 1990 අමතන්න."
          : "You are not alone. Please call 1926 (National Mental Health Helpline) now. If your life is in danger, call 1990." };

      case "emergency":
        return { urgent: true, text: si
          ? "මෙය හදිසි අවස්ථාවක් විය හැක. කරුණාකර දැන්ම 1990 (සුව සැරිය) අමතන්න හෝ ළඟම රෝහලට යන්න."
          : "This may be an emergency. Please call 1990 (Suwa Seriya) now or go to the nearest hospital." };

      case "symptom":
        return { text: si
          ? "කණගාටුයි, මට වෛද්‍ය උපදෙස් හෝ රෝග විනිශ්චය ලබා දිය නොහැක. කරුණාකර වෛද්‍යවරයා හමුවන්න. තත්ත්වය බරපතළ නම් 1990 අමතන්න."
          : "Sorry, I can’t give medical advice or a diagnosis. Please see the doctor. If it feels serious, call 1990." };

      case "fee":
        return { text: si
          ? "සාමාන්‍ය උපදේශනය LKR 1,250.00 කි.\nගාස්තු පිළිගැනීමේ කවුළුවෙන් තහවුරු කරන්න."
          : "A general consultation is LKR 1,250.00.\nPlease confirm fees with reception." };

      case "lab":
        return { text: (si ? "අපගේ රසායනාගාර පරීක්ෂණ:\n" : "Our lab tests:\n") + LAB_PRICES[si ? "si" : "en"] +
          (si ? "\nරසායනාගාර වේලාව පෙ.ව. 8:00 – ප.ව. 5:00." : "\nLab hours are 8:00 AM–5:00 PM.") };

      case "fasting":
        return { text: si
          ? "නිරාහාර රුධිර සීනි වැනි සමහර පරීක්ෂණ සඳහා පැය කිහිපයක් ආහාර නොගෙන සිටිය යුතුය. නිවැරදි උපදෙස් රසායනාගාරයෙන් හෝ වෛද්‍යවරයාගෙන් විමසන්න."
          : "Some tests, like fasting blood sugar, need you to avoid food for some hours first. Please ask the lab or your doctor for the exact instructions." };

      case "queue": {
        // Live data from the Queue service.
        const s = await CareFlowAPI.getQueueSummary();
        const now = s.nowSeeing || "—";
        return { text: si
          ? "දැන් පරීක්ෂා කරන්නේ " + now + ". රැඳී සිටින්නේ " + s.waitingCount + " දෙනෙක්. නව පැමිණීමකට මිනිත්තු " + s.estimatedNewVisitMinutes + "ක් පමණ.\nඔබේ ස්ථානය බැලීමට \"පෝලිම සොයන්න\" පිටුවට යන්න."
          : "Now seeing " + now + ". " + s.waitingCount + " patients are waiting – about " + s.estimatedNewVisitMinutes + " minutes for a new visit.\nTo see your own place, open “Find your queue”." };
      }

      case "doctor": {
        // Live data from the doctor-availability API.
        const d = await CareFlowAPI.getDoctorAvailability();
        const status = CF.t("status." + d.status);
        return { text: si
          ? d.doctorName + " – දැන් තත්ත්වය: " + status + "." + (d.status === "Unavailable" ? "\nරසායනාගාරය තවමත් විවෘතයි." : "")
          : d.doctorName + " is " + status.toLowerCase() + " right now." + (d.status === "Unavailable" ? "\nOur lab is still open for walk-in tests." : "") };
      }

      case "hours":
        return { text: si
          ? "අද බෙහෙත් ශාලාව පෙ.ව. 8:00 – ප.ව. 8:00 දක්වා විවෘතයි. රසායනාගාරය පෙ.ව. 8:00 – ප.ව. 5:00."
          : "The dispensary is open today 8:00 AM–8:00 PM. The lab is open 8:00 AM–5:00 PM." };

      case "report":
        return { text: si
          ? "ඔබේ වාර්තාව සූදානම් වූ විට අපි SMS එකක් යවමු. වාර්තාව බෙහෙත් ශාලාවෙන් ලබා ගන්න."
          : "We’ll send you an SMS when your report is ready. You can collect it at the dispensary." };

      case "medicine":
        return { text: si
          ? "ඔබේ ඖෂධ ඖෂධ නිකුත් කරන කවුළුවෙන් ලබා ගන්න. Kiosk එකේ \"ඖෂධ ලබා ගැනීමට\" තෝරා අංකයක් ගන්න."
          : "Medicine is collected at the dispensing counter. At the kiosk, choose “Collect medicine” to get a number." };

      case "hello":
        return { text: CF.t("bot.hello") };

      default:
        return { text: si
          ? "කණගාටුයි, මට එය තේරුණේ නැත. පෝලිම, වෛද්‍යවරයා, ගාස්තු හෝ වේලාවන් ගැන අසන්න. නැතහොත් +94 11 234 5678 අමතන්න."
          : "Sorry, I didn’t understand that. You can ask about the queue, the doctor, prices or opening hours. Or call +94 11 234 5678." };
    }
  }

  /* ---------- 4. Show messages ---------- */
  function addBubble(text, type) {
    const li = document.createElement("li");
    li.className = "bubble" + (type ? " bubble--" + type : "");
    li.textContent = text;          // textContent = safe, no HTML from users
    messages.appendChild(li);
    li.scrollIntoView({ block: "end", behavior: "smooth" });
    return li;
  }

  function showGreeting() {
    messages.innerHTML = "";
    addBubble(CF.t("bot.hello"), "greeting");
  }

  /* ---------- 5. When the patient presses Send ---------- */
  form.addEventListener("submit", async function (event) {
    event.preventDefault();            // stop the page from reloading
    const question = input.value.trim();
    if (!question) return;

    addBubble(question, "user");
    input.value = "";

    const typing = addBubble(CF.t("bot.typing"), "typing");
    const answer = await makeAnswer(findTopic(question));
    typing.remove();
    addBubble(answer.text, answer.urgent ? "urgent" : "");
  });

  /* ---------- 6. Open and close ---------- */
  function open(event) {
    lastOpener = event ? event.currentTarget : null;
    panel.hidden = false;
    input.focus();
  }

  function close() {
    panel.hidden = true;
    if (lastOpener) lastOpener.focus();
  }

  document.querySelectorAll("[data-open-carebot]").forEach(function (btn) {
    btn.addEventListener("click", open);
  });
  panel.querySelector("[data-close-carebot]").addEventListener("click", close);

  // The Esc key closes CareBot (good for keyboard users).
  document.addEventListener("keydown", function (event) {
    if (event.key === "Escape" && !panel.hidden) close();
  });

  // If the language changes and the chat only has the greeting, translate it.
  document.addEventListener("cf:language", function () {
    if (messages.children.length === 1) showGreeting();
  });

  // Open CareBot straight away when the address ends with #carebot.
  showGreeting();
  if (location.hash === "#carebot") open();
})();
