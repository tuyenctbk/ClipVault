package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.ClipItem
import com.example.ui.theme.AmberPin
import com.example.ui.theme.CardBackground
import com.example.ui.theme.CardBorder
import com.example.ui.theme.CoralRed
import com.example.ui.theme.ButtonContentColor
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.OledBlack
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.util.ClipCategory
import com.example.util.ClipClassifier

@Composable
fun SnippetEditorDialog(
    initialClip: ClipItem? = null,
    onSave: (content: String, label: String, category: String, isPinned: Boolean, isSensitive: Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    var content by remember { mutableStateOf(initialClip?.content ?: "") }
    var label by remember { mutableStateOf(initialClip?.label ?: "") }
    var isPinned by remember { mutableStateOf(initialClip?.isPinned ?: false) }
    var isSensitive by remember { mutableStateOf(initialClip?.isSensitive ?: false) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = CardBackground,
            border = androidx.compose.foundation.BorderStroke(1.dp, CardBorder),
            modifier = Modifier.padding(8.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (initialClip == null) "New Snippet" else "Edit Snippet",
                        color = TextPrimary,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close",
                            tint = TextSecondary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Label / Title Field
                OutlinedTextField(
                    value = label,
                    onValueChange = { label = it },
                    label = { Text("Title / Label (Optional)", color = TextSecondary) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ElectricCyan,
                        unfocusedBorderColor = CardBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedContainerColor = OledBlack,
                        unfocusedContainerColor = OledBlack
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("snippet_title_input")
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Snippet Content Text Area
                OutlinedTextField(
                    value = content,
                    onValueChange = { content = it },
                    label = { Text("Snippet Text / Content", color = TextSecondary) },
                    minLines = 4,
                    maxLines = 8,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ElectricCyan,
                        unfocusedBorderColor = CardBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedContainerColor = OledBlack,
                        unfocusedContainerColor = OledBlack
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("snippet_content_input")
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Checkboxes for Pinned & Sensitive
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(
                            checked = isPinned,
                            onCheckedChange = { isPinned = it },
                            colors = CheckboxDefaults.colors(
                                checkedColor = AmberPin,
                                uncheckedColor = TextSecondary
                            )
                        )
                        Text("Pin to Vault", color = TextPrimary, fontSize = 13.sp)
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(
                            checked = isSensitive,
                            onCheckedChange = { isSensitive = it },
                            colors = CheckboxDefaults.colors(
                                checkedColor = CoralRed,
                                uncheckedColor = TextSecondary
                            )
                        )
                        Text("Sensitive", color = TextPrimary, fontSize = 13.sp)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = {
                        if (content.isNotBlank()) {
                            val autoCat = ClipClassifier.classify(content).name
                            onSave(content, label, autoCat, isPinned, isSensitive)
                            onDismiss()
                        }
                    },
                    enabled = content.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ElectricCyan,
                        contentColor = ButtonContentColor
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("save_snippet_dialog_button"),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Save Snippet to Vault", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
