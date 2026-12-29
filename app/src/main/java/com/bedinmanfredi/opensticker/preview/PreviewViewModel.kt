package com.bedinmanfredi.opensticker.preview

import android.app.Application
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.Typeface
import android.net.Uri
import android.provider.OpenableColumns
import androidx.core.content.res.ResourcesCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.bedinmanfredi.opensticker.R
import com.bedinmanfredi.opensticker.data.GalleryAlbum
import com.bedinmanfredi.opensticker.data.GallerySave
import com.bedinmanfredi.opensticker.data.RecordingRepository
import com.bedinmanfredi.opensticker.data.SettingsRepository
import com.bedinmanfredi.opensticker.sticker.Framing
import com.bedinmanfredi.opensticker.sticker.LoopDetector
import com.bedinmanfredi.opensticker.sticker.RecordingAudio
import com.bedinmanfredi.opensticker.sticker.StickerColor
import com.bedinmanfredi.opensticker.sticker.StickerEdits
import com.bedinmanfredi.opensticker.sticker.StickerException
import com.bedinmanfredi.opensticker.sticker.StickerFont
import com.bedinmanfredi.opensticker.sticker.StickerLook
import com.bedinmanfredi.opensticker.sticker.StickerMaker
import com.bedinmanfredi.opensticker.sticker.StickerPack
import com.bedinmanfredi.opensticker.sticker.StickerPackRepository
import com.bedinmanfredi.opensticker.sticker.StickerShape
import com.bedinmanfredi.opensticker.sticker.StickerSound
import com.bedinmanfredi.opensticker.sticker.StickerText
import com.bedinmanfredi.opensticker.sticker.SubjectFinder
import com.bedinmanfredi.opensticker.sticker.TextStyle
import com.bedinmanfredi.opensticker.ui.UiText
import java.io.File
import kotlin.math.max
import kotlin.math.min
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** How the section used for the sticker is chosen. */
enum class RangeMode {
    /** Exactly one round of a recording that repeats itself. */
    ONE_LOOP,

    /** As long as possible, placed by hand. */
    FREE
}

data class PreviewUiState(
    /** True for a photo of an area: no section to choose, and the sticker is a still one. */
    val isPhoto: Boolean = false,
    val durationMs: Long = 0L,
    /** Length of the sticker section: one round in [RangeMode.ONE_LOOP], otherwise up to the WhatsApp limit. */
    val windowMs: Long = 0L,
    /** Length of one round when the recording repeats itself, or null. */
    val loopMs: Long? = null,
    val mode: RangeMode = RangeMode.FREE,
    val maxStartMs: Long = 0L,
    /** Small frames of the recording, drawn along the strip. */
    val stripFrames: List<Bitmap> = emptyList(),
    val startMs: Long = 0L,
    /** How the video or picture is placed in the square of the sticker. */
    val framing: Framing = Framing(),
    /** Width over height of the video or picture. */
    val mediaAspect: Float = 1f,
    /** Shape, subject, border and writing of the sticker. */
    val edits: StickerEdits = StickerEdits(),
    /** [edits] drawn, for the preview; null while they change nothing. */
    val look: StickerLook? = null,
    /** How the search for the subject of a photo went. */
    val subject: SubjectSearch = SubjectSearch.NOT_STARTED,
    /** What went wrong when the subject could not be found, to tell it apart; null otherwise. */
    val subjectError: String? = null,
    /** Whether there is a change to take back, or one taken back to put again. */
    val canUndo: Boolean = false,
    val canRedo: Boolean = false,
    /** Loudness along the recording, for the sound track; null when the recording has no sound. */
    val waveform: List<Float>? = null,
    /** Whether the sticker takes the sound of its section. Only matters when there is a [waveform]. */
    val soundOn: Boolean = true,
    /**
     * True when a capture just made came out black all over, until the user decides to keep it:
     * the screen then explains why instead of offering the usual controls.
     */
    val blackCapture: Boolean = false,
    /** True when the last sticker was meant to have a sound but came out silent. */
    val soundLost: Boolean = false,
    /** Sound brought in by the user (a file or a microphone take), used instead of the recording's. */
    val customSound: CustomSound? = null,
    /** Where in the [customSound] the piece for the sticker begins. */
    val soundStartMs: Long = 0L,
    /** Length of the sound of a photo sticker: a photo has no length of its own. */
    val photoSoundMs: Long = 4_000L,
    /** How much of a sound shorter than the video section is used (the rest is cut with the handles). */
    val soundUseMs: Long = Long.MAX_VALUE,
    /** Where in the video section a sound shorter than it begins. */
    val soundOffsetMs: Long = 0L,
    /** True while a picked sound is being read. */
    val soundLoading: Boolean = false,
    /** The microphone recording in progress, or null. */
    val mic: MicUiState? = null,
    val busy: Boolean = false,
    val progress: Float = 0f,
    val message: UiText? = null,
    /** Pack that will receive the sticker, or null while none can. */
    val pack: StickerPack? = null,
    /** Packs offered by the "Which pack?" sheet, or null when the sheet is closed. */
    val packChoices: List<PackChoice>? = null,
    val selectedPackId: String? = null,
    /** Albums offered by the "Which album?" sheet, or null when the sheet is closed. */
    val albums: AlbumChoices? = null,
    /** True once the recording has been deleted: the screen should close. */
    val deleted: Boolean = false
) {
    /**
     * True when the custom sound is shorter than the video section: it is then shown whole on the
     * section, to be placed and shortened, instead of being scrolled under a window.
     */
    val soundPlaceable: Boolean
        get() = customSound?.let { !isPhoto && it.durationMs <= windowMs } ?: false

    /** Length of the piece of [customSound] that goes into the sticker. */
    val customLengthMs: Long
        get() = customSound?.let {
            when {
                isPhoto -> min(photoSoundMs, it.durationMs)
                soundPlaceable -> min(soundUseMs, it.durationMs).coerceAtLeast(min(MIN_SOUND_USE_MS, it.durationMs))
                else -> min(windowMs, it.durationMs)
            }
        } ?: 0L

    /** Where in the video section the sound begins: only a sound shorter than the section can start later. */
    val customOffsetMs: Long
        get() = if (soundPlaceable) soundOffsetMs.coerceIn(0L, (windowMs - customLengthMs).coerceAtLeast(0L)) else 0L

    /** Start of that piece, kept inside the sound whatever the section of the video became. */
    val customStartMs: Long
        get() = customSound?.let { soundStartMs.coerceIn(0L, (it.durationMs - customLengthMs).coerceAtLeast(0L)) } ?: 0L
}

/** Where the search for the subject of a photo is. */
enum class SubjectSearch { NOT_STARTED, SEARCHING, FOUND, NOTHING, FAILED }

/** [name] is the file name, or null for a microphone take. [peaks] holds one loudness value every [peakStepMs]. */
class CustomSound(val file: File, val name: String?, val durationMs: Long, val peaks: List<Float>, val peakStepMs: Long)

/** Shortest piece of a sound that can be kept when shortening it. */
const val MIN_SOUND_USE_MS = 300L

data class MicUiState(val levels: List<Float> = emptyList(), val elapsedMs: Long = 0L)

/** [lastUsed] is null until something has been saved. */
data class AlbumChoices(val albums: List<GalleryAlbum>, val lastUsed: GalleryAlbum?, val selected: GalleryAlbum)

data class PackChoice(val pack: StickerPack, val count: Int, val full: Boolean)

class PreviewViewModel(application: Application, savedStateHandle: SavedStateHandle) : AndroidViewModel(application) {

    val file = File(checkNotNull(savedStateHandle.get<String>(PreviewActivity.EXTRA_PATH)))

    private val recordings = RecordingRepository(application)
    private val settings = SettingsRepository(application)
    private val packs = StickerPackRepository(application)
    private val stickerMaker = StickerMaker(packs)

    private val _uiState = MutableStateFlow(PreviewUiState())
    val uiState: StateFlow<PreviewUiState> = _uiState.asStateFlow()

    private val isPhoto = recordings.isPhoto(file)

    /** Fonts of the writing on the sticker, all inside the app. */
    private val typefaces: Map<StickerFont, Typeface> = StickerFont.entries.mapNotNull { font ->
        try {
            ResourcesCompat.getFont(application, fontResource(font))?.let { font to it }
        } catch (_: Exception) {
            null
        }
    }.toMap()

    /** The font the writing of [edits] uses. */
    private fun typeface(edits: StickerEdits): Typeface? =
        typefaces[edits.text?.font ?: StickerFont.CLASSIC] ?: typefaces[StickerFont.CLASSIC]

    /**
     * The subject of the photo, as found and then touched up by hand: alpha only, opaque where
     * the subject is. Only ever read and changed on [drawing].
     */
    @Volatile
    private var subjectMask: Bitmap? = null

    /** The subject as found, before any touch up: what [resetEdits] goes back to. */
    private var foundMask: Bitmap? = null

    /**
     * The edits as they were before each change, to take changes back one by one ([undo]) and
     * put them again ([redo]). A mask in a step is never changed again: a new stroke on the
     * subject works on a copy.
     */
    private class Step(val edits: StickerEdits, val framing: Framing, val mask: Bitmap?)

    private val undoSteps = ArrayDeque<Step>()
    private val redoSteps = ArrayDeque<Step>()

    /** What the last step was kept for, when changes of the same kind in a row make one step. */
    private var lastStepKey: String? = null

    /**
     * The edits as they were when a tool was opened, to put them back if it is left with ✕, and
     * how many steps were taken (and taken back) inside it: there ↶ and ↷ stay within the tool.
     */
    private var toolStart: Step? = null
    private var toolSteps = 0
    private var toolRedoSteps = 0

    /** Whether the subject, once found, should be turned on: not if its tool was left with ✕ meanwhile. */
    private var subjectWanted = false

    /** One thread at a time for the subject and the look, so neither is read while it changes. */
    @OptIn(ExperimentalCoroutinesApi::class)
    private val drawing = Dispatchers.Default.limitedParallelism(1)

    /** Bumped whenever the look must be drawn again; only the latest request is drawn. */
    private val lookRequests = MutableStateFlow(0L)

    init {
        val durationMs = recordings.durationMs(file)
        val windowMs = min(durationMs, StickerMaker.MAX_DURATION_MS)
        _uiState.value = PreviewUiState(
            isPhoto = isPhoto,
            durationMs = durationMs,
            windowMs = windowMs,
            maxStartMs = (durationMs - windowMs).coerceAtLeast(0L)
        )
        viewModelScope.launch {
            val choices = loadPackChoices()
            val preferred = settings.lastPackId.first()
            val pack = (choices.firstOrNull { it.pack.id == preferred && !it.full } ?: choices.firstOrNull { !it.full })
            _uiState.update { if (it.pack == null) it.copy(pack = pack?.pack) else it }
        }
        viewModelScope.launch {
            val aspect = withContext(Dispatchers.IO) { recordings.aspect(file) }
            _uiState.update { it.copy(mediaAspect = aspect) }
            refreshLook()
        }
        viewModelScope.launch(drawing) {
            lookRequests.collect { drawLook() }
        }
        if (savedStateHandle.get<Boolean>(PreviewActivity.EXTRA_FRESH) == true) {
            viewModelScope.launch {
                val black = withContext(Dispatchers.IO) { recordings.looksBlack(file) }
                if (black) _uiState.update { it.copy(blackCapture = true) }
            }
        }
        if (!isPhoto) {
            detectLoop(durationMs)
            viewModelScope.launch {
                val frames = withContext(Dispatchers.IO) { recordings.stripFrames(file, STRIP_FRAMES) }
                _uiState.update { it.copy(stripFrames = frames) }
            }
            viewModelScope.launch {
                val waveform = withContext(Dispatchers.Default) {
                    RecordingAudio.waveform(file, durationMs, WAVEFORM_BARS)
                }
                _uiState.update { it.copy(waveform = waveform) }
            }
        }
    }

    /** The user wants the black capture as it is: back to the usual controls. */
    fun keepBlackCapture() {
        _uiState.update { it.copy(blackCapture = false) }
    }

    fun photo(file: File): Bitmap? = recordings.photo(file)

    fun thumbnail(file: File): Bitmap? = recordings.thumbnail(file)

    /** Looks for a repetition in the background; when there is one, the section becomes one round. */
    private fun detectLoop(durationMs: Long) {
        viewModelScope.launch {
            val loopMs = withContext(Dispatchers.Default) {
                LoopDetector.findPeriodMs(file, StickerMaker.MAX_DURATION_MS)
            } ?: return@launch
            if (loopMs >= durationMs) return@launch
            _uiState.update { it.copy(loopMs = loopMs) }
            // Do not move the section under the user's finger or during a creation.
            val current = _uiState.value
            if (!current.busy && current.startMs == 0L) setMode(RangeMode.ONE_LOOP)
        }
    }

    fun setMode(mode: RangeMode) {
        _uiState.update {
            val loopMs = it.loopMs
            if (it.busy || (mode == RangeMode.ONE_LOOP && loopMs == null)) return@update it
            val windowMs = if (mode == RangeMode.ONE_LOOP && loopMs != null) {
                loopMs
            } else {
                min(it.durationMs, StickerMaker.MAX_DURATION_MS)
            }
            val maxStartMs = (it.durationMs - windowMs).coerceAtLeast(0L)
            it.copy(
                mode = mode,
                windowMs = windowMs,
                maxStartMs = maxStartMs,
                startMs = it.startMs.coerceIn(0L, maxStartMs)
            )
        }
    }

    /**
     * Sets the section by hand, from the strip: moved (same length) or stretched from one side.
     * A length that is no longer one round switches to the free mode.
     */
    fun setRange(startMs: Long, endMs: Long) {
        _uiState.update {
            if (it.busy || it.durationMs <= 0L) return@update it
            val shortest = min(MIN_SECTION_MS, it.durationMs)
            val longest = min(it.durationMs, StickerMaker.MAX_DURATION_MS)
            val windowMs = (endMs - startMs).coerceIn(shortest, longest)
            // Keep still the side that was not dragged.
            val start = if (startMs != it.startMs && endMs == it.startMs + it.windowMs) endMs - windowMs else startMs
            val maxStartMs = (it.durationMs - windowMs).coerceAtLeast(0L)
            val mode = if (it.loopMs != null && windowMs == it.loopMs) it.mode else RangeMode.FREE
            it.copy(mode = mode, windowMs = windowMs, maxStartMs = maxStartMs, startMs = start.coerceIn(0L, maxStartMs))
        }
    }

    private companion object {
        const val STRIP_FRAMES = 8
        const val WAVEFORM_BARS = 48
        const val PEAK_STEP_MS = 50L
        const val MIC_LEVEL_MS = 100L
        const val PICKED_SOUND_FILE = "sound_picked_"
        const val MIC_SOUND_FILE = "sound_mic_"
        const val MIN_SECTION_MS = 500L

        /** How many changes can be taken back. */
        const val MAX_STEPS = 30

        /** Longest error shown when the subject cannot be found. */
        const val ERROR_LENGTH = 120
    }

    /** Enlarges and moves the video or picture in the square of the sticker, following the fingers. */
    fun transformFraming(zoomChange: Float, moveX: Float, moveY: Float) {
        _uiState.update {
            if (it.busy) return@update it
            val framing = Framing(it.framing.zoom * zoomChange, it.framing.dx + moveX, it.framing.dy + moveY)
            it.copy(framing = framing.clamped(it.mediaAspect))
        }
        refreshLook()
    }

    /** Puts the sticker back as it was at the start: no edits, the picture in the middle. */
    fun resetEdits() {
        if (_uiState.value.busy) return
        undoSteps.clear()
        redoSteps.clear()
        lastStepKey = null
        subjectWanted = false
        _uiState.update { it.copy(edits = StickerEdits(), framing = Framing()) }
        updateSteps()
        viewModelScope.launch(drawing) {
            subjectMask = foundMask
            refreshLook()
        }
    }

    fun resetFraming() {
        checkpoint()
        _uiState.update { if (it.busy) it else it.copy(framing = Framing()) }
        refreshLook()
    }

    /**
     * Keeps the edits as they are now, before a change, so it can be taken back. Changes with
     * the same [key] one after the other (typing, a slider) make a single step.
     */
    private fun checkpoint(key: String? = null) {
        val state = _uiState.value
        if (state.busy || (key != null && key == lastStepKey)) return
        lastStepKey = key
        undoSteps.addLast(Step(state.edits, state.framing, subjectMask))
        if (undoSteps.size > MAX_STEPS) undoSteps.removeFirst()
        redoSteps.clear()
        if (toolStart != null) {
            toolSteps = minOf(toolSteps + 1, undoSteps.size)
            toolRedoSteps = 0
        }
        updateSteps()
    }

    private fun updateSteps() {
        val inTool = toolStart != null
        _uiState.update {
            it.copy(
                canUndo = if (inTool) toolSteps > 0 else undoSteps.isNotEmpty(),
                canRedo = if (inTool) toolRedoSteps > 0 else redoSteps.isNotEmpty()
            )
        }
    }

    /** A tool is opened: what happens in it can be left with ✕. */
    fun openTool() {
        val state = _uiState.value
        toolStart = Step(state.edits, state.framing, subjectMask)
        toolSteps = 0
        toolRedoSteps = 0
        lastStepKey = null
        updateSteps()
    }

    /**
     * The tool is closed: with [keep] its changes stay (✓) and become a single step, taken back
     * all at once from the main page; otherwise the edits go back as they were (✕).
     */
    fun closeTool(keep: Boolean) {
        val start = toolStart ?: return
        toolStart = null
        lastStepKey = null
        if (!keep) subjectWanted = false
        val steps = minOf(toolSteps, undoSteps.size)
        if (!keep && !_uiState.value.busy) {
            repeat(steps) { undoSteps.removeLast() }
            redoSteps.clear()
            restore(start)
        } else {
            if (steps > 0) {
                repeat(steps) { undoSteps.removeLast() }
                undoSteps.addLast(start)
            }
            // What was taken back inside the tool cannot be put again from the main page.
            repeat(minOf(toolRedoSteps, redoSteps.size)) { redoSteps.removeLast() }
            updateSteps()
        }
    }

    /** A finger starts moving something (the picture, the writing): the whole movement is one step. */
    fun startGesture() {
        checkpoint()
    }

    /** A finger starts touching up the subject: one step, and from now on a copy of the mask changes. */
    fun startStroke() {
        // Without a subject to touch up the finger changes nothing: no step.
        if (!_uiState.value.edits.subject || subjectMask == null) return
        checkpoint()
        viewModelScope.launch(drawing) { subjectMask = subjectMask?.copy(Bitmap.Config.ALPHA_8, true) }
    }

    /** Takes back the last change, whatever it was. */
    fun undo() {
        val state = _uiState.value
        if (state.busy || undoSteps.isEmpty() || (toolStart != null && toolSteps == 0)) return
        if (toolStart != null) {
            toolSteps--
            toolRedoSteps++
        }
        redoSteps.addLast(Step(state.edits, state.framing, subjectMask))
        restore(undoSteps.removeLast())
    }

    /** Puts again the change just taken back. */
    fun redo() {
        val state = _uiState.value
        if (state.busy || redoSteps.isEmpty() || (toolStart != null && toolRedoSteps == 0)) return
        if (toolStart != null) {
            toolRedoSteps--
            toolSteps++
        }
        undoSteps.addLast(Step(state.edits, state.framing, subjectMask))
        restore(redoSteps.removeLast())
    }

    private fun restore(step: Step) {
        lastStepKey = null
        _uiState.update { it.copy(edits = step.edits, framing = step.framing) }
        updateSteps()
        viewModelScope.launch(drawing) {
            subjectMask = step.mask
            refreshLook()
        }
    }

    private fun refreshLook() {
        lookRequests.update { it + 1 }
    }

    /** Draws the look of the sticker as it is now, for the preview. Runs on [drawing]. */
    private fun drawLook() {
        val state = _uiState.value
        val media = state.framing.mediaRect(state.mediaAspect, StickerLook.PREVIEW_SIDE)
        val look = StickerLook.build(state.edits, media, StickerLook.PREVIEW_SIDE, typeface(state.edits), subjectMask)
        // The old look is left to the garbage collector: the screen may still be drawing it.
        _uiState.update { it.copy(look = look) }
    }

    private fun edit(change: (StickerEdits) -> StickerEdits) {
        _uiState.update { if (it.busy) it else it.copy(edits = change(it.edits)) }
        refreshLook()
    }

    /**
     * A new shape. The first time a shape other than the square is chosen, a video or picture
     * that does not fill the square is enlarged until it does, or the shape would be cut flat.
     */
    fun setShape(shape: StickerShape) {
        if (_uiState.value.edits.shape == shape) return
        checkpoint()
        _uiState.update {
            if (it.busy) return@update it
            val framing = if (shape != StickerShape.SQUARE && it.framing.isDefault) {
                val fill = 1f / min(it.framing.fittedWidth(it.mediaAspect), it.framing.fittedHeight(it.mediaAspect))
                Framing(zoom = fill).clamped(it.mediaAspect)
            } else {
                it.framing
            }
            it.copy(edits = it.edits.copy(shape = shape, drawn = emptyList()), framing = framing)
        }
        refreshLook()
    }

    /** A line drawn by hand around what to keep, as x, y pairs in shares of the side. */
    fun setDrawn(points: List<Float>) {
        if (points.size < StickerEdits.MIN_DRAWN_POINTS * 2) return
        checkpoint()
        edit { it.copy(shape = StickerShape.DRAWN, drawn = points) }
    }

    /** A border of [color] (0xAARRGGBB), or none. [picking] when it comes from the full palette, moving. */
    fun setBorder(color: Int?, picking: Boolean = false) {
        if (_uiState.value.edits.border == color) return
        checkpoint(if (picking) "borderColor" else null)
        edit { it.copy(border = color) }
    }

    fun setBorderWidth(width: Float) {
        checkpoint("borderWidth")
        edit { it.copy(borderWidth = width.coerceIn(0f, 1f)) }
    }

    fun setText(text: String) {
        checkpoint("text")
        edit {
            val value = text.take(StickerText.MAX_LENGTH)
            it.copy(text = (it.text ?: StickerText()).copy(text = value))
        }
    }

    /** Takes the writing away. */
    fun removeText() {
        if (_uiState.value.edits.text == null) return
        checkpoint()
        edit { it.copy(text = null) }
    }

    /** The colour of the writing (0xAARRGGBB). [picking] when it comes from the full palette, moving. */
    fun setTextColor(color: Int, picking: Boolean = false) {
        if ((_uiState.value.edits.text?.color ?: StickerColor.WHITE.argb) == color) return
        checkpoint(if (picking) "textColor" else null)
        edit { it.copy(text = (it.text ?: StickerText()).copy(color = color)) }
    }

    /** Moves the writing by shares of the side and enlarges it by [zoomChange], following the fingers. */
    fun setTextFont(font: StickerFont) {
        if ((_uiState.value.edits.text?.font ?: StickerFont.CLASSIC) == font) return
        checkpoint()
        edit { it.copy(text = (it.text ?: StickerText()).copy(font = font)) }
    }

    /** The next way of drawing the writing: with an edge, on a box, outline only, and round again. */
    fun nextTextStyle() {
        checkpoint()
        edit {
            val text = it.text ?: StickerText()
            val styles = TextStyle.entries
            it.copy(text = text.copy(style = styles[(styles.indexOf(text.style) + 1) % styles.size]))
        }
    }

    /** Moves the shape by a share of the side and makes it bigger or smaller by [zoomChange]. */
    fun transformShape(moveX: Float, moveY: Float, zoomChange: Float) {
        edit {
            it.copy(
                shapeX = (it.shapeX + moveX).coerceIn(0f, 1f),
                shapeY = (it.shapeY + moveY).coerceIn(0f, 1f),
                shapeScale = (it.shapeScale * zoomChange).coerceIn(
                    StickerEdits.MIN_SHAPE_SCALE,
                    StickerEdits.MAX_SHAPE_SCALE
                )
            )
        }
    }

    fun moveText(moveX: Float, moveY: Float, zoomChange: Float) {
        edit {
            val text = it.text ?: return@edit it
            it.copy(
                text = text.copy(
                    x = (text.x + moveX).coerceIn(0f, 1f),
                    y = (text.y + moveY).coerceIn(0f, 1f),
                    size = (text.size * zoomChange).coerceIn(StickerText.MIN_SIZE, StickerText.MAX_SIZE)
                )
            )
        }
    }

    /** Looks for the subject of the photo, once; afterwards only turns it back on. */
    fun findSubject() {
        val state = _uiState.value
        if (!state.isPhoto || state.busy || state.subject == SubjectSearch.SEARCHING) return
        subjectWanted = true
        if (state.subject == SubjectSearch.FOUND) {
            if (!state.edits.subject) {
                checkpoint()
                edit { it.copy(subject = true) }
            }
            return
        }
        _uiState.update { it.copy(subject = SubjectSearch.SEARCHING, subjectError = null) }
        viewModelScope.launch {
            val outcome = try {
                val photo = withContext(Dispatchers.IO) { recordings.photo(file) }
                    ?: throw IllegalStateException("Photo not readable")
                val mask = try {
                    withContext(Dispatchers.Default) { SubjectFinder.find(getApplication(), photo) }
                } finally {
                    photo.recycle()
                }
                if (mask == null) {
                    SubjectSearch.NOTHING
                } else {
                    withContext(drawing) {
                        subjectMask = mask
                        foundMask = mask
                    }
                    SubjectSearch.FOUND
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                // Kept to tell the causes apart: no Play services, model not downloaded, photo not read.
                val error = (e.javaClass.simpleName + (e.message?.let { ": $it" } ?: "")).take(ERROR_LENGTH)
                _uiState.update { it.copy(subjectError = error) }
                SubjectSearch.FAILED
            }
            val turnOn = outcome == SubjectSearch.FOUND && subjectWanted
            if (turnOn) checkpoint()
            _uiState.update { it.copy(subject = outcome, edits = it.edits.copy(subject = turnOn)) }
            refreshLook()
        }
    }

    /**
     * Touches up the subject with a finger, from one point to the next (shares of the side of
     * the sticker as shown): [erase] takes away, otherwise puts back. [radius] is the size of
     * the finger, as a share of the side.
     */
    fun brushSubject(fromX: Float, fromY: Float, toX: Float, toY: Float, radius: Float, erase: Boolean) {
        val state = _uiState.value
        if (!state.edits.subject || state.busy) return
        viewModelScope.launch(drawing) {
            val mask = subjectMask ?: return@launch
            val side = StickerLook.PREVIEW_SIDE.toFloat()
            val scale = StickerLook.contentScale(state.edits, StickerLook.PREVIEW_SIDE)
            val media = state.framing.mediaRect(state.mediaAspect, StickerLook.PREVIEW_SIDE)

            // From the square as shown, to the content before it shrinks for the border, to the mask.
            fun maskX(x: Float) = (((x - 0.5f) / scale + 0.5f) * side - media.left) / media.width() * mask.width
            fun maskY(y: Float) = (((y - 0.5f) / scale + 0.5f) * side - media.top) / media.height() * mask.height
            val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeCap = Paint.Cap.ROUND
                strokeWidth = max(1f, 2 * radius * side / scale / media.width() * mask.width)
                if (erase) xfermode = PorterDuffXfermode(PorterDuff.Mode.CLEAR) else color = 0xFF000000.toInt()
            }
            Canvas(mask).drawLine(maskX(fromX), maskY(fromY), maskX(toX), maskY(toY), paint)
            refreshLook()
        }
    }

    /** Uses a sound file picked from the phone instead of the sound of the recording. */
    fun pickSound(uri: Uri) {
        viewModelScope.launch {
            _uiState.update { it.copy(soundLoading = true, message = null) }
            val app = getApplication<Application>()
            val picked = withContext(Dispatchers.IO) {
                try {
                    val copy = File(app.cacheDir, PICKED_SOUND_FILE + file.nameWithoutExtension)
                    app.contentResolver.openInputStream(uri)?.use { input ->
                        copy.outputStream().use { input.copyTo(it) }
                    } ?: return@withContext null
                    val name = app.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
                        ?.use { cursor -> if (cursor.moveToFirst()) cursor.getString(0) else null }
                    copy to name
                } catch (_: Exception) {
                    null
                }
            }
            adoptSound(picked?.first, picked?.second ?: "")
        }
    }

    /** Back to the sound captured with the recording. */
    fun useRecordingSound() {
        _uiState.update { if (it.busy) it else it.copy(customSound = null, soundStartMs = 0L) }
    }

    /** Moves the piece of the custom sound used by the sticker and, for a photo, changes its length. */
    fun setSoundWindow(startMs: Long, lengthMs: Long) {
        _uiState.update {
            val custom = it.customSound
            if (it.busy || custom == null) return@update it
            val length = if (it.isPhoto) {
                val longest = min(StickerMaker.MAX_DURATION_MS, custom.durationMs)
                lengthMs.coerceIn(min(MIN_SECTION_MS, longest), longest)
            } else {
                min(it.windowMs, custom.durationMs)
            }
            val start = startMs.coerceIn(0L, (custom.durationMs - length).coerceAtLeast(0L))
            it.copy(soundStartMs = start, photoSoundMs = if (it.isPhoto) length else it.photoSoundMs)
        }
    }

    /**
     * Places a sound shorter than the video section: which piece of it is used ([startMs] for
     * [lengthMs]) and where in the section it begins ([offsetMs]).
     */
    fun setSoundPlacement(startMs: Long, lengthMs: Long, offsetMs: Long) {
        _uiState.update {
            val custom = it.customSound
            if (it.busy || custom == null || !it.soundPlaceable) return@update it
            val start = startMs.coerceIn(0L, (custom.durationMs - MIN_SOUND_USE_MS).coerceAtLeast(0L))
            val length = lengthMs.coerceIn(min(MIN_SOUND_USE_MS, custom.durationMs), custom.durationMs - start)
            val offset = offsetMs.coerceIn(0L, (it.windowMs - length).coerceAtLeast(0L))
            it.copy(soundStartMs = start, soundUseMs = length, soundOffsetMs = offset)
        }
    }

    private var micRecorder: MicRecorder? = null

    /** Starts recording from the microphone. The permission has been granted by now. */
    fun startMic() {
        if (micRecorder != null || _uiState.value.busy) return
        val file = File(getApplication<Application>().cacheDir, "$MIC_SOUND_FILE${this.file.nameWithoutExtension}.wav")
        val recorder = MicRecorder(
            out = file,
            onLevel = { level ->
                _uiState.update { state ->
                    val mic = state.mic ?: return@update state
                    state.copy(mic = MicUiState(mic.levels + level, mic.elapsedMs + MIC_LEVEL_MS))
                }
            },
            onLimit = { viewModelScope.launch { stopMic() } }
        )
        // The panel must be there before the first level arrives.
        _uiState.update { it.copy(mic = MicUiState(), message = null) }
        if (recorder.start()) {
            micRecorder = recorder
        } else {
            _uiState.update { it.copy(mic = null, message = UiText(R.string.preview_sound_mic_failed)) }
        }
    }

    /** Ends the microphone recording and uses it as the sound of the sticker. */
    fun stopMic() {
        val recorder = micRecorder ?: return
        micRecorder = null
        val file = File(getApplication<Application>().cacheDir, "$MIC_SOUND_FILE${this.file.nameWithoutExtension}.wav")
        viewModelScope.launch {
            _uiState.update { it.copy(mic = null, soundLoading = true) }
            val saved = withContext(Dispatchers.IO) { recorder.stop() }
            adoptSound(if (saved) file else null, null)
        }
    }

    fun cancelMic() {
        val recorder = micRecorder
        micRecorder = null
        _uiState.update { it.copy(mic = null) }
        if (recorder != null) viewModelScope.launch(Dispatchers.IO) { recorder.cancel() }
    }

    /** Reads the sound and makes it the one of the sticker; a null [file] means it could not be had. */
    private suspend fun adoptSound(file: File?, name: String?) {
        val peaks = if (file == null) {
            null
        } else {
            withContext(Dispatchers.Default) { RecordingAudio.peaks(file, PEAK_STEP_MS) }
        }
        if (file == null || peaks == null || peaks.durationMs < MIN_SECTION_MS) {
            _uiState.update { it.copy(soundLoading = false, message = UiText(R.string.preview_sound_unreadable)) }
            return
        }
        val sound = CustomSound(file, name, peaks.durationMs, peaks.values, peaks.stepMs)
        _uiState.update {
            it.copy(
                soundLoading = false,
                customSound = sound,
                soundStartMs = 0L,
                soundUseMs = Long.MAX_VALUE,
                soundOffsetMs = 0L,
                soundOn = true
            )
        }
    }

    override fun onCleared() {
        super.onCleared()
        micRecorder?.cancel()
        micRecorder = null
    }

    fun toggleSound() {
        _uiState.update { if (it.busy) it else it.copy(soundOn = !it.soundOn) }
    }

    fun showMessage(message: UiText) {
        _uiState.update { it.copy(message = message) }
    }

    /** Opens the "Which album?" sheet, on the album used last time. */
    fun chooseAlbum() {
        if (_uiState.value.busy) return
        viewModelScope.launch {
            val used = settings.usedAlbums.first()
            val albums = if (GalleryAlbum.DEFAULT in used) used else used + GalleryAlbum.DEFAULT
            _uiState.update {
                it.copy(albums = AlbumChoices(albums, lastUsed = used.firstOrNull(), selected = albums.first()))
            }
        }
    }

    fun selectAlbum(album: GalleryAlbum) {
        _uiState.update { it.copy(albums = it.albums?.copy(selected = album)) }
    }

    fun dismissAlbums() {
        _uiState.update { it.copy(albums = null) }
    }

    /** Saves into the album selected in the sheet. */
    fun saveToSelectedAlbum() {
        _uiState.value.albums?.let { save(it.selected) }
    }

    /** Saves into an album with a new name; the folder is made along with its first file. */
    fun saveToNewAlbum(name: String) {
        val album = GalleryAlbum.named(name)
        if (album != null) {
            save(album)
        } else {
            _uiState.update { it.copy(albums = null, message = UiText(R.string.album_error_name)) }
        }
    }

    /** Saves into the folder picked on Android's page. */
    fun saveToPickedFolder(folder: Uri) = save(recordings.pickedAlbum(folder))

    private fun save(album: GalleryAlbum) {
        if (_uiState.value.busy) return
        _uiState.update { it.copy(busy = true, progress = 0f, message = null, albums = null) }
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) { recordings.saveToGallery(file, album) }
            val message = when (result) {
                GallerySave.SAVED -> {
                    settings.rememberAlbum(album)
                    UiText(if (isPhoto) R.string.preview_photo_saved else R.string.preview_video_saved, album.name)
                }
                GallerySave.ALBUM_GONE -> {
                    settings.forgetAlbum(album)
                    UiText(R.string.album_error_gone, album.name)
                }
                GallerySave.FAILED ->
                    UiText(if (isPhoto) R.string.preview_photo_save_failed else R.string.preview_video_save_failed)
            }
            _uiState.update { it.copy(busy = false, message = message) }
        }
    }

    /** Opens the "Which pack?" sheet on the pack chosen so far, or the one used last time. */
    fun choosePack() {
        if (_uiState.value.busy) return
        viewModelScope.launch { loadChoices(preferredId = _uiState.value.pack?.id ?: settings.lastPackId.first()) }
    }

    fun selectPack(id: String) {
        _uiState.update { it.copy(selectedPackId = id) }
    }

    fun dismissPackChoice() {
        _uiState.update { it.copy(packChoices = null) }
    }

    /** The pack selected in the sheet becomes the one of this sticker. */
    fun confirmPack() {
        _uiState.update { state ->
            val choice = state.packChoices?.firstOrNull { it.pack.id == state.selectedPackId && !it.full }
                ?: return@update state
            state.copy(pack = choice.pack, packChoices = null, message = null)
        }
    }

    /** Creates a pack from the sheet and selects it. */
    fun createPack(name: String) {
        viewModelScope.launch {
            val created = withContext(Dispatchers.IO) { packs.create(name) }
            loadChoices(preferredId = created.id)
        }
    }

    /** Only packs that can take this kind of sticker: WhatsApp does not accept mixed packs. */
    private suspend fun loadPackChoices(): List<PackChoice> = withContext(Dispatchers.IO) {
        packs.packs()
            .filter { it.animated == null || it.animated == !isPhoto }
            .map { PackChoice(it, it.stickers.size, it.isFull) }
    }

    private suspend fun loadChoices(preferredId: String?) {
        val choices = loadPackChoices()
        val selected = choices.firstOrNull { it.pack.id == preferredId && !it.full }
            ?: choices.firstOrNull { !it.full }
        _uiState.update { it.copy(packChoices = choices, selectedPackId = selected?.pack?.id) }
    }

    /** Shows the work on this sticker: [progress] while it is being made, null once done or failed. */
    fun setCreating(progress: Float?) {
        _uiState.update {
            if (progress == null) it.copy(busy = false) else it.copy(busy = true, progress = progress, message = null)
        }
    }

    /** Shows why this sticker could not be made. */
    fun showFailure(error: Exception) {
        val message = when ((error as? StickerException)?.reason) {
            StickerException.Reason.TOO_HEAVY -> R.string.preview_error_too_heavy
            StickerException.Reason.NO_FRAMES -> R.string.preview_error_no_frames
            StickerException.Reason.PACK_UNAVAILABLE -> R.string.preview_error_pack
            null -> R.string.preview_error_generic
        }
        _uiState.update { it.copy(busy = false, message = UiText(message)) }
    }

    /**
     * Makes the sticker into its pack, as set on screen. Throws [StickerException] or any other
     * error when it cannot be made.
     */
    suspend fun makeSticker(onProgress: (Float) -> Unit): StickerMaker.Result {
        val current = _uiState.value
        val packId = checkNotNull(current.pack?.id)
        val result = withContext(Dispatchers.Default) {
            val endMs = current.startMs + current.windowMs
            val custom = current.customSound
            val soundClip = when {
                !current.soundOn -> null
                custom != null -> StickerSound.Clip(
                    custom.file,
                    current.customStartMs,
                    current.customStartMs + current.customLengthMs,
                    current.customOffsetMs
                )
                current.waveform != null -> StickerSound.Clip(file, current.startMs, endMs)
                else -> null
            }
            if (isPhoto) {
                val subject = if (current.edits.subject) {
                    withContext(drawing) {
                        subjectMask?.copy(Bitmap.Config.ALPHA_8, false)
                    }
                } else {
                    null
                }
                try {
                    return@withContext stickerMaker.makeStill(
                        file,
                        packId,
                        soundClip,
                        current.framing,
                        current.edits,
                        typeface(current.edits),
                        subject
                    )
                } finally {
                    subject?.recycle()
                }
            }
            stickerMaker.make(
                file,
                current.startMs,
                endMs,
                packId,
                soundClip,
                current.framing,
                current.edits,
                typeface(current.edits),
                onProgress
            )
        }
        settings.setLastPackId(result.pack.id)
        return result
    }

    fun hasGalleryCopy(): Boolean = recordings.hasGalleryCopy(file)

    fun deleteRecording(alsoFromGallery: Boolean) {
        viewModelScope.launch {
            withContext(Dispatchers.IO) { recordings.delete(file, alsoFromGallery) }
            _uiState.update { it.copy(deleted = true) }
        }
    }
}

/** The file of each font of the writing. */
fun fontResource(font: StickerFont): Int = when (font) {
    StickerFont.CLASSIC -> R.font.manrope_extrabold
    StickerFont.COMIC -> R.font.bangers
    StickerFont.SCRIPT -> R.font.pacifico
    StickerFont.MARKER -> R.font.permanent_marker
    StickerFont.TALL -> R.font.bebas_neue
    StickerFont.PIXEL -> R.font.silkscreen
}
