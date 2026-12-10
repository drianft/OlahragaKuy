package com.example.olahragakuy.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.autofill.ContentType
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.contentType
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.olahragakuy.R
import com.example.olahragakuy.ui.i18n.AppLanguage
import com.example.olahragakuy.ui.i18n.LocalAppStrings
import com.example.olahragakuy.ui.i18n.auth
import com.example.olahragakuy.ui.theme.HomeNavy
import com.example.olahragakuy.ui.theme.HomeOrange
import com.example.olahragakuy.ui.theme.HomeText
import com.example.olahragakuy.ui.theme.KuyError
import com.example.olahragakuy.ui.theme.OlahragaKuyTheme
import com.example.olahragakuy.ui.theme.Poppins

private val AuthFieldContainerColor = Color(0xFF0F233A)
private val AuthFieldBorderIdle = Color.White.copy(alpha = 0.18f)
private val AuthFieldLabelMuted = Color.White.copy(alpha = 0.58f)
private val AuthFieldPlaceholderMuted = Color.White.copy(alpha = 0.42f)
private val AuthHelperMuted = Color.White.copy(alpha = 0.62f)
private val AuthDividerLineColor = Color.White.copy(alpha = 0.16f)
private val AuthOutlinedContainerColor = Color.White.copy(alpha = 0.04f)
private val AuthOutlinedBorderColor = Color.White.copy(alpha = 0.24f)
private val AuthGoogleTextColor = Color(0xFF0F1419)
private val AuthFieldShape = RoundedCornerShape(10.dp)
private val AuthButtonHeight = 50.dp

/**
 * Field input khusus layar Auth bergaya minimalis modern ala X di atas kanvas [HomeNavy].
 * Terpisah dari `KuyTextField` agar layar fitness (`DrinkReminder`, `StepTracker`) tidak terpengaruh.
 */
@Composable
fun KuyAuthTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    isError: Boolean = false,
    errorText: String? = null,
    supportingText: String? = null,
    enabled: Boolean = true,
    singleLine: Boolean = true,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    contentType: ContentType? = null,
    trailingContent: (@Composable () -> Unit)? = null,
) {
    var isFocused by remember { mutableStateOf(false) }
    val hasError = isError || !errorText.isNullOrEmpty()
    val borderColor = when {
        hasError -> KuyError
        isFocused -> HomeOrange
        else -> AuthFieldBorderIdle
    }
    val borderWidth = if (hasError || isFocused) 1.4.dp else 1.dp
    val labelColor = when {
        hasError -> KuyError
        isFocused -> HomeOrange
        else -> AuthFieldLabelMuted
    }
    val showFloatingLabel = value.isNotEmpty() || isFocused

    Column(modifier = Modifier.fillMaxWidth()) {
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            enabled = enabled,
            singleLine = singleLine,
            textStyle = TextStyle(
                color = if (enabled) HomeText else HomeText.copy(alpha = 0.55f),
                fontFamily = Poppins,
                fontWeight = FontWeight.Normal,
                fontSize = 14.sp,
                lineHeight = 20.sp,
            ),
            cursorBrush = SolidColor(HomeOrange),
            visualTransformation = visualTransformation,
            keyboardOptions = keyboardOptions,
            keyboardActions = keyboardActions,
            modifier = modifier
                .fillMaxWidth()
                .heightIn(min = 52.dp)
                .onFocusChanged { isFocused = it.isFocused }
                .semantics {
                    contentDescription = label
                    if (contentType != null) {
                        this.contentType = contentType
                    }
                    errorText?.takeIf { it.isNotEmpty() }?.let { error(it) }
                },
            decorationBox = { innerTextField ->
                Surface(
                    shape = AuthFieldShape,
                    color = AuthFieldContainerColor,
                    border = BorderStroke(borderWidth, borderColor),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                            .padding(horizontal = 14.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier.weight(1f),
                            contentAlignment = Alignment.CenterStart,
                        ) {
                            if (!showFloatingLabel) {
                                Text(
                                    text = label,
                                    color = AuthFieldLabelMuted,
                                    fontFamily = Poppins,
                                    fontWeight = FontWeight.Normal,
                                    fontSize = 14.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                innerTextField()
                            } else {
                                Column(verticalArrangement = Arrangement.Center) {
                                    Text(
                                        text = label,
                                        color = labelColor,
                                        fontFamily = Poppins,
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 10.5.sp,
                                        lineHeight = 13.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Box(contentAlignment = Alignment.CenterStart) {
                                        if (value.isEmpty() && !placeholder.isNullOrEmpty()) {
                                            Text(
                                                text = placeholder,
                                                color = AuthFieldPlaceholderMuted,
                                                fontFamily = Poppins,
                                                fontSize = 14.sp,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        }
                                        innerTextField()
                                    }
                                }
                            }
                        }
                        if (trailingContent != null) {
                            Spacer(Modifier.width(8.dp))
                            trailingContent()
                        }
                    }
                }
            },
        )

        val helperText = errorText?.takeIf { it.isNotEmpty() } ?: supportingText?.takeIf { it.isNotEmpty() }
        if (helperText != null) {
            val isShowingError = !errorText.isNullOrEmpty()
            Text(
                text = helperText,
                color = if (isShowingError) KuyError else AuthHelperMuted,
                fontFamily = Poppins,
                fontWeight = FontWeight.Normal,
                fontSize = 11.sp,
                lineHeight = 15.sp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 4.dp, top = 4.dp)
                    .then(
                        if (isShowingError) {
                            Modifier.semantics { liveRegion = LiveRegionMode.Polite }
                        } else {
                            Modifier
                        },
                    ),
            )
        }
    }
}

/**
 * Field input `@username` khusus layar Register dengan prefiks `@` redup di sisi kiri,
 * selaras dengan gaya minimalis [KuyAuthTextField].
 */
@Composable
fun KuyAuthUsernameField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String = LocalAppStrings.current.auth.usernamePlaceholder,
    isError: Boolean = false,
    errorText: String? = null,
    supportingText: String? = null,
    enabled: Boolean = true,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
) {
    var isFocused by remember { mutableStateOf(false) }
    val hasError = isError || !errorText.isNullOrEmpty()
    val borderColor = when {
        hasError -> KuyError
        isFocused -> HomeOrange
        else -> AuthFieldBorderIdle
    }
    val borderWidth = if (hasError || isFocused) 1.4.dp else 1.dp
    val accentColor = when {
        hasError -> KuyError
        isFocused -> HomeOrange
        else -> AuthFieldLabelMuted
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            enabled = enabled,
            singleLine = true,
            textStyle = TextStyle(
                color = if (enabled) HomeText else HomeText.copy(alpha = 0.55f),
                fontFamily = Poppins,
                fontWeight = FontWeight.Normal,
                fontSize = 14.sp,
                lineHeight = 20.sp,
            ),
            cursorBrush = SolidColor(HomeOrange),
            keyboardOptions = keyboardOptions,
            keyboardActions = keyboardActions,
            modifier = modifier
                .fillMaxWidth()
                .heightIn(min = 52.dp)
                .onFocusChanged { isFocused = it.isFocused }
                .semantics {
                    contentDescription = label
                    contentType = ContentType.Username
                    errorText?.takeIf { it.isNotEmpty() }?.let { error(it) }
                },
            decorationBox = { innerTextField ->
                Surface(
                    shape = AuthFieldShape,
                    color = AuthFieldContainerColor,
                    border = BorderStroke(borderWidth, borderColor),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                            .padding(horizontal = 14.dp, vertical = 6.dp),
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Text(
                            text = label,
                            color = accentColor,
                            fontFamily = Poppins,
                            fontWeight = FontWeight.Medium,
                            fontSize = 10.5.sp,
                            lineHeight = 13.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "@",
                                color = accentColor,
                                fontFamily = Poppins,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp,
                            )
                            Spacer(Modifier.width(2.dp))
                            Box(
                                modifier = Modifier.weight(1f),
                                contentAlignment = Alignment.CenterStart,
                            ) {
                                if (value.isEmpty() && placeholder.isNotEmpty()) {
                                    Text(
                                        text = placeholder,
                                        color = AuthFieldPlaceholderMuted,
                                        fontFamily = Poppins,
                                        fontSize = 14.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                innerTextField()
                            }
                        }
                    }
                }
            },
        )

        val helperText = errorText?.takeIf { it.isNotEmpty() } ?: supportingText?.takeIf { it.isNotEmpty() }
        if (helperText != null) {
            val isShowingError = !errorText.isNullOrEmpty()
            Text(
                text = helperText,
                color = if (isShowingError) KuyError else AuthHelperMuted,
                fontFamily = Poppins,
                fontWeight = FontWeight.Normal,
                fontSize = 11.sp,
                lineHeight = 15.sp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 4.dp, top = 4.dp)
                    .then(
                        if (isShowingError) {
                            Modifier.semantics { liveRegion = LiveRegionMode.Polite }
                        } else {
                            Modifier
                        },
                    ),
            )
        }
    }
}

/**
 * Tombol CTA utama *pill* oranye bersih untuk layar Auth dengan perlindungan double-tap via [isLoading].
 */
@Composable
fun KuyAuthPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isLoading: Boolean = false,
) {
    val clickable = enabled && !isLoading
    Button(
        onClick = onClick,
        enabled = clickable,
        modifier = modifier
            .fillMaxWidth()
            .height(AuthButtonHeight),
        shape = CircleShape,
        colors = ButtonDefaults.buttonColors(
            containerColor = HomeOrange,
            contentColor = Color.White,
            disabledContainerColor = HomeOrange.copy(alpha = 0.45f),
            disabledContentColor = Color.White.copy(alpha = 0.72f),
        ),
        contentPadding = PaddingValues(horizontal = 20.dp),
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                color = Color.White,
                strokeWidth = 2.dp,
                modifier = Modifier.size(18.dp),
            )
            Spacer(Modifier.width(10.dp))
        }
        Text(
            text = text,
            fontFamily = Poppins,
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/**
 * Tombol sekunder *pill* minimalis bergaya X (latar transparan halus + border putih lembut).
 */
@Composable
fun KuyAuthOutlinedButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .fillMaxWidth()
            .height(AuthButtonHeight),
        shape = CircleShape,
        border = BorderStroke(
            width = 1.dp,
            color = if (enabled) AuthOutlinedBorderColor else AuthOutlinedBorderColor.copy(alpha = 0.45f),
        ),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = AuthOutlinedContainerColor,
            contentColor = Color.White,
            disabledContentColor = Color.White.copy(alpha = 0.5f),
        ),
        contentPadding = PaddingValues(horizontal = 20.dp),
    ) {
        Text(
            text = text,
            fontFamily = Poppins,
            fontWeight = FontWeight.SemiBold,
            fontSize = 15.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/**
 * Tombol Google *pill* modern berlatar putih bersih ala X dengan ikon Google eksisting.
 */
@Composable
fun KuyAuthGoogleButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    text: String = LocalAppStrings.current.auth.continueWithGoogle,
    enabled: Boolean = true,
    isLoading: Boolean = false,
) {
    val clickable = enabled && !isLoading
    Surface(
        onClick = onClick,
        enabled = clickable,
        modifier = modifier
            .fillMaxWidth()
            .height(AuthButtonHeight),
        shape = CircleShape,
        color = if (clickable) Color.White else Color.White.copy(alpha = 0.65f),
        shadowElevation = 1.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    color = AuthGoogleTextColor,
                    strokeWidth = 2.dp,
                    modifier = Modifier.size(18.dp),
                )
            } else {
                Image(
                    painter = painterResource(R.drawable.login_google),
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                )
            }
            Text(
                text = text,
                color = if (clickable) AuthGoogleTextColor else AuthGoogleTextColor.copy(alpha = 0.6f),
                fontFamily = Poppins,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.5.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/**
 * Garis pemisah tipis 2 sisi mengapit kata `"atau"` / `"or"` ala X.
 */
@Composable
fun KuyAuthOrDivider(
    modifier: Modifier = Modifier,
    text: String = LocalAppStrings.current.auth.orDivider,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        HorizontalDivider(
            modifier = Modifier.weight(1f),
            thickness = 0.8.dp,
            color = AuthDividerLineColor,
        )
        Text(
            text = text,
            color = AuthFieldLabelMuted,
            fontFamily = Poppins,
            fontWeight = FontWeight.Normal,
            fontSize = 12.sp,
            maxLines = 1,
        )
        HorizontalDivider(
            modifier = Modifier.weight(1f),
            thickness = 0.8.dp,
            color = AuthDividerLineColor,
        )
    }
}

/**
 * Tombol kembali minimalis ala X (`ArrowBack` putih bersih dengan hitbox 40.dp).
 */
@Composable
fun KuyAuthBackButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    contentDescription: String = LocalAppStrings.current.auth.authBackDesc,
) {
    Box(
        modifier = modifier
            .size(40.dp)
            .clip(CircleShape)
            .clickable(
                enabled = enabled,
                role = Role.Button,
                onClickLabel = contentDescription,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
            contentDescription = contentDescription,
            tint = if (enabled) Color.White else Color.White.copy(alpha = 0.45f),
            modifier = Modifier.size(22.dp),
        )
    }
}

// ---------------------------------------------------------------------------
// Previews (ID & EN)
// ---------------------------------------------------------------------------

@Composable
private fun AuthComponentsShowcaseContent() {
    val authStrings = LocalAppStrings.current.auth
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(HomeNavy)
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        KuyAuthBackButton(onClick = {})
        KuyAuthGoogleButton(onClick = {})
        KuyAuthOrDivider()
        KuyAuthTextField(
            value = "budi@olahragakuy.id",
            onValueChange = {},
            label = authStrings.emailLabel,
        )
        KuyAuthUsernameField(
            value = "budi_lari",
            onValueChange = {},
            label = authStrings.usernameLabel,
            supportingText = authStrings.usernameHelper,
        )
        KuyAuthTextField(
            value = "",
            onValueChange = {},
            label = authStrings.passwordLabel,
            errorText = authStrings.errorPasswordEmpty,
            trailingContent = {
                KuyPasswordVisibilityToggle(visible = false, onToggle = {})
            },
        )
        KuyAuthPrimaryButton(
            text = authStrings.loginButton,
            onClick = {},
        )
        KuyAuthOutlinedButton(
            text = authStrings.registerButton,
            onClick = {},
        )
    }
}

@Preview(name = "Komponen Auth Ala X (ID)", showBackground = true, widthDp = 393)
@Composable
private fun KuyAuthComponentsIdPreview() {
    OlahragaKuyTheme(language = AppLanguage.ID) {
        AuthComponentsShowcaseContent()
    }
}

@Preview(name = "Auth Components X-Style (EN)", showBackground = true, widthDp = 393)
@Composable
private fun KuyAuthComponentsEnPreview() {
    OlahragaKuyTheme(language = AppLanguage.EN) {
        AuthComponentsShowcaseContent()
    }
}
