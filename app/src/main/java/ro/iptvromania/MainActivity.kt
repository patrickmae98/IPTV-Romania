package ro.iptvromania

import android.app.Activity
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.*
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView

data class TvChannel(val name: String, val url: String)

class MainActivity : Activity() {
    private val channels = listOf(
        TvChannel("TVR 1", "https://cool-tv.net/ch/tvr1.htm"),
        TvChannel("TVR 2", "https://cool-tv.net/ch/tvr2.htm"),
        TvChannel("PRO TV", "https://cool-tv.net/ch/protv.htm"),
        TvChannel("A1 HD", "https://cool-tv.net/ch/an1.htm"),
        TvChannel("Kanal D", "https://cool-tv.net/ch/cd-s1.htm"),
        TvChannel("Kanal D2", "https://cool-tv.net/ch/cd-s2.htm"),
        TvChannel("Prima TV", "https://cool-tv.net/ch/primatv.htm"),
        TvChannel("National TV", "https://cool-tv.net/ch/nationaltv.htm"),
        TvChannel("TVR 3", "https://cool-tv.net/ch/tvr3-s1.htm"),
        TvChannel("TVR International", "https://cool-tv.net/ch/tvr-inter-s1.htm"),
        TvChannel("PRO Cinema", "https://cool-tv.net/ch/procinema.htm"),
        TvChannel("Acasa TV", "https://cool-tv.net/ch/acasatv.htm"),
        TvChannel("Acasa Gold", "https://cool-tv.net/ch/acasatv-gold.htm"),
        TvChannel("AStars", "https://cool-tv.net/ch/an2-s1.htm"),
        TvChannel("Happy", "https://cool-tv.net/ch/euforia.htm"),
        TvChannel("Film Cafe", "https://cool-tv.net/ch/film-cafe.htm"),
        TvChannel("National 24 Plus", "https://cool-tv.net/ch/n24.htm"),
        TvChannel("Canal 33", "https://cool-tv.net/ch/canal-33.htm"),
        TvChannel("Dizi", "https://cool-tv.net/ch/dizy.htm"),
        TvChannel("Nasul TV", "https://cool-tv.net/ch/nasul-tv.htm")
    )

    private var player: ExoPlayer? = null
    private lateinit var root: LinearLayout
    private lateinit var content: FrameLayout
    private lateinit var scroll: ScrollView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        buildHome()
    }

    private fun buildHome() {
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(22, 18, 22, 18)
            setBackgroundColor(0xFF101827.toInt())
        }

        val header = TextView(this).apply {
            text = "📺  IPTV ROMÂNIA"
            textSize = 26f
            setTextColor(0xFFFFFFFF.toInt())
            gravity = Gravity.CENTER_VERTICAL
            setPadding(4, 4, 4, 4)
        }
        root.addView(header)

        val subtitle = TextView(this).apply {
            text = "Alege canalul și serverul. Dacă un server nu funcționează, încearcă următorul."
            textSize = 14f
            setTextColor(0xFFB8C6D9.toInt())
            setPadding(4, 8, 4, 14)
        }
        root.addView(subtitle)

        val directPlayerButton = Button(this).apply {
            text = "Redă URL video direct autorizat"
            isAllCaps = false
            setOnClickListener { askForStreamUrl() }
        }
        root.addView(directPlayerButton, LinearLayout.LayoutParams(-1, -2).apply {
            setMargins(0, 0, 0, 12)
        })

        scroll = ScrollView(this)
        val list = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        channels.forEach { channel ->
            val card = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(12, 10, 12, 10)
                setBackgroundColor(0xFF26364A.toInt())
            }
            val name = TextView(this).apply {
                text = channel.name
                textSize = 18f
                setTextColor(0xFFFFFFFF.toInt())
                setPadding(4, 2, 4, 8)
            }
            card.addView(name)

            val serverRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
            (1..4).forEach { server ->
                val button = Button(this).apply {
                    text = "Server $server"
                    isAllCaps = false
                    textSize = 12f
                    minWidth = 0
                    setPadding(3, 0, 3, 0)
                    contentDescription = "${channel.name}, Server $server"
                    setOnClickListener { openChannelServer(channel, server) }
                    setOnFocusChangeListener { v, focused ->
                        v.alpha = if (focused) 1f else 0.88f
                        v.scaleX = if (focused) 1.04f else 1f
                        v.scaleY = if (focused) 1.04f else 1f
                    }
                }
                serverRow.addView(button, LinearLayout.LayoutParams(0, -2, 1f).apply {
                    setMargins(3, 0, 3, 0)
                })
            }
            card.addView(serverRow)
            list.addView(card, LinearLayout.LayoutParams(-1, -2).apply {
                setMargins(0, 0, 0, 9)
            })
        }
        scroll.addView(list)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))

        content = FrameLayout(this)
        setContentView(root)
    }

    private fun openChannelServer(channel: TvChannel, server: Int) {
        stopPlayer()
        root.removeAllViews()
        val top = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setBackgroundColor(0xFF101827.toInt())
        }
        val back = Button(this).apply {
            text = "← Canale"
            isAllCaps = false
            setOnClickListener { buildHome() }
        }
        top.addView(back)
        val label = TextView(this).apply {
            text = "${channel.name} • Server $server"
            textSize = 17f
            setTextColor(0xFFFFFFFF.toInt())
            setPadding(12, 0, 0, 0)
        }
        top.addView(label)
        root.addView(top, LinearLayout.LayoutParams(-1, -2))

        content = FrameLayout(this)
        root.addView(content, LinearLayout.LayoutParams(-1, 0, 1f))

        val web = WebView(this).apply {
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.mediaPlaybackRequiresUserGesture = false
            settings.javaScriptCanOpenWindowsAutomatically = true
            webChromeClient = WebChromeClient()
            webViewClient = object : WebViewClient() {
                override fun onPageFinished(view: WebView, url: String) {
                    super.onPageFinished(view, url)
                    // Selectează butonul serverului cerut, dacă pagina îl expune ca element web.
                    // Dacă structura site-ului se schimbă, pagina rămâne disponibilă pentru alegere manuală.
                    val js = """
                        (function() {
                          var wanted = 'Server $server';
                          var nodes = Array.from(document.querySelectorAll('a,button,input,[onclick],div,span'));
                          var target = nodes.find(function(el) {
                            var t = (el.innerText || el.value || el.textContent || '').trim();
                            return t === wanted;
                          });
                          if (target) { target.click(); }
                        })();
                    """.trimIndent()
                    view.postDelayed({ view.evaluateJavascript(js, null) }, 700)
                }
            }
            loadUrl(channel.url)
        }
        content.addView(web, FrameLayout.LayoutParams(-1, -1))
    }

    private fun askForStreamUrl() {
        val input = EditText(this).apply {
            hint = "https://.../stream.m3u8"
            setSingleLine(true)
        }
        android.app.AlertDialog.Builder(this)
            .setTitle("Adresă video directă")
            .setMessage("Introdu o adresă de flux HTTPS pe care ai dreptul să o folosești.")
            .setView(input)
            .setNegativeButton("Anulează", null)
            .setPositiveButton("Redă") { _, _ ->
                val url = input.text.toString().trim()
                if (url.startsWith("https://") &&
                    (url.contains(".m3u8") || url.contains(".mp4") || url.contains(".mpd"))) {
                    playDirect(url)
                } else {
                    Toast.makeText(this, "Introdu o adresă HTTPS directă .m3u8, .mp4 sau .mpd.", Toast.LENGTH_LONG).show()
                }
            }.show()
    }

    private fun playDirect(url: String) {
        root.removeAllViews()
        content = FrameLayout(this)
        root.addView(content, LinearLayout.LayoutParams(-1, 0, 1f))
        player = ExoPlayer.Builder(this).build()
        val view = PlayerView(this).apply { player = this@MainActivity.player }
        content.addView(view, FrameLayout.LayoutParams(-1, -1))
        player?.setMediaItem(MediaItem.fromUri(url))
        player?.prepare()
        player?.playWhenReady = true
    }

    private fun stopPlayer() {
        player?.release()
        player = null
    }

    override fun onBackPressed() {
        val web = findWebView(root)
        if (web != null && web.canGoBack()) {
            web.goBack()
        } else {
            stopPlayer()
            buildHome()
        }
    }

    private fun findWebView(group: ViewGroup): WebView? {
        for (i in 0 until group.childCount) {
            val child = group.getChildAt(i)
            if (child is WebView) return child
            if (child is ViewGroup) findWebView(child)?.let { return it }
        }
        return null
    }

    override fun onDestroy() {
        stopPlayer()
        super.onDestroy()
    }
}
