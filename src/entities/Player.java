package entities;

import static utilz.Constants.PlayerConstants.*;
import static utilz.HelpMethods.*;
import static utilz.Constants.*;
import static utilz.Constants.Directions.*;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Point;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.IdentityHashMap;
import java.util.Map;

import audio.AudioPlayer;
import gamestates.Playing;
import entities.PlayerBullet;
import main.Game;
import utilz.LoadSave;

public class Player extends Entity {

	private BufferedImage[][] animationsRight, animationsLeft;
	private BufferedImage[] aimRight, aimLeft, aimUpRight, aimUpLeft, aimUpCenter, aimDownRight, aimDownLeft;
	private BufferedImage[] proneRight, proneLeft, deathFrames;
	private boolean moving = false, movedThisFrame = false, attacking = false;
	private boolean left, right, jump;
	private boolean aimingUp, aimingDown, shooting;
	private boolean proneRequested;
	private int aimAniTick, aimAniIndex;
	private long nextShotTimeNanos;
	private static final long SHOOT_INTERVAL_NANOS = 250_000_000L;
	private static final int COYOTE_TIME_TICKS = 20; // 100 ms at this game's 200 UPS
	private static final int JUMP_BUFFER_TICKS = 16; // 80 ms at this game's 200 UPS
	private int coyoteTimeTicks;
	private int jumpBufferTicks;
	private final Map<BufferedImage, Integer> opaqueBottomCache = new IdentityHashMap<>();
	private final ArrayList<PlayerBullet> bullets = new ArrayList<>();
	private int[][] lvlData;
	private float xDrawOffset = 21 * Game.SCALE;
	private float yDrawOffset = 37 * Game.SCALE;

	// Jumping / Gravity
	private float jumpSpeed = -2.25f * Game.SCALE;
	private float fallSpeedAfterCollision = 0.5f * Game.SCALE;

	// StatusBarUI
	private BufferedImage statusBarImg;

	private int statusBarWidth = (int) (192 * Game.SCALE);
	private int statusBarHeight = (int) (58 * Game.SCALE);
	private int statusBarX = (int) (10 * Game.SCALE);
	private int statusBarY = (int) (10 * Game.SCALE);

	private int healthBarWidth = (int) (150 * Game.SCALE);
	private int healthBarHeight = (int) (4 * Game.SCALE);
	private int healthBarXStart = (int) (34 * Game.SCALE);
	private int healthBarYStart = (int) (14 * Game.SCALE);
	private int healthWidth = healthBarWidth;

	private int powerBarWidth = (int) (104 * Game.SCALE);
	private int powerBarHeight = (int) (2 * Game.SCALE);
	private int powerBarXStart = (int) (44 * Game.SCALE);
	private int powerBarYStart = (int) (34 * Game.SCALE);
	private int powerWidth = powerBarWidth;
	private int powerMaxValue = 200;
	private int powerValue = powerMaxValue;

	private int flipX = 0;
	private int flipW = 1;

	private boolean attackChecked;
	private Playing playing;

	private int tileY = 0;

	private boolean powerAttackActive;
	private int powerAttackTick;
	private int dashAnimationIndex;
	private boolean dashAttackSoundPlayed;
	private int powerGrowSpeed = 15;
	private int powerGrowTick;

	public Player(float x, float y, int width, int height, Playing playing) {
		super(x, y, width, height);
		this.playing = playing;
		this.state = IDLE;
		this.maxHealth = 100;
		this.currentHealth = maxHealth;
		this.walkSpeed = Game.SCALE * 1.0f;
		loadAnimations();
		initHitbox(20, 27);
		initAttackBox();
	}

	private void updateShooting() {
		long now = System.nanoTime();
		if (shooting && state != HIT && state != DEAD && now >= nextShotTimeNanos) {
			fireBulletInCurrentDirection();
			nextShotTimeNanos = now + SHOOT_INTERVAL_NANOS;
		}

		if (moving && (shooting || aimingUp || aimingDown)) {
			aimAniTick++;
			if (aimAniTick >= 5) {
				aimAniTick = 0;
				aimAniIndex = (aimAniIndex + 1) % 6;
			}
		} else if (!moving) {
			aimAniTick = 0;
			aimAniIndex = 0;
		}
	}

	/**
	 * Samples the player's facing/aim direction at the instant each shot is
	 * fired. This is important in mid-air: turning left/right between shots
	 * changes the direction of the next bullet, as in Contra.
	 */
	private void fireBulletInCurrentDirection() {
		boolean prone = isProne();
		float dx = flipW;
		float dy = 0f;

		if (!prone && aimingUp) {
			if (left != right) {
				dx = left ? -0.7071f : 0.7071f;
				dy = -0.7071f;
			} else {
				dx = 0f;
				dy = -1f;
			}
		} else if (!prone && aimingDown) {
			if (left != right) {
				dx = left ? -0.7071f : 0.7071f;
				dy = 0.7071f;
			} else {
				dx = 0f;
				dy = 1f;
			}
		}

		float scale = Game.SCALE;
		float startX;
		float startY;
		if (prone) {
			// The prone sprite holds the rifle low and fires horizontally.
			startX = flipW == 1 ? hitbox.x + hitbox.width + 3 * scale : hitbox.x - 3 * scale;
			startY = hitbox.y + hitbox.height * 0.78f;
		} else if (Math.abs(dx) < 0.01f) {
			startX = hitbox.x + hitbox.width / 2f;
			startY = dy < 0 ? hitbox.y + hitbox.height * 0.18f
					: hitbox.y + hitbox.height * 0.78f;
		} else {
			startX = dx > 0 ? hitbox.x + hitbox.width + 3 * scale : hitbox.x - 3 * scale;
			startY = dy < -0.1f ? hitbox.y + hitbox.height * 0.28f
					: dy > 0.1f ? hitbox.y + hitbox.height * 0.72f
					: hitbox.y + hitbox.height * 0.43f;
		}

		float speed = Game.SCALE * 3.5f;
		bullets.add(new PlayerBullet(startX, startY, dx * speed, dy * speed));
	}

	private boolean isProne() {
		return proneRequested && aimingDown && !inAir;
	}

	private void updateBullets() {
		Iterator<PlayerBullet> iterator = bullets.iterator();
		while (iterator.hasNext()) {
			PlayerBullet bullet = iterator.next();
			bullet.update(lvlData, playing);
			if (!bullet.isActive()) iterator.remove();
		}
	}

	public void setAimingUp(boolean value) {
		this.aimingUp = value;
		if (value) {
			this.aimingDown = false;
			this.proneRequested = false;
		}
	}
	public void setAimingDown(boolean value) {
		this.aimingDown = value;
		if (value) {
			this.aimingUp = false;
			// S pressed by itself enters prone. Once prone, the player may turn
			// with A/D and still fire horizontally until S is released. To aim
			// diagonally down, hold A/D first and then press S.
			this.proneRequested = !left && !right;
		} else {
			this.proneRequested = false;
		}
	}
	public void setShooting(boolean value) {
		if (value && !shooting)
			nextShotTimeNanos = 0L;
		this.shooting = value;
	}

	public void setSpawn(Point spawn) {
		this.x = spawn.x;
		this.y = spawn.y;
		hitbox.x = x;
		hitbox.y = y;
		airSpeed = 0f;
		// loadLvlData() is called before the actual level spawn is applied.
		// Recalculate grounding here so a temporary constructor position cannot
		// leave the player permanently marked as airborne.
		inAir = !IsEntityOnFloor(hitbox, lvlData);
		coyoteTimeTicks = inAir ? 0 : COYOTE_TIME_TICKS;
		jumpBufferTicks = 0;
	}

	private void initAttackBox() {
		attackBox = new Rectangle2D.Float(x, y, (int) (35 * Game.SCALE), (int) (20 * Game.SCALE));
		resetAttackBox();
	}

	public void update() {
		updateHealthBar();
		updatePowerBar();

		if (currentHealth <= 0 || state == DEAD) {
			if (state != DEAD) {
				state = DEAD;
				aniTick = 0;
				aniIndex = 0;
				attacking = false;
				shooting = false;
				pushDrawOffset = 0;
				playing.setPlayerDying(true);
				playing.getGame().getAudioPlayer().playEffect(AudioPlayer.DIE);

				// Keep the death sequence separate from jump/fall animation state.
				if (!IsEntityOnFloor(hitbox, lvlData)) {
					inAir = true;
					if (airSpeed < 0)
						airSpeed = 0;
				}
			} else if (aniIndex == getCustomSpriteAmount(DEAD) - 1 && aniTick >= ANI_SPEED - 1) {
				playing.setGameOver(true);
				playing.getGame().getAudioPlayer().stopSong();
				playing.getGame().getAudioPlayer().playEffect(AudioPlayer.GAMEOVER);
			} else {
				updateAnimationTick();
				updateVerticalPhysics();
			}
			return;
		}

		updateAttackBox();

		if (state == HIT) {
			moving = false;
			movedThisFrame = false;
			// Knockback is horizontal only. Recheck floor support after the
			// knockback step; otherwise a hit near a ledge could leave the player
			// marked grounded after the floor has disappeared.
			if (aniTick < ANI_SPEED / 2)
				pushBack(pushBackDir, lvlData, 1.25f);
			if (IsEntityOnFloor(hitbox, lvlData)) {
				if (!inAir)
					coyoteTimeTicks = COYOTE_TIME_TICKS;
			} else if (!inAir) {
				inAir = true;
				coyoteTimeTicks = COYOTE_TIME_TICKS;
			}
			pushDrawOffset = 0;
			updateVerticalPhysics();
		} else
			updatePos();

		updateShooting();
		updateBullets();

		if (movedThisFrame) {
			checkPotionTouched();
			checkSpikesTouched();
			checkInsideWater();
			tileY = (int) (hitbox.y / Game.TILES_SIZE);
		}

		// The dash duration and animation must advance even if the player is
		// temporarily blocked or no longer has horizontal input.
		if (powerAttackActive) {
			powerAttackTick++;
			dashAnimationIndex = Math.min(5, powerAttackTick / 6);
			if (powerAttackTick >= 35) {
				powerAttackTick = 0;
				dashAnimationIndex = 0;
				dashAttackSoundPlayed = false;
				powerAttackActive = false;
			}
		}

		if (attacking || powerAttackActive)
			checkAttack();

		updateAnimationTick();
		setAnimation();
	}

	private void checkInsideWater() {
		if (IsEntityInWater(hitbox, playing.getLevelManager().getCurrentLevel().getLevelData()))
			currentHealth = 0;
	}

	private void checkSpikesTouched() {
		playing.checkSpikesTouched(this);
	}

	private void checkPotionTouched() {
		playing.checkPotionTouched(hitbox);
	}

	private void checkAttack() {
		if (powerAttackActive) {
			// Apply dash contact damage in short intervals, but play the attack
			// sound only once for the whole dash instead of every update tick.
			if (powerAttackTick % 6 == 0) {
				playing.checkEnemyHit(attackBox);
				playing.checkObjectHit(attackBox);
			}
			if (!dashAttackSoundPlayed) {
				playing.getGame().getAudioPlayer().playAttackSound();
				dashAttackSoundPlayed = true;
			}
			return;
		}

		if (attackChecked || aniIndex != 1)
			return;
		attackChecked = true;
		playing.checkEnemyHit(attackBox);
		playing.checkObjectHit(attackBox);
		playing.getGame().getAudioPlayer().playAttackSound();
	}

	private void setAttackBoxOnRightSide() {
		attackBox.x = hitbox.x + hitbox.width - (int) (Game.SCALE * 5);
	}

	private void setAttackBoxOnLeftSide() {
		attackBox.x = hitbox.x - hitbox.width - (int) (Game.SCALE * 10);
	}

	private void updateAttackBox() {
		if (right && left) {
			if (flipW == 1) {
				setAttackBoxOnRightSide();
			} else {
				setAttackBoxOnLeftSide();
			}

		} else if (right || (powerAttackActive && flipW == 1))
			setAttackBoxOnRightSide();
		else if (left || (powerAttackActive && flipW == -1))
			setAttackBoxOnLeftSide();

		attackBox.y = hitbox.y + (Game.SCALE * 10);
	}

	private void updateHealthBar() {
		healthWidth = (int) ((currentHealth / (float) maxHealth) * healthBarWidth);
	}

	private void updatePowerBar() {
		powerWidth = (int) ((powerValue / (float) powerMaxValue) * powerBarWidth);

		powerGrowTick++;
		if (powerGrowTick >= powerGrowSpeed) {
			powerGrowTick = 0;
			changePower(1);
		}
	}

	public void render(Graphics g, int lvlOffset) {
		BufferedImage sprite = getCurrentSprite();
		int spriteX = (int) (hitbox.x - xDrawOffset) - lvlOffset;
		// Align each animation frame by its actual opaque bottom edge. Some of
		// the original left-facing, death, and aiming frames have transparent
		// padding below the boots; a fixed draw offset makes those poses hover.
		int opaqueBottom = getOpaqueBottom(sprite);
		float frameScaleY = height / (float) sprite.getHeight();
		int spriteY = Math.round(hitbox.y + hitbox.height - opaqueBottom * frameScaleY);
		if (powerAttackActive)
			drawDashEffect(g, spriteX, spriteY);
		g.drawImage(sprite, spriteX, spriteY, width, height, null);
		if (attacking && state == ATTACK)
			drawGunBashEffect(g, spriteX, spriteY);
		for (PlayerBullet bullet : bullets)
			if (bullet.isActive()) bullet.draw(g, lvlOffset);
//		drawHitbox(g, lvlOffset);
//		drawAttackBox(g, lvlOffset);
		drawUI(g);
	}

	private BufferedImage getCurrentSprite() {
		boolean facingLeft = flipW == -1;
		if (state == DEAD)
			return frame(deathFrames, aniIndex);
		if (state == HIT) {
			BufferedImage[][] hitDirection = facingLeft ? animationsLeft : animationsRight;
			// Do not show a standing hit pose while the player is still airborne.
			// Keep the normal jump/fall silhouette during knockback so it doesn't
			// look like the soldier is hovering in place.
			if (inAir) {
				if (airSpeed < 0) {
					int jumpFrame = Math.min(3, aniTick * 4 / ANI_SPEED);
					return frame(hitDirection[JUMP], jumpFrame);
				}
				return hitDirection[FALLING][0];
			}
			return hitDirection[HIT][0];
		}

		// The charged dash uses the soldier's own run cycle at dash speed.
		// This keeps the player artwork consistent instead of swapping to the
		// tutorial's unrelated default character during the move.
		if (powerAttackActive)
			return frame(facingLeft ? animationsLeft[RUNNING] : animationsRight[RUNNING], dashAnimationIndex);

		if (attacking || state == ATTACK)
			return frame(facingLeft ? aimLeft : aimRight, aniIndex);

		// Jump/fall poses remain visible while firing. Bullets sample the current
		// facing direction on each timed shot instead of replacing the jump pose.
		if (inAir)
			return frame((facingLeft ? animationsLeft : animationsRight)[state], aniIndex);

		// S alone is prone even while firing; prone shots travel straight ahead.
		if (isProne())
			return facingLeft ? proneLeft[0] : proneRight[0];

		if (aimingUp) {
			if (left == right)
				return frame(aimUpCenter, moving ? aimAniIndex : 0);
			return frame(left ? aimUpLeft : aimUpRight, moving ? aimAniIndex : 0);
		}
		if (aimingDown)
			return frame(left == right ? (facingLeft ? aimDownLeft : aimDownRight)
					: (left ? aimDownLeft : aimDownRight), moving ? aimAniIndex : 0);
		if (shooting)
			return frame(facingLeft ? aimLeft : aimRight, moving ? aimAniIndex : 0);

		BufferedImage[][] source = facingLeft ? animationsLeft : animationsRight;
		return frame(source[state], aniIndex);
	}

	private int getOpaqueBottom(BufferedImage image) {
		Integer cached = opaqueBottomCache.get(image);
		if (cached != null)
			return cached;
		for (int y = image.getHeight() - 1; y >= 0; y--) {
			for (int x = 0; x < image.getWidth(); x++) {
				if ((image.getRGB(x, y) >>> 24) != 0) {
					int bottom = y + 1;
					opaqueBottomCache.put(image, bottom);
					return bottom;
				}
			}
		}
		opaqueBottomCache.put(image, image.getHeight());
		return image.getHeight();
	}

	private BufferedImage frame(BufferedImage[] frames, int index) {
		return frames[Math.max(0, Math.min(index, frames.length - 1))];
	}

	/** Draws the rifle barrel extending forward during the melee bash. */
	private void drawGunBashEffect(Graphics g, int spriteX, int spriteY) {
		int[] extensionByFrame = { 2, 5, 9, 12, 8, 3 };
		int extension = extensionByFrame[Math.max(0, Math.min(aniIndex, extensionByFrame.length - 1))] * (int) Game.SCALE;
		int direction = flipW;
		int scale = (int) Game.SCALE;
		int muzzleX = spriteX + (direction == 1 ? 44 : 20) * scale;
		int barrelY = spriteY + 40 * scale;
		int leftEdge = direction == 1 ? muzzleX : muzzleX - extension;
		int barrelWidth = Math.max(scale, extension);

		// Dark pixel outline, warm metal body, and a pink highlight matching
		// the weapon palette already present in the supplied Piskel artwork.
		g.setColor(new Color(0, 0, 0));
		g.fillRect(leftEdge, barrelY - scale, barrelWidth + scale, 4 * scale);
		g.setColor(new Color(210, 180, 140));
		g.fillRect(leftEdge + (direction == 1 ? scale : 0), barrelY, Math.max(scale, barrelWidth - scale), 2 * scale);
		g.setColor(new Color(255, 102, 204));
		g.fillRect(direction == 1 ? leftEdge + barrelWidth - scale : leftEdge, barrelY - scale, scale, scale);

		if (aniIndex >= 2 && aniIndex <= 4) {
			int tipX = direction == 1 ? leftEdge + barrelWidth : leftEdge;
			g.setColor(new Color(255, 232, 164));
			g.fillRect(tipX, barrelY - 2 * scale, scale, 6 * scale);
		}
	}

	/** Short speed streaks make the existing charged power attack read as a dash. */
	private void drawDashEffect(Graphics g, int spriteX, int spriteY) {
		int direction = flipW;
		int scale = (int) Game.SCALE;
		int trailX = direction == 1 ? spriteX - 13 * scale : spriteX + width;
		int[] yRows = { 25, 33, 41 };
		int[] lengths = { 8, 12, 6 };
		for (int i = 0; i < yRows.length; i++) {
			int x = direction == 1 ? trailX : trailX - lengths[i] * scale;
			g.setColor(new Color(255, 221, 155, 175 - i * 30));
			g.fillRect(x, spriteY + yRows[i] * scale, lengths[i] * scale, scale);
		}
	}

	private void drawUI(Graphics g) {
		// Background ui
		g.drawImage(statusBarImg, statusBarX, statusBarY, statusBarWidth, statusBarHeight, null);

		// Health bar
		g.setColor(Color.red);
		g.fillRect(healthBarXStart + statusBarX, healthBarYStart + statusBarY, healthWidth, healthBarHeight);

		// Power Bar
		g.setColor(Color.yellow);
		g.fillRect(powerBarXStart + statusBarX, powerBarYStart + statusBarY, powerWidth, powerBarHeight);
	}

	private void updateAnimationTick() {
		aniTick++;
		if (aniTick >= ANI_SPEED) {
			aniTick = 0;
			aniIndex++;
			if (aniIndex >= getCustomSpriteAmount(state)) {
				if (state == DEAD) {
					aniIndex = getCustomSpriteAmount(DEAD) - 1;
					aniTick = ANI_SPEED - 1;
					return;
				}
				aniIndex = 0;
				attacking = false;
				attackChecked = false;
				if (state == HIT) {
					newState(IDLE);
					pushDrawOffset = 0;
					if (IsEntityOnFloor(hitbox, lvlData))
						resetInAir();
					else
						inAir = true;
				}
			}
		}
	}

	private int getCustomSpriteAmount(int action) {
		switch (action) {
		case IDLE: return 2;
		case RUNNING: return 6;
		case JUMP: return 4;
		case FALLING: return 1;
		case ATTACK: return 6;
		case HIT: return 1;
		case DEAD: return 4;
		default: return 1;
		}
	}

	private void setAnimation() {
		int startAni = state;

		if (state == HIT || state == DEAD)
			return;

		if (moving)
			state = RUNNING;
		else
			state = IDLE;

		if (inAir) {
			if (airSpeed < 0)
				state = JUMP;
			else
				state = FALLING;
		}

		if (powerAttackActive) {
			state = ATTACK;
			aniIndex = 1;
			aniTick = 0;
			return;
		}

		if (attacking) {
			state = ATTACK;
			if (startAni != ATTACK) {
				aniIndex = 0;
				aniTick = 0;
				return;
			}
		}
		if (startAni != state)
			resetAniTick();
	}

	private void resetAniTick() {
		aniTick = 0;
		aniIndex = 0;
	}

	private void updatePos() {
		moving = false;
		movedThisFrame = false;
		float oldX = hitbox.x;
		float oldY = hitbox.y;

		boolean onFloorAtStart = IsEntityOnFloor(hitbox, lvlData);
		if (onFloorAtStart && (!inAir || airSpeed >= 0)) {
			if (inAir)
				resetInAir();
			coyoteTimeTicks = COYOTE_TIME_TICKS;
		} else if (coyoteTimeTicks > 0) {
			coyoteTimeTicks--;
		}

		float xSpeed = 0;
		if (left && !right) {
			xSpeed -= walkSpeed;
			flipX = width;
			flipW = -1;
		}
		if (right && !left) {
			xSpeed += walkSpeed;
			flipX = 0;
			flipW = 1;
		}

		if (powerAttackActive) {
			if ((!left && !right) || (left && right))
				xSpeed = flipW == -1 ? -walkSpeed : walkSpeed;
			xSpeed *= 3;
		}

		if (Math.abs(xSpeed) > 0.001f)
			updateXPos(xSpeed);

		// The actual spawn and the horizontal movement can change floor support.
		// Preserve a short coyote window after leaving a ledge, and refresh it
		// whenever the player is genuinely supported.
		boolean onFloorAfterMove = IsEntityOnFloor(hitbox, lvlData);
		if (onFloorAfterMove && (!inAir || airSpeed >= 0)) {
			if (inAir)
				resetInAir();
			coyoteTimeTicks = COYOTE_TIME_TICKS;
		} else if (!onFloorAfterMove && !inAir) {
			inAir = true;
		}

		// Jump buffering lets a press made just before/at an edge be consumed
		// as soon as the ground/coyote window is available.
		if (jumpBufferTicks > 0 && !powerAttackActive
				&& (!inAir || coyoteTimeTicks > 0)) {
			jump();
			jumpBufferTicks = 0;
		} else if (jumpBufferTicks > 0) {
			jumpBufferTicks--;
		}

		updateVerticalPhysics();

		moving = Math.abs(hitbox.x - oldX) > 0.01f;
		movedThisFrame = moving || Math.abs(hitbox.y - oldY) > 0.01f;
	}

	private void updateVerticalPhysics() {
		if (!inAir)
			return;
		if (CanMoveHere(hitbox.x, hitbox.y + airSpeed, hitbox.width, hitbox.height, lvlData)) {
			hitbox.y += airSpeed;
			airSpeed += GRAVITY;
		} else {
			hitbox.y = GetEntityYPosUnderRoofOrAboveFloor(hitbox, airSpeed);
			if (airSpeed > 0) {
				resetInAir();
			} else {
				airSpeed = fallSpeedAfterCollision;
			}
		}
	}

	private void jump() {
		if (inAir && coyoteTimeTicks <= 0)
			return;
		playing.getGame().getAudioPlayer().playEffect(AudioPlayer.JUMP);
		inAir = true;
		airSpeed = jumpSpeed;
		coyoteTimeTicks = 0;
	}

	private void resetInAir() {
		inAir = false;
		airSpeed = 0f;
		coyoteTimeTicks = COYOTE_TIME_TICKS;
	}

	private void updateXPos(float xSpeed) {
		if (CanMoveHere(hitbox.x + xSpeed, hitbox.y, hitbox.width, hitbox.height, lvlData))
			hitbox.x += xSpeed;
		else {
			hitbox.x = GetEntityXPosNextToWall(hitbox, xSpeed);
			if (powerAttackActive) {
				powerAttackActive = false;
				powerAttackTick = 0;
				dashAnimationIndex = 0;
				dashAttackSoundPlayed = false;
			}
		}
	}

	public void changeHealth(int value) {
		if (value < 0) {
			if (state == HIT || state == DEAD)
				return;
			newState(HIT);
			pushDrawOffset = 0;
		}

		currentHealth += value;
		currentHealth = Math.max(Math.min(currentHealth, maxHealth), 0);
	}

	public void changeHealth(int value, Enemy e) {
		if (state == HIT || state == DEAD)
			return;
		changeHealth(value);
		pushBackOffsetDir = UP;
		pushDrawOffset = 0;

		if (e.getHitbox().x < hitbox.x)
			pushBackDir = RIGHT;
		else
			pushBackDir = LEFT;
	}

	public void kill() {
		currentHealth = 0;
	}

	public void changePower(int value) {
		powerValue += value;
		powerValue = Math.max(Math.min(powerValue, powerMaxValue), 0);
	}

	private void loadAnimations() {
		animationsRight = new BufferedImage[7][8];
		animationsLeft = new BufferedImage[7][8];

		BufferedImage[] idleR = loadFrames("idle_right", 2);
		BufferedImage[] idleL = loadFrames("idle_left", 2);
		BufferedImage[] runR = loadFrames("run_right", 6);
		BufferedImage[] runL = loadFrames("run_left", 6);
		BufferedImage[] jumpR = loadFrames("jump_right", 4);
		BufferedImage[] jumpL = loadFrames("jump_left", 4);
		BufferedImage[] aimR = loadFrames("aim_right", 6);
		BufferedImage[] aimL = loadFrames("aim_left", 6);
		BufferedImage[] proneR = loadFrames("prone_right", 1);
		BufferedImage[] proneL = loadFrames("prone_left", 1);
		deathFrames = loadFrames("death", 4);

		setRow(animationsRight, IDLE, idleR);
		setRow(animationsLeft, IDLE, idleL);
		setRow(animationsRight, RUNNING, runR);
		setRow(animationsLeft, RUNNING, runL);
		setRow(animationsRight, JUMP, jumpR);
		setRow(animationsLeft, JUMP, jumpL);
		setRow(animationsRight, FALLING, new BufferedImage[] { jumpR[jumpR.length - 1] });
		setRow(animationsLeft, FALLING, new BufferedImage[] { jumpL[jumpL.length - 1] });
		setRow(animationsRight, ATTACK, aimR);
		setRow(animationsLeft, ATTACK, aimL);
		setRow(animationsRight, HIT, new BufferedImage[] { idleR[0] });
		setRow(animationsLeft, HIT, new BufferedImage[] { idleL[0] });
		setRow(animationsRight, DEAD, deathFrames);
		setRow(animationsLeft, DEAD, deathFrames);

		aimRight = aimR;
		aimLeft = aimL;
		aimUpRight = loadFrames("aim_up_right", 6);
		aimUpLeft = loadFrames("aim_up_left", 6);
		aimUpCenter = loadFrames("aim_up_center", 6);
		aimDownRight = loadFrames("aim_down_right", 6);
		aimDownLeft = loadFrames("aim_down_left", 6);
		proneRight = proneR;
		proneLeft = proneL;

		statusBarImg = LoadSave.GetSpriteAtlas(LoadSave.STATUS_BAR);
	}

	private BufferedImage[] loadFrames(String name, int count) {
		BufferedImage[] frames = new BufferedImage[count];
		for (int i = 0; i < count; i++) {
			frames[i] = LoadSave.GetSpriteAtlas("custom_player/" + name + "_" + (i + 1) + ".png");
			if (frames[i] == null)
				throw new IllegalStateException("Missing custom player frame: " + name + "_" + (i + 1) + ".png");
		}
		return frames;
	}

	private void setRow(BufferedImage[][] target, int row, BufferedImage[] frames) {
		for (int i = 0; i < target[row].length; i++)
			target[row][i] = frames[Math.min(i, frames.length - 1)];
	}

	public void loadLvlData(int[][] lvlData) {
		this.lvlData = lvlData;
		inAir = !IsEntityOnFloor(hitbox, lvlData);
		coyoteTimeTicks = inAir ? 0 : COYOTE_TIME_TICKS;
	}

	public void resetDirBooleans() {
		left = false;
		right = false;
		jump = false;
		jumpBufferTicks = 0;
		aimingUp = false;
		aimingDown = false;
		proneRequested = false;
		shooting = false;
	}

	public void setAttacking(boolean attacking) {
		this.attacking = attacking;
	}

	public boolean isLeft() {
		return left;
	}

	public void setLeft(boolean left) {
		this.left = left;
	}

	public boolean isRight() {
		return right;
	}

	public void setRight(boolean right) {
		this.right = right;
	}

	public void setJump(boolean jump) {
		this.jump = jump;
		if (jump)
			jumpBufferTicks = JUMP_BUFFER_TICKS;
	}

	public void resetAll() {
		resetDirBooleans();
		inAir = false;
		attacking = false;
		moving = false;
		movedThisFrame = false;
		shooting = false;
		aimingUp = false;
		aimingDown = false;
		nextShotTimeNanos = 0L;
		coyoteTimeTicks = IsEntityOnFloor(hitbox, lvlData) ? COYOTE_TIME_TICKS : 0;
		jumpBufferTicks = 0;
		bullets.clear();
		airSpeed = 0f;
		state = IDLE;
		currentHealth = maxHealth;
		powerAttackActive = false;
		powerAttackTick = 0;
		dashAnimationIndex = 0;
		dashAttackSoundPlayed = false;
		attackChecked = false;
		powerValue = powerMaxValue;

		hitbox.x = x;
		hitbox.y = y;
		resetAttackBox();

		inAir = !IsEntityOnFloor(hitbox, lvlData);
		coyoteTimeTicks = inAir ? 0 : COYOTE_TIME_TICKS;
	}

	private void resetAttackBox() {
		if (flipW == 1)
			setAttackBoxOnRightSide();
		else
			setAttackBoxOnLeftSide();
	}

	public int getTileY() {
		return tileY;
	}

	public void powerAttack() {
		if (powerAttackActive)
			return;
		if (powerValue >= 60) {
			powerAttackActive = true;
			powerAttackTick = 0;
			dashAnimationIndex = 0;
			dashAttackSoundPlayed = false;
			changePower(-60);
		}

	}

}