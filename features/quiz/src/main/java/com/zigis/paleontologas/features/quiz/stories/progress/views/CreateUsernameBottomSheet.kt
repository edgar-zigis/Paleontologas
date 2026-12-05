package com.zigis.paleontologas.features.quiz.stories.progress.views

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenu
import androidx.compose.material3.ExposedDropdownMenuAnchorType.Companion.PrimaryNotEditable
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.ModalBottomSheetProperties
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.zigis.paleontologas.core.extensions.activeLocale
import com.zigis.paleontologas.core.extensions.getString
import com.zigis.paleontologas.core.extensions.rememberDebouncedClick
import com.zigis.paleontologas.core.ui.theme.ApplicationTheme
import com.zigis.paleontologas.core.ui.theme.ThemeColors
import com.zigis.paleontologas.features.quiz.R
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateUsernameBottomSheet(
    isLoading: Boolean,
    errorDescription: String?,
    allCountries: List<Locale>,
    onSetUsername: (username: String, countryCode: String) -> Unit
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(
        skipPartiallyExpanded = true,
        confirmValueChange = { newValue ->
            newValue != SheetValue.Hidden
        }
    )

    ModalBottomSheet(
        onDismissRequest = {},
        sheetState = sheetState,
        properties = ModalBottomSheetProperties(
            shouldDismissOnBackPress = false
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    color = Color.Gray,
                    strokeWidth = 4.dp,
                    modifier = Modifier
                        .size(48.dp)
                        .padding(vertical = 16.dp)
                )
                Spacer(modifier = Modifier.height(30.dp))
            } else {
                Text(
                    text = stringResource(R.string.leaderboard_modal_claim_username_title),
                    style = ApplicationTheme.typography.headline1,
                    color = ApplicationTheme.colors.contentText
                )

                Text(
                    text = stringResource(R.string.leaderboard_modal_claim_username_description),
                    style = ApplicationTheme.typography.caption1,
                    color = ApplicationTheme.colors.contentText.copy(alpha = 0.7f),
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                )

                var usernameText by remember { mutableStateOf("") }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 10.dp),
                    contentAlignment = Alignment.CenterEnd
                ) {
                    OutlinedTextField(
                        value = usernameText,
                        onValueChange = {
                            val newText = if (it.length <= 15) it else it.take(15)
                            usernameText = newText
                        },
                        placeholder = {
                            Text(
                                text = stringResource(R.string.leaderboard_modal_claim_username_textfield_placeholder),
                                color = Color.Gray.copy(alpha = 0.6f),
                                style = ApplicationTheme.typography.content
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(60.dp)
                            .background(Color.Gray.copy(alpha = 0.2f), shape = RoundedCornerShape(12.dp)),
                        textStyle = ApplicationTheme.typography.content.copy(color = ApplicationTheme.colors.contentText),
                        colors = OutlinedTextFieldDefaults.colors(
                            unfocusedBorderColor = Color.Transparent,
                            focusedBorderColor = Color.Transparent,
                            cursorColor = ApplicationTheme.colors.contentText
                        ),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions.Default.copy(capitalization = KeyboardCapitalization.Words)
                    )

                    if (usernameText.isNotEmpty()) {
                        IconButton(
                            onClick = { usernameText = "" },
                            modifier = Modifier.padding(end = 8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Clear",
                                tint = ApplicationTheme.colors.contentText
                            )
                        }
                    }
                }

                if (!errorDescription.isNullOrEmpty()) {
                    Text(
                        text = context.getString(errorDescription),
                        style = ApplicationTheme.typography.caption2,
                        color = ThemeColors.Failure,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .padding(horizontal = 20.dp)
                            .padding(bottom = 10.dp)
                    )
                }

                var selectedCountryCode by remember {
                    mutableStateOf(Locale.getDefault().country.ifEmpty { "US" })
                }

                var expanded by remember { mutableStateOf(false) }

                ExposedDropdownMenuBox(
                    expanded = expanded,
                    onExpandedChange = { expanded = !expanded },
                    modifier = Modifier
                        .padding(horizontal = 20.dp)
                        .padding(bottom = 10.dp)
                ) {
                    val locale = Locale.Builder().setRegion(selectedCountryCode).build()
                    val localizedRegionName = locale.getDisplayCountry(context.activeLocale())

                    OutlinedTextField(
                        readOnly = true,
                        value = localizedRegionName,
                        textStyle = ApplicationTheme.typography.content,
                        onValueChange = {},
                        label = { Text("") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(type = PrimaryNotEditable)
                            .background(Color.Gray.copy(alpha = 0.2f), shape = RoundedCornerShape(8.dp))
                            .clickable { expanded = true },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
                        colors = OutlinedTextFieldDefaults.colors(
                            unfocusedBorderColor = Color.Transparent,
                            focusedBorderColor = Color.Transparent,
                            cursorColor = ApplicationTheme.colors.contentText
                        ),
                        shape = RoundedCornerShape(8.dp)
                    )

                    ExposedDropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false },
                    ) {
                        allCountries.forEach { region ->
                            val locale = Locale.Builder().setRegion(region.country).build()
                            val localizedRegionName = locale.getDisplayCountry(context.activeLocale())

                            DropdownMenuItem(
                                text = {
                                    Text(
                                        localizedRegionName,
                                        color = ApplicationTheme.colors.contentText,
                                        style = ApplicationTheme.typography.content
                                    )
                                },
                                onClick = {
                                    selectedCountryCode = region.country
                                    expanded = false
                                }
                            )
                        }
                    }
                }

                val debouncedClick = rememberDebouncedClick()

                ElevatedButton(
                    modifier = Modifier
                        .width(200.dp)
                        .padding(bottom = 14.dp)
                        .align(Alignment.CenterHorizontally),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ApplicationTheme.colors.backgroundPrimary,
                        contentColor = ApplicationTheme.colors.contentBackground
                    ),
                    onClick = {
                        debouncedClick {
                            onSetUsername(usernameText, selectedCountryCode)
                        }
                    }
                ) {
                    Text(stringResource(id = R.string.continue_further))
                }
            }
        }
    }
}
