package com.example.data.model

enum class MoodCategory(
    val id: String,
    val title: String,
    val subtitle: String,
    val iconName: String
) {
    ALL("all", "All Duas", "Explore the entire authentic collection", "AllInclusive"),
    ANXIETY("anxiety", "Anxiety & Stress", "For calmness, panic, grief & overwhelmed heart", "Spa"),
    GRATITUDE("gratitude", "Joy & Gratitude", "For thanking Allah and celebrating blessings", "Celebration"),
    FORGIVENESS("forgiveness", "Forgiveness & Mercy", "For repentance, regret & renewing the soul", "WaterDrop"),
    GUIDANCE("guidance", "Guidance & Decisions", "Istikhara, clarity & wisdom in choices", "CompassCalibration"),
    HEALING("healing", "Healing & Hardship", "For illness, pain, trials & recovery", "Healing"),
    MORNING_EVENING("morning_evening", "Morning & Evening", "Daily essential adhkar and protection", "WbSunny"),
    PROTECTION("protection", "Protection & Safety", "Shield against evil, harm & nightmares", "Shield"),
    RIZQ("rizq", "Rizq & Sustenance", "For barakah, debt relief & honest work", "Savings"),
    FAMILY("family", "Family & Loved Ones", "For parents, spouse, children & righteous bond", "Diversity1"),
    SLEEP("sleep", "Sleep & Night Peace", "For tranquility before bed & insomnia", "Bedtime")
}

data class Dua(
    val id: String,
    val title: String,
    val arabic: String,
    val transliteration: String,
    val translation: String,
    val source: String,
    val benefit: String,
    val category: MoodCategory,
    val recommendedCount: Int = 1,
    val relatedAllahName: String? = null
)

object DuasData {
    val duas: List<Dua> = listOf(
        Dua(
            id = "dua_anxiety_1",
            title = "Dua for Relief from Distress & Grief",
            arabic = "اللَّهُمَّ إِنِّي أَعُوذُ بِكَ مِنَ الْهَمِّ وَالْحَزَنِ، وَالْعَجْزِ وَالْكَسَلِ، وَالْبُخْلِ وَالْجُبْنِ، وَضَلَعِ الدَّيْنِ، وَغَلَبَةِ الرِّجَالِ",
            transliteration = "Allahumma inni a'udhu bika minal-hammi wal-hazan, wal-'ajzi wal-kasal, wal-bukhli wal-jubn, wa dala'id-dayn, wa ghalabatir-rijal.",
            translation = "O Allah, I seek refuge in You from anxiety and sorrow, from inability and laziness, from stinginess and cowardice, from the burden of debt and from being overpowered by men.",
            source = "Sahih al-Bukhari 2893",
            benefit = "One of the most comprehensive prayers taught by Prophet Muhammad (pbuh) for complete mental, emotional, and financial relief.",
            category = MoodCategory.ANXIETY,
            recommendedCount = 3,
            relatedAllahName = "Al-Wakil (The Ultimate Trustee)"
        ),
        Dua(
            id = "dua_anxiety_2",
            title = "Dua of Yunus (AS) in the Depths of Hardship",
            arabic = "لَا إِلَٰهَ إِلَّا أَنْتَ سُبْحَانَكَ إِنِّي كُنْتُ مِنَ الظَّالِمِينَ",
            transliteration = "La ilaha illa Anta subhanaka inni kuntu minaz-zalimin.",
            translation = "There is no deity except You; exalted are You. Indeed, I have been of the wrongdoers.",
            source = "Surah Al-Anbiya 21:87; Jami` at-Tirmidhi 3505",
            benefit = "The Prophet (pbuh) said: 'No Muslim supplication with this in any distress except that Allah responds to him.'",
            category = MoodCategory.ANXIETY,
            recommendedCount = 3,
            relatedAllahName = "Al-Ghafoor (The All-Forgiving)"
        ),
        Dua(
            id = "dua_anxiety_3",
            title = "Dua when Overwhelmed (Hasbunallah)",
            arabic = "حَسْبُنَا اللَّهُ وَنِعْمَ الْوَكِيلُ",
            transliteration = "Hasbunallahu wa ni'mal-wakeel.",
            translation = "Sufficient for us is Allah, and [He is] the best Disposer of affairs.",
            source = "Surah Ali 'Imran 3:173; Sahih al-Bukhari 4563",
            benefit = "Uttered by Ibrahim (AS) when cast into the fire, and by the Companions during great trials. It brings immediate serenity.",
            category = MoodCategory.ANXIETY,
            recommendedCount = 7,
            relatedAllahName = "Al-Hasib (The Sufficient)"
        ),
        Dua(
            id = "dua_anxiety_4",
            title = "Dua for Calming Panic & Heavy Heart",
            arabic = "يَا حَيُّ يَا قَيُّومُ بِرَحْمَتِكَ أَسْتَغِيثُ، أَصْلِحْ لِي شَأْنِي كُلَّهُ وَلَا تَكِلْنِي إِلَى نَفْسِي طَرْفَةَ عَيْنٍ",
            transliteration = "Ya Hayyu Ya Qayyumu bi-rahmatika astagheeth, aslih li sha'ni kullahu wa la takilni ila nafsi tarfata 'ayn.",
            translation = "O Ever-Living, O Self-Sustaining, by Your mercy I seek assistance. Rectify for me all of my affairs and do not leave me to myself even for the blink of an eye.",
            source = "Sunan an-Nasa'i; Mustadrak al-Hakim (Authentic)",
            benefit = "Removes feelings of helplessness and restores certainty that Allah's mercy is actively carrying you.",
            category = MoodCategory.ANXIETY,
            recommendedCount = 3,
            relatedAllahName = "Al-Hayy, Al-Qayyum"
        ),
        Dua(
            id = "dua_gratitude_1",
            title = "Dua of Sulaiman (AS) for Continual Gratitude",
            arabic = "رَبِّ أَوْزِعْنِي أَنْ أَشْكُرَ نِعْمَتَكَ الَّتِي أَنْعَمْتَ عَلَيَّ وَعَلَىٰ وَالِدَيَّ وَأَنْ أَعْمَلَ صَالِحًا تَرْضَاهُ وَأَدْخِلْنِي بِرَحْمَتِكَ فِي عِبَادِكَ الصَّالِحِينَ",
            transliteration = "Rabbi awzi'ni an ashkura ni'matakal-lati an'amta 'alayya wa 'ala walidayya wa an a'mala salihan tardahu wa adkhilni bi-rahmatika fi 'ibadikas-salihin.",
            translation = "My Lord, enable me to be grateful for Your favor which You have bestowed upon me and upon my parents and to do righteousness of which You approve. And admit me by Your mercy into [the ranks of] Your righteous servants.",
            source = "Surah An-Naml 27:19",
            benefit = "A comprehensive Quranic prayer that anchors gratitude, family blessings, and sincere good deeds.",
            category = MoodCategory.GRATITUDE,
            recommendedCount = 1,
            relatedAllahName = "Ash-Shakoor (The Appreciative)"
        ),
        Dua(
            id = "dua_gratitude_2",
            title = "Morning & Evening Affirmation of Blessings",
            arabic = "اللَّهُمَّ مَا أَصْبَحَ بِي مِنْ نِعْمَةٍ أَوْ بِأَحَدٍ مِنْ خَلْقِكَ، فَمِنْكَ وَحْدَكَ لَا شَرِيكَ لَكَ، فَلَكَ الْحَمْدُ وَلَكَ الشُّكْرُ",
            transliteration = "Allahumma ma asbaha bi min ni'matin aw bi-ahadin min khalqika faminka wahdaka la sharika laka, falakal-hamdu wa lakash-shukr.",
            translation = "O Allah, whatever blessing has come upon me or any of Your creation this morning is from You alone, without partner. To You belongs all praise and thanks.",
            source = "Sunan Abi Dawud 5073",
            benefit = "The Prophet (pbuh) said whoever recites this in the morning has fulfilled the gratitude owed for that day.",
            category = MoodCategory.GRATITUDE,
            recommendedCount = 1,
            relatedAllahName = "Al-Hamid (The Praiseworthy)"
        ),
        Dua(
            id = "dua_forgiveness_1",
            title = "Sayyid al-Istighfar (The Master of Forgiveness)",
            arabic = "اللَّهُمَّ أَنْتَ رَبِّي لَا إِلَٰهَ إِلَّا أَنْتَ، خَلَقْتَنِي وَأَنَا عَبْدُكَ، وَأَنَا عَلَىٰ عَهْدِكَ وَوَعْدِكَ مَا اسْتَطَعْتُ، أَعُوذُ بِكَ مِنْ شَرِّ مَا صَنَعْتُ، أَبُوءُ لَكَ بِنِعْمَتِكَ عَلَيَّ، وَأَبُوءُ بِذَنْبِي فَاغْفِرْ لِي فَإِنَّهُ لَا يَغْفِرُ الذُّنُوبَ إِلَّا أَنْتَ",
            transliteration = "Allahumma Anta Rabbi la ilaha illa Anta, khalaqtani wa ana 'abduka, wa ana 'ala 'ahdika wa wa'dika mastata'tu, a'udhu bika min sharri ma sana'tu, abu'u laka bi-ni'matika 'alayya, wa abu'u bi-dhanbi faghfir li fa-innahu la yaghfirudh-dhunuba illa Ant.",
            translation = "O Allah, You are my Lord; there is no deity except You. You created me and I am Your servant, and I uphold Your covenant and promise as much as I am able. I seek refuge in You from the evil of what I have done. I acknowledge Your favor upon me and I acknowledge my sin, so forgive me, for none forgives sins except You.",
            source = "Sahih al-Bukhari 6306",
            benefit = "The Prophet (pbuh) said whoever recites this during the day with firm faith and dies before evening will be among the people of Paradise.",
            category = MoodCategory.FORGIVENESS,
            recommendedCount = 1,
            relatedAllahName = "Al-Ghaffar (The Continual Forgiver)"
        ),
        Dua(
            id = "dua_forgiveness_2",
            title = "Dua of Adam & Hawwa for Sincere Repentance",
            arabic = "رَبَّنَا ظَلَمْنَا أَنْفُسَنَا وَإِنْ لَمْ تَغْفِرْ لَنَا وَتَرْحَمْنَا لَنَكُونَنَّ مِنَ الْخَاسِرِينَ",
            transliteration = "Rabbana zalamna anfusana wa il-lam taghfir lana wa tarhamna lana-koonanna minal-khasireen.",
            translation = "Our Lord, we have wronged ourselves, and if You do not forgive us and have mercy upon us, we will surely be among the losers.",
            source = "Surah Al-A'raf 7:23",
            benefit = "The primordial prayer of repentance that wiped away the first error and opened the gates of Divine mercy.",
            category = MoodCategory.FORGIVENESS,
            recommendedCount = 3,
            relatedAllahName = "At-Tawwab (The Accepter of Repentance)"
        ),
        Dua(
            id = "dua_guidance_1",
            title = "Dua for Increase in Knowledge & Clarity",
            arabic = "رَبِّ زِدْنِي عِلْمًا",
            transliteration = "Rabbi zidni 'ilma.",
            translation = "My Lord, increase me in knowledge.",
            source = "Surah Taha 20:114",
            benefit = "A short, radiant prayer revealed to Prophet Muhammad (pbuh) to expand intellect, understanding, and inner wisdom.",
            category = MoodCategory.GUIDANCE,
            recommendedCount = 7,
            relatedAllahName = "Al-Alim (The All-Knowing)"
        ),
        Dua(
            id = "dua_guidance_2",
            title = "Dua for Decision Making (Istikhara Core)",
            arabic = "اللَّهُمَّ إِنِّي أَسْتَخِيرُكَ بِعِلْمِكَ، وَأَسْتَقْدِرُكَ بِقُدْرَتِكَ، وَأَسْأَلُكَ مِنْ فَضْلِكَ الْعَظِيمِ، فَإِنَّكَ تَقْدِرُ وَلَا أَقْدِرُ، وَتَعْلَمُ وَلَا أَعْلَمُ، وَأَنْتَ عَلَّامُ الْغُيُوبِ",
            transliteration = "Allahumma inni astakhiruka bi-'ilmika, wa astaqdiruka bi-qudratika, wa as'aluka min fadlikal-'azim, fa-innaka taqdiru wa la aqdir, wa ta'lamu wa la a'lam, wa Anta 'Allamul-ghuyub.",
            translation = "O Allah, I seek Your counsel through Your knowledge, and I seek ability through Your power, and I ask of Your immense favor; for You have ability and I have not, and You know and I do not, and You are the Knower of all unseen things.",
            source = "Sahih al-Bukhari 1166",
            benefit = "Brings crystal clarity and peaceful conviction when facing pivotal choices in education, career, marriage, or personal crossroads.",
            category = MoodCategory.GUIDANCE,
            recommendedCount = 1,
            relatedAllahName = "Al-Hadi (The Supreme Guide)"
        ),
        Dua(
            id = "dua_guidance_3",
            title = "Dua of Musa (AS) for Eloquence and Removing Mental Blocks",
            arabic = "رَبِّ اشْرَحْ لِي صَدْرِي وَيَسِّرْ لِي أَمْرِي وَاحْلُلْ عُقْدَةً مِنْ لِسَانِي يَفْقَهُوا قَوْلِي",
            transliteration = "Rabbishrah li sadri, wa yassir li amri, wahlul 'uqdatan min lisani, yafqahu qawli.",
            translation = "My Lord, expand for me my chest [with ease], and ease for me my task, and untie the knot from my tongue that they may understand my speech.",
            source = "Surah Taha 20:25-28",
            benefit = "Perfect for public speaking, exams, interviews, difficult conversations, and calming speech anxiety.",
            category = MoodCategory.GUIDANCE,
            recommendedCount = 3,
            relatedAllahName = "Al-Fattah (The Opener)"
        ),
        Dua(
            id = "dua_healing_1",
            title = "Dua of Ayyub (AS) in Severe Pain & Trial",
            arabic = "أَنِّي مَسَّنِيَ الضُّرُّ وَأَنْتَ أَرْحَمُ الرَّاحِمِينَ",
            transliteration = "Anni massaniyad-durru wa Anta Arhamur-Rahimin.",
            translation = "Indeed, adversity has touched me, and You are the Most Merciful of the merciful.",
            source = "Surah Al-Anbiya 21:83",
            benefit = "Prophet Ayyub (Job) recited this after years of illness. Allah removed his distress and restored his health and family.",
            category = MoodCategory.HEALING,
            recommendedCount = 3,
            relatedAllahName = "Ar-Rahman, Ar-Raheem"
        ),
        Dua(
            id = "dua_healing_2",
            title = "Prophetic Ruqyah for Physical & Emotional Healing",
            arabic = "اللَّهُمَّ رَبَّ النَّاسِ، أَذْهِبِ الْبَاسَ، اشْفِهِ وَأَنْتَ الشَّافِي، لَا شِفَاءَ إِلَّا شِفَاؤُكَ، شِفَاءً لَا يُغَادِرُ سَقَمًا",
            transliteration = "Allahumma Rabban-nas, adhhibil-ba's, ishfi wa Antash-Shafi, la shifa'a illa shifa'uk, shifa'an la yughadiru saqama.",
            translation = "O Allah, Lord of mankind, remove the affliction and heal; You are the Healer, there is no healing except Your healing - a healing that leaves behind no ailment.",
            source = "Sahih al-Bukhari 5743",
            benefit = "The Prophet (pbuh) placed his hand on the sick and recited this for complete recovery and peace of mind.",
            category = MoodCategory.HEALING,
            recommendedCount = 3,
            relatedAllahName = "Al-Jabbar (The Restorer)"
        ),
        Dua(
            id = "dua_rizq_1",
            title = "Dua of Musa (AS) in Desperate Need of Goodness",
            arabic = "رَبِّ إِنِّي لِمَا أَنْزَلْتَ إِلَيَّ مِنْ خَيْرٍ فَقِيرٌ",
            transliteration = "Rabbi inni lima anzalta ilayya min khayrin faqeer.",
            translation = "My Lord, truly I am in need of whatever good You would send down to me.",
            source = "Surah Al-Qasas 28:24",
            benefit = "After reciting this, Musa (AS) was blessed with shelter, honest work, food, safety, and a pious spouse.",
            category = MoodCategory.RIZQ,
            recommendedCount = 7,
            relatedAllahName = "Ar-Razzaq (The Provider)"
        ),
        Dua(
            id = "dua_rizq_2",
            title = "Dua for Halal Provision & Freedom from Debt",
            arabic = "اللَّهُمَّ اكْفِنِي بِحَلَالِكَ عَنْ حَرَامِكَ، وَأَغْنِنِي بِفَضْلِكَ عَمَّنْ سِوَاكَ",
            transliteration = "Allahummak-fini bi-halalika 'an haramik, wa aghnini bi-fadlika 'amman siwak.",
            translation = "O Allah, suffice me with what is lawful against what is prohibited, and enrich me with Your bounty from having need of any besides You.",
            source = "Jami` at-Tirmidhi 3563 (Hasan)",
            benefit = "Ali (RA) taught this to pay off debts even as large as a mountain through divine barakah.",
            category = MoodCategory.RIZQ,
            recommendedCount = 3,
            relatedAllahName = "Al-Mughni (The Enricher)"
        ),
        Dua(
            id = "dua_family_1",
            title = "Quranic Dua for Parents (Surah Al-Isra)",
            arabic = "رَبِّ ارْحَمْهُمَا كَمَا رَبَّيَانِي صَغِيرًا",
            transliteration = "Rabbir-hamhuma kama rabbayani sagheera.",
            translation = "My Lord, have mercy upon them as they brought me up [when I was] small.",
            source = "Surah Al-Isra 17:24",
            benefit = "A timeless expression of filial devotion and mercy that elevates parents' ranks in this life and the next.",
            category = MoodCategory.FAMILY,
            recommendedCount = 3,
            relatedAllahName = "Al-Barr (The Benefactor)"
        ),
        Dua(
            id = "dua_family_2",
            title = "Dua for Righteous Spouse & Joy of the Eyes",
            arabic = "رَبَّنَا هَبْ لَنَا مِنْ أَزْوَاجِنَا وَذُرِّيَّاتِنَا قُرَّةَ أَعْيُنٍ وَاجْعَلْنَا لِلْمُتَّقِينَ إِمَامًا",
            transliteration = "Rabbana hab lana min azwajina wa dhurriyyatina qurrata a'yunin waj'alna lil-muttaqina imama.",
            translation = "Our Lord, grant us from among our spouses and offspring comfort to our eyes and make us an example for the righteous.",
            source = "Surah Al-Furqan 25:74",
            benefit = "Cultivates deep love, mutual harmony, and pious generations in family life.",
            category = MoodCategory.FAMILY,
            recommendedCount = 1,
            relatedAllahName = "Al-Wadud (The Most Loving)"
        ),
        Dua(
            id = "dua_protection_1",
            title = "Dua for Complete Protection Against All Harm",
            arabic = "بِسْمِ اللَّهِ الَّذِي لَا يَضُرُّ مَعَ اسْمِهِ شَيْءٌ فِي الْأَرْضِ وَلَا فِي السَّمَاءِ وَهُوَ السَّمِيعُ الْعَلِيمُ",
            transliteration = "Bismillahi-lladhi la yadurru ma'as-mihi shay'un fil-ardi wa la fis-sama'i wa Huwas-Sami'ul-'Alim.",
            translation = "In the Name of Allah, with Whose Name nothing can cause harm in the earth nor in the heaven, and He is the All-Hearing, the All-Knowing.",
            source = "Sunan Abi Dawud 5088; Jami` at-Tirmidhi 3388",
            benefit = "The Prophet (pbuh) said whoever recites this three times in the morning and evening will not be harmed by anything.",
            category = MoodCategory.PROTECTION,
            recommendedCount = 3,
            relatedAllahName = "Al-Hafidh (The Preserver)"
        ),
        Dua(
            id = "dua_sleep_1",
            title = "Dua Before Sleeping (Surrender of the Soul)",
            arabic = "بِاسْمِكَ رَبِّي وَضَعْتُ جَنْبِي، وَبِكَ أَرْفَعُهُ، فَإِنْ أَمْسَكْتَ نَفْسِي فَارْحَمْهَا، وَإِنْ أَرْسَلْتَهَا فَاحْفَظْهَا بِمَا تَحْفَظُ بِهِ عِبَادَكَ الصَّالِحِينَ",
            transliteration = "Bismika Rabbi wada'tu janbi wa bika arfa'uh, fa in amsakta nafsi farhamha, wa in arsaltaha fahfazha bima tahfazu bihi 'ibadakas-salihin.",
            translation = "In Your name my Lord, I lie down, and in Your name I rise. If You take my soul, have mercy on it, and if You return it, protect it with that which You protect Your righteous servants.",
            source = "Sahih al-Bukhari 6320; Sahih Muslim 2714",
            benefit = "Ensures a deep, restful sleep wrapped in divine protection and peace.",
            category = MoodCategory.SLEEP,
            recommendedCount = 1,
            relatedAllahName = "As-Salam (The Source of Peace)"
        )
    )
}
