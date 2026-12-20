package com.example.data

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

enum class FontStyleKind {
    BRICOLAGE, PLAYFAIR, FRAUNCES, SORA, POPPINS
}

data class PlaybookTask(
    val title: String,
    val destination: String,
    val prefillIdea: String? = null,
    val prefillTopic: String? = null
)

data class BusinessPalette(
    val paper: Color,
    val card: Color,
    val ink: Color,
    val mute: Color,
    val line: Color,
    val accent: Color,
    val accentDark: Color,
    val onAccent: Color,
    val soft: Color,
    val tint: Color,
    val rail: Color,
    val railText: Color,
    val railInk: Color,
    val pulseStart: Color,
    val pulseEnd: Color,
    val isDark: Boolean = false,
    val gold: Color = Color(0xFFF5A524),
    val mint: Color = Color(0xFF12A566),
    val rose: Color = Color(0xFFE5484D),
    val cardRadius: Dp = 16.dp,
    val buttonRadius: Dp = 10.dp
)

data class BusinessPreset(
    val key: String,
    val label: String,
    val emoji: String,
    val greet: String,
    val leadsLabel: String,
    val leadSingular: String,
    val ordersLabel: String,
    val marketingLabel: String,
    val audienceLabel: String,
    val fontKind: FontStyleKind,
    val palette: BusinessPalette,
    val pillars: List<String>,
    val channels: List<String>,
    val paymentsHint: String,
    val leadSources: List<String>,
    val ideas: List<String>,
    val playbook: List<PlaybookTask>,
    val slots: List<String>,
    val isMedical: Boolean = false,
    val isBookingType: Boolean = true,
    val itemsHint: String = "What did they order or book?",
    val amountHint: String = "Amount (₹)"
)

object BusinessPresets {
    private val defaultSlots = listOf("10:00", "11:00", "12:00", "14:00", "15:00", "16:00", "17:00", "18:00")

    val all: List<BusinessPreset> = listOf(
        BusinessPreset(
            key = "salon",
            label = "Salon / Parlour",
            emoji = "💇",
            greet = "Your salon desk",
            leadsLabel = "Enquiries",
            leadSingular = "enquiry",
            ordersLabel = "Appointments",
            marketingLabel = "Reels",
            audienceLabel = "Followers",
            fontKind = FontStyleKind.PLAYFAIR,
            palette = BusinessPalette(
                paper = Color(0xFFFBF2F1), card = Color(0xFFFFFFFF), ink = Color(0xFF3A2230),
                mute = Color(0xFF85666F), line = Color(0xFFEFD9DC), accent = Color(0xFFC2477A),
                accentDark = Color(0xFFA3355F), onAccent = Color.White, soft = Color(0xFFF8E6E8),
                tint = Color(0xFFFBE8EF), rail = Color(0xFF3A2230), railText = Color(0xFFE8CFD6),
                railInk = Color.White, pulseStart = Color(0xFF3A2230), pulseEnd = Color(0xFFC2477A),
                cardRadius = 22.dp, buttonRadius = 24.dp
            ),
            pillars = listOf("Before/after transformations", "Bridal & festive looks", "Hair & skin care tips", "Offers & combos"),
            channels = listOf("Instagram Reels", "WhatsApp", "Google Business"),
            paymentsHint = "Advance booking link (UPI / Razorpay)",
            leadSources = listOf("Instagram DMs", "Google Maps", "Walk-ins", "Referrals"),
            ideas = listOf("Before and after transformation", "Bridal look of the week", "Hair care myth vs fact", "Festive combo offer"),
            playbook = listOf(
                PlaybookTask("Post a before/after reel", "marketing", prefillIdea = "Before and after transformation reel"),
                PlaybookTask("Reply to new enquiries", "leads"),
                PlaybookTask("Plan festive and bridal offers", "research", prefillTopic = "bridal and festive season offers"),
                PlaybookTask("Confirm tomorrow's appointments", "bookings")
            ),
            slots = listOf("10:00", "10:45", "11:30", "12:15", "13:00", "14:00", "14:45", "15:30", "16:15", "17:00", "17:45", "18:30", "19:15"),
            itemsHint = "Bridal makeup, Sat 11am",
            amountHint = "Bill (₹)"
        ),
        BusinessPreset(
            key = "restaurant",
            label = "Restaurant",
            emoji = "🍽️",
            greet = "Kitchen is open",
            leadsLabel = "Guests",
            leadSingular = "guest",
            ordersLabel = "Orders & tables",
            marketingLabel = "Food reels",
            audienceLabel = "Followers",
            fontKind = FontStyleKind.FRAUNCES,
            palette = BusinessPalette(
                paper = Color(0xFFF6F1EA), card = Color(0xFFFFFFFF), ink = Color(0xFF231815),
                mute = Color(0xFF756559), line = Color(0xFFE6DCCF), accent = Color(0xFFD3361B),
                accentDark = Color(0xFFB02A13), onAccent = Color.White, soft = Color(0xFFF1E8DC),
                tint = Color(0xFFFDEBE6), rail = Color(0xFF231815), railText = Color(0xFFE6D9CC),
                railInk = Color.White, pulseStart = Color(0xFF231815), pulseEnd = Color(0xFFD3361B),
                gold = Color(0xFFF2A900), cardRadius = 14.dp, buttonRadius = 10.dp
            ),
            pillars = listOf("Signature dish reels", "Kitchen behind-the-scenes", "Weekend offers", "Customer reviews"),
            channels = listOf("Instagram Reels", "WhatsApp", "Zomato/Google"),
            paymentsHint = "Order payment links + table advance",
            leadSources = listOf("Google Maps", "Instagram", "Swiggy/Zomato", "Walk-ins"),
            ideas = listOf("Signature dish close-up", "Kitchen behind the scenes", "Weekend special offer", "Customer reaction to best seller"),
            playbook = listOf(
                PlaybookTask("Post today's special reel", "marketing", prefillIdea = "Today's special dish reel"),
                PlaybookTask("Check pending orders & tables", "orders"),
                PlaybookTask("Find weekend dining offer ideas", "research", prefillTopic = "weekend dining offers"),
                PlaybookTask("Follow up guest enquiries", "leads")
            ),
            slots = listOf("12:00", "12:30", "13:00", "13:30", "14:00", "19:00", "19:30", "20:00", "20:30", "21:00", "21:30"),
            itemsHint = "Table for 4 at 8pm / 2 thalis",
            amountHint = "Bill (₹)"
        ),
        BusinessPreset(
            key = "clinic",
            label = "Clinic / Doctor",
            emoji = "🩺",
            greet = "Clinic front desk",
            leadsLabel = "Patients",
            leadSingular = "patient",
            ordersLabel = "Appointments",
            marketingLabel = "Health videos",
            audienceLabel = "Followers",
            fontKind = FontStyleKind.SORA,
            palette = BusinessPalette(
                paper = Color(0xFFF1F8F9), card = Color(0xFFFFFFFF), ink = Color(0xFF0C2B36),
                mute = Color(0xFF5A7782), line = Color(0xFFD5E6EA), accent = Color(0xFF0B8A96),
                accentDark = Color(0xFF086F79), onAccent = Color.White, soft = Color(0xFFE6F2F4),
                tint = Color(0xFFE0F3F5), rail = Color(0xFF0C2B36), railText = Color(0xFFD0E5EA),
                railInk = Color.White, pulseStart = Color(0xFF0B8A96), pulseEnd = Color(0xFF0E5C7A),
                cardRadius = 12.dp, buttonRadius = 10.dp
            ),
            pillars = listOf("Health myths vs facts", "Treatment explainers", "Patient FAQs", "Seasonal health tips"),
            channels = listOf("Instagram", "YouTube Shorts", "WhatsApp", "Google Business"),
            paymentsHint = "Consultation fee link (UPI)",
            leadSources = listOf("Google search", "Referrals", "Website form", "WhatsApp"),
            ideas = listOf("Health myth vs fact", "What to expect in first visit", "Seasonal health tip", "Meet the doctor"),
            playbook = listOf(
                PlaybookTask("Reply to patient enquiries", "leads"),
                PlaybookTask("Check today's appointments", "bookings"),
                PlaybookTask("Post a health myth vs fact video", "marketing", prefillIdea = "Health myth vs fact"),
                PlaybookTask("Research seasonal health topics", "research", prefillTopic = "seasonal health awareness topics")
            ),
            slots = listOf("09:00", "09:20", "09:40", "10:00", "10:20", "10:40", "11:00", "11:20", "11:40", "16:00", "16:20", "16:40", "17:00", "17:20", "17:40", "18:00"),
            isMedical = true,
            itemsHint = "Consultation, Dr. name, 5pm",
            amountHint = "Fee (₹)"
        ),
        BusinessPreset(
            key = "hospital",
            label = "Hospital",
            emoji = "🏥",
            greet = "Hospital front desk",
            leadsLabel = "Patients",
            leadSingular = "patient",
            ordersLabel = "Appointments",
            marketingLabel = "Health videos",
            audienceLabel = "Followers",
            fontKind = FontStyleKind.BRICOLAGE,
            palette = BusinessPalette(
                paper = Color(0xFFF2F6FA), card = Color(0xFFFFFFFF), ink = Color(0xFF12253D),
                mute = Color(0xFF5B7089), line = Color(0xFFD3DFEC), accent = Color(0xFF1D6FB8),
                accentDark = Color(0xFF155A96), onAccent = Color.White, soft = Color(0xFFE5EEF7),
                tint = Color(0xFFE3EFFA), rail = Color(0xFF12253D), railText = Color(0xFFC8D8EA),
                railInk = Color.White, pulseStart = Color(0xFF12253D), pulseEnd = Color(0xFF1D6FB8),
                cardRadius = 10.dp, buttonRadius = 8.dp
            ),
            pillars = listOf("Department explainers", "Patient success stories", "Emergency awareness", "Health checkup camps"),
            channels = listOf("Instagram", "YouTube", "WhatsApp", "Google Business"),
            paymentsHint = "Advance OPD fee link",
            leadSources = listOf("Google search", "Referrals", "Ambulance calls", "Website form"),
            ideas = listOf("Department explainer in 40s", "Patient success story", "Emergency awareness reel", "Health checkup camp"),
            playbook = listOf(
                PlaybookTask("Reply to patient enquiries", "leads"),
                PlaybookTask("Confirm today's OPD slots", "bookings"),
                PlaybookTask("Post a health awareness video", "marketing", prefillIdea = "Emergency awareness reel"),
                PlaybookTask("Research health awareness days", "research", prefillTopic = "health awareness days this month")
            ),
            slots = listOf("09:00", "10:00", "11:00", "12:00", "14:00", "15:00", "16:00", "17:00", "18:00", "19:00"),
            isMedical = true,
            itemsHint = "Cardiology OPD, 11am",
            amountHint = "Fee (₹)"
        ),
        BusinessPreset(
            key = "cafe",
            label = "Cafe",
            emoji = "☕",
            greet = "Cafe counter",
            leadsLabel = "Guests",
            leadSingular = "guest",
            ordersLabel = "Orders & tables",
            marketingLabel = "Cafe reels",
            audienceLabel = "Followers",
            fontKind = FontStyleKind.FRAUNCES,
            palette = BusinessPalette(
                paper = Color(0xFFFBF6EF), card = Color(0xFFFFFDF9), ink = Color(0xFF2D1F14),
                mute = Color(0xFF8A7460), line = Color(0xFFE9DBC8), accent = Color(0xFFB45309),
                accentDark = Color(0xFF92400E), onAccent = Color.White, soft = Color(0xFFF6EAD9),
                tint = Color(0xFFFDF3E3), rail = Color(0xFF2D1F14), railText = Color(0xFFE8D9C5),
                railInk = Color.White, pulseStart = Color(0xFF2D1F14), pulseEnd = Color(0xFFB45309),
                cardRadius = 20.dp, buttonRadius = 14.dp
            ),
            pillars = listOf("Signature brews", "Cafe ambience", "New menu launches", "Customer moments"),
            channels = listOf("Instagram Reels", "WhatsApp", "Zomato/Google"),
            paymentsHint = "Order payment links + table advance",
            leadSources = listOf("Google Maps", "Instagram", "Walk-ins", "Swiggy/Zomato"),
            ideas = listOf("Signature brew close-up", "Cafe ambience walkthrough", "New menu launch", "Happy customer moment"),
            playbook = listOf(
                PlaybookTask("Post today's brew reel", "marketing", prefillIdea = "Today's special brew or bake"),
                PlaybookTask("Check table bookings", "bookings"),
                PlaybookTask("Follow up guest enquiries", "leads"),
                PlaybookTask("Find cafe content trends", "research", prefillTopic = "cafe content trends")
            ),
            slots = listOf("09:00", "10:00", "11:00", "12:00", "13:00", "16:00", "17:00", "18:00", "19:00", "20:00", "21:00"),
            itemsHint = "2 cappuccino + 1 cheesecake",
            amountHint = "Bill (₹)"
        ),
        BusinessPreset(
            key = "gym",
            label = "Gym / Fitness",
            emoji = "🏋️",
            greet = "Gym floor",
            leadsLabel = "Member leads",
            leadSingular = "lead",
            ordersLabel = "Memberships",
            marketingLabel = "Fitness reels",
            audienceLabel = "Followers",
            fontKind = FontStyleKind.SORA,
            palette = BusinessPalette(
                paper = Color(0xFF0D0F13), card = Color(0xFF161A21), ink = Color(0xFFEEF1F5),
                mute = Color(0xFF98A3B3), line = Color(0xFF272D38), accent = Color(0xFFC6FF00),
                accentDark = Color(0xFFAEE000), onAccent = Color(0xFF0D0F13), soft = Color(0xFF1E232C),
                tint = Color(0xFF1D2810), rail = Color(0xFF08090C), railText = Color(0xFFAEB7C4),
                railInk = Color(0xFFC6FF00), pulseStart = Color(0xFF161A21), pulseEnd = Color(0xFF2A3A00),
                isDark = true, rose = Color(0xFFFF5D63), mint = Color(0xFF37D48A),
                cardRadius = 10.dp, buttonRadius = 8.dp
            ),
            pillars = listOf("Transformations", "Workout tips", "Diet basics", "Member spotlights"),
            channels = listOf("Instagram Reels", "YouTube Shorts", "WhatsApp"),
            paymentsHint = "Membership & renewal links",
            leadSources = listOf("Instagram", "Walk-ins", "Referrals", "Google Maps"),
            ideas = listOf("Member transformation story", "30-second workout tip", "Diet myth busted", "Trainer spotlight"),
            playbook = listOf(
                PlaybookTask("Call new member leads", "leads"),
                PlaybookTask("Post a transformation reel", "marketing", prefillIdea = "Member transformation story"),
                PlaybookTask("Send renewal links", "orders"),
                PlaybookTask("Plan a seasonal offer", "research", prefillTopic = "gym membership offers")
            ),
            slots = listOf("06:00", "07:00", "08:00", "09:00", "16:00", "17:00", "18:00", "19:00", "20:00", "21:00"),
            itemsHint = "3-month plan, personal training",
            amountHint = "Fee (₹)"
        ),
        BusinessPreset(
            key = "retail",
            label = "Shop / Retail",
            emoji = "🛍️",
            greet = "Your shop counter",
            leadsLabel = "Customers",
            leadSingular = "customer",
            ordersLabel = "Orders",
            marketingLabel = "Product reels",
            audienceLabel = "Followers",
            fontKind = FontStyleKind.SORA,
            palette = BusinessPalette(
                paper = Color(0xFFF5F3FF), card = Color(0xFFFFFFFF), ink = Color(0xFF1A1533),
                mute = Color(0xFF6A6585), line = Color(0xFFE2DDF5), accent = Color(0xFF6C3BFF),
                accentDark = Color(0xFF5528D6), onAccent = Color.White, soft = Color(0xFFEDE9FB),
                tint = Color(0xFFEFEAFF), rail = Color(0xFF1A1533), railText = Color(0xFFD4CFF0),
                railInk = Color.White, pulseStart = Color(0xFF1A1533), pulseEnd = Color(0xFF6C3BFF),
                cardRadius = 18.dp, buttonRadius = 12.dp
            ),
            pillars = listOf("Product demos", "New arrivals", "Styling / usage ideas", "Customer proof"),
            channels = listOf("Instagram Reels", "WhatsApp Catalog", "Facebook"),
            paymentsHint = "Checkout links + COD tracking",
            leadSources = listOf("Instagram", "WhatsApp", "Website", "Marketplaces"),
            ideas = listOf("New arrival unboxing", "How to style this product", "Customer review spotlight", "Limited-time offer"),
            playbook = listOf(
                PlaybookTask("Post a new-arrival reel", "marketing", prefillIdea = "New arrival showcase"),
                PlaybookTask("Send payment links for orders", "orders"),
                PlaybookTask("Answer customer enquiries", "leads"),
                PlaybookTask("Find trending products", "research", prefillTopic = "trending products this season")
            ),
            slots = defaultSlots,
            isBookingType = false,
            itemsHint = "2 kurtis (M), COD",
            amountHint = "Order value (₹)"
        ),
        BusinessPreset(
            key = "real_estate",
            label = "Real estate",
            emoji = "🏠",
            greet = "Sales desk",
            leadsLabel = "Buyers",
            leadSingular = "buyer",
            ordersLabel = "Visits & bookings",
            marketingLabel = "Property videos",
            audienceLabel = "Followers",
            fontKind = FontStyleKind.PLAYFAIR,
            palette = BusinessPalette(
                paper = Color(0xFFF3F3EF), card = Color(0xFFFFFFFF), ink = Color(0xFF14213D),
                mute = Color(0xFF5D6578), line = Color(0xFFDCDCD2), accent = Color(0xFFA97B2C),
                accentDark = Color(0xFF8A6220), onAccent = Color.White, soft = Color(0xFFECECE4),
                tint = Color(0xFFF6EFDE), rail = Color(0xFF14213D), railText = Color(0xFFC9CFDD),
                railInk = Color.White, pulseStart = Color(0xFF14213D), pulseEnd = Color(0xFF2F4272),
                cardRadius = 10.dp, buttonRadius = 8.dp
            ),
            pillars = listOf("Property walkthroughs", "Locality guides", "Buying tips", "Investor FAQs"),
            channels = listOf("YouTube Shorts", "Instagram Reels", "WhatsApp", "Facebook"),
            paymentsHint = "Token / booking amount links",
            leadSources = listOf("Facebook leads", "Google search", "Referrals", "Portals"),
            ideas = listOf("Property walkthrough", "Locality guide in 30s", "First-time buyer mistakes", "Investor FAQ"),
            playbook = listOf(
                PlaybookTask("Call hot buyer leads", "leads"),
                PlaybookTask("Post a property walkthrough", "marketing", prefillIdea = "Property walkthrough"),
                PlaybookTask("Schedule site visits", "bookings"),
                PlaybookTask("Research locality price trends", "research", prefillTopic = "locality property price trends")
            ),
            slots = defaultSlots,
            itemsHint = "3BHK site visit, Sat 4pm",
            amountHint = "Token amount (₹)"
        ),
        BusinessPreset(
            key = "education",
            label = "Coaching",
            emoji = "🎓",
            greet = "Admissions desk",
            leadsLabel = "Students",
            leadSingular = "student",
            ordersLabel = "Admissions",
            marketingLabel = "Study shorts",
            audienceLabel = "Followers",
            fontKind = FontStyleKind.POPPINS,
            palette = BusinessPalette(
                paper = Color(0xFFF2F5FF), card = Color(0xFFFFFFFF), ink = Color(0xFF16204A),
                mute = Color(0xFF5F6B95), line = Color(0xFFDBE2FA), accent = Color(0xFF3D5AFE),
                accentDark = Color(0xFF2740D8), onAccent = Color.White, soft = Color(0xFFE8EDFF),
                tint = Color(0xFFE8EDFF), rail = Color(0xFF16204A), railText = Color(0xFFCCD5F5),
                railInk = Color.White, pulseStart = Color(0xFF3D5AFE), pulseEnd = Color(0xFF16204A),
                gold = Color(0xFFFFB300), cardRadius = 18.dp, buttonRadius = 12.dp
            ),
            pillars = listOf("Study tips", "Result stories", "Doubt-solving shorts", "Course previews"),
            channels = listOf("YouTube Shorts", "Instagram", "WhatsApp", "Telegram"),
            paymentsHint = "Fee instalment links",
            leadSources = listOf("YouTube", "Instagram", "Referrals", "Website form"),
            ideas = listOf("One study trick in 30s", "Result story of a student", "Doubt solved in a minute", "Course preview"),
            playbook = listOf(
                PlaybookTask("Call new student enquiries", "leads"),
                PlaybookTask("Post a study trick short", "marketing", prefillIdea = "One study trick in 30 seconds"),
                PlaybookTask("Send fee instalment links", "orders"),
                PlaybookTask("Research exam-season topics", "research", prefillTopic = "exam season content ideas")
            ),
            slots = defaultSlots,
            itemsHint = "JEE batch, 2-year course",
            amountHint = "Fee (₹)"
        ),
        BusinessPreset(
            key = "services",
            label = "Local services",
            emoji = "🔧",
            greet = "Jobs board",
            leadsLabel = "Enquiries",
            leadSingular = "enquiry",
            ordersLabel = "Bookings",
            marketingLabel = "Showcases",
            audienceLabel = "Followers",
            fontKind = FontStyleKind.BRICOLAGE,
            palette = BusinessPalette(
                paper = Color(0xFFF3F4F6), card = Color(0xFFFFFFFF), ink = Color(0xFF1F2933),
                mute = Color(0xFF616E7C), line = Color(0xFFDDE1E6), accent = Color(0xFFF06A12),
                accentDark = Color(0xFFD1560A), onAccent = Color.White, soft = Color(0xFFE9ECEF),
                tint = Color(0xFFFFF0E5), rail = Color(0xFF1F2933), railText = Color(0xFFCBD2D9),
                railInk = Color.White, pulseStart = Color(0xFF1F2933), pulseEnd = Color(0xFFF06A12),
                cardRadius = 12.dp, buttonRadius = 8.dp
            ),
            pillars = listOf("Work showcases", "Pricing explainers", "Problem → solution tips", "Customer reviews"),
            channels = listOf("Instagram", "WhatsApp", "Google Business"),
            paymentsHint = "Booking advance + invoice links",
            leadSources = listOf("Google Maps", "Referrals", "WhatsApp", "JustDial"),
            ideas = listOf("Before and after of a job", "Common problem & quick fix", "Our pricing explained", "Customer review"),
            playbook = listOf(
                PlaybookTask("Call new job enquiries", "leads"),
                PlaybookTask("Post a before/after job", "marketing", prefillIdea = "Before and after of a job"),
                PlaybookTask("Confirm today's bookings", "bookings"),
                PlaybookTask("Research local search keywords", "research", prefillTopic = "what customers search for locally")
            ),
            slots = defaultSlots,
            itemsHint = "AC service, Sat 10am",
            amountHint = "Quote (₹)"
        ),
        BusinessPreset(
            key = "other",
            label = "Other business",
            emoji = "✨",
            greet = "Your business desk",
            leadsLabel = "Leads",
            leadSingular = "lead",
            ordersLabel = "Orders",
            marketingLabel = "Marketing",
            audienceLabel = "Followers",
            fontKind = FontStyleKind.BRICOLAGE,
            palette = BusinessPalette(
                paper = Color(0xFFF4F6F8), card = Color(0xFFFFFFFF), ink = Color(0xFF0F1B2D),
                mute = Color(0xFF5C6B7E), line = Color(0xFFDDE3EA), accent = Color(0xFF2D5BFF),
                accentDark = Color(0xFF1F45D6), onAccent = Color.White, soft = Color(0xFFEEF1F5),
                tint = Color(0xFFEEF2FF), rail = Color(0xFF0F1B2D), railText = Color(0xFFCFD8E6),
                railInk = Color.White, pulseStart = Color(0xFF0F1B2D), pulseEnd = Color(0xFF1B3A8A),
                cardRadius = 16.dp, buttonRadius = 10.dp
            ),
            pillars = listOf("What we do", "Customer stories", "Tips from the owner", "Offers"),
            channels = listOf("Instagram", "WhatsApp", "Google Business"),
            paymentsHint = "Payment links",
            leadSources = listOf("Instagram", "WhatsApp", "Referrals", "Website"),
            ideas = listOf("Behind the scenes", "Customer story", "Tip from the owner", "Current offer"),
            playbook = listOf(
                PlaybookTask("Follow up new leads", "leads"),
                PlaybookTask("Post a short video", "marketing", prefillIdea = "Behind the scenes"),
                PlaybookTask("Check orders & payments", "orders"),
                PlaybookTask("Run market research", "research")
            ),
            slots = defaultSlots
        )
    )

    fun byKey(key: String?): BusinessPreset =
        all.firstOrNull { it.key == key } ?: all.last()
}
