package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject
import java.security.SecureRandom
import java.util.UUID

private val Context.roseAccountsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "roseverse_accounts"
)

data class LocalAccount(
    val userId: String,
    val email: String,
    val displayName: String,
    val role: String, // "student" or "teacher"
    val dob: String = "",
    val passwordHash: String = "",
    val passwordSalt: String = "",
    val isAdmin: Boolean = false,
    val createdAtMs: Long = System.currentTimeMillis()
)

/**
 * Fully local, persistent, zero-network Account DataStore using Jetpack DataStore Preferences.
 * Passwords and Secret Teacher Codes are stored strictly as salted/hashed SHA-256 digests —
 * never as plaintext.
 */
class LocalAccountStore private constructor(private val context: Context) {

    companion object {
        @Volatile private var instance: LocalAccountStore? = null

        fun getInstance(context: Context): LocalAccountStore =
            instance ?: synchronized(this) {
                instance ?: LocalAccountStore(context.applicationContext).also { instance = it }
            }

        private val KEY_ACCOUNTS_JSON = stringPreferencesKey("accounts_json")
        private val KEY_CURRENT_UID = stringPreferencesKey("current_session_uid")
        private val KEY_TEACHER_CODES_JSON = stringPreferencesKey("teacher_codes_json")
    }

    val currentSessionUidFlow: Flow<String?> = context.roseAccountsDataStore.data.map { p ->
        p[KEY_CURRENT_UID]?.takeIf { it.isNotBlank() }
    }

    val accountsFlow: Flow<List<LocalAccount>> = context.roseAccountsDataStore.data.map { p ->
        parseAccounts(p[KEY_ACCOUNTS_JSON])
    }

    val hasAnyTeacherFlow: Flow<Boolean> = accountsFlow.map { list ->
        list.any { it.role == "teacher" }
    }

    val teacherCodesFlow: Flow<List<TeacherCodeDoc>> = context.roseAccountsDataStore.data.map { p ->
        parseTeacherCodes(p[KEY_TEACHER_CODES_JSON])
    }

    private fun generateSaltHex(): String {
        val bytes = ByteArray(16)
        SecureRandom().nextBytes(bytes)
        return bytes.joinToString("") { "%02x".format(it) }
    }

    private fun hashPassword(password: String, saltHex: String): String {
        return HashUtils.sha256("$saltHex:$password")
    }

    suspend fun getAccountById(uid: String): LocalAccount? {
        return accountsFlow.first().firstOrNull { it.userId == uid }
    }

    suspend fun getCurrentAccount(): LocalAccount? {
        val uid = currentSessionUidFlow.first() ?: return null
        return getAccountById(uid)
    }

    suspend fun hasAnyTeacher(): Boolean = hasAnyTeacherFlow.first()

    suspend fun signUp(
        fullName: String,
        email: String,
        password: String,
        role: String,
        dob: String,
        secretCode: String,
        consentAccepted: Boolean
    ): Result<LocalAccount> = runCatching {
        val cleanName = fullName.trim()
        val cleanEmail = email.trim().lowercase()
        val cleanRole = if (role == "teacher") "teacher" else "student"

        require(cleanName.length >= 2) { "Please enter your name (at least 2 letters)." }
        require(cleanEmail.contains("@") && cleanEmail.contains(".")) {
            "Please enter a valid email address."
        }
        require(password.length >= 6) { "Password must be at least 6 characters long." }
        if (cleanRole == "student") {
            require(consentAccepted) { "Please accept the kindness pledge to join Class 7 – Rose." }
        }

        val prefs = context.roseAccountsDataStore.data.first()
        val accounts = parseAccounts(prefs[KEY_ACCOUNTS_JSON]).toMutableList()
        val codes = parseTeacherCodes(prefs[KEY_TEACHER_CODES_JSON]).toMutableList()

        require(accounts.none { it.email.equals(cleanEmail, ignoreCase = true) }) {
            "An account with this email already exists. Please log in instead."
        }

        var isAdminAccount = false
        if (cleanRole == "teacher") {
            val cleanCode = secretCode.trim()
            val hasTeachers = accounts.any { it.role == "teacher" }
            val activeCodes = codes.filter { it.active }
            if (!hasTeachers && activeCodes.isEmpty()) {
                // First teacher on this device initializes the first Secret Teacher Code!
                require(cleanCode.length >= 4) {
                    "Create a Secret Teacher Code (at least 4 characters) to protect faculty signup."
                }
                val codeHash = HashUtils.sha256(cleanCode)
                codes.add(
                    TeacherCodeDoc(
                        id = codeHash,
                        label = "Primary Teacher Code",
                        active = true,
                        createdBy = cleanName
                    )
                )
                isAdminAccount = true
            } else {
                require(cleanCode.length >= 4) { "Please enter your Secret Teacher Code." }
                val codeHash = HashUtils.sha256(cleanCode)
                require(activeCodes.any { it.id == codeHash }) {
                    "Invalid or inactive Secret Teacher Code. Please check with your class admin."
                }
            }
        }

        val salt = generateSaltHex()
        val newAccount = LocalAccount(
            userId = UUID.randomUUID().toString().replace("-", "").take(20),
            email = cleanEmail,
            displayName = cleanName,
            role = cleanRole,
            dob = dob.trim(),
            passwordHash = hashPassword(password, salt),
            passwordSalt = salt,
            isAdmin = isAdminAccount || cleanEmail.equals(OWNER_ADMIN_EMAIL, ignoreCase = true),
            createdAtMs = System.currentTimeMillis()
        )
        accounts.add(newAccount)

        context.roseAccountsDataStore.edit { editPrefs ->
            editPrefs[KEY_ACCOUNTS_JSON] = serializeAccounts(accounts)
            editPrefs[KEY_TEACHER_CODES_JSON] = serializeTeacherCodes(codes)
            editPrefs[KEY_CURRENT_UID] = newAccount.userId
        }
        newAccount
    }

    suspend fun signIn(
        email: String,
        password: String,
        expectedRole: String? = null,
        teacherCode: String = ""
    ): Result<LocalAccount> = runCatching {
        val cleanEmail = email.trim().lowercase()
        require(cleanEmail.contains("@") && cleanEmail.contains(".")) {
            "Please enter a valid email address."
        }
        require(password.isNotEmpty()) { "Please enter your password." }

        val prefs = context.roseAccountsDataStore.data.first()
        val accounts = parseAccounts(prefs[KEY_ACCOUNTS_JSON])
        val codes = parseTeacherCodes(prefs[KEY_TEACHER_CODES_JSON])

        val account = accounts.firstOrNull { it.email.equals(cleanEmail, ignoreCase = true) }
            ?: error("No account found for this email on this device. Please Sign Up first!")

        val candidateHash = hashPassword(password, account.passwordSalt)
        require(candidateHash == account.passwordHash) {
            "Incorrect password. Please try again."
        }

        if (expectedRole == "teacher" && account.role != "teacher") {
            error("This account is registered as a Student. Please use Student Login.")
        }
        if (account.role == "teacher" && expectedRole == "teacher" && teacherCode.isNotBlank()) {
            val codeHash = HashUtils.sha256(teacherCode.trim())
            val activeCodes = codes.filter { it.active }
            if (activeCodes.isNotEmpty() && activeCodes.none { it.id == codeHash }) {
                error("Incorrect Secret Teacher Code.")
            }
        }

        context.roseAccountsDataStore.edit { it[KEY_CURRENT_UID] = account.userId }
        account
    }

    suspend fun resetPassword(
        email: String,
        verificationValue: String,
        newPassword: String
    ): Result<Unit> = runCatching {
        val cleanEmail = email.trim().lowercase()
        val check = verificationValue.trim()
        require(newPassword.length >= 6) { "New password must be at least 6 characters." }

        val prefs = context.roseAccountsDataStore.data.first()
        val accounts = parseAccounts(prefs[KEY_ACCOUNTS_JSON]).toMutableList()
        val codes = parseTeacherCodes(prefs[KEY_TEACHER_CODES_JSON])
        val idx = accounts.indexOfFirst { it.email.equals(cleanEmail, ignoreCase = true) }
        require(idx >= 0) { "No account found for $cleanEmail on this device." }

        val target = accounts[idx]
        val verified = if (target.role == "teacher") {
            val hash = HashUtils.sha256(check)
            codes.any { it.active && it.id == hash } ||
                (target.dob.isNotBlank() && target.dob.equals(check, ignoreCase = true))
        } else {
            target.dob.isBlank() || target.dob.equals(check, ignoreCase = true)
        }
        require(verified) {
            if (target.role == "teacher") "Secret Teacher Code or DOB does not match."
            else "Date of Birth does not match this account."
        }

        val newSalt = generateSaltHex()
        accounts[idx] = target.copy(
            passwordSalt = newSalt,
            passwordHash = hashPassword(newPassword, newSalt)
        )
        context.roseAccountsDataStore.edit { it[KEY_ACCOUNTS_JSON] = serializeAccounts(accounts) }
    }

    suspend fun updateAccountName(uid: String, newName: String) {
        val prefs = context.roseAccountsDataStore.data.first()
        val accounts = parseAccounts(prefs[KEY_ACCOUNTS_JSON]).toMutableList()
        val idx = accounts.indexOfFirst { it.userId == uid }
        if (idx >= 0) {
            accounts[idx] = accounts[idx].copy(displayName = newName.trim())
            context.roseAccountsDataStore.edit { it[KEY_ACCOUNTS_JSON] = serializeAccounts(accounts) }
        }
    }

    suspend fun updateAccountDob(uid: String, newDob: String) {
        val prefs = context.roseAccountsDataStore.data.first()
        val accounts = parseAccounts(prefs[KEY_ACCOUNTS_JSON]).toMutableList()
        val idx = accounts.indexOfFirst { it.userId == uid }
        if (idx >= 0) {
            accounts[idx] = accounts[idx].copy(dob = newDob.trim())
            context.roseAccountsDataStore.edit { it[KEY_ACCOUNTS_JSON] = serializeAccounts(accounts) }
        }
    }

    suspend fun signOut() {
        context.roseAccountsDataStore.edit { it.remove(KEY_CURRENT_UID) }
    }

    suspend fun deleteAccount(uid: String) {
        val prefs = context.roseAccountsDataStore.data.first()
        val accounts = parseAccounts(prefs[KEY_ACCOUNTS_JSON]).filterNot { it.userId == uid }
        context.roseAccountsDataStore.edit { edit ->
            edit[KEY_ACCOUNTS_JSON] = serializeAccounts(accounts)
            if (edit[KEY_CURRENT_UID] == uid) edit.remove(KEY_CURRENT_UID)
        }
    }

    suspend fun createTeacherCode(label: String, rawCode: String, createdBy: String): Result<Unit> = runCatching {
        val cleanLabel = label.trim()
        val cleanCode = rawCode.trim()
        require(cleanLabel.length >= 2) { "Please enter a label for this code." }
        require(cleanCode.length >= 4) { "Secret code must be at least 4 characters." }
        val hash = HashUtils.sha256(cleanCode)
        val prefs = context.roseAccountsDataStore.data.first()
        val list = parseTeacherCodes(prefs[KEY_TEACHER_CODES_JSON]).toMutableList()
        list.removeAll { it.id == hash }
        list.add(TeacherCodeDoc(id = hash, label = cleanLabel, active = true, createdBy = createdBy))
        context.roseAccountsDataStore.edit { it[KEY_TEACHER_CODES_JSON] = serializeTeacherCodes(list) }
    }

    suspend fun toggleTeacherCode(codeHash: String, label: String, active: Boolean): Result<Unit> = runCatching {
        val prefs = context.roseAccountsDataStore.data.first()
        val list = parseTeacherCodes(prefs[KEY_TEACHER_CODES_JSON]).map {
            if (it.id == codeHash) it.copy(label = label, active = active) else it
        }
        context.roseAccountsDataStore.edit { it[KEY_TEACHER_CODES_JSON] = serializeTeacherCodes(list) }
    }

    suspend fun deleteTeacherCode(codeHash: String): Result<Unit> = runCatching {
        val prefs = context.roseAccountsDataStore.data.first()
        val list = parseTeacherCodes(prefs[KEY_TEACHER_CODES_JSON]).filterNot { it.id == codeHash }
        context.roseAccountsDataStore.edit { it[KEY_TEACHER_CODES_JSON] = serializeTeacherCodes(list) }
    }

    private fun parseAccounts(raw: String?): List<LocalAccount> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            List(arr.length()) { i ->
                val o = arr.getJSONObject(i)
                LocalAccount(
                    userId = o.getString("userId"),
                    email = o.getString("email"),
                    displayName = o.getString("displayName"),
                    role = o.optString("role", "student"),
                    dob = o.optString("dob", ""),
                    passwordHash = o.getString("passwordHash"),
                    passwordSalt = o.getString("passwordSalt"),
                    isAdmin = o.optBoolean("isAdmin", false),
                    createdAtMs = o.optLong("createdAtMs", 0L)
                )
            }
        }.getOrDefault(emptyList())
    }

    private fun serializeAccounts(list: List<LocalAccount>): String {
        val arr = JSONArray()
        list.forEach { a ->
            arr.put(
                JSONObject().apply {
                    put("userId", a.userId)
                    put("email", a.email)
                    put("displayName", a.displayName)
                    put("role", a.role)
                    put("dob", a.dob)
                    put("passwordHash", a.passwordHash)
                    put("passwordSalt", a.passwordSalt)
                    put("isAdmin", a.isAdmin)
                    put("createdAtMs", a.createdAtMs)
                }
            )
        }
        return arr.toString()
    }

    private fun parseTeacherCodes(raw: String?): List<TeacherCodeDoc> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            List(arr.length()) { i ->
                val o = arr.getJSONObject(i)
                TeacherCodeDoc(
                    id = o.getString("id"),
                    label = o.optString("label", "Teacher Code"),
                    active = o.optBoolean("active", true),
                    createdBy = o.optString("createdBy", "")
                )
            }
        }.getOrDefault(emptyList())
    }

    private fun serializeTeacherCodes(list: List<TeacherCodeDoc>): String {
        val arr = JSONArray()
        list.forEach { c ->
            arr.put(
                JSONObject().apply {
                    put("id", c.id)
                    put("label", c.label)
                    put("active", c.active)
                    put("createdBy", c.createdBy)
                }
            )
        }
        return arr.toString()
    }
}
