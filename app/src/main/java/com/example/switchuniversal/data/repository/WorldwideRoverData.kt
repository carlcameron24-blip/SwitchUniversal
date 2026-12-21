package com.example.switchuniversal.data.repository

import com.example.switchuniversal.data.model.CountryProfile

/**
 * Switch Universal Worldwide Rover — Complete Global Directory
 * Covering all 195 sovereign countries and major international rover territories.
 * © 2026 Switch Universal Connect Integrated (Pty) Ltd
 */
object WorldwideRoverData {

    val regions = listOf("All", "Africa", "Americas", "Europe", "Asia-Pacific", "Middle East")

    val countries: List<CountryProfile> = listOf(
        // =========================================================================
        // PRIORITY COMMERCIAL LAUNCH MARKETS (The Big Five)
        // =========================================================================
        CountryProfile("ZA", "South Africa", "Africa", "🇿🇦", "Vodacom / MTN / Telkom / SwitchWAN", true, "+27", "ZAR"),
        CountryProfile("US", "United States", "Americas", "🇺🇸", "AT&T / T-Mobile / Verizon 5G", true, "+1", "USD"),
        CountryProfile("GB", "United Kingdom", "Europe", "🇬🇧", "Vodafone / EE / O2 / Three 5G", true, "+44", "GBP"),
        CountryProfile("AU", "Australia", "Asia-Pacific", "🇦🇺", "Telstra / Optus / TPG 5G", true, "+61", "AUD"),
        CountryProfile("CA", "Canada", "Americas", "🇨🇦", "Rogers / Bell / Telus 5G", true, "+1", "CAD"),

        // =========================================================================
        // AFRICA (54 Sovereign Nations)
        // =========================================================================
        CountryProfile("DZ", "Algeria", "Africa", "🇩🇿", "Djezzy / Ooredoo / Mobilis 4G", false, "+213", "DZD"),
        CountryProfile("AO", "Angola", "Africa", "🇦🇴", "Unitel / Movicel 4G/5G", false, "+244", "AOA"),
        CountryProfile("BJ", "Benin", "Africa", "🇧🇯", "MTN / Moov Africa 4G", false, "+229", "XOF"),
        CountryProfile("BW", "Botswana", "Africa", "🇧🇼", "Mascom / Orange / BTC 4G", false, "+267", "BWP"),
        CountryProfile("BF", "Burkina Faso", "Africa", "🇧🇫", "Orange / Moov Africa 4G", false, "+226", "XOF"),
        CountryProfile("BI", "Burundi", "Africa", "🇧🇮", "Econet Leo / Lumitel 4G", false, "+257", "BIF"),
        CountryProfile("CV", "Cabo Verde", "Africa", "🇨🇻", "CV Movel / Unitel T+ 4G", false, "+238", "CVE"),
        CountryProfile("CM", "Cameroon", "Africa", "🇨🇲", "MTN / Orange Cameroon 4G", false, "+237", "XAF"),
        CountryProfile("CF", "Central African Republic", "Africa", "🇨🇫", "Telecel / Orange 4G", false, "+236", "XAF"),
        CountryProfile("TD", "Chad", "Africa", "🇹🇩", "Airtel / Moov Africa 4G", false, "+235", "XAF"),
        CountryProfile("KM", "Comoros", "Africa", "🇰🇲", "Comores Telecom / Telco 4G", false, "+269", "KMF"),
        CountryProfile("CG", "Congo (Brazzaville)", "Africa", "🇨🇬", "MTN / Airtel 4G", false, "+242", "XAF"),
        CountryProfile("CD", "Congo (DRC)", "Africa", "🇨🇩", "Vodacom DRC / Airtel 4G", false, "+243", "CDF"),
        CountryProfile("CI", "Côte d'Ivoire", "Africa", "🇨🇮", "Orange / MTN / Moov 4G/5G", false, "+225", "XOF"),
        CountryProfile("DJ", "Djibouti", "Africa", "🇩🇯", "Djibouti Telecom 4G", false, "+253", "DJF"),
        CountryProfile("EG", "Egypt", "Africa", "🇪🇬", "Vodafone / Orange / Etisalat 4G/5G", false, "+20", "EGP"),
        CountryProfile("GQ", "Equatorial Guinea", "Africa", "🇬🇶", "Getesa / Muni 4G", false, "+240", "XAF"),
        CountryProfile("ER", "Eritrea", "Africa", "🇪🇷", "EriTel 3G/4G", false, "+291", "ERN"),
        CountryProfile("SZ", "Eswatini", "Africa", "🇸🇿", "MTN Eswatini / Eswatini Mobile", false, "+268", "SZL"),
        CountryProfile("ET", "Ethiopia", "Africa", "🇪🇹", "Ethio Telecom / Safaricom 4G/5G", false, "+251", "ETB"),
        CountryProfile("GA", "Gabon", "Africa", "🇬🇦", "Airtel Gabon / Moov Africa 4G", false, "+241", "XAF"),
        CountryProfile("GM", "Gambia", "Africa", "🇬🇲", "Africell / QCell 4G", false, "+220", "GMD"),
        CountryProfile("GH", "Ghana", "Africa", "🇬🇭", "MTN Ghana / Telecel 4G/5G", false, "+233", "GHS"),
        CountryProfile("GN", "Guinea", "Africa", "🇬🇳", "Orange / MTN Guinea 4G", false, "+224", "GNF"),
        CountryProfile("GW", "Guinea-Bissau", "Africa", "🇬🇼", "Orange / MTN Bissau 4G", false, "+245", "XOF"),
        CountryProfile("KE", "Kenya", "Africa", "🇰🇪", "Safaricom / Airtel Kenya 5G", false, "+254", "KES"),
        CountryProfile("LS", "Lesotho", "Africa", "🇱🇸", "Vodacom Lesotho / Econet 4G", false, "+266", "LSL"),
        CountryProfile("LR", "Liberia", "Africa", "🇱🇷", "Lonestar Cell MTN / Orange 4G", false, "+231", "LRD"),
        CountryProfile("LY", "Libya", "Africa", "🇱🇾", "Libyana / Almadar Aljadid 4G", false, "+218", "LYD"),
        CountryProfile("MG", "Madagascar", "Africa", "🇲🇬", "Telma / Orange / Airtel 4G/5G", false, "+261", "MGA"),
        CountryProfile("MW", "Malawi", "Africa", "🇲🇼", "Airtel Malawi / TNM 4G/5G", false, "+265", "MWK"),
        CountryProfile("ML", "Mali", "Africa", "🇲🇱", "Orange Mali / Malitel 4G", false, "+223", "XOF"),
        CountryProfile("MR", "Mauritania", "Africa", "🇲🇷", "Mauritel / Chinguitel 4G", false, "+222", "MRU"),
        CountryProfile("MU", "Mauritius", "Africa", "🇲🇺", "my.t (Mauritius Telecom) / Emtel 5G", false, "+230", "MUR"),
        CountryProfile("MA", "Morocco", "Africa", "🇲🇦", "Maroc Telecom / Orange / Inwi 4G/5G", false, "+212", "MAD"),
        CountryProfile("MZ", "Mozambique", "Africa", "🇲🇿", "Vodacom Mozambique / Tmcel 4G", false, "+258", "MZN"),
        CountryProfile("NA", "Namibia", "Africa", "🇳🇦", "MTC / TN Mobile 4G/5G", false, "+264", "NAD"),
        CountryProfile("NE", "Niger", "Africa", "🇳🇪", "Airtel Niger / Moov 4G", false, "+227", "XOF"),
        CountryProfile("NG", "Nigeria", "Africa", "🇳🇬", "MTN Nigeria / Airtel / Glo 4G/5G", false, "+234", "NGN"),
        CountryProfile("RW", "Rwanda", "Africa", "🇷🇼", "MTN Rwanda / Airtel Rwanda 4G/5G", false, "+250", "RWF"),
        CountryProfile("ST", "Sao Tome and Principe", "Africa", "🇸🇹", "CST (Companhia Santomense) 4G", false, "+239", "STN"),
        CountryProfile("SN", "Senegal", "Africa", "🇸🇳", "Orange Senegal / Free 4G/5G", false, "+221", "XOF"),
        CountryProfile("SC", "Seychelles", "Africa", "🇸🇨", "Cable & Wireless / Airtel 5G", false, "+248", "SCR"),
        CountryProfile("SL", "Sierra Leone", "Africa", "🇸🇱", "Africell / Orange 4G", false, "+232", "SLE"),
        CountryProfile("SO", "Somalia", "Africa", "🇸🇴", "Hormuud / Somtel 4G/5G", false, "+252", "SOS"),
        CountryProfile("SS", "South Sudan", "Africa", "🇸🇸", "MTN South Sudan / Zain 4G", false, "+211", "SSP"),
        CountryProfile("SD", "Sudan", "Africa", "🇸🇩", "Zain Sudan / MTN 4G", false, "+249", "SDG"),
        CountryProfile("TZ", "Tanzania", "Africa", "🇹🇿", "Vodacom Tanzania / Airtel 4G/5G", false, "+255", "TZS"),
        CountryProfile("TG", "Togo", "Africa", "🇹🇬", "Togocom / Moov Africa 4G/5G", false, "+228", "XOF"),
        CountryProfile("TN", "Tunisia", "Africa", "🇹🇳", "Ooredoo / Orange / Tunisie Telecom 4G", false, "+216", "TND"),
        CountryProfile("UG", "Uganda", "Africa", "🇺🇬", "MTN Uganda / Airtel Uganda 5G", false, "+256", "UGX"),
        CountryProfile("ZM", "Zambia", "Africa", "🇿🇲", "Airtel Zambia / MTN / Zamtel 4G/5G", false, "+260", "ZMW"),
        CountryProfile("ZW", "Zimbabwe", "Africa", "🇿🇼", "Econet Wireless / NetOne 4G/5G", false, "+263", "ZWL"),

        // =========================================================================
        // AMERICAS (35 Sovereign Nations + Key Territories)
        // =========================================================================
        CountryProfile("AG", "Antigua and Barbuda", "Americas", "🇦🇬", "FLOW / Digicel 4G", false, "+1268", "XCD"),
        CountryProfile("AR", "Argentina", "Americas", "🇦🇷", "Claro / Movistar / Personal 5G", false, "+54", "ARS"),
        CountryProfile("BS", "Bahamas", "Americas", "🇧🇸", "BTC / Aliv 4G/5G", false, "+1242", "BSD"),
        CountryProfile("BB", "Barbados", "Americas", "🇧🇧", "Digicel / FLOW 4G", false, "+1246", "BBD"),
        CountryProfile("BZ", "Belize", "Americas", "🇧🇿", "DigiCell / Smart 4G", false, "+501", "BZD"),
        CountryProfile("BO", "Bolivia", "Americas", "🇧🇴", "Entel / Tigo 4G", false, "+591", "BOB"),
        CountryProfile("BR", "Brazil", "Americas", "🇧🇷", "Vivo / Claro / TIM 5G", false, "+55", "BRL"),
        CountryProfile("CL", "Chile", "Americas", "🇨🇱", "Entel / Wom / Movistar 5G", false, "+56", "CLP"),
        CountryProfile("CO", "Colombia", "Americas", "🇨🇴", "Claro / Movistar / Tigo 5G", false, "+57", "COP"),
        CountryProfile("CR", "Costa Rica", "Americas", "🇨🇷", "Kölbi / Liberty / Claro 5G", false, "+506", "CRC"),
        CountryProfile("CU", "Cuba", "Americas", "🇨🇺", "ETECSA (Cubacel) 4G", false, "+53", "CUP"),
        CountryProfile("DM", "Dominica", "Americas", "🇩🇲", "FLOW / Digicel 4G", false, "+1767", "XCD"),
        CountryProfile("DO", "Dominican Republic", "Americas", "🇩🇴", "Claro / Altice 5G", false, "+1809", "DOP"),
        CountryProfile("EC", "Ecuador", "Americas", "🇪🇨", "Claro / Movistar 4G", false, "+593", "USD"),
        CountryProfile("SV", "El Salvador", "Americas", "🇸🇻", "Tigo / Claro 4G/5G", false, "+503", "USD"),
        CountryProfile("GD", "Grenada", "Americas", "🇬🇩", "Digicel / FLOW 4G", false, "+1473", "XCD"),
        CountryProfile("GT", "Guatemala", "Americas", "🇬🇹", "Tigo / Claro 5G", false, "+502", "GTQ"),
        CountryProfile("GY", "Guyana", "Americas", "🇬🇾", "GTT / Digicel 4G", false, "+592", "GYD"),
        CountryProfile("HT", "Haiti", "Americas", "🇭🇹", "Digicel / Natcom 4G", false, "+509", "HTG"),
        CountryProfile("HN", "Honduras", "Americas", "🇭🇳", "Tigo / Claro 4G", false, "+504", "HNL"),
        CountryProfile("JM", "Jamaica", "Americas", "🇯🇲", "Digicel / FLOW 4G/5G", false, "+1876", "JMD"),
        CountryProfile("MX", "Mexico", "Americas", "🇲🇽", "Telcel / AT&T Mexico 5G", false, "+52", "MXN"),
        CountryProfile("NI", "Nicaragua", "Americas", "🇳🇮", "Claro / Tigo 4G", false, "+505", "NIO"),
        CountryProfile("PA", "Panama", "Americas", "🇵🇦", "+Móvil / Tigo 5G", false, "+507", "USD"),
        CountryProfile("PY", "Paraguay", "Americas", "🇵🇾", "Tigo / Personal 4G", false, "+595", "PYG"),
        CountryProfile("PE", "Peru", "Americas", "🇵🇪", "Claro / Movistar / Entel 5G", false, "+51", "PEN"),
        CountryProfile("PR", "Puerto Rico", "Americas", "🇵🇷", "T-Mobile / Claro 5G", false, "+1787", "USD"),
        CountryProfile("KN", "Saint Kitts and Nevis", "Americas", "🇰🇳", "FLOW / Digicel 4G", false, "+1869", "XCD"),
        CountryProfile("LC", "Saint Lucia", "Americas", "🇱🇨", "Digicel / FLOW 4G", false, "+1758", "XCD"),
        CountryProfile("VC", "Saint Vincent and the Grenadines", "Americas", "🇻🇨", "Digicel / FLOW 4G", false, "+1784", "XCD"),
        CountryProfile("SR", "Suriname", "Americas", "🇸🇷", "Telesur / Digicel 4G", false, "+597", "SRD"),
        CountryProfile("TT", "Trinidad and Tobago", "Americas", "🇹🇹", "bmobile / Digicel 4G/5G", false, "+1868", "TTD"),
        CountryProfile("UY", "Uruguay", "Americas", "🇺🇾", "Antel / Claro / Movistar 5G", false, "+598", "UYU"),
        CountryProfile("VE", "Venezuela", "Americas", "🇻🇪", "Movistar / Digitel 4G", false, "+58", "VES"),

        // =========================================================================
        // EUROPE (44 Sovereign Nations + Vatican City)
        // =========================================================================
        CountryProfile("AL", "Albania", "Europe", "🇦🇱", "Vodafone / ONE Albania 4G/5G", false, "+355", "ALL"),
        CountryProfile("AD", "Andorra", "Europe", "🇦🇩", "Andorra Telecom 5G", false, "+376", "EUR"),
        CountryProfile("AT", "Austria", "Europe", "🇦🇹", "A1 Telekom / Magenta / Drei 5G", false, "+43", "EUR"),
        CountryProfile("BY", "Belarus", "Europe", "🇧🇾", "A1 Belarus / MTS 4G", false, "+375", "BYN"),
        CountryProfile("BE", "Belgium", "Europe", "🇧🇪", "Proximus / Orange / Base 5G", false, "+32", "EUR"),
        CountryProfile("BA", "Bosnia and Herzegovina", "Europe", "🇧🇦", "BH Telecom / m:tel 4G", false, "+387", "BAM"),
        CountryProfile("BG", "Bulgaria", "Europe", "🇧🇬", "A1 Bulgaria / Vivacom / Yettel 5G", false, "+359", "BGN"),
        CountryProfile("HR", "Croatia", "Europe", "🇭🇷", "Hrvatski Telekom / A1 5G", false, "+385", "EUR"),
        CountryProfile("CY", "Cyprus", "Europe", "🇨🇾", "Cyta / epic / PrimeTel 5G", false, "+357", "EUR"),
        CountryProfile("CZ", "Czech Republic", "Europe", "🇨🇿", "T-Mobile / O2 / Vodafone 5G", false, "+420", "CZK"),
        CountryProfile("DK", "Denmark", "Europe", "🇩🇰", "TDC / 3 Denmark / Telia 5G", false, "+45", "DKK"),
        CountryProfile("EE", "Estonia", "Europe", "🇪🇪", "Telia / Elisa / Tele2 5G", false, "+372", "EUR"),
        CountryProfile("FI", "Finland", "Europe", "🇫🇮", "Elisa / DNA / Telia 5G", false, "+358", "EUR"),
        CountryProfile("FR", "France", "Europe", "🇫🇷", "Orange / SFR / Bouygues / Free 5G", false, "+33", "EUR"),
        CountryProfile("DE", "Germany", "Europe", "🇩🇪", "Telekom / Vodafone / O2 5G", false, "+49", "EUR"),
        CountryProfile("GR", "Greece", "Europe", "🇬🇷", "Cosmote / Vodafone / Nova 5G", false, "+30", "EUR"),
        CountryProfile("VA", "Holy See (Vatican City)", "Europe", "🇻🇦", "TIM / Vodafone Italia 5G", false, "+39", "EUR"),
        CountryProfile("HU", "Hungary", "Europe", "🇭🇺", "Telekom / Yettel / Vodafone 5G", false, "+36", "HUF"),
        CountryProfile("IS", "Iceland", "Europe", "🇮🇸", "Síminn / Vodafone Iceland / Nova 5G", false, "+354", "ISK"),
        CountryProfile("IE", "Ireland", "Europe", "🇮🇪", "Vodafone / Three / Eir 5G", false, "+353", "EUR"),
        CountryProfile("IT", "Italy", "Europe", "🇮🇹", "TIM / Vodafone / WindTre / Iliad 5G", false, "+39", "EUR"),
        CountryProfile("LV", "Latvia", "Europe", "🇱🇻", "LMT / Tele2 / Bite 5G", false, "+371", "EUR"),
        CountryProfile("LI", "Liechtenstein", "Europe", "🇱🇮", "Telecom Liechtenstein / Salt 5G", false, "+423", "CHF"),
        CountryProfile("LT", "Lithuania", "Europe", "🇱🇹", "Telia / Tele2 / Bite 5G", false, "+370", "EUR"),
        CountryProfile("LU", "Luxembourg", "Europe", "🇱🇺", "POST / Tango / Orange 5G", false, "+352", "EUR"),
        CountryProfile("MT", "Malta", "Europe", "🇲🇹", "epic / GO / Melita 5G", false, "+356", "EUR"),
        CountryProfile("MD", "Moldova", "Europe", "🇲🇩", "Orange Moldova / Moldcell 4G", false, "+373", "MDL"),
        CountryProfile("MC", "Monaco", "Europe", "🇲🇨", "Monaco Telecom 5G", false, "+377", "EUR"),
        CountryProfile("ME", "Montenegro", "Europe", "🇲🇪", "Telekom ME / One / M:tel 5G", false, "+382", "EUR"),
        CountryProfile("NL", "Netherlands", "Europe", "🇳🇱", "KPN / VodafoneZiggo / Odido 5G", false, "+31", "EUR"),
        CountryProfile("MK", "North Macedonia", "Europe", "🇲🇰", "Makedonski Telekom / A1 5G", false, "+389", "MKD"),
        CountryProfile("NO", "Norway", "Europe", "🇳🇴", "Telenor / Telia / Ice 5G", false, "+47", "NOK"),
        CountryProfile("PL", "Poland", "Europe", "🇵🇱", "Orange / Play / Plus / T-Mobile 5G", false, "+48", "PLN"),
        CountryProfile("PT", "Portugal", "Europe", "🇵🇹", "MEO / NOS / Vodafone 5G", false, "+351", "EUR"),
        CountryProfile("RO", "Romania", "Europe", "🇷🇴", "Orange / Vodafone / Digi 5G", false, "+40", "RON"),
        CountryProfile("SM", "San Marino", "Europe", "🇸🇲", "TIM San Marino 5G", false, "+378", "EUR"),
        CountryProfile("RS", "Serbia", "Europe", "🇷🇸", "Telekom Srbija / Yettel / A1 4G/5G", false, "+381", "RSD"),
        CountryProfile("SK", "Slovakia", "Europe", "🇸🇰", "Telekom / Orange / O2 5G", false, "+421", "EUR"),
        CountryProfile("SI", "Slovenia", "Europe", "🇸🇮", "Telekom Slovenije / A1 5G", false, "+386", "EUR"),
        CountryProfile("ES", "Spain", "Europe", "🇪🇸", "Movistar / Vodafone / Orange 5G", false, "+34", "EUR"),
        CountryProfile("SE", "Sweden", "Europe", "🇸🇪", "Telia / Tele2 / Telenor / Tre 5G", false, "+46", "SEK"),
        CountryProfile("CH", "Switzerland", "Europe", "🇨🇭", "Swisscom / Sunrise / Salt 5G", false, "+41", "CHF"),
        CountryProfile("UA", "Ukraine", "Europe", "🇺🇦", "Kyivstar / Vodafone Ukraine / lifecell 4G", false, "+380", "UAH"),

        // =========================================================================
        // ASIA-PACIFIC (48 Sovereign Nations + Key Tech Hubs)
        // =========================================================================
        CountryProfile("AF", "Afghanistan", "Asia-Pacific", "🇦🇫", "Roshan / AWCC 4G", false, "+93", "AFN"),
        CountryProfile("AM", "Armenia", "Asia-Pacific", "🇦🇲", "Viva-MTS / Team Telecom 4G/5G", false, "+374", "AMD"),
        CountryProfile("AZ", "Azerbaijan", "Asia-Pacific", "🇦🇿", "Azercell / Bakcell 4G/5G", false, "+994", "AZN"),
        CountryProfile("BD", "Bangladesh", "Asia-Pacific", "🇧🇩", "Grameenphone / Robi 4G/5G", false, "+880", "BDT"),
        CountryProfile("BT", "Bhutan", "Asia-Pacific", "🇧🇹", "B-Mobile / TashiCell 4G/5G", false, "+975", "BTN"),
        CountryProfile("BN", "Brunei", "Asia-Pacific", "🇧🇳", "UNN (Imagine / Progresif) 5G", false, "+673", "BND"),
        CountryProfile("KH", "Cambodia", "Asia-Pacific", "🇰🇭", "Smart Axiata / Cellcard 4G/5G", false, "+855", "KHR"),
        CountryProfile("CN", "China", "Asia-Pacific", "🇨🇳", "China Mobile / China Telecom / Unicom 5G", false, "+86", "CNY"),
        CountryProfile("FJ", "Fiji", "Asia-Pacific", "🇫🇯", "Vodafone Fiji / Digicel 4G/5G", false, "+679", "FJD"),
        CountryProfile("GE", "Georgia", "Asia-Pacific", "🇬🇪", "MagtiCom / Silknet 4G/5G", false, "+995", "GEL"),
        CountryProfile("HK", "Hong Kong", "Asia-Pacific", "🇭🇰", "CSL / SmarTone / 3 HK 5G", false, "+852", "HKD"),
        CountryProfile("IN", "India", "Asia-Pacific", "🇮🇳", "Jio / Airtel / Vi 5G", false, "+91", "INR"),
        CountryProfile("ID", "Indonesia", "Asia-Pacific", "🇮🇩", "Telkomsel / Indosat / XL 5G", false, "+62", "IDR"),
        CountryProfile("JP", "Japan", "Asia-Pacific", "🇯🇵", "NTT Docomo / SoftBank / au KDDI 5G", false, "+81", "JPY"),
        CountryProfile("KZ", "Kazakhstan", "Asia-Pacific", "🇰🇿", "Kcell / Beeline / Tele2 5G", false, "+7", "KZT"),
        CountryProfile("KI", "Kiribati", "Asia-Pacific", "🇰🇮", "Vodafone Kiribati 4G", false, "+686", "AUD"),
        CountryProfile("KG", "Kyrgyzstan", "Asia-Pacific", "🇰🇬", "MegaCom / Beeline / O! 4G", false, "+996", "KGS"),
        CountryProfile("LA", "Laos", "Asia-Pacific", "🇱🇦", "Unitel / Lao Telecom 4G/5G", false, "+856", "LAK"),
        CountryProfile("MY", "Malaysia", "Asia-Pacific", "🇲🇾", "CelcomDigi / Maxis / U Mobile 5G", false, "+60", "MYR"),
        CountryProfile("MV", "Maldives", "Asia-Pacific", "🇲🇻", "Dhiraagu / Ooredoo 5G", false, "+960", "MVR"),
        CountryProfile("MH", "Marshall Islands", "Asia-Pacific", "🇲🇭", "NTA 4G", false, "+692", "USD"),
        CountryProfile("FM", "Micronesia", "Asia-Pacific", "🇫🇲", "FSM Telecom 4G", false, "+691", "USD"),
        CountryProfile("MN", "Mongolia", "Asia-Pacific", "🇲🇳", "Mobicom / Unitel 4G/5G", false, "+976", "MNT"),
        CountryProfile("MM", "Myanmar", "Asia-Pacific", "🇲🇲", "MPT / ATOM / Mytel 4G", false, "+95", "MMK"),
        CountryProfile("NR", "Nauru", "Asia-Pacific", "🇳🇷", "Digicel Nauru 4G", false, "+674", "AUD"),
        CountryProfile("NP", "Nepal", "Asia-Pacific", "🇳🇵", "Ncell / Nepal Telecom 4G/5G", false, "+977", "NPR"),
        CountryProfile("NZ", "New Zealand", "Asia-Pacific", "🇳🇿", "One NZ / Spark / 2degrees 5G", false, "+64", "NZD"),
        CountryProfile("KP", "North Korea", "Asia-Pacific", "🇰🇵", "Koryolink 3G", false, "+850", "KPW"),
        CountryProfile("PK", "Pakistan", "Asia-Pacific", "🇵🇰", "Jazz / Zong / Telenor 4G", false, "+92", "PKR"),
        CountryProfile("PW", "Palau", "Asia-Pacific", "🇵🇼", "Palau Telecom (PNCC) 4G", false, "+680", "USD"),
        CountryProfile("PG", "Papua New Guinea", "Asia-Pacific", "🇵🇬", "Digicel PNG / Telikom 4G", false, "+675", "PGK"),
        CountryProfile("PH", "Philippines", "Asia-Pacific", "🇵🇭", "Smart / Globe / DITO 5G", false, "+63", "PHP"),
        CountryProfile("WS", "Samoa", "Asia-Pacific", "🇼🇸", "Vodafone Samoa / Digicel 4G", false, "+685", "WST"),
        CountryProfile("SG", "Singapore", "Asia-Pacific", "🇸🇬", "Singtel / StarHub / M1 5G", false, "+65", "SGD"),
        CountryProfile("SB", "Solomon Islands", "Asia-Pacific", "🇸🇧", "Our Telekom / Bmobile 4G", false, "+677", "SBD"),
        CountryProfile("KR", "South Korea", "Asia-Pacific", "🇰🇷", "SK Telecom / KT / LG Uplus 5G", false, "+82", "KRW"),
        CountryProfile("LK", "Sri Lanka", "Asia-Pacific", "🇱🇰", "Dialog / Mobitel 4G/5G", false, "+94", "LKR"),
        CountryProfile("TW", "Taiwan", "Asia-Pacific", "🇹🇼", "Chunghwa / Taiwan Mobile / FarEasTone 5G", false, "+886", "TWD"),
        CountryProfile("TJ", "Tajikistan", "Asia-Pacific", "🇹🇯", "Tcell / Babilon-M 4G/5G", false, "+992", "TJS"),
        CountryProfile("TH", "Thailand", "Asia-Pacific", "🇹🇭", "AIS / True Corporation 5G", false, "+66", "THB"),
        CountryProfile("TL", "Timor-Leste", "Asia-Pacific", "🇹🇱", "Telemor / Timor Telecom 4G", false, "+670", "USD"),
        CountryProfile("TO", "Tonga", "Asia-Pacific", "🇹🇴", "Digicel Tonga / Tonga Communications 4G", false, "+676", "TOP"),
        CountryProfile("TM", "Turkmenistan", "Asia-Pacific", "🇹🇲", "TM CELL (Altyn Asyr) 4G", false, "+993", "TMT"),
        CountryProfile("TV", "Tuvalu", "Asia-Pacific", "🇹🇻", "Tuvalu Telecommunications 4G", false, "+688", "AUD"),
        CountryProfile("UZ", "Uzbekistan", "Asia-Pacific", "🇺🇿", "Ucell / Beeline / Mobiuz 4G/5G", false, "+998", "UZS"),
        CountryProfile("VU", "Vanuatu", "Asia-Pacific", "🇻🇺", "Vodafone Vanuatu / Digicel 4G", false, "+678", "VUV"),
        CountryProfile("VN", "Vietnam", "Asia-Pacific", "🇻🇳", "Viettel / Vinaphone / Mobifone 5G", false, "+84", "VND"),

        // =========================================================================
        // MIDDLE EAST (14 Sovereign Nations + Palestine)
        // =========================================================================
        CountryProfile("BH", "Bahrain", "Middle East", "🇧🇭", "Batelco / Zain / stc Bahrain 5G", false, "+973", "BHD"),
        CountryProfile("IR", "Iran", "Middle East", "🇮🇷", "MCI / Irancell 4G", false, "+98", "IRR"),
        CountryProfile("IQ", "Iraq", "Middle East", "🇮🇶", "Zain Iraq / Asiacell 4G", false, "+964", "IQD"),
        CountryProfile("IL", "Israel", "Middle East", "🇮🇱", "Cellcom / Partner / Pelephone 5G", false, "+972", "ILS"),
        CountryProfile("JO", "Jordan", "Middle East", "🇯🇴", "Zain Jordan / Orange / Umniah 5G", false, "+962", "JOD"),
        CountryProfile("KW", "Kuwait", "Middle East", "🇰🇼", "Zain Kuwait / Ooredoo / stc 5G", false, "+965", "KWD"),
        CountryProfile("LB", "Lebanon", "Middle East", "🇱🇧", "touch / alfa 4G", false, "+961", "USD"),
        CountryProfile("OM", "Oman", "Middle East", "🇴🇲", "Omantel / Ooredoo / Vodafone 5G", false, "+968", "OMR"),
        CountryProfile("PS", "Palestine (State of)", "Middle East", "🇵🇸", "Jawwal / Ooredoo Palestine 4G", false, "+970", "ILS"),
        CountryProfile("QA", "Qatar", "Middle East", "🇶🇦", "Ooredoo Qatar / Vodafone 5G", false, "+974", "QAR"),
        CountryProfile("SA", "Saudi Arabia", "Middle East", "🇸🇦", "stc / Mobily / Zain KSA 5G", false, "+966", "SAR"),
        CountryProfile("SY", "Syria", "Middle East", "🇸🇾", "Syriatel / MTN Syria 4G", false, "+963", "SYP"),
        CountryProfile("TR", "Turkey", "Middle East", "🇹🇷", "Turkcell / Vodafone Turkey / Türk Telekom 5G", false, "+90", "TRY"),
        CountryProfile("AE", "United Arab Emirates", "Middle East", "🇦🇪", "e& (Etisalat) / du 5G", false, "+971", "AED"),
        CountryProfile("YE", "Yemen", "Middle East", "🇾🇪", "Yemen Mobile / YOU Telecom 4G", false, "+967", "YER")
    )

    fun getCountryByCode(code: String): CountryProfile? {
        return countries.find { it.code.equals(code.trim(), ignoreCase = true) }
    }

    fun searchCountries(query: String, region: String = "All"): List<CountryProfile> {
        val q = query.trim().lowercase()
        return countries.filter { profile ->
            val matchesRegion = region == "All" || profile.region.equals(region, ignoreCase = true)
            val matchesQuery = q.isEmpty() ||
                profile.name.lowercase().contains(q) ||
                profile.code.lowercase().contains(q) ||
                profile.dialingCode.contains(q) ||
                profile.roamingNetwork.lowercase().contains(q)
            matchesRegion && matchesQuery
        }
    }
}
