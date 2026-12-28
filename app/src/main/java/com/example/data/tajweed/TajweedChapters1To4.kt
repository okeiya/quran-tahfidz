package com.example.data.tajweed

internal val tajweedChapters1To4: List<TajweedChapter> = listOf(
    TajweedChapter(
        id = "bab_1",
        chapterNumber = 1,
        title = "Hukum Nun Sukun (Mati) dan Tanwin",
        summary = "Enam hukum bacaan saat nun sukun (نْ) atau tanwin (ـً ـٍ ـٌ) bertemu huruf hijaiyah.",
        subRules = listOf(
            TajweedSubRule(
                id = "izhar_halqi",
                title = "Izhar Halqi",
                shortDescription = "Nun sukun atau tanwin bertemu huruf tenggorokan: ء هـ ع ح غ خ.",
                readingGuide = "Baca bunyi 'n' dengan jelas, terang, dan singkat tanpa dengung maupun jeda (tidak dipanjangkan).",
                exampleArabicTajweed = "وَمِنْ شَرِّ غَاسِقٍ إِذَا وَقَبَ",
                exampleSurah = 113,
                exampleAyah = 3,
                highlightRule = null
            ),
            TajweedSubRule(
                id = "idgham_bighunnah",
                title = "Idgham Bighunnah (Ma'al Ghunnah)",
                shortDescription = "Nun sukun atau tanwin bertemu salah satu huruf ي ن م و di lain kata.",
                readingGuide = "Leburkan bunyi nun/tanwin ke huruf berikutnya sambil menahan dengung di pangkal hidung selama 2 harakat.",
                exampleArabicTajweed = "فَم[a:1[َن ي]َعْمَلْ مِثْقَالَ ذَرَّةٍ خَيْر[a:2[ًا ي]َرَهُۥ",
                exampleSurah = 99,
                exampleAyah = 7,
                highlightRule = TajweedRule.IDGHAM
            ),
            TajweedSubRule(
                id = "idgham_bilaghunnah",
                title = "Idgham Bilaghunnah (Bighairi Ghunnah)",
                shortDescription = "Nun sukun atau tanwin bertemu huruf ل atau ر.",
                readingGuide = "Masukkan bunyi nun/tanwin secara penuh ke huruf lam atau ra bertasydid tanpa dengung sedikit pun.",
                exampleArabicTajweed = "وَيْل[u:1[ٌ ل]ِّكُلِّ هُمَزَة[u:2[ٍ ل]ُّمَزَةٍ",
                exampleSurah = 104,
                exampleAyah = 1,
                highlightRule = TajweedRule.IDGHAM_NO_GHUNNAH
            ),
            TajweedSubRule(
                id = "iqlab",
                title = "Iqlab",
                shortDescription = "Nun sukun atau tanwin bertemu huruf ب.",
                readingGuide = "Ubah bunyi nun/tanwin menjadi mim samar dengan bibir dirapatkan ringan (tanpa ditekan kuat), tahan dengung 2 harakat.",
                exampleArabicTajweed = "م[i:1[ِنۢ ب]َعْدِ مَا جَآءَتْهُمُ",
                exampleSurah = 98,
                exampleAyah = 4,
                highlightRule = TajweedRule.IQLAB
            ),
            TajweedSubRule(
                id = "ikhfa_haqiqi",
                title = "Ikhfa Haqiqi",
                shortDescription = "Nun sukun atau tanwin bertemu 15 huruf ikhfa (ت ث ج د ذ ز س ش ص ض ط ظ ف ق ك).",
                readingGuide = "Samarkan bunyi nun antara izhar dan idgham dengan dengung 2 harakat. Arahkan ujung lidah mendekati makhraj huruf berikutnya; dengung menebal jika bertemu huruf isti'la (ص ض ط ظ ق).",
                exampleArabicTajweed = "م[f:1[ِن ش]َرِّ ٱلْوَسْوَاسِ",
                exampleSurah = 114,
                exampleAyah = 4,
                highlightRule = TajweedRule.IKHFA
            ),
            TajweedSubRule(
                id = "izhar_muthlaq",
                title = "Izhar Muthlaq (Izhar Wajib)",
                shortDescription = "Nun sukun bertemu huruf ي atau و dalam satu kata yang sama (4 kata di Al-Quran: الدنيا، بنيان، قنوان، صنوان).",
                readingGuide = "Wajib dibaca jelas tanpa dilebur dan tanpa dengung agar tidak mengubah makna kata menjadi serupa kata lain.",
                exampleArabicTajweed = "بَلْ تُؤْثِرُونَ ٱلْحَيَوٰةَ ٱلدُّنْيَا",
                exampleSurah = 87,
                exampleAyah = 16,
                highlightRule = null
            )
        )
    ),
    TajweedChapter(
        id = "bab_2",
        chapterNumber = 2,
        title = "Hukum Mim Sukun (Mati)",
        summary = "Tiga hukum bacaan ketika mim sukun (مْ) bertemu huruf hijaiyah.",
        subRules = listOf(
            TajweedSubRule(
                id = "ikhfa_syafawi",
                title = "Ikhfa Syafawi",
                shortDescription = "Mim sukun (مْ) bertemu huruf ب di lain kata.",
                readingGuide = "Samarkan bunyi mim dengan bibir menyentuh ringan tanpa tekanan berlebihan, lalu tahan dengung selama 2 harakat.",
                exampleArabicTajweed = "تَرْمِيهِ[c:1[م ب]ِحِجَارَةٍ",
                exampleSurah = 105,
                exampleAyah = 4,
                highlightRule = TajweedRule.IKHFA
            ),
            TajweedSubRule(
                id = "idgham_mimi",
                title = "Idgham Mimi (Mutamatsilain / Mitslain)",
                shortDescription = "Mim sukun (مْ) bertemu huruf م berharakat.",
                readingGuide = "Leburkan mim pertama ke mim kedua sehingga menjadi satu mim bertasydid dengan dengung penuh 2 harakat.",
                exampleArabicTajweed = "وَآتَاهُ[w:1[م م]ِّن كُلِّ",
                exampleSurah = 106,
                exampleAyah = 4,
                highlightRule = TajweedRule.IDGHAM
            ),
            TajweedSubRule(
                id = "izhar_syafawi",
                title = "Izhar Syafawi",
                shortDescription = "Mim sukun (مْ) bertemu selain huruf م dan ب (26 huruf).",
                readingGuide = "Baca mim dengan jelas dan cepat sambil merapatkan kedua bibir sempurna. Hati-hati jangan mendengung terutama sebelum huruf و dan ف.",
                exampleArabicTajweed = "أَلَمْ تَرَ كَيْفَ فَعَلَ رَبُّكَ",
                exampleSurah = 105,
                exampleAyah = 1,
                highlightRule = null
            )
        )
    ),
    TajweedChapter(
        id = "bab_3",
        chapterNumber = 3,
        title = "Hukum Nun & Mim Tasydid dan Ghunnah",
        summary = "Kadar dengung (ghunnah) pada nun/mim bertasydid serta tingkatan dan sifatnya.",
        subRules = listOf(
            TajweedSubRule(
                id = "ghunnah_musyaddadah",
                title = "Ghunnah Musyaddadah (Wajibul Ghunnah)",
                shortDescription = "Huruf نّ atau مّ yang berharakat tasydid di tengah maupun akhir kata.",
                readingGuide = "Tekan suara di pangkal hidung (khaisyum) dengan dengung sempurna sekitar 2 harakat sebelum berpindah ke harakat huruf tersebut.",
                exampleArabicTajweed = "إِ[g:1[نَّ]آ أَعْطَيْنَٰكَ ٱلْكَوْثَرَ",
                exampleSurah = 108,
                exampleAyah = 1,
                highlightRule = TajweedRule.GHUNNAH
            ),
            TajweedSubRule(
                id = "maratib_akmal",
                title = "Akmal (Paling Sempurna)",
                groupLabel = "Maratibul Ghunnah",
                shortDescription = "Tingkatan dengung tertinggi: terdapat pada nun/mim bertasydid serta idgham kamil bighunnah.",
                readingGuide = "Tahan dengung paling mantap, jelas, dan penuh dari rongga hidung selama 2 harakat tanpa tergesa.",
                exampleArabicTajweed = "قُلْ أَعُوذُ بِرَبِّ ٱل[g:1[نَّ]اسِ",
                exampleSurah = 114,
                exampleAyah = 1,
                highlightRule = TajweedRule.GHUNNAH
            ),
            TajweedSubRule(
                id = "maratib_kamilah",
                title = "Kamilah (Sempurna)",
                groupLabel = "Maratibul Ghunnah",
                shortDescription = "Tingkatan kedua: terjadi pada ikhfa haqiqi, ikhfa syafawi, iqlab, dan idgham naqish bighunnah.",
                readingGuide = "Tahan dengung 2 harakat secara jelas, sedikit lebih ringan dibandingkan tasydid penuh, dan tetap berkesinambungan ke huruf berikutnya.",
                exampleArabicTajweed = "أَ[f:1[نتُ]مْ عَٰبِدُونَ",
                exampleSurah = 109,
                exampleAyah = 3,
                highlightRule = TajweedRule.IKHFA
            ),
            TajweedSubRule(
                id = "maratib_naqishah",
                title = "Naqishah (Kurang Sempurna)",
                groupLabel = "Maratibul Ghunnah",
                shortDescription = "Tingkatan ketiga: terjadi pada nun sukun atau mim sukun yang dibaca izhar.",
                readingGuide = "Tidak perlu ditahan 2 harakat; cukup bunyikan kadar dengung alami singkat saat makhraj lidah/bibir menutup lalu segera lepas.",
                exampleArabicTajweed = "لَمْ يَلِدْ وَلَمْ يُولَدْ",
                exampleSurah = 112,
                exampleAyah = 3,
                highlightRule = null
            ),
            TajweedSubRule(
                id = "maratib_anqash",
                title = "Anqash (Paling Ringan)",
                groupLabel = "Maratibul Ghunnah",
                shortDescription = "Tingkatan keempat: terjadi pada huruf nun atau mim yang berharakat hidup (fathah, kasrah, dhammah).",
                readingGuide = "Lafalkan huruf secara wajar dan cepat; hanya tersisa resonansi alami hidung yang sangat tipis tanpa panjangan dengung.",
                exampleArabicTajweed = "مَلِكِ ٱل[g:1[نَّ]اسِ",
                exampleSurah = 114,
                exampleAyah = 2,
                highlightRule = TajweedRule.GHUNNAH
            ),
            TajweedSubRule(
                id = "ghunnah_ikhfa_haqiqi",
                title = "Ghunnah Ikhfa Haqiqi",
                groupLabel = "Sifat Ghunnah",
                shortDescription = "Dengung yang menyertai penyamaran nun sukun/tanwin sebelum 15 huruf ikhfa.",
                readingGuide = "Jaga suara tetap mengalir 2 harakat di rongga hidung sementara posisi lidah bersiap menuju huruf setelahnya.",
                exampleArabicTajweed = "م[f:1[ِن ط]ِينٍ",
                exampleSurah = 38,
                exampleAyah = 71,
                highlightRule = TajweedRule.IKHFA
            ),
            TajweedSubRule(
                id = "ghunnah_tafkhim",
                title = "Ghunnah Tafkhim (Tebal)",
                groupLabel = "Sifat Ghunnah",
                shortDescription = "Dengung menjadi tebal ketika nun sukun/tanwin diikhfa'kan sebelum huruf isti'la (ص ض ط ظ ق).",
                readingGuide = "Angkat pangkal lidah ke langit-langit atas saat mendengung agar bunyi ghunnah terasa penuh dan bulat (mengikuti ketebalan huruf berikutnya).",
                exampleArabicTajweed = "فَم[f:1[َن ص]َلَّىٰ",
                exampleSurah = 87,
                exampleAyah = 15,
                highlightRule = TajweedRule.IKHFA
            ),
            TajweedSubRule(
                id = "ghunnah_tarqiq",
                title = "Ghunnah Tarqiq / Tariq (Tipis)",
                groupLabel = "Sifat Ghunnah",
                shortDescription = "Dengung menjadi tipis ketika nun sukun/tanwin diikhfa'kan sebelum huruf istifal selain isti'la (ت ث ج د ذ ز س ش ف ك).",
                readingGuide = "Rendahkan pangkal lidah dan jaga rongga mulut tetap rileks agar bunyi dengung terdengar ringan, lembut, dan tipis.",
                exampleArabicTajweed = "م[f:1[ِن ت]َحْتِهَا",
                exampleSurah = 98,
                exampleAyah = 8,
                highlightRule = TajweedRule.IKHFA
            )
        )
    ),
    TajweedChapter(
        id = "bab_4",
        chapterNumber = 4,
        title = "Hukum Alif Lam (Lam Ta'rif) & Lam Sukun Lainnya",
        summary = "Aturan kejelasan (izhar) dan peleburan (idgham) pada huruf lam sukun di berbagai jenis kata.",
        subRules = listOf(
            TajweedSubRule(
                id = "izhar_qamariyah",
                title = "Izhar Qamariyah (Alif Lam Qamariyah)",
                shortDescription = "Alif lam ta'rif (ال) bertemu 14 huruf qamariyah (أ ب غ ح ج ك و خ ف ع ق ي م هـ).",
                readingGuide = "Lafalkan huruf lam sukun secara jelas dan ringan tanpa tasydid atau dengung sebelum masuk ke huruf berikutnya.",
                exampleArabicTajweed = "قُلْ أَعُوذُ بِرَبِّ ٱلْفَلَقِ",
                exampleSurah = 113,
                exampleAyah = 1,
                highlightRule = null
            ),
            TajweedSubRule(
                id = "idgham_syamsiyah",
                title = "Idgham Syamsiyah (Alif Lam Syamsiyah)",
                shortDescription = "Alif lam ta'rif (ال) bertemu 14 huruf syamsiyah (ت ث د ذ ر ز س ش ص ض ط ظ ل ن).",
                readingGuide = "Abaikan bunyi lam (diam) dan langsung leburkan ke huruf berikutnya yang bertasydid. Bila hurufnya ن bertasydid, tahan dengung 2 harakat.",
                exampleArabicTajweed = "وَٱ[l[ل]شَّمْسِ وَضُحَىٰهَا",
                exampleSurah = 91,
                exampleAyah = 1,
                highlightRule = TajweedRule.SILENT
            ),
            TajweedSubRule(
                id = "lam_fiil",
                title = "Lam Fi'il (Izhar dan Idgham)",
                shortDescription = "Lam sukun yang terdapat di tengah atau akhir kata kerja (fi'il).",
                readingGuide = "Baca idgham bila diikuti huruf ل atau ر (contoh: قُل رَّبِّ). Baca izhar (jelas) bila diikuti huruf lainnya (contoh: قُلْ هُوَ). Pastikan ujung lidah tidak memantul.",
                exampleArabicTajweed = "قُلْ هُوَ ٱللَّهُ أَحَدٌ",
                exampleSurah = 112,
                exampleAyah = 1,
                highlightRule = null
            ),
            TajweedSubRule(
                id = "lam_isim",
                title = "Lam Isim",
                shortDescription = "Lam sukun asli yang berada di tengah kata benda (isim), seperti أَلْسِنَتِكُمْ atau سُلْطَانٍ.",
                readingGuide = "Selalu wajib dibaca izhar (jelas) tanpa peleburan dan tanpa memantulkan huruf lam.",
                exampleArabicTajweed = "وَمَا لَهُم بِهِۦ مِنْ عِلْمٍ",
                exampleSurah = 53,
                exampleAyah = 28,
                highlightRule = null
            ),
            TajweedSubRule(
                id = "lam_harf",
                title = "Lam Harf (Izhar dan Idgham)",
                shortDescription = "Lam sukun pada huruf هَلْ dan بَلْ.",
                readingGuide = "Baca idgham apabila bertemu ل atau ر (seperti بَل رَّفَعَهُ, kecuali pada QS. Al-Muthaffifin:14 yang bersaktah: بَلْ رَانَ). Untuk huruf lain baca izhar jelas.",
                exampleArabicTajweed = "بَلْ هُوَ قُرْآنٌ مَّجِيدٌ",
                exampleSurah = 85,
                exampleAyah = 21,
                highlightRule = null
            ),
            TajweedSubRule(
                id = "lam_amr",
                title = "Lam Amr",
                shortDescription = "Lam sukun bermakna perintah yang didahului huruf و, ف, atau ثُمَّ (seperti فَلْيَعْبُدُوا).",
                readingGuide = "Wajib dibaca izhar (jelas) dan disambung lancar dari huruf sebelumnya tanpa jeda maupun pantulan.",
                exampleArabicTajweed = "فَلْيَعْبُدُوا رَبَّ هَٰذَا ٱلْبَيْتِ",
                exampleSurah = 106,
                exampleAyah = 3,
                highlightRule = null
            )
        )
    )
)
