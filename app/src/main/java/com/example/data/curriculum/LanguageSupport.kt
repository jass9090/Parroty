package com.example.data.curriculum

import com.example.data.model.SupportLanguage
import com.example.data.model.TutorTopic

/**
 * Offline native-language & Romanized hybrid (Hinglish, Pinglish, Roman Urdu) support:
 * greetings, localized AI tutor opening prompts, AI prompt instructions,
 * and pre-bundled bilingual hints for core words and speaking phrases.
 */
object LanguageSupport {

    fun homeGreeting(language: SupportLanguage, firstName: String): String {
        val name = firstName.ifBlank { "Learner" }.take(14)
        return when (language) {
            SupportLanguage.ENGLISH -> "Hi $name!"
            SupportLanguage.HINGLISH -> "Namaste $name!"
            SupportLanguage.HINDI -> "नमस्ते $name!"
            SupportLanguage.PINGLISH -> "Sat Sri Akal $name!"
            SupportLanguage.PUNJABI -> "ਸਤਿ ਸ੍ਰੀ ਅਕਾਲ $name!"
            SupportLanguage.URDU -> "السلام علیکم $name!"
            SupportLanguage.URDULISH -> "Salam $name!"
            SupportLanguage.BENGALI -> "নমস্কার $name!"
            SupportLanguage.GUJARATI -> "નમસ્તે $name!"
            SupportLanguage.MARATHI -> "नमस्कार $name!"
            SupportLanguage.TAMIL -> "வணக்கம் $name!"
            SupportLanguage.SPANISH -> "¡Hola $name!"
            SupportLanguage.FRENCH -> "Bonjour $name!"
            SupportLanguage.ARABIC -> "مرحباً $name!"
        }
    }

    fun homeSubtitle(language: SupportLanguage, isFirstLesson: Boolean): String = when (language) {
        SupportLanguage.ENGLISH -> if (isFirstLesson) "Ready to start your very first lesson?" else "Ready for today's English adventure?"
        SupportLanguage.HINGLISH -> if (isFirstLesson) "Chalo apna pehla English lesson shuru karein!" else "Aaj ki English practice shuru karein?"
        SupportLanguage.HINDI -> if (isFirstLesson) "आइए अपना पहला अंग्रेज़ी पाठ शुरू करें!" else "आज के अंग्रेज़ी अभ्यास के लिए तैयार हैं?"
        SupportLanguage.PINGLISH -> if (isFirstLesson) "Chalo apna pehla English lesson shuru kariye!" else "Aaj di English practice layi tayyar ho?"
        SupportLanguage.PUNJABI -> if (isFirstLesson) "ਆਓ ਆਪਣਾ ਪਹਿਲਾ ਅੰਗਰੇਜ਼ੀ ਪਾਠ ਸ਼ੁਰੂ ਕਰੀਏ!" else "ਅੱਜ ਦੇ ਅੰਗਰੇਜ਼ੀ ਅਭਿਆਸ ਲਈ ਤਿਆਰ ਹੋ?"
        SupportLanguage.URDU -> if (isFirstLesson) "آئیے اپنا پہلا انگریزی سبق شروع کریں!" else "آج کی انگریزی مشق کے لیے تیار ہیں؟"
        SupportLanguage.URDULISH -> if (isFirstLesson) "Chalein apna pehla English sabaq shuru karein!" else "Aaj ki English practice ke liye tayyar hain?"
        SupportLanguage.BENGALI -> if (isFirstLesson) "চলুন আপনার প্রথম ইংরেজি পাঠ শুরু করি!" else "আজকের ইংরেজি অনুশীলনের জন্য প্রস্তুত?"
        SupportLanguage.GUJARATI -> if (isFirstLesson) "ચાલો તમારો પહેલો અંગ્રેજી પાઠ શરૂ કરીએ!" else "આજના અંગ્રેજી અભ્યાસ માટે તૈયાર છો?"
        SupportLanguage.MARATHI -> if (isFirstLesson) "चला तुमचा पहिला इंग्रजी धडा सुरू करूया!" else "आजच्या इंग्रजी सरावासाठी तयार आहात का?"
        SupportLanguage.TAMIL -> if (isFirstLesson) "உங்கள் முதல் ஆங்கிலப் பாடத்தைத் தொடங்கலாம்!" else "இன்றைய ஆங்கிலப் பயிற்சிக்குத் தயாரா?"
        SupportLanguage.SPANISH -> if (isFirstLesson) "¿Listo para tu primera lección de inglés?" else "¿Listo para tu aventura de inglés hoy?"
        SupportLanguage.FRENCH -> if (isFirstLesson) "Prêt pour ta première leçon d'anglais ?" else "Prêt pour ton aventure d'anglais aujourd'hui ?"
        SupportLanguage.ARABIC -> if (isFirstLesson) "هل أنت مستعد لبدء أول درس إنجليزي؟" else "هل أنت مستعد لمغامرة الإنجليزية اليوم؟"
    }

    fun tutorOpening(topic: TutorTopic, language: SupportLanguage): String {
        val base = topic.openingQuestion
        val note = when (language) {
            SupportLanguage.ENGLISH -> return base
            SupportLanguage.HINGLISH -> "Aap English ya Hinglish dono mein reply kar sakte hain — main aapko simple Hinglish mein samjhaunga!"
            SupportLanguage.HINDI -> "आप अंग्रेज़ी या हिन्दी में जवाब दे सकते हैं — मैं आपको सरल हिन्दी में समझाऊँगा!"
            SupportLanguage.PINGLISH -> "Tusi English jaan Pinglish vich reply kar sakde ho — main tuhanu saukhi Pinglish vich samjhawanga!"
            SupportLanguage.PUNJABI -> "ਤੁਸੀਂ ਅੰਗਰੇਜ਼ੀ ਜਾਂ ਪੰਜਾਬੀ ਵਿੱਚ ਜਵਾਬ ਦੇ ਸਕਦੇ ਹੋ — ਮੈਂ ਤੁਹਾਨੂੰ ਸੌਖੀ ਪੰਜਾਬੀ ਵਿੱਚ ਸਮਝਾਵਾਂਗਾ!"
            SupportLanguage.URDU -> "آپ انگریزی یا اردو میں جواب دے سکتے ہیں — میں آسان اردو میں سمجھاؤں گا!"
            SupportLanguage.URDULISH -> "Aap English ya Roman Urdu mein reply kar saktay hain — main asaan zubaan mein samjhaunga!"
            SupportLanguage.BENGALI -> "আপনি ইংরেজি বা বাংলায় উত্তর দিতে পারেন — আমি সহজ বাংলায় বুঝিয়ে দেব!"
            SupportLanguage.GUJARATI -> "તમે અંગ્રેજી અથવા ગુજરાતીમાં જવાબ આપી શકો છો — હું સરળ ગુજરાતીમાં સમજાવીશ!"
            SupportLanguage.MARATHI -> "तुम्ही इंग्रजी किंवा मराठीत उत्तर देऊ शकता — मी सोप्या मराठीत समजावून सांगेन!"
            SupportLanguage.TAMIL -> "நீங்கள் ஆங்கிலத்தில் அல்லது தமிழில் பதிலளிக்கலாம் — நான் எளிய தமிழில் விளக்குவேன்!"
            SupportLanguage.SPANISH -> "Puedes responder en inglés o español — ¡te explicaré de forma sencilla en español!"
            SupportLanguage.FRENCH -> "Tu peux répondre en anglais ou en français — je t'expliquerai simplement en français !"
            SupportLanguage.ARABIC -> "يمكنك الرد بالإنجليزية أو العربية — سأشرح لك ببساطة بالعربية!"
        }
        return "$base\n\n$note"
    }

    fun tutorInputPlaceholder(language: SupportLanguage): String = when (language) {
        SupportLanguage.ENGLISH -> "Type or tap mic in English..."
        SupportLanguage.HINGLISH -> "English ya Hinglish mein likhein..."
        SupportLanguage.HINDI -> "अंग्रेज़ी या हिन्दी में लिखें..."
        SupportLanguage.PINGLISH -> "English jaan Pinglish vich likho..."
        SupportLanguage.PUNJABI -> "ਅੰਗਰੇਜ਼ੀ ਜਾਂ ਪੰਜਾਬੀ ਵਿੱਚ ਲਿਖੋ..."
        SupportLanguage.URDU -> "انگریزی یا اردو میں لکھیں..."
        SupportLanguage.URDULISH -> "English ya Roman Urdu mein likhein..."
        SupportLanguage.BENGALI -> "ইংরেজি বা বাংলায় লিখুন..."
        SupportLanguage.GUJARATI -> "અંગ્રેજી અથવા ગુજરાતીમાં લખો..."
        SupportLanguage.MARATHI -> "इंग्रजी किंवा मराठीत लिहा..."
        SupportLanguage.TAMIL -> "ஆங்கிலம் அல்லது தமிழில் தட்டச்சு செய்யவும்..."
        SupportLanguage.SPANISH -> "Escribe en inglés o español..."
        SupportLanguage.FRENCH -> "Écris en anglais ou en français..."
        SupportLanguage.ARABIC -> "اكتب بالإنجليزية أو العربية..."
    }

    /**
     * Exact instruction appended to Firebase AI Logic prompts so Gemini teaches English
     * accurately using the learner's selected bridge language (including Hinglish/Pinglish).
     */
    fun aiBridgeDirective(language: SupportLanguage): String = when (language) {
        SupportLanguage.ENGLISH ->
            "Communicate entirely in warm, clear English suitable for the learner's level."
        SupportLanguage.HINGLISH ->
            "The learner prefers Hinglish (everyday conversational Hindi written in English/Roman letters, NOT Devanagari). " +
                "Always teach proper English sentences clearly, and explain meanings, grammar, encouragement, and any TIP in natural Hinglish. " +
                "If the learner writes in Hindi or Hinglish, gently show them the natural English way to say it."
        SupportLanguage.HINDI ->
            "The learner prefers Hindi (Devanagari script — हिन्दी). " +
                "Keep the target English sentence and final practice question in clear English, and write explanations, encouragement, meanings, and any TIP in simple, natural Hindi (हिन्दी). " +
                "If the learner writes in Hindi or Hinglish, help them express it naturally in English."
        SupportLanguage.PINGLISH ->
            "The learner prefers Pinglish (everyday friendly Punjabi written in English/Roman letters, NOT Gurmukhi — e.g. 'Bahut vadiya!', 'Isda matlab hai...'). " +
                "Always teach proper English sentences clearly, and explain meanings, grammar, encouragement, and any TIP in warm, natural Pinglish. " +
                "If the learner writes in Punjabi or Pinglish, gently show them the natural English way to say it."
        SupportLanguage.PUNJABI ->
            "The learner prefers Punjabi (Gurmukhi script — ਪੰਜਾਬੀ). " +
                "Keep the target English sentence and final practice question in clear English, and write explanations, encouragement, meanings, and any TIP in warm, simple Punjabi (ਪੰਜਾਬੀ). " +
                "If the learner writes in Punjabi or Pinglish, help them express it naturally in English."
        SupportLanguage.URDULISH ->
            "The learner prefers Roman Urdu (everyday Urdu written in English/Roman letters, NOT Arabic script). " +
                "Always teach proper English sentences clearly, and explain meanings, grammar, encouragement, and any TIP in polite, natural Roman Urdu."
        else ->
            "The learner prefers ${language.displayName} (${language.nativeLabel}). " +
                "Keep the target English sentences and final practice question in clear English, and provide explanations, encouragement, meanings, and any TIP in simple, natural ${language.displayName} (${language.nativeLabel}). " +
                "If the learner writes in ${language.displayName}, gently teach them the natural English way to say it."
    }

    fun aiCoachingLanguageDirective(language: SupportLanguage): String = when (language) {
        SupportLanguage.ENGLISH ->
            "Write 'summary' and 'tips' in clear English. Keep 'improvedVersion' in natural English."
        SupportLanguage.HINGLISH ->
            "Write 'summary' and 'tips' in friendly, natural Hinglish (Hindi in English/Roman letters). ALWAYS keep 'improvedVersion' in proper, natural English."
        SupportLanguage.HINDI ->
            "Write 'summary' and 'tips' in simple Hindi (Devanagari script — हिन्दी). ALWAYS keep 'improvedVersion' in proper, natural English."
        SupportLanguage.PINGLISH ->
            "Write 'summary' and 'tips' in friendly, natural Pinglish (Punjabi in English/Roman letters). ALWAYS keep 'improvedVersion' in proper, natural English."
        SupportLanguage.PUNJABI ->
            "Write 'summary' and 'tips' in simple Punjabi (Gurmukhi script — ਪੰਜਾਬੀ). ALWAYS keep 'improvedVersion' in proper, natural English."
        SupportLanguage.URDULISH ->
            "Write 'summary' and 'tips' in polite Roman Urdu (Urdu in English/Roman letters). ALWAYS keep 'improvedVersion' in proper, natural English."
        else ->
            "Write 'summary' and 'tips' in clear, simple ${language.displayName} (${language.nativeLabel}). ALWAYS keep 'improvedVersion' in proper, natural English."
    }

    private data class IndicHint(
        val hinglish: String,
        val hindi: String,
        val pinglish: String,
        val punjabi: String
    )

    // Verified offline bilingual hints for speaking phrases and key vocabulary words.
    private val offlineHints: Map<String, IndicHint> = mapOf(
        // Speaking phrases (IDs)
        "sp_b1" to IndicHint(
            "Main roz English seekh raha/rahi hoon.",
            "मैं रोज़ अंग्रेज़ी सीख रहा/रही हूँ।",
            "Main roz English sikh reha/rahi haan.",
            "ਮੈਂ ਰੋਜ਼ ਅੰਗਰੇਜ਼ੀ ਸਿੱਖ ਰਿਹਾ/ਰਹੀ ਹਾਂ।"
        ),
        "sp_b2" to IndicHint(
            "Suprabhat, aaj aap kaisa mehsoos kar rahe hain?",
            "सुप्रभात, आज आप कैसा महसूस कर रहे हैं?",
            "Sat Sri Akal, aaj tusi kiven mehsoos kar rahe ho?",
            "ਸਤ ਸ੍ਰੀ ਅਕਾਲ, ਅੱਜ ਤੁਸੀਂ ਕਿਵੇਂ ਮਹਿਸੂਸ ਕਰ ਰਹੇ ਹੋ?"
        ),
        "sp_b3" to IndicHint(
            "Kya mujhe ek glass gunguna paani mil sakta hai, please?",
            "क्या मुझे एक गिलास गुनगुना पानी मिल सकता है, कृपया?",
            "Ki mainu ik glass kosa paani mil sakda hai, please?",
            "ਕੀ ਮੈਨੂੰ ਇੱਕ ਗਲਾਸ ਕੋਸਾ ਪਾਣੀ ਮਿਲ ਸਕਦਾ ਹੈ, ਕਿਰਪਾ ਕਰਕੇ?"
        ),
        "sp_b4" to IndicHint(
            "Aaj subah park chamakdaar aur shaant lag raha hai.",
            "आज सुबह पार्क चमकदार और शांत लग रहा है।",
            "Aaj savere park sohna te shaant lag reha hai.",
            "ਅੱਜ ਸਵੇਰੇ ਪਾਰਕ ਸੋਹਣਾ ਤੇ ਸ਼ਾਂਤ ਲੱਗ ਰਿਹਾ ਹੈ।"
        ),
        "sp_i1" to IndicHint(
            "Kya aap bata sakte hain ki kaun sa platform airport jaata hai?",
            "क्या आप बता सकते हैं कि कौन सा प्लेटफ़ॉर्म एयरपोर्ट जाता है?",
            "Ki tusi dass sakde ho kehra platform airport janda hai?",
            "ਕੀ ਤੁਸੀਂ ਦੱਸ ਸਕਦੇ ਹੋ ਕਿਹੜਾ ਪਲੇਟਫਾਰਮ ਏਅਰਪੋਰਟ ਜਾਂਦਾ ਹੈ?"
        ),
        "sp_i2" to IndicHint(
            "Invite bhejne se pehle chalo schedule dobara check kar lete hain.",
            "निमंत्रण भेजने से पहले चलिए समय-सारणी दोबारा जाँच लेते हैं।",
            "Invite bhejan ton pehlan chalo schedule dobara check kar layiye.",
            "ਸੱਦਾ ਭੇਜਣ ਤੋਂ ਪਹਿਲਾਂ ਚਲੋ ਸਮਾਂ-ਸਾਰਣੀ ਦੁਬਾਰਾ ਜਾਂਚ ਲਈਏ।"
        ),
        "sp_i3" to IndicHint(
            "Main is sweater ko bade size mein badalna pasand karunga/karungi.",
            "मैं इस स्वेटर को बड़े साइज में बदलना पसंद करूँगा/करूँगी।",
            "Main is sweater nu vadde size vich badalna chahwanga/chahwangi.",
            "ਮੈਂ ਇਸ ਸਵੈਟਰ ਨੂੰ ਵੱਡੇ ਸਾਈਜ਼ ਵਿੱਚ ਬਦਲਣਾ ਚਾਹਾਂਗਾ/ਚਾਹਾਂਗੀ।"
        ),
        "sp_i4" to IndicHint(
            "Bulane ke liye shukriya; mera dopahar bahut shaandaar raha.",
            "बुलाने के लिए धन्यवाद; मेरी दोपहर बहुत शानदार रही।",
            "Saddan layi dhanwaad; meri dopehar bahut vadiya rahi.",
            "ਸੱਦਣ ਲਈ ਧੰਨਵਾਦ; ਮੇਰੀ ਦੁਪਹਿਰ ਬਹੁਤ ਵਧੀਆ ਰਹੀ।"
        ),
        "sp_a1" to IndicHint(
            "Ek practical strategy jaldi jeet aur lambi quality mein balance rakhti hai.",
            "एक व्यावहारिक रणनीति त्वरित लाभ और स्थायी गुणवत्ता में संतुलन रखती है।",
            "Ik vadiya practical strategy chheti faayde te lambi quality vich santulan rakhdi hai.",
            "ਇੱਕ ਵਿਹਾਰਕ ਰਣਨੀਤੀ ਤੁਰੰਤ ਲਾਭ ਅਤੇ ਲੰਬੀ ਗੁਣਵੱਤਾ ਵਿੱਚ ਸੰਤੁਲਨ ਰੱਖਦੀ ਹੈ।"
        ),
        "sp_a2" to IndicHint(
            "Halaanki samay kam hai, hum zaroori features ko pehle kar sakte hain.",
            "हालाँकि समय सीमित है, हम ज़रूरी सुविधाओं को पहले प्राथमिकता दे सकते हैं।",
            "Bhavein samaa ghat hai, asi zaroori features nu pehlan kar sakde haan.",
            "ਭਾਵੇਂ ਸਮਾਂ ਘੱਟ ਹੈ, ਅਸੀਂ ਜ਼ਰੂਰੀ ਫੀਚਰਾਂ ਨੂੰ ਪਹਿਲਾਂ ਕਰ ਸਕਦੇ ਹਾਂ।"
        ),
        "sp_a3" to IndicHint(
            "Saaf documentation ne hamari team ko samay se pehle launch karne mein madad ki.",
            "स्पष्ट दस्तावेज़ीकरण ने हमारी टीम को समय से पहले लॉन्च करने में मदद की।",
            "Saaf documentation ne saadi team nu samein ton pehlan launch karan vich madad kiti.",
            "ਸਾਫ਼ ਦਸਤਾਵੇਜ਼ਾਂ ਨੇ ਸਾਡੀ ਟੀਮ ਨੂੰ ਸਮੇਂ ਤੋਂ ਪਹਿਲਾਂ ਲਾਂਚ ਕਰਨ ਵਿੱਚ ਮਦਦ ਕੀਤੀ।"
        ),
        "sp_a4" to IndicHint(
            "Dilchasp baat hai ki chauthi timahi mein customer retention lagataar badha.",
            "दिलचस्प बात है कि चौथी तिमाही में ग्राहकों का बने रहना लगातार बढ़ा।",
            "Dilchasp gall hai ki chauthi timahi vich grahakan da judav lagataar vadhia.",
            "ਦਿਲਚਸਪ ਗੱਲ ਹੈ ਕਿ ਚੌਥੀ ਤਿਮਾਹੀ ਵਿੱਚ ਗਾਹਕਾਂ ਦਾ ਜੁੜਾਅ ਲਗਾਤਾਰ ਵਧਿਆ।"
        ),

        // Core vocabulary words (lowercased English word)
        "curious" to IndicHint("Jigyasu / naya jaanne ka shaukeen", "जिज्ञासु / कुछ नया जानने का इच्छुक", "Jaanan da chahwan / utsuk", "ਜਾਣਨ ਦਾ ਚਾਹਵਾਨ / ਉਤਸੁਕ"),
        "journey" to IndicHint("Safar / yatra", "सफ़र / यात्रा", "Safar / yatra", "ਸਫ਼ਰ / ਯਾਤਰਾ"),
        "journal" to IndicHint("Diary / rozana likhne ki copy", "डायरी / दैनिक नोटबुक", "Diary / roz likhan di copy", "ਡਾਇਰੀ / ਰੋਜ਼ਾਨਾ ਨੋਟਬੁੱਕ"),
        "library" to IndicHint("Pustakalaya / kitabon ka ghar", "पुस्तकालय / किताबों का कमरा", "Library / kitaban da ghar", "ਲਾਇਬ੍ਰੇਰੀ / ਕਿਤਾਬਾਂ ਦਾ ਘਰ"),
        "discover" to IndicHint("Khojna / pehli baar jaanna", "खोजना / पहली बार पता लगाना", "Khojna / pehli vaar labhna", "ਖੋਜਣਾ / ਪਹਿਲੀ ਵਾਰ ਲੱਭਣਾ"),
        "practice" to IndicHint("Abhyas / baar-baar koshish", "अभ्यास / नियमित प्रयास", "Abhiyas / practice karni", "ਅਭਿਆਸ / ਲਗਾਤਾਰ ਕੋਸ਼ਿਸ਼"),
        "confident" to IndicHint("Aatmavishwasi / bharosemand", "आत्मविश्वासी", "Atamvishwasi / pakka bharosa", "ਆਤਮ-ਵਿਸ਼ਵਾਸੀ"),
        "itinerary" to IndicHint("Yatra ka poora plan / schedule", "यात्रा की विस्तृत योजना", "Safar da poora plan", "ਸਫ਼ਰ ਦੀ ਪੂਰੀ ਯੋਜਨਾ"),
        "collaborate" to IndicHint("Milkar kaam karna", "मिलकर काम करना", "Mil ke kamm karna", "ਮਿਲ ਕੇ ਕੰਮ ਕਰਨਾ"),
        "clarify" to IndicHint("Saaf-saaf samjhana ya poochna", "स्पष्ट करना / साफ़ समझाना", "Saaf karna / changi tarah samjhana", "ਸਪਸ਼ਟ ਕਰਨਾ / ਸਾਫ਼ ਸਮਝਾਉਣਾ"),
        "consistent" to IndicHint("Lagataar / bina ruke karne wala", "निरंतर / नियमित", "Lagataar / rozana karan wala", "ਲਗਾਤਾਰ / ਨਿਯਮਤ"),
        "pragmatic" to IndicHint("Practical / haqeeqat ke hisaab se", "व्यावहारिक", "Practical / asliyat de hisaab naal", "ਵਿਹਾਰਕ"),
        "articulate" to IndicHint("Saaf aur asardaar bolne wala", "स्पष्ट और प्रभावी ढंग से बोलने वाला", "Saaf te sohne dhang naal bolan wala", "ਸਾਫ਼ ਅਤੇ ਪ੍ਰਭਾਵਸ਼ਾਲੀ ਬੋਲਣ ਵਾਲਾ"),
        "resilient" to IndicHint("Mazboot / mushkil se jaldi ubharne wala", "लचीला / कठिनाई से जल्दी उबरने वाला", "Mazboot / aukhe vele tik ke khadan wala", "ਮਜ਼ਬੂਤ / ਮੁਸ਼ਕਿਲ ਤੋਂ ਜਲਦੀ ਉੱਭਰਨ ਵਾਲਾ"),
        "nuance" to IndicHint("Chhota sa khaas farq / baariki", "सूक्ष्म अंतर / बारीकी", "Chhota jeha farq / bariki", "ਬਾਰੀਕ ਫ਼ਰਕ / ਬਾਰੀਕੀ"),
        "compelling" to IndicHint("Bahut dilchasp aur bharose layak", "प्रभावशाली और आकर्षक", "Bahut dilchasp te mannan yog", "ਪ੍ਰਭਾਵਸ਼ਾਲੀ ਅਤੇ ਦਿਲਚਸਪ"),
        "house" to IndicHint("Ghar / makaan", "घर / मकान", "Ghar / makaan", "ਘਰ / ਮਕਾਨ"),
        "morning" to IndicHint("Subah / savera", "सुबह / सवेरा", "Savera / subah", "ਸਵੇਰ"),
        "thank you" to IndicHint("Shukriya / dhanyavaad", "धन्यवाद / शुक्रिया", "Dhanwaad / shukriya", "ਧੰਨਵਾਦ"),
        "departure" to IndicHint("Rawana hona / train ya flight ka chalna", "प्रस्थान / रवाना होना", "Rawana hona / gaddi da challna", "ਰਵਾਨਗੀ / ਚੱਲਣਾ"),
        "misplaced" to IndicHint("Kahin rakh kar bhool jaana", "कहीं रखकर भूल जाना", "Kithe rakh ke bhull jaana", "ਕਿਤੇ ਰੱਖ ਕੇ ਭੁੱਲ ਜਾਣਾ"),
        "grateful" to IndicHint("Aabhari / shukraguzaar", "आभारी / कृतज्ञ", "Shukarguzaar / dhanwaadi", "ਸ਼ੁਕਰਗੁਜ਼ਾਰ / ਧੰਨਵਾਦੀ"),
        "relieved" to IndicHint("Rahat mehsoos karna", "राहत महसूस करना", "Sukh da saah laina / rahat", "ਰਾਹਤ ਮਹਿਸੂਸ ਕਰਨੀ"),
        "ingredients" to IndicHint("Khane ki samagri / cheezein", "सामग्री / व्यंजन की चीज़ें", "Samaan / cheezan", "ਸਮੱਗਰੀ"),
        "community" to IndicHint("Samaj / mohalle ke log", "समुदाय / समाज", "Bhaichara / samaj", "ਭਾਈਚਾਰਾ / ਸਮਾਜ")
    )

    fun offlineHintForKey(key: String, language: SupportLanguage): String? {
        if (language == SupportLanguage.ENGLISH) return null
        val entry = offlineHints[key.trim().lowercase()] ?: return null
        return when (language) {
            SupportLanguage.HINGLISH -> entry.hinglish
            SupportLanguage.HINDI -> entry.hindi
            SupportLanguage.PINGLISH -> entry.pinglish
            SupportLanguage.PUNJABI -> entry.punjabi
            else -> null
        }
    }
}
