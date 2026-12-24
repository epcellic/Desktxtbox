package com.textwidget.maker.ui

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.AddToHomeScreen
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.FormatAlignLeft
import androidx.compose.material.icons.automirrored.rounded.FormatAlignRight
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FontDownload
import androidx.compose.material.icons.rounded.FormatAlignCenter
import androidx.compose.material.icons.rounded.FormatBold
import androidx.compose.material.icons.rounded.FormatItalic
import androidx.compose.material.icons.rounded.FormatStrikethrough
import androidx.compose.material.icons.rounded.FormatUnderlined
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material.icons.rounded.VerticalAlignBottom
import androidx.compose.material.icons.rounded.VerticalAlignCenter
import androidx.compose.material.icons.rounded.VerticalAlignTop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MultiChoiceSegmentedButtonRow
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.textwidget.maker.data.HorizontalAlign
import com.textwidget.maker.data.ScannedFont
import com.textwidget.maker.data.SystemFontScanner
import com.textwidget.maker.data.VerticalAlign
import com.textwidget.maker.data.WidgetConfig
import com.textwidget.maker.ui.components.BackgroundColorPresets
import com.textwidget.maker.ui.components.ColorSwatchRow
import com.textwidget.maker.ui.components.HighlightColorPresets
import com.textwidget.maker.ui.components.TextColorPresets
import com.textwidget.maker.ui.components.TutorialDialog
import com.textwidget.maker.ui.components.WidgetPreviewSurface
import com.textwidget.maker.ui.i18n.AppLanguage
import com.textwidget.maker.ui.i18n.LocalAppStrings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.roundToInt

@Composable
fun WidgetMakerScreen(
    configs: List<WidgetConfig>,
    bindingCounts: Map<String, Int>,
    editingConfig: WidgetConfig?,
    isConfigureMode: Boolean,
    currentLanguage: AppLanguage,
    onSelectLanguage: (AppLanguage) -> Unit,
    onCreateNew: () -> Unit,
    onOpenEditor: (WidgetConfig) -> Unit,
    onCloseEditor: () -> Unit,
    onSaveConfig: (WidgetConfig, Boolean) -> Unit,
    onDeleteConfig: (WidgetConfig) -> Unit,
    onPinToDesktop: (WidgetConfig) -> Unit,
    onImportFont: (Uri) -> Pair<String, String>?,
    onSelectForConfigure: (WidgetConfig) -> Unit
) {
    var scannedFonts by remember { mutableStateOf<List<ScannedFont>>(emptyList()) }
    var fontsLoaded by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        scannedFonts = withContext(Dispatchers.IO) {
            SystemFontScanner.scanSystemFonts()
        }
        fontsLoaded = true
    }

    AnimatedContent(
        targetState = editingConfig,
        transitionSpec = {
            if (targetState != null) {
                (slideInHorizontally { it / 5 } + fadeIn()) togetherWith fadeOut()
            } else {
                fadeIn() togetherWith (slideOutHorizontally { it / 5 } + fadeOut())
            }
        },
        label = "SinglePageContentTransition"
    ) { activeEdit ->
        if (activeEdit == null) {
            WidgetListContent(
                configs = configs,
                bindingCounts = bindingCounts,
                isConfigureMode = isConfigureMode,
                currentLanguage = currentLanguage,
                onSelectLanguage = onSelectLanguage,
                onCreateNew = onCreateNew,
                onOpenEditor = onOpenEditor,
                onDeleteConfig = onDeleteConfig,
                onPinToDesktop = onPinToDesktop,
                onSelectForConfigure = onSelectForConfigure
            )
        } else {
            WidgetEditorContent(
                initialConfig = activeEdit,
                scannedFonts = scannedFonts,
                fontsLoaded = fontsLoaded,
                isConfigureMode = isConfigureMode,
                onBack = onCloseEditor,
                onSave = { updated -> onSaveConfig(updated, false) },
                onSaveAndPin = { updated -> onSaveConfig(updated, true) },
                onImportFont = onImportFont
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun WidgetListContent(
    configs: List<WidgetConfig>,
    bindingCounts: Map<String, Int>,
    isConfigureMode: Boolean,
    currentLanguage: AppLanguage,
    onSelectLanguage: (AppLanguage) -> Unit,
    onCreateNew: () -> Unit,
    onOpenEditor: (WidgetConfig) -> Unit,
    onDeleteConfig: (WidgetConfig) -> Unit,
    onPinToDesktop: (WidgetConfig) -> Unit,
    onSelectForConfigure: (WidgetConfig) -> Unit
) {
    val strings = LocalAppStrings.current
    var pendingDelete by remember { mutableStateOf<WidgetConfig?>(null) }
    var showTutorial by remember { mutableStateOf(false) }
    var showLanguageMenu by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = if (isConfigureMode) strings.configureTitle else strings.appTitle,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                actions = {
                    IconButton(onClick = { showTutorial = true }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.HelpOutline,
                            contentDescription = strings.helpCd
                        )
                    }
                    Box {
                        IconButton(
                            onClick = { showLanguageMenu = true },
                            modifier = Modifier.semantics {
                                contentDescription = strings.languageCd
                            }
                        ) {
                            Text(
                                text = "A",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        DropdownMenu(
                            expanded = showLanguageMenu,
                            onDismissRequest = { showLanguageMenu = false },
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            AppLanguage.entries.forEach { lang ->
                                val selected = lang == currentLanguage
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = lang.nativeLabel,
                                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                            color = if (selected) {
                                                MaterialTheme.colorScheme.primary
                                            } else {
                                                MaterialTheme.colorScheme.onSurface
                                            }
                                        )
                                    },
                                    trailingIcon = if (selected) {
                                        {
                                            Icon(
                                                imageVector = Icons.Rounded.Check,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    } else null,
                                    onClick = {
                                        showLanguageMenu = false
                                        onSelectLanguage(lang)
                                    }
                                )
                            }
                        }
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onCreateNew,
                icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
                text = { Text(strings.newWidgetFab) },
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
    ) { innerPadding ->
        if (configs.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(28.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                        modifier = Modifier.size(84.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.TextFields,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(40.dp)
                            )
                        }
                    }
                    Text(
                        text = strings.emptyTitle,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = strings.emptySubtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                if (isConfigureMode) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = strings.configureBanner,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(14.dp)
                            )
                        }
                    }
                }

                items(configs, key = { it.id }) { item ->
                    val pinCount = bindingCounts[item.id] ?: 0
                    WidgetListItemCard(
                        config = item,
                        pinCount = pinCount,
                        isConfigureMode = isConfigureMode,
                        onClickNameOrCard = {
                            if (isConfigureMode) onSelectForConfigure(item) else onOpenEditor(item)
                        },
                        onEdit = { onOpenEditor(item) },
                        onPin = { onPinToDesktop(item) },
                        onDelete = { pendingDelete = item }
                    )
                }
            }
        }
    }

    if (showTutorial) {
        TutorialDialog(onDismiss = { showTutorial = false })
    }

    pendingDelete?.let { target ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text(strings.deleteDialogTitle) },
            text = { Text(strings.deleteDialogMessage(target.name)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteConfig(target)
                        pendingDelete = null
                    }
                ) {
                    Text(strings.deleteConfirm, color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) {
                    Text(strings.cancel)
                }
            }
        )
    }
}

@Composable
private fun WidgetListItemCard(
    config: WidgetConfig,
    pinCount: Int,
    isConfigureMode: Boolean,
    onClickNameOrCard: () -> Unit,
    onEdit: () -> Unit,
    onPin: () -> Unit,
    onDelete: () -> Unit
) {
    val strings = LocalAppStrings.current
    val systemDark = isSystemInDarkTheme()

    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClickNameOrCard)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = config.name.ifBlank { strings.unnamedWidget },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (pinCount > 0) {
                        Surface(
                            shape = RoundedCornerShape(100),
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Text(
                                text = strings.desktopBadge(pinCount),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                }

                if (isConfigureMode) {
                    IconButton(onClick = onEdit) {
                        Icon(Icons.Rounded.Edit, contentDescription = strings.editCd)
                    }
                } else {
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        FilledTonalIconButton(onClick = onPin) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.AddToHomeScreen,
                                contentDescription = strings.pinToDesktop,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        IconButton(onClick = onDelete) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = strings.deleteCd,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            WidgetPreviewSurface(
                config = config,
                isDarkTransparent = systemDark,
                height = 104.dp
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun WidgetEditorContent(
    initialConfig: WidgetConfig,
    scannedFonts: List<ScannedFont>,
    fontsLoaded: Boolean,
    isConfigureMode: Boolean,
    onBack: () -> Unit,
    onSave: (WidgetConfig) -> Unit,
    onSaveAndPin: (WidgetConfig) -> Unit,
    onImportFont: (Uri) -> Pair<String, String>?
) {
    val context = LocalContext.current
    val strings = LocalAppStrings.current
    val systemDark = isSystemInDarkTheme()
    var draft by remember(initialConfig.id) { mutableStateOf(initialConfig) }
    var isDarkPreview by remember { mutableStateOf(systemDark) }

    val fontPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            val imported = onImportFont(uri)
            if (imported != null) {
                draft = draft.copy(
                    fontPath = imported.first,
                    fontLabel = imported.second
                )
                Toast.makeText(context, strings.fontImportedToast(imported.second), Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(context, strings.fontImportFailedToast, Toast.LENGTH_SHORT).show()
            }
        }
    }

    val isImportedFontSelected = draft.fontPath != null && scannedFonts.none { it.path == draft.fontPath }

    BackHandler { onBack() }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = strings.backCd)
                    }
                },
                title = {
                    Text(
                        text = draft.name.ifBlank { strings.editWidgetTitle },
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        fontWeight = FontWeight.Medium
                    )
                },
                actions = {
                    if (!isConfigureMode) {
                        IconButton(onClick = { onSaveAndPin(draft) }) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.AddToHomeScreen,
                                contentDescription = strings.pinToDesktop
                            )
                        }
                    }
                    TextButton(onClick = { onSave(draft) }) {
                        Text(
                            text = if (isConfigureMode) strings.applyToDesktop else strings.save,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        bottomBar = {
            Surface(
                tonalElevation = 3.dp,
                color = MaterialTheme.colorScheme.surfaceContainer
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (!isConfigureMode) {
                        FilledTonalButton(
                            onClick = { onSaveAndPin(draft) },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(
                                Icons.AutoMirrored.Rounded.AddToHomeScreen,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(strings.pinToDesktop, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                    Button(
                        onClick = { onSave(draft) },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(
                            Icons.Rounded.Check,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (isConfigureMode) strings.finishAndPlace else strings.saveAndUpdate,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                WidgetPreviewSurface(
                    config = draft,
                    isDarkTransparent = isDarkPreview,
                    onToggleTheme = { isDarkPreview = !isDarkPreview },
                    height = 144.dp
                )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                EditorSectionCard(title = strings.sectionNameAndText) {
                    OutlinedTextField(
                        value = draft.name,
                        onValueChange = { draft = draft.copy(name = it) },
                        label = { Text(strings.fieldWidgetName) },
                        placeholder = { Text(strings.fieldWidgetNamePlaceholder) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = draft.text,
                        onValueChange = { draft = draft.copy(text = it) },
                        label = { Text(strings.fieldDisplayText) },
                        placeholder = { Text(strings.fieldDisplayTextPlaceholder) },
                        minLines = 2,
                        maxLines = 6,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                EditorSectionCard(title = strings.sectionFontAndSize) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        FilterChip(
                            selected = draft.fontPath == null,
                            onClick = {
                                draft = draft.copy(fontPath = null, fontLabel = strings.systemDefaultFont)
                            },
                            label = { Text(strings.systemDefaultFont) }
                        )

                        if (isImportedFontSelected) {
                            val importedTf = remember(draft.fontPath) {
                                SystemFontScanner.loadTypeface(draft.fontPath)
                            }
                            FilterChip(
                                selected = true,
                                onClick = {},
                                leadingIcon = {
                                    Icon(
                                        Icons.Rounded.FontDownload,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                label = {
                                    Text(
                                        text = draft.fontLabel,
                                        fontFamily = importedTf?.let { FontFamily(it) }
                                    )
                                }
                            )
                        }

                        scannedFonts.forEach { font ->
                            val chipTf = remember(font.path) {
                                SystemFontScanner.loadTypeface(font.path)
                            }
                            FilterChip(
                                selected = draft.fontPath == font.path,
                                onClick = {
                                    draft = draft.copy(
                                        fontPath = font.path,
                                        fontLabel = font.displayName
                                    )
                                },
                                label = {
                                    Text(
                                        text = font.displayName,
                                        fontFamily = chipTf?.let { FontFamily(it) }
                                    )
                                }
                            )
                        }

                        if (!fontsLoaded) {
                            Text(
                                text = strings.scanningFonts,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 4.dp)
                            )
                        }

                        FilterChip(
                            selected = false,
                            onClick = { fontPickerLauncher.launch(arrayOf("*/*")) },
                            leadingIcon = {
                                Icon(
                                    Icons.Rounded.UploadFile,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            label = { Text(strings.importFont) }
                        )
                    }

                    LabeledSlider(
                        label = strings.fontSizeLabel,
                        valueText = "${draft.fontSizeSp.roundToInt()} sp",
                        value = draft.fontSizeSp,
                        valueRange = 10f..72f,
                        onValueChange = { draft = draft.copy(fontSizeSp = it) }
                    )
                }

                EditorSectionCard(title = strings.sectionAlignAndStyle) {
                    Text(
                        text = strings.horizontalAlignLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        val hItems = listOf(
                            Triple(HorizontalAlign.START, Icons.AutoMirrored.Rounded.FormatAlignLeft, strings.alignLeft),
                            Triple(HorizontalAlign.CENTER, Icons.Rounded.FormatAlignCenter, strings.alignCenterH),
                            Triple(HorizontalAlign.END, Icons.AutoMirrored.Rounded.FormatAlignRight, strings.alignRight)
                        )
                        hItems.forEachIndexed { index, (align, icon, label) ->
                            SegmentedButton(
                                selected = draft.horizontalAlign == align,
                                onClick = { draft = draft.copy(horizontalAlign = align) },
                                shape = SegmentedButtonDefaults.itemShape(index, hItems.size),
                                icon = { Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp)) },
                                label = { Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis) }
                            )
                        }
                    }

                    Text(
                        text = strings.verticalAlignLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        val vItems = listOf(
                            Triple(VerticalAlign.TOP, Icons.Rounded.VerticalAlignTop, strings.alignTop),
                            Triple(VerticalAlign.CENTER, Icons.Rounded.VerticalAlignCenter, strings.alignCenterV),
                            Triple(VerticalAlign.BOTTOM, Icons.Rounded.VerticalAlignBottom, strings.alignBottom)
                        )
                        vItems.forEachIndexed { index, (align, icon, label) ->
                            SegmentedButton(
                                selected = draft.verticalAlign == align,
                                onClick = { draft = draft.copy(verticalAlign = align) },
                                shape = SegmentedButtonDefaults.itemShape(index, vItems.size),
                                icon = { Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp)) },
                                label = { Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis) }
                            )
                        }
                    }

                    Text(
                        text = strings.fontStyleLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    MultiChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        val styles = listOf(
                            Triple(strings.styleBold, Icons.Rounded.FormatBold, draft.isBold),
                            Triple(strings.styleItalic, Icons.Rounded.FormatItalic, draft.isItalic),
                            Triple(strings.styleUnderline, Icons.Rounded.FormatUnderlined, draft.isUnderline),
                            Triple(strings.styleStrikethrough, Icons.Rounded.FormatStrikethrough, draft.isStrikethrough)
                        )
                        styles.forEachIndexed { index, (label, icon, checked) ->
                            SegmentedButton(
                                checked = checked,
                                onCheckedChange = { next ->
                                    draft = when (index) {
                                        0 -> draft.copy(isBold = next)
                                        1 -> draft.copy(isItalic = next)
                                        2 -> draft.copy(isUnderline = next)
                                        else -> draft.copy(isStrikethrough = next)
                                    }
                                },
                                shape = SegmentedButtonDefaults.itemShape(index, styles.size),
                                icon = { Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp)) },
                                label = { Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis) }
                            )
                        }
                    }
                }

                EditorSectionCard(title = strings.sectionColorAndHighlight) {
                    Text(
                        text = strings.textColorLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    ColorSwatchRow(
                        selectedColor = draft.textColor,
                        presets = TextColorPresets,
                        allowNone = false,
                        onColorSelected = { draft = draft.copy(textColor = it) }
                    )

                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = strings.highlightColorLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    ColorSwatchRow(
                        selectedColor = draft.highlightColor,
                        presets = HighlightColorPresets,
                        allowNone = true,
                        noneLabel = strings.noHighlight,
                        onColorSelected = { draft = draft.copy(highlightColor = it) }
                    )

                    if (draft.highlightColor != 0) {
                        LabeledSlider(
                            label = strings.highlightAlphaLabel,
                            valueText = "${(draft.highlightAlpha * 100).roundToInt()}%",
                            value = draft.highlightAlpha,
                            valueRange = 0.1f..1f,
                            onValueChange = { draft = draft.copy(highlightAlpha = it) }
                        )
                    }
                }

                EditorSectionCard(title = strings.sectionFillCornerAlpha) {
                    Text(
                        text = strings.fillColorLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    ColorSwatchRow(
                        selectedColor = draft.backgroundColor,
                        presets = BackgroundColorPresets,
                        allowNone = true,
                        noneLabel = strings.noFill,
                        onColorSelected = { draft = draft.copy(backgroundColor = it) }
                    )

                    if (draft.backgroundColor != 0) {
                        LabeledSlider(
                            label = strings.fillAlphaLabel,
                            valueText = "${(draft.backgroundAlpha * 100).roundToInt()}%",
                            value = draft.backgroundAlpha,
                            valueRange = 0f..1f,
                            onValueChange = { draft = draft.copy(backgroundAlpha = it) }
                        )

                        Text(
                            text = strings.cornerStyleLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            val cornerPresets = listOf(
                                strings.cornerSquare to 0f,
                                strings.cornerSlight to 8f,
                                strings.cornerStandard to 16f,
                                strings.cornerLarge to 28f,
                                strings.cornerPill to 44f
                            )
                            cornerPresets.forEach { (label, dpVal) ->
                                FilterChip(
                                    selected = draft.cornerRadiusDp.roundToInt() == dpVal.roundToInt(),
                                    onClick = { draft = draft.copy(cornerRadiusDp = dpVal) },
                                    label = { Text(label) }
                                )
                            }
                        }

                        LabeledSlider(
                            label = strings.cornerRadiusLabel,
                            valueText = if (draft.cornerRadiusDp < 0.5f) {
                                strings.cornerSquareValue
                            } else {
                                "${draft.cornerRadiusDp.roundToInt()} dp"
                            },
                            value = draft.cornerRadiusDp,
                            valueRange = 0f..48f,
                            onValueChange = { draft = draft.copy(cornerRadiusDp = it) }
                        )
                    }

                    LabeledSlider(
                        label = strings.overallAlphaLabel,
                        valueText = "${(draft.overallAlpha * 100).roundToInt()}%",
                        value = draft.overallAlpha,
                        valueRange = 0.1f..1f,
                        onValueChange = { draft = draft.copy(overallAlpha = it) }
                    )

                    LabeledSlider(
                        label = strings.paddingLabel,
                        valueText = "${draft.paddingDp.roundToInt()} dp",
                        value = draft.paddingDp,
                        valueRange = 0f..32f,
                        onValueChange = { draft = draft.copy(paddingDp = it) }
                    )
                }

                Spacer(Modifier.height(12.dp))
            }
        }
    }
}

@Composable
private fun EditorSectionCard(
    title: String,
    content: @Composable () -> Unit
) {
    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary
            )
            content()
        }
    }
}

@Composable
private fun LabeledSlider(
    label: String,
    valueText: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = valueText,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.primary
            )
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = valueRange
        )
    }
}
