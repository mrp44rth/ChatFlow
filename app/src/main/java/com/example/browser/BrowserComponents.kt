package com.example.browser

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.Emerald500
import com.example.ui.theme.SkyBlue40
import com.example.ui.theme.SkyBlue80

@Composable
fun BrowserTopBar(
  state: BrowserState,
  onBack: () -> Unit,
  onForward: () -> Unit,
  onRefresh: () -> Unit,
  onStop: () -> Unit,
  onHome: () -> Unit,
  onToggleFullscreen: () -> Unit,
  onOpenAddressEdit: () -> Unit,
  modifier: Modifier = Modifier
) {
  Surface(
    modifier = modifier
      .fillMaxWidth()
      .shadow(elevation = 2.dp),
    color = MaterialTheme.colorScheme.surface,
    tonalElevation = 1.dp
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .statusBarsPadding()
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .height(56.dp)
          .padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        // Back Button
        IconButton(
          onClick = onBack,
          enabled = state.canGoBack,
          modifier = Modifier.testTag("browser_back_button")
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
            contentDescription = "Back",
            tint = if (state.canGoBack) {
              MaterialTheme.colorScheme.onSurface
            } else {
              MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
            }
          )
        }

        // Forward Button
        IconButton(
          onClick = onForward,
          enabled = state.canGoForward,
          modifier = Modifier.testTag("browser_forward_button")
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
            contentDescription = "Forward",
            tint = if (state.canGoForward) {
              MaterialTheme.colorScheme.onSurface
            } else {
              MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
            }
          )
        }

        // Minimalist Address Pill (interactive)
        Surface(
          modifier = Modifier
            .weight(1f)
            .height(40.dp)
            .padding(horizontal = 4.dp)
            .clip(RoundedCornerShape(20.dp))
            .clickable { onOpenAddressEdit() }
            .testTag("browser_address_bar"),
          color = MaterialTheme.colorScheme.surfaceVariant,
          shape = RoundedCornerShape(20.dp)
        ) {
          Row(
            modifier = Modifier
              .fillMaxSize()
              .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Icon(
              imageVector = if (state.isSecure) Icons.Default.Lock else Icons.Default.Search,
              contentDescription = if (state.isSecure) "Secure Connection" else "Search or URL",
              tint = if (state.isSecure) Emerald500 else MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.size(16.dp)
            )

            Spacer(modifier = Modifier.width(8.dp))

            Column(
              modifier = Modifier.weight(1f),
              verticalArrangement = Arrangement.Center
            ) {
              Text(
                text = state.displayHost,
                style = MaterialTheme.typography.bodyMedium.copy(
                  fontWeight = FontWeight.SemiBold,
                  fontSize = 13.sp
                ),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
              )
              if (state.pageTitle.isNotBlank() && state.pageTitle != "Loading...") {
                Text(
                  text = state.pageTitle,
                  style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis
                )
              }
            }
          }
        }

        // Refresh / Stop Button
        IconButton(
          onClick = { if (state.isLoading) onStop() else onRefresh() },
          modifier = Modifier.testTag("browser_refresh_button")
        ) {
          Icon(
            imageVector = if (state.isLoading) Icons.Default.Close else Icons.Default.Refresh,
            contentDescription = if (state.isLoading) "Stop Loading" else "Reload Page",
            tint = MaterialTheme.colorScheme.onSurface
          )
        }

        // Home Button
        IconButton(
          onClick = onHome,
          modifier = Modifier.testTag("browser_home_button")
        ) {
          Icon(
            imageVector = Icons.Default.Home,
            contentDescription = "Default Home",
            tint = MaterialTheme.colorScheme.onSurface
          )
        }

        // Fullscreen Toggle
        IconButton(
          onClick = onToggleFullscreen,
          modifier = Modifier.testTag("browser_fullscreen_button")
        ) {
          Icon(
            imageVector = if (state.isFullscreen) Icons.Default.FullscreenExit else Icons.Default.Fullscreen,
            contentDescription = if (state.isFullscreen) "Exit Fullscreen" else "Enter Fullscreen",
            tint = MaterialTheme.colorScheme.primary
          )
        }
      }

      // Hairline Animated Progress Bar
      val animatedProgress by animateFloatAsState(
        targetValue = if (state.isLoading) (state.progress / 100f).coerceIn(0.05f, 1f) else 1f,
        animationSpec = tween(durationMillis = 200, easing = FastOutSlowInEasing),
        label = "progress_anim"
      )

      AnimatedVisibility(
        visible = state.isLoading,
        enter = fadeIn(),
        exit = fadeOut(animationSpec = tween(300))
      ) {
        LinearProgressIndicator(
          progress = { animatedProgress },
          modifier = Modifier
            .fillMaxWidth()
            .height(3.dp)
            .testTag("browser_progress_indicator"),
          color = MaterialTheme.colorScheme.primary,
          trackColor = Color.Transparent
        )
      }
    }
  }
}

@Composable
fun BrowserFloatingControls(
  state: BrowserState,
  onBack: () -> Unit,
  onRefresh: () -> Unit,
  onHome: () -> Unit,
  onExitFullscreen: () -> Unit,
  modifier: Modifier = Modifier
) {
  var isExpanded by remember { mutableStateOf(false) }

  Box(
    modifier = modifier
      .padding(16.dp),
    contentAlignment = Alignment.BottomEnd
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      modifier = Modifier
        .clip(CircleShape)
        .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.88f))
        .padding(horizontal = 8.dp, vertical = 6.dp)
        .shadow(4.dp, CircleShape)
    ) {
      AnimatedVisibility(visible = isExpanded) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
          IconButton(
            onClick = onBack,
            enabled = state.canGoBack,
            modifier = Modifier.size(36.dp)
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.ArrowBack,
              contentDescription = "Back",
              tint = if (state.canGoBack) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f),
              modifier = Modifier.size(20.dp)
            )
          }

          IconButton(
            onClick = onRefresh,
            modifier = Modifier.size(36.dp)
          ) {
            Icon(
              imageVector = Icons.Default.Refresh,
              contentDescription = "Refresh",
              tint = MaterialTheme.colorScheme.onSurface,
              modifier = Modifier.size(20.dp)
            )
          }

          IconButton(
            onClick = onHome,
            modifier = Modifier.size(36.dp)
          ) {
            Icon(
              imageVector = Icons.Default.Home,
              contentDescription = "Home",
              tint = MaterialTheme.colorScheme.onSurface,
              modifier = Modifier.size(20.dp)
            )
          }
        }
      }

      // Toggle exit fullscreen or expand controls
      Surface(
        onClick = {
          if (!isExpanded) {
            isExpanded = true
          } else {
            onExitFullscreen()
          }
        },
        shape = CircleShape,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier
          .size(42.dp)
          .testTag("browser_floating_toggle")
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(
            imageVector = if (isExpanded) Icons.Default.FullscreenExit else Icons.Default.Fullscreen,
            contentDescription = if (isExpanded) "Exit Fullscreen" else "Show Controls",
            tint = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier.size(22.dp)
          )
        }
      }
    }
  }
}

@Composable
fun BrowserAddressDialog(
  initialUrl: String,
  onDismiss: () -> Unit,
  onNavigate: (String) -> Unit
) {
  var urlInput by remember { mutableStateOf(initialUrl) }
  val focusRequester = remember { FocusRequester() }
  val keyboardController = LocalSoftwareKeyboardController.current

  LaunchedEffect(Unit) {
    focusRequester.requestFocus()
  }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = {
      Text(
        text = "Enter Website URL",
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold
      )
    },
    text = {
      Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
      ) {
        OutlinedTextField(
          value = urlInput,
          onValueChange = { urlInput = it },
          placeholder = { Text("https://example.com") },
          singleLine = true,
          modifier = Modifier
            .fillMaxWidth()
            .focusRequester(focusRequester)
            .testTag("browser_url_input"),
          keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Uri,
            imeAction = ImeAction.Go
          ),
          keyboardActions = KeyboardActions(
            onGo = {
              keyboardController?.hide()
              onNavigate(urlInput)
            }
          ),
          trailingIcon = {
            if (urlInput.isNotEmpty()) {
              IconButton(onClick = { urlInput = "" }) {
                Icon(
                  imageVector = Icons.Default.Clear,
                  contentDescription = "Clear input",
                  tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
              }
            }
          },
          shape = RoundedCornerShape(12.dp),
          colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = MaterialTheme.colorScheme.primary,
            unfocusedBorderColor = MaterialTheme.colorScheme.outline
          )
        )

        // Shortcut chip to default home URL
        Surface(
          onClick = {
            urlInput = BrowserState.DEFAULT_HOME_URL
            keyboardController?.hide()
            onNavigate(BrowserState.DEFAULT_HOME_URL)
          },
          shape = RoundedCornerShape(8.dp),
          color = MaterialTheme.colorScheme.primaryContainer,
          modifier = Modifier.fillMaxWidth()
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Icon(
              imageVector = Icons.Default.Home,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = "Open Home (datemagic.is-best.net)",
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.onPrimaryContainer,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis
            )
          }
        }
      }
    },
    confirmButton = {
      Button(
        onClick = {
          keyboardController?.hide()
          onNavigate(urlInput)
        },
        modifier = Modifier.testTag("browser_go_button")
      ) {
        Text("Go")
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) {
        Text("Cancel")
      }
    },
    shape = RoundedCornerShape(20.dp)
  )
}

@Composable
fun BrowserErrorView(
  errorMessage: String,
  currentUrl: String,
  onRetry: () -> Unit,
  onHome: () -> Unit,
  modifier: Modifier = Modifier
) {
  Box(
    modifier = modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background)
      .padding(24.dp),
    contentAlignment = Alignment.Center
  ) {
    Surface(
      shape = RoundedCornerShape(24.dp),
      color = MaterialTheme.colorScheme.surface,
      tonalElevation = 3.dp,
      modifier = Modifier
        .fillMaxWidth()
        .shadow(8.dp, RoundedCornerShape(24.dp))
    ) {
      Column(
        modifier = Modifier.padding(28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
      ) {
        Box(
          modifier = Modifier
            .size(64.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.errorContainer),
          contentAlignment = Alignment.Center
        ) {
          Icon(
            imageVector = Icons.Default.WifiOff,
            contentDescription = "Connection Error",
            tint = MaterialTheme.colorScheme.error,
            modifier = Modifier.size(32.dp)
          )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
          text = "Unable to load page",
          style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
          color = MaterialTheme.colorScheme.onSurface,
          textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
          text = errorMessage,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
          text = currentUrl,
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.primary,
          textAlign = TextAlign.Center,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis
        )

        Spacer(modifier = Modifier.height(24.dp))

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
          OutlinedButton(
            onClick = onHome,
            modifier = Modifier
              .weight(1f)
              .height(48.dp),
            shape = RoundedCornerShape(12.dp)
          ) {
            Icon(imageVector = Icons.Default.Home, contentDescription = null)
            Spacer(modifier = Modifier.width(6.dp))
            Text("Home")
          }

          Button(
            onClick = onRetry,
            modifier = Modifier
              .weight(1f)
              .height(48.dp)
              .testTag("browser_retry_button"),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
              containerColor = MaterialTheme.colorScheme.primary
            )
          ) {
            Icon(imageVector = Icons.Default.Refresh, contentDescription = null)
            Spacer(modifier = Modifier.width(6.dp))
            Text("Retry")
          }
        }
      }
    }
  }
}
