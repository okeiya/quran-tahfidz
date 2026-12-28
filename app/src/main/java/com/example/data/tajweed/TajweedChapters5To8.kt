package com.example.data.tajweed

internal val tajweedChapters5To8: List<TajweedChapter> = listOf(
    TajweedChapter(
        id = "bab_5",
        chapterNumber = 5,
        title = "Hukum Idgham & Hubungan Antar Huruf (Al-Alaqat)",
        summary = "Jenis peleburan antar huruf serta klasifikasi kedekatan makhraj dan sifat (shaghir, kabir, muthlaq).",
        subRules = listOf(
            TajweedSubRule(
                id = "idgham_mutamatsilain",
                title = "Idgham Mutamatsilain (Mitslain)",
                groupLabel = "Jenis Idgham",
                shortDescription = "Pertemuan dua huruf yang sama persis makhraj dan sifatnya (huruf pertama sukun, kedua berharakat).",
                readingGuide = "Leburkan huruf pertama sepenuhnya ke huruf kedua menjadi satu huruf bertasydid. Khusus huruf mim (مْ + م) tahan dengung 2 harakat; kecualikan huruf mad seperti وْ + و (tidak diidghamkan).",
                exampleArabicTajweed = "ٱضْرِب[d:1[ ب]ِّعَصَاكَ",
                exampleSurah = 26,
                exampleAyah = 63,
                highlightRule = TajweedRule.IDGHAM_NO_GHUNNAH
            ),
            TajweedSubRule(
                id = "idgham_mutajanisain",
                title = "Idgham Mutajanisain",
                groupLabel = "Jenis Idgham",
                shortDescription = "Pertemuan dua huruf yang sama makhrajnya namun berbeda sifatnya (contoh: تْ + د، دْ + ت، ذْ + ظ، بْ + م).",
                readingGuide = "Masukkan huruf pertama ke huruf kedua dengan jelas. Contoh دْ + ت pada قَد تَّبَيَّنَ dibaca 'qattabayyana' tanpa memantulkan huruf dal.",
                exampleArabicTajweed = "قَ[d:1[د ت]َّبَيَّنَ ٱلرُّشْدُ",
                exampleSurah = 2,
                exampleAyah = 256,
                highlightRule = TajweedRule.IDGHAM_NO_GHUNNAH
            ),
            TajweedSubRule(
                id = "idgham_mutaqaribain",
                title = "Idgham Mutaqaribain",
                groupLabel = "Jenis Idgham",
                shortDescription = "Pertemuan dua huruf yang berdekatan makhraj dan sifatnya (contoh: لْ + ر، قْ + ك).",
                readingGuide = "Leburkan huruf pertama ke huruf kedua. Pada أَلَمْ نَخْلُقكُّم (قْ + ك), umumnya dibaca idgham kamil langsung ke huruf kaf bertasydid tanpa qalqalah pada qaf.",
                exampleArabicTajweed = "وَقُ[b:1[ل ر]َّبِّ زِدْنِى عِلْمًا",
                exampleSurah = 20,
                exampleAyah = 114,
                highlightRule = TajweedRule.IDGHAM_NO_GHUNNAH
            ),
            TajweedSubRule(
                id = "idgham_kamil",
                title = "Idgham Kamil (Sempurna)",
                groupLabel = "Jenis Idgham",
                shortDescription = "Huruf pertama hilang total baik zat huruf maupun sifatnya saat masuk ke huruf kedua.",
                readingGuide = "Langsung lafalkan huruf kedua dengan tasydid penuh (ditandai tanda tasydid di mushaf). Contoh pada idgham bilaghunnah, mutamatsilain, atau مِ[u[ن ر]َّبِّهِمْ.",
                exampleArabicTajweed = "مِ[u:1[ن ر]َّبِّهِمْ",
                exampleSurah = 2,
                exampleAyah = 5,
                highlightRule = TajweedRule.IDGHAM_NO_GHUNNAH
            ),
            TajweedSubRule(
                id = "idgham_naqish",
                title = "Idgham Naqish (Tidak Sempurna)",
                groupLabel = "Jenis Idgham",
                shortDescription = "Zat huruf pertama melebur, tetapi sifatnya masih tersisa (misalnya sifat ghunnah pada ي/و atau ithbaq pada ط).",
                readingGuide = "Saat bertemu بَسَطتَّ atau أَحَطتُ, mulai dengan pangkal lidah tebal (sifat ط) lalu langsung akhiri dengan bunyi ت tanpa qalqalah. Pada nun + ي/و, pertahankan sisa dengung 2 harakat.",
                exampleArabicTajweed = "لَئِنۢ بَسَ[d:1[طت]َّ إِلَىَّ يَدَكَ",
                exampleSurah = 5,
                exampleAyah = 28,
                highlightRule = TajweedRule.IDGHAM_NO_GHUNNAH
            ),
            TajweedSubRule(
                id = "alaqat_mutamatsilain",
                title = "Mutamatsilain (Shaghir, Kabir, Muthlaq)",
                groupLabel = "Klasifikasi Hubungan Huruf",
                shortDescription = "Dua huruf identik makhraj & sifat. Shaghir: pertama sukun kedua hidup; Kabir: keduanya hidup; Muthlaq: pertama hidup kedua sukun.",
                readingGuide = "Pada riwayat Hafs, yang wajib diidghamkan adalah Shaghir (seperti مْ+م). Kabir dan Muthlaq dibaca izhar (jelas), kecuali beberapa pengecualian riwayat seperti تَأْمَ[g[نَّ]ا (isymam/ikhtilas).",
                exampleArabicTajweed = "وَمَ[w:1[ن م]َّعَهُۥ",
                exampleSurah = 48,
                exampleAyah = 29,
                highlightRule = TajweedRule.IDGHAM
            ),
            TajweedSubRule(
                id = "alaqat_mutajanisain",
                title = "Mutajanisain (Shaghir, Kabir, Muthlaq)",
                groupLabel = "Klasifikasi Hubungan Huruf",
                shortDescription = "Dua huruf semakhraj tapi beda sifat. Shaghir (sukun+hidup), Kabir (hidup+hidup), Muthlaq (hidup+sukun).",
                readingGuide = "Idgham hanya terjadi pada kelompok Shaghir tertentu (د/ت، ط/ت، ذ/ظ، ث/ذ، ب/م pada ٱرْكَب مَّعَنَا). Kelompok Kabir dan Muthlaq wajib dibaca izhar jelas.",
                exampleArabicTajweed = "يَٰبُنَىَّ ٱرْكَ[d:1[ب م]َّعَنَا",
                exampleSurah = 11,
                exampleAyah = 42,
                highlightRule = TajweedRule.IDGHAM
            ),
            TajweedSubRule(
                id = "alaqat_mutaqaribain",
                title = "Mutaqaribain (Shaghir, Kabir, Muthlaq)",
                groupLabel = "Klasifikasi Hubungan Huruf",
                shortDescription = "Dua huruf berdekatan makhraj/sifatnya. Terbagi menjadi Shaghir, Kabir, dan Muthlaq menurut posisi harakatnya.",
                readingGuide = "Hanya kasus Shaghir tertentu yang diidghamkan (seperti لْ+ر، قْ+ك، lam syamsiyah, dan nun sukun ke huruf idgham). Kasus Kabir & Muthlaq tetap izhar.",
                exampleArabicTajweed = "أَلَمْ نَخْلُ[b:1[قك]ُّم",
                exampleSurah = 77,
                exampleAyah = 20,
                highlightRule = TajweedRule.IDGHAM_NO_GHUNNAH
            ),
            TajweedSubRule(
                id = "alaqat_mutabaidain",
                title = "Mutaba'idain (Shaghir, Kabir, Muthlaq)",
                groupLabel = "Klasifikasi Hubungan Huruf",
                shortDescription = "Dua huruf yang berjauhan makhraj dan sifatnya (contoh: huruf tenggorokan bertemu huruf bibir atau ujung lidah).",
                readingGuide = "Seluruh jenis Mutaba'idain (baik Shaghir, Kabir, maupun Muthlaq) wajib dibaca izhar (jelas) tanpa peleburan. Pada nun sukun bertemu huruf tenggorokan berlaku izhar halqi.",
                exampleArabicTajweed = "مِنْ خَوْفٍ",
                exampleSurah = 106,
                exampleAyah = 4,
                highlightRule = null
            )
        )
    ),
    TajweedChapter(
        id = "bab_6",
        chapterNumber = 6,
        title = "Tafkhim, Tarqiq, Alif Maddiyah, Lam Jalalah & Ra'",
        summary = "Aturan penebalan (tafkhim) dan penipisan (tarqiq) suara pada huruf isti'la, istifal, alif, lam jalalah, dan ra'.",
        subRules = listOf(
            TajweedSubRule(
                id = "tafkhim_istila",
                title = "Tafkhim (Huruf Isti'la)",
                groupLabel = "Tafkhim dan Tarqiq Umum",
                shortDescription = "7 huruf isti'la yang selalu dibaca tebal: خ ص ض غ ط ق ظ (خُصَّ ضَغْطٍ قِظْ).",
                readingGuide = "Angkat pangkal lidah ke langit-langit belakang dan penuhi rongga mulut dengan gema suara tebal (tidak perlu memonyongkan bibir untuk fathah).",
                exampleArabicTajweed = "ٱهْدِنَا ٱلصِّرَٰطَ ٱلْمُسْتَقِيمَ",
                exampleSurah = 1,
                exampleAyah = 6,
                highlightRule = null
            ),
            TajweedSubRule(
                id = "tarqiq_istifal",
                title = "Tarqiq (Huruf Istifal)",
                groupLabel = "Tafkhim dan Tarqiq Umum",
                shortDescription = "Seluruh huruf hijaiyah selain isti'la (kecuali Alif maddiyah, Lam jalalah, dan Ra' dalam kondisi tertentu).",
                readingGuide = "Turunkan pangkal lidah dan buka rongga mulut secara ringan agar suara mengalir tipis, terang, dan tidak terdengar berat.",
                exampleArabicTajweed = "بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ",
                exampleSurah = 1,
                exampleAyah = 1,
                highlightRule = null
            ),
            TajweedSubRule(
                id = "maratib_tafkhim",
                title = "Maratib Tafkhim (Tingkatan Tebal)",
                groupLabel = "Tafkhim dan Tarqiq Umum",
                shortDescription = "5 tingkat ketebalan huruf isti'la berurutan: (1) fathah+alif, (2) fathah, (3) dhammah, (4) sukun, (5) kasrah.",
                readingGuide = "Sesuaikan kadar gema suara tebal menurut harakatnya: paling tebal saat fathah diikuti alif (seperti قَالَ), paling ringan (namun tetap isti'la) saat kasrah (seperti قِيلَ).",
                exampleArabicTajweed = "وَقَالُوا ٱلْحَمْدُ لِلَّهِ",
                exampleSurah = 35,
                exampleAyah = 34,
                highlightRule = null
            ),
            TajweedSubRule(
                id = "alif_tafkhim",
                title = "Alif Tafkhim",
                groupLabel = "Hukum Alif Maddiyah",
                shortDescription = "Alif mad (ا) yang jatuh tepat setelah huruf tebal (huruf isti'la, Lam jalalah tafkhim, atau Ra' tafkhim).",
                readingGuide = "Tebalkan gema vokal 'aa' mengikuti huruf sebelumnya sambil menjaga pangkal lidah tetap terangkat sepanjang 2 harakat.",
                exampleArabicTajweed = "وَلَا ٱلضَّ[m:1[آ]لِّينَ",
                exampleSurah = 1,
                exampleAyah = 7,
                highlightRule = TajweedRule.MAD_LONG
            ),
            TajweedSubRule(
                id = "alif_tarqiq",
                title = "Alif Tarqiq",
                groupLabel = "Hukum Alif Maddiyah",
                shortDescription = "Alif mad (ا) yang jatuh tepat setelah huruf tipis (istifal atau Ra' tarqiq).",
                readingGuide = "Lafalkan vokal 'aa' secara tipis, bersih, dan tidak berat (hindari menyamakan dengan bunyi 'o').",
                exampleArabicTajweed = "إِيَّاكَ نَعْبُدُ وَإِيَّاكَ نَسْتَعِينُ",
                exampleSurah = 1,
                exampleAyah = 5,
                highlightRule = null
            ),
            TajweedSubRule(
                id = "lam_jalalah_tafkhim",
                title = "Lam Tafkhim (Taghlizh)",
                groupLabel = "Hukum Lam Jalalah",
                shortDescription = "Lam pada lafaz الله (Allah) yang didahului huruf berharakat fathah atau dhammah.",
                readingGuide = "Tebalkan bunyi lam dengan mengangkat pangkal lidah dan membulatkan resonansi mulut, seperti pada قُلْ هُوَ ٱللَّهُ.",
                exampleArabicTajweed = "قُلْ هُوَ ٱللَّهُ أَحَدٌ",
                exampleSurah = 112,
                exampleAyah = 1,
                highlightRule = null
            ),
            TajweedSubRule(
                id = "lam_jalalah_tarqiq",
                title = "Lam Tarqiq",
                groupLabel = "Hukum Lam Jalalah",
                shortDescription = "Lam pada lafaz الله yang didahului huruf berharakat kasrah (baik asli maupun kasrah 'aridh).",
                readingGuide = "Tipiskan bunyi lam seperti lam biasa tanpa mengangkat pangkal lidah, misalnya بِسْمِ ٱللَّهِ atau لِلَّهِ.",
                exampleArabicTajweed = "ٱلْحَمْدُ لِلَّهِ رَبِّ ٱلْعَٰلَمِينَ",
                exampleSurah = 1,
                exampleAyah = 2,
                highlightRule = null
            ),
            TajweedSubRule(
                id = "ra_tafkhim",
                title = "Ra' Tafkhim (Mufakhkhamah)",
                groupLabel = "Hukum Ra'",
                shortDescription = "Ra' berharakat fathah/dhammah, ra' sukun didahului fathah/dhammah, atau ra' sukun diikuti huruf isti'la dalam satu kata.",
                readingGuide = "Bunyikan ra' dengan tebal dan mantap dari punggung ujung lidah disertai sedikit pengangkatan pangkal lidah (hindari takrir/getaran berlebih).",
                exampleArabicTajweed = "تَبَّتْ يَدَآ أَبِى لَهَبٍ",
                exampleSurah = 111,
                exampleAyah = 1,
                highlightRule = null
            ),
            TajweedSubRule(
                id = "ra_tarqiq",
                title = "Ra' Tarqiq (Muraqqaqah)",
                groupLabel = "Hukum Ra'",
                shortDescription = "Ra' berharakat kasrah, ra' sukun didahului kasrah asli tanpa huruf isti'la setelahnya, atau ra' waqaf didahului ي sukun.",
                readingGuide = "Tipiskan bunyi ra' dengan merendahkan pangkal lidah dan menjaga ujung lidah rileks hanya satu getaran lembut (contoh: فِرْعَوْنَ).",
                exampleArabicTajweed = "فِى جِيدِهَا حَبْلٌ مِّن مَّسَدٍ",
                exampleSurah = 111,
                exampleAyah = 5,
                highlightRule = null
            ),
            TajweedSubRule(
                id = "ra_jawazul_wajhain",
                title = "Ra' Jawazul Wajhain",
                groupLabel = "Hukum Ra'",
                shortDescription = "Ra' sukun yang didahului kasrah asli dan diikuti huruf isti'la berharakat kasrah (contoh utama: فِرْقٍ pada QS. Asy-Syu'ara:63), atau waqaf pada مِصْرَ dan ٱلْقِطْرِ.",
                readingGuide = "Boleh dibaca tafkhim (tebal) maupun tarqiq (tipis). Pada كُلُّ فِرْقٍ ketika washal, tarqiq sedikit lebih utama karena huruf ق berharakat kasrah.",
                exampleArabicTajweed = "فَكَانَ كُلُّ فِرْقٍ كَٱلطَّوْدِ ٱلْعَظِيمِ",
                exampleSurah = 26,
                exampleAyah = 63,
                highlightRule = null
            )
        )
    ),
    TajweedChapter(
        id = "bab_7",
        chapterNumber = 7,
        title = "Hukum Qalqalah",
        summary = "Pantulan suara pada 5 huruf qalqalah: ق ط ب ج د (قُطْبُ جَدٍّ) ketika sukun.",
        subRules = listOf(
            TajweedSubRule(
                id = "qalqalah_shughra",
                title = "Qalqalah Shughra (Kecil)",
                shortDescription = "Huruf ق ط ب ج د berharakat sukun asli di tengah kata atau di tengah bacaan yang bersambung.",
                readingGuide = "Pantulkan dengan cepat dan ringan tanpa menghentikan aliran bacaan menuju huruf berikutnya. Jangan ditambah vokal 'e/a' terlalu jelas.",
                exampleArabicTajweed = "يَ[q:1[دْ]خُلُونَ فِى دِينِ ٱللَّهِ أَفْوَاجًا",
                exampleSurah = 110,
                exampleAyah = 2,
                highlightRule = TajweedRule.QALQALAH
            ),
            TajweedSubRule(
                id = "qalqalah_kubra",
                title = "Qalqalah Kubra (Besar)",
                shortDescription = "Huruf ق ط ب ج د berada di akhir kata dan dibaca sukun karena waqaf (berhenti), tanpa tasydid.",
                readingGuide = "Hentikan bacaan lalu pantulkan suara lebih jelas dan kuat dibanding qalqalah shughra (tanpa jeda setelah makhraj menyentuh).",
                exampleArabicTajweed = "قُلْ هُوَ ٱللَّهُ أَحَ[q:1[دٌ]",
                exampleSurah = 112,
                exampleAyah = 1,
                highlightRule = TajweedRule.QALQALAH
            ),
            TajweedSubRule(
                id = "qalqalah_akbar",
                title = "Qalqalah Akbar (Paling Besar)",
                shortDescription = "Huruf ق ط ب ج د yang bertasydid di akhir ayat/bacaan dan dihentikan (waqaf), seperti وَتَبَّ atau ٱلْحَقُّ.",
                readingGuide = "Tahan sejenak penekanan tasydid pada makhraj huruf tersebut, baru lepaskan dengan pantulan suara paling mantap dan jelas.",
                exampleArabicTajweed = "تَبَّتْ يَدَآ أَبِى لَهَبٍ وَتَ[q:1[بَّ]",
                exampleSurah = 111,
                exampleAyah = 1,
                highlightRule = TajweedRule.QALQALAH
            )
        )
    ),
    TajweedChapter(
        id = "bab_8",
        chapterNumber = 8,
        title = "Hukum Mad",
        summary = "Seluruh kaidah pemanjangan vokal: Mad Thabi'i, Mad Far'i sebab hamzah, sebab sukun, dan cabang lainnya.",
        subRules = listOf(
            // Mad Thabi'i
            TajweedSubRule(
                id = "mad_thabii_kilmi",
                title = "Mad Thabi'i Kilmi",
                groupLabel = "Mad Thabi'i (Mad Ashli)",
                shortDescription = "Huruf mad (ا setelah fathah, وْ setelah dhammah, يْ setelah kasrah) dalam kata tanpa sebab hamzah atau sukun.",
                readingGuide = "Panjangkan bacaan tepat 2 harakat (1 alif) dengan tempo stabil, tidak terlalu pendek maupun terseret.",
                exampleArabicTajweed = "نُ[n:1[و]حِ[n:2[ي]هَ[n:3[ا]ٓ",
                exampleSurah = 11,
                exampleAyah = 49,
                highlightRule = TajweedRule.MAD_NORMAL
            ),
            TajweedSubRule(
                id = "mad_thabii_harfi",
                title = "Mad Thabi'i Harfi",
                groupLabel = "Mad Thabi'i (Mad Ashli)",
                shortDescription = "Huruf fawatihus suwar yang ejaannya terdiri dari 2 huruf: ح ي ط هـ ر (حَيٌّ طَهُرَ).",
                readingGuide = "Lafalkan setiap huruf dengan panjang tepat 2 harakat (contoh: طٰهٰ dibaca 'Thaa-Haa', bukan 'Thoh').",
                exampleArabicTajweed = "طَ[n:1[ٰ]هَ[n:2[ٰ]",
                exampleSurah = 20,
                exampleAyah = 1,
                highlightRule = TajweedRule.MAD_NORMAL
            ),
            // Mad Far'i — Sebab Hamzah
            TajweedSubRule(
                id = "mad_wajib_muttashil",
                title = "Mad Wajib Muttashil",
                groupLabel = "Mad Far'i — Sebab Hamzah",
                shortDescription = "Huruf mad bertemu hamzah (ء) dalam satu kata yang sama.",
                readingGuide = "Wajib dipanjangkan 4 sampai 5 harakat saat washal (boleh 6 harakat bila hamzah berada di ujung kata saat waqaf).",
                exampleArabicTajweed = "إِذَا جَ[o:1[آ]ءَ نَصْرُ ٱللَّهِ وَٱلْفَتْحُ",
                exampleSurah = 110,
                exampleAyah = 1,
                highlightRule = TajweedRule.MAD_LONG
            ),
            TajweedSubRule(
                id = "mad_jaiz_munfashil",
                title = "Mad Jaiz Munfashil",
                groupLabel = "Mad Far'i — Sebab Hamzah",
                shortDescription = "Huruf mad di akhir kata bertemu hamzah (ء) di awal kata berikutnya.",
                readingGuide = "Panjangkan secara konsisten 4 atau 5 harakat (menurut jalur Syatibiyyah riwayat Hafs yang paling umum). Jangan mencampur panjang 2 dan 4 harakat dalam satu bacaan.",
                exampleArabicTajweed = "إِنَّ[o:1[آ] أَعْطَيْنَٰكَ ٱلْكَوْثَرَ",
                exampleSurah = 108,
                exampleAyah = 1,
                highlightRule = TajweedRule.MAD_LONG
            ),
            TajweedSubRule(
                id = "mad_shilah_thawilah",
                title = "Mad Shilah Thawilah",
                groupLabel = "Mad Far'i — Sebab Hamzah",
                shortDescription = "Ha' dhamir (ـه / ـهِ) yang diapit huruf hidup lalu bertemu hamzah (ء) di awal kata berikutnya.",
                readingGuide = "Panjangkan bunyi 'huu/hii' sepanjang 4 atau 5 harakat sama dengan kadar Mad Jaiz Munfashil pilihan Anda.",
                exampleArabicTajweed = "يَحْسَبُ أَنَّ مَالَهُ[o:1[ۥٓ] أَخْلَدَهُۥ",
                exampleSurah = 104,
                exampleAyah = 3,
                highlightRule = TajweedRule.MAD_LONG
            ),
            TajweedSubRule(
                id = "mad_badal",
                title = "Mad Badal",
                groupLabel = "Mad Far'i — Sebab Hamzah",
                shortDescription = "Huruf hamzah mendahului huruf mad dalam satu kata (contoh: آمَنُوا، إِيمَانًا، أُوتُوا).",
                readingGuide = "Pada riwayat Hafs, panjangkan tepat 2 harakat seperti Mad Thabi'i (kecuali bila bertemu sebab mad lain yang lebih kuat).",
                exampleArabicTajweed = "ٱلَّذِىٓ أَطْعَمَهُم مِّن جُوعٍ وَءَ[n:1[ا]مَنَهُم",
                exampleSurah = 106,
                exampleAyah = 4,
                highlightRule = TajweedRule.MAD_NORMAL
            ),
            // Mad Far'i — Sebab Sukun
            TajweedSubRule(
                id = "mad_aridh_lissukun",
                title = "Mad 'Aridh Lissukun",
                groupLabel = "Mad Far'i — Sebab Sukun",
                shortDescription = "Huruf mad diikuti huruf hidup yang disukunkan karena berhenti (waqaf) di akhir bacaan.",
                readingGuide = "Pilih panjang 2, 4, atau 6 harakat secara konsisten selama satu sesi tilawah (4 harakat adalah pilihan paling seimbang).",
                exampleArabicTajweed = "ٱلْحَمْدُ لِلَّهِ رَبِّ ٱلْعَٰلَمِ[p:1[ي]نَ",
                exampleSurah = 1,
                exampleAyah = 2,
                highlightRule = TajweedRule.MAD_LONG
            ),
            TajweedSubRule(
                id = "mad_lin",
                title = "Mad Lin (Layyin)",
                groupLabel = "Mad Far'i — Sebab Sukun",
                shortDescription = "Huruf وْ atau يْ didahului fathah, lalu huruf setelahnya disukunkan karena waqaf (seperti قُرَيْشٍ، خَوْفٍ).",
                readingGuide = "Lunakkan pengucapan 'ai/au' lalu panjangkan 2, 4, atau 6 harakat saat berhenti (usahakan tidak lebih panjang dari Mad 'Aridh pilihan Anda).",
                exampleArabicTajweed = "لِإِيلَٰفِ قُرَ[p:1[ي]ْشٍ",
                exampleSurah = 106,
                exampleAyah = 1,
                highlightRule = TajweedRule.MAD_LONG
            ),
            TajweedSubRule(
                id = "mad_lazim_kilmi_mutsaqqal",
                title = "Mad Lazim Kilmi Mutsaqqal",
                groupLabel = "Mad Far'i — Sebab Sukun",
                shortDescription = "Huruf mad bertemu huruf bertasydid dalam satu kata (contoh: ٱلضَّآلِّينَ، ٱلْحَآقَّةُ).",
                readingGuide = "Wajib dipanjangkan penuh 6 harakat lalu tekan masuk ke huruf bertasydid dengan jelas (tanpa menyisakan hamzah atau jeda).",
                exampleArabicTajweed = "وَلَا ٱلضَّ[m:1[آ]لِّينَ",
                exampleSurah = 1,
                exampleAyah = 7,
                highlightRule = TajweedRule.MAD_LONG
            ),
            TajweedSubRule(
                id = "mad_lazim_kilmi_mukhaffaf",
                title = "Mad Lazim Kilmi Mukhaffaf",
                groupLabel = "Mad Far'i — Sebab Sukun",
                shortDescription = "Huruf mad bertemu huruf sukun asli tanpa tasydid dalam satu kata. Hanya ada satu kata di Al-Quran: آٰلْـَٔـٰنَ.",
                readingGuide = "Panjangkan penuh 6 harakat lalu mendarat halus pada huruf lam sukun (tanpa tasydid maupun jeda).",
                exampleArabicTajweed = "ءَ[m:1[آ]لْـَٔـٰنَ وَقَدْ كُنتُم بِهِۦ تَسْتَعْجِلُونَ",
                exampleSurah = 10,
                exampleAyah = 51,
                highlightRule = TajweedRule.MAD_LONG
            ),
            TajweedSubRule(
                id = "mad_lazim_harfi_mutsaqqal",
                title = "Mad Lazim Harfi Mutsaqqal",
                groupLabel = "Mad Far'i — Sebab Sukun",
                shortDescription = "Huruf fawatihus suwar (ن ق ص ع س ل ك م) yang akhir ejaannya diidghamkan ke huruf sesudahnya (seperti لَامْ + مِيمْ pada الم).",
                readingGuide = "Panjangkan 6 harakat lalu leburkan mim dengan dengung 2 harakat (pada الم: Alif—Laaam-mm-Miiim).",
                exampleArabicTajweed = "ال[m:1[ٓ]م[m:2[ٓ]",
                exampleSurah = 2,
                exampleAyah = 1,
                highlightRule = TajweedRule.MAD_LONG
            ),
            TajweedSubRule(
                id = "mad_lazim_harfi_mukhaffaf",
                title = "Mad Lazim Harfi Mukhaffaf",
                groupLabel = "Mad Far'i — Sebab Sukun",
                shortDescription = "Huruf fawatihus suwar 3 huruf yang akhir ejaannya sukun dan tidak diidghamkan ke huruf berikutnya (contoh: قٓ، نٓ، صٓ).",
                readingGuide = "Panjangkan penuh 6 harakat dan akhiri pada konsonan sukun secara bersih. Khusus huruf ع boleh 4 atau 6 harakat.",
                exampleArabicTajweed = "ص[m:1[ٓ] ۚ وَٱلْقُرْءَانِ ذِى ٱلذِّكْرِ",
                exampleSurah = 38,
                exampleAyah = 1,
                highlightRule = TajweedRule.MAD_LONG
            ),
            TajweedSubRule(
                id = "mad_farq",
                title = "Mad Farq",
                groupLabel = "Mad Far'i — Sebab Sukun",
                shortDescription = "Pertemuan hamzah istifham (tanya) dengan hamzah wasl pada alif lam ta'rif (3 kata: آٰلذَّكَرَيْنِ، آٰللَّهُ، آٰلْـَٔـٰنَ).",
                readingGuide = "Panjangkan 6 harakat (ibdal) untuk membedakan kalimat tanya dari kalimat berita, atau baca tashil (melunakkan hamzah kedua) tanpa mad panjang.",
                exampleArabicTajweed = "قُلْ ءَ[m:1[آ]للَّهُ أَذِنَ لَكُمْ",
                exampleSurah = 10,
                exampleAyah = 59,
                highlightRule = TajweedRule.MAD_LONG
            ),
            // Mad Cabang Lainnya
            TajweedSubRule(
                id = "mad_iwadh",
                title = "Mad 'Iwadh",
                groupLabel = "Mad Cabang Lainnya",
                shortDescription = "Fathatain (ـً) di akhir kalimat saat berhenti (waqaf), kecuali pada huruf ta' marbuthah (ـةً).",
                readingGuide = "Hilangkan bunyi 'n' dan ganti menjadi vokal panjang 'aa' tepat 2 harakat (contoh: أَفْوَاجًا dibaca 'afwaajaa').",
                exampleArabicTajweed = "وَٱلْعَٰدِيَٰتِ ضَبْح[n:1[ًا]",
                exampleSurah = 100,
                exampleAyah = 1,
                highlightRule = TajweedRule.MAD_NORMAL
            ),
            TajweedSubRule(
                id = "mad_shilah_qashirah",
                title = "Mad Shilah Qashirah",
                groupLabel = "Mad Cabang Lainnya",
                shortDescription = "Ha' dhamir (ـه / ـهِ) yang diapit huruf hidup dan tidak bertemu hamzah sesudahnya.",
                readingGuide = "Panjangkan tepat 2 harakat saat washal (jika berhenti, ha' menjadi sukun tanpa mad). Kecualikan يَرْضَهُ pada Az-Zumar:7.",
                exampleArabicTajweed = "إِنَّهُ[n:1[ۥ] كَانَ تَوَّابًا",
                exampleSurah = 110,
                exampleAyah = 3,
                highlightRule = TajweedRule.MAD_NORMAL
            ),
            TajweedSubRule(
                id = "mad_tamkin",
                title = "Mad Tamkin",
                groupLabel = "Mad Cabang Lainnya",
                shortDescription = "Pertemuan dua huruf ي berturutan (pertama kasrah bertasydid, kedua sukun seperti حُيِّيْتُم) atau ya' mad bertemu ya' hidup.",
                readingGuide = "Mantapkan penekanan tasydid pada ya' pertama, lalu panjangkan 2 harakat tanpa melebur keduanya menjadi satu.",
                exampleArabicTajweed = "وَإِذَا حُيِّ[n:1[ي]تُم بِتَحِيَّةٍ",
                exampleSurah = 4,
                exampleAyah = 86,
                highlightRule = TajweedRule.MAD_NORMAL
            ),
            TajweedSubRule(
                id = "mad_tazhim",
                title = "Mad Ta'zhim",
                groupLabel = "Mad Cabang Lainnya",
                shortDescription = "Mad pada kalimat tauhid لَا إِلَٰهَ إِلَّا ٱللَّهُ untuk mengagungkan makna peniadaan selain Allah.",
                readingGuide = "Dalam riwayat Hafs jalur Syatibiyyah dibaca 4–5 harakat sebagaimana Mad Jaiz Munfashil (tidak dikhususkan terpisah dari qashr/tawassuth).",
                exampleArabicTajweed = "فَٱعْلَمْ أَنَّهُۥ لَ[o:1[آ] إِلَٰهَ إِلَّا ٱللَّهُ",
                exampleSurah = 47,
                exampleAyah = 19,
                highlightRule = TajweedRule.MAD_LONG
            ),
            TajweedSubRule(
                id = "mad_tabriah",
                title = "Mad Tabri'ah",
                groupLabel = "Mad Cabang Lainnya",
                shortDescription = "Mad pada lafaz لَا penafian (peniadaan jenis) seperti لَا رَيْبَ فِيهِ.",
                readingGuide = "Pada riwayat Hafs dibaca tepat 2 harakat layaknya Mad Thabi'i (istilah pemanjangan 4 harakat khusus berasal dari riwayat selain Hafs).",
                exampleArabicTajweed = "ذَٰلِكَ ٱلْكِتَٰبُ لَ[n:1[ا] رَيْبَ ۛ فِيهِ",
                exampleSurah = 2,
                exampleAyah = 2,
                highlightRule = TajweedRule.MAD_NORMAL
            )
        )
    )
)
