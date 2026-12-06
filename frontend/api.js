/**
 * API wrapper for communicating with the Java backend
 */
const API_BASE = 'http://localhost:4567/api';

const api = {
    /**
     * Create a new game
     * @param {string} mode - 'multiplayer' or 'ai'
     * @param {string} difficulty - 'easy', 'medium', or 'hard' (only for AI mode)
     * @returns {Promise<Object>} Game response with gameId
     */
    async newGame(mode = 'multiplayer', difficulty = 'medium') {
        const response = await fetch(`${API_BASE}/game/new`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify({ mode, difficulty })
        });
        return await response.json();
    },

    /**
     * Make a move in the game
     * @param {string} gameId - The game ID
     * @param {number} cell - The cell index (0-8)
     * @returns {Promise<Object>} Move result
     */
    async makeMove(gameId, cell) {
        const response = await fetch(`${API_BASE}/game/move`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify({ gameId, cell })
        });
        return await response.json();
    },

    /**
     * Get AI move
     * @param {string} gameId - The game ID
     * @returns {Promise<Object>} AI move result
     */
    async getAIMove(gameId) {
        const response = await fetch(`${API_BASE}/game/ai-move`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify({ gameId })
        });
        return await response.json();
    },

    /**
     * Get game status
     * @param {string} gameId - The game ID
     * @returns {Promise<Object>} Game state
     */
    async getGameState(gameId) {
        const response = await fetch(`${API_BASE}/game/${gameId}`);
        return await response.json();
    },

    /**
     * Reset a game
     * @param {string} gameId - The game ID
     * @returns {Promise<Object>} Reset result
     */
    async resetGame(gameId) {
        const response = await fetch(`${API_BASE}/game/reset`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify({ gameId })
        });
        return await response.json();
    },

    /**
     * Get all statistics
     * @returns {Promise<Object>} Statistics object
     */
    async getStatistics() {
        const response = await fetch(`${API_BASE}/stats`);
        return await response.json();
    },

    /**
     * Reset all statistics
     * @returns {Promise<Object>} Reset result
     */
    async resetStatistics() {
        const response = await fetch(`${API_BASE}/stats/reset`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'
            }
        });
        return await response.json();
    }
};

/**
 * Theme management
 */
const themeManager = {
    applyTheme(themeName) {
        document.body.className = ''; // Remove existing theme class
        if (themeName !== 'standard') {
            document.body.classList.add(`theme-${themeName}`);
        }
        localStorage.setItem('tictactoe-theme', themeName);
    },

    getCurrentTheme() {
        return localStorage.getItem('tictactoe-theme') || 'standard';
    },

    initializeTheme() {
        const theme = this.getCurrentTheme();
        this.applyTheme(theme);
    },

    getThemeOptions() {
        return [
            { value: 'standard', label: 'Standard', description: 'Clean modern interface' },
            { value: 'neon', label: 'Neon', description: 'Dark gaming theme with glow effects' },
            { value: 'blackboard', label: 'Blackboard', description: 'Classic classroom style' },
            { value: 'dark', label: 'Dark', description: 'Minimal dark interface' },
            { value: 'light', label: 'Light', description: 'Clean light background' }
        ];
    }
};