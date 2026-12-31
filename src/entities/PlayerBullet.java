package entities;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.geom.Rectangle2D;

import gamestates.Playing;
import main.Game;
import static utilz.HelpMethods.CanMoveHere;

/** A simple player-fired projectile using the project's own hand-drawn soldier. */
public class PlayerBullet {
	private final Rectangle2D.Float hitbox;
	private final float velocityX;
	private final float velocityY;
	private boolean active = true;

	public PlayerBullet(float x, float y, float velocityX, float velocityY) {
		float w = 6f * Game.SCALE;
		float h = 3f * Game.SCALE;
		this.hitbox = new Rectangle2D.Float(x - w / 2f, y - h / 2f, w, h);
		this.velocityX = velocityX;
		this.velocityY = velocityY;
	}

	public void update(int[][] levelData, Playing playing) {
		if (!active) return;
		float nextX = hitbox.x + velocityX;
		float nextY = hitbox.y + velocityY;
		if (nextX < 0 || nextX + hitbox.width >= levelData[0].length * Game.TILES_SIZE
				|| nextY < 0 || nextY + hitbox.height >= levelData.length * Game.TILES_SIZE) {
			active = false;
			return;
		}
		if (!CanMoveHere(nextX, nextY, hitbox.width, hitbox.height, levelData)) {
			active = false;
			return;
		}
		hitbox.x = nextX;
		hitbox.y = nextY;
		if (playing.checkEnemyHit(hitbox)) active = false;
	}

	public void draw(Graphics g, int levelOffset) {
		int x = (int) hitbox.x - levelOffset;
		int y = (int) hitbox.y;
		g.setColor(new Color(255, 218, 92));
		g.fillRoundRect(x, y, (int) hitbox.width, (int) hitbox.height, (int) (3 * Game.SCALE), (int) (3 * Game.SCALE));
		g.setColor(new Color(255, 247, 198));
		g.fillOval(x, y, Math.max(2, (int) (2 * Game.SCALE)), Math.max(2, (int) (2 * Game.SCALE)));
	}

	public boolean isActive() { return active; }
}
