package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.example.ui.auth.AuthScreen
import com.example.ui.screens.MainRendezvousScreen
import com.example.ui.theme.RendezvousTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth

class MainActivity : ComponentActivity() {

  private var pendingBookingCode by mutableStateOf<String?>(null)

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    pendingBookingCode = extractBookingCode(intent)

    setContent {
      RendezvousTheme {
        AppContent(
          pendingBookingCode = pendingBookingCode,
          onBookingCodeConsumed = { pendingBookingCode = null },
        )
      }
    }
  }

  override fun onNewIntent(intent: Intent) {
    super.onNewIntent(intent)
    extractBookingCode(intent)?.let { code ->
      pendingBookingCode = code
    }
  }

  private fun extractBookingCode(intent: Intent?): String? {
    val data = intent?.data ?: return null
    if (data.scheme == "rendezvous" && data.host == "book") {
      return data.getQueryParameter("code")?.takeIf { it.isNotBlank() }
    }
    return null
  }
}

@Composable
fun AppContent(
  pendingBookingCode: String?,
  onBookingCodeConsumed: () -> Unit,
) {
  var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
  var skipAutoSignIn by remember { mutableStateOf(false) }

  DisposableEffect(Unit) {
    val listener = FirebaseAuth.AuthStateListener { auth ->
      currentUser = auth.currentUser
    }
    Firebase.auth.addAuthStateListener(listener)
    onDispose { Firebase.auth.removeAuthStateListener(listener) }
  }

  val user = currentUser
  if (user == null) {
    AuthScreen(
      skipAutoSignIn = skipAutoSignIn,
      onAuthSuccess = {
        skipAutoSignIn = false
        currentUser = Firebase.auth.currentUser
      },
    )
  } else {
    key(user.uid) {
      MainRendezvousScreen(
        currentUserId = user.uid,
        currentUserDisplayName = user.displayName.orEmpty(),
        currentUserEmail = user.email.orEmpty(),
        initialBookingCode = pendingBookingCode,
        onBookingCodeConsumed = onBookingCodeConsumed,
        onSignedOut = {
          skipAutoSignIn = true
          currentUser = null
        },
      )
    }
  }
}
