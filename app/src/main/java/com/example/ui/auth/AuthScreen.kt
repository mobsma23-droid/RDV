package com.example.ui.auth

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.util.Log
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.DateRange
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import com.example.R
import com.example.ui.theme.WelcomeDeepTeal
import com.example.ui.theme.WelcomeEmerald
import com.example.ui.theme.WelcomeGlassBorder
import com.example.ui.theme.WelcomeGlassFill
import com.example.ui.theme.WelcomeMintBright
import com.example.ui.theme.WelcomeMintDeep
import com.example.ui.theme.WelcomeMintMid
import com.example.ui.theme.WelcomeScrimDark
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential.Companion.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
import com.google.firebase.Firebase
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

fun attemptAutoSignIn(
  context: Context,
  credentialManager: CredentialManager,
  onAuthSuccess: () -> Unit,
  onUnauthenticated: () -> Unit,
  scope: CoroutineScope,
) {
  if (Firebase.auth.currentUser != null) {
    onAuthSuccess()
    return
  }
  val clientId = try {
    context.getString(R.string.default_web_client_id)
  } catch (_: Exception) {
    onUnauthenticated()
    return
  }
  val googleIdOption = GetGoogleIdOption.Builder()
    .setFilterByAuthorizedAccounts(true)
    .setServerClientId(clientId)
    .setAutoSelectEnabled(true)
    .build()
  val request = GetCredentialRequest.Builder()
    .addCredentialOption(googleIdOption)
    .build()
  scope.launch {
    try {
      val cred = credentialManager.getCredential(context, request).credential
      if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
        val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
        Firebase.auth.signInWithCredential(GoogleAuthProvider.getCredential(token, null)).await()
        onAuthSuccess()
      } else {
        onUnauthenticated()
      }
    } catch (_: Exception) {
      onUnauthenticated()
    }
  }
}

fun onGoogleSignInClicked(
  context: Context,
  credentialManager: CredentialManager,
  onAuthSuccess: () -> Unit,
  onAuthError: (String) -> Unit,
  scope: CoroutineScope,
  onAuthCancelled: () -> Unit = {},
) {
  val clientId = try {
    context.getString(R.string.default_web_client_id)
  } catch (_: Exception) {
    onAuthError("Google Sign-In configuration missing: default_web_client_id not found")
    return
  }
  val signInOption = GetSignInWithGoogleOption.Builder(serverClientId = clientId).build()
  val request = GetCredentialRequest.Builder()
    .addCredentialOption(signInOption)
    .build()
  scope.launch {
    try {
      val activity = context.findActivity()
      if (activity == null) {
        onAuthError("Sign-in requires an active screen context.")
        return@launch
      }
      val cred = credentialManager.getCredential(activity, request).credential
      if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
        val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
        Firebase.auth.signInWithCredential(GoogleAuthProvider.getCredential(token, null)).await()
        onAuthSuccess()
      } else {
        onAuthError("Unexpected credential type returned.")
      }
    } catch (e: GetCredentialCancellationException) {
      Log.w("Auth", "Google Sign-In flow cancelled or dismissed: ${e.message}", e)
      onAuthCancelled()
    } catch (e: Exception) {
      Log.e("Auth", "Google Sign-In failed", e)
      onAuthError(e.localizedMessage ?: "Sign in failed. Please try again.")
    }
  }
}

fun signOut(
  credentialManager: CredentialManager,
  scope: CoroutineScope,
  onSignOutComplete: () -> Unit = {},
) {
  scope.launch {
    withContext(NonCancellable) {
      try {
        credentialManager.clearCredentialState(ClearCredentialStateRequest())
      } catch (e: Exception) {
        Log.w("Auth", "Failed to clear credential state: ${e.message}")
      } finally {
        Firebase.auth.signOut()
        onSignOutComplete()
      }
    }
  }
}

private fun Context?.findActivity(): Activity? {
  var ctx = this
  while (ctx is ContextWrapper) {
    if (ctx is Activity) return ctx
    ctx = ctx.baseContext
  }
  return null
}

@Composable
fun AuthScreen(
  skipAutoSignIn: Boolean = false,
  onAuthSuccess: () -> Unit,
) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val credentialManager = remember(context) { CredentialManager.create(context) }

  var isAutoChecking by remember(skipAutoSignIn) { mutableStateOf(!skipAutoSignIn) }
  var isSigningIn by remember { mutableStateOf(false) }
  var errorMessage by remember { mutableStateOf<String?>(null) }
  var activeSlide by remember { mutableIntStateOf(0) }

  val slideCaptions = remember {
    listOf(
      "Live slots synced across every phone",
      "Track today's bookings and reduce no-shows",
      "Automated WhatsApp confirmations & reminders",
    )
  }

  LaunchedEffect(skipAutoSignIn) {
    if (skipAutoSignIn) {
      isAutoChecking = false
    } else {
      attemptAutoSignIn(
        context = context,
        credentialManager = credentialManager,
        onAuthSuccess = {
          isAutoChecking = false
          onAuthSuccess()
        },
        onUnauthenticated = {
          isAutoChecking = false
        },
        scope = scope,
      )
    }
  }

  LaunchedEffect(Unit) {
    while (true) {
      delay(4000L)
      activeSlide = (activeSlide + 1) % slideCaptions.size
    }
  }

  val startGoogleSignIn: () -> Unit = {
    if (!isSigningIn && !isAutoChecking) {
      errorMessage = null
      isSigningIn = true
      onGoogleSignInClicked(
        context = context,
        credentialManager = credentialManager,
        onAuthSuccess = {
          isSigningIn = false
          onAuthSuccess()
        },
        onAuthError = { msg ->
          isSigningIn = false
          errorMessage = msg
        },
        scope = scope,
        onAuthCancelled = {
          isSigningIn = false
        },
      )
    }
  }

  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(WelcomeDeepTeal),
  ) {
    // Full-bleed arched doorway emerald artwork
    Image(
      painter = painterResource(id = R.drawable.img_welcome_doorway_1797966606986),
      contentDescription = "Sunlit arched doorway leading to serene mountain lake",
      modifier = Modifier.fillMaxSize(),
      contentScale = ContentScale.Crop,
    )

    // Subtle legibility scrims at top-left and bottom
    Box(
      modifier = Modifier
        .fillMaxSize()
        .background(
          Brush.verticalGradient(
            0.0f to WelcomeScrimDark.copy(alpha = 0.28f),
            0.38f to Color.Transparent,
            0.66f to WelcomeDeepTeal.copy(alpha = 0.25f),
            1.0f to WelcomeScrimDark.copy(alpha = 0.72f),
          )
        ),
    )

    Column(
      modifier = Modifier
        .fillMaxSize()
        .statusBarsPadding()
        .navigationBarsPadding()
        .padding(horizontal = 24.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Spacer(modifier = Modifier.weight(0.16f))

      // Upper-left hero mark + bold "Welcome" + glowing mint swoosh
      Column(
        modifier = Modifier
          .widthIn(max = 520.dp)
          .fillMaxWidth()
          .padding(end = 96.dp),
        horizontalAlignment = Alignment.Start,
      ) {
        WelcomeLeafLogo(
          modifier = Modifier
            .size(54.dp)
            .padding(bottom = 8.dp),
        )
        Text(
          text = "Welcome",
          color = Color.White,
          fontSize = 42.sp,
          fontWeight = FontWeight.ExtraBold,
          letterSpacing = (-0.8).sp,
        )
        Canvas(
          modifier = Modifier
            .padding(top = 4.dp)
            .width(128.dp)
            .height(14.dp),
        ) {
          val swoosh = Path().apply {
            moveTo(2f, size.height * 0.72f)
            quadraticTo(
              size.width * 0.45f,
              size.height * 0.12f,
              size.width - 2f,
              size.height * 0.24f,
            )
          }
          drawPath(
            path = swoosh,
            brush = Brush.horizontalGradient(
              colors = listOf(WelcomeMintMid, WelcomeMintBright, Color.White.copy(alpha = 0.85f)),
            ),
            style = Stroke(width = 6f, cap = StrokeCap.Round),
          )
        }
      }

      Spacer(modifier = Modifier.weight(0.50f))

      // Bottom interactive wave zone
      Column(
        modifier = Modifier
          .widthIn(max = 460.dp)
          .fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
      ) {
        AnimatedContent(
          targetState = activeSlide,
          transitionSpec = { fadeIn() togetherWith fadeOut() },
          label = "welcome_caption",
        ) { index ->
          Text(
            text = slideCaptions[index],
            style = MaterialTheme.typography.bodyMedium,
            color = Color.White.copy(alpha = 0.90f),
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 12.dp),
          )
        }

        // 3 Translucent frosted-glass icon tiles matching the reference mockup
        Row(
          horizontalArrangement = Arrangement.spacedBy(18.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          WelcomeGlassTile(
            selected = activeSlide == 0,
            onClick = { activeSlide = 0 },
            contentDescription = "Online booking calendar",
          ) {
            Icon(
              imageVector = Icons.Rounded.DateRange,
              contentDescription = null,
              tint = if (activeSlide == 0) WelcomeMintBright else Color.White,
              modifier = Modifier.size(26.dp),
            )
          }
          WelcomeGlassTile(
            selected = activeSlide == 1,
            onClick = { activeSlide = 1 },
            contentDescription = "Booking insights",
          ) {
            Icon(
              painter = painterResource(R.drawable.ic_bar_chart),
              contentDescription = null,
              tint = if (activeSlide == 1) WelcomeMintBright else Color.White,
              modifier = Modifier.size(26.dp),
            )
          }
          WelcomeGlassTile(
            selected = activeSlide == 2,
            onClick = { activeSlide = 2 },
            contentDescription = "Automated reminders",
          ) {
            Icon(
              imageVector = Icons.Rounded.Notifications,
              contentDescription = null,
              tint = if (activeSlide == 2) WelcomeMintBright else Color.White,
              modifier = Modifier.size(26.dp),
            )
          }
        }

        // 3 Pagination indicator dots
        Row(
          horizontalArrangement = Arrangement.spacedBy(10.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          repeat(3) { index ->
            val isActive = activeSlide == index
            Box(
              modifier = Modifier
                .size(if (isActive) 9.dp else 7.dp)
                .clip(CircleShape)
                .background(if (isActive) WelcomeMintBright else Color.White.copy(alpha = 0.36f)),
            )
          }
        }

        if (errorMessage != null) {
          Surface(
            shape = RoundedCornerShape(16.dp),
            color = WelcomeScrimDark,
            modifier = Modifier
              .fillMaxWidth()
              .border(1.dp, WelcomeGlassBorder, RoundedCornerShape(16.dp)),
          ) {
            Text(
              text = errorMessage.orEmpty(),
              style = MaterialTheme.typography.bodySmall,
              color = Color.White,
              textAlign = TextAlign.Center,
              modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            )
          }
        }

        Spacer(modifier = Modifier.height(2.dp))

        // Glowing Mint-to-Teal Pill "Get Started →" Button
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .height(58.dp)
            .clip(RoundedCornerShape(999.dp))
            .background(
              Brush.horizontalGradient(
                colors = listOf(WelcomeMintBright, WelcomeMintMid, WelcomeMintDeep),
              )
            )
            .border(
              width = 1.2.dp,
              color = Color.White.copy(alpha = 0.48f),
              shape = RoundedCornerShape(999.dp),
            )
            .clickable(enabled = !isSigningIn && !isAutoChecking, onClick = startGoogleSignIn)
            .testTag("google_sign_in_button"),
          contentAlignment = Alignment.Center,
        ) {
          if (isSigningIn || isAutoChecking) {
            CircularProgressIndicator(
              modifier = Modifier.size(24.dp),
              color = Color.White,
              strokeWidth = 2.5.dp,
            )
          } else {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(start = 24.dp, end = 10.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Spacer(modifier = Modifier.size(40.dp))
              Text(
                text = "Get Started",
                color = Color.White,
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.2.sp,
              )
              Box(
                modifier = Modifier
                  .size(42.dp)
                  .clip(CircleShape)
                  .background(WelcomeDeepTeal.copy(alpha = 0.72f))
                  .border(1.dp, Color.White.copy(alpha = 0.26f), CircleShape),
                contentAlignment = Alignment.Center,
              ) {
                Icon(
                  imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                  contentDescription = "Continue",
                  tint = Color.White,
                  modifier = Modifier.size(20.dp),
                )
              }
            }
          }
        }

        // Bottom "I already have an account  Sign In" row
        Row(
          modifier = Modifier
            .minimumInteractiveComponentSize()
            .clickable(enabled = !isSigningIn && !isAutoChecking, onClick = startGoogleSignIn)
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .testTag("welcome_sign_in_link"),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = "I already have an account",
            style = MaterialTheme.typography.bodyMedium,
            color = Color.White.copy(alpha = 0.85f),
          )
          Text(
            text = "Sign In",
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
            color = WelcomeMintBright,
          )
        }

        Spacer(modifier = Modifier.height(10.dp))
      }
    }
  }
}

@Composable
private fun WelcomeGlassTile(
  selected: Boolean,
  onClick: () -> Unit,
  contentDescription: String,
  content: @Composable () -> Unit,
) {
  Box(
    modifier = Modifier
      .minimumInteractiveComponentSize()
      .size(58.dp)
      .clip(RoundedCornerShape(16.dp))
      .background(if (selected) WelcomeEmerald.copy(alpha = 0.65f) else WelcomeGlassFill)
      .border(
        width = if (selected) 1.5.dp else 1.dp,
        color = if (selected) WelcomeMintBright.copy(alpha = 0.8f) else WelcomeGlassBorder,
        shape = RoundedCornerShape(16.dp),
      )
      .clickable(onClick = onClick)
      .semantics { this.contentDescription = contentDescription },
    contentAlignment = Alignment.Center,
  ) {
    content()
  }
}

@Composable
private fun WelcomeLeafLogo(modifier: Modifier = Modifier) {
  Canvas(modifier = modifier) {
    val w = size.width
    val h = size.height
    val leaf = Path().apply {
      moveTo(w * 0.14f, h * 0.88f)
      cubicTo(w * 0.06f, h * 0.36f, w * 0.36f, h * 0.06f, w * 0.90f, h * 0.10f)
      cubicTo(w * 0.94f, h * 0.64f, w * 0.66f, h * 0.90f, w * 0.14f, h * 0.88f)
      close()
    }
    drawPath(
      path = leaf,
      brush = Brush.linearGradient(
        colors = listOf(WelcomeMintMid, WelcomeMintBright, Color.White.copy(alpha = 0.92f)),
        start = Offset(0f, h),
        end = Offset(w, 0f),
      ),
      style = Stroke(width = w * 0.16f, cap = StrokeCap.Round),
    )
    // Inner leaf vein
    val vein = Path().apply {
      moveTo(w * 0.18f, h * 0.84f)
      quadraticTo(w * 0.44f, h * 0.56f, w * 0.72f, h * 0.34f)
    }
    drawPath(
      path = vein,
      color = WelcomeMintBright.copy(alpha = 0.95f),
      style = Stroke(width = w * 0.07f, cap = StrokeCap.Round),
    )
  }
}
