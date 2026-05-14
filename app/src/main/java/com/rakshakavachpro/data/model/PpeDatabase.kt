package com.rakshakavachpro.data.model

object PpeDatabase {

    private val allProfiles = listOf(
        WorkProfile(
            workType = "Construction Worker",
            emoji = "🏗️",
            riskLevel = "High",
            description = "Works on building sites with heavy machinery and at heights",
            requiredPpe = listOf(
                PpeItem("Safety Helmet", "⛑️", "Protects from falling objects and head impacts", true, 40),
                PpeItem("Safety Vest", "🦺", "High-visibility vest for site identification", true, 20),
                PpeItem("Safety Gloves", "🧤", "Protects hands from cuts and abrasions", true, 20),
                PpeItem("Safety Boots", "👢", "Steel-toe boots for foot protection", true, 20),
                PpeItem("Safety Harness", "⚙️", "Fall protection for working at heights", true, 30),
                PpeItem("Safety Goggles", "🥽", "Protects eyes from dust and debris", false, 15)
            ),
            commonHazards = listOf("Falling objects", "Working at heights", "Heavy machinery", "Electrical hazards", "Slips and trips", "Structural collapse"),
            safetyPrecautions = listOf(
                "Always wear helmet on site", "Use fall protection above 2m height",
                "Never work under suspended loads", "Keep walkways clear at all times",
                "Follow lockout/tagout procedures", "Check equipment before use"
            ),
            emergencyMeasures = listOf(
                "Call 108 immediately for injuries", "Don't move injured person unless in danger",
                "Apply first aid for minor cuts", "Evacuate in case of structural instability",
                "Report all incidents within 24 hours"
            ),
            recommendedTraining = listOf("OSHA 30-Hour Construction", "Fall Protection", "First Aid & CPR", "Scaffolding Safety", "Excavation Safety")
        ),
        WorkProfile(
            workType = "Welder",
            emoji = "🔥",
            riskLevel = "High",
            description = "Works with extreme heat, UV radiation and toxic fumes",
            requiredPpe = listOf(
                PpeItem("Welding Shield", "🛡️", "Full-face protection from UV radiation and sparks", true, 40),
                PpeItem("Heat-Resistant Gloves", "🧤", "Protection from heat and molten metal splatter", true, 30),
                PpeItem("Welding Apron", "👔", "Flame-resistant apron to protect body", true, 20),
                PpeItem("Safety Boots", "👢", "Flame-resistant steel-toe boots", true, 20),
                PpeItem("Respirator", "😷", "Protection from welding fumes and gases", true, 30),
                PpeItem("Ear Protection", "🎧", "Protection from grinding and welding noise", false, 15)
            ),
            commonHazards = listOf("UV radiation burns", "Toxic fumes", "Fire and explosion", "Electric shock", "Burns from sparks", "Noise-induced hearing loss"),
            safetyPrecautions = listOf(
                "Ensure proper ventilation always", "Keep flammable materials away",
                "Never weld near pressurized containers", "Inspect cables and electrodes",
                "Use fire watch after welding", "Ground welding equipment properly"
            ),
            emergencyMeasures = listOf(
                "For burns: cool with water for 10 min", "For eye flash: seek immediate medical care",
                "For fume inhalation: fresh air immediately", "Have fire extinguisher accessible",
                "Know location of eyewash station"
            ),
            recommendedTraining = listOf("AWS Certified Welder", "Hot Work Safety", "Respiratory Protection", "Fire Safety", "First Aid")
        ),
        WorkProfile(
            workType = "Electrician",
            emoji = "⚡",
            riskLevel = "High",
            description = "Works with live electrical systems and high voltage equipment",
            requiredPpe = listOf(
                PpeItem("Insulated Gloves", "🧤", "Rated for voltage level being worked on", true, 40),
                PpeItem("Safety Helmet", "⛑️", "Non-conductive helmet with face shield", true, 30),
                PpeItem("Safety Shoes", "👢", "Electrical hazard rated insulated boots", true, 20),
                PpeItem("Arc Flash Suit", "🦺", "Protection from arc flash incidents", true, 40),
                PpeItem("Safety Goggles", "🥽", "Protection from arc flash and sparks", true, 20),
                PpeItem("Insulated Tools", "🔧", "Use only insulated hand tools", true, 20)
            ),
            commonHazards = listOf("Electric shock", "Arc flash", "Burns", "Falls from ladders", "Falling tools", "Electrical fire"),
            safetyPrecautions = listOf(
                "Always de-energize before work", "Use lockout/tagout procedures",
                "Test before touching — assume live", "Maintain safe working distance",
                "Never work alone on live circuits", "Use rubber insulating mats"
            ),
            emergencyMeasures = listOf(
                "Don't touch shocked person directly", "Disconnect power source first",
                "Call emergency services immediately", "Begin CPR if trained",
                "Do not apply water to electrical fires"
            ),
            recommendedTraining = listOf("NFPA 70E Electrical Safety", "Arc Flash Awareness", "Lockout/Tagout", "CPR & First Aid", "Ladder Safety")
        ),
        WorkProfile(
            workType = "Chemical Worker",
            emoji = "⚗️",
            riskLevel = "Critical",
            description = "Works with hazardous chemicals, acids, and toxic substances",
            requiredPpe = listOf(
                PpeItem("Full-Face Respirator", "😷", "Protection from toxic gases and vapors", true, 40),
                PpeItem("Chemical Suit", "🥼", "Full-body protection from chemical splashes", true, 40),
                PpeItem("Chemical Goggles", "🥽", "Sealed goggles for chemical splash protection", true, 30),
                PpeItem("Chemical Gloves", "🧤", "Chemical-resistant gloves (check compatibility)", true, 30),
                PpeItem("Chemical Boots", "👢", "Chemical-resistant safety boots", true, 20),
                PpeItem("Face Shield", "🛡️", "Additional splash protection", false, 20)
            ),
            commonHazards = listOf("Chemical burns", "Toxic inhalation", "Explosion risk", "Skin absorption", "Eye damage", "Chronic exposure effects"),
            safetyPrecautions = listOf(
                "Read SDS before handling any chemical", "Never mix unknown chemicals",
                "Work in well-ventilated areas only", "Know location of eyewash and shower",
                "Label all containers properly", "Store chemicals as per compatibility chart"
            ),
            emergencyMeasures = listOf(
                "For skin contact: flush with water 20 min", "For eye contact: eyewash station 15 min",
                "For inhalation: fresh air + call 108", "For ingestion: do NOT induce vomiting",
                "Refer to SDS for specific antidotes"
            ),
            recommendedTraining = listOf("HAZMAT Awareness", "Chemical Handling Safety", "Emergency Response", "First Aid for Chemical Incidents", "SDS Interpretation")
        ),
        WorkProfile(
            workType = "Mining Worker",
            emoji = "⛏️",
            riskLevel = "Critical",
            description = "Works underground or in open-pit mines with multiple serious hazards",
            requiredPpe = listOf(
                PpeItem("Mining Helmet", "⛑️", "Hard hat with integrated headlamp", true, 40),
                PpeItem("Dust Respirator", "😷", "P100 respirator for silica dust protection", true, 40),
                PpeItem("Safety Boots", "👢", "Steel-toe, metatarsal guard boots", true, 20),
                PpeItem("Safety Gloves", "🧤", "Cut-resistant gloves for rock handling", true, 20),
                PpeItem("Headlamp", "💡", "Bright headlamp for underground visibility", true, 25),
                PpeItem("Ear Protection", "🎧", "High-attenuation ear muffs for drilling noise", true, 20),
                PpeItem("Self-Rescue Device", "🧯", "Emergency oxygen supply for underground", true, 35)
            ),
            commonHazards = listOf("Rock falls", "Silica dust inhalation", "Explosion from blasting", "Cave-in", "Flooding", "Poor air quality", "Vehicle collisions"),
            safetyPrecautions = listOf(
                "Always check air quality before entering", "Never work alone underground",
                "Know all emergency exit routes", "Follow blasting protocols strictly",
                "Inspect ground support daily", "Maintain communication at all times"
            ),
            emergencyMeasures = listOf(
                "Cave-in: activate emergency beacon", "Poor air: use self-rescue device",
                "Flooding: move to highest level", "Injury: first aid + call mine rescue",
                "Follow mine emergency response plan"
            ),
            recommendedTraining = listOf("Mine Safety and Health (MSHA)", "Ground Control", "Blast Safety", "Emergency Mine Rescue", "First Aid & Survival")
        ),
        WorkProfile(
            workType = "Factory Worker",
            emoji = "🏭",
            riskLevel = "Medium",
            description = "Works in manufacturing plants with machinery and production equipment",
            requiredPpe = listOf(
                PpeItem("Safety Helmet", "⛑️", "Protection from overhead hazards", false, 20),
                PpeItem("Ear Protection", "🎧", "Earplugs or muffs for noisy environments", true, 20),
                PpeItem("Safety Gloves", "🧤", "Machine-appropriate gloves", true, 20),
                PpeItem("Safety Shoes", "👢", "Steel-toe shoes for foot protection", true, 20),
                PpeItem("Safety Goggles", "🥽", "Eye protection from flying particles", true, 20),
                PpeItem("High-Vis Vest", "🦺", "Visibility in busy factory floor", false, 15)
            ),
            commonHazards = listOf("Machinery entanglement", "Noise-induced hearing loss", "Repetitive strain injury", "Forklift accidents", "Chemical spills", "Fire hazards"),
            safetyPrecautions = listOf(
                "Never bypass machine guards", "Follow lockout/tagout for maintenance",
                "Take regular breaks to avoid fatigue", "Keep workstation clean and organized",
                "Report equipment faults immediately", "Use proper lifting techniques"
            ),
            emergencyMeasures = listOf(
                "Machine entanglement: stop machine immediately", "Activate emergency stop buttons",
                "Call first aid for any injury", "Report near-misses to supervisor",
                "Evacuate on fire alarm"
            ),
            recommendedTraining = listOf("Machine Safety", "Manual Handling", "Fire Safety", "First Aid", "Noise Awareness")
        ),
        WorkProfile(
            workType = "Healthcare Worker",
            emoji = "🏥",
            riskLevel = "Medium",
            description = "Works in hospitals and clinics with biological and chemical hazards",
            requiredPpe = listOf(
                PpeItem("Surgical Mask / N95", "😷", "Protection from airborne pathogens", true, 30),
                PpeItem("Disposable Gloves", "🧤", "Latex or nitrile gloves for barrier protection", true, 25),
                PpeItem("Face Shield", "🛡️", "Full-face protection from splashes", true, 20),
                PpeItem("Gown / PPE Kit", "🥼", "Full body protection from contamination", true, 25),
                PpeItem("Eye Protection", "🥽", "Goggles for aerosol-generating procedures", false, 15),
                PpeItem("Shoe Covers", "🧦", "Prevent contamination spread", false, 10)
            ),
            commonHazards = listOf("Infectious diseases", "Needlestick injuries", "Chemical exposure", "Workplace violence", "Radiation exposure", "Physical strain"),
            safetyPrecautions = listOf(
                "Don PPE in correct sequence", "Doff PPE carefully to avoid self-contamination",
                "Never recap needles after use", "Hand hygiene before and after patient contact",
                "Follow standard precautions always", "Report needlestick injuries immediately"
            ),
            emergencyMeasures = listOf(
                "Needlestick: wash with soap+water 5 min", "Report to occupational health immediately",
                "Follow post-exposure prophylaxis protocol", "Document all incidents",
                "Seek immediate medical evaluation"
            ),
            recommendedTraining = listOf("Infection Prevention & Control", "Bloodborne Pathogen Safety", "Safe Injection Practices", "Ergonomics for Healthcare", "Mental Health First Aid")
        ),
        WorkProfile(
            workType = "Firefighter",
            emoji = "🚒",
            riskLevel = "Critical",
            description = "Works in extreme heat, toxic smoke and dangerous structural environments",
            requiredPpe = listOf(
                PpeItem("SCBA (Breathing Apparatus)", "😷", "Self-contained breathing apparatus", true, 40),
                PpeItem("Structural Fire Helmet", "⛑️", "Thermal protection for head", true, 35),
                PpeItem("Turnout Coat", "🥼", "Thermal and moisture barrier coat", true, 30),
                PpeItem("Turnout Pants", "👖", "Thermal protection for lower body", true, 25),
                PpeItem("Fire Gloves", "🧤", "Thermal and dexterity protection gloves", true, 25),
                PpeItem("Fire Boots", "👢", "Waterproof thermal puncture-resistant boots", true, 20)
            ),
            commonHazards = listOf("Thermal burns", "Toxic smoke inhalation", "Structural collapse", "Flashover", "LODD from cardiac events", "PTSD from trauma"),
            safetyPrecautions = listOf(
                "Never enter without SCBA", "Maintain radio contact at all times",
                "Follow two-in two-out rule", "Check PASS device before entry",
                "Know your exit routes always", "Monitor air supply continuously"
            ),
            emergencyMeasures = listOf(
                "Mayday: activate PASS and radio", "SCBA failure: exit immediately",
                "Disoriented: activate PASS, stay low", "Fallen firefighter: transmit Mayday",
                "Follow rapid intervention team protocols"
            ),
            recommendedTraining = listOf("NFPA 1001 Firefighter", "Hazmat Operations", "Technical Rescue", "Emergency Medical First Responder", "Incident Command System")
        )
    )

    fun getAllProfiles(): List<WorkProfile> = allProfiles

    fun findProfile(query: String): WorkProfile? {
        val q = query.lowercase().trim()
        return allProfiles.firstOrNull { profile ->
            profile.workType.lowercase().contains(q) ||
            q.contains(profile.workType.lowercase().split(" ").first()) ||
            getKeywords(profile).any { keyword -> q.contains(keyword) }
        }
    }

    fun searchProfiles(query: String): List<WorkProfile> {
        val q = query.lowercase().trim()
        if (q.isEmpty()) return allProfiles
        return allProfiles.filter { profile ->
            profile.workType.lowercase().contains(q) ||
            getKeywords(profile).any { it.contains(q) || q.contains(it) }
        }
    }

    private fun getKeywords(profile: WorkProfile): List<String> = when (profile.workType) {
        "Construction Worker" -> listOf("construct", "building", "site", "mason", "carpenter", "labor")
        "Welder" -> listOf("weld", "fabricat", "metal", "torch", "arc")
        "Electrician" -> listOf("electric", "wire", "panel", "circuit", "lineman", "power")
        "Chemical Worker" -> listOf("chemical", "lab", "acid", "toxic", "hazmat", "petrochemical")
        "Mining Worker" -> listOf("mine", "mining", "drill", "underground", "quarry", "excavat")
        "Factory Worker" -> listOf("factory", "manufactur", "assembl", "production", "plant", "operator")
        "Healthcare Worker" -> listOf("hospital", "nurse", "doctor", "medical", "clinic", "health", "patient")
        "Firefighter" -> listOf("fire", "rescue", "emergency", "paramedic")
        else -> emptyList()
    }

    val safetyTips = listOf(
        SafetyTip("Always Inspect Before Use", "Check all PPE for damage before each shift. Damaged equipment offers zero protection.", "🔍", "#1565C0"),
        SafetyTip("Report Near Misses", "Every near-miss is a warning. Report them to prevent actual accidents tomorrow.", "⚠️", "#FF6F00"),
        SafetyTip("Hydration Is Safety", "Dehydration reduces concentration and increases accident risk. Drink water every 30 min.", "💧", "#00897B"),
        SafetyTip("The 2-Minute Safety Check", "Before any task, take 2 minutes to identify hazards and plan safe steps.", "⏱️", "#6A1B9A"),
        SafetyTip("Speak Up, Stay Safe", "If something feels unsafe, stop and speak up. Safety > productivity always.", "🗣️", "#C62828"),
        SafetyTip("PPE Is Your Last Line", "Engineering controls and procedures come first. PPE is the final barrier.", "🛡️", "#2E7D32")
    )
}
