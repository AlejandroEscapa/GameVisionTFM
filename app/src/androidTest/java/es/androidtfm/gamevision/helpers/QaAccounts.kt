package es.androidtfm.gamevision.helpers

import androidx.test.platform.app.InstrumentationRegistry
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertTrue

/*
 * Helpers compartidos de los instrumentados (bloque A del plan de
 * optimización del ciclo de verificación; D-OP3: viven en androidTest).
 *
 * Cuentas QA del entorno de pruebas (docs/metodologia/entorno-pruebas.md) y
 * utilidades comunes: login con timeout, saneado de bloqueos residuales.
 * Los datos de las cuentas no viven en el repo: llegan como argumentos del runner
 * (docs/metodologia/entorno-pruebas.md, «Tests instrumentados»).
 * El objetivo es que el próximo instrumentado cueste minutos, no redescubrir
 * el andamiaje.
 */

object QaAccounts {
    val QA1_EMAIL get() = arg("qa1Email")
    val QA1_PASS get() = arg("qa1Pass")
    val QA2_EMAIL get() = arg("qa2Email")
    val QA2_PASS get() = arg("qa2Pass")
    val QA1_UID get() = arg("qa1Uid")
    val QA2_UID get() = arg("qa2Uid")

    private fun arg(name: String): String =
        InstrumentationRegistry.getArguments().getString(name)
            ?: error("Falta el argumento del runner '$name' (docs/metodologia/entorno-pruebas.md)")

    /** Cierra sesión previa y autentica con la cuenta indicada (Firebase real). */
    fun loginAs(email: String, pass: String): FirebaseAuth {
        val auth = FirebaseAuth.getInstance()
        auth.signOut()
        val res = runBlocking {
            withTimeout(20_000) { auth.signInWithEmailAndPassword(email, pass).await() }
        }
        assertTrue("No se pudo autenticar $email", res.user != null)
        return auth
    }

    fun loginAsC1() = loginAs(QA1_EMAIL, QA1_PASS)
    fun loginAsC2() = loginAs(QA2_EMAIL, QA2_PASS)

    /** Borra bloqueos residuales de ejecuciones anteriores (runCatching: no tumbar). */
    fun cleanBlocks(db: com.google.firebase.firestore.FirebaseFirestore, me: String) {
        for (target in listOf(QA1_UID, QA2_UID)) {
            runCatching {
                runBlocking {
                    db.collection("blocks").document(me).collection("people").document(target)
                        .delete().await()
                }
            }
        }
    }
}
