/**
 * RevPlay Music Player
 * Handles playback, progress, volume, and queue management
 */

class MusicPlayer {
    constructor() {
        this.audio = document.getElementById('audioPlayer');
        this.currentSong = null;
        this.playlist = [];
        this.currentIndex = -1;
        this.isPlaying = false;
        this.isShuffle = false;
        this.repeatMode = 'none'; // 'none', 'all', 'one'
        
        this.initializeElements();
        this.attachEventListeners();
    }

    initializeElements() {
        // Player controls
        this.playPauseBtn = document.getElementById('playPauseBtn');
        this.prevBtn = document.getElementById('prevBtn');
        this.nextBtn = document.getElementById('nextBtn');
        this.shuffleBtn = document.getElementById('shuffleBtn');
        this.repeatBtn = document.getElementById('repeatBtn');

        // Progress
        this.progressBar = document.getElementById('progressBar');
        this.progressFill = document.getElementById('progressFill');
        this.currentTimeEl = document.getElementById('currentTime');
        this.totalTimeEl = document.getElementById('totalTime');

        // Volume
        this.volumeBtn = document.getElementById('volumeBtn');
        this.volumeSlider = document.getElementById('volumeSlider');
        this.volumeFill = document.getElementById('volumeFill');

        // Song info
        this.playerSongTitle = document.getElementById('playerSongTitle');
        this.playerArtistName = document.getElementById('playerArtistName');
        this.playerAlbumArt = document.getElementById('playerAlbumArt');

        // Set initial volume
        this.audio.volume = 0.7;
    }

    attachEventListeners() {
        // Play/Pause
        this.playPauseBtn.addEventListener('click', () => this.togglePlayPause());
        
        // Previous/Next
        this.prevBtn.addEventListener('click', () => this.playPrevious());
        this.nextBtn.addEventListener('click', () => this.playNext());

        // Shuffle/Repeat
        this.shuffleBtn.addEventListener('click', () => this.toggleShuffle());
        this.repeatBtn.addEventListener('click', () => this.toggleRepeat());

        // Progress bar
        this.progressBar.addEventListener('click', (e) => this.seek(e));

        // Volume
        this.volumeBtn.addEventListener('click', () => this.toggleMute());
        this.volumeSlider.addEventListener('click', (e) => this.setVolume(e));

        // Audio events
        this.audio.addEventListener('timeupdate', () => this.updateProgress());
        this.audio.addEventListener('ended', () => this.handleSongEnd());
        this.audio.addEventListener('loadedmetadata', () => this.updateDuration());
        this.audio.addEventListener('play', () => this.onPlay());
        this.audio.addEventListener('pause', () => this.onPause());
    }

    /**
     * Load and play a song
     */
    playSong(song) {
        this.currentSong = song;
        this.audio.src = song.audioUrl;
        this.updatePlayerUI();
        this.audio.play();
        
        // Track play count
        this.trackPlay(song.id);
    }

    /**
     * Toggle play/pause
     */
    togglePlayPause() {
        if (!this.audio.src) {
            alert('Please select a song to play');
            return;
        }

        if (this.isPlaying) {
            this.audio.pause();
        } else {
            this.audio.play();
        }
    }

    onPlay() {
        this.isPlaying = true;
        this.playPauseBtn.querySelector('i').className = 'fas fa-pause';
    }

    onPause() {
        this.isPlaying = false;
        this.playPauseBtn.querySelector('i').className = 'fas fa-play';
    }

    /**
     * Play previous song
     */
    playPrevious() {
        if (this.playlist.length === 0) return;

        this.currentIndex--;
        if (this.currentIndex < 0) {
            this.currentIndex = this.playlist.length - 1;
        }

        this.playSong(this.playlist[this.currentIndex]);
    }

    /**
     * Play next song
     */
    playNext() {
        if (this.playlist.length === 0) return;

        if (this.isShuffle) {
            const randomIndex = Math.floor(Math.random() * this.playlist.length);
            this.currentIndex = randomIndex;
        } else {
            this.currentIndex++;
            if (this.currentIndex >= this.playlist.length) {
                this.currentIndex = 0;
            }
        }

        this.playSong(this.playlist[this.currentIndex]);
    }

    /**
     * Handle song end
     */
    handleSongEnd() {
        if (this.repeatMode === 'one') {
            this.audio.play();
        } else if (this.repeatMode === 'all' || this.currentIndex < this.playlist.length - 1) {
            this.playNext();
        } else {
            this.isPlaying = false;
            this.playPauseBtn.querySelector('i').className = 'fas fa-play';
        }
    }

    /**
     * Toggle shuffle
    */
    toggleShuffle() {
        this.isShuffle = !this.isShuffle;
        if (this.isShuffle) {
            this.shuffleBtn.style.color = 'var(--accent-primary)';
        } else {
            this.shuffleBtn.style.color = '';
        }
    }

    /**
     * Toggle repeat mode
     */
    toggleRepeat() {
        const modes = ['none', 'all', 'one'];
        const currentModeIndex = modes.indexOf(this.repeatMode);
        this.repeatMode = modes[(currentModeIndex + 1) % modes.length];

        const icon = this.repeatBtn.querySelector('i');
        if (this.repeatMode === 'none') {
            this.repeatBtn.style.color = '';
            icon.className = 'fas fa-repeat';
        } else if (this.repeatMode === 'all') {
            this.repeatBtn.style.color = 'var(--accent-primary)';
            icon.className = 'fas fa-repeat';
        } else if (this.repeatMode === 'one') {
            this.repeatBtn.style.color = 'var(--accent-primary)';
            icon.className = 'fas fa-repeat-1';
        }
    }

    /**
     * Seek to position
     */
    seek(event) {
        const rect = this.progressBar.getBoundingClientRect();
        const percent = (event.clientX - rect.left) / rect.width;
        this.audio.currentTime = percent * this.audio.duration;
    }

    /**
     * Update progress bar
     */
    updateProgress() {
        if (this.audio.duration) {
            const percent = (this.audio.currentTime / this.audio.duration) * 100;
            this.progressFill.style.width = percent + '%';
            this.currentTimeEl.textContent = this.formatTime(this.audio.currentTime);
        }
    }

    /**
     * Update duration
     */
    updateDuration() {
        this.totalTimeEl.textContent = this.formatTime(this.audio.duration);
    }

    /**
     * Set volume
     */
    setVolume(event) {
        const rect = this.volumeSlider.getBoundingClientRect();
        const percent = (event.clientX - rect.left) / rect.width;
        this.audio.volume = Math.max(0, Math.min(1, percent));
        this.volumeFill.style.width = (percent * 100) + '%';
        this.updateVolumeIcon();
    }

    /**
     * Toggle mute
     */
    toggleMute() {
        if (this.audio.volume > 0) {
            this.previousVolume = this.audio.volume;
            this.audio.volume = 0;
            this.volumeFill.style.width = '0%';
        } else {
            this.audio.volume = this.previousVolume || 0.7;
            this.volumeFill.style.width = (this.audio.volume * 100) + '%';
        }
        this.updateVolumeIcon();
    }

    /**
     * Update volume icon
     */
    updateVolumeIcon() {
        const icon = this.volumeBtn.querySelector('i');
        if (this.audio.volume === 0) {
            icon.className = 'fas fa-volume-xmark';
        } else if (this.audio.volume < 0.5) {
            icon.className = 'fas fa-volume-low';
        } else {
            icon.className = 'fas fa-volume-high';
        }
    }

    /**
     * Update player UI
     */
    updatePlayerUI() {
        if (this.currentSong) {
            this.playerSongTitle.textContent = this.currentSong.title;
            this.playerArtistName.textContent = this.currentSong.artistName;
            
            if (this.currentSong.coverArt) {
                this.playerAlbumArt.src = this.currentSong.coverArt;
            } else {
                this.playerAlbumArt.src = 'https://via.placeholder.com/56';
            }
        }
    }

    /**
     * Add song to playlist
     */
    addToPlaylist(song) {
        this.playlist.push(song);
    }

    /**
     * Set playlist
     */
    setPlaylist(songs, startIndex = 0) {
        this.playlist = songs;
        this.currentIndex = startIndex;
        if (songs.length > 0) {
            this.playSong(songs[startIndex]);
        }
    }

    /**
     * Format time (seconds to MM:SS)
     */
    formatTime(seconds) {
        if (isNaN(seconds)) return '0:00';
        
        const mins = Math.floor(seconds / 60);
        const secs = Math.floor(seconds % 60);
        return `${mins}:${secs.toString().padStart(2, '0')}`;
    }

    /**
     * Track play count to server
     */
    async trackPlay(songId) {
        try {
            await fetch(`/api/songs/${songId}/play`, {
                method: 'POST',
                headers: {
                    'Authorization': 'Bearer ' + localStorage.getItem('jwtToken')
                }
            });
        } catch (error) {
            console.error('Error tracking play:', error);
        }
    }
}

// Initialize player
const player = new MusicPlayer();

// Make player globally accessible
window.player = player;
