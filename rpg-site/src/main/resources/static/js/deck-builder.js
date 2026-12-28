const boot = window.deckBuilder || { cards: [], deckIds: [] };
const cards = boot.cards || [];
const byId = new Map(cards.map(card => [String(card.playerCardId), card]));
const slots = [null, null, null, null, null];
let selectedId = null;
let inspectId = null;
let dragId = null;

(boot.deckIds || []).slice(0, 5).forEach((id, index) => {
    if (id != null && byId.has(String(id))) slots[index] = String(id);
});

function cardFace(card) {
    const image = card.imageUrl
        ? '<img src="' + card.imageUrl + '" alt="' + card.name + '">'
        : '';
    return image
        + '<strong>' + card.name + '</strong>'
        + '<span>' + card.raceName + ' · ' + (card.rarityLabel || card.rarity || '') + '</span>'
        + '<span>' + card.stars + '★ · HP ' + card.durability + ' · урон ' + card.damage + '</span>';
}

function escapeHtml(text) {
    return String(text || '').replace(/[&<>"']/g, ch => ({
        '&': '&amp;',
        '<': '&lt;',
        '>': '&gt;',
        '"': '&quot;',
        "'": '&#39;'
    }[ch]));
}

function inspectCard(cardId) {
    inspectId = cardId ? String(cardId) : null;
    renderInspect();
    document.querySelectorAll('.deck-card, .deck-slot').forEach(node => {
        const id = node.dataset.cardId || '';
        node.classList.toggle('inspected', Boolean(inspectId) && id === inspectId);
    });
}

function bindInspect(node, cardId) {
    if (!cardId) return;
    node.dataset.cardId = String(cardId);
    node.addEventListener('mouseenter', () => inspectCard(cardId));
    node.addEventListener('focus', () => inspectCard(cardId));
}

function renderInspect() {
    const root = document.getElementById('deckInspect');
    if (!root) return;
    const card = inspectId ? byId.get(inspectId) : null;
    if (!card) {
        root.innerHTML = '<h3>Навыки карты</h3><p class="muted">Наведите курсор или нажмите карту, чтобы сравнить умения перед выбором в колоду.</p>';
        return;
    }
    const image = card.imageUrl
        ? '<img src="' + escapeHtml(card.imageUrl) + '" alt="' + escapeHtml(card.name) + '">'
        : '<div></div>';
    const skills = (card.skills || []).map(skill => {
        const locked = skill.open ? '' : ' · откроется на ' + skill.slot + '★';
        return '<li class="' + (skill.open ? 'skill-open' : 'skill-locked') + '"><strong>'
            + escapeHtml(skill.slot + '. ' + skill.name) + '</strong>'
            + '<span>' + escapeHtml(locked) + '</span>'
            + '<span>' + escapeHtml(skill.effect || skill.description || '') + '</span></li>';
    }).join('');
    const onTable = slots.includes(String(card.playerCardId));
    root.innerHTML = '<h3>Навыки карты</h3>'
        + '<div class="deck-inspect-card">'
        + image
        + '<div>'
        + '<strong>' + escapeHtml(card.name) + '</strong>'
        + '<p class="muted">' + escapeHtml(card.raceName + ' · ' + (card.rarityLabel || card.rarity || '') + ' · ' + card.stars + '★ · навыков ' + (card.openSkills || card.stars) + '/5') + '</p>'
        + '<p class="deck-inspect-stats">Сила ' + card.strength
        + ' · интеллект ' + card.intellect
        + ' · урон ' + card.damage
        + ' · стойкость ' + card.durability
        + ' · меткость ' + card.accuracy + '% · промах ' + card.missChance + '%</p>'
        + '<ul class="deck-inspect-skills">' + skills + '</ul>'
        + (onTable ? '<button type="button" class="secondary" id="deckInspectReturn">Вернуть со стола</button>' : '')
        + '</div></div>';
    const back = document.getElementById('deckInspectReturn');
    if (back) {
        back.addEventListener('click', () => {
            const index = slots.indexOf(String(card.playerCardId));
            if (index >= 0) clearSlot(index);
        });
    }
}

function usedIds() {
    return new Set(slots.filter(Boolean));
}

function placeCard(cardId, slotIndex) {
    const current = slots.indexOf(cardId);
    if (current >= 0) slots[current] = null;
    if (slots[slotIndex] && slots[slotIndex] !== cardId) {
        const displaced = slots[slotIndex];
        slots[slotIndex] = cardId;
        if (current >= 0) slots[current] = displaced;
    } else {
        slots[slotIndex] = cardId;
    }
    selectedId = null;
    inspectId = String(cardId);
    render();
}

function clearSlot(slotIndex) {
    slots[slotIndex] = null;
    selectedId = null;
    render();
}

function renderSlots() {
    const root = document.getElementById('deckSlots');
    root.innerHTML = '';
    slots.forEach((cardId, index) => {
        const slot = document.createElement('button');
        slot.type = 'button';
        slot.className = 'deck-slot' + (cardId ? ' filled' : '') + (index === 0 ? ' hero-slot' : '');
        slot.dataset.slot = String(index);
        const label = index === 0 ? 'Главный герой' : 'Место ' + (index + 1);
        if (cardId && byId.has(cardId)) {
            const card = byId.get(cardId);
            slot.classList.add('race-' + card.raceCode, 'rarity-' + card.rarity);
            slot.innerHTML = '<span class="slot-label">' + label + '</span>' + cardFace(card);
            bindInspect(slot, cardId);
            if (inspectId === cardId) slot.classList.add('inspected');
        } else {
            slot.innerHTML = '<span class="slot-label">' + label + '</span><span class="slot-empty">Свободное место</span>';
        }
        slot.addEventListener('click', () => {
            if (selectedId) {
                placeCard(selectedId, index);
                return;
            }
            if (cardId) inspectCard(cardId);
        });
        slot.addEventListener('dragover', event => {
            event.preventDefault();
            slot.classList.add('drop-ready');
        });
        slot.addEventListener('dragleave', () => slot.classList.remove('drop-ready'));
        slot.addEventListener('drop', event => {
            event.preventDefault();
            slot.classList.remove('drop-ready');
            const id = event.dataTransfer.getData('text/plain') || dragId;
            if (id) placeCard(id, index);
        });
        if (cardId) {
            slot.draggable = true;
            slot.addEventListener('dragstart', event => {
                dragId = cardId;
                event.dataTransfer.setData('text/plain', cardId);
            });
        }
        root.appendChild(slot);
    });
}

function renderPool() {
    const root = document.getElementById('deckPool');
    root.innerHTML = '';
    const used = usedIds();
    cards.forEach(card => {
        const id = String(card.playerCardId);
        if (used.has(id)) return;
        const button = document.createElement('button');
        button.type = 'button';
        button.className = 'deck-card race-' + card.raceCode + ' rarity-' + card.rarity + (selectedId === id ? ' selected' : '');
        button.draggable = true;
        button.dataset.cardId = id;
        button.innerHTML = cardFace(card);
        bindInspect(button, id);
        if (inspectId === id) button.classList.add('inspected');
        button.addEventListener('click', () => {
            selectedId = selectedId === id ? null : id;
            inspectId = id;
            render();
        });
        button.addEventListener('dragstart', event => {
            dragId = id;
            selectedId = id;
            event.dataTransfer.setData('text/plain', id);
        });
        root.appendChild(button);
    });
}

function bindPoolDrop() {
    const root = document.getElementById('deckPool');
    root.addEventListener('dragover', event => event.preventDefault());
    root.addEventListener('drop', event => {
        event.preventDefault();
        const id = event.dataTransfer.getData('text/plain') || dragId;
        const index = slots.indexOf(id);
        if (index >= 0) clearSlot(index);
    });
}

function renderInputs() {
    const root = document.getElementById('deckInputs');
    root.innerHTML = '';
    slots.forEach(cardId => {
        const input = document.createElement('input');
        input.type = 'hidden';
        input.name = 'cardIds';
        input.value = cardId || '';
        root.appendChild(input);
    });
    document.getElementById('deckSave').disabled = slots.some(id => !id);
}

function raceBonusText(count) {
    if (count === 2) return '+1 стойкости';
    if (count === 3) return '+1 урона, +2 стойкости';
    if (count === 4) return '+1 силы, +2 урона, +3 стойкости';
    if (count === 5) return '+2 силы, +3 урона, +4 стойкости, +1 стартовой манны';
    return '';
}

function diversityText(distinct) {
    if (distinct >= 5) return '+2 интеллекта, +1 урона, +1 стартовой манны';
    if (distinct === 4) return '+1 интеллекта, +1 стартовой манны';
    if (distinct === 3) return '+1 интеллекта';
    return '';
}

function renderCombo() {
    const list = document.getElementById('deckComboLines');
    if (!list) return;
    list.innerHTML = '';
    const chosen = slots.filter(Boolean).map(id => byId.get(id)).filter(Boolean);
    if (chosen.length < 5) {
        const item = document.createElement('li');
        item.textContent = 'Положите 5 карт на стол, чтобы увидеть бонусы этой колоды.';
        list.appendChild(item);
        return;
    }
    const counts = new Map();
    chosen.forEach(card => {
        const key = card.raceCode;
        const current = counts.get(key) || { name: card.raceName, count: 0 };
        current.count += 1;
        counts.set(key, current);
    });
    counts.forEach(entry => {
        if (entry.count >= 2) {
            const item = document.createElement('li');
            item.textContent = entry.name + ' ×' + entry.count + ': ' + raceBonusText(entry.count);
            list.appendChild(item);
        }
    });
    const mixed = diversityText(counts.size);
    if (mixed) {
        const item = document.createElement('li');
        item.textContent = 'Смешанный строй, рас ' + counts.size + ': ' + mixed;
        list.appendChild(item);
    }
    if (!list.children.length) {
        const item = document.createElement('li');
        item.textContent = 'Расовых связок нет.';
        list.appendChild(item);
    }
}

function render() {
    renderSlots();
    renderPool();
    renderInputs();
    renderCombo();
    renderInspect();
}

document.querySelector('.deck-builder').addEventListener('submit', event => {
    if (slots.some(id => !id)) {
        event.preventDefault();
    }
});

bindPoolDrop();
render();
