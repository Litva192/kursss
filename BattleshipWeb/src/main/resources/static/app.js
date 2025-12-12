let stompClient = null;
let currentRoomId = null;
let currentPlayerId = null;
let currentTurn = null;

let selectedLen = 4;
let horizontal = true;

// Выбор длины корабля и ориентации
document.querySelectorAll('.ship-picker button[data-len]').forEach(btn => {
    btn.addEventListener('click', () => {
        selectedLen = parseInt(btn.getAttribute('data-len'), 10);
    });
});
document.getElementById('orientH').addEventListener('click', () => horizontal = true);
document.getElementById('orientV').addEventListener('click', () => horizontal = false);

// Отрисовка доски. ВНИМАНИЕ: matrix[row][col] = matrix[y][x]
function drawBoard(matrix, containerId, clickable = false, onClick = null) {
    const el = document.getElementById(containerId);
    el.innerHTML = '';
    for (let row = 0; row < 10; row++) {
        for (let col = 0; col < 10; col++) {
            const cell = document.createElement('div');
            cell.className = 'cell ' + (containerId === 'myBoard' ? 'my' : 'enemy');
            const v = matrix[row][col];
            // Символы: 1=корабль, 2=попадание, 3=промах
            if (v === 1) cell.textContent = '■';
            else if (v === 2) cell.textContent = 'X';
            else if (v === 3) cell.textContent = '•';
            else cell.textContent = '';

            if (clickable && onClick) {
                // Передаём строго col как x (столбец), row как y (строка)
                cell.addEventListener('click', () => onClick(col, row));
            }
            el.appendChild(cell);
        }
    }
}

function setStatus(text) {
    document.getElementById('status').textContent = text;
}

function connect(roomId) {
    const socket = new SockJS('/ws');
    stompClient = Stomp.over(socket);
    stompClient.connect({}, () => {
        stompClient.subscribe('/topic/' + roomId, (message) => {
            const update = JSON.parse(message.body);

            // Событие от меня — обновляем мои данные полностью
            if (update.playerId === currentPlayerId) {
                if (update.yourBoard) {
                    // Во время расстановки оставляем кликабельность для моего поля
                    const clickableMy = update.status === 'WAITING';
                    drawBoard(update.yourBoard, 'myBoard', clickableMy, placeShipClick);
                }
                if (update.enemyBoardMask) {
                    drawBoard(update.enemyBoardMask, 'enemyBoard', update.status === 'PLAYING', tryShot);
                }
            } else {
                // Событие от соперника/бота — обновляем только enemyBoardMask
                if (update.enemyBoardMask) {
                    drawBoard(update.enemyBoardMask, 'enemyBoard', update.status === 'PLAYING', tryShot);
                }
            }

            currentTurn = update.turnPlayerId;
            setStatus(`Event: ${update.event} | Status: ${update.status} | Turn: ${update.turnPlayerId || '-'}`);
        });
    });
}

async function newGameBot() {
    currentPlayerId = document.getElementById('playerId').value || 'P1';
    if (currentRoomId) {
        await fetch(`/api/game/rooms/${currentRoomId}`, { method: 'DELETE' });
    }
    const resp = await fetch(`/api/game/create-vs-bot?playerId=${currentPlayerId}`, { method: 'POST' });
    currentRoomId = await resp.text();
    setStatus(`Room: ${currentRoomId} | Расставьте корабли и нажмите "Готово"`);

    if (stompClient) {
        try { stompClient.disconnect(() => {}); } catch (e) {}
    }
    connect(currentRoomId);

    // Пустые поля на старте клиентской сессии
    const empty = Array.from({ length: 10 }, () => Array(10).fill(0));
    drawBoard(empty, 'myBoard', true, placeShipClick);
    drawBoard(empty, 'enemyBoard', false, null);
}

// Расстановка корабля
function placeShipClick(x, y) {
    if (!currentRoomId) return;
    stompClient.send('/app/place', {}, JSON.stringify({
        roomId: currentRoomId,
        playerId: currentPlayerId,
        x, y, len: selectedLen, horizontal
    }));
}

// Готовность — проверка флота на бэке и старт через WS
async function ready() {
    if (!currentRoomId || !currentPlayerId) {
        alert('Сначала создайте комнату');
        return;
    }
    const res = await fetch(`/api/game/ready?roomId=${currentRoomId}&playerId=${currentPlayerId}`, { method: 'POST' });
    if (!res.ok) {
        alert('Готовность не принята. Проверьте, что флот расставлен по правилам.');
        return;
    }
    stompClient.send('/app/ready', {}, JSON.stringify({
        roomId: currentRoomId,
        playerId: currentPlayerId
    }));
}

// Выстрел по сопернику: координаты строго x=col, y=row
function tryShot(x, y) {
    if (!currentRoomId) return;
    if (currentTurn !== currentPlayerId) {
        alert('Сейчас не ваш ход');
        return;
    }
    stompClient.send('/app/shot', {}, JSON.stringify({
        roomId: currentRoomId,
        playerId: currentPlayerId,
        x, y
    }));
}

document.getElementById('newGameBot').addEventListener('click', newGameBot);
document.getElementById('readyBtn').addEventListener('click', ready);
