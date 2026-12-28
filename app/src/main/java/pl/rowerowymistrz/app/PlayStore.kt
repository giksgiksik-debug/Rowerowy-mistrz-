package pl.rowerowymistrz.app

import android.app.Activity
import android.util.AtomicFile
import android.util.Base64
import com.android.billingclient.api.*
import kotlinx.coroutines.flow.MutableStateFlow
import java.io.File
import java.security.KeyFactory
import java.security.Signature
import java.security.spec.X509EncodedKeySpec

internal class PlayStore(private val activity: Activity) : Store {
    private val cache = AtomicFile(File(activity.noBackupFilesDir,"play-receipt"))
    private val key = runCatching {
        KeyFactory.getInstance("RSA").generatePublic(X509EncodedKeySpec(
            Base64.decode(BuildConfig.PLAY_PUBLIC_KEY,Base64.DEFAULT)))
    }.getOrNull()
    private val cached = runCatching {
        val raw = cache.readFully().decodeToString()
        inspect(Purchase(raw.substringAfter('\n'),raw.substringBefore('\n'))) == Receipt.OWNED
    }.getOrDefault(false)
    override val state = MutableStateFlow(Access(cached,if (cached) "Premium aktywne offline." else "Sklep niedostępny."))
    private var client: BillingClient? = null
    private var loading = false
    private var closed = false
    private var revision = 0
    private var details: ProductDetails? = null
    private val ok = BillingClient.BillingResponseCode.OK

    private fun inspect(p: Purchase): Receipt {
        val verified = runCatching {
            p.packageName == activity.packageName && p.products == listOf(Access.PRODUCT) &&
                p.purchaseToken.isNotBlank() && Signature.getInstance("SHA1withRSA").run {
                    initVerify(checkNotNull(key))
                    update(p.originalJson.encodeToByteArray())
                    verify(Base64.decode(p.signature,Base64.DEFAULT))
                }
        }.getOrDefault(false)
        return receipt(verified, p.purchaseState == Purchase.PurchaseState.PURCHASED,
            p.purchaseState == Purchase.PurchaseState.PENDING, p.isAcknowledged)
    }

    private fun ui(action: () -> Unit) = activity.runOnUiThread { if (!closed) action() }

    private fun unavailable(message: String = "Brak połączenia z Google Play. Spróbuj później.") {
        loading = false
        details = null
        state.value = Access(reconcile(state.value.premium,null),message)
    }

    override fun refresh() {
        if (closed || loading) return
        if (key == null) return unavailable("Zakupy i przywracanie są niedostępne w tej wersji.")
        loading = true
        state.value = state.value.copy(message = "Sprawdzanie w Google Play…",price = null)
        val play = client ?: BillingClient.newBuilder(activity)
            .enablePendingPurchases(PendingPurchasesParams.newBuilder().enableOneTimeProducts().build())
            .setListener { result, _ -> ui {
                when (result.responseCode) {
                    ok, BillingClient.BillingResponseCode.ITEM_ALREADY_OWNED -> {
                        loading = false
                        refresh()
                    }
                    BillingClient.BillingResponseCode.USER_CANCELED -> unavailable("Anulowano zakup.")
                    else -> unavailable()
                }
            } }.build().also { client = it }
        if (play.isReady) query(play) else play.startConnection(object : BillingClientStateListener {
            override fun onBillingServiceDisconnected() = ui { revision++; unavailable() }
            override fun onBillingSetupFinished(result: BillingResult) = ui {
                if (result.responseCode == ok) query(play) else unavailable()
            }
        })
    }

    private fun query(play: BillingClient, retry: Boolean = true) {
        val id = ++revision
        val params = QueryPurchasesParams.newBuilder().setProductType(BillingClient.ProductType.INAPP).build()
        play.queryPurchasesAsync(params) { result, purchases -> ui {
            if (id != revision) return@ui
            if (result.responseCode != ok) return@ui unavailable()
            val p = purchases.firstOrNull { Access.PRODUCT in it.products }
            val status = p?.let(::inspect) ?: Receipt.ABSENT
            val owned = reconcile(state.value.premium,status)
            if (!owned) cache.delete()
            loading = false
            state.value = Access(owned)
            when(status) {
                Receipt.OWNED -> {
                    val saved = runCatching {
                        val out = cache.startWrite()
                        try {
                            out.write((p!!.signature + "\n" + p.originalJson).encodeToByteArray())
                            cache.finishWrite(out)
                        } catch (e: Exception) { cache.failWrite(out); throw e }
                    }.isSuccess
                    state.value = Access(true,if (saved) "Premium aktywne." else "Premium aktywne tylko w tej sesji.")
                }
                Receipt.PENDING -> unavailable("Płatność oczekuje na potwierdzenie. Nie kupuj ponownie.")
                Receipt.INVALID -> unavailable("Nie można zweryfikować zakupu. Sprawdź konto Google Play.")
                Receipt.ACKNOWLEDGE -> acknowledge(play,p!!,id,retry)
                Receipt.ABSENT -> offer(play,id)
            }
        } }
    }

    private fun acknowledge(play: BillingClient,p: Purchase,id: Int,retry: Boolean) {
        if (!retry) return unavailable("Trwa potwierdzanie. Wybierz przywracanie za chwilę.")
        loading = true
        val params = AcknowledgePurchaseParams.newBuilder().setPurchaseToken(p.purchaseToken).build()
        play.acknowledgePurchase(params) { result -> ui {
            if (revision == id) {
                if (result.responseCode == ok) query(play,false)
                else unavailable("Nie udało się potwierdzić. Spróbuj przywrócić zakup.")
            }
        } }
    }

    private fun offer(play: BillingClient,id: Int) {
        val product = QueryProductDetailsParams.Product.newBuilder().setProductId(Access.PRODUCT)
            .setProductType(BillingClient.ProductType.INAPP).build()
        val params = QueryProductDetailsParams.newBuilder().setProductList(listOf(product)).build()
        play.queryProductDetailsAsync(params) { result, response -> ui {
            if (id != revision) return@ui
            val item = response.productDetailsList.singleOrNull { it.productId == Access.PRODUCT }
            // Only the single backward-compatible buy option, no rentals or subscriptions.
            val price = item?.oneTimePurchaseOfferDetails?.formattedPrice
            if (result.responseCode != ok || price.isNullOrBlank()) unavailable("Produkt niedostępny w Google Play.")
            else {
                details = item
                state.value = Access(false,"Płatność jednorazowa przez Google Play.",price)
            }
        } }
    }

    override fun buy() {
        val play = client ?: return
        val item = details ?: return
        if (loading || closed || state.value.price == null || state.value.premium) return
        if (!play.isReady) return unavailable()
        val line = BillingFlowParams.ProductDetailsParams.newBuilder().setProductDetails(item)
        item.oneTimePurchaseOfferDetails?.offerToken?.takeIf { it.isNotBlank() }?.let { line.setOfferToken(it) }
        val params = BillingFlowParams.newBuilder().setProductDetailsParamsList(listOf(line.build())).build()
        state.value = Access(false,"Oczekiwanie na Google Play…")
        when (play.launchBillingFlow(activity,params).responseCode) {
            ok -> Unit
            BillingClient.BillingResponseCode.ITEM_ALREADY_OWNED -> refresh()
            else -> unavailable()
        }
    }

    override fun close() {
        closed = true
        client?.endConnection()
    }
}
