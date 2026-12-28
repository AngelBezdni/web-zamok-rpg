const boot = window.battleBoot || {};
const battleId = boot.publicId;
const csrf = document.querySelector('meta[name="_csrf"]').content;
const csrfHeader = document.querySelector('meta[name="_csrf_header"]').content;

let state = {
    status: boot.status,
    myTurn: boot.myTurn,
    remainingMs: boot.remainingMs || 0,
    me: boot.me,
    enemy: boot.enemy,
    myHero: boot.myHero,
    enemyHero: boot.enemyHero,
    log: boot.log || [],
    chat: boot.chat || [],
    reward: boot.reward || null
};

let actorSlot = null;
let action = null;
let skillSlot = null;
let lastLogSize = state.log.length;
let tickHandle = null;

function headers() {
    return { [csrfHeader]: csrf };
}

async function post(path, fields) {
    const body = new FormData();
    Object.entries(fields || {}).forEach(([key, value]) => body.append(key, value));
    const response = await fetch(path, {
        method: 'POST',
        body,
        headers: headers(),
        credentials: 'same-origin'
    });
    const data = await response.json();
    if (!response.ok) {
        showError(data.error || 'Ход не принят.');
        return null;
    }
    applyState(data);
    return data;
}

function showError(text) {
    const box = document.getElementById('liveError');
    box.hidden = !text;
    box.textContent = text || '';
}

function turnsWord(turns) {
    const n = Math.abs(turns) % 100;
    const last = n % 10;
    if (n > 10 && n < 20) return turns + ' ходов';
    if (last === 1) return turns + ' ход';
    if (last >= 2 && last <= 4) return turns + ' хода';
    return turns + ' ходов';
}

function formatTime(ms) {
    const total = Math.max(0, Math.ceil(ms / 1000));
    const minutes = String(Math.floor(total / 60)).padStart(2, '0');
    const seconds = String(total % 60).padStart(2, '0');
    return minutes + ':' + seconds;
}

function paintIdentity(node, card) {
    [...node.classList].forEach(name => {
        if (name.startsWith('race-') || name.startsWith('rarity-')) node.classList.remove(name);
    });
    if (card && card.raceCode) node.classList.add('race-' + card.raceCode);
    if (card && card.rarity) node.classList.add('rarity-' + card.rarity);
}

function renderHero(node, hero, fallback) {
    if (!hero) {
        node.querySelector('h2').textContent = fallback;
        return;
    }
    paintIdentity(node, hero);
    node.querySelector('h2').textContent = hero.name;
    const muted = node.querySelector('.muted');
    if (muted) muted.textContent = (hero.raceName || '') + (hero.rarity ? ' · ' + hero.rarity : '');
    const hp = node.querySelector('p.hp');
    if (hp) hp.textContent = 'Стойкость ' + hero.hp + ' / ' + hero.maxHp;
    let art = node.querySelector('.portrait-art');
    if (hero.imageUrl) {
        if (!art) {
            art = document.createElement('img');
            art.className = 'portrait-art';
            node.insertBefore(art, node.querySelector('h2'));
        }
        art.src = hero.imageUrl;
        art.alt = hero.name;
        art.hidden = false;
    } else if (art) {
        art.hidden = true;
    }
}

function fighterButton(card, side, slot) {
    const button = document.createElement('button');
    button.type = 'button';
    button.className = 'fighter ' + (side === 'ALLY' ? 'ally' : 'enemy')
        + (card.raceCode ? ' race-' + card.raceCode : '')
        + (card.rarity ? ' rarity-' + card.rarity : '');
    button.dataset.side = side;
    button.dataset.slot = String(slot);
    if (card.hp <= 0) button.classList.add('dead');
    const curses = (card.curses || []).map(curse => {
        const effect = curse.kind === 'DOT'
            ? 'Тлен −' + curse.power + ' · ' + turnsWord(curse.turnsLeft)
            : 'Ослабление −' + curse.power + ' · ' + turnsWord(curse.turnsLeft);
        return '<span class="curse">' + effect + '</span>';
    }).join('');
    if (card.imageUrl) {
        const art = document.createElement('img');
        art.src = card.imageUrl;
        art.alt = card.name;
        button.appendChild(art);
    }
    button.insertAdjacentHTML('beforeend', '<strong>' + card.name + '</strong>'
        + '<span>' + card.raceName + (card.rarity ? ' · ' + card.rarity : '') + '</span>'
        + '<span>HP ' + card.hp + '/' + card.maxHp + ' · <span class="mana">манна ' + (card.mana || 0) + '/' + (card.maxMana || 10) + '</span></span>'
        + '<span>Удар ' + (card.attackMin || 0) + '–' + (card.attackMax || 0) + ' · метк. ' + (card.accuracy || 0) + '%</span>'
        + curses);
    button.addEventListener('click', () => onFighterClick(button));
    return button;
}

function renderBoards() {
    const enemyBoard = document.getElementById('enemyBoard');
    const allyBoard = document.getElementById('allyBoard');
    enemyBoard.innerHTML = '';
    allyBoard.innerHTML = '';
    (state.enemy.board || []).forEach((card, slot) => enemyBoard.appendChild(fighterButton(card, 'ENEMY', slot)));
    (state.me.board || []).forEach((card, slot) => allyBoard.appendChild(fighterButton(card, 'ALLY', slot)));
    renderReserve('allyReserve', state.me.reserve, 'Ваш запас');
    renderReserve('enemyReserve', state.enemy.reserve, 'Запас соперника');
}

function renderReserve(id, cards, title) {
    const node = document.getElementById(id);
    if (!node) return;
    const list = cards || [];
    if (!list.length) {
        node.textContent = title + ': пусто';
        return;
    }
    node.textContent = title + ': ' + list.map(card =>
        card.name + ' · манна ' + (card.mana || 0) + '/' + (card.maxMana || 10)
    ).join('; ');
}

function renderHistory() {
    const list = document.getElementById('history');
    list.innerHTML = '';
    state.log.forEach(line => {
        const item = document.createElement('li');
        item.textContent = line;
        list.appendChild(item);
    });
    list.scrollTop = list.scrollHeight;
}

function renderChat() {
    const box = document.getElementById('chat');
    box.innerHTML = '';
    (state.chat || []).forEach(row => {
        const line = document.createElement('p');
        const name = document.createElement('strong');
        name.textContent = row.username + ' ';
        const text = document.createElement('span');
        text.textContent = row.body;
        line.append(name, text);
        box.appendChild(line);
    });
    box.scrollTop = box.scrollHeight;
}

function renderReward() {
    const box = document.getElementById('reward');
    if (!box) return;
    if (!state.reward) {
        box.hidden = true;
        return;
    }
    box.hidden = false;
    box.innerHTML = '<h2>Награда</h2><p>' + state.reward.name + ' · ' + (state.reward.raceName || boot.rewardRaceName || '') + ' · ' + (state.reward.rarityLabel || boot.rewardRarityLabel || state.reward.rarity)
        + '</p><p class="muted">' + (state.reward.description || '') + '</p>';
}

function animateNewMoves() {
    if (state.log.length <= lastLogSize) {
        lastLogSize = state.log.length;
        return;
    }
    const fresh = state.log.slice(lastLogSize);
    lastLogSize = state.log.length;
    const line = fresh[fresh.length - 1] || '';
    const stage = document.querySelector('.arena-board');
    stage.classList.remove('flash-hit', 'flash-heal', 'flash-curse');
    if (line.includes('бьёт')) stage.classList.add('flash-hit');
    else if (line.includes('лечит')) stage.classList.add('flash-heal');
    else if (line.includes('накладывает')) stage.classList.add('flash-curse');
    document.querySelectorAll('.fighter').forEach(node => {
        node.classList.add('pulse');
        setTimeout(() => node.classList.remove('pulse'), 700);
    });
}

function updateClock() {
    const timer = document.getElementById('timer');
    const label = document.getElementById('turnLabel');
    if (state.status !== 'ACTIVE') {
        label.textContent = 'Бой закончен';
        timer.textContent = '00:00';
        return;
    }
    label.textContent = state.myTurn ? 'Ваш ход' : 'Ход соперника';
    timer.textContent = formatTime(state.remainingMs);
    timer.classList.toggle('urgent', state.remainingMs <= 20000);
}

function restoreSelection() {
    if (actorSlot == null) return;
    const selected = document.querySelector('.fighter.ally[data-slot="' + actorSlot + '"]');
    if (selected) selected.classList.add('selected');
    else {
        actorSlot = null;
        action = null;
        skillSlot = null;
    }
}

function renderMana() {
    const mine = document.getElementById('myMana');
    const foe = document.getElementById('enemyMana');
    if (mine && state.myHero) mine.textContent = 'Манна героя ' + (state.myHero.mana || 0) + ' / ' + (state.myHero.maxMana || 10);
    if (foe && state.enemyHero) foe.textContent = 'Манна героя ' + (state.enemyHero.mana || 0) + ' / ' + (state.enemyHero.maxMana || 10);
}

function renderHint() {
    const hint = document.getElementById('hint');
    const skills = document.getElementById('skills');
    skills.innerHTML = '';
    if (state.status !== 'ACTIVE') {
        hint.textContent = 'Бой закончен.';
        return;
    }
    if (!state.myTurn) {
        hint.textContent = 'Ход соперника. Если он не пойдёт за 2 минуты, ход вернётся вам.';
        return;
    }
    if (actorSlot == null) {
        hint.textContent = 'Кликните свою карту на столе.';
        return;
    }
    const card = state.me.board[actorSlot];
    if (!card) return;
    (card.skills || []).forEach(skill => {
        const btn = document.createElement('button');
        btn.type = 'button';
        btn.className = 'secondary';
        const cost = skill.manaCost || 0;
        const enough = (card.mana || 0) >= cost;
        btn.textContent = skill.name + ' · ' + cost + ' манны · ' + (skill.effect || skill.skillType);
        btn.disabled = !enough;
        btn.addEventListener('click', () => {
            if (!enough) {
                hint.textContent = 'Не хватает манны для этого навыка.';
                return;
            }
            action = skill.skillType;
            skillSlot = skill.slot;
            hint.textContent = skill.skillType === 'HEAL'
                ? 'Кликните союзника, которого лечите.'
                : skill.skillType === 'CURSE'
                    ? 'Кликните врага и повесьте проклятие на ' + skill.durationTurns + ' ход.'
                    : 'Кликните врага, которого бьёте.';
        });
        skills.appendChild(btn);
    });
    if (!action) hint.textContent = 'Выберите навык: удар, лечение или проклятие.';
}

function applyState(next) {
    state = Object.assign(state, next);
    renderHero(document.getElementById('myHero'), state.myHero, 'Герой');
    renderHero(document.getElementById('enemyHero'), state.enemyHero, state.enemy.username);
    renderMana();
    if (!state.myTurn || state.status !== 'ACTIVE') {
        actorSlot = null;
        action = null;
        skillSlot = null;
    }
    renderBoards();
    restoreSelection();
    renderHistory();
    renderChat();
    renderReward();
    renderHint();
    updateClock();
    animateNewMoves();
    document.getElementById('surrender').hidden = state.status !== 'ACTIVE';
}

function onFighterClick(button) {
    if (state.status !== 'ACTIVE' || !state.myTurn) return;
    const side = button.dataset.side;
    const slot = Number(button.dataset.slot);
    if (side === 'ALLY' && action == null) {
        actorSlot = slot;
        action = null;
        skillSlot = null;
        document.querySelectorAll('.fighter').forEach(item => item.classList.remove('selected'));
        button.classList.add('selected');
        renderHint();
        return;
    }
    if (actorSlot == null || action == null) return;
    if (action === 'HEAL' && side !== 'ALLY') return;
    if (action !== 'HEAL' && side !== 'ENEMY') return;
    post('/cards/battle/' + battleId + '/play', {
        actorSlot,
        action,
        skillSlot,
        targetSide: side,
        targetSlot: slot
    }).then(() => {
        actorSlot = null;
        action = null;
        skillSlot = null;
    });
}

document.getElementById('surrender').addEventListener('click', () => {
    post('/cards/battle/' + battleId + '/give-up', {});
});

document.getElementById('chatForm').addEventListener('submit', event => {
    event.preventDefault();
    const input = document.getElementById('chatBody');
    const body = input.value.trim();
    if (!body) return;
    post('/cards/battle/' + battleId + '/chat', { body }).then(data => {
        if (data) input.value = '';
    });
});

async function poll() {
    try {
        const response = await fetch('/cards/battle/' + battleId + '/state', { credentials: 'same-origin' });
        if (!response.ok) return;
        applyState(await response.json());
    } catch (ex) {
        // keep the last drawn board if a poll fails
    }
}

function startClock() {
    clearInterval(tickHandle);
    tickHandle = setInterval(() => {
        if (state.status === 'ACTIVE') {
            state.remainingMs = Math.max(0, state.remainingMs - 250);
            updateClock();
            if (state.remainingMs === 0) poll();
        }
    }, 250);
}

applyState(state);
startClock();
setInterval(poll, 2000);
