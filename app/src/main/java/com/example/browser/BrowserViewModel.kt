package com.example.browser

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class BrowserViewModel : ViewModel() {

  private val _uiState = MutableStateFlow(BrowserState())
  val uiState: StateFlow<BrowserState> = _uiState.asStateFlow()

  fun onPageStarted(url: String?) {
    val cleanUrl = url ?: _uiState.value.currentUrl
    val isHttps = cleanUrl.startsWith("https://", ignoreCase = true)
    _uiState.update {
      it.copy(
        currentUrl = cleanUrl,
        isLoading = true,
        progress = 10,
        errorMessage = null,
        isSecure = isHttps
      )
    }
  }

  fun onProgressChanged(newProgress: Int) {
    _uiState.update {
      it.copy(
        progress = newProgress,
        isLoading = newProgress < 100
      )
    }
  }

  fun onPageFinished(url: String?, canBack: Boolean, canForward: Boolean) {
    val cleanUrl = url ?: _uiState.value.currentUrl
    val isHttps = cleanUrl.startsWith("https://", ignoreCase = true)
    _uiState.update {
      it.copy(
        currentUrl = cleanUrl,
        isLoading = false,
        progress = 100,
        canGoBack = canBack,
        canGoForward = canForward,
        isSecure = isHttps
      )
    }
  }

  fun onReceivedTitle(title: String?) {
    if (!title.isNullOrBlank()) {
      _uiState.update { it.copy(pageTitle = title) }
    }
  }

  fun onReceivedError(description: String) {
    _uiState.update {
      it.copy(
        isLoading = false,
        errorMessage = description
      )
    }
  }

  fun clearError() {
    _uiState.update { it.copy(errorMessage = null) }
  }

  fun toggleFullscreen() {
    _uiState.update { it.copy(isFullscreen = !it.isFullscreen) }
  }

  fun setFullscreen(fullscreen: Boolean) {
    _uiState.update { it.copy(isFullscreen = fullscreen) }
  }

  fun setAddressBarOpen(open: Boolean) {
    _uiState.update { it.copy(isAddressBarOpen = open) }
  }

  fun normalizeUrl(input: String): String {
    val trimmed = input.trim()
    if (trimmed.isEmpty()) return BrowserState.DEFAULT_HOME_URL
    return if (trimmed.startsWith("http://") || trimmed.startsWith("https://")) {
      trimmed
    } else if (trimmed.contains(".") && !trimmed.contains(" ")) {
      "https://$trimmed"
    } else {
      // Search query
      "https://www.google.com/search?q=" + java.net.URLEncoder.encode(trimmed, "UTF-8")
    }
  }

  fun updateUrl(newUrl: String) {
    val normalized = normalizeUrl(newUrl)
    _uiState.update {
      it.copy(
        currentUrl = normalized,
        isAddressBarOpen = false,
        errorMessage = null
      )
    }
  }
}
