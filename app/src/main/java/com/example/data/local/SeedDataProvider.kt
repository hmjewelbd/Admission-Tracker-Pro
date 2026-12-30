package com.example.data.local

import com.example.data.model.AdmissionCategory
import com.example.data.model.ContactCategory
import com.example.data.model.NoticeStatus
import com.example.data.model.TransportMode

object SeedDataProvider {

    fun initialNotices(): List<NoticeEntity> = listOf(
        NoticeEntity(
            id = "du_2026_27",
            universityId = "du",
            universityName = "University of Dhaka",
            universityShort = "DU",
            title = "DU Undergraduate Admission 2026-27",
            unit = "Science, Arts & Law, Business, Fine Arts",
            category = AdmissionCategory.GENERAL.name,
            applicationStart = "2026-12-10",
            applicationDeadline = "2027-01-08",
            examDate = "2027-01-25",
            applicationFee = "BDT 1,050",
            eligibility = "HSC 2026 passed; Unit-wise minimum GPA 7.50–8.00",
            officialUrl = "https://admission.eis.du.ac.bd",
            sourceUrl = "https://admission-calendar.com/",
            summary = "Online application via DU EIS portal. Admit card download opens 7 days prior to exam.",
            status = NoticeStatus.CLOSING_SOON.name
        ),
        NoticeEntity(
            id = "ru_2026_27",
            universityId = "ru",
            universityName = "University of Rajshahi",
            universityShort = "RU",
            title = "RU Undergraduate Admission 2026-27",
            unit = "Unit A (Arts), Unit B (Commerce), Unit C (Science)",
            category = AdmissionCategory.GENERAL.name,
            applicationStart = "2026-12-20",
            applicationDeadline = "2027-01-18",
            examDate = "2027-02-14",
            applicationFee = "BDT 1,320",
            eligibility = "Primary selection followed by final application; SSC+HSC GPA 7.00–8.00",
            officialUrl = "https://admission.ru.ac.bd",
            sourceUrl = "https://admission-calendar.com/",
            summary = "MCQ exam at RU campus and regional centers. 2nd time allowed.",
            status = NoticeStatus.OPEN.name
        ),
        NoticeEntity(
            id = "buet_2026_27",
            universityId = "buet",
            universityName = "Bangladesh University of Engineering & Technology",
            universityShort = "BUET",
            title = "BUET Pre-Selection & Final Admission 2026-27",
            unit = "Group Ka (Engg/URP) & Group Kha (Arch)",
            category = AdmissionCategory.ENGINEERING.name,
            applicationStart = "2026-12-26",
            applicationDeadline = "2027-01-14",
            examDate = "2027-02-06",
            applicationFee = "BDT 1,200",
            eligibility = "HSC 2026 Science; GPA 5.00 with Math, Physics, Chemistry >= 278/300",
            officialUrl = "https://ugadmission.buet.ac.bd",
            sourceUrl = "https://admission-calendar.com/",
            summary = "Preliminary MCQ screening followed by written admission test at BUET campus.",
            status = NoticeStatus.OPEN.name
        ),
        NoticeEntity(
            id = "ruet_ckruet_2026_27",
            universityId = "ruet",
            universityName = "RUET, KUET & CUET Engineering Cluster",
            universityShort = "CKRUET",
            title = "Engineering Cluster Admission 2026-27",
            unit = "Group Ka & Group Kha (Arch)",
            category = AdmissionCategory.ENGINEERING.name,
            applicationStart = "2026-12-28",
            applicationDeadline = "2027-01-22",
            examDate = "2027-02-20",
            applicationFee = "BDT 1,200",
            eligibility = "HSC 2026 Science; GPA 4.50+ and required marks in Math, Physics, Chem, English",
            officialUrl = "https://admissionckruet.ac.bd",
            sourceUrl = "https://admission-calendar.com/",
            summary = "Combined admission test across CUET, KUET, and RUET exam centers.",
            status = NoticeStatus.OPEN.name
        ),
        NoticeEntity(
            id = "medical_mbbs_2026_27",
            universityId = "dghs",
            universityName = "DGME Medical & Dental Admission",
            universityShort = "MBBS",
            title = "MBBS Government & Private Medical Admission 2026-27",
            unit = "MBBS Admission Test",
            category = AdmissionCategory.MEDICAL.name,
            applicationStart = "2026-12-15",
            applicationDeadline = "2027-01-05",
            examDate = "2027-01-17",
            applicationFee = "BDT 1,000",
            eligibility = "SSC+HSC combined GPA 9.00; Biology GPA >= 4.00",
            officialUrl = "http://dgme.teletalk.com.bd",
            sourceUrl = "https://admission-calendar.com/",
            summary = "100-mark MCQ exam nationwide. Teletalk online form & fee submission.",
            status = NoticeStatus.CLOSING_SOON.name
        ),
        NoticeEntity(
            id = "gst_2026_27",
            universityId = "gst",
            universityName = "GST 24 Public Universities Cluster",
            universityShort = "GST",
            title = "GST Integrated Admission 2026-27",
            unit = "Unit A (Science), Unit B (Humanities), Unit C (Business)",
            category = AdmissionCategory.GST.name,
            applicationStart = "2027-01-10",
            applicationDeadline = "2027-02-05",
            examDate = "2027-03-07",
            applicationFee = "BDT 1,500",
            eligibility = "Combined GPA 6.50–8.00 depending on stream; 2nd time allowed",
            officialUrl = "https://gstadmission.ac.bd",
            sourceUrl = "https://admission-calendar.com/",
            summary = "Single admission test for 24 general and science & technology universities.",
            status = NoticeStatus.UPCOMING.name
        ),
        NoticeEntity(
            id = "agri_2026_27",
            universityId = "bau",
            universityName = "9 Agricultural Universities Cluster",
            universityShort = "AGRI",
            title = "Agricultural Cluster Admission 2026-27",
            unit = "Combined Agriculture Unit",
            category = AdmissionCategory.AGRICULTURE.name,
            applicationStart = "2027-01-12",
            applicationDeadline = "2027-02-12",
            examDate = "2027-03-14",
            applicationFee = "BDT 1,200",
            eligibility = "SSC+HSC GPA 8.00 (without 4th subject); Science group",
            officialUrl = "https://acas.edu.bd",
            sourceUrl = "https://admission-calendar.com/",
            summary = "Covers BAU, BSMRAU, SAU, CVASU, and 5 agricultural universities.",
            status = NoticeStatus.UPCOMING.name
        ),
        NoticeEntity(
            id = "ju_2026_27",
            universityId = "ju",
            universityName = "Jahangirnagar University",
            universityShort = "JU",
            title = "JU Undergraduate Admission 2026-27",
            unit = "Units A, B, C, D, E, IBA",
            category = AdmissionCategory.GENERAL.name,
            applicationStart = "2026-12-22",
            applicationDeadline = "2027-01-20",
            examDate = "2027-02-09",
            applicationFee = "BDT 900",
            eligibility = "Unit-specific SSC+HSC GPA 6.50–8.00; 2nd time allowed",
            officialUrl = "https://juniv-admission.org",
            sourceUrl = "https://admission-calendar.com/",
            summary = "Shift-based MCQ test held at Savar campus.",
            status = NoticeStatus.OPEN.name
        ),
        NoticeEntity(
            id = "cu_2026_27",
            universityId = "cu",
            universityName = "University of Chittagong",
            universityShort = "CU",
            title = "CU Undergraduate Admission 2026-27",
            unit = "Units A, B, C, D",
            category = AdmissionCategory.GENERAL.name,
            applicationStart = "2026-12-29",
            applicationDeadline = "2027-01-28",
            examDate = "2027-02-27",
            applicationFee = "BDT 1,000",
            eligibility = "Unit-wise GPA 7.00–8.25; 2nd time allowed",
            officialUrl = "https://admission.cu.ac.bd",
            sourceUrl = "https://admission-calendar.com/",
            summary = "Exam held at CU campus plus Dhaka & Rajshahi divisional centers.",
            status = NoticeStatus.OPEN.name
        )
    )

    fun initialUniversities(): List<UniversityEntity> = listOf(
        UniversityEntity(
            id = "ru",
            name = "University of Rajshahi",
            shortName = "RU",
            city = "Rajshahi",
            category = AdmissionCategory.GENERAL.name,
            latitude = 24.3685,
            longitude = 88.6378,
            address = "Motihar, Rajshahi 6205",
            website = "https://admission.ru.ac.bd",
            departments = listOf(
                "Administrative Building (Admission Office) | Administration Zone | 24.3694,88.6368",
                "Dept. of CSE & EEE | 4th Science Building | 24.3712,88.6391",
                "Faculty of Law & Arts | Rabindra Bhaban / Momtazuddin Building | 24.3681,88.6352",
                "Faculty of Business Studies | Rabindra Kala Bhaban | 24.3675,88.6384",
                "University Medical Center | East Campus Road | 24.3669,88.6410"
            )
        ),
        UniversityEntity(
            id = "ruet",
            name = "Rajshahi University of Engineering & Technology",
            shortName = "RUET",
            city = "Rajshahi",
            category = AdmissionCategory.ENGINEERING.name,
            latitude = 24.3636,
            longitude = 88.6284,
            address = "Talaimari, Kazla, Rajshahi 6204",
            website = "https://admission.ruet.ac.bd",
            departments = listOf(
                "Administrative Building | Main Gate Campus | 24.3639,88.6280",
                "Dept. of CSE & ECE | Academic Building 2 | 24.3646,88.6295",
                "Dept. of Civil & Mechanical | Central Academic Zone | 24.3632,88.6291",
                "Central Auditorium & Exam Hall | RUET Center | 24.3641,88.6288"
            )
        ),
        UniversityEntity(
            id = "du",
            name = "University of Dhaka",
            shortName = "DU",
            city = "Dhaka",
            category = AdmissionCategory.GENERAL.name,
            latitude = 23.7340,
            longitude = 90.3928,
            address = "Nilkhet Road, Dhaka 1000",
            website = "https://admission.eis.du.ac.bd",
            departments = listOf(
                "Registrar & Admission Office | Administrative Building | 23.7336,90.3924",
                "Science Unit (Curzon Hall) | Curzon Hall Campus | 23.7273,90.4017",
                "Arts & Law Unit (Kala Bhaban) | Arts Faculty | 23.7338,90.3929",
                "Business Studies Faculty (FBS) | Mall Chattar | 23.7347,90.3911",
                "TSC & Exam Information Desk | TSC Intersection | 23.7327,90.3958"
            )
        ),
        UniversityEntity(
            id = "buet",
            name = "Bangladesh University of Engineering & Technology",
            shortName = "BUET",
            city = "Dhaka",
            category = AdmissionCategory.ENGINEERING.name,
            latitude = 23.7266,
            longitude = 90.3927,
            address = "Polashi, Dhaka 1000",
            website = "https://ugadmission.buet.ac.bd",
            departments = listOf(
                "ECE Building (CSE, EEE) | West Palashi | 23.7269,90.3887",
                "Civil Engineering Building | Main Campus | 23.7261,90.3929",
                "Mechanical & Architecture | Central Academic Complex | 23.7254,90.3916",
                "Registrar Office & Auditorium | Polashi Circle | 23.7265,90.3919"
            )
        ),
        UniversityEntity(
            id = "ju",
            name = "Jahangirnagar University",
            shortName = "JU",
            city = "Savar, Dhaka",
            category = AdmissionCategory.GENERAL.name,
            latitude = 23.8802,
            longitude = 90.2673,
            address = "Savar, Dhaka 1342",
            website = "https://juniv-admission.org",
            departments = listOf(
                "New Arts & Humanities Building | Central Campus | 23.8812,90.2665",
                "Mathematical & Physical Sciences | Wazed Miah Science Center | 23.8789,90.2692",
                "IBA-JU & Business Faculty | Central Road | 23.8807,90.2678"
            )
        ),
        UniversityEntity(
            id = "cu",
            name = "University of Chittagong",
            shortName = "CU",
            city = "Chattogram",
            category = AdmissionCategory.GENERAL.name,
            latitude = 22.4716,
            longitude = 91.7877,
            address = "Hathazari, Chattogram 4331",
            website = "https://admission.cu.ac.bd",
            departments = listOf(
                "Administrative Building | Central Campus | 22.4715,91.7879",
                "Science & IT Faculty | Dr. Jamal Nazrul Building | 22.4699,91.7924",
                "Arts & Humanities Faculty | Old Arts Building | 22.4728,91.7858"
            )
        ),
        UniversityEntity(
            id = "kuet",
            name = "Khulna University of Engineering & Technology",
            shortName = "KUET",
            city = "Khulna",
            category = AdmissionCategory.ENGINEERING.name,
            latitude = 22.9006,
            longitude = 89.5024,
            address = "Fulbarigate, Khulna 9203",
            website = "https://admissionckruet.ac.bd",
            departments = listOf(
                "Academic Building (CSE, EEE, Civil) | Main Campus | 22.9003,89.5025",
                "Administrative Building | Fulbarigate Gate | 22.8995,89.5018"
            )
        ),
        UniversityEntity(
            id = "sust",
            name = "Shahjalal University of Science & Technology",
            shortName = "SUST",
            city = "Sylhet",
            category = AdmissionCategory.SCIENCE_TECH.name,
            latitude = 24.9172,
            longitude = 91.8319,
            address = "Kumargaon, Sylhet 3114",
            website = "https://gstadmission.ac.bd",
            departments = listOf(
                "IICT & Academic Building A | Central Plaza | 24.9182,91.8312",
                "Academic Building B & C | Kilo Road Campus | 24.9195,91.8325"
            )
        ),
        UniversityEntity(
            id = "bau",
            name = "Bangladesh Agricultural University",
            shortName = "BAU",
            city = "Mymensingh",
            category = AdmissionCategory.AGRICULTURE.name,
            latitude = 24.7244,
            longitude = 90.4372,
            address = "Mymensingh 2202",
            website = "https://acas.edu.bd",
            departments = listOf(
                "Faculty of Agriculture & Shilpacharya Auditorium | Central | 24.7245,90.4374",
                "Veterinary & Animal Husbandry | South Campus | 24.7219,90.4388"
            )
        )
    )

    fun initialTransportRoutes(): List<TransportEntity> = listOf(
        TransportEntity(
            id = "raj_dhaka_banalata",
            originCity = "Rajshahi",
            destinationCity = "Dhaka (DU / BUET / JU)",
            universityName = "DU, BUET, JU, DMC",
            mode = TransportMode.TRAIN.name,
            carrierName = "Banalata Express (Non-stop)",
            departurePoint = "Rajshahi Railway Station",
            schedule = "Departs 07:00 AM (Except Friday) | Return 01:30 PM from Kamalapur",
            duration = "4h 25m",
            fareRange = "BDT 385 – 875",
            notes = "Fastest train to Dhaka Airport & Kamalapur; ideal for DU/BUET/JU exams."
        ),
        TransportEntity(
            id = "raj_dhaka_silkcity",
            originCity = "Rajshahi",
            destinationCity = "Dhaka (DU / BUET / JU)",
            universityName = "DU, BUET, JU, JnU",
            mode = TransportMode.TRAIN.name,
            carrierName = "Silkcity / Padma / Dhumketu Express",
            departurePoint = "Rajshahi Railway Station",
            schedule = "Silkcity 07:40 AM | Padma 04:00 PM | Dhumketu 11:20 PM",
            duration = "5h 15m",
            fareRange = "BDT 340 – 1,180",
            notes = "Dhumketu overnight train arrives early morning at Airport/Kamalapur."
        ),
        TransportEntity(
            id = "raj_dhaka_bus",
            originCity = "Rajshahi",
            destinationCity = "Dhaka (DU / BUET / JU)",
            universityName = "DU, BUET, JU, Private",
            mode = TransportMode.BUS.name,
            carrierName = "Desh Travels / Grameen Travels / National Travels / Hanif",
            departurePoint = "Shiroil Bus Stand / Vodra / Kashiadanga",
            schedule = "Every 30 mins (05:30 AM – 11:45 PM)",
            duration = "5h 30m – 6h 30m",
            fareRange = "BDT 690 – 1,400",
            notes = "Via Jamuna Bridge; stops at Gabtoli, Kalyanpur, Mohakhali, Abdullahpur."
        ),
        TransportEntity(
            id = "raj_khulna_train",
            originCity = "Rajshahi",
            destinationCity = "Khulna (KUET / KU)",
            universityName = "KUET, Khulna University",
            mode = TransportMode.TRAIN.name,
            carrierName = "Kapotaksha / Sagordari Express",
            departurePoint = "Rajshahi Railway Station",
            schedule = "Sagordari 06:40 AM | Kapotaksha 02:15 PM",
            duration = "5h 40m",
            fareRange = "BDT 310 – 720",
            notes = "Direct rail to Khulna; get down at Daulatpur/Khulna for KUET."
        ),
        TransportEntity(
            id = "raj_khulna_bus",
            originCity = "Rajshahi",
            destinationCity = "Khulna (KUET / KU)",
            universityName = "KUET, Khulna University",
            mode = TransportMode.BUS.name,
            carrierName = "Hanif / Tungipara / Royal Coach",
            departurePoint = "Shiroil / Talaimari",
            schedule = "Morning 07:00 AM, Noon 12:30 PM, Night 10:00 PM",
            duration = "6h 00m",
            fareRange = "BDT 650 – 1,100",
            notes = "Via Lalon Shah Bridge & Kushtia-Jhenaidah highway."
        ),
        TransportEntity(
            id = "raj_ctg_bus",
            originCity = "Rajshahi",
            destinationCity = "Chattogram (CU / CUET)",
            universityName = "CU, CUET",
            mode = TransportMode.BUS.name,
            carrierName = "Desh Travels / Shyamoli / Hanif",
            departurePoint = "Shiroil Bus Terminal",
            schedule = "Night Coaches: 07:30 PM, 08:30 PM, 09:30 PM",
            duration = "10h 30m",
            fareRange = "BDT 1,250 – 2,200",
            notes = "Direct overnight coach to Chattogram AK Khan / Dampara."
        ),
        TransportEntity(
            id = "raj_sylhet_bus",
            originCity = "Rajshahi",
            destinationCity = "Sylhet (SUST)",
            universityName = "SUST, SAU",
            mode = TransportMode.BUS.name,
            carrierName = "Shyamoli / Hanif / Ena Transport",
            departurePoint = "Shiroil / Vodra",
            schedule = "Night Coaches: 08:00 PM – 09:30 PM (or via Dhaka)",
            duration = "9h 30m",
            fareRange = "BDT 1,150 – 1,900",
            notes = "For frequent daytime departures, take Banalata to Airport Dhaka then Ena/train to Sylhet."
        ),
        TransportEntity(
            id = "raj_mymensingh_bus",
            originCity = "Rajshahi",
            destinationCity = "Mymensingh (BAU / JKKNIU)",
            universityName = "BAU, JKKNIU",
            mode = TransportMode.BUS.name,
            carrierName = "Rajshahi-Mymensingh Express / Shamim Enterprise",
            departurePoint = "Shiroil Bus Stand / Vodra",
            schedule = "07:00 AM, 09:30 AM, 09:00 PM",
            duration = "6h 30m",
            fareRange = "BDT 650 – 950",
            notes = "Direct via Tangail-Madhupur route to Maskanda/BAU Bypass."
        ),
        TransportEntity(
            id = "raj_kushtia_train",
            originCity = "Rajshahi",
            destinationCity = "Kushtia / Jashore (IU / JUST)",
            universityName = "Islamic University (IU), JUST",
            mode = TransportMode.TRAIN.name,
            carrierName = "Madhumati / Tungipara / Sagordari Express",
            departurePoint = "Rajshahi Railway Station",
            schedule = "06:40 AM, 02:15 PM, 03:30 PM",
            duration = "2h 30m – 4h 00m",
            fareRange = "BDT 180 – 450",
            notes = "Stop at Poradaha/Kushtia Court for IU, or Jashore Junction for JUST."
        ),
        TransportEntity(
            id = "raj_rangpur_train",
            originCity = "Rajshahi",
            destinationCity = "Rangpur / Dinajpur (BRUR / HSTU)",
            universityName = "BRUR, HSTU",
            mode = TransportMode.TRAIN.name,
            carrierName = "Borendra / Titumir / BanglaBandha Express",
            departurePoint = "Rajshahi Railway Station",
            schedule = "Titumir 06:20 AM | Borendra 03:00 PM | BanglaBandha 09:00 PM",
            duration = "5h 00m – 6h 30m",
            fareRange = "BDT 260 – 650",
            notes = "Via Santahar-Parbatipur; direct connection for Dinajpur (HSTU) and Rangpur."
        )
    )

    fun initialContacts(): List<ContactEntity> = listOf(
        ContactEntity(
            id = "national_999",
            title = "National Emergency Service",
            organization = "Bangladesh Police / Fire / Ambulance",
            category = ContactCategory.EMERGENCY.name,
            phone = "999",
            email = "info@nhd.gov.bd",
            hours = "24/7 Toll-Free"
        ),
        ContactEntity(
            id = "railway_131",
            title = "Bangladesh Railway Helpline",
            organization = "BR Ticket & Train Schedule Support",
            category = ContactCategory.TRANSIT.name,
            phone = "131",
            email = "support@eticket.railway.gov.bd",
            hours = "24/7 Helpline"
        ),
        ContactEntity(
            id = "ru_admission",
            title = "RU Admission Helpdesk",
            organization = "University of Rajshahi ICT Center",
            category = ContactCategory.ADMISSION.name,
            phone = "+880721711102",
            email = "admission@ru.ac.bd",
            hours = "09:00 AM – 05:00 PM"
        ),
        ContactEntity(
            id = "du_admission",
            title = "DU Central Admission Office",
            organization = "University of Dhaka",
            category = ContactCategory.ADMISSION.name,
            phone = "+8809666911463",
            email = "admission@eis.du.ac.bd",
            hours = "09:00 AM – 04:30 PM"
        ),
        ContactEntity(
            id = "buet_admission",
            title = "BUET UG Admission Desk",
            organization = "BUET Registrar Office",
            category = ContactCategory.ADMISSION.name,
            phone = "+88029665650",
            email = "ugadmission@buet.ac.bd",
            hours = "09:00 AM – 05:00 PM"
        ),
        ContactEntity(
            id = "gst_helpline",
            title = "GST Admission Technical Desk",
            organization = "GST Integrated Admission Committee",
            category = ContactCategory.ADMISSION.name,
            phone = "+8801700000000",
            email = "support@gstadmission.ac.bd",
            hours = "09:00 AM – 06:00 PM"
        ),
        ContactEntity(
            id = "rmch_medical",
            title = "Rajshahi Medical College Emergency",
            organization = "RMCH Emergency & Ambulance",
            category = ContactCategory.MEDICAL.name,
            phone = "+880721772150",
            email = "rmch@hospi.dghs.gov.bd",
            hours = "24/7 Emergency"
        )
    )
}
