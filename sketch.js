let rectangleY = 100;
let secondRectangleY = 100;
let ballX;
let ballY;
let ballSpeedX;
let ballSpeedY;
let leftScore = 0;
let rightScore = 0;
const ballRadius = 10;

function setup() {
  const canvas = createCanvas(500, 400);
  canvas.parent("canvas-container");

  ballX = width / 2;
  ballY = height / 2;
  ballSpeedX = random([-4, 4]);
  ballSpeedY = random(-3, 3);
}

function resetBall(direction) {
  ballX = width / 2;
  ballY = height / 2;
  ballSpeedX = direction * 4;
  ballSpeedY = random(-3, 3);
}

function draw() {
  background("#ffffff");
  fill("#000000");
  noStroke();

  if (keyIsDown(87)) {
    rectangleY -= 5;
  }
  if (keyIsDown(83)) {
    rectangleY += 5;
  }

  if (keyIsDown(UP_ARROW)) {
    secondRectangleY -= 5;
  }
  if (keyIsDown(DOWN_ARROW)) {
    secondRectangleY += 5;
  }

  rectangleY = constrain(rectangleY, 0, height - 200);
  secondRectangleY = constrain(secondRectangleY, 0, height - 200);

  ballX += ballSpeedX;
  ballY += ballSpeedY;

  if (ballY - ballRadius <= 0 || ballY + ballRadius >= height) {
    ballSpeedY *= -1;
    ballY = constrain(ballY, ballRadius, height - ballRadius);
  }

  const leftPaddleHit =
    ballX - ballRadius <= 30 &&
    ballX + ballRadius >= 10 &&
    ballY >= rectangleY &&
    ballY <= rectangleY + 200;
  const rightPaddleHit =
    ballX + ballRadius >= width - 30 &&
    ballX - ballRadius <= width - 10 &&
    ballY >= secondRectangleY &&
    ballY <= secondRectangleY + 200;

  if (leftPaddleHit && ballSpeedX < 0) {
    ballSpeedX *= -1;
    ballX = 30 + ballRadius;
  }
  if (rightPaddleHit && ballSpeedX > 0) {
    ballSpeedX *= -1;
    ballX = width - 30 - ballRadius;
  }
  if (ballX + ballRadius < 0) {
    rightScore += 1;
    resetBall(1);
  }
  if (ballX - ballRadius > width) {
    leftScore += 1;
    resetBall(-1);
  }

  rect(10, rectangleY, 20, 200);
  rect(width - 30, secondRectangleY, 20, 200);
  circle(ballX, ballY, ballRadius * 2);

  textAlign(CENTER, TOP);
  textSize(32);
  text(`${leftScore} : ${rightScore}`, width / 2, 16);
}