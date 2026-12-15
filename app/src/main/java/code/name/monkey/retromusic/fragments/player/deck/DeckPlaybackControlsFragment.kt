package code.name.monkey.retromusic.fragments.player.deck

import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.ImageButton
import android.widget.TextView
import code.name.monkey.retromusic.R
import code.name.monkey.retromusic.databinding.FragmentDeckPlaybackControlsBinding
import code.name.monkey.retromusic.extensions.applyColor
import code.name.monkey.retromusic.fragments.base.AbsPlayerControlsFragment
import code.name.monkey.retromusic.fragments.base.goToAlbum
import code.name.monkey.retromusic.helper.MusicPlayerRemote
import code.name.monkey.retromusic.util.ArtistSeparator
import code.name.monkey.retromusic.util.color.MediaNotificationProcessor
import com.google.android.material.slider.Slider

/** Sidephone fork: controls for the "Deck" (LockDeck-style) now playing screen. */
class DeckPlaybackControlsFragment :
    AbsPlayerControlsFragment(R.layout.fragment_deck_playback_controls) {

    private var _binding: FragmentDeckPlaybackControlsBinding? = null
    private val binding get() = _binding!!

    override val progressSlider: Slider
        get() = binding.progressSlider

    override val shuffleButton: ImageButton
        get() = binding.shuffleButton

    override val repeatButton: ImageButton
        get() = binding.repeatButton

    override val nextButton: ImageButton
        get() = binding.nextButton

    override val previousButton: ImageButton
        get() = binding.previousButton

    override val songTotalTime: TextView
        get() = binding.songTotalTime

    override val songCurrentProgress: TextView
        get() = binding.songCurrentProgress

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentDeckPlaybackControlsBinding.bind(view)
        binding.title.isSelected = true
        binding.title.setOnClickListener { goToAlbum(requireActivity()) }
        binding.playPauseButton.setOnClickListener {
            if (MusicPlayerRemote.isPlaying) {
                MusicPlayerRemote.pauseSong()
            } else {
                MusicPlayerRemote.resumePlaying()
            }
        }
        applyAccent(DeckColors.FALLBACK_ACCENT)
    }

    private fun updateSong() {
        val song = MusicPlayerRemote.currentSong
        binding.title.text = song.title
        binding.text.text = ArtistSeparator.split(song.artistName).joinToString(", ")
    }

    override fun onServiceConnected() {
        updatePlayPauseDrawableState()
        updateRepeatState()
        updateShuffleState()
        updateSong()
    }

    override fun onPlayingMetaChanged() {
        super.onPlayingMetaChanged()
        updateSong()
    }

    override fun onPlayStateChanged() {
        updatePlayPauseDrawableState()
    }

    override fun onRepeatModeChanged() {
        updateRepeatState()
    }

    override fun onShuffleModeChanged() {
        updateShuffleState()
    }

    override fun setColor(color: MediaNotificationProcessor) {
        applyAccent(DeckColors.accent(color.backgroundColor))
    }

    private fun applyAccent(accent: Int) {
        lastPlaybackControlsColor = Color.WHITE
        lastDisabledPlaybackControlsColor = 0x66FFFFFF
        binding.progressSlider.applyColor(accent)
        binding.progressSlider.trackInactiveTintList = ColorStateList.valueOf(0x40FFFFFF)
        binding.playPauseButton.backgroundTintList = ColorStateList.valueOf(accent)
        binding.playPauseButton.imageTintList = ColorStateList.valueOf(DeckColors.onColor(accent))
        updatePrevNextColor()
        updateRepeatState()
        updateShuffleState()
        volumeFragment?.setTintableColor(Color.WHITE)
    }

    private fun updatePlayPauseDrawableState() {
        binding.playPauseButton.setImageResource(
            if (MusicPlayerRemote.isPlaying) R.drawable.ic_pause else R.drawable.ic_play_arrow
        )
    }

    public override fun show() {}

    public override fun hide() {}

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
