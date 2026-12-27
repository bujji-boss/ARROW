package com.spacejump.app.publicaccount

import android.content.Context
import android.util.Base64
import com.spacejump.app.BuildConfig
import com.spacejump.app.data.Sealer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.net.URI
import java.util.concurrent.TimeUnit

/** Public beta credentials are user session tokens, not AI provider keys. Stored with Android Keystore. */
class PublicAccount(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences("arrow_public_session", Context.MODE_PRIVATE)
    private val sealer = Sealer("arrow_public_session_v1")
    private data class Session(val id: String, val refresh: String, val expiresAt: Long)
    private fun read(): Session? { return runCatching {
        val sealed = Base64.decode(prefs.getString("session", null) ?: return null, Base64.NO_WRAP)
        val p = JSONObject(sealer.open(sealed)?.toString(Charsets.UTF_8) ?: return null)
        Session(p.getString("id"),p.getString("refresh"),p.getLong("expiresAt")).takeIf { it.id.isNotBlank() && it.refresh.isNotBlank() }
    }.getOrNull() }
    fun signedIn(): Boolean = enabled && read() != null
    fun clear() { prefs.edit().remove("session").commit() }
    private fun save(reply: JSONObject) {
        val id = reply.getString("idToken"); val refresh = reply.getString("refreshToken")
        require(id.isNotBlank() && refresh.isNotBlank())
        val payload = JSONObject().put("id",id).put("refresh",refresh).put("expiresAt",System.currentTimeMillis()+reply.optLong("expiresIn",3600).coerceIn(60,3600)*1000)
        val stored = Base64.encodeToString(sealer.seal(payload.toString().toByteArray()),Base64.NO_WRAP)
        check(prefs.edit().putString("session",stored).commit())
    }
    private suspend fun request(path: String, body: JSONObject, token: String? = null): JSONObject = withContext(Dispatchers.IO) {
        val target = endpoint ?: throw IllegalStateException("ARROW Public server is not configured")
        val b = Request.Builder().url(target+path).post(body.toString().toRequestBody("application/json".toMediaType()))
        if(token!=null)b.header("Authorization","Bearer $token")
        http.newCall(b.build()).execute().use { response ->
            val j=runCatching { JSONObject(response.body?.string().orEmpty()) }.getOrElse{JSONObject()}
            if(!response.isSuccessful) throw IllegalStateException(j.optJSONObject("error")?.optString("message")?.take(160)?.takeIf{it.isNotBlank()}?:"ARROW account service unavailable")
            j
        }
    }
    private fun credentials(email:String,password:String,accepted:Boolean)=JSONObject().put("email",email.trim()).put("password",password).put("consent",if(accepted)1 else 0)
    suspend fun signUp(email:String,password:String,accepted:Boolean) { request("/v1/auth/signup",credentials(email,password,accepted)) }
    suspend fun resend(email:String,password:String) { request("/v1/auth/resend",credentials(email,password,true)) }
    suspend fun reset(email:String) { request("/v1/auth/reset",JSONObject().put("email",email.trim())) }
    suspend fun signIn(email:String,password:String,accepted:Boolean) { lock.withLock{save(request("/v1/auth/login",credentials(email,password,accepted)))} }
    suspend fun token():String?=lock.withLock {
        val s=read()?:return@withLock null
        if(s.expiresAt-System.currentTimeMillis()>60_000)return@withLock s.id
        try{save(request("/v1/auth/refresh",JSONObject().put("refreshToken",s.refresh)));read()?.id}catch(e:Exception){ if(e is kotlinx.coroutines.CancellationException)throw e;null }
    }
    suspend fun deleteAccount() { val t=token()?:throw IllegalStateException("Sign in again");request("/v1/account/delete",JSONObject(),t);clear() }
    companion object {
        val enabled=BuildConfig.PUBLIC_EDITION
        val endpoint:String? = BuildConfig.ARROW_PUBLIC_URL.trimEnd('/').let { v -> runCatching { URI(v) }.getOrNull()?.let { u -> v.takeIf { u.scheme=="https"&&u.host!=null&&u.userInfo==null&&u.query==null&&u.fragment==null&&(u.path==""||u.path=="/") } } }
        private val lock=Mutex()
        private val http=OkHttpClient.Builder().connectTimeout(10,TimeUnit.SECONDS).readTimeout(20,TimeUnit.SECONDS).followRedirects(false).followSslRedirects(false).build()
    }
}
