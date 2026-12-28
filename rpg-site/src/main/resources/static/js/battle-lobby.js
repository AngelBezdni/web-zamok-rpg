const battleUrl = id => '/cards/battle/' + id;
let openedBattleId = null;

function openBattleWindow(id) {
    if (!id) return null;
    const win = window.open(
        battleUrl(id),
        'cruel-world-battle',
        'popup=yes,width=1440,height=900,resizable=yes,scrollbars=no'
    );
    if (!win) {
        const box = document.getElementById('battleReady');
        if (box) box.hidden = false;
    }
    return win;
}

function battleIdFromUrl(url) {
    try {
        const path = new URL(url, location.origin).pathname;
        const match = path.match(/\/cards\/battle\/([0-9a-fA-F-]{36})$/);
        return match ? match[1] : null;
    } catch (ex) {
        return null;
    }
}

document.querySelectorAll('form.js-match').forEach(form => {
    form.addEventListener('submit', async event => {
        event.preventDefault();
        const body = new FormData(form);
        const response = await fetch(form.action, {
            method: 'POST',
            body,
            credentials: 'same-origin',
            redirect: 'follow'
        });
        const id = battleIdFromUrl(response.url);
        if (id) openBattleWindow(id);
        location.reload();
    });
});

const openButton = document.getElementById('openBattle');
if (openButton) {
    openedBattleId = openButton.dataset.battle;
    openButton.addEventListener('click', () => openBattleWindow(openButton.dataset.battle));
    openBattleWindow(openButton.dataset.battle);
}

async function pollLobby() {
    try {
        const response = await fetch('/cards/battle/lobby-state', { credentials: 'same-origin' });
        if (!response.ok) return;
        const data = await response.json();
        if (data.activePublicId) {
            const box = document.getElementById('battleReady');
            if (box) {
                box.hidden = false;
                let button = document.getElementById('openBattle');
                if (!button) {
                    button = document.createElement('button');
                    button.type = 'button';
                    button.id = 'openBattle';
                    button.textContent = 'Открыть окно боя';
                    box.appendChild(button);
                    button.addEventListener('click', () => openBattleWindow(button.dataset.battle));
                }
                button.dataset.battle = data.activePublicId;
            }
            if (openedBattleId !== data.activePublicId) {
                openedBattleId = data.activePublicId;
                openBattleWindow(data.activePublicId);
            }
        }
    } catch (ex) {
        // lobby stays usable if a poll fails
    }
}

setInterval(pollLobby, 3000);
