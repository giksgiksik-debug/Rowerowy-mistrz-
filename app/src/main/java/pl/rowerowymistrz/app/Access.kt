package pl.rowerowymistrz.app

import androidx.compose.runtime.staticCompositionLocalOf
import kotlinx.coroutines.flow.StateFlow
import pl.rowerowymistrz.app.domain.education.*

internal data class Access(val premium: Boolean = false, val message: String = "Produkt niedostępny.", val price: String? = null) {
    fun chapter(n: Int) = premium || n == 1
    fun stage(id: String) = premium || id in first
    fun sign(code: String) = premium || code in freeSigns
    val poses get() = if (premium) gestures else gestures.take(3)

    companion object {
        const val PRODUCT = "rowerowy_mistrz_premium"
        private val first by lazy { GameCourseCatalog.chapters.first().stages.map { it.id }.toSet() }
        val freeSigns = setOf("A-5","A-7","A-16","A-17","A-24","B-20","D-1","D-2","D-6","D-6a","D-6b","C-13")
        val total get() = RoadSignLearningCatalog.signs.size + RoadSignLearningCatalog.auxiliaryElements.size +
            gestures.size + Route.hands.size
        val available get() = freeSigns.size + RoadSignLearningCatalog.auxiliaryElements.size + 3 + Route.hands.size
    }
}

internal interface Store {
    val state: StateFlow<Access>
    fun refresh()
    fun buy()
    fun close()
}

internal val LocalAccess = staticCompositionLocalOf { Access() }
internal val LocalParent = staticCompositionLocalOf<() -> Unit> { {} }

internal enum class Receipt { ABSENT, INVALID, PENDING, ACKNOWLEDGE, OWNED }

internal fun receipt(verified: Boolean, bought: Boolean, pending: Boolean, acknowledged: Boolean) = when {
    !verified -> Receipt.INVALID
    pending -> Receipt.PENDING
    !bought -> Receipt.INVALID
    !acknowledged -> Receipt.ACKNOWLEDGE
    else -> Receipt.OWNED
}

internal fun reconcile(previous: Boolean, result: Receipt?) = when(result) {
    null -> previous // A transport failure is not proof of revocation.
    Receipt.OWNED -> true
    else -> false
}
