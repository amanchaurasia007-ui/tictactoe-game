/**
 * Main game logic for Tic Tac Toe
 */
let currentGame = null;
let currentMode = 'multiplayer';
let aiDifficulty = 'medium';
let isPlayer1Turn = true; // X goes first

/**
 * Start a multiplayer game
 */
async function startMultiplayer() {
    hideAllScreens();

    const result = await api.newGame('multiplayer', 'medium');
    currentGame = result;

    showScreen('game');
    renderBoard();
    updateTurnIndicator('X');
}

/**
 * Show AI mode selection screen
 */
function showAIMode() {
    currentMode = 'ai';
    hideAllScreens();

    const modal = document.createElement('div');
    modal.className = 'modal-overlay';
    modal.innerHTML = `
        <div class="modal">
            <h2>Select AI Difficulty</h2>
            <button class="btn btn-primary" onclick="startAI('easy')">Easy - Random Moves</button>
            <button class="btn btn-secondary" style="margin-top: 0.5rem;" onclick="startAI('medium')">Medium - Strategic</button>
            <button class="btn btn-secondary" style="margin-top: 0.5rem;" onclick="startAI('hard')">Hard - Optimal</button>
        </div>
    `;
    document.body.appendChild(modal);
}

/**
 * Start AI game
 */
async function startAI(difficulty) {
    aiDifficulty = difficulty;

    // Remove modal
    document.querySelectorAll('.modal-overlay').forEach(el => el.remove());

    const result = await api.newGame('ai', difficulty);
    currentGame = result;

    showScreen('game');
    renderBoard();

    // AI plays first if X, player goes first if O
    if (difficulty === 'hard') {
        // In hard mode, O (player) always goes first as X
        updateTurnIndicator('X');
    } else {
        updateTurnIndicator('X');
    }
}

/**
 * Handle cell click
 */
async function handleCellClick(index) {
    if (!currentGame || currentGame.status !== 'active') return;

    const cell = document.querySelector(`[data-cell-index="${index}"]`);
    if (cell.classList.contains('disabled')) return;

    // Determine if it's the player's turn
    const gameState = await api.getGameState(currentGame.gameId);

    // In multiplayer, players alternate
    // In AI mode, player is always X
    const isPlayerTurn = currentMode === 'multiplayer' ? isPlayer1Turn : true;

    if (!isPlayerTurn && currentMode === 'ai') {
        return; // Let AI play
    }

    const result = await api.makeMove(currentGame.gameId, index);
    currentGame = { ...currentGame, ...result };

    renderBoard();
    updateTurnIndicator(result.currentTurn);
    checkGameEnd();

    // If AI's turn, make AI move after a brief delay
    if (currentMode === 'ai' && result.status === 'active') {
        setTimeout(async () => {
            await makeAIMove();
        }, 300);
    }
}

/**
 * Make AI move
 */
async function makeAIMove() {
    if (!currentGame || currentGame.status !== 'active') return;

    const result = await api.getAIMove(currentGame.gameId);
    currentGame = { ...currentGame, ...result };

    renderBoard();
    updateTurnIndicator(result.currentTurn);
    checkGameEnd();
}

/**
 * Render the game board
 */
function renderBoard() {
    const boardContainer = document.querySelector('.board');
    if (!boardContainer) return;

    if (!currentGame || !currentGame.board) return;

    boardContainer.innerHTML = '';

    for (let i = 0; i < 9; i++) {
        const cell = document.createElement('div');
        cell.className = 'cell';
        cell.dataset.cellIndex = i;
        cell.classList.add(`disabled`);

        if (currentGame.board[i] === 'X') {
            cell.textContent = 'X';
            cell.classList.add('x');
        } else if (currentGame.board[i] === 'O') {
            cell.textContent = 'O';
            cell.classList.add('o');
        } else {
            cell.classList.remove('disabled');
            cell.addEventListener('click', () => handleCellClick(i));
        }

        cell.addEventListener('click', () => handleCellClick(i));
        boardContainer.appendChild(cell);
    }
}

/**
 * Update turn indicator
 */
function updateTurnIndicator(player) {
    const indicator = document.querySelector('.current-turn');
    if (!indicator) return;

    indicator.textContent = player;
    indicator.className = `current-turn turn-${player.toLowerCase()}`;
}

/**
 * Check for game end
 */
function checkGameEnd() {
    if (!currentGame) return;

    const messageEl = document.querySelector('.game-message');
    if (messageEl) messageEl.remove();

    if (currentGame.status === 'win') {
        showMessage(`Player ${currentGame.winner} wins!`, 'win');
        document.querySelectorAll('.cell').forEach(cell => {
            cell.classList.add('disabled');
        });
    } else if (currentGame.status === 'draw') {
        showMessage("It's a draw!", 'draw');
        document.querySelectorAll('.cell').forEach(cell => {
            cell.classList.add('disabled');
        });
    }
}

/**
 * Show game message
 */
function showMessage(text, type) {
    const messageEl = document.createElement('div');
    messageEl.className = `game-message ${type}`;
    messageEl.textContent = text;
    messageEl.style.textAlign = 'center';
    messageEl.style.padding = '1rem';
    messageEl.style.borderRadius = '8px';
    messageEl.style.marginBottom = '1rem';
    messageEl.style.fontWeight = '600';

    if (type === 'win') {
        messageEl.style.background = 'rgba(16, 185, 129, 0.1)';
        messageEl.style.color = '#10b981';
    } else {
        messageEl.style.background = 'rgba(94, 214, 222, 0.1)';
        messageEl.style.color = '#5ee7ff';
    }

    document.querySelector('.game-container')?.prepend(messageEl);
}

/**
 * Show statistics screen
 */
async function showStatistics() {
    hideAllScreens();

    const stats = await api.getStatistics();
    renderStatistics(stats);
    showScreen('stats');
}

/**
 * Render statistics
 */
function renderStatistics(stats) {
    const container = document.querySelector('.stats-container');
    if (!container) return;

    const overall = stats.overall;
    const difficulty = stats.byDifficulty;

    container.innerHTML = `
        <h2>Game Statistics</h2>

        <div class="stats-grid">
            <div class="stat-card">
                <div class="stat-value">${overall.totalGames}</div>
                <div class="stat-label">Total Games</div>
            </div>
            <div class="stat-card">
                <div class="stat-value" style="color: #10b981;">${overall.wins}</div>
                <div class="stat-label">Wins</div>
            </div>
            <div class="stat-card">
                <div class="stat-value" style="color: #ef4444;">${overall.losses}</div>
                <div class="stat-label">Losses</div>
            </div>
            <div class="stat-card">
                <div class="stat-value">${overall.draws}</div>
                <div class="stat-label">Draws</div>
            </div>
            <div class="stat-card">
                <div class="stat-value">${difficulty.medium.winPercentage}%</div>
                <div class="stat-label">Win Rate (AI Med)</div>
            </div>
        </div>

        <div class="difficulty-stats">
            <h3>By Difficulty</h3>

            <div class="difficulty-row">
                <span class="difficulty-label">Easy</span>
                <span class="difficulty-value">${difficulty.easy.totalGames} games • ${difficulty.easy.wins} wins</span>
            </div>

            <div class="difficulty-row">
                <span class="difficulty-label">Medium</span>
                <span class="difficulty-value">${difficulty.medium.totalGames} games • ${difficulty.medium.wins} wins</span>
            </div>

            <div class="difficulty-row">
                <span class="difficulty-label">Hard</span>
                <span class="difficulty-value">${difficulty.hard.totalGames} games • ${difficulty.hard.wins} wins</span>
            </div>
        </div>

        <button class="btn btn-outline" onclick="resetStatistics()">Reset All Statistics</button>
    `;
}

/**
 * Show settings screen
 */
function showSettings() {
    hideAllScreens();

    const themes = themeManager.getThemeOptions();
    const currentTheme = themeManager.getCurrentTheme();

    document.querySelector('.settings-container').innerHTML = `
        <h2>Settings</h2>

        <div class="settings-section">
            <h3>Theme Selection</h3>
            <div class="radio-group">
                ${themes.map(t => `
                    <label class="radio-option" onclick="setTheme('${t.value}')">
                        <input type="radio" name="theme" class="radio-input" ${t.value === currentTheme ? 'checked' : ''}>
                        <div>
                            <strong>${t.label}</strong>
                            <div style="color: var(--text-secondary); font-size: 0.85rem;">${t.description}</div>
                        </div>
                    </label>
                `).join('')}
            </div>
        </div>
    `;

    showScreen('settings');
}

/**
 * Set theme
 */
function setTheme(theme) {
    themeManager.applyTheme(theme);
    showSettings(); // Refresh settings to show checked state
}

/**
 * Reset statistics
 */
async function resetStatistics() {
    if (confirm('Are you sure you want to reset all statistics?')) {
        await api.resetStatistics();
        showStatistics();
    }
}

/**
 * Hide all screens
 */
function hideAllScreens() {
    document.querySelectorAll('.screen').forEach(screen => {
        screen.classList.remove('active');
    });
    document.querySelectorAll('.modal-overlay').forEach(el => el.remove());
}

/**
 * Show a specific screen
 */
function showScreen(screenId) {
    hideAllScreens();
    const screen = document.getElementById(screenId);
    if (screen) {
        screen.classList.add('active');
    }
}

/**
 * Go back to home
 */
function goToHome() {
    currentGame = null;
    hideAllScreens();
    showScreen('home');
}

// Initialize theme on page load
document.addEventListener('DOMContentLoaded', () => {
    themeManager.initializeTheme();
});

/**
 * Reset the current game
 */
async function resetGame() {
    if (!currentGame || !currentGame.gameId) return;
    await api.resetGame(currentGame.gameId);
    currentGame = await api.newGame(currentMode, aiDifficulty);
    renderBoard();
    updateTurnIndicator('X');
}

/**
 * Go back to home
 */
function goToHome() {
    currentGame = null;
    hideAllScreens();
    showScreen('home');
}

// Initialize theme on page load
document.addEventListener('DOMContentLoaded', () => {
    themeManager.initializeTheme();
});

// Global functions for onclick handlers
window.startMultiplayer = startMultiplayer;
window.showAIMode = showAIMode;
window.startAI = startAI;
window.showStatistics = showStatistics;
window.showSettings = showSettings;
window.resetStatistics = resetStatistics;
window.setTheme = setTheme;
window.goToHome = goToHome;
window.handleCellClick = handleCellClick;
window.resetGame = resetGame;