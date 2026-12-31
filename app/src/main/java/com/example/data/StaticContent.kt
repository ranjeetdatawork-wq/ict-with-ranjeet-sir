package com.example.data

object StaticContent {
    val storeItems: List<StoreItem> = listOf(
        StoreItem(9, "Class 9 Short notes + Question bank", price = 299),
        StoreItem(10, "Class 10 Short notes + Question bank", price = 399),
        StoreItem(11, "Class 11 Short notes + Question bank", price = 499),
        StoreItem(12, "Class 12 Short notes + Question bank", price = 599)
    )

    val cbseLinks: List<CbseClassLinks> = listOf(
        CbseClassLinks(
            title = "Class 9 (IT 402)",
            links = listOf(
                CbseLink(
                    "Syllabus 2026–27",
                    "https://cbseacademic.nic.in/web_material/Curriculum27/sec/402-IT-IX.pdf"
                )
            ),
            note = "No board paper for class 9. The school sets the exam."
        ),
        CbseClassLinks(
            title = "Class 10 (IT 402)",
            links = listOf(
                CbseLink(
                    "Sample paper 2026–27",
                    "https://skilleducation.cbseit.in/web_material/sample_question_papers/2026-2027/X/402_Information_Tech_SQP.pdf"
                ),
                CbseLink(
                    "Marking scheme (solutions)",
                    "https://skilleducation.cbseit.in/web_material/sample_question_papers/2026-2027/X/402_Information_Tech_MS.pdf"
                ),
                CbseLink(
                    "Previous year papers",
                    "https://www.cbse.gov.in/cbsenew/question-paper.html"
                )
            )
        ),
        CbseClassLinks(
            title = "Class 11 (CS 083)",
            links = listOf(
                CbseLink(
                    "Syllabus 2026–27",
                    "https://cbseacademic.nic.in/web_material/CurriculumMain27/SecPart2/Computer_Science_SecP2_2026-27.pdf"
                )
            ),
            note = "No board paper for class 11. The school sets the exam."
        ),
        CbseClassLinks(
            title = "Class 12 (CS 083)",
            links = listOf(
                CbseLink(
                    "Syllabus 2026–27",
                    "https://cbseacademic.nic.in/web_material/CurriculumMain27/SecPart2/Computer_Science_SecP2_2026-27.pdf"
                ),
                CbseLink(
                    "Sample paper 2026–27",
                    "https://cbseacademic.nic.in/web_material/SQP/ClassXII_2026_27/ComputerScience-SQP.pdf"
                ),
                CbseLink(
                    "Marking scheme (solutions)",
                    "https://cbseacademic.nic.in/web_material/SQP/ClassXII_2026_27/ComputerScience-MS.pdf"
                ),
                CbseLink(
                    "Previous year papers",
                    "https://www.cbse.gov.in/cbsenew/question-paper.html"
                )
            )
        )
    )

    val it802SyllabusLinksClass11: List<CbseLink> = listOf(
        CbseLink(
            "Official syllabus 2026–27",
            "https://cbseacademic.nic.in/web_material/Curriculum27/SrSec/802-IT.pdf"
        )
    )

    val it802SyllabusLinksClass12: List<CbseLink> = listOf(
        CbseLink(
            "Official syllabus 2026–27",
            "https://cbseacademic.nic.in/web_material/Curriculum27/SrSec/802-IT.pdf"
        ),
        CbseLink(
            "Official sample papers",
            "https://skilleducation.cbseit.in/sample-question-papers.html"
        ),
        CbseLink(
            "Marking scheme 2026–27",
            "https://skilleducation.cbseit.in/web_material/sample_question_papers/2026-2027/XII/802_INFORMATION_TECHNOLOGY_MS.pdf"
        )
    )

    val infoSections: List<InfoSection> = listOf(
        InfoSection(
            title = "About us",
            paragraphs = listOf(
                "ICT with Ranjeet Sir offers Information Technology (402) classes for CBSE classes 9 and 10, and Computer Science (083) classes for classes 11 and 12.",
                "Contact: WhatsApp 8707520083"
            )
        ),
        InfoSection(
            title = "Terms and conditions",
            bullets = listOf(
                "Fee: ₹500 per month for classes 9 and 10, ₹750 per month for classes 11 and 12.",
                "Batch: Monday to Saturday, 6 pm to 7 pm. Any change will be informed to students.",
                "Students under 18 should join with a parent’s permission.",
                "Fee once paid will not be refunded.",
                "Ask about the leave rules before you pay.",
                "Marks or results are not guaranteed."
            )
        ),
        InfoSection(
            title = "Privacy",
            paragraphs = listOf(
                "Enrolment form requests submitted with parent/guardian consent are stored securely in Firebase Firestore and can only be viewed by Ranjeet Sir (techguruwrs@gmail.com). Other students cannot read your enrolment details.",
                "Reviews and Notes Store orders are prepared as a WhatsApp message, which you choose to send. Ranjeet Sir uses them to contact you about the course. To have your data deleted, message WhatsApp 8707520083."
            )
        ),
        InfoSection(
            title = "Disclaimer",
            paragraphs = listOf(
                "This is a private coaching app. It is not affiliated with or approved by CBSE or NCERT. Check the latest syllabus and exam rules on the official CBSE website. Practice questions may contain errors; please report them."
            )
        ),
        InfoSection(
            title = "Copyright",
            paragraphs = listOf(
                "© 2026 ICT with Ranjeet Sir. The photo and the course material written for this app may not be copied or resold without permission. CBSE and NCERT names belong to their owners."
            )
        )
    )
}
