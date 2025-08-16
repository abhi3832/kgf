const canvas = document.getElementById("graph");
const ctx = canvas.getContext("2d");
const multiplierText = document.querySelector(".multiplier-value");

let canvasWidth = window.innerWidth;
let canvasHeight = window.innerHeight;

// Set initial canvas size
function resizeCanvas() {
    canvasWidth = window.innerWidth;
    canvasHeight = window.innerHeight;
    canvas.width = canvasWidth;
    canvas.height = canvasHeight;
}

window.addEventListener('resize', resizeCanvas);
window.addEventListener('orientationchange', () => {
    setTimeout(resizeCanvas, 100);
});

resizeCanvas();

let multiplier = 1.0;
let targetCrash = 7.5;
let multiplierInterval;
let gameMode = "takeoff";
let axisOffsetX = 0;
let axisOffsetY = 0;
let planePos = { x: 0, y: 0 };
let hoverStartTime = null;
let crashStartTime = null;

// Curve function (0–1 → Y height)
function curve(x) {
    return Math.pow(x, 2.2) * 0.9;
}

function drawBackground() {
    ctx.clearRect(0, 0, canvasWidth, canvasHeight);
    ctx.fillStyle = "#000";
    ctx.fillRect(0, 0, canvasWidth, canvasHeight);

    // Mobile-relative movement speed
    const moveSpeed = Math.max(canvasWidth, canvasHeight) * 0.001;
    axisOffsetX = (axisOffsetX + moveSpeed) % (canvasWidth * 0.02);
    axisOffsetY = (axisOffsetY + moveSpeed * 0.6) % (canvasHeight * 0.02);

    const axisX = canvasWidth * 0.04; // 4% from left
    const axisY = canvasHeight * 0.95; // 95% from top (bottom)

    // Y-axis with mobile-relative sizing
    ctx.strokeStyle = "white";
    const dashSize = Math.min(canvasWidth, canvasHeight) * 0.01;
    ctx.setLineDash([dashSize, dashSize]);
    ctx.lineWidth = Math.min(canvasWidth, canvasHeight) * 0.002;
    ctx.beginPath();
    ctx.moveTo(axisX, canvasHeight * 0.02 + axisOffsetY);
    ctx.lineTo(axisX, axisY + axisOffsetY);
    ctx.stroke();

    // X-axis with mobile-relative sizing
    ctx.beginPath();
    ctx.moveTo(axisX - axisOffsetX, axisY);
    ctx.lineTo(canvasWidth * 0.98 - axisOffsetX, axisY);
    ctx.stroke();
    ctx.setLineDash([]);
}

function drawCurve(progress) {
    const axisX = canvasWidth * 0.04;
    const axisY = canvasHeight * 0.95;
    const halfWidth = canvasWidth / 2;
    const maxProgress = (halfWidth - axisX) / (canvasWidth * 0.94 - axisX);

    let hoverMode = false;
    let drawProgress = progress;

    if (progress > maxProgress) {
        hoverMode = true;
        drawProgress = maxProgress;
        if (!hoverStartTime) hoverStartTime = Date.now();
    }

    const time = Date.now() / 1000;
    const elapsedHover = hoverMode ? (Date.now() - hoverStartTime) / 1000 : 0;

    // Mobile-relative sizing
    const amplitude = canvasHeight * 0.02;
    const climbSpeed = canvasHeight * 0.03;
    const maxClimb = axisY - canvasHeight * 0.25;

    const oscillation = hoverMode ? Math.sin(time * 2) * amplitude : 0;
    const climb = hoverMode ? Math.min(elapsedHover * climbSpeed, maxClimb) : 0;

    let lastX = axisX;
    let lastY = axisY;

    // Fill under curve
    ctx.beginPath();
    ctx.moveTo(axisX, axisY);
    for (let i = 0; i <= drawProgress; i += 0.005) {
        let px = axisX + i * (canvasWidth * 0.94 - axisX);
        let py = axisY - curve(i) * (canvasHeight * 0.7);

        if (hoverMode) {
            const factor = i / drawProgress;
            py -= climb * factor;
            py += oscillation * factor;
        }

        ctx.lineTo(px, py);
        lastX = px;
        lastY = py;
    }
    ctx.lineTo(lastX, axisY);
    ctx.closePath();
    ctx.fillStyle = "rgba(139,0,0,0.6)";
    ctx.fill();

    // Curve outline
    ctx.beginPath();
    ctx.moveTo(axisX, axisY);
    for (let i = 0; i <= drawProgress; i += 0.005) {
        let px = axisX + i * (canvasWidth * 0.94 - axisX);
        let py = axisY - curve(i) * (canvasHeight * 0.7);

        if (hoverMode) {
            const factor = i / drawProgress;
            py -= climb * factor;
            py += oscillation * factor;
        }
        ctx.lineTo(px, py);
    }
    ctx.strokeStyle = "darkred";
    ctx.lineWidth = Math.min(canvasWidth, canvasHeight) * 0.005;
    ctx.stroke();

    planePos.x = lastX;
    planePos.y = lastY;
}

// Images
let planeImage = new Image();
planeImage.src = "images/plane.gif";

let bladeImage = new Image();
bladeImage.src = "images/bladegif.gif";

function drawPlane() {
    const px = planePos.x;
    const py = planePos.y;

    // Mobile-relative plane size
    const planeSize = Math.min(canvasWidth, canvasHeight) * 0.08;
    const planeWidth = planeSize;
    const planeHeight = planeSize * 0.6;

    ctx.save();
    ctx.shadowBlur = Math.min(canvasWidth, canvasHeight) * 0.02;
    ctx.shadowColor = "rgba(200,0,255,0.8)";
    ctx.translate(px, py);
    ctx.rotate(-Math.PI / 6);
    ctx.drawImage(planeImage, -planeWidth/2, -planeHeight/2, planeWidth, planeHeight);
    ctx.restore();
}

function drawCrashingPlane() {
    const centerX = canvasWidth / 2;
    const centerY = canvasHeight / 2;
    const elapsed = (Date.now() - crashStartTime) / 1000;
    const angle = elapsed * 2 * Math.PI;

    // Mobile-relative crash effect size
    const crashSize = Math.min(canvasWidth, canvasHeight) * 0.15;

    ctx.save();
    ctx.translate(centerX, centerY);
    ctx.rotate(angle);
    ctx.shadowBlur = Math.min(canvasWidth, canvasHeight) * 0.02;
    ctx.shadowColor = "rgba(255,0,0,0.8)";
    ctx.drawImage(bladeImage, -crashSize/2, -crashSize/2, crashSize, crashSize);
    ctx.restore();
}

function animate() {
    drawBackground();
    if (gameMode === "takeoff") {
        let progress = multiplier / targetCrash;
        if (progress > 1) progress = 1;
        drawCurve(progress);
        drawPlane();
    } else if (gameMode === "crash") {
        drawCrashingPlane();
    }
    requestAnimationFrame(animate);
}

function crashNow() {
    gameMode = "crash";
    crashStartTime = Date.now();
    setTimeout(() => {
        gameMode = "takeoff";
        hoverStartTime = null;
        startFlying(targetCrash);
    }, 15000);
}

function startFlying(target) {
    targetCrash = parseFloat(target);
    multiplier = 1.0;
    let startTime = Date.now();
    clearInterval(multiplierInterval);

    multiplierInterval = setInterval(() => {
        let elapsed = (Date.now() - startTime) / 4000;

        if (multiplier < 1.3) {
            multiplier = 1 + elapsed * 0.2;
            if (multiplier >= 1.3) {
                let timeAt1_3 = (multiplier - 1.3) / 0.1;
                startTime = Date.now() - timeAt1_3 * 2500;
                multiplier = 1.3;
            }
        } else {
            let newElapsed = (Date.now() - startTime) / 2500;
            multiplier = 1.3 + newElapsed * 0.6;
        }

        multiplierText.textContent = multiplier.toFixed(2) + "x";

        if (multiplier >= targetCrash) {
            clearInterval(multiplierInterval);
            crashNow();
        }
    }, 50);

    animate();
}

startFlying(7.5);
