package br.com.cauadev.voxel.ui;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.ui.TextField;

public final class UISkinFactory {
    private UISkinFactory() {
    }

    public static Skin create() {
        Skin skin = new Skin();
        BitmapFont font = new BitmapFont();
        skin.add("default-font", font);
        skin.add("white", makeTexture(Color.WHITE));

        Label.LabelStyle labelStyle = new Label.LabelStyle();
        labelStyle.font = font;
        labelStyle.fontColor = Color.WHITE;
        skin.add("default", labelStyle);

        TextButton.TextButtonStyle buttonStyle = new TextButton.TextButtonStyle();
        buttonStyle.font = font;
        buttonStyle.fontColor = Color.WHITE;
        buttonStyle.up = skin.newDrawable("white", new Color(0.10f, 0.12f, 0.14f, 0.92f));
        buttonStyle.down = skin.newDrawable("white", new Color(0.22f, 0.42f, 0.35f, 0.96f));
        buttonStyle.over = skin.newDrawable("white", new Color(0.18f, 0.24f, 0.27f, 0.96f));
        skin.add("default", buttonStyle);

        TextButton.TextButtonStyle selected = new TextButton.TextButtonStyle(buttonStyle);
        selected.up = skin.newDrawable("white", new Color(0.22f, 0.48f, 0.34f, 0.96f));
        selected.fontColor = Color.WHITE;
        skin.add("selected", selected);

        TextField.TextFieldStyle textFieldStyle = new TextField.TextFieldStyle();
        textFieldStyle.font = font;
        textFieldStyle.fontColor = Color.WHITE;
        textFieldStyle.cursor = skin.newDrawable("white", Color.WHITE);
        textFieldStyle.selection = skin.newDrawable("white", new Color(0.22f, 0.48f, 0.34f, 0.7f));
        textFieldStyle.background = skin.newDrawable("white", new Color(0.05f, 0.06f, 0.07f, 0.96f));
        textFieldStyle.messageFont = font;
        textFieldStyle.messageFontColor = new Color(0.65f, 0.70f, 0.72f, 1f);
        skin.add("default", textFieldStyle);

        return skin;
    }

    private static Texture makeTexture(Color color) {
        Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmap.setColor(color);
        pixmap.fill();
        Texture texture = new Texture(pixmap);
        pixmap.dispose();
        return texture;
    }
}
