package com.example.olahragakuy.pages.profile.user

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage
import com.example.olahragakuy.ui.i18n.AppLanguage
import com.example.olahragakuy.ui.i18n.LocalAppStrings
import com.example.olahragakuy.ui.i18n.profile
import com.example.olahragakuy.ui.theme.OlahragaKuyTheme

@Composable
internal fun ProfileAvatar(
    size: Dp,
    photoUrl: String? = null,
) {
    val profilePhotoDesc = LocalAppStrings.current.profile.profilePhotoDesc
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(BlueTab),
        contentAlignment = Alignment.Center,
    ) {
        if (!photoUrl.isNullOrBlank()) {
            SubcomposeAsyncImage(
                model = photoUrl,
                contentDescription = profilePhotoDesc,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
                error = {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = profilePhotoDesc,
                            tint = TextWhite,
                            modifier = Modifier.size(size * 0.58f),
                        )
                    }
                },
            )
        } else {
            Icon(
                imageVector = Icons.Default.Person,
                contentDescription = profilePhotoDesc,
                tint = TextWhite,
                modifier = Modifier.size(size * 0.58f),
            )
        }
    }
}

@Preview(name = "Avatar Profil (ID)", showBackground = true, backgroundColor = 0xFF0A1D3D)
@Composable
private fun ProfileAvatarPreview() {
    OlahragaKuyTheme(language = AppLanguage.ID) {
        ProfileAvatar(size = 80.dp)
    }
}

@Preview(name = "Profile Avatar (EN)", showBackground = true, backgroundColor = 0xFF0A1D3D)
@Composable
private fun ProfileAvatarEnPreview() {
    OlahragaKuyTheme(language = AppLanguage.EN) {
        ProfileAvatar(size = 80.dp)
    }
}
