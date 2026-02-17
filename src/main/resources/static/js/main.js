/**
 * RevPlay Main App JavaScript
 * Handles API calls, song loading, and UI interactions
 */

// API Base URL
const API_BASE = '/api';

// JWT Token from localStorage
let jwtToken = localStorage.getItem('jwtToken');

/**
 * Set JWT token
 */
function setAuthToken(token) {
    jwtToken = token;
    localStorage.setItem('jwtToken', token);
}

/**
 * Get authorization headers
 */
function getAuthHeaders() {
    const headers = {
        'Content-Type': 'application/json'
    };

    if (jwtToken) {
        headers['Authorization'] = `Bearer ${jwtToken}`;
    }

    return headers;
}

/**
 * Fetch all songs
 */
async function loadSongs() {
    try {
        const response = await fetch(`${API_BASE}/songs`, {
            headers: getAuthHeaders()
        });

        if (response.ok) {
            const songs = await response.json();
            displaySongs(songs, 'songsContainer');

            // Set as player playlist
            if (window.player && songs.length > 0) {
                window.player.setPlaylist(songs, 0);
            }
        }
    } catch (error) {
        console.error('Error loading songs:', error);
    }
}

/**
 * Display songs in grid
 */
function displaySongs(songs, containerId) {
    const container = document.getElementById(containerId);
    if (!container) return;

    if (songs.length === 0) {
        container.innerHTML = `
            <div style="grid-column: 1 / -1; text-align: center; padding: 3rem; color: var(--text-secondary);">
                <i class="fas fa-music" style="font-size: 3rem; margin-bottom: 1rem; opacity: 0.3;"></i>
                <p>No songs found</p>
            </div>
        `;
        return;
    }

    container.innerHTML = songs.map((song, index) => `
        <div class="song-card" onclick="playSongFromList(${index})">
            <div class="song-card__cover">
                ${song.coverArt ?
            `<img src="${song.coverArt}" alt="${song.title}">` :
            `<div style="width: 100%; height: 100%; background: linear-gradient(135deg, #333 0%, #1a1a1a 100%); display: flex; align-items: center; justify-content: center; font-size: 3rem; color: #555;">
                        <i class="fas fa-music"></i>
                    </div>`
        }
                <button class="play-button" onclick="event.stopPropagation(); playSongFromList(${index})">
                    <i class="fas fa-play"></i>
                </button>
                <button class="favorite-button ${song.isFavorite ? 'active' : ''}" onclick="event.stopPropagation(); toggleFavorite(${song.id})">
                    <i class="${song.isFavorite ? 'fas' : 'far'} fa-heart"></i>
                </button>
            </div>
            <div class="song-card__title">${escapeHtml(song.title)}</div>
            <div class="song-card__artist">${escapeHtml(song.artistName)}</div>
        </div>
    `).join('');
}

/**
 * Play song by ID
 */
async function playSongById(songId) {
    try {
        const response = await fetch(`${API_BASE}/songs/${songId}`, {
            headers: getAuthHeaders()
        });

        if (response.ok) {
            const song = await response.json();
            if (window.player) {
                window.player.playSong(song);
            }
        }
    } catch (error) {
        console.error('Error playing song:', error);
    }
}

/**
 * Play song from current list
 */
function playSongFromList(index) {
    if (window.player && window.player.playlist.length > index) {
        window.player.currentIndex = index;
        window.player.playSong(window.player.playlist[index]);
    }
}

/**
 * Search songs
 */
async function searchSongs(keyword) {
    if (!keyword || keyword.trim().length === 0) {
        loadSongs();
        return;
    }

    try {
        const response = await fetch(`${API_BASE}/songs/search?q=${encodeURIComponent(keyword)}`, {
            headers: getAuthHeaders()
        });

        if (response.ok) {
            const songs = await response.json();
            displaySongs(songs, 'songsContainer');

            // Update playlist
            if (window.player) {
                window.player.playlist = songs;
            }
        }
    } catch (error) {
        console.error('Error searching songs:', error);
    }
}

/**
 * Load songs by genre
 */
async function loadSongsByGenre(genre) {
    try {
        const response = await fetch(`${API_BASE}/songs/genre/${encodeURIComponent(genre)}`, {
            headers: getAuthHeaders()
        });

        if (response.ok) {
            const songs = await response.json();
            displaySongs(songs, 'songsContainer');

            if (window.player) {
                window.player.playlist = songs;
            }
        }
    } catch (error) {
        console.error('Error loading songs by genre:', error);
    }
}

/**
 * Toggle favorite
 */
async function toggleFavorite(songId) {
    if (!jwtToken) {
        alert('Please login to add favorites');
        window.location.href = '/login';
        return;
    }

    try {
        const response = await fetch(`${API_BASE}/favorites/toggle/${songId}`, {
            method: 'POST',
            headers: getAuthHeaders()
        });

        if (response.ok) {
            // Reload current view to update UI
            const path = window.location.pathname;
            if (path === '/favorites') {
                loadFavorites();
            } else if (path === '/history') {
                loadHistory();
            } else {
                loadSongs(); // Default behavior (browse/home)
            }
        }
    } catch (error) {
        console.error('Error toggling favorite:', error);
    }
}

/**
 * Escape HTML to prevent XSS
 */
function escapeHtml(text) {
    const map = {
        '&': '&amp;',
        '<': '&lt;',
        '>': '&gt;',
        '"': '&quot;',
        "'": '&#039;'
    };
    return text.replace(/[&<>"']/g, m => map[m]);
}

/**
 * Show loading indicator
 */
function showLoading(containerId) {
    const container = document.getElementById(containerId);
    if (container) {
        container.innerHTML = `
            <div style="grid-column: 1 / -1; text-align: center; padding: 3rem;">
                <div class="loading"></div>
                <p style="margin-top: 1rem; color: var(--text-secondary);">Loading songs...</p>
            </div>
        `;
    }
}

/**
 * Show error message
 */
function showError(message, containerId) {
    const container = document.getElementById(containerId);
    if (container) {
        container.innerHTML = `
            <div style="grid-column: 1 / -1; text-align: center; padding: 3rem;">
                <i class="fas fa-exclamation-circle" style="font-size: 3rem; color: var(--error); margin-bottom: 1rem;"></i>
                <p style="color: var(--text-secondary);">${message}</p>
            </div>
        `;
    }
}

/**
 * Initialize search functionality
 */
function initializeSearch() {
    const searchInput = document.getElementById('searchInput');
    if (searchInput) {
        let searchTimeout;

        searchInput.addEventListener('input', (e) => {
            clearTimeout(searchTimeout);
            searchTimeout = setTimeout(() => {
                searchSongs(e.target.value);
            }, 500); // Debounce 500ms
        });
    }
}

/**
 * Initialize sidebar active link
 */
function initializeSidebar() {
    const currentPath = window.location.pathname;
    const navLinks = document.querySelectorAll('.nav-link');

    navLinks.forEach(link => {
        const href = link.getAttribute('href');
        if (href === currentPath) {
            link.classList.add('active');
        } else {
            link.classList.remove('active');
        }
    });
}

/**
 * Format duration (seconds to MM:SS)
 */
function formatDuration(seconds) {
    const mins = Math.floor(seconds / 60);
    const secs = seconds % 60;
    return `${mins}:${secs.toString().padStart(2, '0')}`;
}

/**
 * Initialize app
 */
document.addEventListener('DOMContentLoaded', () => {
    console.log('RevPlay initialized');

    // Initialize components
    initializeSearch();
    initializeSidebar();

    // Load content based on current route
    const path = window.location.pathname;

    if (path === '/' || path === '/browse') {
        showLoading('songsContainer');
        loadSongs();
    } else if (path === '/playlists') {
        loadPlaylists();
    } else if (path.match(/^\/playlists\/\d+$/)) {
        if (typeof window.PRELOADED_PLAYLIST_ID !== 'undefined') {
            loadPlaylistDetails(window.PRELOADED_PLAYLIST_ID);
        } else {
            const id = path.split('/').pop();
            loadPlaylistDetails(id);
        }
    } else if (path === '/favorites') {
        loadFavorites();
    } else if (path === '/history') {
        loadHistory();
    } else if (path === '/artist/dashboard') {
        loadArtistStats();
    }

    // Mobile menu toggle (for future implementation)
    const menuToggle = document.getElementById('menuToggle');
    if (menuToggle) {
        menuToggle.addEventListener('click', () => {
            document.querySelector('.sidebar').classList.toggle('open');
        });
    }
});

// Export functions for global use
window.loadSongs = loadSongs;
window.searchSongs = searchSongs;
window.loadSongsByGenre = loadSongsByGenre;
window.playSongById = playSongById;
window.playSongFromList = playSongFromList;
window.toggleFavorite = toggleFavorite;
window.setAuthToken = setAuthToken;
window.loadPlaylists = loadPlaylists;
window.loadFavorites = loadFavorites;
window.loadHistory = loadHistory;
window.loadPlaylistDetails = loadPlaylistDetails;


/**
 * Load User Playlists
 */
async function loadPlaylists() {
    console.log('Loading playlists...');
    const container = document.getElementById('playlistsContainer');
    if (!container) return;

    // Check auth
    const token = localStorage.getItem('jwtToken');
    if (!token) {
        container.innerHTML = `
            <div style="grid-column: 1 / -1; text-align: center; padding: 4rem; color: var(--text-secondary);">
                <i class="fas fa-lock" style="font-size: 3rem; margin-bottom: 1rem; opacity: 0.3;"></i>
                <p>Please <a href="/login" style="color: var(--accent-primary);">login</a> to view your playlists</p>
            </div>`;
        return;
    }

    try {
        const response = await fetch(`${API_BASE}/playlists`, {
            headers: getAuthHeaders()
        });

        if (response.ok) {
            const playlists = await response.json();

            if (playlists.length === 0) {
                container.innerHTML = `
                    <div style="grid-column: 1 / -1; text-align: center; padding: 4rem; color: var(--text-secondary);">
                        <i class="fas fa-music" style="font-size: 3rem; margin-bottom: 1rem; opacity: 0.3;"></i>
                        <p>Create your first playlist to get started!</p>
                    </div>`;
                return;
            }

            container.innerHTML = playlists.map(playlist => `
                <div class="song-card" onclick="location.href='/playlists/${playlist.id}'">
                    <div class="song-card__cover" style="background: linear-gradient(45deg, #333, #222);">
                        <div style="display:flex; justify-content:center; align-items:center; height:100%; font-size: 2rem; color: #555;">
                            <i class="fas fa-music"></i>
                        </div>
                    </div>
                    <div class="song-card__title">${escapeHtml(playlist.name)}</div>
                    <div class="song-card__artist">${playlist.songCount} songs</div>
                </div>
            `).join('');
        }
    } catch (error) {
        console.error('Error loading playlists:', error);
        container.innerHTML = `<div style="color: var(--error);">Error loading playlists</div>`;
    }
}

/**
 * Load User Favorites
 */
async function loadFavorites() {
    console.log('Loading favorites...');
    const container = document.getElementById('favoritesList');
    if (!container) return; // Not on favorites page

    const token = localStorage.getItem('jwtToken');
    if (!token) {
        window.location.href = '/login';
        return;
    }

    try {
        const response = await fetch(`${API_BASE}/favorites`, {
            headers: getAuthHeaders()
        });

        if (response.ok) {
            const songs = await response.json();

            // Remove existing rows (keep header if complex, but here simplistic approach)
            // Easier: Rebuild the whole list content including header

            let html = `
                <div style="display: grid; grid-template-columns: 40px 1fr 1fr 100px 60px; padding: 0.5rem 1rem; color: var(--text-secondary); border-bottom: 1px solid rgba(255,255,255,0.1); font-size: 0.9rem; margin-bottom: 0.5rem;">
                    <span>#</span>
                    <span>Title</span>
                    <span>Artist</span>
                    <span><i class="fas fa-clock"></i></span>
                    <span></span>
                </div>
            `;

            if (songs.length === 0) {
                html += `
                    <div id="emptyFavorites" style="text-align: center; padding: 4rem; color: var(--text-secondary);">
                        <i class="fas fa-heart-crack" style="font-size: 3rem; margin-bottom: 1rem; opacity: 0.3;"></i>
                        <p>No favorites yet. Go explore!</p>
                        <a href="/browse" class="btn btn-primary" style="margin-top: 1rem;">Browse Music</a>
                    </div>
                `;
            } else {
                html += songs.map((song, index) => `
                    <div class="playlist-row" onclick="playSongFromList(${index})">
                        <span style="grid-column: 1;">${index + 1}</span>
                        <div style="display: flex; align-items: center; gap: 1rem; grid-column: 2;">
                            <img src="${song.coverArt || 'https://via.placeholder.com/40'}" alt="${escapeHtml(song.title)}">
                            <span style="font-weight: 500; white-space: nowrap; overflow: hidden; text-overflow: ellipsis;">${escapeHtml(song.title)}</span>
                        </div>
                        <span style="color: var(--text-secondary); grid-column: 3;">${escapeHtml(song.artistName)}</span>
                        <span style="color: var(--text-secondary); grid-column: 4;">${formatDuration(song.durationSeconds)}</span>
                        <button onclick="event.stopPropagation(); toggleFavorite(${song.id})" style="background: none; border: none; color: var(--accent-primary); cursor: pointer; grid-column: 5;">
                            <i class="fas fa-heart"></i>
                        </button>
                    </div>
                `).join('');

                // Set player playlist
                if (window.player) {
                    window.player.playlist = songs;
                }
            }

            container.innerHTML = html;
        }
    } catch (error) {
        console.error('Error loading favorites:', error);
    }
}


/**
 * Load History
 */
async function loadHistory() {
    console.log('Loading history...');
    const container = document.getElementById('historyList');
    if (!container) return; // Not on history page

    const token = localStorage.getItem('jwtToken');
    if (!token) {
        window.location.href = '/login';
        return;
    }

    try {
        const response = await fetch(`${API_BASE}/history`, {
            headers: getAuthHeaders()
        });

        if (response.ok) {
            const songs = await response.json();

            // Build HTML
            let html = `
                <div style="display: grid; grid-template-columns: 40px 1fr 1fr 100px 60px; padding: 0.5rem 1rem; color: var(--text-secondary); border-bottom: 1px solid rgba(255,255,255,0.1); font-size: 0.9rem; margin-bottom: 0.5rem;">
                    <span>#</span>
                    <span>Title</span>
                    <span>Artist</span>
                    <span><i class="fas fa-clock"></i></span>
                    <span></span>
                </div>
            `;

            if (songs.length === 0) {
                html += `
                    <div id="emptyHistory" style="text-align: center; padding: 4rem; color: var(--text-secondary);">
                        <i class="fas fa-history" style="font-size: 3rem; margin-bottom: 1rem; opacity: 0.3;"></i>
                        <p>No listening history yet.</p>
                        <a href="/browse" class="btn btn-primary" style="margin-top: 1rem;">Browse Music</a>
                    </div>
                `;
            } else {
                html += songs.map((song, index) => `
                    <div class="playlist-row" onclick="playSongFromList(${index})">
                        <span style="grid-column: 1;">${index + 1}</span>
                        <div style="display: flex; align-items: center; gap: 1rem; grid-column: 2;">
                            <img src="${song.coverArt || 'https://via.placeholder.com/40'}" alt="${escapeHtml(song.title)}">
                            <span style="font-weight: 500; white-space: nowrap; overflow: hidden; text-overflow: ellipsis;">${escapeHtml(song.title)}</span>
                        </div>
                        <span style="color: var(--text-secondary); grid-column: 3;">${escapeHtml(song.artistName)}</span>
                        <span style="color: var(--text-secondary); grid-column: 4;">${formatDuration(song.durationSeconds)}</span>
                        <button onclick="event.stopPropagation(); toggleFavorite(${song.id})" style="background: none; border: none; color: ${song.isFavorite ? 'var(--accent-primary)' : 'var(--text-secondary)'}; cursor: pointer; grid-column: 5;">
                            <i class="${song.isFavorite ? 'fas' : 'far'} fa-heart"></i>
                        </button>
                    </div>
                `).join('');

                // Set player playlist
                if (window.player) {
                    window.player.playlist = songs;
                }
            }

            container.innerHTML = html;
        }
    } catch (error) {
        console.error('Error loading history:', error);
    }
}

/**
 * Load Artist Stats
 */
async function loadArtistStats() {
    console.log('Loading artist stats...');
    // Future implementation: fetch from /api/artist/stats
}


/**
 * Load Playlist Details
 */
async function loadPlaylistDetails(playlistId) {
    console.log('Loading playlist:', playlistId);
    const container = document.getElementById('playlistSongs');
    if (!container) return; // Not on details page

    const token = localStorage.getItem('jwtToken');
    if (!token) {
        window.location.href = '/login';
        return;
    }

    try {
        const response = await fetch(`${API_BASE}/playlists/${playlistId}`, {
            headers: getAuthHeaders()
        });

        if (response.ok) {
            const playlist = await response.json();

            // Update Header Info
            const nameEl = document.getElementById('playlistName');
            if (nameEl) nameEl.textContent = playlist.name;
            const descEl = document.getElementById('playlistDesc');
            if (descEl) descEl.textContent = playlist.description || '';
            const ownerEl = document.getElementById('playlistOwner');
            if (ownerEl) ownerEl.textContent = playlist.ownerName || 'User';
            const countEl = document.getElementById('playlistCount');
            if (countEl) countEl.textContent = `${playlist.songCount || 0} songs`;

            // Display Songs
            const songs = playlist.songs || [];

            // Build HTML
            let html = `
                <div style="display: grid; grid-template-columns: 40px 1fr 1fr 100px 60px; padding: 0.5rem 1rem; color: var(--text-secondary); border-bottom: 1px solid rgba(255,255,255,0.1); font-size: 0.9rem; margin-bottom: 0.5rem;">
                    <span>#</span>
                    <span>Title</span>
                    <span>Artist</span>
                    <span><i class="fas fa-clock"></i></span>
                    <span></span>
                </div>
            `;

            if (songs.length === 0) {
                html += `
                    <div style="text-align: center; padding: 4rem; color: var(--text-secondary);">
                        <i class="fas fa-music" style="font-size: 3rem; margin-bottom: 1rem; opacity: 0.3;"></i>
                        <p>No songs in this playlist yet.</p>
                        <a href="/browse" class="btn btn-primary" style="margin-top: 1rem;">Browse Music</a>
                    </div>
                `;
            } else {
                html += songs.map((song, index) => `
                    <div class="playlist-row" onclick="playSongFromList(${index})">
                        <span style="grid-column: 1;">${index + 1}</span>
                        <div style="display: flex; align-items: center; gap: 1rem; grid-column: 2;">
                            <img src="${song.coverArt || 'https://via.placeholder.com/40'}" alt="${escapeHtml(song.title)}">
                            <span style="font-weight: 500; white-space: nowrap; overflow: hidden; text-overflow: ellipsis;">${escapeHtml(song.title)}</span>
                        </div>
                        <span style="color: var(--text-secondary); grid-column: 3;">${escapeHtml(song.artistName)}</span>
                        <span style="color: var(--text-secondary); grid-column: 4;">${formatDuration(song.durationSeconds)}</span>
                        <button onclick="event.stopPropagation(); toggleFavorite(${song.id})" style="background: none; border: none; color: ${song.isFavorite ? 'var(--accent-primary)' : 'var(--text-secondary)'}; cursor: pointer; grid-column: 5;">
                            <i class="${song.isFavorite ? 'fas' : 'far'} fa-heart"></i>
                        </button>
                    </div>
                `).join('');

                // Set player playlist
                if (window.player) {
                    window.player.playlist = songs;
                }
            }
            container.innerHTML = html;

            // Bind Play Playlist button
            window.playPlaylist = function () {
                if (songs.length > 0 && window.player) {
                    window.player.setPlaylist(songs, 0);
                    window.player.playSong(songs[0]);
                }
            };

        } else {
            container.innerHTML = '<div style="color: var(--error);">Failed to load playlist</div>';
        }
    } catch (error) {
        console.error('Error loading playlistDetails:', error);
        if (container) container.innerHTML = '<div style="color: var(--error);">Error loading playlist</div>';
    }
}

/**
 * Global Logout
 */
window.logout = async function () {
    // Call server to clear cookie
    try {
        await fetch('/api/auth/logout', { method: 'POST' });
    } catch (e) {
        console.error("Logout error", e);
    }

    localStorage.removeItem('jwtToken');
    localStorage.removeItem('username');
    localStorage.removeItem('userRole');
    window.location.href = '/login?logout';
};
