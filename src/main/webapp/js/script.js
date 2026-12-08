let currentX = null;
let currentR = null;

const canvas = document.getElementById('graphCanvas');
const ctx = canvas.getContext('2d');
const rVisual = 140;
const cx = canvas.width / 2;
const cy = canvas.height / 2;

const allowedX = ['-5', '-4', '-3', '-2', '-1', '0', '1', '2', '3'];
const allowedR = [1, 1.5, 2, 2.5, 3];

function checkHitLocal(x, y, r) {
    if (x >= 0 && y >= 0) return x <= r / 2 && y <= r;
    if (x <= 0 && y <= 0) return x * x + y * y <= r * r;
    if (x >= 0 && y <= 0) return y >= x - r;
    return false;
}

function drawGraph(rLabel) {
    ctx.clearRect(0, 0, canvas.width, canvas.height);
    ctx.fillStyle = '#3399FF';
    ctx.strokeStyle = '#000';

    ctx.fillRect(cx, cy - rVisual, rVisual / 2, rVisual);

    ctx.beginPath();
    ctx.moveTo(cx, cy);
    ctx.arc(cx, cy, rVisual, Math.PI / 2, Math.PI, false);
    ctx.closePath();
    ctx.fill();

    ctx.beginPath();
    ctx.moveTo(cx, cy);
    ctx.lineTo(cx + rVisual, cy);
    ctx.lineTo(cx, cy + rVisual);
    ctx.closePath();
    ctx.fill();

    ctx.beginPath();
    ctx.moveTo(0, cy);
    ctx.lineTo(canvas.width, cy);
    ctx.moveTo(cx, 0);
    ctx.lineTo(cx, canvas.height);
    ctx.stroke();

    ctx.beginPath();
    ctx.moveTo(canvas.width - 10, cy - 5);
    ctx.lineTo(canvas.width, cy);
    ctx.lineTo(canvas.width - 10, cy + 5);
    ctx.moveTo(cx - 5, 10);
    ctx.lineTo(cx, 0);
    ctx.lineTo(cx + 5, 10);
    ctx.stroke();

    const ticks = [-rVisual, -rVisual / 2, rVisual / 2, rVisual];
    ticks.forEach(t => {
        ctx.beginPath();
        ctx.moveTo(cx + t, cy - 4);
        ctx.lineTo(cx + t, cy + 4);
        ctx.moveTo(cx - 4, cy + t);
        ctx.lineTo(cx + 4, cy + t);
        ctx.stroke();
    });

    ctx.fillStyle = '#000';
    ctx.font = '14px sans-serif';
    ctx.fillText('x', canvas.width - 15, cy - 15);
    ctx.fillText('y', cx + 15, 15);

    const lblR = rLabel ? String(rLabel) : 'R';
    const lblHalfR = rLabel ? String(rLabel / 2) : 'R/2';

    ctx.fillText(lblR, cx + rVisual - 5, cy + 18);
    ctx.fillText(lblHalfR, cx + rVisual / 2 - 10, cy + 18);
    ctx.fillText('-' + lblHalfR, cx - rVisual / 2 - 15, cy + 18);
    ctx.fillText('-' + lblR, cx - rVisual - 10, cy + 18);

    ctx.fillText(lblR, cx + 10, cy - rVisual + 5);
    ctx.fillText(lblHalfR, cx + 10, cy - rVisual / 2 + 5);
    ctx.fillText('-' + lblHalfR, cx + 10, cy + rVisual / 2 + 5);
    ctx.fillText('-' + lblR, cx + 10, cy + rVisual + 5);
}

function drawPoint(x, y, r, isHit) {
    const activeRadius = currentR !== null ? currentR : r;
    const xPx = cx + (x / activeRadius) * rVisual;
    const yPx = cy - (y / activeRadius) * rVisual;
    const hitForActiveR = currentR !== null ? checkHitLocal(x, y, currentR) : isHit;

    ctx.beginPath();
    ctx.arc(xPx, yPx, 4, 0, 2 * Math.PI);
    ctx.fillStyle = hitForActiveR ? '#28a745' : '#dc3545';
    ctx.fill();
    ctx.strokeStyle = '#000';
    ctx.stroke();
    ctx.closePath();
}

function redrawAll() {
    drawGraph(currentR);
    if (Array.isArray(SERVER_POINTS)) {
        SERVER_POINTS.forEach(pt => drawPoint(pt.x, pt.y, pt.r, pt.hit));
    }
}

window.setX = function(val, btnElement) {
    if (!allowedX.includes(String(val))) return;

    currentX = String(val);
    document.getElementById('x-val').value = currentX;
    document.getElementById('x-error').style.display = 'none';

    const btns = document.querySelectorAll('.x-btn');
    btns.forEach(btn => btn.classList.remove('active'));
    btnElement.classList.add('active');
};

function bindRCheckboxes() {
    const rCheckboxes = document.querySelectorAll('input[name="r"]');
    rCheckboxes.forEach(cb => {
        cb.addEventListener('change', () => {
            if (cb.checked) {
                rCheckboxes.forEach(other => {
                    if (other !== cb) other.checked = false;
                });
                const val = parseFloat(cb.value);
                if (allowedR.includes(val)) {
                    currentR = val;
                    sessionStorage.setItem('selectedR', cb.value);
                    document.getElementById('r-error').style.display = 'none';
                    document.getElementById('canvas-error').style.display = 'none';
                }
            } else {
                currentR = null;
                sessionStorage.removeItem('selectedR');
            }
            redrawAll();
        });
    });
}

function initTable() {
    const tbody = document.getElementById('results-body');
    if (!tbody) return;
    tbody.innerHTML = '';

    if (Array.isArray(SERVER_POINTS)) {
        SERVER_POINTS.forEach(row => {
            let localTime = row.currentTime;
            const dateObj = new Date(row.currentTime);
            if (!isNaN(dateObj.getTime())) {
                localTime = new Intl.DateTimeFormat('ru-RU', {
                    year: 'numeric', month: '2-digit', day: '2-digit',
                    hour: '2-digit', minute: '2-digit', second: '2-digit'
                }).format(dateObj);
            }

            const tr = document.createElement('tr');
            tr.innerHTML = `
                <td>${row.x}</td>
                <td>${row.y}</td>
                <td>${row.r}</td>
                <td style="color: ${row.hit ? 'green' : 'red'}; font-weight: bold;">${row.hit ? 'Попадание' : 'Промах'}</td>
                <td>${localTime}</td>
                <td>${row.executionTime}</td>
            `;
            tbody.appendChild(tr);
        });
    }
}

document.getElementById('pointForm').addEventListener('submit', (e) => {
    document.querySelectorAll('.error').forEach(el => el.style.display = 'none');
    let isValid = true;

    const xVal = document.getElementById('x-val').value;
    if (currentX === null || xVal === '' || !allowedX.includes(String(xVal))) {
        document.getElementById('x-error').style.display = 'block';
        isValid = false;
    }

    const rawY = document.getElementById('y-val').value.trim().replace(',', '.');
    const yVal = Number(rawY);
    if (rawY === '' || !/^-?\d+(\.\d+)?$/.test(rawY) || isNaN(yVal) || yVal <= -5 || yVal >= 5) {
        document.getElementById('y-error').style.display = 'block';
        isValid = false;
    } else {
        document.getElementById('y-val').value = rawY;
    }

    const checkedR = document.querySelectorAll('input[name="r"]:checked');
    if (checkedR.length === 0 || currentR === null || !allowedR.includes(currentR)) {
        document.getElementById('r-error').style.display = 'block';
        isValid = false;
    }

    if (!isValid) {
        e.preventDefault();
    }
});

canvas.addEventListener('click', (event) => {
    document.getElementById('canvas-error').style.display = 'none';

    if (currentR === null) {
        document.getElementById('canvas-error').style.display = 'block';
        return;
    }

    const rect = canvas.getBoundingClientRect();
    const clickX = (event.clientX - rect.left) * (canvas.width / rect.width);
    const clickY = (event.clientY - rect.top) * (canvas.height / rect.height);

    const mathX = (((clickX - cx) / rVisual) * currentR).toFixed(4);
    const mathY = (((cy - clickY) / rVisual) * currentR).toFixed(4);

    window.location.href = `${CONTEXT_PATH}check?x=${encodeURIComponent(mathX)}&y=${encodeURIComponent(mathY)}&r=${encodeURIComponent(currentR)}`;
});

window.addEventListener('load', () => {
    initTable();
    bindRCheckboxes();

    const savedR = sessionStorage.getItem('selectedR');
    if (savedR && allowedR.includes(parseFloat(savedR))) {
        const rCheckboxes = document.querySelectorAll('input[name="r"]');
        rCheckboxes.forEach(cb => {
            if (cb.value === savedR) {
                cb.checked = true;
                currentR = parseFloat(savedR);
            }
        });
    }
    redrawAll();
});
