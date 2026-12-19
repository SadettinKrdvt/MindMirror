package tr.mindmirror

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import org.json.JSONArray

object Codec {
    fun encode(j:Journal):String {
        val p=j.profile
        val days=JSONArray()
        j.days.forEach { d -> days.put(JSONArray(listOf(d.date,d.mood,d.energy,d.focus,d.sleep,d.activity,d.note,d.habit))) }
        val letters=JSONArray()
        j.letters.forEach { letters.put(JSONArray(listOf(it.opens,it.body))) }
        return JSONArray().put(JSONArray(listOf(p.name,p.goal,p.social,p.order,p.explore))).put(days).put(letters).toString()
    }
    fun decode(s:String):Journal {
        val root=JSONArray(s)
        val p=root.getJSONArray(0)
        val days=root.getJSONArray(1)
        val letters=root.getJSONArray(2)
        return Journal(Profile(p.getString(0),p.getString(1),p.getInt(2),p.getInt(3),p.getInt(4)),
            List(days.length()) { i -> days.getJSONArray(i).run {
                Day(getLong(0),getInt(1),getInt(2),getInt(3),getInt(4),getString(5),getString(6),getBoolean(7))
            } },List(letters.length()) { i -> letters.getJSONArray(i).run { Letter(getLong(0),getString(1)) } })
    }
}

class Vault(context:Context) {
    private val prefs=context.getSharedPreferences("mirror",Context.MODE_PRIVATE)
    private fun key():SecretKey {
        val name="MindMirror.v1"
        val store=KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        return store.getKey(name,null) as? SecretKey ?: KeyGenerator.getInstance("AES","AndroidKeyStore").run {
            init(KeyGenParameterSpec.Builder(name,KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE).build())
            generateKey()
        }
    }
    fun save(j:Journal) {
        val cipher=Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE,key())
        val data=cipher.iv+cipher.doFinal(Codec.encode(j).toByteArray())
        check(prefs.edit().putString("data",Base64.encodeToString(data,Base64.NO_WRAP)).commit())
    }
    fun read():Journal {
        val stored=prefs.getString("data",null) ?: return Journal()
        val data=Base64.decode(stored,Base64.NO_WRAP)
        val cipher=Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.DECRYPT_MODE,key(),GCMParameterSpec(128,data,0,12))
        return Codec.decode(String(cipher.doFinal(data,12,data.size-12),Charsets.UTF_8))
    }
    fun clear() { check(prefs.edit().clear().commit()) }
}
