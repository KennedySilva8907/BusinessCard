package com.example.businesscard

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.businesscard.ui.theme.BusinessCardTheme
import com.example.businesscard.ui.theme.LogoInitials
import com.example.businesscard.ui.theme.QrCardBackground

private const val BannerHeight = 180
private const val ProfilePhotoSize = 110
private const val ProfilePhotoOverlap = 55

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            BusinessCardTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    BusinessCardApp()
                }
            }
        }
    }
}

private fun startIntentOrShowError(
    context: Context,
    intent: Intent,
    errorMessage: String
) {
    try {
        context.startActivity(intent)
    } catch (exception: ActivityNotFoundException) {
        Toast.makeText(context, errorMessage, Toast.LENGTH_SHORT).show()
    }
}

private fun openUrl(context: Context, url: String, errorMessage: String) {
    startIntentOrShowError(
        context = context,
        intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://$url")),
        errorMessage = errorMessage
    )
}

@Composable
fun BusinessCardApp() {
    var showQrCode by remember { mutableStateOf(false) }
    var showCurriculum by remember { mutableStateOf(false) }
    var showProfilePhoto by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val noAppAvailable = stringResource(R.string.no_app_available)
    val email = stringResource(R.string.email)
    val linkedInUrl = stringResource(R.string.linkedin_url)
    val gitHubUrl = stringResource(R.string.github_url)
    val portfolioUrl = stringResource(R.string.portfolio_url)

    val vCard = buildVCard(
        fullName = stringResource(R.string.full_name),
        role = stringResource(R.string.title),
        email = email,
        linkedInUrl = linkedInUrl,
        portfolioUrl = portfolioUrl
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
    ) {
        BannerWithProfilePhoto(onPhotoClick = { showProfilePhoto = true })
        Spacer(modifier = Modifier.height(16.dp))
        NameRoleAndBio()
        Spacer(modifier = Modifier.height(24.dp))
        SocialButtonRow(
            onEmailClick = {
                startIntentOrShowError(
                    context = context,
                    intent = Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:$email")),
                    errorMessage = noAppAvailable
                )
            },
            onLinkedInClick = { openUrl(context, linkedInUrl, noAppAvailable) },
            onGitHubClick = { openUrl(context, gitHubUrl, noAppAvailable) },
            onPortfolioClick = { openUrl(context, portfolioUrl, noAppAvailable) },
            emailDescription = stringResource(R.string.action_send_email, email)
        )
        Spacer(modifier = Modifier.height(28.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Button(
                onClick = { showQrCode = true },
                modifier = Modifier.weight(1f)
            ) {
                Text(text = stringResource(R.string.save_contact))
            }
            SecondaryButton(
                text = stringResource(R.string.share_contact),
                onClick = {
                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, vCard)
                    }
                    startIntentOrShowError(
                        context = context,
                        intent = Intent.createChooser(shareIntent, null),
                        errorMessage = noAppAvailable
                    )
                }
            )
        }
        Spacer(modifier = Modifier.height(28.dp))
        ActionCard(
            text = stringResource(R.string.view_cv),
            icon = Icons.Default.Description,
            actionDescription = stringResource(R.string.action_open_cv),
            onClick = { showCurriculum = true }
        )
        Spacer(modifier = Modifier.height(12.dp))
        ActionCard(
            text = stringResource(R.string.my_projects),
            icon = Icons.Default.OpenInNew,
            actionDescription = stringResource(R.string.action_open_portfolio),
            onClick = { openUrl(context, portfolioUrl, noAppAvailable) }
        )
        Spacer(modifier = Modifier.height(32.dp))
    }

    if (showQrCode) {
        QrCodeDialog(vCard = vCard, onDismiss = { showQrCode = false })
    }

    if (showCurriculum) {
        CurriculumDialog(onDismiss = { showCurriculum = false })
    }

    if (showProfilePhoto) {
        ProfilePhotoDialog(onDismiss = { showProfilePhoto = false })
    }
}

@Composable
fun ProfilePhotoDialog(onDismiss: () -> Unit) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier.padding(24.dp)
        ) {
            Box {
                Image(
                    painter = painterResource(R.drawable.profile_photo),
                    contentDescription = stringResource(R.string.profile_photo),
                    contentScale = ContentScale.FillWidth,
                    modifier = Modifier.fillMaxWidth()
                )
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(12.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surface)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = stringResource(R.string.close_photo),
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

@Composable
fun BannerWithProfilePhoto(onPhotoClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxWidth()) {
        Image(
            painter = painterResource(R.drawable.banner),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            alignment = Alignment.CenterStart,
            modifier = Modifier
                .fillMaxWidth()
                .height(BannerHeight.dp)
        )
        ProfilePhoto(
            onClick = onPhotoClick,
            modifier = Modifier.padding(
                start = 24.dp,
                top = (BannerHeight - ProfilePhotoOverlap).dp
            )
        )
    }
}

@Composable
fun ProfilePhoto(onClick: () -> Unit, modifier: Modifier = Modifier) {
    val ringColor = MaterialTheme.colorScheme.background

    Box(modifier = modifier.size(ProfilePhotoSize.dp)) {
        Image(
            painter = painterResource(R.drawable.profile_photo),
            contentDescription = stringResource(R.string.action_open_photo),
            contentScale = ContentScale.Crop,
            alignment = Alignment.TopCenter,
            modifier = Modifier
                .fillMaxSize()
                .clip(CircleShape)
                .clickable(onClick = onClick)
                .border(4.dp, ringColor, CircleShape)
        )
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .size(34.dp)
                .clip(CircleShape)
                .border(3.dp, ringColor, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(R.drawable.logo_ks),
                contentDescription = null,
                modifier = Modifier.fillMaxSize()
            )
            Text(
                text = stringResource(R.string.logo_initials),
                color = LogoInitials,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun NameRoleAndBio(modifier: Modifier = Modifier) {
    Column(modifier = modifier.padding(horizontal = 24.dp)) {
        Text(
            text = stringResource(R.string.full_name),
            color = MaterialTheme.colorScheme.onBackground,
            fontSize = 30.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = stringResource(R.string.title),
            color = MaterialTheme.colorScheme.primary,
            fontSize = 16.sp
        )
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = stringResource(R.string.bio),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 15.sp
        )
    }
}

@Composable
fun SocialButtonRow(
    onEmailClick: () -> Unit,
    onLinkedInClick: () -> Unit,
    onGitHubClick: () -> Unit,
    onPortfolioClick: () -> Unit,
    emailDescription: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center
    ) {
        SocialButton(
            icon = rememberVectorPainter(Icons.Default.Email),
            actionDescription = emailDescription,
            onClick = onEmailClick
        )
        Spacer(modifier = Modifier.size(16.dp))
        SocialButton(
            icon = painterResource(R.drawable.ic_linkedin),
            actionDescription = stringResource(R.string.action_open_linkedin),
            onClick = onLinkedInClick
        )
        Spacer(modifier = Modifier.size(16.dp))
        SocialButton(
            icon = painterResource(R.drawable.ic_github),
            actionDescription = stringResource(R.string.action_open_github),
            onClick = onGitHubClick
        )
        Spacer(modifier = Modifier.size(16.dp))
        SocialButton(
            icon = rememberVectorPainter(Icons.Default.Language),
            actionDescription = stringResource(R.string.action_open_portfolio),
            onClick = onPortfolioClick
        )
    }
}

@Composable
fun SocialButton(
    icon: Painter,
    actionDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(52.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surface)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            painter = icon,
            contentDescription = actionDescription,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(24.dp)
        )
    }
}

@Composable
fun ActionCard(
    text: String,
    icon: ImageVector,
    actionDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surface)
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 18.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = text,
            color = MaterialTheme.colorScheme.onSurface,
            fontSize = 16.sp
        )
        Icon(
            imageVector = icon,
            contentDescription = actionDescription,
            tint = MaterialTheme.colorScheme.primary
        )
    }
}

@Composable
fun SecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier,
        colors = ButtonDefaults.outlinedButtonColors(
            contentColor = MaterialTheme.colorScheme.onSurface
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface)
    ) {
        Text(text = text)
    }
}

@Composable
fun QrCodeDialog(vCard: String, onDismiss: () -> Unit) {
    val qrCode = remember(vCard) { generateQrCode(vCard, 640) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = QrCardBackground
        ) {
            Image(
                bitmap = qrCode,
                contentDescription = stringResource(R.string.qr_code_description),
                modifier = Modifier
                    .size(280.dp)
                    .padding(20.dp)
            )
        }
    }
}

@Composable
fun CurriculumDialog(onDismiss: () -> Unit) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            Image(
                painter = painterResource(R.drawable.cv_page_1),
                contentDescription = stringResource(R.string.cv_page),
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxSize()
                    .safeDrawingPadding()
                    .padding(16.dp)
            )
            IconButton(
                onClick = onDismiss,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .safeDrawingPadding()
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = stringResource(R.string.close_cv),
                    tint = MaterialTheme.colorScheme.onBackground
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun BusinessCardAppLightPreview() {
    BusinessCardTheme {
        BusinessCardApp()
    }
}

@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun BusinessCardAppDarkPreview() {
    BusinessCardTheme {
        BusinessCardApp()
    }
}
