package br.com.cauadev.voxel.screens;

import br.com.cauadev.voxel.VoxelGame;
import br.com.cauadev.voxel.network.MultiplayerConfig;
import br.com.cauadev.voxel.ui.UISkinFactory;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.ui.TextField;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.viewport.ScreenViewport;

public final class MainMenuScreen extends ScreenAdapter {
    private final VoxelGame game;
    private final Stage stage;
    private final Skin skin;
    private final Label statusLabel;

    public MainMenuScreen(VoxelGame game) {
        this.game = game;
        this.stage = new Stage(new ScreenViewport(), game.getSpriteBatch());
        this.skin = UISkinFactory.create();

        Table root = new Table();
        root.setFillParent(true);
        root.pad(32f);
        stage.addActor(root);

        Label title = new Label("Minecraft2", skin);
        title.setFontScale(3f);
        Label subtitle = new Label("Voxel Sandbox", skin);
        subtitle.setColor(new Color(0.72f, 0.84f, 0.78f, 1f));
        statusLabel = new Label("", skin);

        TextButton start = new TextButton("Iniciar jogo", skin);
        TextButton host = new TextButton("Hospedar sala", skin);
        TextField address = new TextField("", skin);
        address.setMessageText("IP:porta do amigo");
        TextButton join = new TextButton("Entrar na sala", skin);
        TextButton settings = new TextButton("Configuracoes", skin);
        TextButton exit = new TextButton("Sair", skin);

        start.addListener(new ClickListener() {
            @Override
            public void clicked(com.badlogic.gdx.scenes.scene2d.InputEvent event, float x, float y) {
                game.setScreen(new GameScreen(game));
                dispose();
            }
        });
        host.addListener(new ClickListener() {
            @Override
            public void clicked(com.badlogic.gdx.scenes.scene2d.InputEvent event, float x, float y) {
                game.setScreen(new GameScreen(game, MultiplayerConfig.host()));
                dispose();
            }
        });
        join.addListener(new ClickListener() {
            @Override
            public void clicked(com.badlogic.gdx.scenes.scene2d.InputEvent event, float x, float y) {
                game.setScreen(new GameScreen(game, MultiplayerConfig.client(address.getText())));
                dispose();
            }
        });
        settings.addListener(new ClickListener() {
            @Override
            public void clicked(com.badlogic.gdx.scenes.scene2d.InputEvent event, float x, float y) {
                statusLabel.setText("Configuracoes: base pronta para volume, graficos e controles.");
            }
        });
        exit.addListener(new ClickListener() {
            @Override
            public void clicked(com.badlogic.gdx.scenes.scene2d.InputEvent event, float x, float y) {
                Gdx.app.exit();
            }
        });

        root.add(title).padBottom(4f).row();
        root.add(subtitle).padBottom(34f).row();
        root.add(start).width(240f).height(48f).pad(6f).row();
        root.add(host).width(240f).height(48f).pad(6f).row();
        root.add(address).width(240f).height(42f).pad(6f).row();
        root.add(join).width(240f).height(48f).pad(6f).row();
        root.add(settings).width(240f).height(48f).pad(6f).row();
        root.add(exit).width(240f).height(48f).pad(6f).row();
        root.add(statusLabel).width(520f).padTop(16f).row();
    }

    @Override
    public void show() {
        Gdx.input.setCursorCatched(false);
        Gdx.input.setInputProcessor(stage);
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0.04f, 0.06f, 0.07f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT | GL20.GL_DEPTH_BUFFER_BIT);
        stage.act(delta);
        stage.draw();
    }

    @Override
    public void resize(int width, int height) {
        stage.getViewport().update(width, height, true);
    }

    @Override
    public void dispose() {
        stage.dispose();
        skin.dispose();
    }
}
