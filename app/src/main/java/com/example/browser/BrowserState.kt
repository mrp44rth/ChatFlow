package com.example.browser

data class BrowserState(
  val currentUrl: String = DEFAULT_HOME_URL,
  val pageTitle: String = "Loading...",
  val progress: Int = 0,
  val isLoading: Boolean = false,
  val canGoBack: Boolean = false,
  val canGoForward: Boolean = false,
  val isSecure: Boolean = true,
  val isFullscreen: Boolean = false,
  val errorMessage: String? = null,
  val isAddressBarOpen: Boolean = false
) {
  companion object {
    const val DEFAULT_HOME_URL = "https://datemagic.is-best.net/heyp44rth.php/"
  }

  val displayHost: String
    get() {
      return try {
        val uri = android.net.Uri.parse(currentUrl)
        uri.host?.removePrefix("www.") ?: currentUrl
      } catch (_: Exception) {
        currentUrl
      }
    }
}
