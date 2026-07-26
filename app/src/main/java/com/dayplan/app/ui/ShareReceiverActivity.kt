package com.dayplan.app.ui

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.dayplan.app.R
import com.dayplan.app.data.entity.Attachment
import com.dayplan.app.data.entity.Task
import com.dayplan.app.data.repository.AttachmentRepository
import com.dayplan.app.data.repository.TaskRepository
import com.dayplan.app.ui.theme.DayPlanTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Handles incoming share intents (text, URLs, images) and creates tasks from shared content.
 */
@AndroidEntryPoint
class ShareReceiverActivity : ComponentActivity() {

    @Inject
    lateinit var taskRepository: TaskRepository

    @Inject
    lateinit var attachmentRepository: AttachmentRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val sharedData = parseShareIntent(intent)

        setContent {
            DayPlanTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    ShareReceiverScreen(
                        sharedData = sharedData,
                        onSave = { title, description, attachments ->
                            saveSharedContent(title, description, attachments)
                        },
                        onDismiss = { finish() }
                    )
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        // Handle new share intent while activity is already open
        val sharedData = parseShareIntent(intent)
        setContent {
            DayPlanTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    ShareReceiverScreen(
                        sharedData = sharedData,
                        onSave = { title, description, attachments ->
                            saveSharedContent(title, description, attachments)
                        },
                        onDismiss = { finish() }
                    )
                }
            }
        }
    }

    private fun parseShareIntent(intent: Intent): SharedData {
        val action = intent.action
        val type = intent.type

        if (action != Intent.ACTION_SEND || type == null) {
            return SharedData()
        }

        var text = ""
        var title = ""
        var imageUris = mutableListOf<Uri>()

        when {
            type.startsWith("text/") -> {
                val sharedText = intent.getStringExtra(Intent.EXTRA_TEXT) ?: ""
                // Try to extract title from subject
                val subject = intent.getStringExtra(Intent.EXTRA_SUBJECT)
                if (!subject.isNullOrBlank()) {
                    title = subject
                }
                text = sharedText
            }
            type.startsWith("image/") -> {
                val uri = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
                    intent.getParcelableExtra(Intent.EXTRA_STREAM, Uri::class.java)
                } else {
                    @Suppress("DEPRECATION")
                    intent.getParcelableExtra(Intent.EXTRA_STREAM)
                }
                uri?.let { imageUris.add(it) }
                title = intent.getStringExtra(Intent.EXTRA_SUBJECT) ?: ""
            }
        }

        // Extract URL from text
        val urlRegex = Regex("https?://[^\\s]+")
        val urls = urlRegex.findAll(text).map { it.value }.toList()
        val urlPart = urls.joinToString("\n")
        val textPart = text.replace(urlRegex, "").trim()

        if (title.isBlank() && textPart.isNotBlank()) {
            // Use first line as title
            val lines = textPart.lines()
            title = lines.first().take(100)
            if (lines.size > 1) {
                text = lines.drop(1).joinToString("\n").trim()
            } else {
                text = ""
            }
        }

        // Append URLs to description
        val description = buildString {
            if (text.isNotBlank()) {
                append(text)
            }
            if (urlPart.isNotBlank()) {
                if (isNotBlank()) append("\n\n")
                append(urlPart)
            }
        }

        return SharedData(
            title = title,
            description = description,
            imageUris = imageUris
        )
    }

    private fun saveSharedContent(title: String, description: String, attachments: List<AttachmentInfo>) {
        val scope = kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.IO)
        scope.launch {
            val task = Task(
                title = title.ifBlank { getString(R.string.shared_task_default_title) },
                description = description
            )
            val taskId = taskRepository.insertTask(task)

            if (taskId > 0) {
                // Store each shared image as an attachment
                attachments.forEach { att ->
                    attachmentRepository.insertAttachment(
                        Attachment(
                            taskId = taskId,
                            fileName = att.fileName,
                            mimeType = att.mimeType,
                            uri = att.uri,
                            fileSize = att.fileSize
                        )
                    )
                }
            }

            runOnUiThread { finish() }
        }
    }
}

data class SharedData(
    val title: String = "",
    val description: String = "",
    val imageUris: List<Uri> = emptyList()
)

data class AttachmentInfo(
    val fileName: String,
    val mimeType: String,
    val uri: String,
    val fileSize: Long
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ShareReceiverScreen(
    sharedData: SharedData,
    onSave: (String, String, List<AttachmentInfo>) -> Unit,
    onDismiss: () -> Unit
) {
    var title by remember { mutableStateOf(sharedData.title) }
    var description by remember { mutableStateOf(sharedData.description) }
    var showEmptyTitleDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.share_receiver_title)) },
                navigationIcon = {
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = stringResource(R.string.action_cancel))
                    }
                },
                actions = {
                    IconButton(onClick = {
                        if (title.isBlank()) {
                            showEmptyTitleDialog = true
                        } else {
                            // Build attachment info from image URIs
                            val attachments = sharedData.imageUris.map { uri ->
                                AttachmentInfo(
                                    fileName = uri.lastPathSegment ?: "shared_image",
                                    mimeType = "image/*",
                                    uri = uri.toString(),
                                    fileSize = 0L
                                )
                            }
                            onSave(title, description, attachments)
                        }
                    }) {
                        Icon(Icons.Default.Save, contentDescription = stringResource(R.string.action_save))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text(stringResource(R.string.title_label)) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text(stringResource(R.string.description_label)) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp),
                maxLines = 10
            )

            if (sharedData.imageUris.isNotEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                    )
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = stringResource(R.string.shared_attachments_count, sharedData.imageUris.size),
                            style = MaterialTheme.typography.titleSmall
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        sharedData.imageUris.forEach { uri ->
                            Text(
                                text = uri.lastPathSegment ?: "image",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }

    if (showEmptyTitleDialog) {
        AlertDialog(
            onDismissRequest = { showEmptyTitleDialog = false },
            title = { Text(stringResource(R.string.share_empty_title)) },
            text = { Text(stringResource(R.string.share_empty_title_message)) },
            confirmButton = {
                TextButton(onClick = {
                    showEmptyTitleDialog = false
                    title = "Shared: ${description.take(50)}"
                    val attachments = sharedData.imageUris.map { uri ->
                        AttachmentInfo(
                            fileName = uri.lastPathSegment ?: "shared_image",
                            mimeType = "image/*",
                            uri = uri.toString(),
                            fileSize = 0L
                        )
                    }
                    onSave(title, description, attachments)
                }) {
                    Text(stringResource(R.string.action_ok))
                }
            },
            dismissButton = {
                TextButton(onClick = { showEmptyTitleDialog = false }) {
                    Text(stringResource(R.string.action_cancel))
                }
            }
        )
    }
}
