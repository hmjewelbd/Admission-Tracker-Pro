package com.example.data.local

import com.example.data.model.ContactCategory
import com.example.data.model.TransportMode

internal object SeedLogisticsCatalog {

    fun transportRoutes(): List<TransportEntity> = listOf(
        TransportEntity("raj_dhaka_banalata", "Rajshahi", "Dhaka (DU/BUET/JU/JnU)", "DU, BUET, JU, JnU, BUP, DMC, Private", TransportMode.TRAIN.name, "Banalata Express (Non-stop)", "Rajshahi Railway Station", "07:00 AM (Off Fri) | Return 01:30 PM", "4h 25m", "BDT 385 – 875", "Fastest route to Airport & Kamalapur."),
        TransportEntity("raj_dhaka_silkcity", "Rajshahi", "Dhaka (DU/BUET/BUTEX/MIST)", "DU, BUET, BUTEX, MIST, BUP, AFMC", TransportMode.TRAIN.name, "Silkcity / Padma / Dhumketu", "Rajshahi Railway Station", "Silkcity 07:40 AM | Padma 04:00 PM | Dhumketu 11:20 PM", "5h 15m", "BDT 340 – 1,180", "Dhumketu reaches Dhaka early morning."),
        TransportEntity("raj_dhaka_bus", "Rajshahi", "Dhaka (All Campuses)", "DU, BUET, JU, NSU, BRACU, IUB, AIUB, EWU, DIU", TransportMode.BUS.name, "Desh / Grameen / National / Hanif", "Shiroil / Vodra / Kashiadanga", "Every 30 mins (05:30 AM – 11:45 PM)", "5h 30m – 6h 30m", "BDT 690 – 1,400", "Stops at Gabtoli, Kalyanpur, Mohakhali, Abdullahpur."),
        TransportEntity("raj_gazipur_bus", "Rajshahi", "Gazipur (IUT/DUET/GAU/NU/BOU)", "IUT, DUET, GAU, NU, BOU, UFTB", TransportMode.BUS.name, "Desh / National / Shyamoli", "Shiroil Bus Stand", "06:30 AM, 09:00 AM, 10:30 PM", "5h 00m", "BDT 650 – 1,150", "Get down at Chandra/Board Bazar/Chowrasta."),
        TransportEntity("raj_khulna_train", "Rajshahi", "Khulna (KUET/KU/KAU)", "KUET, KU, KAU", TransportMode.TRAIN.name, "Kapotaksha / Sagordari Express", "Rajshahi Railway Station", "Sagordari 06:40 AM | Kapotaksha 02:15 PM", "5h 40m", "BDT 310 – 720", "Direct rail; alight at Daulatpur for KUET."),
        TransportEntity("raj_khulna_bus", "Rajshahi", "Khulna (KUET/KU/KAU)", "KUET, KU, KAU", TransportMode.BUS.name, "Hanif / Tungipara / Royal Coach", "Shiroil / Talaimari", "07:00 AM, 12:30 PM, 10:00 PM", "6h 00m", "BDT 650 – 1,100", "Via Lalon Shah Bridge & Kushtia."),
        TransportEntity("raj_ctg_bus", "Rajshahi", "Chattogram (CU/CUET/CVASU/IIUC)", "CU, CUET, CVASU, IIUC", TransportMode.BUS.name, "Desh / Shyamoli / Hanif", "Shiroil Bus Terminal", "07:30 PM, 08:30 PM, 09:30 PM", "10h 30m", "BDT 1,250 – 2,200", "Direct overnight coach to AK Khan / Dampara."),
        TransportEntity("raj_sylhet_bus", "Rajshahi", "Sylhet (SUST/SyAU)", "SUST, SyAU", TransportMode.BUS.name, "Shyamoli / Hanif / Ena", "Shiroil / Vodra", "08:00 PM – 09:30 PM", "9h 30m", "BDT 1,150 – 1,900", "Alternative: Banalata to Dhaka Airport then Ena."),
        TransportEntity("raj_mymensingh_bus", "Rajshahi", "Mymensingh (BAU/JKKNIU)", "BAU, JKKNIU", TransportMode.BUS.name, "Rajshahi-Mymensingh / Shamim", "Shiroil / Vodra", "07:00 AM, 09:30 AM, 09:00 PM", "6h 30m", "BDT 650 – 950", "Direct via Tangail-Madhupur route."),
        TransportEntity("raj_kushtia_train", "Rajshahi", "Kushtia / Jashore (IU/JUST)", "IU, JUST", TransportMode.TRAIN.name, "Madhumati / Sagordari / Tungipara", "Rajshahi Railway Station", "06:40 AM, 02:15 PM, 03:30 PM", "2h 30m – 4h 00m", "BDT 180 – 450", "Poradaha/Kushtia for IU; Jashore Jn for JUST."),
        TransportEntity("raj_rangpur_train", "Rajshahi", "Rangpur / Dinajpur (BRUR/HSTU)", "BRUR, HSTU, KrAU", TransportMode.TRAIN.name, "Borendra / Titumir / BanglaBandha", "Rajshahi Railway Station", "Titumir 06:20 AM | Borendra 03:00 PM | BanglaBandha 09:00 PM", "5h 00m – 6h 30m", "BDT 260 – 650", "Via Santahar-Parbatipur junction."),
        TransportEntity("raj_pabna_bus", "Rajshahi", "Pabna (PUST)", "PUST", TransportMode.BUS.name, "Local Direct / Pabna Express", "Talaimari / Shiroil", "Every 30 mins (06:00 AM – 07:30 PM)", "3h 00m", "BDT 220 – 320", "Direct highway via Baneshwar-Dashuria."),
        TransportEntity("raj_natore_bauet", "Rajshahi", "Natore (BAUET)", "BAUET", TransportMode.BUS.name, "Rajshahi-Natore / Dayarampur", "Talaimari / Baneshwar", "Every 20 mins (06:00 AM – 08:00 PM)", "1h 15m", "BDT 90 – 140", "Alight at Dayarampur / Qadirabad Cantt gate."),
        TransportEntity("raj_barishal_bus", "Rajshahi", "Barishal / Patuakhali (BU/PSTU)", "BU, PSTU", TransportMode.BUS.name, "Sakura / Hanif / Eagle", "Shiroil Bus Stand", "07:00 AM, 08:30 PM, 09:30 PM", "8h 30m", "BDT 850 – 1,450", "Via Kushtia-Faridpur-Padma corridor."),
        TransportEntity("raj_tangail_bus", "Rajshahi", "Tangail / Sirajganj (MBSTU/RUB)", "MBSTU, RUB", TransportMode.BUS.name, "Dhaka-bound Coaches", "Shiroil / Vodra", "Every 30 mins (05:30 AM – 11:00 PM)", "2h 30m – 3h 45m", "BDT 350 – 650", "Alight at Hatikumrul/Sirajganj (RUB) or Elenga (MBSTU)."),
        TransportEntity("raj_cumilla_bus", "Rajshahi", "Cumilla / Noakhali (CoU/NSTU)", "CoU, NSTU, CSTU", TransportMode.BUS.name, "Hanif / Shyamoli / Asia Line (via Dhaka)", "Shiroil Bus Terminal", "08:00 PM, 09:00 PM (direct/transfer)", "8h 30m – 10h 00m", "BDT 1,050 – 1,700", "Direct night coach or transfer at Sayedabad.")
    )

    fun emergencyContacts(): List<ContactEntity> = listOf(
        ContactEntity("national_999", "National Emergency Service", "Police / Fire / Ambulance", ContactCategory.EMERGENCY.name, "999", "info@nhd.gov.bd", "24/7"),
        ContactEntity("railway_131", "Bangladesh Railway Helpline", "Train Ticket & Schedule", ContactCategory.TRANSIT.name, "131", "support@eticket.railway.gov.bd", "24/7"),
        ContactEntity("raj_station", "Rajshahi Railway Station", "Station Master Desk", ContactCategory.TRANSIT.name, "+880721772011", "", "24/7"),
        ContactEntity("ru_admission", "RU Admission Helpdesk", "University of Rajshahi ICT Center", ContactCategory.ADMISSION.name, "+880721711102", "admission@ru.ac.bd", "09:00 AM – 05:00 PM"),
        ContactEntity("ruet_admission", "RUET Admission Desk", "RUET Registrar Office", ContactCategory.ADMISSION.name, "+880721750742", "registrar@ruet.ac.bd", "09:00 AM – 05:00 PM"),
        ContactEntity("du_admission", "DU Admission Office", "University of Dhaka", ContactCategory.ADMISSION.name, "+8809666911463", "admission@eis.du.ac.bd", "09:00 AM – 04:30 PM"),
        ContactEntity("buet_admission", "BUET UG Admission Desk", "BUET Registrar Office", ContactCategory.ADMISSION.name, "+88029665650", "ugadmission@buet.ac.bd", "09:00 AM – 05:00 PM"),
        ContactEntity("ju_admission", "JU Admission Office", "Jahangirnagar University", ContactCategory.ADMISSION.name, "+8802224491045", "registrar@juniv.edu", "09:00 AM – 04:30 PM"),
        ContactEntity("cu_admission", "CU Admission Office", "University of Chittagong", ContactCategory.ADMISSION.name, "+880312606001", "admission@cu.ac.bd", "09:00 AM – 04:30 PM"),
        ContactEntity("ckruet_admission", "KUET / CKRUET Helpdesk", "Engineering Cluster Support", ContactCategory.ADMISSION.name, "+88041769468", "registrar@kuet.ac.bd", "09:00 AM – 05:00 PM"),
        ContactEntity("gst_helpline", "GST Technical Desk", "GST Integrated Committee", ContactCategory.ADMISSION.name, "+8809612345000", "support@gstadmission.ac.bd", "09:00 AM – 06:00 PM"),
        ContactEntity("acas_helpline", "Agricultural Cluster Desk", "ACAS Admission Support", ContactCategory.ADMISSION.name, "+8809167401", "info@acas.edu.bd", "09:00 AM – 05:00 PM"),
        ContactEntity("dgme_helpline", "DGME Medical & Dental", "Directorate General of Medical Education", ContactCategory.ADMISSION.name, "+880255165088", "info@dgme.gov.bd", "09:00 AM – 05:00 PM"),
        ContactEntity("nu_helpline", "National University Desk", "NU Admission Information", ContactCategory.ADMISSION.name, "+8809610016299", "info@nu.ac.bd", "09:00 AM – 05:00 PM"),
        ContactEntity("vu_helpline", "Varendra University Desk", "VU Rajshahi Admission", ContactCategory.ADMISSION.name, "+8801730406501", "admission@vu.edu.bd", "09:00 AM – 05:00 PM"),
        ContactEntity("rmch_medical", "RMCH Emergency & Ambulance", "Rajshahi Medical College Hospital", ContactCategory.MEDICAL.name, "+880721772150", "rmch@hospi.dghs.gov.bd", "24/7"),
        ContactEntity("dmch_medical", "DMCH Emergency", "Dhaka Medical College Hospital", ContactCategory.MEDICAL.name, "+880255165088", "dmch@hospi.dghs.gov.bd", "24/7")
    )
}
