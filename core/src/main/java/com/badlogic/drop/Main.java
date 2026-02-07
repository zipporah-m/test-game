package com.badlogic.drop;

import com.badlogic.gdx.ApplicationListener;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.InputProcessor;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.TimeUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;

/** {@link com.badlogic.gdx.ApplicationListener} implementation shared by all platforms. */
public class Main implements ApplicationListener {
    // variables for all of the assets you wish to use
    // this is the constructor
    Texture background;
    Texture bucket; // texture doesn't store position -> make it a sprite instead
    Sprite bucketSprite;
    Texture drop;
    Sound  sound;
    Music music;

    // this will draw sprites over and over again (rendering variables)
    // boilerplate code (used same code over and over again)
    SpriteBatch batch;
    FitViewport viewport;

    Vector2 mouse;

    // list for raindrops
    Array<Sprite> dropSprites;

    // timer for droplets
    float timer;

    // collision detection
    Rectangle bucketRectangle;
    Rectangle dropRectangle;

    // score
    float count = 0;

    @Override
    public void create() {
        // create assets here
        background = new Texture("background.png");
        bucket = new Texture("bucket.png");
        // init bucket sprite
        bucketSprite = new Sprite(bucket);
        bucketSprite.setSize(1, 1);

        drop = new Texture("drop.png");

        sound = Gdx.audio.newSound(Gdx.files.internal("drop.mp3"));
        music = Gdx.audio.newMusic(Gdx.files.internal("music.mp3"));

        batch = new SpriteBatch();
        // fit viewport (come back to see if this works)
        viewport = new FitViewport(16, 9);

        // tracks where player clicks
        mouse = new Vector2();

        // raindrops
        dropSprites = new Array<>();

        // collision detection
        bucketRectangle = new Rectangle();
        dropRectangle = new Rectangle();

        // music
        music.setLooping(true);
        music.setVolume(0.5f);
        music.play();
    }

    @Override
    public void resize(int width, int height) {
        // If the window is minimized on a desktop (LWJGL3) platform, width and height are 0, which causes problems.
        // In that case, we don't resize anything, and wait for the window to be a normal size before updating.
        if(width <= 0 || height <= 0) return;

        // true centers the camera
        viewport.update(width, height, true);

        // Resize your application here. The parameters represent the new window size.
    }

    @Override
    public void render() {
        // Draw your application here.
        // methods don't exist yet, but these methods will be used to get user input, game logic, and draw the game
        input();
        logic();
        draw();
    }

    // methods for render
    private void input() {
        float speed = 4f; // sets the speed of the bucket
        float delta = Gdx.graphics.getDeltaTime(); // to make sure its not super fast on other

        if (Gdx.input.isKeyPressed(Input.Keys.RIGHT) ||  Gdx.input.isKeyPressed(Input.Keys.D)) {
            bucketSprite.translateX(speed * delta);
        }
        else if (Gdx.input.isKeyPressed(Input.Keys.LEFT) ||  Gdx.input.isKeyPressed(Input.Keys.A)) {
            bucketSprite.translateX(-speed * delta);
        }

        // find out where player clicked
        if (Gdx.input.isTouched()) {
            mouse.set(Gdx.input.getX(), Gdx.input.getY());
            viewport.unproject(mouse); // convert to world units
            bucketSprite.setCenterX(mouse.x); // change position of the bucket
        }

    }

    private void logic() {
        float worldWidth = viewport.getWorldWidth();
        float worldHeight = viewport.getWorldHeight();

        float bucketWidth = bucketSprite.getWidth();
        float bucketHeight = bucketSprite.getHeight();

        // stop bucket from moving off of screen (CLAMP)
        bucketSprite.setX(MathUtils.clamp(bucketSprite.getX(), 0, worldWidth - bucketWidth));

        float delta = Gdx.graphics.getDeltaTime();

        // bucketRectangle position and size should be same as the actual bucket
        bucketRectangle.set(bucketSprite.getX(), bucketSprite.getY(), bucketWidth, bucketHeight);

        // loop through drops
//        for (Sprite dropSprite : dropSprites) {
//            dropSprite.translateY(-2f * delta);
//        }

        for (int i = dropSprites.size-1; i >= 0; i--) {
            Sprite dropSprite = dropSprites.get(i);
            float dropWidth = dropSprite.getWidth();
            float dropHeight = dropSprite.getHeight();

            dropSprite.translateY(-2f * delta);

            // same for dropBucket
            dropRectangle.set(dropSprite.getX(), dropSprite.getY(), dropWidth, dropHeight);

            // if below view, deleted from list to prevent crashing
            if (dropSprite.getY() < -dropHeight) {
                dropSprites.removeIndex(i);
            } else if (bucketRectangle.overlaps(dropRectangle)) { // if drop and bucket interacts
                dropSprites.removeIndex(i); // remove drop from list
                sound.play();
                count++;
                System.out.println(count);
            }
        }

        timer += delta;
        if (timer > 2f) {
            timer = 0;
            createDroplet();
        }
    }

    private void draw() {
        // clears the scene
        ScreenUtils.clear(Color.BLACK);
        viewport.apply();

        batch.setProjectionMatrix(viewport.getCamera().combined);
        batch.begin();
        // add code to actually draw stuff
        float worldWidth = viewport.getWorldWidth(); // height and width of background
        float worldHeight = viewport.getWorldHeight();

        batch.draw(background, 0, 0, worldWidth, worldHeight);
        bucketSprite.draw(batch); // sprites have their own draw method

        for (Sprite dropSprite : dropSprites) {
            dropSprite.draw(batch);
        }

        batch.end();
    }

    // spawn droplets method
    private void createDroplet() {
        float dropWidth = 1;
        float dropHeight = 1;
        float worldWidth = viewport.getWorldWidth();
        float worldHeight = viewport.getWorldHeight();

        // create sprite
        Sprite dropSprite = new Sprite(drop);
        dropSprite.setSize(dropWidth, dropHeight);
        dropSprite.setX(MathUtils.random(0f, worldWidth - dropWidth));
        dropSprite.setY(worldHeight);
        dropSprites.add(dropSprite); // add to list of dropSprites
    }

    @Override
    public void pause() {
        // Invoked when your application is paused.
    }

    @Override
    public void resume() {
        // Invoked when your application is resumed after pause.
    }

    @Override
    public void dispose() {
        // Destroy application's resources here.
    }
}
