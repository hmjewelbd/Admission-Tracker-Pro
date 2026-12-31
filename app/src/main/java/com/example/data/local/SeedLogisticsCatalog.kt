package com.example.data.local

import com.example.data.model.ContactCategory
import com.example.data.model.TransportMode

internal object SeedLogisticsCatalog {

    fun transportRoutes(): List<TransportEntity> = listOf(
        TransportEntity("raj_dhaka_banalata", "রাজশাহী", "ঢাকা (DU/BUET/JU/JnU)", "DU, BUET, JU, JnU, BUP, DMC, Private", TransportMode.TRAIN.name, "Banalata Express (নন-স্টপ)", "রাজশাহী রেলওয়ে স্টেশন", "০৭:০০ AM (শুক্র বন্ধ) | ফিরতি ০১:৩০ PM", "4h 25m", "BDT 385 – 875", "বিমানবন্দর ও কমলাপুর যাওয়ার দ্রুততম রুট।"),
        TransportEntity("raj_dhaka_silkcity", "রাজশাহী", "ঢাকা (DU/BUET/BUTEX/MIST)", "DU, BUET, BUTEX, MIST, BUP, AFMC", TransportMode.TRAIN.name, "Silkcity / Padma / Dhumketu", "রাজশাহী রেলওয়ে স্টেশন", "Silkcity 07:40 AM | Padma 04:00 PM | Dhumketu 11:20 PM", "5h 15m", "BDT 340 – 1,180", "ধূমকেতু এক্সপ্রেস ভোরে ঢাকা পৌঁছায়।"),
        TransportEntity("raj_dhaka_bus", "রাজশাহী", "ঢাকা (সব ক্যাম্পাস)", "DU, BUET, JU, NSU, BRACU, IUB, AIUB, EWU, DIU", TransportMode.BUS.name, "Desh / Grameen / National / Hanif", "শিরোইল / ভদ্রা / কাশিয়াডাঙ্গা", "প্রতি ৩০ মিনিটে (05:30 AM – 11:45 PM)", "5h 30m – 6h 30m", "BDT 690 – 1,400", "গাবতলী, কল্যাণপুর, মহাখালী ও আব্দুল্লাহপুরে থামে।"),
        TransportEntity("raj_gazipur_bus", "রাজশাহী", "গাজীপুর (IUT/DUET/GAU/NU/BOU)", "IUT, DUET, GAU, NU, BOU, UFTB", TransportMode.BUS.name, "Desh / National / Shyamoli", "শিরোইল বাস স্ট্যান্ড", "06:30 AM, 09:00 AM, 10:30 PM", "5h 00m", "BDT 650 – 1,150", "চন্দ্রা, বোর্ডবাজার বা চৌরাস্তায় নামুন।"),
        TransportEntity("raj_khulna_train", "রাজশাহী", "খুলনা (KUET/KU/KAU)", "KUET, KU, KAU", TransportMode.TRAIN.name, "Kapotaksha / Sagordari Express", "রাজশাহী রেলওয়ে স্টেশন", "Sagordari 06:40 AM | Kapotaksha 02:15 PM", "5h 40m", "BDT 310 – 720", "সরাসরি ট্রেন; KUET-এর জন্য দৌলতপুরে নামুন।"),
        TransportEntity("raj_khulna_bus", "রাজশাহী", "খুলনা (KUET/KU/KAU)", "KUET, KU, KAU", TransportMode.BUS.name, "Hanif / Tungipara / Royal Coach", "শিরোইল / তালাইমারী", "07:00 AM, 12:30 PM, 10:00 PM", "6h 00m", "BDT 650 – 1,100", "লালন শাহ সেতু ও কুষ্টিয়া হয়ে।"),
        TransportEntity("raj_ctg_bus", "রাজশাহী", "চট্টগ্রাম (CU/CUET/CVASU/IIUC)", "CU, CUET, CVASU, IIUC", TransportMode.BUS.name, "Desh / Shyamoli / Hanif", "শিরোইল বাস টার্মিনাল", "07:30 PM, 08:30 PM, 09:30 PM", "10h 30m", "BDT 1,250 – 2,200", "সরাসরি নৈশ কোচ (একে খান / দামপাড়া)।"),
        TransportEntity("raj_sylhet_bus", "রাজশাহী", "সিলেট (SUST/SyAU)", "SUST, SyAU", TransportMode.BUS.name, "Shyamoli / Hanif / Ena", "শিরোইল / ভদ্রা", "08:00 PM – 09:30 PM", "9h 30m", "BDT 1,150 – 1,900", "বিকল্প: বনলতায় ঢাকা বিমানবন্দর, পরে Ena বাস।"),
        TransportEntity("raj_mymensingh_bus", "রাজশাহী", "ময়মনসিংহ (BAU/JKKNIU)", "BAU, JKKNIU", TransportMode.BUS.name, "Rajshahi-Mymensingh / Shamim", "শিরোইল / ভদ্রা", "07:00 AM, 09:30 AM, 09:00 PM", "6h 30m", "BDT 650 – 950", "টাঙ্গাইল-মধুপুর হয়ে সরাসরি বাস।"),
        TransportEntity("raj_kushtia_train", "রাজশাহী", "কুষ্টিয়া / যশোর (IU/JUST)", "IU, JUST", TransportMode.TRAIN.name, "Madhumati / Sagordari / Tungipara", "রাজশাহী রেলওয়ে স্টেশন", "06:40 AM, 02:15 PM, 03:30 PM", "2h 30m – 4h 00m", "BDT 180 – 450", "IU-এর জন্য পোড়াদহ/কুষ্টিয়া; JUST-এর জন্য যশোর।"),
        TransportEntity("raj_rangpur_train", "রাজশাহী", "রংপুর / দিনাজপুর (BRUR/HSTU)", "BRUR, HSTU, KrAU", TransportMode.TRAIN.name, "Borendra / Titumir / BanglaBandha", "রাজশাহী রেলওয়ে স্টেশন", "Titumir 06:20 AM | Borendra 03:00 PM | BanglaBandha 09:00 PM", "5h 00m – 6h 30m", "BDT 260 – 650", "সান্তাহার-পার্বতীপুর জংশন হয়ে।"),
        TransportEntity("raj_pabna_bus", "রাজশাহী", "পাবনা (PUST)", "PUST", TransportMode.BUS.name, "Local Direct / Pabna Express", "তালাইমারী / শিরোইল", "প্রতি ৩০ মিনিটে (06:00 AM – 07:30 PM)", "3h 00m", "BDT 220 – 320", "বানেশ্বর-দাশুড়িয়া হয়ে সরাসরি হাইওয়ে বাস।"),
        TransportEntity("raj_natore_bauet", "রাজশাহী", "নাটোর (BAUET)", "BAUET", TransportMode.BUS.name, "Rajshahi-Natore / Dayarampur", "তালাইমারী / বানেশ্বর", "প্রতি ২০ মিনিটে (06:00 AM – 08:00 PM)", "1h 15m", "BDT 90 – 140", "দয়ারামপুর / কাদিরাবাদ ক্যান্টনমেন্ট গেটে নামুন।"),
        TransportEntity("raj_barishal_bus", "রাজশাহী", "বরিশাল / পটুয়াখালী (BU/PSTU)", "BU, PSTU", TransportMode.BUS.name, "Sakura / Hanif / Eagle", "শিরোইল বাস স্ট্যান্ড", "07:00 AM, 08:30 PM, 09:30 PM", "8h 30m", "BDT 850 – 1,450", "কুষ্টিয়া-ফরিদপুর-পদ্মা রুট হয়ে।"),
        TransportEntity("raj_tangail_bus", "রাজশাহী", "টাঙ্গাইল / সিরাজগঞ্জ", "MBSTU, RUB", TransportMode.BUS.name, "ঢাকাগামী কোচসমূহ", "শিরোইল / ভদ্রা", "প্রতি ৩০ মিনিটে (05:30 AM – 11:00 PM)", "2h 30m – 3h 45m", "BDT 350 – 650", "RUB-এর জন্য হাটিকুমরুল; MBSTU-এর জন্য এলেঙ্গা।"),
        TransportEntity("raj_cumilla_bus", "রাজশাহী", "কুমিল্লা / নোয়াখালী", "CoU, NSTU, CSTU", TransportMode.BUS.name, "Hanif / Shyamoli / Asia Line", "শিরোইল বাস টার্মিনাল", "08:00 PM, 09:00 PM", "8h 30m – 10h 00m", "BDT 1,050 – 1,700", "সরাসরি নৈশ কোচ অথবা সায়েদাবাদ থেকে পরিবর্তন।")
    )

    fun emergencyContacts(): List<ContactEntity> = listOf(
        ContactEntity("national_999", "জাতীয় জরুরি সেবা", "পুলিশ / ফায়ার / অ্যাম্বুলেন্স", ContactCategory.EMERGENCY.name, "999", "info@nhd.gov.bd", "২৪ ঘণ্টা"),
        ContactEntity("railway_131", "বাংলাদেশ রেলওয়ে হেল্পলাইন", "ট্রেন টিকিট ও সময়সূচি", ContactCategory.TRANSIT.name, "131", "support@eticket.railway.gov.bd", "২৪ ঘণ্টা"),
        ContactEntity("raj_station", "রাজশাহী রেলওয়ে স্টেশন", "স্টেশন মাস্টার ডেস্ক", ContactCategory.TRANSIT.name, "+880721772011", "", "২৪ ঘণ্টা"),
        ContactEntity("ru_admission", "RU Admission হেল্পডেস্ক", "রাজশাহী বিশ্ববিদ্যালয় ICT সেন্টার", ContactCategory.ADMISSION.name, "+880721711102", "admission@ru.ac.bd", "০৯:০০ AM – ০৫:০০ PM"),
        ContactEntity("ruet_admission", "RUET Admission ডেস্ক", "RUET রেজিস্ট্রার অফিস", ContactCategory.ADMISSION.name, "+880721750742", "registrar@ruet.ac.bd", "০৯:০০ AM – ০৫:০০ PM"),
        ContactEntity("du_admission", "DU Admission অফিস", "ঢাকা বিশ্ববিদ্যালয়", ContactCategory.ADMISSION.name, "+8809666911463", "admission@eis.du.ac.bd", "০৯:০০ AM – ০৪:৩০ PM"),
        ContactEntity("buet_admission", "BUET UG Admission ডেস্ক", "BUET রেজিস্ট্রার অফিস", ContactCategory.ADMISSION.name, "+88029665650", "ugadmission@buet.ac.bd", "০৯:০০ AM – ০৫:০০ PM"),
        ContactEntity("ju_admission", "JU Admission অফিস", "জাহাঙ্গীরনগর বিশ্ববিদ্যালয়", ContactCategory.ADMISSION.name, "+8802224491045", "registrar@juniv.edu", "০৯:০০ AM – ০৪:৩০ PM"),
        ContactEntity("cu_admission", "CU Admission অফিস", "চট্টগ্রাম বিশ্ববিদ্যালয়", ContactCategory.ADMISSION.name, "+880312606001", "admission@cu.ac.bd", "০৯:০০ AM – ০৪:৩০ PM"),
        ContactEntity("ckruet_admission", "KUET / CKRUET হেল্পডেস্ক", "প্রকৌশল গুচ্ছ সহায়তা", ContactCategory.ADMISSION.name, "+88041769468", "registrar@kuet.ac.bd", "০৯:০০ AM – ০৫:০০ PM"),
        ContactEntity("gst_helpline", "GST টেকনিক্যাল ডেস্ক", "GST সমন্বিত Admission কমিটি", ContactCategory.ADMISSION.name, "+8809612345000", "support@gstadmission.ac.bd", "০৯:০০ AM – ০৬:০০ PM"),
        ContactEntity("acas_helpline", "কৃষি গুচ্ছ হেল্পডেস্ক", "ACAS Admission সহায়তা", ContactCategory.ADMISSION.name, "+8809167401", "info@acas.edu.bd", "০৯:০০ AM – ০৫:০০ PM"),
        ContactEntity("dgme_helpline", "DGME MBBS ও BDS", "স্বাস্থ্য শিক্ষা অধিদপ্তর", ContactCategory.ADMISSION.name, "+880255165088", "info@dgme.gov.bd", "০৯:০০ AM – ০৫:০০ PM"),
        ContactEntity("nu_helpline", "NU Admission ডেস্ক", "জাতীয় বিশ্ববিদ্যালয়", ContactCategory.ADMISSION.name, "+8809610016299", "info@nu.ac.bd", "০৯:০০ AM – ০৫:০০ PM"),
        ContactEntity("vu_helpline", "Varendra University ডেস্ক", "VU রাজশাহী Admission", ContactCategory.ADMISSION.name, "+8801730406501", "admission@vu.edu.bd", "০৯:০০ AM – ০৫:০০ PM"),
        ContactEntity("rmch_medical", "RMCH জরুরি ও অ্যাম্বুলেন্স", "রাজশাহী মেডিকেল কলেজ হাসপাতাল", ContactCategory.MEDICAL.name, "+880721772150", "rmch@hospi.dghs.gov.bd", "২৪ ঘণ্টা"),
        ContactEntity("dmch_medical", "DMCH জরুরি বিভাগ", "ঢাকা মেডিকেল কলেজ হাসপাতাল", ContactCategory.MEDICAL.name, "+880255165088", "dmch@hospi.dghs.gov.bd", "২৪ ঘণ্টা")
    )
}
