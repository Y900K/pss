package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.AppliedExam
import com.example.data.DateUtil
import com.example.data.ExamPreset
import com.example.data.ExamStage
import com.example.data.OpportunityEligibilityFilter
import com.example.ui.theme.EmeraldSuccess

@Composable
fun ExamLockDialog(
    currentLockedCohortKey: String,
    onDismiss: () -> Unit,
    onLockPreset: (ExamPreset) -> Unit,
    onLockCustomExam: (AppliedExam) -> Unit
) {
    var mode by remember { mutableIntStateOf(0) } // 0 = Curated 0-1+ Yr Presets, 1 = Custom PSU Exam

    var customOrg by remember { mutableStateOf("") }
    var customPost by remember { mutableStateOf("Management Trainee / Officer (HR)") }
    var customDate by remember { mutableStateOf(DateUtil.defaultUpcomingDate(45)) }
    var customPattern by remember { mutableStateOf("100 Qs | 100 Marks | 90m | -0.25 Neg") }
    var customTarget by remember { mutableStateOf("78 / 100") }
    var customNeg by remember { mutableStateOf("0.25") }
    var customQs by remember { mutableStateOf("100") }
    var customMins by remember { mutableStateOf("90") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Lock, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.width(8.dp))
                Text("Lock Target PSU Exam", fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 460.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Locking an exam auto-syncs tailored syllabus topics, visual lessons, CBT mock blueprints, cutoff benchmarks & your 8 AM schedule. (Full-time 0–1+ yr roles only — zero internships/apprenticeships.)",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = mode == 0,
                        onClick = { mode = 0 },
                        label = { Text("PSU Presets") },
                        modifier = Modifier.testTag("exam_lock_tab_presets")
                    )
                    FilterChip(
                        selected = mode == 1,
                        onClick = { mode = 1 },
                        label = { Text("Custom PSU Exam") },
                        modifier = Modifier.testTag("exam_lock_tab_custom")
                    )
                }

                if (mode == 0) {
                    OpportunityEligibilityFilter.examLockPresets.forEach { preset ->
                        val isLocked = preset.cohortKey.equals(currentLockedCohortKey, ignoreCase = true)
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isLocked) {
                                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
                                } else {
                                    MaterialTheme.colorScheme.surfaceContainerLow
                                }
                            )
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = preset.organization,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.weight(1f)
                                    )
                                    if (isLocked) {
                                        Icon(
                                            Icons.Filled.CheckCircle,
                                            contentDescription = "Currently locked",
                                            tint = EmeraldSuccess,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = preset.postTitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    text = "${preset.experienceBand} • ${preset.patternSummary}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(Modifier.height(4.dp))
                                if (isLocked) {
                                    OutlinedButton(
                                        onClick = {
                                            onLockPreset(preset)
                                            onDismiss()
                                        },
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text("Re-Sync Locked Ecosystem")
                                    }
                                } else {
                                    Button(
                                        onClick = {
                                            onLockPreset(preset)
                                            onDismiss()
                                        },
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Icon(Icons.Filled.Lock, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("Lock & Auto-Sync Everything")
                                    }
                                }
                            }
                        }
                    }
                } else {
                    OutlinedTextField(
                        value = customOrg,
                        onValueChange = { customOrg = it },
                        label = { Text("PSU / Organization (e.g. ONGC, IOCL, BHEL, FCI)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("custom_lock_org_input")
                    )
                    OutlinedTextField(
                        value = customPost,
                        onValueChange = { customPost = it },
                        label = { Text("Post Title (Full-Time Regular Role)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = customDate,
                        onValueChange = { customDate = it },
                        label = { Text("Target Exam Date (YYYY-MM-DD)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = customPattern,
                        onValueChange = { customPattern = it },
                        label = { Text("Exam Pattern Summary") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = customQs,
                            onValueChange = { customQs = it.filter { ch -> ch.isDigit() } },
                            label = { Text("Total Qs") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = customMins,
                            onValueChange = { customMins = it.filter { ch -> ch.isDigit() } },
                            label = { Text("Mins") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = customNeg,
                            onValueChange = { customNeg = it },
                            label = { Text("Neg Mark") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    OutlinedTextField(
                        value = customTarget,
                        onValueChange = { customTarget = it },
                        label = { Text("Target Merit Score (e.g. 82 / 100)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        },
        confirmButton = {
            if (mode == 1) {
                Button(
                    onClick = {
                        if (customOrg.isNotBlank()) {
                            onLockCustomExam(
                                AppliedExam(
                                    organization = customOrg.trim(),
                                    postTitle = customPost.trim().ifBlank { "HR Officer / Management Trainee" },
                                    examDate = customDate.trim(),
                                    stage = ExamStage.APPLIED.code,
                                    patternSummary = customPattern.trim(),
                                    targetScore = customTarget.trim(),
                                    negativeMarking = customNeg.toDoubleOrNull()?.coerceIn(0.0, 1.0) ?: 0.25,
                                    totalQuestions = customQs.toIntOrNull()?.coerceIn(10, 250) ?: 100,
                                    durationMinutes = customMins.toIntOrNull()?.coerceIn(15, 240) ?: 90,
                                    cohortKey = DateUtil.slugify("${customOrg}_${customPost}").uppercase(),
                                    locked = true,
                                    notes = "Custom locked PSU exam (full-time 0–1+ yr target)."
                                )
                            )
                            onDismiss()
                        }
                    },
                    enabled = customOrg.isNotBlank(),
                    modifier = Modifier.testTag("confirm_custom_exam_lock_btn")
                ) {
                    Text("Lock & Sync Exam")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
        }
    )
}
