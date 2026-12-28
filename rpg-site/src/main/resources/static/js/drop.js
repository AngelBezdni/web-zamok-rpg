const boot = window.dropBoot || {};
const battleId = boot.publicId;
const csrf = document.querySelector('meta[name="_csrf"]').content;
const csrfHeader = document.querySelector('meta[name="_csrf_header"]').content;

let drop = boot.drop;
let picking = false;

function headers() {
    return { [csrfHeader]: csrf };
}

function showError(text) {
    const box = document.getElementById('dropError');
    box.hidden = !text;
    box.textContent = text || '';
}

function escapeHtml(value) {
    return String(value ?? '').replace(/[&<>"']/g, ch => ({
        '&': '&amp;',
        '<': '&lt;',
        '>': '&gt;',
        '"': '&quot;',
        "'": '&#39;'
    }[ch]));
}

function leaveBattleWindows(event) {
    if (event) {
        event.preventDefault();
    }
    const home = '/cards';
    try {
        const opener = window.opener;
        if (opener && !opener.closed) {
            let host = opener;
            try {
                if (opener.opener && !opener.opener.closed) {
                    host = opener.opener;
                    opener.close();
                }
            } catch (ex) {
                host = opener;
            }
            host.location.replace(home);
            host.focus();
        }
    } catch (ex) {
        // opener may already be closed
    }
    window.location.replace(home);
}

function raceBadge(card) {
    if (!card || !card.raceCode) return '';
    const code = String(card.raceCode).toLowerCase();
    return '<span class="card-badge card-race" title="' + escapeHtml(card.raceName || '') + '">'
        + '<img src="/img/races/' + escapeHtml(code) + '.svg" alt=""></span>';
}

function cardFace(offer) {
    const image = offer.imageUrl
        ? '<img src="' + escapeHtml(offer.imageUrl) + '" alt="' + escapeHtml(offer.name) + '">'
        : '';
    return '<span class="card-face-art">' + image + raceBadge(offer) + '</span>'
        + '<span class="card-face-caption"><strong class="card-face-name">' + escapeHtml(offer.name) + '</strong>'
        + '<span class="card-face-skills"><span class="eyebrow">'
        + escapeHtml((offer.raceName || '') + ' · ' + (offer.rarityLabel || ''))
        + '</span><span>' + escapeHtml(offer.description || '') + '</span></span></span>';
}

function renderDrop() {
    const stage = document.getElementById('dropStage');
    const hint = document.getElementById('dropHint');
    const leave = document.getElementById('leaveBattle');
    stage.innerHTML = '';
    leave.hidden = false;
    if (!boot.winner || !drop) {
        hint.textContent = 'Карту после боя выбирает победитель.';
        leave.hidden = false;
        return;
    }
    const offers = drop.offers || [];
    offers.forEach((offer, index) => {
        const button = document.createElement('button');
        button.type = 'button';
        button.className = 'drop-card rarity-' + (offer.rarity || 'RARE')
            + (offer.raceCode ? ' race-' + offer.raceCode : '');
        button.style.animationDelay = (index * 0.16) + 's';
        button.dataset.slot = String(offer.slot);
        const revealed = !!offer.revealed;
        if (revealed) button.classList.add('revealed');
        if (drop.chosenSlot != null && drop.chosenSlot !== offer.slot) button.classList.add('passed');
        button.disabled = drop.pending === false || picking;
        button.setAttribute('aria-label', revealed ? offer.name : 'Закрытая карта ' + (offer.slot + 1));
        button.innerHTML = '<span class="drop-flip">'
            + '<span class="drop-front">' + (revealed ? cardFace(offer) : '') + '</span>'
            + '<span class="drop-back" aria-hidden="true"></span>'
            + '</span>';
        button.addEventListener('click', () => pick(offer.slot));
        stage.appendChild(button);
    });
    const convert = document.getElementById('convertDrop');
    if (drop.pending) {
        hint.textContent = 'Три карты падают рубашкой вверх. Выберите одну.';
        leave.hidden = true;
        if (convert) convert.hidden = true;
    } else {
        const chosen = offers.find(offer => offer.revealed);
        hint.textContent = chosen
            ? 'Вы взяли: ' + chosen.name + ' · ' + chosen.raceName + ' · ' + chosen.rarityLabel + '.'
            : 'Карта взята.';
        if (drop.canConvert) {
            hint.textContent += ' Такая карта уже есть. Копию можно преобразовать в ' + (drop.convertXp || 500) + ' опыта.';
        }
        leave.hidden = false;
        if (convert) convert.hidden = !drop.canConvert;
    }
}

async function pick(slot) {
    if (!drop || !drop.pending || picking) return;
    picking = true;
    showError('');
    renderDrop();
    try {
        const body = new FormData();
        body.append('slot', String(slot));
        const response = await fetch('/cards/battle/' + battleId + '/pick', {
            method: 'POST',
            body,
            headers: headers(),
            credentials: 'same-origin'
        });
        const data = await response.json();
        if (!response.ok) {
            picking = false;
            showError(data.error || 'Карту взять не удалось.');
            renderDrop();
            return;
        }
        drop = data.drop;
        picking = false;
        renderDrop();
        const chosen = document.querySelector('.drop-card[data-slot="' + slot + '"]');
        if (chosen) {
            chosen.classList.remove('revealed');
            requestAnimationFrame(() => chosen.classList.add('revealed'));
        }
    } catch (ex) {
        picking = false;
        showError('Карту взять не удалось.');
        renderDrop();
    }
}

document.getElementById('leaveBattle').addEventListener('click', leaveBattleWindows);
document.getElementById('convertDrop')?.addEventListener('click', convertDrop);

async function convertDrop() {
    if (!drop || !drop.canConvert || picking) return;
    picking = true;
    showError('');
    try {
        const response = await fetch('/cards/battle/' + battleId + '/convert', {
            method: 'POST',
            headers: headers(),
            credentials: 'same-origin'
        });
        const data = await response.json();
        if (!response.ok) {
            picking = false;
            showError(data.error || 'Копию преобразовать не удалось.');
            renderDrop();
            return;
        }
        drop = data.drop;
        picking = false;
        renderDrop();
        const hint = document.getElementById('dropHint');
        hint.textContent = 'Копия преобразована в ' + (drop.convertXp || 500) + ' опыта.';
    } catch (ex) {
        picking = false;
        showError('Копию преобразовать не удалось.');
        renderDrop();
    }
}

renderDrop();
