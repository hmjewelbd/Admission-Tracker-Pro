package com.example.data.local

import com.example.data.model.AdmissionCategory

internal object SeedCampusesCatalog {

    private fun u(
        id: String,
        name: String,
        shortName: String,
        city: String,
        cat: AdmissionCategory,
        lat: Double,
        lng: Double,
        address: String,
        website: String,
        depts: List<String>
    ) = UniversityEntity(
        id = id,
        name = name,
        shortName = shortName,
        city = city,
        category = cat.name,
        latitude = lat,
        longitude = lng,
        address = address,
        website = website,
        departments = depts
    )

    fun publicAndSpecialized(): List<UniversityEntity> = listOf(
        u("ru", "University of Rajshahi", "RU", "Rajshahi", AdmissionCategory.GENERAL, 24.3685, 88.6378, "Motihar, Rajshahi 6205", "https://admission.ru.ac.bd", listOf(
            "Administrative Building | Central Campus | 24.3694,88.6368",
            "Dept. of CSE & EEE | 4th Science Building | 24.3712,88.6391",
            "Faculty of Law & Arts | Momtazuddin Building | 24.3681,88.6352",
            "Faculty of Business | Rabindra Kala Bhaban | 24.3675,88.6384",
            "University Medical Center | East Campus | 24.3669,88.6410"
        )),
        u("ruet", "Rajshahi Univ. of Engineering & Tech", "RUET", "Rajshahi", AdmissionCategory.ENGINEERING, 24.3636, 88.6284, "Talaimari, Kazla, Rajshahi 6204", "https://admission.ruet.ac.bd", listOf(
            "Administrative Building | Main Gate | 24.3639,88.6280",
            "Dept. of CSE & ECE | Academic Building 2 | 24.3646,88.6295",
            "Dept. of Civil & Mechanical | Central Zone | 24.3632,88.6291",
            "Central Auditorium | Exam Hall | 24.3641,88.6288"
        )),
        u("du", "University of Dhaka", "DU", "Dhaka", AdmissionCategory.GENERAL, 23.7340, 90.3928, "Nilkhet Road, Dhaka 1000", "https://admission.eis.du.ac.bd", listOf(
            "Registrar & Admission Office | Admin Building | 23.7336,90.3924",
            "Science Unit | Curzon Hall | 23.7273,90.4017",
            "Arts & Law Unit | Kala Bhaban | 23.7338,90.3929",
            "Business Studies (FBS) | Mall Chattar | 23.7347,90.3911",
            "IBA | Near TSC | 23.7331,90.3948"
        )),
        u("buet", "Bangladesh Univ. of Engineering & Tech", "BUET", "Dhaka", AdmissionCategory.ENGINEERING, 23.7266, 90.3927, "Polashi, Dhaka 1000", "https://ugadmission.buet.ac.bd", listOf(
            "ECE Building (CSE, EEE) | West Palashi | 23.7269,90.3887",
            "Civil Engineering Building | Main Campus | 23.7261,90.3929",
            "Mechanical & Architecture | Central Complex | 23.7254,90.3916",
            "Registrar & Auditorium | Polashi Circle | 23.7265,90.3919"
        )),
        u("ju", "Jahangirnagar University", "JU", "Savar, Dhaka", AdmissionCategory.GENERAL, 23.8802, 90.2673, "Savar, Dhaka 1342", "https://admission.juniv.edu", listOf(
            "New Arts Building | Central Campus | 23.8812,90.2665",
            "Math & Physical Sciences | Wazed Miah Center | 23.8789,90.2692",
            "IBA-JU & Business | Central Road | 23.8807,90.2678"
        )),
        u("cu", "University of Chittagong", "CU", "Chattogram", AdmissionCategory.GENERAL, 22.4716, 91.7877, "Hathazari, Chattogram 4331", "https://admission.cu.ac.bd", listOf(
            "Administrative Building | Central Campus | 22.4715,91.7879",
            "Science & IT Faculty | Jamal Nazrul Building | 22.4699,91.7924",
            "Arts & Humanities | Old Arts Building | 22.4728,91.7858"
        )),
        u("jnu", "Jagannath University", "JnU", "Dhaka", AdmissionCategory.GENERAL, 23.7086, 90.4113, "Chittaranjan Ave, Sadarghat, Dhaka", "https://jnu.ac.bd", listOf(
            "Science Building | Central Campus | 23.7088,90.4116",
            "New Academic Building | Business & Law | 23.7082,90.4110"
        )),
        u("bup", "Bangladesh Univ. of Professionals", "BUP", "Dhaka", AdmissionCategory.GENERAL, 23.8398, 90.3578, "Mirpur Cantonment, Dhaka 1216", "https://admission.bup.edu.bd", listOf(
            "Academic Building | Mirpur Cantt | 23.8401,90.3576",
            "FBS & FST Annex | Central Block | 23.8394,90.3581"
        )),
        u("ku", "Khulna University", "KU", "Khulna", AdmissionCategory.GENERAL, 22.8022, 89.5340, "Sher-e-Bangla Road, Khulna 9208", "https://ku.ac.bd", listOf(
            "Academic Building 1 & 2 | Central Campus | 22.8024,89.5343",
            "Acharya Prafulla Bhaban | Science | 22.8016,89.5335"
        )),
        u("kuet", "Khulna Univ. of Engineering & Tech", "KUET", "Khulna", AdmissionCategory.ENGINEERING, 22.9006, 89.5024, "Fulbarigate, Khulna 9203", "https://admissionckruet.ac.bd", listOf(
            "Academic Building (CSE/EEE/CE) | Main Campus | 22.9003,89.5025",
            "Administrative Building | Fulbarigate | 22.8995,89.5018"
        )),
        u("cuet", "Chittagong Univ. of Engineering & Tech", "CUET", "Chattogram", AdmissionCategory.ENGINEERING, 22.4619, 91.9711, "Raozan, Chattogram 4349", "https://cuet.ac.bd", listOf(
            "Academic Building 1–3 | Main Campus | 22.4622,91.9714",
            "Central Auditorium & Admin | CUET Plaza | 22.4614,91.9708"
        )),
        u("duet", "Dhaka Univ. of Engineering & Tech", "DUET", "Gazipur", AdmissionCategory.ENGINEERING, 24.0185, 90.4182, "Gazipur 1707", "https://admission.duetbd.org", listOf(
            "Old & New Academic Buildings | Gazipur | 24.0187,90.4185",
            "Administrative Building | Main Gate | 24.0180,90.4178"
        )),
        u("butex", "Bangladesh Univ. of Textiles", "BUTEX", "Dhaka", AdmissionCategory.ENGINEERING, 23.7604, 90.3999, "Tejgaon, Dhaka 1208", "https://www.butex.edu.bd", listOf(
            "Main Academic Building | Tejgaon | 23.7606,90.4001",
            "Textile Engineering Lab Complex | South Block | 23.7600,90.3995"
        )),
        u("mist", "Military Inst. of Science & Tech", "MIST", "Dhaka", AdmissionCategory.ENGINEERING, 23.8376, 90.3579, "Mirpur Cantonment, Dhaka 1216", "https://admission.mist.ac.bd", listOf(
            "Tower Building (CSE, EEE, CE) | Main Campus | 23.8378,90.3577",
            "Faculty of Arch & ME | Annex | 23.8371,90.3583"
        )),
        u("iut", "Islamic Univ. of Technology (OIC)", "IUT", "Gazipur", AdmissionCategory.ENGINEERING, 23.9481, 90.3793, "Board Bazar, Gazipur 1704", "https://admission.iutoic-dhaka.edu", listOf(
            "Academic Building 1 & 2 | OIC Campus | 23.9483,90.3795",
            "Central Auditorium | Administrative Block | 23.9477,90.3789"
        )),
        u("bmu", "Bangladesh Maritime University", "BMU", "Dhaka", AdmissionCategory.ENGINEERING, 23.8211, 90.3654, "Pallabi, Mirpur 12, Dhaka", "https://applyonline.bmu.edu.bd", listOf(
            "Temporary Academic Campus | Mirpur 12 | 23.8213,90.3656"
        )),
        u("aaub", "Aviation & Aerospace Univ., Bangladesh", "AAUB", "Dhaka", AdmissionCategory.ENGINEERING, 23.8414, 90.3958, "Tejgaon / Lalmonirhat Campus", "https://admission.aaub.edu.bd", listOf(
            "Dhaka Academic Campus | Old Airport | 23.8415,90.3959",
            "Lalmonirhat Permanent Campus | Airport Road | 25.8878,89.4310"
        )),
        u("afmc", "Armed Forces Medical College", "AFMC", "Dhaka", AdmissionCategory.MEDICAL, 23.8136, 90.4005, "Dhaka Cantonment, Dhaka 1206", "https://afmc.edu.bd", listOf(
            "Academic Block | Dhaka Cantt | 23.8138,90.4007"
        )),
        u("dgme", "Dhaka Medical College (DGME)", "DMC", "Dhaka", AdmissionCategory.MEDICAL, 23.7259, 90.3976, "Secretariat Rd, Dhaka 1000", "https://dgme.gov.bd", listOf(
            "Main Academic Building | Bakshibazar | 23.7261,90.3978"
        )),
        u("nu", "National University", "NU", "Gazipur", AdmissionCategory.GENERAL, 23.9498, 90.3812, "Board Bazar, Gazipur 1704", "https://app1.nu.edu.bd", listOf(
            "Academic & Admin Building | Gazipur | 23.9501,90.3814"
        )),
        u("bou", "Bangladesh Open University", "BOU", "Gazipur", AdmissionCategory.GENERAL, 23.9475, 90.3765, "Board Bazar, Gazipur 1705", "https://www.bou.ac.bd", listOf(
            "Headquarters | Gazipur | 23.9478,90.3767"
        )),
        u("iu", "Islamic University, Kushtia", "IU", "Kushtia", AdmissionCategory.GST, 23.7229, 89.1526, "Shantidanga, Kushtia 7003", "https://admission.iu.ac.bd", listOf(
            "Applied Science & Tech | Main Campus | 23.7232,89.1529",
            "Arts & Business Faculty | Central Road | 23.7224,89.1521"
        )),
        u("cou", "Comilla University", "CoU", "Cumilla", AdmissionCategory.GST, 23.4184, 91.1369, "Kotbari, Cumilla 3506", "https://www.cou.ac.bd", listOf(
            "Science & Engg Faculty | Kotbari | 23.4186,91.1372",
            "Admin Building | Central Hill | 23.4180,91.1365"
        )),
        u("brur", "Begum Rokeya University, Rangpur", "BRUR", "Rangpur", AdmissionCategory.GST, 25.7176, 89.2602, "Park More, Rangpur 5400", "https://www.brur.ac.bd", listOf(
            "Academic Building 1–4 | Central | 25.7178,89.2605"
        )),
        u("bu", "University of Barishal", "BU", "Barishal", AdmissionCategory.GST, 22.6597, 90.3611, "Kornokathi, Barishal 8254", "https://admission.bu.ac.bd", listOf(
            "Academic Building 1 & 2 | Kornokathi | 22.6600,90.3614"
        )),
        u("jkkniu", "Jatiya Kabi Kazi Nazrul Islam Univ.", "JKKNIU", "Mymensingh", AdmissionCategory.GST, 24.5818, 90.3761, "Trishal, Mymensingh 2224", "https://www.jkkniu.edu.bd", listOf(
            "Science & Engg Building | Trishal | 24.5820,90.3764"
        )),
        u("rub", "Rabindra University, Bangladesh", "RUB", "Sirajganj", AdmissionCategory.GST, 24.1695, 89.5919, "Shahjadpur, Sirajganj 6770", "https://rub.ac.bd", listOf(
            "Academic Campus | Shahjadpur | 24.1697,89.5921"
        ))
    )

    fun scienceTechAgriAndPrivate(): List<UniversityEntity> = listOf(
        // Science & Technology
        u("sust", "Shahjalal Univ. of Science & Tech", "SUST", "Sylhet", AdmissionCategory.SCIENCE_TECH, 24.9172, 91.8319, "Kumargaon, Sylhet 3114", "https://www.sust.edu", listOf(
            "IICT & Academic Building A | Central Plaza | 24.9182,91.8312",
            "Academic Building B & C | Kilo Road | 24.9195,91.8325"
        )),
        u("hstu", "Hajee Mohammad Danesh Sci & Tech Univ.", "HSTU", "Dinajpur", AdmissionCategory.SCIENCE_TECH, 25.6967, 88.6552, "Basherhat, Dinajpur 5200", "https://www.hstu.ac.bd", listOf(
            "Wazed Building (CSE/EEE) | Central Campus | 25.6970,88.6555",
            "Agriculture Faculty | North Campus | 25.6961,88.6548"
        )),
        u("just", "Jashore Univ. of Science & Tech", "JUST", "Jashore", AdmissionCategory.SCIENCE_TECH, 23.2333, 89.1254, "Churamankathi, Jashore 7408", "https://www.just.edu.bd", listOf(
            "Academic Building | Main Campus | 23.2336,89.1257"
        )),
        u("mbstu", "Mawlana Bhashani Sci & Tech Univ.", "MBSTU", "Tangail", AdmissionCategory.SCIENCE_TECH, 24.2345, 89.8906, "Santosh, Tangail 1902", "https://mbstu.ac.bd/admission", listOf(
            "Academic Building (CSE/ICT) | Santosh | 24.2348,89.8909"
        )),
        u("nstu", "Noakhali Sci & Tech Univ.", "NSTU", "Noakhali", AdmissionCategory.SCIENCE_TECH, 22.7920, 91.1029, "Sonapur, Noakhali 3814", "https://www.nstu.edu.bd", listOf(
            "Academic Building 1–3 | Sonapur | 22.7923,91.1032"
        )),
        u("pust", "Pabna Univ. of Science & Tech", "PUST", "Pabna", AdmissionCategory.SCIENCE_TECH, 24.0127, 89.2797, "Rajapur, Pabna 6600", "https://www.pust.ac.bd", listOf(
            "Science & Engineering Complex | Rajapur | 24.0130,89.2800"
        )),
        u("gsu", "Gopalganj Sci & Tech Univ. (BSMRSTU)", "GSTU", "Gopalganj", AdmissionCategory.SCIENCE_TECH, 22.9660, 89.8172, "Gobra, Gopalganj 8100", "https://www.bsmrstu.edu.bd", listOf(
            "Academic Building | Gobra Campus | 22.9663,89.8175"
        )),
        u("rmstu", "Rangamati Sci & Tech Univ.", "RMSTU", "Rangamati", AdmissionCategory.SCIENCE_TECH, 22.6259, 92.1920, "Jhagrabil, Rangamati 4500", "https://www.rmstu.ac.bd", listOf(
            "Main Campus | Jhagrabil | 22.6261,92.1922"
        )),
        u("bdu", "Univ. of Frontier Tech (ex-BDU)", "UFTB", "Kaliakoir", AdmissionCategory.SCIENCE_TECH, 24.0954, 90.2216, "Kaliakoir, Gazipur 1750", "https://bdu.ac.bd", listOf(
            "Academic Building | Kaliakoir | 24.0956,90.2218"
        )),
        u("cstu", "Chandpur Sci & Tech Univ.", "CSTU", "Chandpur", AdmissionCategory.SCIENCE_TECH, 23.2351, 90.6634, "Wapda Gate, Chandpur 3600", "https://cstu.ac.bd", listOf(
            "Academic Building | Chandpur | 23.2353,90.6636"
        )),
        u("sstu", "Sunamganj Sci & Tech Univ.", "SSTU", "Sunamganj", AdmissionCategory.SCIENCE_TECH, 24.9803, 91.4046, "Shantiganj, Sunamganj", "https://sstu.ac.bd", listOf(
            "Academic Building | Shantiganj | 24.9805,91.4048"
        )),

        // Agriculture Cluster (9)
        u("bau", "Bangladesh Agricultural University", "BAU", "Mymensingh", AdmissionCategory.AGRICULTURE, 24.7244, 90.4372, "Mymensingh 2202", "https://acas.edu.bd", listOf(
            "Faculty of Agriculture | Central | 24.7245,90.4374",
            "Veterinary & Animal Husbandry | South | 24.7219,90.4388"
        )),
        u("gau", "Gazipur Agricultural Univ. (ex-BSMRAU)", "GAU", "Gazipur", AdmissionCategory.AGRICULTURE, 24.0378, 90.3976, "Salna, Gazipur 1706", "https://acas.edu.bd", listOf(
            "Faculty of Agriculture | Salna | 24.0380,90.3978"
        )),
        u("sau_dhaka", "Sher-e-Bangla Agricultural University", "SAU", "Dhaka", AdmissionCategory.AGRICULTURE, 23.7706, 90.3758, "Sher-e-Bangla Nagar, Dhaka 1207", "https://acas.edu.bd", listOf(
            "Academic Building | Agargaon | 23.7709,90.3761"
        )),
        u("cvasu", "Chattogram Veterinary & Animal Sci Univ.", "CVASU", "Chattogram", AdmissionCategory.AGRICULTURE, 22.3612, 91.8054, "Khulshi, Chattogram 4225", "https://acas.edu.bd", listOf(
            "Veterinary Medicine Complex | Khulshi | 22.3614,91.8056"
        )),
        u("pstu", "Patuakhali Sci & Tech Univ.", "PSTU", "Patuakhali", AdmissionCategory.AGRICULTURE, 22.4651, 90.3826, "Dumki, Patuakhali 8602", "https://admission.pstu.ac.bd", listOf(
            "Main Campus | Dumki | 22.4653,90.3828"
        )),
        u("syau", "Sylhet Agricultural University", "SyAU", "Sylhet", AdmissionCategory.AGRICULTURE, 24.9102, 91.9016, "Tilagarh, Sylhet 3100", "https://acas.edu.bd", listOf(
            "Agriculture Faculty | Tilagarh | 24.9104,91.9018"
        )),
        u("kau", "Khulna Agricultural University", "KAU", "Khulna", AdmissionCategory.AGRICULTURE, 22.8456, 89.5403, "Daulatpur, Khulna", "https://acas.edu.bd", listOf(
            "Temporary Campus | Sonadanga | 22.8458,89.5405"
        )),
        u("hau", "Habiganj Agricultural University", "HAU", "Habiganj", AdmissionCategory.AGRICULTURE, 24.3802, 91.4167, "Sadar, Habiganj", "https://acas.edu.bd", listOf(
            "Academic Campus | Habiganj | 24.3804,91.4169"
        )),
        u("krau", "Kurigram Agricultural University", "KrAU", "Kurigram", AdmissionCategory.AGRICULTURE, 25.8054, 89.6362, "Kurigram Sadar", "https://acas.edu.bd", listOf(
            "Academic Campus | Kurigram | 25.8056,89.6364"
        )),

        // Popular Private Universities
        u("nsu", "North South University", "NSU", "Dhaka", AdmissionCategory.PRIVATE, 23.8151, 90.4255, "Bashundhara R/A, Dhaka 1229", "https://admissions.northsouth.edu", listOf(
            "North & South Academic Blocks | Bashundhara | 23.8153,90.4257"
        )),
        u("bracu", "BRAC University", "BRACU", "Dhaka", AdmissionCategory.PRIVATE, 23.7732, 90.4246, "Kha 224, Merul Badda, Dhaka 1212", "https://applicant.bracu.ac.bd", listOf(
            "Permanent Campus | Merul Badda | 23.7734,90.4248"
        )),
        u("iub", "Independent University, Bangladesh", "IUB", "Dhaka", AdmissionCategory.PRIVATE, 23.8156, 90.4275, "Bashundhara R/A, Dhaka 1229", "https://admission.iub.edu.bd", listOf(
            "Main Campus | Plot 16 Aftab Uddin Rd | 23.8158,90.4277"
        )),
        u("aiub", "American International Univ.-Bangladesh", "AIUB", "Dhaka", AdmissionCategory.PRIVATE, 23.8221, 90.4274, "Kuratoli, Kuril, Dhaka 1229", "https://admission.aiub.edu", listOf(
            "Annex 1–7 | Kuratoli Campus | 23.8223,90.4276"
        )),
        u("ewu", "East West University", "EWU", "Dhaka", AdmissionCategory.PRIVATE, 23.7686, 90.4254, "Aftabnagar, Dhaka 1212", "https://admission.ewubd.edu", listOf(
            "Main Campus | Jahurul Islam City | 23.7688,90.4256"
        )),
        u("aust", "Ahsanullah Univ. of Science & Tech", "AUST", "Dhaka", AdmissionCategory.PRIVATE, 23.7639, 90.4066, "Tejgaon I/A, Dhaka 1208", "https://admission.aust.edu", listOf(
            "Main Academic Complex | Love Road | 23.7641,90.4068"
        )),
        u("uiu", "United International University", "UIU", "Dhaka", AdmissionCategory.PRIVATE, 23.7979, 90.4497, "Madani Ave, Vatara, Dhaka 1212", "https://admission.uiu.ac.bd", listOf(
            "Permanent Campus | United City | 23.7981,90.4499"
        )),
        u("diu", "Daffodil International University", "DIU", "Savar, Dhaka", AdmissionCategory.PRIVATE, 23.8768, 90.3204, "Birulia, Ashulia, Savar, Dhaka", "https://daffodilvarsity.edu.bd", listOf(
            "Knowledge Tower | Daffodil Smart City | 23.8770,90.3206"
        )),
        u("ulab", "Univ. of Liberal Arts Bangladesh", "ULAB", "Dhaka", AdmissionCategory.PRIVATE, 23.7545, 90.3547, "Beribadh, Mohammadpur, Dhaka", "https://oam.ulab.edu.bd", listOf(
            "Permanent Campus | Mohammadpur | 23.7547,90.3549"
        )),
        u("bubt", "Bangladesh Univ. of Business & Tech", "BUBT", "Dhaka", AdmissionCategory.PRIVATE, 23.8124, 90.3571, "Rupnagar, Mirpur-2, Dhaka 1216", "https://www.bubt.edu.bd", listOf(
            "Academic Buildings 1–3 | Rupnagar | 23.8126,90.3573"
        )),
        u("vu", "Varendra University", "VU", "Rajshahi", AdmissionCategory.PRIVATE, 24.3765, 88.6502, "Bypass Road, Chandrima, Rajshahi", "https://vu.edu.bd", listOf(
            "Permanent Campus | Chandrima, Rajshahi | 24.3767,88.6504"
        )),
        u("bauet", "Bangladesh Army Univ. of Engg & Tech", "BAUET", "Natore", AdmissionCategory.PRIVATE, 24.3075, 88.9722, "Qadirabad Cantt, Natore 6431", "https://admission.bauet.ac.bd", listOf(
            "Academic Complex | Qadirabad Cantt | 24.3077,88.9724"
        )),
        u("iiuc", "International Islamic Univ. Chittagong", "IIUC", "Chattogram", AdmissionCategory.PRIVATE, 22.4970, 91.7212, "Kumira, Sitakunda, Chattogram", "https://www.iiuc.ac.bd", listOf(
            "Permanent Campus | Kumira | 22.4972,91.7214"
        ))
    )
}
