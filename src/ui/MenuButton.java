package ui;

import java.awt.Graphics;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;

import gamestates.Gamestate;
import utilz.LoadSave;
import static utilz.Constants.UI.Buttons.*;

public class MenuButton {
	private int xPos, yPos, rowIndex, index;
	private int xOffsetCenter = B_WIDTH / 2;
	private Gamestate state;
	private BufferedImage[] imgs;
	private boolean mouseOver, mousePressed;
	private Rectangle bounds;
	private String customLabel;

	public MenuButton(int xPos, int yPos, int rowIndex, Gamestate state) {
		this.xPos = xPos;
		this.yPos = yPos;
		this.rowIndex = rowIndex;
		this.state = state;
		loadImgs();
		initBounds();
	}

	public MenuButton(int xPos, int yPos, Gamestate state, String label) {
		this.xPos = xPos;
		this.yPos = yPos;
		this.state = state;
		this.customLabel = label;
		// Reuse the same atlas button art and state variants as Play / Options / Quit.
		this.rowIndex = 0;
		loadImgs();
		initBounds();
	}

	private void initBounds() {
		bounds = new Rectangle(xPos - xOffsetCenter, yPos, B_WIDTH, B_HEIGHT);
	}

	private void loadImgs() {
		imgs = new BufferedImage[3];
		BufferedImage temp = LoadSave.GetSpriteAtlas(LoadSave.MENU_BUTTONS);
		for (int i = 0; i < imgs.length; i++)
			imgs[i] = temp.getSubimage(i * B_WIDTH_DEFAULT, rowIndex * B_HEIGHT_DEFAULT, B_WIDTH_DEFAULT, B_HEIGHT_DEFAULT);
	}

	public void draw(Graphics g) {
		int x = xPos - xOffsetCenter;
		int y = yPos;
		g.drawImage(imgs[index], x, y, B_WIDTH, B_HEIGHT, null);
		if (customLabel == null)
			return;

		// The atlas row already supplies the exact frame, trim, shading, and
		// hover/pressed states used by the other menu buttons. Clear only its
		// old word area, then use the same warm pixel lettering treatment.
		g.setColor(new Color(218, 171, 118));
		g.fillRect(x + 28, y + 22, B_WIDTH - 56, B_HEIGHT - 44);

		int pixelX = customLabel.length() > 11 ? 3 : 4;
		int pixelY = 6;
		int textWidth = pixelTextWidth(customLabel, pixelX);
		int textX = x + (B_WIDTH - textWidth) / 2;
		int textY = y + (B_HEIGHT - 7 * pixelY) / 2;
		drawPixelText(g, customLabel, textX, textY, pixelX, pixelY,
				new Color(51, 50, 61), new Color(231, 205, 141));
	}

	private int pixelTextWidth(String value, int pixelX) {
		return (value.length() * 6 - 1) * pixelX;
	}

	private void drawPixelText(Graphics g, String value, int x, int y, int pixelX, int pixelY,
			Color outline, Color fill) {
		String[][] alphabet = {
				{ "01110", "10001", "10001", "11111", "10001", "10001", "10001" }, // A
				{ "11110", "10001", "10001", "11110", "10001", "10001", "11110" }, // B
				{ "01111", "10000", "10000", "10000", "10000", "10000", "01111" }, // C
				{ "11110", "10001", "10001", "10001", "10001", "10001", "11110" }, // D
				{ "11111", "10000", "10000", "11110", "10000", "10000", "11111" }, // E
				{ "11111", "10000", "10000", "11110", "10000", "10000", "10000" }, // F
				{ "01111", "10000", "10000", "10111", "10001", "10001", "01111" }, // G
				{ "10001", "10001", "10001", "11111", "10001", "10001", "10001" }, // H
				{ "11111", "00100", "00100", "00100", "00100", "00100", "11111" }, // I
				{ "00111", "00010", "00010", "00010", "10010", "10010", "01100" }, // J
				{ "10001", "10010", "10100", "11000", "10100", "10010", "10001" }, // K
				{ "10000", "10000", "10000", "10000", "10000", "10000", "11111" }, // L
				{ "10001", "11011", "10101", "10101", "10001", "10001", "10001" }, // M
				{ "10001", "11001", "10101", "10011", "10001", "10001", "10001" }, // N
				{ "01110", "10001", "10001", "10001", "10001", "10001", "01110" }, // O
				{ "11110", "10001", "10001", "11110", "10000", "10000", "10000" }, // P
				{ "01110", "10001", "10001", "10001", "10101", "10010", "01101" }, // Q
				{ "11110", "10001", "10001", "11110", "10100", "10010", "10001" }, // R
				{ "01111", "10000", "10000", "01110", "00001", "00001", "11110" }, // S
				{ "11111", "00100", "00100", "00100", "00100", "00100", "00100" }, // T
				{ "10001", "10001", "10001", "10001", "10001", "10001", "01110" }, // U
				{ "10001", "10001", "10001", "10001", "10001", "01010", "00100" }, // V
				{ "10001", "10001", "10001", "10101", "10101", "10101", "01010" }, // W
				{ "10001", "10001", "01010", "00100", "01010", "10001", "10001" }, // X
				{ "10001", "10001", "01010", "00100", "00100", "00100", "00100" }, // Y
				{ "11111", "00001", "00010", "00100", "01000", "10000", "11111" }  // Z
		};
		for (int i = 0; i < value.length(); i++) {
			char ch = Character.toUpperCase(value.charAt(i));
			if (ch == ' ') continue;
			int index = ch - 'A';
			if (index < 0 || index >= alphabet.length) continue;
			String[] glyph = alphabet[index];
			int glyphX = x + i * 6 * pixelX;
			// Draw a dark pixel rim first, then the warm face pixels.
			for (int row = 0; row < 7; row++) {
				for (int col = 0; col < 5; col++) {
					if (glyph[row].charAt(col) == '1') {
						g.setColor(new Color(183, 115, 87));
						g.fillRect(glyphX + col * pixelX + 2, y + row * pixelY + 3, pixelX + 1, pixelY + 1);
						g.setColor(outline);
						g.fillRect(glyphX + col * pixelX - 1, y + row * pixelY - 1,
								pixelX + 2, pixelY + 2);
					}
				}
			}
			for (int row = 0; row < 7; row++) {
				for (int col = 0; col < 5; col++) {
					if (glyph[row].charAt(col) == '1') {
						Color face = row < 2 ? new Color(240, 192, 136)
								: row >= 5 ? new Color(212, 100, 90) : fill;
						g.setColor(face);
						g.fillRect(glyphX + col * pixelX, y + row * pixelY, pixelX, pixelY);
					}
				}
			}
		}
	}

	public void update() {
		index = 0;
		if (mouseOver)
			index = 1;
		if (mousePressed)
			index = 2;
	}

	public boolean isMouseOver() {
		return mouseOver;
	}

	public void setMouseOver(boolean mouseOver) {
		this.mouseOver = mouseOver;
	}

	public boolean isMousePressed() {
		return mousePressed;
	}

	public void setMousePressed(boolean mousePressed) {
		this.mousePressed = mousePressed;
	}

	public Rectangle getBounds() {
		return bounds;
	}
 
	public void applyGamestate() {
		Gamestate.state = state;
	}

	public void resetBools() {
		mouseOver = false;
		mousePressed = false;
	}
	public Gamestate getState() {
		return state;
	}

}
