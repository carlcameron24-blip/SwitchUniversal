package com.example.switchuniversal.data.repository

import androidx.annotation.DrawableRes
import com.example.R

/**
 * Switch Universal Group — Cinematic Global Promotional Presentation (105s, 10 Scenes)
 * All product visuals and interfaces are conceptual previews — no fabricated metrics or live claims.
 * © 2026 Switch Universal Connect Integrated (Pty) Ltd
 */

data class BrandFilmHighlight(
    val title: String,
    val detail: String
)

data class BrandFilmScene(
    val index: Int,
    val chapterLabel: String,
    val headline: String,
    val subheadline: String,
    val voiceover: String,
    val durationSec: Int,
    @param:DrawableRes val imageRes: Int,
    val zoomStart: Float = 1.0f,
    val zoomEnd: Float = 1.12f,
    val panXFraction: Float = 0.02f,
    val highlights: List<BrandFilmHighlight> = emptyList(),
    val isFinale: Boolean = false
)

object BrandFilmRepository {

    const val COPYRIGHT_LINE = "© 2026 Switch Universal Connect Integrated (Pty) Ltd"

    val scenes: List<BrandFilmScene> = listOf(
        BrandFilmScene(
            index = 1,
            chapterLabel = "Scene 1 • Opening",
            headline = "THE WORLD IS CONNECTED.\nTHE FUTURE SHOULD BE TOO.",
            subheadline = "CONCEPTUAL ECOSYSTEM PRESENTATION",
            voiceover = "Technology is transforming the world. Yet customers and businesses still face disconnected services, complicated choices and fragmented experiences. It's time for a better way.",
            durationSec = 10,
            imageRes = R.drawable.film_earth_network_1797786612694,
            zoomStart = 1.0f,
            zoomEnd = 1.14f,
            panXFraction = 0.02f
        ),
        BrandFilmScene(
            index = 2,
            chapterLabel = "Scene 2 • Brand Reveal",
            headline = "ONE ECOSYSTEM.\nMULTIPLE OPPORTUNITIES.",
            subheadline = "SWITCH UNIVERSAL GROUP",
            voiceover = "Introducing Switch Universal Group — an ambitious technology ecosystem designed to connect customers, businesses, service providers and opportunities through one integrated digital experience.",
            durationSec = 10,
            imageRes = R.drawable.film_city_skyline_1797786611166,
            zoomStart = 1.1f,
            zoomEnd = 1.0f,
            panXFraction = -0.025f
        ),
        BrandFilmScene(
            index = 3,
            chapterLabel = "Scene 3 • CORE",
            headline = "SWITCH UNIVERSAL CORE\nCompare. Connect. Switch. Grow.",
            subheadline = "Conceptual Interface Preview",
            voiceover = "At the centre is Switch Universal CORE — the foundation for comparison, customer journeys, provider partnerships, referrals and intelligent service coordination.",
            durationSec = 11,
            imageRes = R.drawable.film_core_workspace_1797786612079,
            zoomStart = 1.0f,
            zoomEnd = 1.12f,
            panXFraction = 0.02f,
            highlights = listOf(
                BrandFilmHighlight("Connectivity Comparisons", "Unified catalogue"),
                BrandFilmHighlight("Provider Discovery", "Partner portals"),
                BrandFilmHighlight("Customer Enquiries", "Guided switching"),
                BrandFilmHighlight("Account & Support", "Single workspace")
            )
        ),
        BrandFilmScene(
            index = 4,
            chapterLabel = "Scene 4 • Whole Group",
            headline = "EIGHT CONNECTED ENTITIES.\nONE SHARED FOUNDATION.",
            subheadline = "Switch Universal Group Portfolio",
            voiceover = "From connectivity, global super-app infrastructure and AI to customer experience, marketplaces, financial technology, travel and research, every entity strengthens one connected commercial ecosystem.",
            durationSec = 15,
            imageRes = R.drawable.film_ai_neural_1797786613535,
            zoomStart = 1.0f,
            zoomEnd = 1.15f,
            panXFraction = 0.0f,
            highlights = listOf(
                BrandFilmHighlight("Switch Universal CORE", "Identity, comparison & operations"),
                BrandFilmHighlight("Switch Care Universal BPO", "AI-assisted customer care & workflows"),
                BrandFilmHighlight("SwitchGPT", "Live Gemini AI assistant ecosystem"),
                BrandFilmHighlight("SwitchList Universal", "Digital marketplace concept"),
                BrandFilmHighlight("SwitchWealth Universal", "Authorised financial partner referrals"),
                BrandFilmHighlight("SwitchVoyage & Insure", "Travel & insurance partner referrals"),
                BrandFilmHighlight("Switch Research", "Market intelligence & insights"),
                BrandFilmHighlight("AETHER-NeT SUPER", "Global VNO & quad-play super-app concept")
            )
        ),
        BrandFilmScene(
            index = 5,
            chapterLabel = "Scene 5 • Experience",
            headline = "SIMPLER EXPERIENCES.\nSMARTER CONNECTIONS.",
            subheadline = "Consumer & Small Business Journeys",
            voiceover = "Our ambition is simple: make discovering services easier, improve customer experiences and create more opportunities for customers, partners and businesses.",
            durationSec = 9,
            imageRes = R.drawable.film_core_workspace_1797786612079,
            zoomStart = 1.12f,
            zoomEnd = 1.02f,
            panXFraction = -0.02f
        ),
        BrandFilmScene(
            index = 6,
            chapterLabel = "Scene 6 • Partners",
            headline = "OWN OUR\nPARTNERSHIP NETWORK.",
            subheadline = "Strategic Infrastructure & Integrations",
            voiceover = "Through strategic partnerships, reseller opportunities, referral programmes and technology integrations, Switch Universal aims to build a scalable network while retaining control of its technology and customer experience.",
            durationSec = 10,
            imageRes = R.drawable.film_datacenter_grid_1797786613759,
            zoomStart = 1.0f,
            zoomEnd = 1.14f,
            panXFraction = 0.0f
        ),
        BrandFilmScene(
            index = 7,
            chapterLabel = "Scene 7 • AI & Automation",
            headline = "INTELLIGENCE.\nAUTOMATION. OPPORTUNITY.",
            subheadline = "Conceptual Workflow Visualisation",
            voiceover = "Artificial intelligence and intelligent automation are designed to help streamline operations, support customers and identify opportunities across the group.",
            durationSec = 10,
            imageRes = R.drawable.film_ai_neural_1797786613535,
            zoomStart = 1.12f,
            zoomEnd = 1.0f,
            panXFraction = 0.015f,
            highlights = listOf(
                BrandFilmHighlight("Lead Management", "Consent-gated routing"),
                BrandFilmHighlight("Customer Assistance", "Disclosed AI triage"),
                BrandFilmHighlight("Partner Management", "Portal tracking"),
                BrandFilmHighlight("Business Intelligence", "Revenue attribution")
            )
        ),
        BrandFilmScene(
            index = 8,
            chapterLabel = "Scene 8 • Five Official O's",
            headline = "THE FIVE OFFICIAL O'S",
            subheadline = "Strategic Guiding Principles",
            voiceover = "Our strategy is built on five principles: owning our technology, our customer experience, our partnership network, our revenue opportunities and our independence.",
            durationSec = 11,
            imageRes = R.drawable.film_datacenter_grid_1797786613759,
            zoomStart = 1.1f,
            zoomEnd = 1.01f,
            panXFraction = 0.015f,
            highlights = listOf(
                BrandFilmHighlight("1. OWN OUR TECHNOLOGY.", ""),
                BrandFilmHighlight("2. OWN OUR CUSTOMERS' EXPERIENCE.", ""),
                BrandFilmHighlight("3. OWN OUR PARTNERSHIP NETWORK.", ""),
                BrandFilmHighlight("4. OWN OUR REVENUE OPPORTUNITIES.", ""),
                BrandFilmHighlight("5. OWN OUR INDEPENDENCE.", "")
            )
        ),
        BrandFilmScene(
            index = 9,
            chapterLabel = "Scene 9 • Vision",
            headline = "BUILDING A CONNECTED\nCOMMERCIAL FUTURE.",
            subheadline = "Conceptual Vision — Not Live Coverage Claim",
            voiceover = "With a scalable technology foundation and multiple potential revenue channels, Switch Universal Group is building towards a more connected and accessible digital services economy.",
            durationSec = 9,
            imageRes = R.drawable.film_city_skyline_1797786611166,
            zoomStart = 1.0f,
            zoomEnd = 1.12f,
            panXFraction = 0.025f
        ),
        BrandFilmScene(
            index = 10,
            chapterLabel = "Scene 10 • Finale",
            headline = "SWITCH UNIVERSAL GROUP",
            subheadline = "CONNECTING SERVICES. EMPOWERING PEOPLE. CREATING OPPORTUNITIES.",
            voiceover = "Switch Universal Group. One vision. One connected ecosystem. A world of possibilities.",
            durationSec = 10,
            imageRes = R.drawable.film_earth_network_1797786612694,
            zoomStart = 1.12f,
            zoomEnd = 1.0f,
            panXFraction = 0.0f,
            isFinale = true
        )
    )

    val totalDurationSec: Int
        get() = scenes.sumOf { it.durationSec }

    fun formatTime(totalSeconds: Int): String {
        val safe = totalSeconds.coerceAtLeast(0)
        val mins = safe / 60
        val secs = safe % 60
        return String.format(java.util.Locale.US, "%d:%02d", mins, secs)
    }
}
