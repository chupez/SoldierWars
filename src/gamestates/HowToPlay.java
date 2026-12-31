package gamestates;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.event.KeyEvent;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;

import main.Game;
import ui.MenuButton;
import utilz.LoadSave;

/** Help page showing the controls used by Soldier Wars. */
public class HowToPlay extends State implements Statemethods {

    private BufferedImage backgroundImg;
    private final MenuButton backButton;
    private final Font titleFont = new Font(Font.MONOSPACED, Font.BOLD, 42);
    private final Font sectionFont = new Font(Font.MONOSPACED, Font.BOLD, 25);
    private final Font textFont = new Font(Font.MONOSPACED, Font.PLAIN, 22);
    private final Font keyFont = new Font(Font.MONOSPACED, Font.BOLD, 21);

    public HowToPlay(Game game) {
        super(game);
        backgroundImg = LoadSave.GetSpriteAtlas(LoadSave.MENU_BACKGROUND_IMG);
        backButton = new MenuButton(Game.GAME_WIDTH / 2, (int) (365 * Game.SCALE),
                Gamestate.MENU, "BACK TO MENU");
    }

    @Override
    public void update() {
        backButton.update();
    }

    @Override
    public void draw(Graphics g) {
        g.drawImage(backgroundImg, 0, 0, Game.GAME_WIDTH, Game.GAME_HEIGHT, null);

        int panelX = 74;
        int panelY = 42;
        int panelW = Game.GAME_WIDTH - 148;
        int panelH = Game.GAME_HEIGHT - 84;

        g.setColor(new Color(20, 18, 28, 218));
        g.fillRoundRect(panelX, panelY, panelW, panelH, 30, 30);
        g.setColor(new Color(229, 177, 116));
        g.drawRoundRect(panelX, panelY, panelW, panelH, 30, 30);

        g.setFont(titleFont);
        drawCentered(g, "HOW TO PLAY", Game.GAME_WIDTH / 2, 112, new Color(255, 225, 166));
        g.setColor(new Color(224, 204, 177));
        g.drawLine(panelX + 55, 145, panelX + panelW - 55, 145);

        int leftX = 170;
        int rightX = Game.GAME_WIDTH / 2 + 60;
        drawSection(g, "MOVEMENT & AIMING", leftX, 205);
        drawSection(g, "COMBAT & GAME", rightX, 205);

        int rowStart = 272;
        int rowGap = 104;
        drawControl(g, leftX, rowStart, "A / D", "Move left and right");
        drawControl(g, leftX, rowStart + rowGap, "SPACE", "Jump");
        drawControl(g, leftX, rowStart + rowGap * 2, "W", "Aim upward");
        drawControl(g, leftX, rowStart + rowGap * 3, "S", "Press S first to enter prone");

        drawControl(g, rightX, rowStart, "Z / J", "Hold to fire");
        drawControl(g, rightX, rowStart + rowGap, "X / LEFT CLICK", "Rifle-bash melee attack");
        drawControl(g, rightX, rowStart + rowGap * 2, "RIGHT CLICK", "Charged dash attack");
        drawControl(g, rightX, rowStart + rowGap * 3, "ESC", "Pause the game");

        g.setFont(textFont);
        g.setColor(new Color(235, 220, 199));
        drawCentered(g, "S first = prone; hold A/D before S for diagonal downward aim.", Game.GAME_WIDTH / 2, 680,
                new Color(235, 220, 199));
        drawCentered(g, "Hold Z/J: one shot every 0.25s; jumping shots follow your current facing/aim.", Game.GAME_WIDTH / 2, 710,
                new Color(235, 220, 199));
        backButton.draw(g);
    }

    private void drawSection(Graphics g, String label, int x, int y) {
        g.setFont(sectionFont);
        g.setColor(new Color(246, 191, 117));
        g.drawString(label, x, y);
    }

    private void drawControl(Graphics g, int x, int y, String key, String description) {
        int keyW = Math.max(102, g.getFontMetrics(keyFont).stringWidth(key) + 28);
        int keyH = 54;
        g.setColor(new Color(69, 43, 43));
        g.fillRoundRect(x, y, keyW, keyH, 12, 12);
        g.setColor(new Color(224, 165, 100));
        g.drawRoundRect(x, y, keyW, keyH, 12, 12);
        g.setFont(keyFont);
        g.setColor(new Color(255, 222, 164));
        FontMetrics fm = g.getFontMetrics();
        g.drawString(key, x + (keyW - fm.stringWidth(key)) / 2,
                y + (keyH - fm.getHeight()) / 2 + fm.getAscent());
        g.setFont(textFont);
        g.setColor(new Color(245, 235, 222));
        g.drawString(description, x + keyW + 22, y + 35);
    }

    private void drawCentered(Graphics g, String value, int centerX, int y, Color color) {
        FontMetrics fm = g.getFontMetrics();
        g.setColor(color);
        g.drawString(value, centerX - fm.stringWidth(value) / 2, y);
    }

    @Override
    public void mousePressed(MouseEvent e) {
        if (isIn(e, backButton))
            backButton.setMousePressed(true);
    }

    @Override
    public void mouseReleased(MouseEvent e) {
        if (isIn(e, backButton) && backButton.isMousePressed())
            setGamestate(Gamestate.MENU);
        backButton.resetBools();
    }

    @Override
    public void mouseMoved(MouseEvent e) {
        backButton.setMouseOver(isIn(e, backButton));
    }

    @Override
    public void keyPressed(KeyEvent e) {
        if (e.getKeyCode() == KeyEvent.VK_ESCAPE || e.getKeyCode() == KeyEvent.VK_BACK_SPACE)
            setGamestate(Gamestate.MENU);
    }

    @Override
    public void keyReleased(KeyEvent e) {
    }

    @Override
    public void mouseClicked(MouseEvent e) {
    }
}
