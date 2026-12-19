package com.example.sani_track
import com.google.firebase.FirebaseApp 
import android.content.SharedPreferences
import android.graphics.Color as AndroidColor
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.UserProfileChangeRequest
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.random.Random

// =====================================================================
//  1. THEME  (blue + white only)
// =====================================================================
val Navy = Color(0xFF0B2E6B)
val Blue900 = Color(0xFF0D47A1)
val Blue700 = Color(0xFF1565C0)
val Blue500 = Color(0xFF1E88E5)
val Blue300 = Color(0xFF64B5F6)
val Blue100 = Color(0xFFBBDEFB)
val Blue50 = Color(0xFFE8F3FE)
val White = Color(0xFFFFFFFF)

private val SaniScheme = lightColorScheme(
    primary = Blue700, onPrimary = White,
    primaryContainer = Blue100, onPrimaryContainer = Navy,
    secondary = Blue500,
    background = White, onBackground = Navy,
    surface = White, onSurface = Navy,
    surfaceVariant = Blue50, onSurfaceVariant = Blue900,
    outline = Blue300
)

@Composable
fun SaniTrackTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = SaniScheme, content = content)
}

// two-person icon for the Staff tab
private val PeopleIcon: ImageVector = ImageVector.Builder(
    name = "People", defaultWidth = 24.dp, defaultHeight = 24.dp,
    viewportWidth = 24f, viewportHeight = 24f
).addPath(
    pathData = PathParser().parsePathString(
        "M16 11c1.66 0 2.99-1.34 2.99-3S17.66 5 16 5c-1.66 0-3 1.34-3 3s1.34 3 3 3zm-8 0c1.66 0 2.99-1.34 2.99-3S9.66 5 8 5C6.34 5 5 6.34 5 8s1.34 3 3 3zm0 2c-2.33 0-7 1.17-7 3.5V19h14v-2.5c0-2.33-4.67-3.5-7-3.5zm8 0c-.29 0-.62.02-.97.05 1.16.84 1.97 1.97 1.97 3.45V19h6v-2.5c0-2.33-4.67-3.5-7-3.5z"
    ).toNodes(),
    fill = SolidColor(Color.Black)
).build()

// =====================================================================
//  2. LANGUAGES  (English / Hindi / Marathi)
// =====================================================================
enum class Lang(val label: String) { EN("English"), HI("हिन्दी"), MR("मराठी") }

val LocalLang = compositionLocalOf { Lang.EN }

enum class S(val en: String, val hi: String, val mr: String) {
    TAGLINE("Clean washrooms. Healthy campus.", "स्वच्छ शौचालय, स्वस्थ कैंपस।", "स्वच्छ स्वच्छतागृहे, निरोगी कॅम्पस."),
    COLLEGE("Vidyalankar Polytechnic", "विद्यालंकार पॉलिटेक्निक", "विद्यालंकार पॉलिटेक्निक"),

    LOGIN("Log In", "लॉग इन", "लॉग इन"),
    CREATE_ACCOUNT("Create Account", "खाता बनाएँ", "खाते तयार करा"),
    NAME("Name", "नाम", "नाव"),
    STAFF_ID_HINT("Staff ID (for example S101)", "स्टाफ आईडी (जैसे S101)", "स्टाफ आयडी (उदा. S101)"),
    PASSWORD("Password", "पासवर्ड", "पासवर्ड"),
    CONFIRM_PASSWORD("Confirm password", "पासवर्ड दोबारा डालें", "पासवर्ड पुन्हा टाका"),
    SHOW("Show", "दिखाएँ", "दाखवा"),
    HIDE("Hide", "छिपाएँ", "लपवा"),
    HAVE_ACCOUNT("Already have an account? Log in", "पहले से खाता है? लॉग इन करें", "आधीपासून खाते आहे? लॉग इन करा"),
    SAVED_ON_PHONE("Staff ID %1\$s saved on this phone", "स्टाफ आईडी %1\$s इस फ़ोन में सेव है", "स्टाफ आयडी %1\$s या फोनमध्ये सेव्ह आहे"),
    DIFFERENT_ID("Not you? Use a different staff ID", "आप नहीं हैं? दूसरी स्टाफ आईडी इस्तेमाल करें", "तुम्ही नाही? दुसरा स्टाफ आयडी वापरा"),
    ERR_FILL("Fill in all the fields", "सभी जानकारी भरें", "सर्व माहिती भरा"),
    ERR_ID("Staff ID: 3 to 12 letters or digits", "स्टाफ आईडी: 3 से 12 अक्षर या अंक", "स्टाफ आयडी: 3 ते 12 अक्षरे किंवा अंक"),
    ERR_PASS("Password must be at least 6 characters", "पासवर्ड कम से कम 6 अक्षर का होना चाहिए", "पासवर्ड किमान 6 अक्षरांचा असावा"),
    ERR_PASS_MATCH("The passwords do not match", "पासवर्ड मेल नहीं खाते", "पासवर्ड जुळत नाहीत"),
    ERR_CRED("Wrong name or password", "नाम या पासवर्ड गलत है", "नाव किंवा पासवर्ड चुकीचा आहे"),
    ERR_NAME("This name does not match the staff ID", "यह नाम स्टाफ आईडी से मेल नहीं खाता", "हे नाव स्टाफ आयडीशी जुळत नाही"),
    ERR_EXISTS("This staff ID is already taken", "यह स्टाफ आईडी पहले से मौजूद है", "हा स्टाफ आयडी आधीच अस्तित्वात आहे"),
    ERR_NET("No internet connection", "इंटरनेट कनेक्शन नहीं है", "इंटरनेट कनेक्शन नाही"),
    ERR_GENERIC("Something went wrong. Try again.", "कुछ गड़बड़ हुई। फिर कोशिश करें।", "काहीतरी चूक झाली. पुन्हा प्रयत्न करा."),
    EXISTS_W("This washroom already exists", "यह शौचालय पहले से मौजूद है", "हे स्वच्छतागृह आधीच आहे"),

    TAB_HOME("Home", "होम", "होम"),
    TAB_ALERTS("Alerts", "अलर्ट", "अलर्ट"),
    TAB_STAFF("Staff", "स्टाफ", "स्टाफ"),
    TAB_PROFILE("Profile", "प्रोफ़ाइल", "प्रोफाइल"),

    HELLO("Hello", "नमस्ते", "नमस्कार"),
    WASHROOMS_TITLE("Washrooms", "शौचालय", "स्वच्छतागृहे"),
    ALERT_BTN("+ Alert", "+ अलर्ट", "+ अलर्ट"),
    CLEAN_OF("%1\$d of %2\$d clean", "%2\$d में से %1\$d साफ़", "%2\$d पैकी %1\$d स्वच्छ"),
    CLEAN("Clean", "साफ़", "स्वच्छ"),
    NEED_CLEANING("Need cleaning", "सफ़ाई चाहिए", "स्वच्छता हवी"),
    URGENT("Urgent", "तत्काल", "तातडीचे"),
    CLEANED_TODAY("Cleaned today", "आज साफ़ किए", "आज स्वच्छ केले"),
    ROUNDS_PENDING("Rounds pending", "बाकी राउंड", "बाकी फेऱ्या"),
    DIRTIEST_FIRST("Dirtiest first", "सबसे गंदा पहले", "सर्वात अस्वच्छ आधी"),
    EMPTY_WASHROOMS("No washrooms yet. Add one in the Staff tab.", "अभी कोई शौचालय नहीं। स्टाफ टैब में जोड़ें।", "अजून स्वच्छतागृह नाही. स्टाफ टॅबमध्ये जोडा."),
    VISITORS("Visitors", "आगंतुक", "अभ्यागत"),
    BIN_FILL("Bin fill", "डस्टबिन भरा", "कचरापेटी भरलेली"),
    ODOR("Odor", "दुर्गंध", "दुर्गंध"),
    WATER("Water", "पानी", "पाणी"),
    FLOOR("Floor", "फ़र्श", "फरशी"),
    DRY("Dry", "सूखा", "कोरडी"),
    WET("Wet", "गीला", "ओली"),
    NO_SENSOR("No sensor readings yet", "अभी सेंसर रीडिंग नहीं", "अजून सेन्सर रीडिंग नाही"),
    CONFIRM_CLEANED("Confirm cleaned", "सफ़ाई की पुष्टि करें", "स्वच्छता निश्चित करा"),
    CLEANED_RATIO("%1\$d/3 cleaned today", "आज %1\$d/3 बार साफ़", "आज %1\$d/3 वेळा स्वच्छ"),

    R_MANUAL("Manual alert", "मैन्युअल अलर्ट", "मॅन्युअल अलर्ट"),
    R_WET("Wet floor", "गीला फ़र्श", "ओली फरशी"),
    R_BIN_FULL("Bin full", "डस्टबिन भरा हुआ", "कचरापेटी भरलेली"),
    R_BIN_RISING("Bin filling up", "डस्टबिन भर रहा है", "कचरापेटी भरत आहे"),
    R_ODOR("Odor is high", "दुर्गंध अधिक है", "दुर्गंध जास्त आहे"),
    R_BUSY("Many visitors", "ज़्यादा आगंतुक", "जास्त अभ्यागत"),
    R_OVERDUE("Cleaning missed", "सफ़ाई छूट गई", "स्वच्छता चुकली"),
    R_DUE("Cleaning due now", "अभी सफ़ाई का समय", "आता स्वच्छतेची वेळ"),
    R_OK("All good", "सब ठीक है", "सर्व ठीक आहे"),

    SLOT_MORNING("Morning", "सुबह", "सकाळ"),
    SLOT_AFTERNOON("Afternoon", "दोपहर", "दुपार"),
    SLOT_EVENING("Evening", "शाम", "संध्याकाळ"),
    SLOT_EXTRA("Extra", "अतिरिक्त", "अतिरिक्त"),
    DONE("done", "पूर्ण", "पूर्ण"),
    MISSED("Missed", "छूटा", "चुकले"),
    PENDING("Pending", "बाकी", "बाकी"),

    REMINDER_TITLE("Cleaning reminder", "सफ़ाई अनुस्मारक", "स्वच्छता स्मरणपत्र"),
    REM_DUE("due now", "अभी करना है", "आता करायचे"),
    REM_RULE("Every washroom needs at least 3 cleanings a day", "हर शौचालय की दिन में कम से कम 3 बार सफ़ाई ज़रूरी है", "प्रत्येक स्वच्छतागृहाची दिवसातून किमान 3 वेळा स्वच्छता आवश्यक आहे"),
    REM_POPUP_TEXT("%1\$s round is due: %2\$s", "%1\$s की सफ़ाई का समय: %2\$s", "%1\$s स्वच्छतेची वेळ: %2\$s"),

    ALERTS_TITLE("Alerts", "अलर्ट", "अलर्ट"),
    ACTIVE_ALERTS("Active alerts", "सक्रिय अलर्ट", "सक्रिय अलर्ट"),
    NO_ALERTS("All washrooms are clean", "सभी शौचालय साफ़ हैं", "सर्व स्वच्छतागृहे स्वच्छ आहेत"),
    WEEK_CLEANINGS("Cleanings in the last 7 days", "पिछले 7 दिनों की सफ़ाई", "गेल्या 7 दिवसांची स्वच्छता"),
    TARGET_PER_DAY("Target per day: %1\$d", "रोज़ का लक्ष्य: %1\$d", "दररोजचे लक्ष्य: %1\$d"),

    STAFF_ID_LABEL("Staff ID", "स्टाफ आईडी", "स्टाफ आयडी"),
    LOGOUT("Log out", "लॉग आउट", "लॉग आउट"),
    TODAY_ROUNDS("Today's rounds", "आज के राउंड", "आजच्या फेऱ्या"),
    MY_CLEANINGS("My cleanings", "मेरी सफ़ाई", "माझी स्वच्छता"),
    TAP_HINT("Tap a slot to log a cleaning. Tap your own entry again to undo.", "सफ़ाई दर्ज करने के लिए स्लॉट दबाएँ। हटाने के लिए अपनी एंट्री फिर दबाएँ।", "स्वच्छता नोंदवण्यासाठी स्लॉट दाबा. काढण्यासाठी तुमची नोंद पुन्हा दाबा."),
    ADD_WASHROOM("Add washroom", "शौचालय जोड़ें", "स्वच्छतागृह जोडा"),
    W_NAME("Name (for example Main block)", "नाम (जैसे मेन ब्लॉक)", "नाव (उदा. मेन ब्लॉक)"),
    W_PLACE("Floor and gender (for example Ground floor · Boys)", "मंज़िल और वर्ग (जैसे भूतल · लड़के)", "मजला आणि वर्ग (उदा. तळमजला · मुले)"),
    DELETE("Delete", "हटाएँ", "हटवा"),
    CANCEL("Cancel", "रद्द करें", "रद्द करा"),
    DELETE_Q("Delete this washroom?", "यह शौचालय हटाएँ?", "हे स्वच्छतागृह हटवायचे?"),
    ONLY_OWN("Only the staff who logged it can undo", "केवल दर्ज करने वाला स्टाफ ही हटा सकता है", "फक्त नोंदवणारा कर्मचारीच काढू शकतो"),

    MY_TODAY("My cleanings today", "आज मेरी सफ़ाई", "आज माझी स्वच्छता"),
    THIS_WEEK("This week", "इस सप्ताह", "या आठवड्यात"),
    SAVED_ID_TITLE("Staff ID saved on this phone", "स्टाफ आईडी इस फ़ोन में सेव है", "स्टाफ आयडी या फोनमध्ये सेव्ह आहे"),
    SAVED_ID_SUB("Next time log in with name and password", "अगली बार नाम और पासवर्ड से लॉग इन करें", "पुढच्या वेळी नाव आणि पासवर्डने लॉग इन करा"),
    RECENT_MINE("My recent cleanings", "मेरी हाल की सफ़ाई", "माझी अलीकडील स्वच्छता"),
    NO_MINE("No cleanings logged yet", "अभी कोई सफ़ाई दर्ज नहीं", "अजून स्वच्छता नोंदवलेली नाही"),
    TODAY("Today", "आज", "आज"),

    SETTINGS("Settings", "सेटिंग्स", "सेटिंग्ज"),
    LANGUAGE("Language", "भाषा", "भाषा"),
    REMINDERS("Cleaning reminders", "सफ़ाई अनुस्मारक", "स्वच्छता स्मरणपत्रे"),
    REMINDERS_SUB("Remind me about pending rounds", "बाकी राउंड की याद दिलाएँ", "बाकी फेऱ्यांची आठवण करा"),

    POPUP_URGENT("Cleaning needed now!", "अभी सफ़ाई ज़रूरी है!", "आता स्वच्छता आवश्यक आहे!"),
    OK("OK", "ठीक है", "ठीक आहे"),
    PICK_WASHROOM("Raise alert for…", "किसके लिए अलर्ट करें…", "कोणासाठी अलर्ट करायचा…"),

    D1("Mon", "सोम", "सोम"),
    D2("Tue", "मंगल", "मंगळ"),
    D3("Wed", "बुध", "बुध"),
    D4("Thu", "गुरु", "गुरु"),
    D5("Fri", "शुक्र", "शुक्र"),
    D6("Sat", "शनि", "शनि"),
    D7("Sun", "रवि", "रवि");

    fun t(l: Lang): String = when (l) {
        Lang.EN -> en
        Lang.HI -> hi
        Lang.MR -> mr
    }
}

@Composable
fun S.tr(): String = t(LocalLang.current)

// =====================================================================
//  3. MODELS + TIME HELPERS
// =====================================================================
data class StaffUser(val name: String, val staffId: String)

data class Washroom(
    val id: String,
    val name: String,
    val place: String,
    val visitors: Int?,       // written by the washroom sensor
    val bin: Int?,            // bin fill %
    val odor: Int?,           // odor / gas ppm
    val water: Int?,          // water tank %
    val wet: Boolean?,        // wet floor
    val visitorsBase: Int,    // visitor count at the last cleaning
    val manual: Boolean,      // manual "+ Alert"
    val createdAt: Long
)

data class Cleaning(
    val id: String, val washroomId: String, val slot: Int,
    val staffId: String, val staffName: String, val time: Long, val day: String
)

data class Reminder(val w: Washroom, val slot: Int, val overdue: Boolean)

enum class Level { URGENT, SOON, CLEAN }

// 3 cleaning slots every day (change the hours here if you want)
val SLOT_START = intArrayOf(6, 12, 17)
val SLOT_END = intArrayOf(10, 16, 21)
val SLOT_NAMES = listOf(S.SLOT_MORNING, S.SLOT_AFTERNOON, S.SLOT_EVENING, S.SLOT_EXTRA)

fun dayKey(c: Calendar = Calendar.getInstance()): String =
    SimpleDateFormat("yyyy-MM-dd", Locale.US).format(c.time)

fun todayAt(hour: Int): Long {
    val c = Calendar.getInstance()
    c.set(Calendar.HOUR_OF_DAY, hour)
    c.set(Calendar.MINUTE, 0)
    c.set(Calendar.SECOND, 0)
    c.set(Calendar.MILLISECOND, 0)
    return c.timeInMillis
}

fun daysAgoKey(n: Int): String {
    val c = Calendar.getInstance()
    c.add(Calendar.DAY_OF_YEAR, -n)
    return dayKey(c)
}

fun timeText(t: Long): String = SimpleDateFormat("HH:mm", Locale.US).format(Date(t))

// document id of a washroom, made from its name (the sensor writes to this id)
fun slugOf(name: String, place: String): String =
    (name + " " + place).lowercase(Locale.US)
        .replace(Regex("[^a-z0-9]+"), "-").trim('-').take(60)
        .ifEmpty { "washroom-" + System.currentTimeMillis() }

// =====================================================================
//  4. REPOSITORY  (Firebase login + shared data, all state lives here)
// =====================================================================
private fun DocumentSnapshot.num(f: String): Int? = (get(f) as? Number)?.toInt()

class Repo(private val prefs: SharedPreferences) {
    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    var lang by mutableStateOf(
        runCatching { Lang.valueOf(prefs.getString("lang", "EN") ?: "EN") }.getOrDefault(Lang.EN)
    )
    var remindersOn by mutableStateOf(prefs.getBoolean("reminders", true))
    var user by mutableStateOf<StaffUser?>(null)
    var savedStaffId by mutableStateOf(prefs.getString("savedStaffId", "") ?: "")
    var washrooms by mutableStateOf<List<Washroom>>(emptyList())
    var cleanings by mutableStateOf<List<Cleaning>>(emptyList())
    var clock by mutableStateOf(System.currentTimeMillis())   // ticks every 20 s

    private var regW: ListenerRegistration? = null
    private var regC: ListenerRegistration? = null

    init {
        auth.currentUser?.let { setUserFrom(it); startListening() }
    }

    // ---------- settings ----------
    fun setLanguage(l: Lang) { lang = l; prefs.edit().putString("lang", l.name).apply() }
    fun setReminders(on: Boolean) { remindersOn = on; prefs.edit().putBoolean("reminders", on).apply() }

    // ---------- login: name + password. The staff ID is saved on the phone ----------
    private fun emailOf(id: String) = id.trim().lowercase(Locale.US) + "@sanitrack.app"

    private fun rememberId(id: String) {
        val v = id.trim().uppercase(Locale.US)
        savedStaffId = v
        prefs.edit().putString("savedStaffId", v).apply()
    }

    fun forgetSavedId() {
        savedStaffId = ""
        prefs.edit().remove("savedStaffId").apply()
    }

    private fun setUserFrom(u: FirebaseUser) {
        val id = (u.email ?: "").substringBefore("@").uppercase(Locale.US)
        user = StaffUser(u.displayName?.ifBlank { null } ?: id, id)
        rememberId(id)
    }

    private fun errorOf(e: Exception): S = when (e) {
        is FirebaseNetworkException -> S.ERR_NET
        is FirebaseAuthUserCollisionException -> S.ERR_EXISTS
        is FirebaseAuthWeakPasswordException -> S.ERR_PASS
        is FirebaseAuthInvalidCredentialsException, is FirebaseAuthInvalidUserException -> S.ERR_CRED
        else -> S.ERR_GENERIC
    }

    fun signIn(name: String, id: String, password: String, done: (S?) -> Unit) {
        auth.signInWithEmailAndPassword(emailOf(id), password)
            .addOnSuccessListener {
                val u = auth.currentUser
                if (u == null) {
                    done(S.ERR_GENERIC)
                } else {
                    val dn = u.displayName?.trim().orEmpty()
                    if (dn.isNotEmpty() && !dn.equals(name.trim(), ignoreCase = true)) {
                        auth.signOut()
                        done(S.ERR_NAME)
                    } else {
                        setUserFrom(u)
                        startListening()
                        done(null)
                    }
                }
            }
            .addOnFailureListener { done(errorOf(it)) }
    }

    fun signUp(name: String, id: String, password: String, done: (S?) -> Unit) {
        auth.createUserWithEmailAndPassword(emailOf(id), password)
            .addOnSuccessListener { res ->
                val u = res.user
                if (u == null) {
                    done(S.ERR_GENERIC)
                } else {
                    val req = UserProfileChangeRequest.Builder().setDisplayName(name.trim()).build()
                    u.updateProfile(req).addOnCompleteListener {
                        user = StaffUser(name.trim(), id.trim().uppercase(Locale.US))
                        rememberId(id)
                        startListening()
                        done(null)
                    }
                }
            }
            .addOnFailureListener { done(errorOf(it)) }
    }

    fun signOut() {
        stopListening()
        auth.signOut()
        user = null
        washrooms = emptyList()
        cleanings = emptyList()
    }

    // ---------- live data from Firestore ----------
    private fun startListening() {
        stopListening()
        regW = db.collection("washrooms").addSnapshotListener { snap, _ ->
            if (snap != null) {
                washrooms = snap.documents.map { d ->
                    Washroom(
                        id = d.id,
                        name = d.getString("name") ?: d.id,
                        place = d.getString("place") ?: "",
                        visitors = d.num("visitors"),
                        bin = d.num("bin"),
                        odor = d.num("odor"),
                        water = d.num("water"),
                        wet = d.getBoolean("wet"),
                        visitorsBase = d.num("visitorsBase") ?: 0,
                        manual = d.getBoolean("manual") ?: false,
                        createdAt = (d.get("createdAt") as? Number)?.toLong() ?: 0L
                    )
                }
            }
        }
        regC = db.collection("cleanings")
            .whereGreaterThanOrEqualTo("day", daysAgoKey(6))
            .addSnapshotListener { snap, _ ->
                if (snap != null) {
                    cleanings = snap.documents.mapNotNull { d ->
                        val wid = d.getString("washroomId") ?: return@mapNotNull null
                        Cleaning(
                            id = d.id, washroomId = wid,
                            slot = d.num("slot") ?: 0,
                            staffId = d.getString("staffId") ?: "",
                            staffName = d.getString("staffName") ?: "",
                            time = (d.get("time") as? Number)?.toLong() ?: 0L,
                            day = d.getString("day") ?: ""
                        )
                    }
                }
            }
    }

    private fun stopListening() {
        regW?.remove(); regW = null
        regC?.remove(); regC = null
    }

    // ---------- today's cleaning rounds ----------
    private fun today(): String = dayKey(Calendar.getInstance().apply { timeInMillis = clock })

    fun todayCleanings(id: String): List<Cleaning> =
        cleanings.filter { it.washroomId == id && it.day == today() }

    fun doneSlots(id: String): Set<Int> = todayCleanings(id).map { it.slot }.toSet()
    fun doneCount(id: String): Int = doneSlots(id).count { it in 0..2 }

    fun overdueSlots(w: Washroom): List<Int> {
        val done = doneSlots(w.id)
        return (0..2).filter {
            it !in done && clock >= todayAt(SLOT_END[it]) && w.createdAt < todayAt(SLOT_END[it])
        }
    }

    fun dueSlots(w: Washroom): List<Int> {
        val done = doneSlots(w.id)
        return (0..2).filter {
            it !in done && clock >= todayAt(SLOT_START[it]) && clock < todayAt(SLOT_END[it]) &&
                    w.createdAt < todayAt(SLOT_END[it])
        }
    }

    fun reminders(): List<Reminder> {
        val out = mutableListOf<Reminder>()
        for (w in washrooms) {
            for (s in overdueSlots(w)) out.add(Reminder(w, s, true))
            for (s in dueSlots(w)) out.add(Reminder(w, s, false))
        }
        return out
    }

    fun nextSlot(id: String): Int {
        val done = doneSlots(id)
        (0..2).firstOrNull { it !in done && clock >= todayAt(SLOT_START[it]) && clock < todayAt(SLOT_END[it]) }
            ?.let { return it }
        (0..2).firstOrNull { it !in done && clock >= todayAt(SLOT_END[it]) }?.let { return it }
        (0..2).firstOrNull { it !in done }?.let { return it }
        return 3
    }

    // ---------- dirtiness score 0-100 (dirty washrooms go on top) ----------
    fun effVisitors(w: Washroom): Int = max(0, (w.visitors ?: 0) - w.visitorsBase)

    fun score(w: Washroom): Int {
        var s = min(effVisitors(w) * 0.5, 30.0) +
                (w.bin ?: 0) * 0.4 +
                min((w.odor ?: 0) / 20.0, 20.0)
        if (w.wet == true) s = max(s + 20, 45.0)
        if (w.manual) s += 45
        val od = overdueSlots(w).size
        s += od * 12
        if (od > 0) s = max(s, 40.0 + od * 8)
        return s.toInt().coerceIn(0, 100)
    }

    fun level(w: Washroom): Level {
        val s = score(w)
        return when {
            s >= 70 -> Level.URGENT
            s >= 40 -> Level.SOON
            else -> Level.CLEAN
        }
    }

    fun reasonOf(w: Washroom): S = when {
        w.manual -> S.R_MANUAL
        w.wet == true -> S.R_WET
        (w.bin ?: 0) >= 80 -> S.R_BIN_FULL
        (w.odor ?: 0) >= 300 -> S.R_ODOR
        overdueSlots(w).isNotEmpty() -> S.R_OVERDUE
        (w.bin ?: 0) >= 50 -> S.R_BIN_RISING
        effVisitors(w) >= 40 -> S.R_BUSY
        dueSlots(w).isNotEmpty() -> S.R_DUE
        else -> S.R_OK
    }

    // ---------- dashboard numbers ----------
    fun cleanCount() = washrooms.count { level(it) == Level.CLEAN }
    fun cleanedToday(): Int = cleanings.count { it.day == today() }
    fun roundsPending(): Int = washrooms.sumOf { 3 - doneCount(it.id) }

    // ---------- actions ----------
    fun markCleaned(w: Washroom, slot: Int) {
        val u = user ?: return
        val now = System.currentTimeMillis()
        db.collection("cleanings").add(
            mapOf(
                "washroomId" to w.id, "slot" to slot,
                "staffId" to u.staffId, "staffName" to u.name,
                "time" to now, "day" to dayKey()
            )
        )
        db.collection("washrooms").document(w.id).update(
            mapOf("visitorsBase" to (w.visitors ?: 0), "manual" to false, "lastCleaned" to now)
        )
    }

    fun undoClean(c: Cleaning) {
        db.collection("cleanings").document(c.id).delete()
    }

    fun raiseAlert(w: Washroom) {
        db.collection("washrooms").document(w.id).update(
            mapOf("manual" to true, "alertAt" to System.currentTimeMillis())
        )
    }

    fun addWashroom(name: String, place: String, done: (S?) -> Unit) {
        val n = name.trim()
        val p = place.trim()
        if (n.isEmpty()) { done(S.ERR_FILL); return }
        val id = slugOf(n, p)
        if (washrooms.any { it.id == id }) { done(S.EXISTS_W); return }
        db.collection("washrooms").document(id).set(
            mapOf(
                "name" to n, "place" to p,
                "createdAt" to System.currentTimeMillis(),
                "createdBy" to (user?.staffId ?: "")
            )
        ).addOnFailureListener { done(S.ERR_GENERIC) }
        done(null)
    }

    fun deleteWashroom(w: Washroom) {
        db.collection("washrooms").document(w.id).delete()
    }
}

// =====================================================================
//  5. SPLASH  (cleaning animation, plays every time the app opens)
// =====================================================================
private data class Bubble(val x: Float, val r: Float, val speed: Float, val phase: Float)

@Composable
fun SplashScreen(onDone: () -> Unit) {
    val p = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        p.animateTo(1f, tween(3000, easing = LinearEasing))
        delay(350)
        onDone()
    }
    val bubbles = remember {
        List(16) {
            Bubble(
                Random.nextFloat(), 6f + Random.nextFloat() * 20f,
                0.5f + Random.nextFloat() * 0.9f, Random.nextFloat()
            )
        }
    }
    val t = p.value

    Box(
        Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Blue900, Blue700, Blue500)))
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            bubbles.forEach { b ->
                val y = h * (1f - ((t * b.speed + b.phase) % 1f))
                val x = w * b.x + sin((t * 6f + b.phase * 6f).toDouble()).toFloat() * 10.dp.toPx()
                val rad = b.r.dp.toPx()
                drawCircle(White.copy(alpha = 0.12f), rad, Offset(x, y))
                drawCircle(White.copy(alpha = 0.45f), rad, Offset(x, y), style = Stroke(1.5f.dp.toPx()))
            }

            val cx = w / 2f
            val cy = h * 0.40f
            val r0 = 44.dp.toPx()

            val s = FastOutSlowInEasing.transform((t / 0.35f).coerceIn(0f, 1f))
            if (s > 0f) drawDrop(cx, cy, r0 * s, White)

            val rp = ((t - 0.15f) / 0.5f).coerceIn(0f, 1f)
            if (rp > 0f && rp < 1f) {
                drawCircle(
                    White.copy(alpha = 0.35f * (1f - rp)), r0 * (1.6f + rp * 1.4f),
                    Offset(cx, cy + 0.2f * r0), style = Stroke(2.dp.toPx())
                )
            }

            val tk = ((t - 0.5f) / 0.2f).coerceIn(0f, 1f)
            val a = Offset(cx - 0.38f * r0, cy + 0.45f * r0)
            val b = Offset(cx - 0.08f * r0, cy + 0.78f * r0)
            val c = Offset(cx + 0.45f * r0, cy + 0.10f * r0)
            fun mix(o1: Offset, o2: Offset, f: Float) =
                Offset(o1.x + (o2.x - o1.x) * f, o1.y + (o2.y - o1.y) * f)
            if (tk > 0f) {
                drawLine(Blue700, a, mix(a, b, (tk * 2f).coerceAtMost(1f)), 7.dp.toPx(), StrokeCap.Round)
            }
            if (tk > 0.5f) {
                drawLine(Blue700, b, mix(b, c, ((tk - 0.5f) * 2f).coerceAtMost(1f)), 7.dp.toPx(), StrokeCap.Round)
            }

            val sp = ((t - 0.7f) / 0.25f).coerceIn(0f, 1f)
            if (sp > 0f) {
                drawStar(Offset(cx + 70.dp.toPx(), cy - 60.dp.toPx()), 14.dp.toPx() * sp, White)
                drawStar(Offset(cx - 80.dp.toPx(), cy - 20.dp.toPx()), 10.dp.toPx() * sp, Blue100)
                drawStar(Offset(cx + 85.dp.toPx(), cy + 50.dp.toPx()), 8.dp.toPx() * sp, White)
            }
        }

        val textAlpha = ((t - 0.45f) / 0.3f).coerceIn(0f, 1f)
        Column(
            Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Spacer(Modifier.height(120.dp))
            Text(
                "SaniTrack", color = White, fontSize = 40.sp,
                fontWeight = FontWeight.ExtraBold, modifier = Modifier.alpha(textAlpha)
            )
            Spacer(Modifier.height(6.dp))
            Text(S.TAGLINE.tr(), color = Blue100, fontSize = 15.sp, modifier = Modifier.alpha(textAlpha))
            Spacer(Modifier.height(48.dp))
            Box(
                Modifier
                    .width(200.dp)
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(White.copy(alpha = 0.25f))
            ) {
                Box(Modifier.fillMaxHeight().fillMaxWidth(t).background(White))
            }
        }
    }
}

private fun DrawScope.drawDrop(cx: Float, cy: Float, r: Float, color: Color) {
    val path = Path().apply {
        moveTo(cx, cy - 1.4f * r)
        cubicTo(cx + 0.5f * r, cy - 0.6f * r, cx + r, cy - 0.1f * r, cx + r, cy + 0.4f * r)
        cubicTo(cx + r, cy + 0.95f * r, cx + 0.55f * r, cy + 1.4f * r, cx, cy + 1.4f * r)
        cubicTo(cx - 0.55f * r, cy + 1.4f * r, cx - r, cy + 0.95f * r, cx - r, cy + 0.4f * r)
        cubicTo(cx - r, cy - 0.1f * r, cx - 0.5f * r, cy - 0.6f * r, cx, cy - 1.4f * r)
        close()
    }
    drawPath(path, color)
}

private fun DrawScope.drawStar(c: Offset, r: Float, color: Color) {
    if (r <= 0f) return
    val path = Path()
    for (i in 0 until 8) {
        val rad = if (i % 2 == 0) r else r * 0.28f
        val ang = Math.toRadians((-90 + i * 45).toDouble())
        val x = c.x + (rad * cos(ang)).toFloat()
        val y = c.y + (rad * sin(ang)).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    drawPath(path, color)
}

@Composable
fun Logo(
    modifier: Modifier = Modifier,
    primaryColor: Color = White,
    secondaryColor: Color = Blue50,
    dividerColor: Color = Blue100
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier
    ) {
        Text(
            text = "VP",
            color = primaryColor,
            fontSize = 28.sp,
            fontWeight = FontWeight.Black,
            fontFamily = androidx.compose.ui.text.font.FontFamily.Serif,
            letterSpacing = (-1).sp
        )
        Box(
            modifier = Modifier
                .width(2.dp)
                .height(28.dp)
                .background(dividerColor)
        )
        Column(verticalArrangement = Arrangement.Center) {
            Text(
                text = "Vidyalankar",
                color = secondaryColor,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                lineHeight = 14.sp
            )
            Text(
                text = "Polytechnic",
                color = secondaryColor,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                lineHeight = 14.sp
            )
        }
    }
}

@Composable
fun LogoTile(width: Dp = 140.dp) {
    Logo(primaryColor = White, secondaryColor = Blue50, dividerColor = Blue100)
}

@Composable
fun Avatar(initial: String, size: Dp = 42.dp) {
    Box(Modifier.size(size).clip(CircleShape).background(White), contentAlignment = Alignment.Center) {
        Text(initial, color = Blue700, fontSize = (size.value * 0.42f).sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun BlueHeader(
    title: String,
    subtitle: String,
    leading: (@Composable () -> Unit)? = null,
    action: (@Composable () -> Unit)? = null,
    extra: @Composable ColumnScope.() -> Unit = {}
) {
    Column(
        Modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(listOf(Blue900, Blue500)),
                RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp)
            )
            .statusBarsPadding()
            .padding(horizontal = 20.dp, vertical = 18.dp)
    ) {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(Modifier.weight(1f, fill = false)) {
                leading?.invoke()
            }
            action?.invoke()
        }
        Spacer(Modifier.height(14.dp))
        Text(subtitle, color = Blue100, fontSize = 13.sp)
        Spacer(Modifier.height(2.dp))
        Text(title, color = White, fontSize = 28.sp, fontWeight = FontWeight.Bold)
        extra()
    }
}

// settings gear in the top right corner
@Composable
fun GearButton(onClick: () -> Unit) {
    IconButton(onClick = onClick) {
        Icon(Icons.Default.Settings, contentDescription = "Settings", tint = White)
    }
}

@Composable
fun HeaderButton(text: String, onClick: () -> Unit) {
    Row(
        Modifier
            .clip(RoundedCornerShape(50))
            .border(1.5.dp, White, RoundedCornerShape(50))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text, color = White, fontSize = 13.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
fun Pill(text: String, strong: Boolean = false) {
    Box(
        Modifier
            .clip(RoundedCornerShape(50))
            .background(if (strong) Blue900 else Blue100)
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(text, color = if (strong) White else Blue900, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
fun SectionTitle(text: String) {
    Text(text, color = Navy, fontSize = 17.sp, fontWeight = FontWeight.Bold)
}

@Composable
fun StatCard(label: String, value: String, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(20.dp)
    Column(
        modifier.clip(shape).background(Blue50).border(1.dp, Blue100, shape).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(label, color = Blue700, fontSize = 13.sp)
        Text(value, color = Navy, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold)
    }
}

@Composable
fun Ring(fraction: Float, text: String, ringSize: Dp = 96.dp) {
    val sweep by animateFloatAsState(fraction.coerceIn(0f, 1f) * 360f, tween(900), label = "ring")
    Box(Modifier.size(ringSize), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val stroke = 11.dp.toPx()
            val inset = stroke / 2f
            val arcSize = Size(size.width - stroke, size.height - stroke)
            drawArc(Blue100, 0f, 360f, false, topLeft = Offset(inset, inset), size = arcSize, style = Stroke(stroke, cap = StrokeCap.Round))
            drawArc(Blue700, -90f, sweep, false, topLeft = Offset(inset, inset), size = arcSize, style = Stroke(stroke, cap = StrokeCap.Round))
        }
        Text(text, color = Navy, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
    }
}

@Composable
fun ReminderBanner(repo: Repo) {
    val list = repo.reminders()
    if (list.isEmpty()) return
    val slotNames = SLOT_NAMES.map { it.tr() }
    val missed = S.MISSED.tr()
    val due = S.REM_DUE.tr()
    val shape = RoundedCornerShape(18.dp)
    val groups = list.groupBy { it.w }.entries.toList()
    Column(
        Modifier.fillMaxWidth().clip(shape).background(Blue100).border(2.dp, Blue900, shape).padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text("⏰ " + S.REMINDER_TITLE.tr(), color = Navy, fontSize = 14.sp, fontWeight = FontWeight.Bold)
        groups.take(4).forEach { (w, rs) ->
            val txt = rs.joinToString(", ") { slotNames[it.slot] + " " + (if (it.overdue) missed else due) }
            Text("${w.name} · $txt", color = Navy, fontSize = 13.sp)
        }
        if (groups.size > 4) Text("+ ${groups.size - 4}", color = Blue700, fontSize = 12.sp)
        Text(S.REM_RULE.tr(), color = Blue700, fontSize = 11.sp)
    }
}

@Composable
fun reasonText(repo: Repo, w: Washroom): String {
    val r = repo.reasonOf(w)
    val bin = w.bin
    return if ((r == S.R_BIN_FULL || r == S.R_BIN_RISING) && bin != null) "${r.tr()} ($bin%)" else r.tr()
}

// =====================================================================
//  7. LOG IN / CREATE ACCOUNT  (wave design)
// =====================================================================
private fun DrawScope.waveShape(color: Color, y: Float, amp: Float, fromTop: Boolean) {
    val w = size.width
    val h = size.height
    val p = Path()
    if (fromTop) { p.moveTo(0f, 0f); p.lineTo(w, 0f) } else { p.moveTo(0f, h); p.lineTo(w, h) }
    p.lineTo(w, y)
    p.cubicTo(w * 0.75f, y - amp, w * 0.55f, y + amp, w * 0.35f, y)
    p.cubicTo(w * 0.2f, y - amp, w * 0.1f, y + amp * 0.6f, 0f, y + amp * 0.3f)
    p.close()
    drawPath(p, color)
}

private fun DrawScope.drawAuthBackground() {
    val w = size.width
    val h = size.height
    waveShape(Blue900, h * 0.17f, h * 0.035f, true)
    waveShape(Blue500.copy(alpha = 0.55f), h * 0.22f, h * 0.04f, true)
    waveShape(Blue100.copy(alpha = 0.7f), h * 0.27f, h * 0.035f, true)
    waveShape(Blue100.copy(alpha = 0.6f), h * 0.90f, h * 0.03f, false)
    waveShape(Blue300.copy(alpha = 0.7f), h * 0.945f, h * 0.025f, false)

    // small restroom icons at the bottom right
    val ic = Color(0xFF90CAF9)
    val u = w / 284f
    val base = h * 0.925f
    val man = w * 0.78f
    drawCircle(ic, 6 * u, Offset(man, base))
    drawRoundRect(ic, Offset(man - 6 * u, base + 8 * u), Size(12 * u, 20 * u), CornerRadius(6 * u, 6 * u))
    drawRoundRect(ic, Offset(man - 5 * u, base + 26 * u), Size(4 * u, 14 * u), CornerRadius(2 * u, 2 * u))
    drawRoundRect(ic, Offset(man + 1 * u, base + 26 * u), Size(4 * u, 14 * u), CornerRadius(2 * u, 2 * u))
    drawRect(ic, Offset(w * 0.86f, base - 8 * u), Size(2.5f * u, 50 * u))
    val wom = w * 0.935f
    drawCircle(ic, 6 * u, Offset(wom, base))
    val dress = Path().apply {
        moveTo(wom, base + 8 * u); lineTo(wom - 9 * u, base + 32 * u); lineTo(wom + 9 * u, base + 32 * u); close()
    }
    drawPath(dress, ic)
    drawRoundRect(ic, Offset(wom - 3 * u, base + 30 * u), Size(3 * u, 11 * u), CornerRadius(1.5f * u, 1.5f * u))
    drawRoundRect(ic, Offset(wom + 1 * u, base + 30 * u), Size(3 * u, 11 * u), CornerRadius(1.5f * u, 1.5f * u))
}

@Composable
fun DropMark(dropSize: Dp) {
    Canvas(Modifier.size(dropSize)) {
        val c = Offset(size.width / 2f, size.height / 2f)
        drawCircle(Blue100.copy(alpha = 0.6f), size.width * 0.46f, c)
        val r = size.width * 0.20f
        val cy = c.y + r * 0.1f
        drawDrop(c.x, cy, r * 1.08f, Blue100)
        drawDrop(c.x, cy, r, White)
        val a = Offset(c.x - 0.38f * r, cy + 0.45f * r)
        val b = Offset(c.x - 0.08f * r, cy + 0.78f * r)
        val d = Offset(c.x + 0.45f * r, cy + 0.10f * r)
        drawLine(Blue700, a, b, r * 0.17f, StrokeCap.Round)
        drawLine(Blue700, b, d, r * 0.17f, StrokeCap.Round)
    }
}

@Composable
fun AuthField(
    value: String, onChange: (String) -> Unit, hint: String, icon: ImageVector,
    keyboard: KeyboardType = KeyboardType.Text,
    password: Boolean = false, show: Boolean = false, onToggle: (() -> Unit)? = null
) {
    val trailing: (@Composable () -> Unit)? = if (onToggle != null) ({
        Text(
            if (show) S.HIDE.tr() else S.SHOW.tr(), color = Blue700, fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.clickable(onClick = onToggle).padding(12.dp)
        )
    }) else null
    OutlinedTextField(
        value = value, onValueChange = onChange,
        placeholder = { Text(hint, color = Color(0xFF6B7F99)) },
        leadingIcon = { Icon(icon, null, tint = Blue700) },
        trailingIcon = trailing,
        visualTransformation = if (password && !show) PasswordVisualTransformation() else VisualTransformation.None,
        keyboardOptions = KeyboardOptions(keyboardType = keyboard),
        singleLine = true,
        shape = RoundedCornerShape(28.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = White, unfocusedContainerColor = White,
            focusedBorderColor = Blue700, unfocusedBorderColor = Color(0xFFC5D5EA)
        ),
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
fun AuthScreen(repo: Repo) {
    var create by remember { mutableStateOf(false) }
    var name by remember { mutableStateOf("") }
    var id by remember { mutableStateOf("") }
    var pass by remember { mutableStateOf("") }
    var pass2 by remember { mutableStateOf("") }
    var show by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<S?>(null) }
    var busy by remember { mutableStateOf(false) }
    var menu by remember { mutableStateOf(false) }
    // staff ID is only asked when creating an account or on a phone that has none saved
    val needId = create || repo.savedStaffId.isEmpty()

    fun validate(): S? = when {
        name.isBlank() -> S.ERR_FILL
        needId && id.length < 3 -> S.ERR_ID
        pass.length < 6 -> S.ERR_PASS
        create && pass != pass2 -> S.ERR_PASS_MATCH
        else -> null
    }

    Box(Modifier.fillMaxSize().background(Color(0xFFF5F9FF))) {
        Canvas(Modifier.fillMaxSize()) { drawAuthBackground() }

        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .statusBarsPadding()
                .imePadding()
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(Modifier.fillMaxWidth().padding(top = 8.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                LogoTile(40.dp)
                Box {
                    IconButton(onClick = { menu = true }) {
                        Icon(Icons.Default.Settings, "Language", tint = White, modifier = Modifier.size(28.dp))
                    }
                    DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                        Lang.values().forEach { l ->
                            DropdownMenuItem(
                                text = { Text(l.label) },
                                onClick = { repo.setLanguage(l); menu = false },
                                trailingIcon = { if (repo.lang == l) Icon(Icons.Default.Check, null, tint = Blue700) }
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(if (create) 16.dp else 36.dp))
            DropMark(if (create) 84.dp else 120.dp)
            Text(
                if (create) S.CREATE_ACCOUNT.tr() else "SaniTrack",
                color = Navy, fontSize = if (create) 26.sp else 38.sp, fontWeight = FontWeight.Bold
            )
            if (!create) {
                Spacer(Modifier.height(6.dp))
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(Modifier.weight(1f).height(1.5.dp).background(Blue700))
                    Text(S.TAGLINE.tr(), color = Blue700, fontSize = 13.sp, fontWeight = FontWeight.Medium, textAlign = TextAlign.Center)
                    Box(Modifier.weight(1f).height(1.5.dp).background(Blue700))
                }
            }
            Spacer(Modifier.height(22.dp))

            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                AuthField(name, { name = it }, S.NAME.tr(), Icons.Default.Person)
                if (needId) {
                    AuthField(
                        id, { v -> id = v.filter { it.isLetterOrDigit() }.take(12) },
                        S.STAFF_ID_HINT.tr(), Icons.Default.Check
                    )
                }
                AuthField(
                    pass, { pass = it }, S.PASSWORD.tr(), Icons.Default.Lock,
                    keyboard = KeyboardType.Password, password = true, show = show, onToggle = { show = !show }
                )
                if (create) {
                    AuthField(
                        pass2, { pass2 = it }, S.CONFIRM_PASSWORD.tr(), Icons.Default.Lock,
                        keyboard = KeyboardType.Password, password = true, show = show
                    )
                }
            }

            if (!create && repo.savedStaffId.isNotEmpty()) {
                Spacer(Modifier.height(10.dp))
                Text(
                    "📱 " + S.SAVED_ON_PHONE.tr().format(repo.savedStaffId),
                    color = Blue700, fontSize = 12.sp, textAlign = TextAlign.Center
                )
                TextButton(onClick = { repo.forgetSavedId() }) {
                    Text(S.DIFFERENT_ID.tr(), color = Blue700, fontSize = 12.sp)
                }
            }
            error?.let {
                Spacer(Modifier.height(8.dp))
                Text(it.tr(), color = Blue900, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center)
            }
            Spacer(Modifier.height(14.dp))

            Button(
                enabled = !busy,
                onClick = {
                    error = validate()
                    if (error == null) {
                        busy = true
                        val finish: (S?) -> Unit = { e -> busy = false; error = e }
                        val sid = if (needId) id else repo.savedStaffId
                        if (create) repo.signUp(name, sid, pass, finish) else repo.signIn(name, sid, pass, finish)
                    }
                },
                shape = RoundedCornerShape(28.dp),
                modifier = Modifier.fillMaxWidth().height(56.dp)
            ) {
                Box(Modifier.fillMaxWidth()) {
                    Text(
                        if (create) S.CREATE_ACCOUNT.tr() else S.LOGIN.tr(),
                        fontSize = 18.sp, fontWeight = FontWeight.Bold, modifier = Modifier.align(Alignment.Center)
                    )
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, null, modifier = Modifier.align(Alignment.CenterEnd))
                }
            }

            TextButton(onClick = { create = !create; error = null }) {
                Text(
                    if (create) S.HAVE_ACCOUNT.tr() else S.CREATE_ACCOUNT.tr(),
                    color = Blue700, fontSize = 15.sp, fontWeight = FontWeight.Medium,
                    textDecoration = TextDecoration.Underline
                )
            }
            Spacer(Modifier.height(60.dp))
        }
    }
}

// =====================================================================
//  8. HOME  (clean count + dirtiest washroom first)
// =====================================================================
@Composable
fun WashroomCard(repo: Repo, w: Washroom) {
    val lv = repo.level(w)
    val sc = repo.score(w)
    val col = when (lv) {
        Level.URGENT -> Blue900
        Level.SOON -> Blue500
        Level.CLEAN -> Blue300
    }
    val label = when (lv) {
        Level.URGENT -> S.URGENT
        Level.SOON -> S.NEED_CLEANING
        Level.CLEAN -> S.CLEAN
    }.tr()
    val pulse by rememberInfiniteTransition(label = "pulse").animateFloat(
        initialValue = 0.35f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(700), RepeatMode.Reverse), label = "alpha"
    )
    val borderColor = if (lv == Level.URGENT) col.copy(alpha = pulse) else col
    val reason = reasonText(repo, w)
    val doneSet = repo.doneSlots(w.id)
    val slotNames = SLOT_NAMES.map { it.tr() }
    val shape = RoundedCornerShape(24.dp)

    Column(
        Modifier.fillMaxWidth().clip(shape).background(White).border(2.dp, borderColor, shape).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Column(Modifier.weight(1f)) {
                val fullName = if (w.place.isNotBlank()) "${w.name} (${w.place})" else w.name
                Text(
                    text = fullName,
                    color = Navy,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    softWrap = true
                )
                Spacer(Modifier.height(2.dp))
                Text(reason, color = Blue700, fontSize = 12.sp)
            }
            Spacer(Modifier.width(8.dp))
            Text("$label $sc", color = col, fontSize = 14.sp, fontWeight = FontWeight.Bold)
        }

        if (lv == Level.CLEAN) {
            Text(S.CLEANED_RATIO.tr().format(repo.doneCount(w.id)), color = Blue700, fontSize = 12.sp)
        } else {
            val tiles = listOfNotNull(
                w.visitors?.let { "${S.VISITORS.tr()}: ${repo.effVisitors(w)}" },
                w.bin?.let { "${S.BIN_FILL.tr()}: $it%" },
                w.odor?.let { "${S.ODOR.tr()}: $it ppm" },
                w.water?.let { "${S.WATER.tr()}: $it%" },
                w.wet?.let { "${S.FLOOR.tr()}: ${if (it) S.WET.tr() else S.DRY.tr()}" }
            )
            if (tiles.isEmpty()) {
                Text(S.NO_SENSOR.tr(), color = Blue700, fontSize = 12.sp)
            } else {
                tiles.chunked(2).forEach { pair ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        pair.forEach { t ->
                            Box(Modifier.weight(1f).clip(RoundedCornerShape(12.dp)).background(Blue50).padding(10.dp)) {
                                Text(t, color = Navy, fontSize = 13.sp)
                            }
                        }
                        if (pair.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                (0..2).forEach { i ->
                    val d = i in doneSet
                    Box(
                        Modifier.clip(RoundedCornerShape(50))
                            .background(if (d) Blue700 else Blue50)
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Text((if (d) "✓ " else "○ ") + slotNames[i], color = if (d) White else Blue900, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
            Button(
                onClick = { repo.markCleaned(w, repo.nextSlot(w.id)) },
                colors = ButtonDefaults.buttonColors(containerColor = Blue900, contentColor = White),
                shape = RoundedCornerShape(50),
                modifier = Modifier.fillMaxWidth().height(50.dp)
            ) {
                Icon(Icons.Default.Check, null)
                Spacer(Modifier.width(8.dp))
                Text(S.CONFIRM_CLEANED.tr(), fontSize = 15.sp, fontWeight = FontWeight.Medium)
            }
        }
    }
}

@Composable
fun HomeScreen(repo: Repo, onAlert: () -> Unit, onSettings: () -> Unit) {
    val u = repo.user
    val sorted = repo.washrooms.sortedWith(compareByDescending<Washroom> { repo.score(it) }.thenBy { it.name })
    val total = sorted.size
    val clean = repo.cleanCount()
    val urgent = sorted.count { repo.level(it) == Level.URGENT }
    val need = sorted.count { repo.level(it) == Level.SOON }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        BlueHeader(
            title = S.WASHROOMS_TITLE.tr(),
            subtitle = "${S.HELLO.tr()}, ${u?.name ?: ""}",
            leading = { LogoTile(34.dp) },
            action = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    HeaderButton(S.ALERT_BTN.tr(), onAlert)
                    GearButton(onSettings)
                }
            }
        )
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            ReminderBanner(repo)

            val shape = RoundedCornerShape(24.dp)
            Row(
                Modifier.fillMaxWidth().clip(shape).background(Blue50).border(1.dp, Blue100, shape).padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Ring(if (total == 0) 0f else clean / total.toFloat(), "$clean/$total")
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(S.CLEAN_OF.tr().format(clean, total), color = Navy, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    Pill("${S.CLEAN.tr()} $clean")
                    Pill("${S.NEED_CLEANING.tr()} $need")
                    Pill("${S.URGENT.tr()} $urgent", strong = true)
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatCard(S.CLEANED_TODAY.tr(), "${repo.cleanedToday()}", Modifier.weight(1f))
                StatCard(S.ROUNDS_PENDING.tr(), "${repo.roundsPending()}", Modifier.weight(1f))
            }

            if (sorted.isEmpty()) {
                Text(S.EMPTY_WASHROOMS.tr(), color = Blue700, fontSize = 14.sp)
            } else {
                SectionTitle(S.DIRTIEST_FIRST.tr())
                sorted.forEach { WashroomCard(repo, it) }
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}

// =====================================================================
//  9. ALERTS  (live alerts + last 7 days)
// =====================================================================
@Composable
fun AlertRow(emoji: String, title: String, sub: String, tag: String? = null, strong: Boolean = false) {
    val shape = RoundedCornerShape(20.dp)
    Row(
        Modifier.fillMaxWidth().clip(shape).background(Blue50).border(1.dp, Blue100, shape).padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(Modifier.size(40.dp).clip(CircleShape).background(White), contentAlignment = Alignment.Center) {
            Text(emoji, fontSize = 18.sp)
        }
        Column(Modifier.weight(1f)) {
            Text(title, color = Navy, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            Text(sub, color = Blue700, fontSize = 11.sp)
        }
        if (tag != null) Pill(tag, strong)
    }
}

@Composable
fun AlertsScreen(repo: Repo, onSettings: () -> Unit) {
    val active = repo.washrooms
        .filter { repo.level(it) != Level.CLEAN }
        .sortedByDescending { repo.score(it) }
    val dayNames = listOf(S.D7, S.D1, S.D2, S.D3, S.D4, S.D5, S.D6)
    val days = (6 downTo 0).map { i ->
        val c = Calendar.getInstance()
        c.add(Calendar.DAY_OF_YEAR, -i)
        dayKey(c) to c.get(Calendar.DAY_OF_WEEK)
    }
    val counts = days.map { (k, _) -> repo.cleanings.count { it.day == k } }
    val target = repo.washrooms.size * 3
    val top = max(max(counts.maxOrNull() ?: 0, target), 1)

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        BlueHeader(title = S.ALERTS_TITLE.tr(), subtitle = dayKey(), action = { GearButton(onSettings) })
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            ReminderBanner(repo)
            SectionTitle(S.ACTIVE_ALERTS.tr())
            if (active.isEmpty()) {
                Text(S.NO_ALERTS.tr(), color = Blue700, fontSize = 14.sp)
            }
            active.forEach { w ->
                val urgent = repo.level(w) == Level.URGENT
                AlertRow(
                    if (urgent) "🔔" else "🕐", w.name,
                    if (w.place.isBlank()) reasonText(repo, w) else "${w.place} · ${reasonText(repo, w)}",
                    (if (urgent) S.URGENT else S.NEED_CLEANING).tr() + " " + repo.score(w), urgent
                )
            }

            SectionTitle(S.WEEK_CLEANINGS.tr())
            val shape = RoundedCornerShape(24.dp)
            Column(
                Modifier.fillMaxWidth().clip(shape).background(Blue50).border(1.dp, Blue100, shape).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(S.TARGET_PER_DAY.tr().format(target), color = Blue700, fontSize = 12.sp)
                Row(
                    Modifier.fillMaxWidth().height(170.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    days.forEachIndexed { i, (_, dow) ->
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("${counts[i]}", color = Navy, fontSize = 11.sp)
                            Spacer(Modifier.height(4.dp))
                            Box(
                                Modifier.width(28.dp)
                                    .height(max(3f, counts[i] * 110f / top).dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (i == 6) Blue700 else Blue300)
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(dayNames[dow - 1].tr(), color = Blue900, fontSize = 11.sp)
                        }
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}

// =====================================================================
//  10. STAFF  (3 cleanings a day, add washroom)
// =====================================================================
@Composable
fun RowScope.SlotButton(repo: Repo, w: Washroom, slot: Int) {
    val entry = repo.todayCleanings(w.id).firstOrNull { it.slot == slot }
    val missed = entry == null && slot in repo.overdueSlots(w)
    val shape = RoundedCornerShape(14.dp)
    val onlyOwn = S.ONLY_OWN.tr()
    val ctx = LocalContext.current
    val me = repo.user
    Column(
        Modifier
            .weight(1f)
            .clip(shape)
            .background(if (entry != null) Blue700 else White)
            .border(if (missed) 2.dp else 1.dp, if (entry != null) Blue700 else if (missed) Blue900 else Blue100, shape)
            .clickable {
                if (entry == null) repo.markCleaned(w, slot)
                else if (me != null && entry.staffId == me.staffId) repo.undoClean(entry)
                else Toast.makeText(ctx, onlyOwn, Toast.LENGTH_SHORT).show()
            }
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(SLOT_NAMES[slot].tr(), color = if (entry != null) White else Navy, fontSize = 13.sp, fontWeight = FontWeight.Bold)
        Text("%02d–%02d".format(SLOT_START[slot], SLOT_END[slot]), color = if (entry != null) Blue100 else Blue700, fontSize = 11.sp)
        Text(
            when {
                entry != null -> "✓ ${entry.staffName} ${timeText(entry.time)}"
                missed -> "! ${S.MISSED.tr()}"
                else -> S.PENDING.tr()
            },
            color = if (entry != null) White else if (missed) Blue900 else Blue300,
            fontSize = 11.sp, fontWeight = if (missed) FontWeight.Bold else FontWeight.Normal
        )
    }
}

@Composable
fun ScheduleCard(repo: Repo, w: Washroom) {
    var confirm by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(22.dp)
    val od = repo.overdueSlots(w).size
    Column(
        Modifier.fillMaxWidth().clip(shape).background(Blue50)
            .border(if (od > 0) 2.dp else 1.dp, if (od > 0) Blue900 else Blue100, shape).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(w.name, color = Navy, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                if (w.place.isNotBlank()) Text(w.place, color = Blue700, fontSize = 12.sp)
            }
            Text("${repo.doneCount(w.id)}/3 ${S.DONE.tr()}", color = Blue700, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SlotButton(repo, w, 0)
            SlotButton(repo, w, 1)
            SlotButton(repo, w, 2)
        }
        TextButton(onClick = { confirm = true }) { Text(S.DELETE.tr(), color = Blue700, fontSize = 13.sp) }
    }
    if (confirm) {
        AlertDialog(
            onDismissRequest = { confirm = false },
            title = { Text(S.DELETE_Q.tr()) },
            text = { Text(w.name) },
            confirmButton = { TextButton(onClick = { repo.deleteWashroom(w); confirm = false }) { Text(S.DELETE.tr()) } },
            dismissButton = { TextButton(onClick = { confirm = false }) { Text(S.CANCEL.tr()) } }
        )
    }
}

@Composable
fun StaffScreen(repo: Repo, onSettings: () -> Unit) {
    val u = repo.user
    val rooms = repo.washrooms.sortedByDescending { repo.score(it) }
    val mine = repo.cleanings.count { it.day == dayKey() && it.staffId == u?.staffId }
    var wName by remember { mutableStateOf("") }
    var wPlace by remember { mutableStateOf("") }
    var wError by remember { mutableStateOf<S?>(null) }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        BlueHeader(
            title = u?.name ?: "",
            subtitle = "${S.STAFF_ID_LABEL.tr()} ${u?.staffId ?: ""}",
            leading = { Avatar((u?.name ?: "?").take(1).uppercase()) },
            action = { GearButton(onSettings) }
        )
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            ReminderBanner(repo)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                SectionTitle(S.TODAY_ROUNDS.tr())
                Pill("${S.MY_CLEANINGS.tr()}: $mine")
            }
            Text(S.TAP_HINT.tr(), color = Blue700, fontSize = 12.sp)
            rooms.forEach { ScheduleCard(repo, it) }

            SectionTitle(S.ADD_WASHROOM.tr())
            OutlinedTextField(
                value = wName, onValueChange = { wName = it; wError = null },
                label = { Text(S.W_NAME.tr()) }, singleLine = true,
                shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = wPlace, onValueChange = { wPlace = it; wError = null },
                label = { Text(S.W_PLACE.tr()) }, singleLine = true,
                shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()
            )
            wError?.let { Text(it.tr(), color = Blue900, fontSize = 13.sp, fontWeight = FontWeight.SemiBold) }
            Button(
                onClick = {
                    repo.addWashroom(wName, wPlace) { e ->
                        wError = e
                        if (e == null) { wName = ""; wPlace = "" }
                    }
                },
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().height(50.dp)
            ) { Text(S.ADD_WASHROOM.tr(), fontWeight = FontWeight.Bold) }
            Spacer(Modifier.height(8.dp))
        }
    }
}

// =====================================================================
//  11. PROFILE  (4th tab: my details, my cleanings, log out)
// =====================================================================
@Composable
fun ProfileScreen(repo: Repo, onSettings: () -> Unit) {
    val u = repo.user
    val mine = repo.cleanings.filter { it.staffId == u?.staffId }.sortedByDescending { it.time }
    val today = dayKey()
    val slotNames = SLOT_NAMES.map { it.tr() }
    val todayWord = S.TODAY.tr()

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        BlueHeader(
            title = u?.name ?: "",
            subtitle = "${S.STAFF_ID_LABEL.tr()} ${u?.staffId ?: ""}",
            leading = { Avatar((u?.name ?: "?").take(1).uppercase(), 56.dp) },
            action = { GearButton(onSettings) }
        )
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatCard(S.MY_TODAY.tr(), "${mine.count { it.day == today }}", Modifier.weight(1f))
                StatCard(S.THIS_WEEK.tr(), "${mine.size}", Modifier.weight(1f))
            }

            val shape = RoundedCornerShape(20.dp)
            Row(
                Modifier.fillMaxWidth().clip(shape).background(Blue50).border(1.dp, Blue100, shape).padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(Modifier.weight(1f)) {
                    Text(S.SAVED_ID_TITLE.tr(), color = Navy, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                    Text(S.SAVED_ID_SUB.tr(), color = Blue700, fontSize = 12.sp)
                }
                Text("📱", fontSize = 22.sp)
            }

            SectionTitle(S.RECENT_MINE.tr())
            if (mine.isEmpty()) Text(S.NO_MINE.tr(), color = Blue700, fontSize = 14.sp)
            mine.take(5).forEach { c ->
                val wn = repo.washrooms.firstOrNull { it.id == c.washroomId }?.name ?: "—"
                val whenText = (if (c.day == today) todayWord else c.day) + " " + timeText(c.time)
                AlertRow("✓", "$wn · ${slotNames[c.slot]}", whenText)
            }

            Button(
                onClick = { repo.signOut() },
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().height(50.dp)
            ) { Text(S.LOGOUT.tr(), fontWeight = FontWeight.Bold) }
            Spacer(Modifier.height(8.dp))
        }
    }
}

// =====================================================================
//  12. SETTINGS  (opens from the gear in the top right corner)
// =====================================================================
@Composable
fun SettingsScreen(repo: Repo, onBack: () -> Unit) {
    Column(Modifier.fillMaxSize().background(White).verticalScroll(rememberScrollState())) {
        BlueHeader(
            title = S.SETTINGS.tr(), subtitle = S.COLLEGE.tr(),
            leading = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = White)
                    }
                    LogoTile(34.dp)
                }
            }
        )
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            SectionTitle(S.LANGUAGE.tr())
            Lang.values().forEach { l ->
                val sel = repo.lang == l
                val shape = RoundedCornerShape(16.dp)
                Row(
                    Modifier.fillMaxWidth().clip(shape)
                        .background(if (sel) Blue100 else Blue50)
                        .border(1.dp, if (sel) Blue700 else Blue100, shape)
                        .clickable { repo.setLanguage(l) }
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(selected = sel, onClick = null)
                    Spacer(Modifier.width(10.dp))
                    Text(l.label, color = Navy, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                }
            }

            val shape = RoundedCornerShape(16.dp)
            Row(
                Modifier.fillMaxWidth().clip(shape).background(Blue50).border(1.dp, Blue100, shape).padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(Modifier.weight(1f)) {
                    Text(S.REMINDERS.tr(), color = Navy, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                    Text(S.REMINDERS_SUB.tr(), color = Blue700, fontSize = 12.sp)
                }
                Switch(checked = repo.remindersOn, onCheckedChange = { repo.setReminders(it) })
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}

// =====================================================================
//  13. MAIN ACTIVITY + NAVIGATION + POPUPS
// =====================================================================
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        FirebaseApp.initializeApp(this)
        enableEdgeToEdge(statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT))
        val prefs = getSharedPreferences("sanitrack", MODE_PRIVATE)
        setContent {
            SaniTrackTheme {
                val repo = remember { Repo(prefs) }
                CompositionLocalProvider(LocalLang provides repo.lang) {
                    Root(repo)
                }
            }
        }
    }
}

@Composable
fun Root(repo: Repo) {
    var splash by rememberSaveable { mutableStateOf(true) }

    // updates the time every 20 seconds so reminders and missed rounds stay correct
    LaunchedEffect(Unit) {
        while (true) {
            repo.clock = System.currentTimeMillis()
            delay(20000)
        }
    }

    Crossfade(targetState = splash, label = "root") { showSplash ->
        when {
            showSplash -> SplashScreen { splash = false }
            repo.user == null -> AuthScreen(repo)
            else -> MainScaffold(repo)
        }
    }
}

private data class NavTab(val label: S, val icon: ImageVector)

@Composable
fun MainScaffold(repo: Repo) {
    var tab by rememberSaveable { mutableStateOf(0) }
    var showSettings by rememberSaveable { mutableStateOf(false) }
    var showPicker by remember { mutableStateOf(false) }
    var urgentPopup by remember { mutableStateOf<String?>(null) }
    var seen by remember { mutableStateOf(setOf<String>()) }
    var remText by remember { mutableStateOf<String?>(null) }
    var remShown by remember { mutableStateOf("") }

    // pop-up when a washroom becomes urgent
    val urgentIds = repo.washrooms.filter { repo.level(it) == Level.URGENT }.map { it.id }
    LaunchedEffect(urgentIds) {
        val fresh = urgentIds.filter { it !in seen }
        if (fresh.isNotEmpty()) urgentPopup = repo.washrooms.firstOrNull { it.id == fresh.first() }?.name
        seen = urgentIds.toSet()
    }

    // pop-up when a cleaning round is due
    val dueNow = repo.reminders().filter { !it.overdue }
    val dueKey = dayKey() + "-" + dueNow.map { it.slot }.distinct().sorted().joinToString("")
    val slotNames = SLOT_NAMES.map { it.tr() }
    val remFmt = S.REM_POPUP_TEXT.tr()
    LaunchedEffect(dueKey) {
        if (repo.remindersOn && dueNow.isNotEmpty() && dueKey != remShown) {
            remShown = dueKey
            val slot = dueNow.first().slot
            val names = dueNow.filter { it.slot == slot }.map { it.w.name }.distinct().joinToString(", ")
            remText = remFmt.format(slotNames[slot], names)
        }
    }

    val tabs = listOf(
        NavTab(S.TAB_HOME, Icons.Default.Home),
        NavTab(S.TAB_ALERTS, Icons.Default.Notifications),
        NavTab(S.TAB_STAFF, PeopleIcon),
        NavTab(S.TAB_PROFILE, Icons.Default.Person)
    )

    if (showSettings) {
        BackHandler { showSettings = false }
        SettingsScreen(repo) { showSettings = false }
    } else {
        Scaffold(
            containerColor = White,
            bottomBar = {
                NavigationBar(containerColor = White) {
                    tabs.forEachIndexed { i, t ->
                        NavigationBarItem(
                            selected = tab == i,
                            onClick = { tab = i },
                            icon = { Icon(t.icon, contentDescription = null) },
                            label = { Text(t.label.tr(), fontSize = 11.sp, maxLines = 1) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = White, selectedTextColor = Blue700,
                                indicatorColor = Blue700,
                                unselectedIconColor = Blue300, unselectedTextColor = Blue300
                            )
                        )
                    }
                }
            }
        ) { pad ->
            Box(Modifier.padding(pad)) {
                when (tab) {
                    0 -> HomeScreen(repo, { showPicker = true }, { showSettings = true })
                    1 -> AlertsScreen(repo) { showSettings = true }
                    2 -> StaffScreen(repo) { showSettings = true }
                    else -> ProfileScreen(repo) { showSettings = true }
                }
            }
        }
    }

    if (showPicker) {
        AlertDialog(
            onDismissRequest = { showPicker = false },
            title = { Text(S.PICK_WASHROOM.tr()) },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    repo.washrooms.forEach { w ->
                        TextButton(onClick = { repo.raiseAlert(w); showPicker = false }) { Text(w.name) }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showPicker = false }) { Text(S.CANCEL.tr()) } }
        )
    }
    urgentPopup?.let { name ->
        AlertDialog(
            onDismissRequest = { urgentPopup = null },
            title = { Text("⚠ " + S.POPUP_URGENT.tr()) },
            text = { Text(name, fontSize = 18.sp, fontWeight = FontWeight.SemiBold) },
            confirmButton = { TextButton(onClick = { urgentPopup = null; tab = 0 }) { Text(S.OK.tr()) } }
        )
    }
    remText?.let { text ->
        AlertDialog(
            onDismissRequest = { remText = null },
            title = { Text("⏰ " + S.REMINDER_TITLE.tr()) },
            text = { Text(text, fontSize = 16.sp) },
            confirmButton = { TextButton(onClick = { remText = null; tab = 2 }) { Text(S.OK.tr()) } }
        )
    }
}