package com.example.sovenok.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.yandex.mobile.ads.banner.BannerAdEventListener
import com.yandex.mobile.ads.banner.BannerAdSize
import com.yandex.mobile.ads.banner.BannerAdView
import com.yandex.mobile.ads.common.AdRequest
import com.yandex.mobile.ads.common.AdRequestError
import com.yandex.mobile.ads.common.ImpressionData
import kotlin.math.roundToInt

@Composable
fun YandexBannerAd(
    adUnitId: String,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val density = context.resources.displayMetrics.density
    val adWidth = (context.resources.displayMetrics.widthPixels / density).roundToInt()
    val maxAdHeight = 100 // dp — даст компактный формат (320x50 / 320x100)

    AndroidView(
        modifier = modifier.fillMaxWidth().heightIn(min = 50.dp),
        factory = { ctx ->
            BannerAdView(ctx).apply {
                setAdSize(BannerAdSize.inline(ctx, adWidth, maxAdHeight))
                setBannerAdEventListener(object : BannerAdEventListener {
                    override fun onAdLoaded() {}
                    override fun onAdFailedToLoad(error: AdRequestError) {}
                    override fun onAdClicked() {}
                    override fun onImpression(data: ImpressionData?) {}
                })
                loadAd(AdRequest.Builder(adUnitId).build())
            }
        },
        onRelease = { view -> view.destroy() }
    )
}
