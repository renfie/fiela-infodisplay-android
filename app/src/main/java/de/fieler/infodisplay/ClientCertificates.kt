package de.fieler.infodisplay

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.security.KeyChain
import java.security.PrivateKey
import java.security.cert.X509Certificate

internal data class ClientCredential(val key: PrivateKey, val chain: Array<X509Certificate>)

internal object ClientCertificates {
    fun load(context: Context, alias: String, result: (ClientCredential?) -> Unit) {
        val app = context.applicationContext
        Thread {
            val credential = try {
                val key = KeyChain.getPrivateKey(app, alias)
                val chain = KeyChain.getCertificateChain(app, alias)
                if (key == null || chain.isNullOrEmpty()) null else {
                    chain[0].checkValidity()
                    ClientCredential(key,chain)
                }
            } catch (_: Exception) { null }
            Handler(Looper.getMainLooper()).post { result(credential) }
        }.start()
    }
}
