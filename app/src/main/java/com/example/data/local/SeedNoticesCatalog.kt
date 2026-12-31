package com.example.data.local

import com.example.data.model.AdmissionCategory
import com.example.data.model.NoticeStatus

internal object SeedNoticesCatalog {

    private fun n(
        id: String,
        uniId: String,
        uniName: String,
        uniShort: String,
        title: String,
        unit: String,
        cat: AdmissionCategory,
        start: String,
        deadline: String,
        exam: String,
        fee: String,
        eligibility: String,
        url: String,
        summary: String,
        status: NoticeStatus
    ) = NoticeEntity(
        id = id,
        universityId = uniId,
        universityName = uniName,
        universityShort = uniShort,
        title = title,
        unit = unit,
        category = cat.name,
        applicationStart = start,
        applicationDeadline = deadline,
        examDate = exam,
        applicationFee = fee,
        eligibility = eligibility,
        officialUrl = url,
        sourceUrl = "https://admission-calendar.com/",
        summary = summary,
        status = status.name
    )

    fun activeNotices(): List<NoticeEntity> = listOf(
        // General Public & Autonomous
        n("du_2026_27", "du", "University of Dhaka", "DU", "DU Undergraduate Admission 2026-27", "Science, Arts & Law, Business, Fine Arts", AdmissionCategory.GENERAL, "2026-12-10", "2027-01-08", "2027-01-25", "BDT 1,050", "SSC+HSC GPA 7.50–8.00 (ইউনিটভেদে)", "https://admission.eis.du.ac.bd", "DU EIS পোর্টালে আবেদন। ২য় বার সুযোগ নেই।", NoticeStatus.CLOSING_SOON),
        n("ru_2026_27", "ru", "University of Rajshahi", "RU", "RU Undergraduate Admission 2026-27", "Unit A, B, C", AdmissionCategory.GENERAL, "2026-12-20", "2027-01-18", "2027-02-14", "BDT 1,320", "SSC+HSC GPA 7.00–8.00; ২য় বার সুযোগ আছে", "https://admission.ru.ac.bd", "প্রাথমিক বাছাই শেষে চূড়ান্ত MCQ পরীক্ষা।", NoticeStatus.OPEN),
        n("ju_2026_27", "ju", "Jahangirnagar University", "JU", "JU Undergraduate Admission 2026-27", "Units A, B, C, D, E, IBA", AdmissionCategory.GENERAL, "2026-12-22", "2027-01-20", "2027-02-09", "BDT 900", "SSC+HSC GPA 6.50–8.00; ২য় বার সুযোগ আছে", "https://admission.juniv.edu", "সাভার ক্যাম্পাসে শিফটভিত্তিক MCQ পরীক্ষা।", NoticeStatus.OPEN),
        n("cu_2026_27", "cu", "University of Chittagong", "CU", "CU Undergraduate Admission 2026-27", "Units A, B, C, D", AdmissionCategory.GENERAL, "2026-12-29", "2027-01-28", "2027-02-27", "BDT 1,000", "SSC+HSC GPA 7.00–8.25; ২য় বার সুযোগ আছে", "https://admission.cu.ac.bd", "CU ক্যাম্পাস, ঢাকা ও রাজশাহী কেন্দ্রে পরীক্ষা।", NoticeStatus.OPEN),
        n("jnu_2026_27", "jnu", "Jagannath University", "JnU", "JnU Independent Admission 2026-27", "Units A, B, C, D, E", AdmissionCategory.GENERAL, "2026-12-25", "2027-01-15", "2027-02-18", "BDT 1,000", "SSC+HSC GPA 7.00–8.00; লিখিত + MCQ", "https://jnu.ac.bd", "স্বতন্ত্র ইউনিটভিত্তিক Admission পরীক্ষা।", NoticeStatus.OPEN),
        n("bup_2026_27", "bup", "Bangladesh University of Professionals", "BUP", "BUP Undergraduate Admission 2026-27", "FST, FASS, FBS, FSSS", AdmissionCategory.GENERAL, "2026-12-18", "2027-01-09", "2027-01-29", "BDT 1,050", "অনুষদভেদে SSC+HSC GPA 8.00–9.00", "https://admission.bup.edu.bd", "ঢাকা ও আঞ্চলিক কেন্দ্রে MCQ, লিখিত ও ভাইভা।", NoticeStatus.OPEN),
        n("ku_2026_27", "ku", "Khulna University", "KU", "KU Undergraduate Admission 2026-27", "Units A, B, C, D", AdmissionCategory.GENERAL, "2027-01-05", "2027-01-30", "2027-03-01", "BDT 1,000", "SSC+HSC GPA 7.50–8.00", "https://ku.ac.bd", "KU পোর্টালে স্বতন্ত্র Admission।", NoticeStatus.UPCOMING),
        n("nu_2026_27", "nu", "National University", "NU", "NU Honours Admission 2026-27", "BA, BSS, BBA, BSc Honours", AdmissionCategory.GENERAL, "2027-01-20", "2027-02-28", "2027-04-15", "BDT 350", "বিভাগভেদে SSC ও HSC GPA 2.50+", "https://app1.nu.edu.bd", "সারাদেশের সরকারি ও অধিভুক্ত কলেজসমূহ।", NoticeStatus.UPCOMING),
        n("bou_2026_27", "bou", "Bangladesh Open University", "BOU", "BOU Honours & BBA Admission 2026-27", "BBA, BA, BSS, LLB, CSE", AdmissionCategory.GENERAL, "2027-01-02", "2027-02-15", "অঘোষিত", "BDT 800", "HSC বা সমমান উত্তীর্ণ", "https://www.bou.ac.bd", "নমনীয় দূরশিক্ষণ ও সাপ্তাহিক স্টাডি সেন্টার।", NoticeStatus.OPEN),

        // Engineering & Specialized
        n("buet_2026_27", "buet", "Bangladesh University of Engineering & Technology", "BUET", "BUET Pre-Selection & Final 2026-27", "Group Ka (Engg/URP) & Kha (Arch)", AdmissionCategory.ENGINEERING, "2026-12-26", "2027-01-14", "2027-02-06", "BDT 1,200", "HSC বিজ্ঞান GPA 5.00; PCM >= 278/300", "https://ugadmission.buet.ac.bd", "প্রাথমিক MCQ ও চূড়ান্ত লিখিত পরীক্ষা।", NoticeStatus.OPEN),
        n("ckruet_2026_27", "ruet", "RUET, KUET & CUET Engineering Cluster", "CKRUET", "CKRUET Engineering Cluster 2026-27", "Group Ka & Group Kha (Arch)", AdmissionCategory.ENGINEERING, "2026-12-28", "2027-01-22", "2027-02-20", "BDT 1,200", "HSC বিজ্ঞান GPA 4.50+; PCM+Eng নম্বর শর্ত", "https://admissionckruet.ac.bd", "RUET, KUET ও CUET সম্মিলিত Admission।", NoticeStatus.OPEN),
        n("butex_2026_27", "butex", "Bangladesh University of Textiles", "BUTEX", "BUTEX BSc Textile Engg Admission 2026-27", "Textile & Fashion Engineering", AdmissionCategory.ENGINEERING, "2026-12-24", "2027-01-16", "2027-02-25", "BDT 1,000", "HSC বিজ্ঞান GPA 4.50+; PCM >= 18/20", "https://www.butex.edu.bd", "ঢাকা কেন্দ্রে লিখিত Admission পরীক্ষা।", NoticeStatus.OPEN),
        n("mist_2026_27", "mist", "Military Institute of Science and Technology", "MIST", "MIST Undergraduate Admission 2026-27", "Unit A (Engg) & Unit B (Arch)", AdmissionCategory.ENGINEERING, "2026-12-20", "2027-01-10", "2027-01-31", "BDT 1,200", "SSC+HSC বিজ্ঞান GPA 4.00/4.50+", "https://admission.mist.ac.bd", "CSE, EEE, ME, CE, AE ও Arch লিখিত পরীক্ষা।", NoticeStatus.OPEN),
        n("duet_2026_27", "duet", "Dhaka University of Engineering & Technology", "DUET", "DUET Diploma-to-BSc Admission 2026-27", "All Engineering & Arch Depts", AdmissionCategory.ENGINEERING, "2027-01-15", "2027-02-20", "2027-03-22", "BDT 1,200", "ডিপ্লোমা ইন ইঞ্জিনিয়ারিং CGPA 3.00+", "https://admission.duetbd.org", "গাজীপুর ক্যাম্পাসে লিখিত Admission পরীক্ষা।", NoticeStatus.UPCOMING),
        n("iut_2026_27", "iut", "Islamic University of Technology (OIC)", "IUT", "IUT BSc Engineering Admission 2026-27", "CSE, EEE, ME, CE, IPE, SWE", AdmissionCategory.ENGINEERING, "2026-12-18", "2027-01-12", "2027-01-30", "BDT 1,200", "HSC বিজ্ঞান GPA 4.50+; PCM ভালো ফলাফল", "https://admission.iutoic-dhaka.edu", "গাজীপুরে OIC পরিচালিত আন্তর্জাতিক ক্যাম্পাস।", NoticeStatus.OPEN),
        n("bmu_2026_27", "bmu", "Bangladesh Maritime University", "BMU", "BMU (ex-BSMRMU) Admission 2026-27", "Maritime Engg, Ocean Sci, Law", AdmissionCategory.ENGINEERING, "2026-12-28", "2027-01-24", "2027-02-19", "BDT 1,000", "অনুষদভেদে HSC GPA 3.50–4.00", "https://applyonline.bmu.edu.bd", "বিশেষায়িত মেরিটাইম পাবলিক বিশ্ববিদ্যালয়।", NoticeStatus.OPEN),
        n("aaub_2026_27", "aaub", "Aviation & Aerospace University, Bangladesh", "AAUB", "AAUB (ex-BSMRAAU) Admission 2026-27", "Aerospace, Avionics, Aviation Mgmt", AdmissionCategory.ENGINEERING, "2027-01-03", "2027-01-26", "2027-02-24", "BDT 1,000", "SSC+HSC GPA 8.50–9.00", "https://admission.aaub.edu.bd", "ঢাকা ও লালমনিরহাট ক্যাম্পাস।", NoticeStatus.UPCOMING),

        // Medical, Dental & Nursing
        n("mbbs_2026_27", "dgme", "DGME Medical Admission", "MBBS", "MBBS Govt & Private Admission 2026-27", "MBBS Nationwide", AdmissionCategory.MEDICAL, "2026-12-15", "2027-01-05", "2027-01-17", "BDT 1,000", "SSC+HSC GPA 9.00; Biology GPA >= 4.00", "https://dgme.gov.bd", "Teletalk-এ ১০০ নম্বরের কেন্দ্রীয় MCQ পরীক্ষা।", NoticeStatus.CLOSING_SOON),
        n("bds_2026_27", "dgme", "DGME Dental Admission", "BDS", "BDS Govt & Private Dental 2026-27", "BDS Dental Colleges", AdmissionCategory.MEDICAL, "2027-01-08", "2027-01-31", "2027-02-28", "BDT 1,000", "SSC+HSC GPA 9.00; Biology GPA >= 4.00", "https://dgme.gov.bd", "কেন্দ্রীয় BDS ডেন্টাল Admission পরীক্ষা।", NoticeStatus.UPCOMING),
        n("afmc_2026_27", "afmc", "Armed Forces Medical College", "AFMC", "AFMC & Army Medical Admission 2026-27", "MBBS (AFMC & 5 AMCs)", AdmissionCategory.MEDICAL, "2026-12-18", "2027-01-06", "2027-01-24", "BDT 1,000", "SSC+HSC GPA 9.00; Biology GPA >= 4.00", "https://afmc.edu.bd", "ঢাকা ক্যান্টনমেন্ট ও ৫টি আর্মি মেডিকেল কলেজ।", NoticeStatus.CLOSING_SOON),
        n("dgnm_2026_27", "dgnm", "Directorate General of Nursing & Midwifery", "DGNM", "BSc & Diploma Nursing Admission 2026-27", "BSc Nursing, Diploma, Midwifery", AdmissionCategory.MEDICAL, "2027-01-15", "2027-02-18", "2027-03-20", "BDT 700", "শাখাভেদে SSC+HSC GPA 6.00–7.00", "https://bnmc.teletalk.com.bd", "সারাদেশের সরকারি ও বেসরকারি নার্সিং কলেজ।", NoticeStatus.UPCOMING),

        // GST Cluster & Core Public GST Universities
        n("gst_2026_27", "gst", "GST 24 Public Universities Cluster", "GST", "GST Integrated Admission 2026-27", "Unit A (Science), B (Arts), C (Business)", AdmissionCategory.GST, "2027-01-10", "2027-02-05", "2027-03-07", "BDT 1,500", "SSC+HSC GPA 6.50–8.00; ২য় বার সুযোগ আছে", "https://gstadmission.ac.bd", "২৪টি পাবলিক বিশ্ববিদ্যালয়ে একক GST পরীক্ষা।", NoticeStatus.UPCOMING),
        n("sust_gst_2026_27", "sust", "Shahjalal Univ. of Science & Tech", "SUST", "SUST Admission via GST 2026-27", "Units A, B, Architecture", AdmissionCategory.SCIENCE_TECH, "2027-01-10", "2027-02-05", "2027-03-07", "BDT 1,500", "GST A/B ও Architecture আলাদা ড্রয়িং পরীক্ষা", "https://www.sust.edu", "সিলেটের শীর্ষ বিজ্ঞান ও প্রযুক্তি বিশ্ববিদ্যালয়।", NoticeStatus.UPCOMING),
        n("iu_gst_2026_27", "iu", "Islamic University, Kushtia", "IU", "IU Admission via GST 2026-27", "Units A, B, C, Theology", AdmissionCategory.GST, "2027-01-10", "2027-02-05", "2027-03-07", "BDT 1,500", "SSC+HSC GPA 6.50–8.00", "https://admission.iu.ac.bd", "কুষ্টিয়া-ঝিনাইদহ মহাসড়ক সংলগ্ন ক্যাম্পাস।", NoticeStatus.UPCOMING),
        n("cou_gst_2026_27", "cou", "Comilla University", "CoU", "CoU Admission via GST 2026-27", "Units A, B, C", AdmissionCategory.GST, "2027-01-10", "2027-02-05", "2027-03-07", "BDT 1,500", "GST কেন্দ্রীয় আবেদনের মাধ্যমে", "https://www.cou.ac.bd", "কোটবাড়ি, কুমিল্লা ক্যাম্পাস।", NoticeStatus.UPCOMING),
        n("brur_gst_2026_27", "brur", "Begum Rokeya University, Rangpur", "BRUR", "BRUR Admission via GST 2026-27", "Units A, B, C", AdmissionCategory.GST, "2027-01-10", "2027-02-05", "2027-03-07", "BDT 1,500", "GST কেন্দ্রীয় আবেদনের মাধ্যমে", "https://www.brur.ac.bd", "রংপুর শহরের আধুনিক ক্যাম্পাস।", NoticeStatus.UPCOMING),
        n("bu_gst_2026_27", "bu", "University of Barishal", "BU", "Barishal Univ. Admission via GST 2026-27", "Units A, B, C", AdmissionCategory.GST, "2027-01-10", "2027-02-05", "2027-03-07", "BDT 1,500", "GST কেন্দ্রীয় আবেদনের মাধ্যমে", "https://admission.bu.ac.bd", "কর্ণকাঠি, বরিশাল ক্যাম্পাস।", NoticeStatus.UPCOMING),
        n("jkkniu_gst_2026_27", "jkkniu", "Jatiya Kabi Kazi Nazrul Islam Univ.", "JKKNIU", "JKKNIU Admission via GST 2026-27", "Units A, B, C, Fine Arts", AdmissionCategory.GST, "2027-01-10", "2027-02-05", "2027-03-07", "BDT 1,500", "GST কেন্দ্রীয় আবেদনের মাধ্যমে", "https://www.jkkniu.edu.bd", "ত্রিশাল, ময়মনসিংহ ক্যাম্পাস।", NoticeStatus.UPCOMING),
        n("hstu_gst_2026_27", "hstu", "Hajee Mohammad Danesh Sci & Tech Univ.", "HSTU", "HSTU Admission via GST 2026-27", "Science, Engg, Agri, Business", AdmissionCategory.SCIENCE_TECH, "2027-01-10", "2027-02-05", "2027-03-07", "BDT 1,500", "GST কেন্দ্রীয় আবেদনের মাধ্যমে", "https://www.hstu.ac.bd", "দিনাজপুর ক্যাম্পাস, উত্তরবঙ্গে জনপ্রিয়।", NoticeStatus.UPCOMING),
        n("just_gst_2026_27", "just", "Jashore Univ. of Science & Tech", "JUST", "JUST Admission via GST 2026-27", "Units A, B, C", AdmissionCategory.SCIENCE_TECH, "2027-01-10", "2027-02-05", "2027-03-07", "BDT 1,500", "GST কেন্দ্রীয় আবেদনের মাধ্যমে", "https://www.just.edu.bd", "আম্বোটতলা, যশোর ক্যাম্পাস।", NoticeStatus.UPCOMING),
        n("mbstu_gst_2026_27", "mbstu", "Mawlana Bhashani Sci & Tech Univ.", "MBSTU", "MBSTU Admission via GST 2026-27", "Units A, B, C", AdmissionCategory.SCIENCE_TECH, "2027-01-10", "2027-02-05", "2027-03-07", "BDT 1,500", "GST কেন্দ্রীয় আবেদনের মাধ্যমে", "https://mbstu.ac.bd/admission", "সন্তোষ, টাঙ্গাইল ক্যাম্পাস।", NoticeStatus.UPCOMING),
        n("nstu_gst_2026_27", "nstu", "Noakhali Sci & Tech Univ.", "NSTU", "NSTU Admission via GST 2026-27", "Units A, B, C", AdmissionCategory.SCIENCE_TECH, "2027-01-10", "2027-02-05", "2027-03-07", "BDT 1,500", "GST কেন্দ্রীয় আবেদনের মাধ্যমে", "https://www.nstu.edu.bd", "সোনাপুর, নোয়াখালী ক্যাম্পাস।", NoticeStatus.UPCOMING),
        n("pust_gst_2026_27", "pust", "Pabna Univ. of Science & Tech", "PUST", "PUST Admission via GST 2026-27", "Units A, B, C", AdmissionCategory.SCIENCE_TECH, "2027-01-10", "2027-02-05", "2027-03-07", "BDT 1,500", "GST কেন্দ্রীয় আবেদনের মাধ্যমে", "https://www.pust.ac.bd", "রাজাপুর, পাবনা ক্যাম্পাস।", NoticeStatus.UPCOMING),
        n("rub_gst_2026_27", "rub", "Rabindra University, Bangladesh", "RUB", "Rabindra Univ. Admission via GST 2026-27", "Units A, B, C", AdmissionCategory.GST, "2027-01-10", "2027-02-05", "2027-03-07", "BDT 1,500", "GST কেন্দ্রীয় আবেদনের মাধ্যমে", "https://rub.ac.bd", "শাহজাদপুর, সিরাজগঞ্জ ক্যাম্পাস।", NoticeStatus.UPCOMING),

        // Agricultural Cluster (9 Universities)
        n("agri_2026_27", "bau", "9 Agricultural Universities Cluster", "AGRI", "Agricultural Cluster Admission 2026-27", "Combined Agriculture Unit", AdmissionCategory.AGRICULTURE, "2027-01-12", "2027-02-12", "2027-03-14", "BDT 1,200", "SSC+HSC বিজ্ঞান GPA 8.00 (৪র্থ বিষয় ছাড়া)", "https://acas.edu.bd", "BAU, GAU, SAU, CVASU, PSTU, SyAU, KAU, HAU ও KrAU।", NoticeStatus.UPCOMING),

        // Private Universities — Spring 2027 Open
        n("nsu_spring_2027", "nsu", "North South University", "NSU", "NSU Spring 2027 Admission", "BBA, CSE, EEE, Civil, Pharmacy, Law", AdmissionCategory.PRIVATE, "2026-12-10", "2027-01-20", "2027-01-24", "BDT 1,500", "SSC+HSC GPA 7.00 (ন্যূনতম 3.00)", "https://admissions.northsouth.edu", "বসুন্ধরা আবাসিক এলাকা, ঢাকা ক্যাম্পাস।", NoticeStatus.OPEN),
        n("bracu_spring_2027", "bracu", "BRAC University", "BRACU", "BRACU Spring 2027 Admission", "CSE, EEE, BBA, Economics, Arch", AdmissionCategory.PRIVATE, "2026-12-12", "2027-01-18", "2027-01-23", "BDT 1,500", "SSC+HSC GPA 7.00 (ন্যূনতম 3.00)", "https://applicant.bracu.ac.bd", "মেরুল বাড্ডা স্থায়ী ক্যাম্পাস, ঢাকা।", NoticeStatus.OPEN),
        n("iub_spring_2027", "iub", "Independent University, Bangladesh", "IUB", "IUB Spring 2027 Admission", "CSE, EEE, BBA, Media, Law", AdmissionCategory.PRIVATE, "2026-12-15", "2027-01-25", "2027-01-29", "BDT 1,200", "SSC+HSC GPA 6.00–7.00", "https://admission.iub.edu.bd", "বসুন্ধরা আবাসিক এলাকা, ঢাকা ক্যাম্পাস।", NoticeStatus.OPEN),
        n("aiub_spring_2027", "aiub", "American International Univ.-Bangladesh", "AIUB", "AIUB Spring 2027 Admission", "CSE, EEE, Arch, BBA, Law", AdmissionCategory.PRIVATE, "2026-12-14", "2027-01-22", "2027-01-27", "BDT 1,200", "SSC+HSC GPA 5.00+ (ন্যূনতম 2.50)", "https://admission.aiub.edu", "কুড়াতলী, কুড়িল স্থায়ী ক্যাম্পাস।", NoticeStatus.OPEN),
        n("ewu_spring_2027", "ewu", "East West University", "EWU", "EWU Spring 2027 Admission", "CSE, EEE, BBA, Pharmacy, Economics", AdmissionCategory.PRIVATE, "2026-12-15", "2027-01-19", "2027-01-25", "BDT 1,200", "SSC+HSC GPA 6.00+", "https://admission.ewubd.edu", "আফতাবনগর, ঢাকা ক্যাম্পাস।", NoticeStatus.OPEN),
        n("aust_spring_2027", "aust", "Ahsanullah Univ. of Science & Tech", "AUST", "AUST Spring 2027 Admission", "CSE, EEE, Civil, ME, TE, Arch", AdmissionCategory.PRIVATE, "2026-12-18", "2027-01-21", "2027-01-28", "BDT 1,200", "HSC বিজ্ঞান GPA 4.00+ (PCM গুরুত্ব)", "https://admission.aust.edu", "তেজগাঁও, ঢাকা প্রকৌশল ক্যাম্পাস।", NoticeStatus.OPEN),
        n("uiu_spring_2027", "uiu", "United International University", "UIU", "UIU Spring 2027 Admission", "CSE, Data Science, EEE, BBA", AdmissionCategory.PRIVATE, "2026-12-12", "2027-01-24", "2027-01-28", "BDT 1,000", "SSC+HSC GPA 5.50+", "https://admission.uiu.ac.bd", "মাদানী এভিনিউ, ভাটারা ক্যাম্পাস।", NoticeStatus.OPEN),
        n("diu_spring_2027", "diu", "Daffodil International University", "DIU", "DIU Spring 2027 Admission", "CSE, SWE, BBA, Pharmacy, Journalism", AdmissionCategory.PRIVATE, "2026-12-01", "2027-02-02", "2027-02-05", "BDT 1,000", "SSC+HSC GPA 5.00+ (ন্যূনতম 2.50)", "https://daffodilvarsity.edu.bd", "আশুলিয়া স্মার্ট সিটি ক্যাম্পাস, ঢাকা।", NoticeStatus.OPEN),
        n("ulab_spring_2027", "ulab", "University of Liberal Arts Bangladesh", "ULAB", "ULAB Spring 2027 Admission", "MSJ, English, CSE, BBA", AdmissionCategory.PRIVATE, "2026-12-10", "2027-01-26", "2027-01-30", "BDT 1,000", "SSC+HSC GPA 5.00+", "https://oam.ulab.edu.bd", "মোহাম্মদপুর স্থায়ী ক্যাম্পাস।", NoticeStatus.OPEN),
        n("bubt_spring_2027", "bubt", "Bangladesh Univ. of Business & Tech", "BUBT", "BUBT Spring 2027 Admission", "CSE, EEE, Civil, BBA, Economics", AdmissionCategory.PRIVATE, "2026-12-05", "2027-02-04", "2027-02-08", "BDT 800", "SSC+HSC GPA 5.00+", "https://www.bubt.edu.bd", "রূপনগর, মিরপুর-২ ক্যাম্পাস।", NoticeStatus.OPEN),
        n("vu_spring_2027", "vu", "Varendra University", "VU", "Varendra Univ. Spring 2027 Admission", "CSE, EEE, Pharmacy, Law, English, BBA", AdmissionCategory.PRIVATE, "2026-12-01", "2027-02-10", "অঘোষিত", "BDT 800", "SSC+HSC GPA 5.00+", "https://vu.edu.bd", "বাইপাস রোড, রাজশাহী স্থায়ী ক্যাম্পাস।", NoticeStatus.OPEN),
        n("bauet_spring_2027", "bauet", "Bangladesh Army Univ. of Engg & Tech", "BAUET", "BAUET Spring 2027 Admission", "CSE, EEE, CE, ME, ICE, BBA, Law", AdmissionCategory.PRIVATE, "2026-12-05", "2027-01-28", "2027-02-02", "BDT 1,000", "বিভাগভেদে SSC+HSC GPA 7.00–8.00", "https://admission.bauet.ac.bd", "কাদিরাবাদ ক্যান্টনমেন্ট, নাটোর।", NoticeStatus.OPEN),
        n("iiuc_spring_2027", "iiuc", "International Islamic Univ. Chittagong", "IIUC", "IIUC Spring 2027 Admission", "CSE, EEE, Pharmacy, Law, BBA", AdmissionCategory.PRIVATE, "2026-12-08", "2027-01-27", "2027-02-03", "BDT 800", "SSC+HSC GPA 5.50+", "https://www.iiuc.ac.bd", "কুমিরা, চট্টগ্রাম ক্যাম্পাস।", NoticeStatus.OPEN)
    )

    // মেয়াদোত্তীর্ণ (Closed) প্রতিষ্ঠানের তালিকা ও বিগত সেশনের তথ্য
    fun closedNotices(): List<NoticeEntity> = listOf(
        n("du_iba_2026_closed", "du", "University of Dhaka", "DU", "IBA-DU BBA Early Intake 2026-27", "IBA (BBA)", AdmissionCategory.GENERAL, "2026-10-15", "2026-11-10", "2026-11-29", "BDT 1,500", "SSC+HSC GPA 8.00", "https://admission.eis.du.ac.bd", "আবেদনের সময় শেষ; পূর্বের তথ্য সংরক্ষিত।", NoticeStatus.CLOSED),
        n("bup_early_2026_closed", "bup", "Bangladesh University of Professionals", "BUP", "BUP Phase-1 (FSSS/FASS) 2026", "FSSS & FASS Early", AdmissionCategory.GENERAL, "2026-10-20", "2026-11-18", "2026-12-05", "BDT 1,050", "SSC+HSC GPA 8.00–8.50", "https://admission.bup.edu.bd", "আবেদনের সময় শেষ; পরবর্তী সেশন দেখুন।", NoticeStatus.CLOSED),
        n("mist_arch_2026_closed", "mist", "Military Institute of Science and Technology", "MIST", "MIST Early Shortlist 2026", "Engg & Arch Shortlist", AdmissionCategory.ENGINEERING, "2026-11-01", "2026-11-28", "2026-12-19", "BDT 1,200", "HSC বিজ্ঞান GPA 4.50+", "https://admission.mist.ac.bd", "প্রাথমিক আবেদনের সময় শেষ।", NoticeStatus.CLOSED),
        n("iut_early_2026_closed", "iut", "Islamic University of Technology (OIC)", "IUT", "IUT International Round 2026", "OIC Member Countries", AdmissionCategory.ENGINEERING, "2026-09-15", "2026-10-30", "2026-11-22", "USD 40", "A-Level / সমমান বিজ্ঞান", "https://admission.iutoic-dhaka.edu", "বিদেশি শিক্ষার্থীদের রাউন্ড সমাপ্ত।", NoticeStatus.CLOSED),
        n("ru_2025_26_closed", "ru", "University of Rajshahi", "RU", "RU Undergraduate 2025-26 (Archive)", "Unit A, B, C", AdmissionCategory.GENERAL, "2025-12-10", "2026-01-12", "2026-02-01", "BDT 1,320", "SSC+HSC GPA 7.00–8.00", "https://admission.ru.ac.bd", "ফি ও যোগ্যতার তুলনার জন্য বিগত সেশন।", NoticeStatus.CLOSED),
        n("buet_2025_26_closed", "buet", "Bangladesh University of Engineering & Technology", "BUET", "BUET Undergraduate 2025-26 (Archive)", "Group Ka & Kha", AdmissionCategory.ENGINEERING, "2025-11-20", "2025-12-18", "2026-01-25", "BDT 1,200", "HSC বিজ্ঞান GPA 5.00", "https://ugadmission.buet.ac.bd", "বিগত সেশনের তথ্য সংরক্ষিত।", NoticeStatus.CLOSED),
        n("ju_2025_26_closed", "ju", "Jahangirnagar University", "JU", "JU Undergraduate 2025-26 (Archive)", "Units A–E, IBA", AdmissionCategory.GENERAL, "2025-12-01", "2026-01-05", "2026-02-08", "BDT 900", "SSC+HSC GPA 6.50–8.00", "https://admission.juniv.edu", "বিগত সেশনের তথ্য সংরক্ষিত।", NoticeStatus.CLOSED),
        n("cu_2025_26_closed", "cu", "University of Chittagong", "CU", "CU Undergraduate 2025-26 (Archive)", "Units A–D", AdmissionCategory.GENERAL, "2025-12-12", "2026-01-16", "2026-02-22", "BDT 1,000", "SSC+HSC GPA 7.00–8.25", "https://admission.cu.ac.bd", "বিগত সেশনের তথ্য সংরক্ষিত।", NoticeStatus.CLOSED),
        n("gst_2025_26_closed", "gst", "GST 24 Public Universities Cluster", "GST", "GST Integrated 2025-26 (Archive)", "Units A, B, C", AdmissionCategory.GST, "2026-01-10", "2026-02-12", "2026-03-14", "BDT 1,500", "SSC+HSC GPA 6.50–8.00", "https://gstadmission.ac.bd", "বিগত সেশনের তথ্য সংরক্ষিত।", NoticeStatus.CLOSED),
        n("agri_2025_26_closed", "bau", "9 Agricultural Universities Cluster", "AGRI", "Agricultural Cluster 2025-26 (Archive)", "Combined Agri", AdmissionCategory.AGRICULTURE, "2026-01-15", "2026-02-18", "2026-03-21", "BDT 1,200", "SSC+HSC বিজ্ঞান GPA 8.00", "https://acas.edu.bd", "বিগত সেশনের তথ্য সংরক্ষিত।", NoticeStatus.CLOSED),
        n("mbbs_2025_26_closed", "dgme", "DGME Medical Admission", "MBBS", "MBBS Admission 2025-26 (Archive)", "MBBS Nationwide", AdmissionCategory.MEDICAL, "2025-12-05", "2025-12-27", "2026-01-16", "BDT 1,000", "SSC+HSC GPA 9.00", "https://dgme.gov.bd", "বিগত সেশনের MBBS তথ্য সংরক্ষিত।", NoticeStatus.CLOSED),
        n("nsu_fall_2026_closed", "nsu", "North South University", "NSU", "NSU Fall 2026 Intake", "All UG Programs", AdmissionCategory.PRIVATE, "2026-07-05", "2026-08-18", "2026-08-22", "BDT 1,500", "SSC+HSC GPA 7.00", "https://admissions.northsouth.edu", "Fall 2026 Admission সমাপ্ত।", NoticeStatus.CLOSED),
        n("bracu_fall_2026_closed", "bracu", "BRAC University", "BRACU", "BRACU Fall 2026 Intake", "All UG Programs", AdmissionCategory.PRIVATE, "2026-07-01", "2026-08-12", "2026-08-17", "BDT 1,500", "SSC+HSC GPA 7.00", "https://applicant.bracu.ac.bd", "Fall 2026 Admission সমাপ্ত।", NoticeStatus.CLOSED),
        n("iub_fall_2026_closed", "iub", "Independent University, Bangladesh", "IUB", "IUB Autumn 2026 Intake", "All UG Programs", AdmissionCategory.PRIVATE, "2026-07-10", "2026-08-20", "2026-08-24", "BDT 1,200", "SSC+HSC GPA 6.00+", "https://admission.iub.edu.bd", "Autumn 2026 Admission সমাপ্ত।", NoticeStatus.CLOSED),
        n("aiub_fall_2026_closed", "aiub", "American International Univ.-Bangladesh", "AIUB", "AIUB Fall 2026 Intake", "All UG Programs", AdmissionCategory.PRIVATE, "2026-07-08", "2026-08-15", "2026-08-20", "BDT 1,200", "SSC+HSC GPA 5.00+", "https://admission.aiub.edu", "Fall 2026 Admission সমাপ্ত।", NoticeStatus.CLOSED),
        n("ewu_fall_2026_closed", "ewu", "East West University", "EWU", "EWU Fall 2026 Intake", "All UG Programs", AdmissionCategory.PRIVATE, "2026-07-12", "2026-08-14", "2026-08-19", "BDT 1,200", "SSC+HSC GPA 6.00+", "https://admission.ewubd.edu", "Fall 2026 Admission সমাপ্ত।", NoticeStatus.CLOSED),
        n("aust_fall_2026_closed", "aust", "Ahsanullah Univ. of Science & Tech", "AUST", "AUST Fall 2026 Intake", "Engineering & Arch", AdmissionCategory.PRIVATE, "2026-08-01", "2026-09-05", "2026-09-12", "BDT 1,200", "HSC বিজ্ঞান GPA 4.00+", "https://admission.aust.edu", "Fall 2026 Admission সমাপ্ত।", NoticeStatus.CLOSED),
        n("diu_fall_2026_closed", "diu", "Daffodil International University", "DIU", "DIU Fall 2026 Intake", "All UG Programs", AdmissionCategory.PRIVATE, "2026-07-01", "2026-09-10", "2026-09-14", "BDT 1,000", "SSC+HSC GPA 5.00+", "https://daffodilvarsity.edu.bd", "Fall 2026 Admission সমাপ্ত।", NoticeStatus.CLOSED),
        n("uiu_fall_2026_closed", "uiu", "United International University", "UIU", "UIU Fall 2026 Intake", "All UG Programs", AdmissionCategory.PRIVATE, "2026-07-15", "2026-08-22", "2026-08-26", "BDT 1,000", "SSC+HSC GPA 5.50+", "https://admission.uiu.ac.bd", "Fall 2026 Admission সমাপ্ত।", NoticeStatus.CLOSED),
        n("vu_fall_2026_closed", "vu", "Varendra University", "VU", "Varendra Univ. Summer/Fall 2026", "All UG Programs", AdmissionCategory.PRIVATE, "2026-06-20", "2026-08-25", "অঘোষিত", "BDT 800", "SSC+HSC GPA 5.00+", "https://vu.edu.bd", "পূর্বের সেশনের Admission সমাপ্ত।", NoticeStatus.CLOSED)
    )
}
