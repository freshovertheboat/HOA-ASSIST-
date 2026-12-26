package com.hoa.catassistant.data

enum class UrgencyLevel(val label: String) {
    NORMAL("Normal"),
    WATCH("Watch"),
    VET_URGENT("Vet Urgent")
}

data class LanguageItem(
    val id: String,
    val title: String,
    val cue: String,
    val mood: String,
    val situation: String,
    val whatToDo: String
)

data class HealthGuideItem(
    val id: String,
    val topic: String, // "Stool", "Appetite", "Mood"
    val title: String,
    val appearanceOrSign: String,
    val likelyMeaning: String,
    val urgency: UrgencyLevel,
    val nextStep: String
)

data class FoodSafetyItem(
    val name: String,
    val safe: Boolean,
    val note: String
)

object HoaGuidesData {
    val languageBoard = listOf(
        LanguageItem(
            id = "tail_up",
            title = "Tail Straight Up (Question Mark)",
            cue = "Vertical tail with slight hook at tip",
            mood = "Friendly & confident",
            situation = "Greeting you at the door or approaching for pets.",
            whatToDo = "Offer a slow blink or cheek scratch; great time for affection."
        ),
        LanguageItem(
            id = "tail_puff",
            title = "Puffed / Bottlebrush Tail",
            cue = "Fur standing on end, arched back",
            mood = "Scared or defensive",
            situation = "Loud noise, stranger, vet carrier, or another cat.",
            whatToDo = "Give space, lower your voice, remove triggers, never force-handle."
        ),
        LanguageItem(
            id = "tail_low_tucked",
            title = "Low or Tucked Tail",
            cue = "Held close to belly or floor",
            mood = "Anxious or in pain",
            situation = "Unfamiliar room, recovery after meds, or stress.",
            whatToDo = "Keep environment quiet, check for hiding/limping, log for vet."
        ),
        LanguageItem(
            id = "tail_swish",
            title = "Fast Whipping / Thumping Tail",
            cue = "Sharp side-to-side slaps",
            mood = "Overstimulated or annoyed",
            situation = "Petting too long near base of tail or interrupted nap.",
            whatToDo = "Stop petting immediately and let them walk away."
        ),
        LanguageItem(
            id = "slow_blink",
            title = "Slow Blink & Ears Forward",
            cue = "Half-closed eyes, relaxed whiskers",
            mood = "Trusting & safe",
            situation = "Lounging near you on the couch or bed.",
            whatToDo = "Slow blink back to reinforce bonding."
        ),
        LanguageItem(
            id = "kneading",
            title = "Kneading (Making Biscuits)",
            cue = "Rhythmic paw pressing + purr",
            mood = "Comforted or nostalgic",
            situation = "Before sleep on blankets or your lap.",
            whatToDo = "Use a thick blanket if claws are sharp; keep nails trimmed."
        )
    )

    val healthGuides = listOf(
        HealthGuideItem(
            id = "stool_log",
            topic = "Stool",
            title = "Firm Segmented Logs (Chocolate Brown)",
            appearanceOrSign = "Compact, moist enough to hold shape, minimal odor",
            likelyMeaning = "Healthy digestion and hydration.",
            urgency = UrgencyLevel.NORMAL,
            nextStep = "Keep fresh water flowing and note any sudden shift."
        ),
        HealthGuideItem(
            id = "stool_diarrhea",
            topic = "Stool",
            title = "Soft / Watery Diarrhea",
            appearanceOrSign = "Puddles, unformed mush, or frequent trips",
            likelyMeaning = "Diet change, parasites, hairball irritation, or infection.",
            urgency = UrgencyLevel.WATCH,
            nextStep = "Ensure hydration; call vet if lasting >24h, with lethargy, or in kittens."
        ),
        HealthGuideItem(
            id = "stool_red_black",
            topic = "Stool",
            title = "Bright Red Blood or Tarry Black Stool",
            appearanceOrSign = "Red streaks or sticky black-tinted poop",
            likelyMeaning = "Lower GI bleeding (red) or digested upper GI bleeding (black).",
            urgency = UrgencyLevel.VET_URGENT,
            nextStep = "Contact a veterinarian promptly—especially if straining or vomiting."
        ),
        HealthGuideItem(
            id = "appetite_skip_1",
            topic = "Appetite",
            title = "Skipping 1 Meal (Still Alert)",
            appearanceOrSign = "Sniffs food, walks away, normal play & litter box",
            likelyMeaning = "Pickiness, warm weather, hairball, or recent treats.",
            urgency = UrgencyLevel.WATCH,
            nextStep = "Try warming wet food slightly; monitor closely over next 12 hours."
        ),
        HealthGuideItem(
            id = "appetite_24h",
            topic = "Appetite",
            title = "Not Eating for 24+ Hours",
            appearanceOrSign = "Refusing all food or hiding",
            likelyMeaning = "Dental pain, nausea, fever, or risk of hepatic lipidosis.",
            urgency = UrgencyLevel.VET_URGENT,
            nextStep = "Call a vet same day—cats should not fast for long stretches."
        ),
        HealthGuideItem(
            id = "mood_hiding",
            topic = "Mood",
            title = "Sudden Hiding & Litter Box Straining",
            appearanceOrSign = "Vocalizing in box, tiny/no urine, withdrawn mood",
            likelyMeaning = "Possible urinary blockage or severe pain.",
            urgency = UrgencyLevel.VET_URGENT,
            nextStep = "Treat as an emergency vet visit immediately."
        ),
        HealthGuideItem(
            id = "mood_zoomies",
            topic = "Mood",
            title = "Evening Zoomies & Chirping",
            appearanceOrSign = "Burst of sprinting, bright eyes, normal breathing",
            likelyMeaning = "Pent-up predatory energy (crepuscular schedule).",
            urgency = UrgencyLevel.NORMAL,
            nextStep = "Run a 10-minute wand-toy session followed by a small meal."
        )
    )

    val foodSafety = listOf(
        FoodSafetyItem("Cooked plain chicken / turkey", true, "Great protein; remove bones, skin, and seasoning."),
        FoodSafetyItem("Cooked salmon / whitefish (occasional)", true, "Omega-3 treat; avoid raw fish regularly."),
        FoodSafetyItem("Pumpkin purée (plain, unsweetened)", true, "1 tsp can help mild constipation/fiber balance."),
        FoodSafetyItem("Onion, garlic, chives, leeks", false, "Damages red blood cells; toxic in raw, cooked, or powder form."),
        FoodSafetyItem("Chocolate, caffeine, alcohol", false, "Causes tremors, arrhythmias, vomiting, and organ toxicity."),
        FoodSafetyItem("Grapes & raisins", false, "Can trigger acute kidney injury."),
        FoodSafetyItem("Lilies (any part or pollen)", false, "Extreme nephrotoxin—even small exposure is an emergency."),
        FoodSafetyItem("Cow's milk (large bowls)", false, "Most adult cats are lactose intolerant; causes diarrhea.")
    )
}
