package com.example.switchuniversal.data.ai

/**
 * SWITCH SIGNATURE INTERNET™ — WORLDWIDE ISP GRID (195 COUNTRIES • 7 CONTINENTS)
 * Android parity with server/src/data/worldwideIspDirectory.ts.
 * Includes all 195 UN-recognized sovereign countries + Antarctica (AQ, Treaty Zone).
 * Every node is strictly BLUEPRINT_PENDING_LOCAL_APPROVAL (no pre-licensed claim).
 *
 * © 2026 Switch Universal Connect Integrated (Pty) Ltd
 * Tagline: CONNECTING PEOPLE, PROVIDERS AND POSSIBILITIES.
 */
object WorldwideIspDirectory {

    const val COPYRIGHT = Pof1FabricEngine.COPYRIGHT
    const val TAGLINE = Pof1FabricEngine.TAGLINE

    data class ContinentHub(
        val code: String,
        val name: String,
        val sovereignCountries: Int,
        val specialZones: Int,
        val anchorIxp: String,
        val subseaCorridors: String,
        val defaultMode: SignatureBondMode,
        val defaultScenario: SignatureOutageScenario
    )

    data class IspNode(
        val iso2: String,
        val name: String,
        val continentCode: String,
        val currency: String,
        val regulator: String,
        val geography: String,
        val wave: String,
        val sovereign: Boolean = true,
        val typeApprovalRequired: Boolean = true,
        val preLicensedClaim: Boolean = false
    ) {
        val recommendedBearers: Set<String>
            get() = when (geography) {
                "POLAR_RESEARCH" -> setOf("AETHER_SAT_ESIM", "SOLAR_MESH_5_8", "USSD_CONTROL")
                "ISLAND_ARCHIPELAGO" -> setOf("AETHER_SAT_ESIM", "SOLAR_MESH_5_8", "MMWAVE_60GHZ", "SWITCHWAN_5G", "SWITCH_LIFI", "USSD_CONTROL")
                "INLAND_MESH" -> setOf("SOLAR_MESH_5_8", "MMWAVE_60GHZ", "SWITCHWAN_5G", "AETHER_SAT_ESIM", "SWITCH_LIFI", "USSD_CONTROL")
                else -> setOf("FIBRE", "MMWAVE_60GHZ", "SOLAR_MESH_5_8", "SWITCHWAN_5G", "AETHER_SAT_ESIM", "SWITCH_LIFI", "USSD_CONTROL")
            }

        val statusLabel: String
            get() = if (sovereign) "BLUEPRINT_PENDING_LOCAL_APPROVAL" else "TREATY_RESEARCH_BLUEPRINT"
    }

    val CONTINENTS: List<ContinentHub> = listOf(
        ContinentHub("AF", "Africa", 54, 0, "NAPAfrica / JINX • KIXP • IXPN", "2Africa • Equiano • EASSy • SEACOM", SignatureBondMode.OFF_GRID_SOLAR, SignatureOutageScenario.POWER_OUTAGE),
        ContinentHub("AS", "Asia", 48, 0, "Equinix SG1 • UAE-IX • HKIX • JPIX", "SEA-ME-WE 6 • 2Africa PEARLS • SJC2", SignatureBondMode.ZERO_DOWNTIME_BPO, SignatureOutageScenario.HEAVY_RAIN_60GHZ),
        ContinentHub("EU", "Europe", 44, 0, "LINX • DE-CIX • AMS-IX", "MAREA • Grace Hopper • Dunant", SignatureBondMode.LOW_LATENCY, SignatureOutageScenario.FIBRE_CUT),
        ContinentHub("NA", "North America", 23, 0, "Equinix Ashburn • Miami NAP • TorIX", "MAREA • Curie • AMX-1", SignatureBondMode.ZERO_DOWNTIME_BPO, SignatureOutageScenario.MOBILE_CONGESTION),
        ContinentHub("OC", "Oceania", 14, 0, "Equinix SY3 Sydney • NZIX", "Southern Cross NEXT • Hawaiki", SignatureBondMode.OFF_GRID_SOLAR, SignatureOutageScenario.HEAVY_RAIN_60GHZ),
        ContinentHub("SA", "South America", 12, 0, "IX.br São Paulo • PIT Chile", "SACS • Monet • Firmina", SignatureBondMode.STORM_RESILIENCE, SignatureOutageScenario.HEAVY_RAIN_60GHZ),
        ContinentHub("AQ", "Antarctica", 0, 1, "Polar-Orbit LEO Gateways", "Inter-Sat Laser Mesh (No Fibre)", SignatureBondMode.OFF_GRID_SOLAR, SignatureOutageScenario.POWER_OUTAGE)
    )

    private fun n(
        iso2: String,
        name: String,
        cont: String,
        ccy: String,
        reg: String,
        geo: String,
        wave: String
    ) = IspNode(iso2, name, cont, ccy, reg, geo, wave, sovereign = cont != "AQ")

    val NODES: List<IspNode> = listOf(
        // AFRICA (54)
        n("DZ", "Algeria", "AF", "DZD", "ARPCE", "COASTAL_HUB", "WAVE_3_GLOBAL"),
        n("AO", "Angola", "AF", "AOA", "INACOM", "COASTAL_HUB", "WAVE_2_EXPANSION"),
        n("BJ", "Benin", "AF", "XOF", "ARCEP-BJ", "COASTAL_HUB", "WAVE_3_GLOBAL"),
        n("BW", "Botswana", "AF", "BWP", "BOCRA", "INLAND_MESH", "WAVE_2_EXPANSION"),
        n("BF", "Burkina Faso", "AF", "XOF", "ARCEP-BF", "INLAND_MESH", "WAVE_3_GLOBAL"),
        n("BI", "Burundi", "AF", "BIF", "ARCT", "INLAND_MESH", "WAVE_3_GLOBAL"),
        n("CV", "Cabo Verde", "AF", "CVE", "ARME", "ISLAND_ARCHIPELAGO", "WAVE_3_GLOBAL"),
        n("CM", "Cameroon", "AF", "XAF", "ART", "COASTAL_HUB", "WAVE_3_GLOBAL"),
        n("CF", "Central African Republic", "AF", "XAF", "ARCEP-CF", "INLAND_MESH", "WAVE_3_GLOBAL"),
        n("TD", "Chad", "AF", "XAF", "ARCEP-TD", "INLAND_MESH", "WAVE_3_GLOBAL"),
        n("KM", "Comoros", "AF", "KMF", "ANRTIC", "ISLAND_ARCHIPELAGO", "WAVE_3_GLOBAL"),
        n("CG", "Congo", "AF", "XAF", "ARPCE-CG", "COASTAL_HUB", "WAVE_3_GLOBAL"),
        n("CD", "DR Congo", "AF", "CDF", "ARPTC", "INLAND_MESH", "WAVE_2_EXPANSION"),
        n("CI", "Côte d’Ivoire", "AF", "XOF", "ARTCI", "COASTAL_HUB", "WAVE_2_EXPANSION"),
        n("DJ", "Djibouti", "AF", "DJF", "ARMD", "COASTAL_HUB", "WAVE_3_GLOBAL"),
        n("EG", "Egypt", "AF", "EGP", "NTRA", "COASTAL_HUB", "WAVE_2_EXPANSION"),
        n("GQ", "Equatorial Guinea", "AF", "XAF", "ORTEL", "COASTAL_HUB", "WAVE_3_GLOBAL"),
        n("ER", "Eritrea", "AF", "ERN", "REQUIRES_LOCAL_TYPE_APPROVAL", "COASTAL_HUB", "WAVE_3_GLOBAL"),
        n("SZ", "Eswatini", "AF", "SZL", "ESCCOM", "INLAND_MESH", "WAVE_2_EXPANSION"),
        n("ET", "Ethiopia", "AF", "ETB", "ECA", "INLAND_MESH", "WAVE_2_EXPANSION"),
        n("GA", "Gabon", "AF", "XAF", "ARCEP-GA", "COASTAL_HUB", "WAVE_3_GLOBAL"),
        n("GM", "Gambia", "AF", "GMD", "PURA", "COASTAL_HUB", "WAVE_3_GLOBAL"),
        n("GH", "Ghana", "AF", "GHS", "NCA-GH", "COASTAL_HUB", "WAVE_2_EXPANSION"),
        n("GN", "Guinea", "AF", "GNF", "ARPT", "COASTAL_HUB", "WAVE_3_GLOBAL"),
        n("GW", "Guinea-Bissau", "AF", "XOF", "ARN", "COASTAL_HUB", "WAVE_3_GLOBAL"),
        n("KE", "Kenya", "AF", "KES", "CAK", "COASTAL_HUB", "WAVE_2_EXPANSION"),
        n("LS", "Lesotho", "AF", "LSL", "LCA", "INLAND_MESH", "WAVE_2_EXPANSION"),
        n("LR", "Liberia", "AF", "LRD", "LTA", "COASTAL_HUB", "WAVE_3_GLOBAL"),
        n("LY", "Libya", "AF", "LYD", "CIM", "COASTAL_HUB", "WAVE_3_GLOBAL"),
        n("MG", "Madagascar", "AF", "MGA", "ARTEC", "ISLAND_ARCHIPELAGO", "WAVE_3_GLOBAL"),
        n("MW", "Malawi", "AF", "MWK", "MACRA", "INLAND_MESH", "WAVE_3_GLOBAL"),
        n("ML", "Mali", "AF", "XOF", "AMRTP", "INLAND_MESH", "WAVE_3_GLOBAL"),
        n("MR", "Mauritania", "AF", "MRU", "ARE", "COASTAL_HUB", "WAVE_3_GLOBAL"),
        n("MU", "Mauritius", "AF", "MUR", "ICTA", "ISLAND_ARCHIPELAGO", "WAVE_2_EXPANSION"),
        n("MA", "Morocco", "AF", "MAD", "ANRT", "COASTAL_HUB", "WAVE_2_EXPANSION"),
        n("MZ", "Mozambique", "AF", "MZN", "INCM", "COASTAL_HUB", "WAVE_2_EXPANSION"),
        n("NA", "Namibia", "AF", "NAD", "CRAN", "COASTAL_HUB", "WAVE_2_EXPANSION"),
        n("NE", "Niger", "AF", "XOF", "ARCEP-NE", "INLAND_MESH", "WAVE_3_GLOBAL"),
        n("NG", "Nigeria", "AF", "NGN", "NCC", "COASTAL_HUB", "WAVE_2_EXPANSION"),
        n("RW", "Rwanda", "AF", "RWF", "RURA", "INLAND_MESH", "WAVE_2_EXPANSION"),
        n("ST", "São Tomé and Príncipe", "AF", "STN", "AGER", "ISLAND_ARCHIPELAGO", "WAVE_3_GLOBAL"),
        n("SN", "Senegal", "AF", "XOF", "ARTP", "COASTAL_HUB", "WAVE_2_EXPANSION"),
        n("SC", "Seychelles", "AF", "SCR", "REQUIRES_LOCAL_TYPE_APPROVAL", "ISLAND_ARCHIPELAGO", "WAVE_3_GLOBAL"),
        n("SL", "Sierra Leone", "AF", "SLE", "NatCA", "COASTAL_HUB", "WAVE_3_GLOBAL"),
        n("SO", "Somalia", "AF", "SOS", "NCA-SO", "COASTAL_HUB", "WAVE_3_GLOBAL"),
        n("ZA", "South Africa", "AF", "ZAR", "ICASA", "COASTAL_HUB", "WAVE_1_PILOT"),
        n("SS", "South Sudan", "AF", "SSP", "NCA-SS", "INLAND_MESH", "WAVE_3_GLOBAL"),
        n("SD", "Sudan", "AF", "SDG", "TPRA", "COASTAL_HUB", "WAVE_3_GLOBAL"),
        n("TZ", "Tanzania", "AF", "TZS", "TCRA", "COASTAL_HUB", "WAVE_2_EXPANSION"),
        n("TG", "Togo", "AF", "XOF", "ARCEP-TG", "COASTAL_HUB", "WAVE_3_GLOBAL"),
        n("TN", "Tunisia", "AF", "TND", "INT", "COASTAL_HUB", "WAVE_3_GLOBAL"),
        n("UG", "Uganda", "AF", "UGX", "UCC", "INLAND_MESH", "WAVE_2_EXPANSION"),
        n("ZM", "Zambia", "AF", "ZMW", "ZICTA", "INLAND_MESH", "WAVE_2_EXPANSION"),
        n("ZW", "Zimbabwe", "AF", "ZWL", "POTRAZ", "INLAND_MESH", "WAVE_2_EXPANSION"),
        // ASIA (48)
        n("AF", "Afghanistan", "AS", "AFN", "ATRA", "INLAND_MESH", "WAVE_3_GLOBAL"),
        n("AM", "Armenia", "AS", "AMD", "PSRC", "INLAND_MESH", "WAVE_3_GLOBAL"),
        n("AZ", "Azerbaijan", "AS", "AZN", "REQUIRES_LOCAL_TYPE_APPROVAL", "COASTAL_HUB", "WAVE_3_GLOBAL"),
        n("BH", "Bahrain", "AS", "BHD", "TRA-BH", "ISLAND_ARCHIPELAGO", "WAVE_3_GLOBAL"),
        n("BD", "Bangladesh", "AS", "BDT", "BTRC", "COASTAL_HUB", "WAVE_2_EXPANSION"),
        n("BT", "Bhutan", "AS", "BTN", "BICMA", "INLAND_MESH", "WAVE_3_GLOBAL"),
        n("BN", "Brunei", "AS", "BND", "AITI", "COASTAL_HUB", "WAVE_3_GLOBAL"),
        n("KH", "Cambodia", "AS", "KHR", "TRC-KH", "COASTAL_HUB", "WAVE_3_GLOBAL"),
        n("CN", "China", "AS", "CNY", "MIIT", "URBAN_FIBRE", "WAVE_3_GLOBAL"),
        n("CY", "Cyprus", "AS", "EUR", "OCECPR", "ISLAND_ARCHIPELAGO", "WAVE_3_GLOBAL"),
        n("GE", "Georgia", "AS", "GEL", "ComCom", "COASTAL_HUB", "WAVE_3_GLOBAL"),
        n("IN", "India", "AS", "INR", "TRAI", "COASTAL_HUB", "WAVE_2_EXPANSION"),
        n("ID", "Indonesia", "AS", "IDR", "KOMDIGI", "ISLAND_ARCHIPELAGO", "WAVE_2_EXPANSION"),
        n("IR", "Iran", "AS", "IRR", "REQUIRES_LOCAL_TYPE_APPROVAL", "COASTAL_HUB", "WAVE_3_GLOBAL"),
        n("IQ", "Iraq", "AS", "IQD", "CMC", "INLAND_MESH", "WAVE_3_GLOBAL"),
        n("IL", "Israel", "AS", "ILS", "REQUIRES_LOCAL_TYPE_APPROVAL", "COASTAL_HUB", "WAVE_2_EXPANSION"),
        n("JP", "Japan", "AS", "JPY", "MIC", "URBAN_FIBRE", "WAVE_2_EXPANSION"),
        n("JO", "Jordan", "AS", "JOD", "TRC-JO", "INLAND_MESH", "WAVE_3_GLOBAL"),
        n("KZ", "Kazakhstan", "AS", "KZT", "REQUIRES_LOCAL_TYPE_APPROVAL", "INLAND_MESH", "WAVE_3_GLOBAL"),
        n("KW", "Kuwait", "AS", "KWD", "CITRA", "COASTAL_HUB", "WAVE_3_GLOBAL"),
        n("KG", "Kyrgyzstan", "AS", "KGS", "REQUIRES_LOCAL_TYPE_APPROVAL", "INLAND_MESH", "WAVE_3_GLOBAL"),
        n("LA", "Laos", "AS", "LAK", "REQUIRES_LOCAL_TYPE_APPROVAL", "INLAND_MESH", "WAVE_3_GLOBAL"),
        n("LB", "Lebanon", "AS", "LBP", "TRA-LB", "COASTAL_HUB", "WAVE_3_GLOBAL"),
        n("MY", "Malaysia", "AS", "MYR", "MCMC", "COASTAL_HUB", "WAVE_2_EXPANSION"),
        n("MV", "Maldives", "AS", "MVR", "CAM", "ISLAND_ARCHIPELAGO", "WAVE_3_GLOBAL"),
        n("MN", "Mongolia", "AS", "MNT", "CRC-MN", "INLAND_MESH", "WAVE_3_GLOBAL"),
        n("MM", "Myanmar", "AS", "MMK", "REQUIRES_LOCAL_TYPE_APPROVAL", "COASTAL_HUB", "WAVE_3_GLOBAL"),
        n("NP", "Nepal", "AS", "NPR", "NTA", "INLAND_MESH", "WAVE_3_GLOBAL"),
        n("KP", "North Korea", "AS", "KPW", "REQUIRES_LOCAL_TYPE_APPROVAL", "INLAND_MESH", "WAVE_3_GLOBAL"),
        n("OM", "Oman", "AS", "OMR", "TRA-OM", "COASTAL_HUB", "WAVE_3_GLOBAL"),
        n("PK", "Pakistan", "AS", "PKR", "PTA", "COASTAL_HUB", "WAVE_2_EXPANSION"),
        n("PS", "Palestine", "AS", "ILS", "REQUIRES_LOCAL_TYPE_APPROVAL", "INLAND_MESH", "WAVE_3_GLOBAL"),
        n("PH", "Philippines", "AS", "PHP", "NTC-PH", "ISLAND_ARCHIPELAGO", "WAVE_2_EXPANSION"),
        n("QA", "Qatar", "AS", "QAR", "CRA-QA", "COASTAL_HUB", "WAVE_2_EXPANSION"),
        n("SA", "Saudi Arabia", "AS", "SAR", "CST", "COASTAL_HUB", "WAVE_2_EXPANSION"),
        n("SG", "Singapore", "AS", "SGD", "IMDA", "URBAN_FIBRE", "WAVE_2_EXPANSION"),
        n("KR", "South Korea", "AS", "KRW", "MSIT", "URBAN_FIBRE", "WAVE_2_EXPANSION"),
        n("LK", "Sri Lanka", "AS", "LKR", "TRCSL", "ISLAND_ARCHIPELAGO", "WAVE_3_GLOBAL"),
        n("SY", "Syria", "AS", "SYP", "REQUIRES_LOCAL_TYPE_APPROVAL", "COASTAL_HUB", "WAVE_3_GLOBAL"),
        n("TJ", "Tajikistan", "AS", "TJS", "REQUIRES_LOCAL_TYPE_APPROVAL", "INLAND_MESH", "WAVE_3_GLOBAL"),
        n("TH", "Thailand", "AS", "THB", "NBTC", "COASTAL_HUB", "WAVE_2_EXPANSION"),
        n("TL", "Timor-Leste", "AS", "USD", "ANC", "ISLAND_ARCHIPELAGO", "WAVE_3_GLOBAL"),
        n("TR", "Türkiye", "AS", "TRY", "BTK", "COASTAL_HUB", "WAVE_2_EXPANSION"),
        n("TM", "Turkmenistan", "AS", "TMT", "REQUIRES_LOCAL_TYPE_APPROVAL", "INLAND_MESH", "WAVE_3_GLOBAL"),
        n("AE", "United Arab Emirates", "AS", "AED", "TDRA", "URBAN_FIBRE", "WAVE_2_EXPANSION"),
        n("UZ", "Uzbekistan", "AS", "UZS", "REQUIRES_LOCAL_TYPE_APPROVAL", "INLAND_MESH", "WAVE_3_GLOBAL"),
        n("VN", "Vietnam", "AS", "VND", "MIC-VN", "COASTAL_HUB", "WAVE_2_EXPANSION"),
        n("YE", "Yemen", "AS", "YER", "REQUIRES_LOCAL_TYPE_APPROVAL", "COASTAL_HUB", "WAVE_3_GLOBAL"),
        // EUROPE (44)
        n("AL", "Albania", "EU", "ALL", "AKEP", "COASTAL_HUB", "WAVE_3_GLOBAL"),
        n("AD", "Andorra", "EU", "EUR", "REQUIRES_LOCAL_TYPE_APPROVAL", "INLAND_MESH", "WAVE_3_GLOBAL"),
        n("AT", "Austria", "EU", "EUR", "RTR / ETSI", "URBAN_FIBRE", "WAVE_2_EXPANSION"),
        n("BY", "Belarus", "EU", "BYN", "REQUIRES_LOCAL_TYPE_APPROVAL", "INLAND_MESH", "WAVE_3_GLOBAL"),
        n("BE", "Belgium", "EU", "EUR", "BIPT / ETSI", "URBAN_FIBRE", "WAVE_2_EXPANSION"),
        n("BA", "Bosnia and Herzegovina", "EU", "BAM", "RAK", "INLAND_MESH", "WAVE_3_GLOBAL"),
        n("BG", "Bulgaria", "EU", "BGN", "CRC-BG / ETSI", "COASTAL_HUB", "WAVE_3_GLOBAL"),
        n("HR", "Croatia", "EU", "EUR", "HAKOM / ETSI", "COASTAL_HUB", "WAVE_3_GLOBAL"),
        n("CZ", "Czechia", "EU", "CZK", "CTU / ETSI", "URBAN_FIBRE", "WAVE_3_GLOBAL"),
        n("DK", "Denmark", "EU", "DKK", "ETSI", "COASTAL_HUB", "WAVE_2_EXPANSION"),
        n("EE", "Estonia", "EU", "EUR", "TTJA / ETSI", "URBAN_FIBRE", "WAVE_3_GLOBAL"),
        n("FI", "Finland", "EU", "EUR", "Traficom / ETSI", "URBAN_FIBRE", "WAVE_2_EXPANSION"),
        n("FR", "France", "EU", "EUR", "ARCEP / ETSI", "URBAN_FIBRE", "WAVE_2_EXPANSION"),
        n("DE", "Germany", "EU", "EUR", "BNetzA / ETSI", "URBAN_FIBRE", "WAVE_2_EXPANSION"),
        n("GR", "Greece", "EU", "EUR", "EETT / ETSI", "COASTAL_HUB", "WAVE_3_GLOBAL"),
        n("VA", "Holy See (Vatican City)", "EU", "EUR", "REQUIRES_LOCAL_TYPE_APPROVAL", "URBAN_FIBRE", "WAVE_3_GLOBAL"),
        n("HU", "Hungary", "EU", "HUF", "NMHH / ETSI", "INLAND_MESH", "WAVE_3_GLOBAL"),
        n("IS", "Iceland", "EU", "ISK", "ECOI", "ISLAND_ARCHIPELAGO", "WAVE_3_GLOBAL"),
        n("IE", "Ireland", "EU", "EUR", "ComReg / ETSI", "COASTAL_HUB", "WAVE_2_EXPANSION"),
        n("IT", "Italy", "EU", "EUR", "AGCOM / ETSI", "URBAN_FIBRE", "WAVE_2_EXPANSION"),
        n("LV", "Latvia", "EU", "EUR", "SPRK / ETSI", "COASTAL_HUB", "WAVE_3_GLOBAL"),
        n("LI", "Liechtenstein", "EU", "CHF", "AK", "INLAND_MESH", "WAVE_3_GLOBAL"),
        n("LT", "Lithuania", "EU", "EUR", "RRT / ETSI", "COASTAL_HUB", "WAVE_3_GLOBAL"),
        n("LU", "Luxembourg", "EU", "EUR", "ILR / ETSI", "URBAN_FIBRE", "WAVE_3_GLOBAL"),
        n("MT", "Malta", "EU", "EUR", "MCA / ETSI", "ISLAND_ARCHIPELAGO", "WAVE_3_GLOBAL"),
        n("MD", "Moldova", "EU", "MDL", "ANRCETI", "INLAND_MESH", "WAVE_3_GLOBAL"),
        n("MC", "Monaco", "EU", "EUR", "REQUIRES_LOCAL_TYPE_APPROVAL", "URBAN_FIBRE", "WAVE_3_GLOBAL"),
        n("ME", "Montenegro", "EU", "EUR", "EKIP", "COASTAL_HUB", "WAVE_3_GLOBAL"),
        n("NL", "Netherlands", "EU", "EUR", "ACM / ETSI", "URBAN_FIBRE", "WAVE_2_EXPANSION"),
        n("MK", "North Macedonia", "EU", "MKD", "AEK", "INLAND_MESH", "WAVE_3_GLOBAL"),
        n("NO", "Norway", "EU", "NOK", "Nkom", "COASTAL_HUB", "WAVE_2_EXPANSION"),
        n("PL", "Poland", "EU", "PLN", "UKE / ETSI", "URBAN_FIBRE", "WAVE_2_EXPANSION"),
        n("PT", "Portugal", "EU", "EUR", "ANACOM / ETSI", "COASTAL_HUB", "WAVE_2_EXPANSION"),
        n("RO", "Romania", "EU", "RON", "ANCOM / ETSI", "URBAN_FIBRE", "WAVE_3_GLOBAL"),
        n("RU", "Russia", "EU", "RUB", "REQUIRES_LOCAL_TYPE_APPROVAL", "INLAND_MESH", "WAVE_3_GLOBAL"),
        n("SM", "San Marino", "EU", "EUR", "REQUIRES_LOCAL_TYPE_APPROVAL", "INLAND_MESH", "WAVE_3_GLOBAL"),
        n("RS", "Serbia", "EU", "RSD", "RATEL", "INLAND_MESH", "WAVE_3_GLOBAL"),
        n("SK", "Slovakia", "EU", "EUR", "RU / ETSI", "INLAND_MESH", "WAVE_3_GLOBAL"),
        n("SI", "Slovenia", "EU", "EUR", "AKOS / ETSI", "COASTAL_HUB", "WAVE_3_GLOBAL"),
        n("ES", "Spain", "EU", "EUR", "CNMC / ETSI", "URBAN_FIBRE", "WAVE_2_EXPANSION"),
        n("SE", "Sweden", "EU", "SEK", "PTS / ETSI", "URBAN_FIBRE", "WAVE_2_EXPANSION"),
        n("CH", "Switzerland", "EU", "CHF", "OFCOM-CH", "URBAN_FIBRE", "WAVE_2_EXPANSION"),
        n("UA", "Ukraine", "EU", "UAH", "NCEC", "INLAND_MESH", "WAVE_3_GLOBAL"),
        n("GB", "United Kingdom", "EU", "GBP", "Ofcom", "URBAN_FIBRE", "WAVE_1_PILOT"),
        // NORTH AMERICA (23)
        n("AG", "Antigua and Barbuda", "NA", "XCD", "REQUIRES_LOCAL_TYPE_APPROVAL", "ISLAND_ARCHIPELAGO", "WAVE_3_GLOBAL"),
        n("BS", "Bahamas", "NA", "BSD", "URCA", "ISLAND_ARCHIPELAGO", "WAVE_3_GLOBAL"),
        n("BB", "Barbados", "NA", "BBD", "REQUIRES_LOCAL_TYPE_APPROVAL", "ISLAND_ARCHIPELAGO", "WAVE_3_GLOBAL"),
        n("BZ", "Belize", "NA", "BZD", "PUC-BZ", "COASTAL_HUB", "WAVE_3_GLOBAL"),
        n("CA", "Canada", "NA", "CAD", "ISED", "URBAN_FIBRE", "WAVE_1_PILOT"),
        n("CR", "Costa Rica", "NA", "CRC", "SUTEL", "COASTAL_HUB", "WAVE_2_EXPANSION"),
        n("CU", "Cuba", "NA", "CUP", "REQUIRES_LOCAL_TYPE_APPROVAL", "ISLAND_ARCHIPELAGO", "WAVE_3_GLOBAL"),
        n("DM", "Dominica", "NA", "XCD", "ECTEL", "ISLAND_ARCHIPELAGO", "WAVE_3_GLOBAL"),
        n("DO", "Dominican Republic", "NA", "DOP", "INDOTEL", "ISLAND_ARCHIPELAGO", "WAVE_3_GLOBAL"),
        n("SV", "El Salvador", "NA", "USD", "SIGET", "COASTAL_HUB", "WAVE_3_GLOBAL"),
        n("GD", "Grenada", "NA", "XCD", "ECTEL", "ISLAND_ARCHIPELAGO", "WAVE_3_GLOBAL"),
        n("GT", "Guatemala", "NA", "GTQ", "SIT", "COASTAL_HUB", "WAVE_3_GLOBAL"),
        n("HT", "Haiti", "NA", "HTG", "CONATEL-HT", "ISLAND_ARCHIPELAGO", "WAVE_3_GLOBAL"),
        n("HN", "Honduras", "NA", "HNL", "CONATEL-HN", "COASTAL_HUB", "WAVE_3_GLOBAL"),
        n("JM", "Jamaica", "NA", "JMD", "OUR", "ISLAND_ARCHIPELAGO", "WAVE_2_EXPANSION"),
        n("MX", "Mexico", "NA", "MXN", "IFT", "COASTAL_HUB", "WAVE_2_EXPANSION"),
        n("NI", "Nicaragua", "NA", "NIO", "TELCOR", "COASTAL_HUB", "WAVE_3_GLOBAL"),
        n("PA", "Panama", "NA", "PAB", "ASEP", "COASTAL_HUB", "WAVE_2_EXPANSION"),
        n("KN", "Saint Kitts and Nevis", "NA", "XCD", "ECTEL", "ISLAND_ARCHIPELAGO", "WAVE_3_GLOBAL"),
        n("LC", "Saint Lucia", "NA", "XCD", "ECTEL", "ISLAND_ARCHIPELAGO", "WAVE_3_GLOBAL"),
        n("VC", "Saint Vincent and the Grenadines", "NA", "XCD", "ECTEL", "ISLAND_ARCHIPELAGO", "WAVE_3_GLOBAL"),
        n("TT", "Trinidad and Tobago", "NA", "TTD", "TATT", "ISLAND_ARCHIPELAGO", "WAVE_3_GLOBAL"),
        n("US", "United States", "NA", "USD", "FCC", "URBAN_FIBRE", "WAVE_1_PILOT"),
        // OCEANIA (14)
        n("AU", "Australia", "OC", "AUD", "ACMA", "URBAN_FIBRE", "WAVE_1_PILOT"),
        n("FJ", "Fiji", "OC", "FJD", "TAF", "ISLAND_ARCHIPELAGO", "WAVE_2_EXPANSION"),
        n("KI", "Kiribati", "OC", "AUD", "CCK", "ISLAND_ARCHIPELAGO", "WAVE_3_GLOBAL"),
        n("MH", "Marshall Islands", "OC", "USD", "REQUIRES_LOCAL_TYPE_APPROVAL", "ISLAND_ARCHIPELAGO", "WAVE_3_GLOBAL"),
        n("FM", "Micronesia", "OC", "USD", "TRA-FM", "ISLAND_ARCHIPELAGO", "WAVE_3_GLOBAL"),
        n("NR", "Nauru", "OC", "AUD", "REQUIRES_LOCAL_TYPE_APPROVAL", "ISLAND_ARCHIPELAGO", "WAVE_3_GLOBAL"),
        n("NZ", "New Zealand", "OC", "NZD", "RSM / MBIE", "COASTAL_HUB", "WAVE_2_EXPANSION"),
        n("PW", "Palau", "OC", "USD", "REQUIRES_LOCAL_TYPE_APPROVAL", "ISLAND_ARCHIPELAGO", "WAVE_3_GLOBAL"),
        n("PG", "Papua New Guinea", "OC", "PGK", "NICTA", "ISLAND_ARCHIPELAGO", "WAVE_3_GLOBAL"),
        n("WS", "Samoa", "OC", "WST", "OOTR", "ISLAND_ARCHIPELAGO", "WAVE_3_GLOBAL"),
        n("SB", "Solomon Islands", "OC", "SBD", "TCSI", "ISLAND_ARCHIPELAGO", "WAVE_3_GLOBAL"),
        n("TO", "Tonga", "OC", "TOP", "REQUIRES_LOCAL_TYPE_APPROVAL", "ISLAND_ARCHIPELAGO", "WAVE_3_GLOBAL"),
        n("TV", "Tuvalu", "OC", "AUD", "REQUIRES_LOCAL_TYPE_APPROVAL", "ISLAND_ARCHIPELAGO", "WAVE_3_GLOBAL"),
        n("VU", "Vanuatu", "OC", "VUV", "TRBR", "ISLAND_ARCHIPELAGO", "WAVE_3_GLOBAL"),
        // SOUTH AMERICA (12)
        n("AR", "Argentina", "SA", "ARS", "ENACOM", "COASTAL_HUB", "WAVE_2_EXPANSION"),
        n("BO", "Bolivia", "SA", "BOB", "ATT", "INLAND_MESH", "WAVE_3_GLOBAL"),
        n("BR", "Brazil", "SA", "BRL", "ANATEL", "COASTAL_HUB", "WAVE_2_EXPANSION"),
        n("CL", "Chile", "SA", "CLP", "SUBTEL", "COASTAL_HUB", "WAVE_2_EXPANSION"),
        n("CO", "Colombia", "SA", "COP", "CRC-CO", "COASTAL_HUB", "WAVE_2_EXPANSION"),
        n("EC", "Ecuador", "SA", "USD", "ARCOTEL", "COASTAL_HUB", "WAVE_3_GLOBAL"),
        n("GY", "Guyana", "SA", "GYD", "PUC-GY", "COASTAL_HUB", "WAVE_3_GLOBAL"),
        n("PY", "Paraguay", "SA", "PYG", "CONATEL-PY", "INLAND_MESH", "WAVE_3_GLOBAL"),
        n("PE", "Peru", "SA", "PEN", "OSIPTEL", "COASTAL_HUB", "WAVE_2_EXPANSION"),
        n("SR", "Suriname", "SA", "SRD", "TAS", "COASTAL_HUB", "WAVE_3_GLOBAL"),
        n("UY", "Uruguay", "SA", "UYU", "URSEC", "COASTAL_HUB", "WAVE_2_EXPANSION"),
        n("VE", "Venezuela", "SA", "VES", "CONATEL-VE", "COASTAL_HUB", "WAVE_3_GLOBAL"),
        // ANTARCTICA (1 Treaty Zone)
        n("AQ", "Antarctica (Treaty Research Zone)", "AQ", "USD", "ANTARCTIC_TREATY_SYSTEM", "POLAR_RESEARCH", "WAVE_4_TREATY_RESEARCH")
    )

    val sovereignCount: Int get() = NODES.count { it.sovereign }
    val continentCount: Int get() = CONTINENTS.size

    fun hubFor(continentCode: String): ContinentHub =
        CONTINENTS.firstOrNull { it.code == continentCode } ?: CONTINENTS.first()

    fun filterNodes(continentCode: String = "ALL", query: String = ""): List<IspNode> {
        val c = continentCode.trim().uppercase()
        val q = query.trim().lowercase()
        return NODES.filter { node ->
            val matchCont = c == "ALL" || node.continentCode == c
            val matchQuery = q.isEmpty() ||
                node.iso2.lowercase().contains(q) ||
                node.name.lowercase().contains(q) ||
                node.regulator.lowercase().contains(q) ||
                node.currency.lowercase().contains(q)
            matchCont && matchQuery
        }
    }

    fun computeCountryBond(
        node: IspNode,
        scenarioOverride: SignatureOutageScenario? = null
    ): SignatureBondResult? {
        val hub = hubFor(node.continentCode)
        return Pof1FabricEngine.computeSignatureOmniBond(
            bearerIds = node.recommendedBearers,
            mode = hub.defaultMode,
            scenario = scenarioOverride ?: hub.defaultScenario,
            countryCode = node.iso2
        )
    }
}
