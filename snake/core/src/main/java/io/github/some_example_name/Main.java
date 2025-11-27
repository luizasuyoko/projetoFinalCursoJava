package io.github.some_example_name;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.utils.viewport.FitViewport;
import java.util.LinkedList;
import java.util.Random;

public class Main extends ApplicationAdapter {

    ShapeRenderer shape;
    SpriteBatch batch;
    BitmapFont font;
    OrthographicCamera camera;
    FitViewport viewport;

    final int tileSize = 20;
    int gridWidth;
    int gridHeight;

    LinkedList<int[]> snake = new LinkedList<>();
    int dirX = 1, dirY = 0;
    float moveTimer = 0f;
    float moveInterval = 0.15f;

    int foodX, foodY;
    Random random = new Random();
    boolean gameOver = false;

    int score = 0;
    int highScore = 0;

    @Override
    public void create() {
        // Determine grid size based on window dimensions
        gridWidth = Gdx.graphics.getWidth() / tileSize;
        gridHeight = Gdx.graphics.getHeight() / tileSize;

        camera = new OrthographicCamera();
        camera.setToOrtho(false, gridWidth * tileSize, gridHeight * tileSize);
        viewport = new FitViewport(gridWidth * tileSize, gridHeight * tileSize, camera);
        viewport.apply();

        shape = new ShapeRenderer();
        batch = new SpriteBatch();
        font = new BitmapFont();
        font.setColor(Color.WHITE);
        font.getData().setScale(1.5f);

        // Inicializa a cobra no centro
        snake.add(new int[]{gridWidth / 2, gridHeight / 2});

        spawnFood();
    }

    void spawnFood() {
        // Evita spawnar comida na cobra
        boolean validPosition = false;
        while (!validPosition) {
            foodX = random.nextInt(gridWidth);
            foodY = random.nextInt(gridHeight);

            validPosition = true;
            for (int[] part : snake) {
                if (part[0] == foodX && part[1] == foodY) {
                    validPosition = false;
                    break;
                }
            }
        }
    }

    void handleInput() {
        if (Gdx.input.isKeyJustPressed(Input.Keys.UP) && dirY != -1) {
            dirX = 0;
            dirY = 1;
        } else if (Gdx.input.isKeyJustPressed(Input.Keys.DOWN) && dirY != 1) {
            dirX = 0;
            dirY = -1;
        } else if (Gdx.input.isKeyJustPressed(Input.Keys.LEFT) && dirX != 1) {
            dirX = -1;
            dirY = 0;
        } else if (Gdx.input.isKeyJustPressed(Input.Keys.RIGHT) && dirX != -1) {
            dirX = 1;
            dirY = 0;
        }

        // Reiniciar o jogo com R
        if (gameOver && Gdx.input.isKeyJustPressed(Input.Keys.R)) {
            resetGame();
        }
    }

    void resetGame() {
        snake.clear();
        snake.add(new int[]{gridWidth / 2, gridHeight / 2});
        dirX = 1;
        dirY = 0;
        moveTimer = 0;
        gameOver = false;
        score = 0;
        spawnFood();
    }

    void updateSnake(float delta) {
        moveTimer += delta;
        if (moveTimer < moveInterval) return;
        moveTimer = 0;

        int[] head = snake.getFirst();
        int newX = head[0] + dirX;
        int newY = head[1] + dirY;

        // Verifica colisão com bordas
        if (newX < 0 || newX >= gridWidth || newY < 0 || newY >= gridHeight) {
            gameOver = true;
            if (score > highScore) {
                highScore = score;
            }
            return;
        }

        // Verifica colisão com o próprio corpo
        for (int[] part : snake) {
            if (part[0] == newX && part[1] == newY) {
                gameOver = true;
                if (score > highScore) {
                    highScore = score;
                }
                return;
            }
        }

        // Adiciona nova cabeça
        snake.addFirst(new int[]{newX, newY});

        // Verifica se comeu a comida
        if (newX == foodX && newY == foodY) {
            score += 1;
            spawnFood();
        } else {
            snake.removeLast();
        }
    }

    @Override
    public void render() {
        handleInput();
        if (!gameOver) {
            updateSnake(Gdx.graphics.getDeltaTime());
        }

        // Limpa a tela com cor preta
        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        viewport.apply();
        shape.setProjectionMatrix(camera.combined);

        shape.begin(ShapeRenderer.ShapeType.Filled);

        // Desenha a comida
        shape.setColor(Color.RED);
        shape.rect(foodX * tileSize, foodY * tileSize, tileSize, tileSize);

        // Desenha a cobra
        shape.setColor(Color.GREEN);
        for (int[] part : snake) {
            shape.rect(part[0] * tileSize, part[1] * tileSize, tileSize, tileSize);
        }

        // Overlay de game over
        if (gameOver) {
            shape.setColor(1, 0, 0, 0.4f);
            shape.rect(0, 0, gridWidth * tileSize, gridHeight * tileSize);
        }

        shape.end();

        // Desenha texto de pontuação
        batch.setProjectionMatrix(camera.combined);
        batch.begin();

        // Pontuação atual
        font.draw(batch, "Score: " + score, 1, gridHeight * tileSize - 10);

        // Recorde
        if (highScore > 0) {
            font.draw(batch, "High Score: " + highScore, 10, gridHeight * tileSize - 35);
        }

        // Mensagem de game over
        if (gameOver) {
            String gameOverText = "GAME OVER";
            String restartText = "Press R to Restart";

            // Centraliza o texto
            float gameOverX = (gridWidth * tileSize - gameOverText.length() * 12) / 2;
            float restartX = (gridWidth * tileSize - restartText.length() * 10) / 2;

            font.getData().setScale(2.5f);
            font.draw(batch, gameOverText, gameOverX, gridHeight * tileSize / 2 + 20);

            font.getData().setScale(1.2f);
            font.draw(batch, restartText, restartX, gridHeight * tileSize / 2 - 20);

            font.getData().setScale(1.5f); // Volta ao tamanho normal
        }

        batch.end();
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true);
        camera.position.set(camera.viewportWidth / 2, camera.viewportHeight / 2, 0);
    }

    @Override
    public void dispose() {
        shape.dispose();
        batch.dispose();
        font.dispose();
    }
}
