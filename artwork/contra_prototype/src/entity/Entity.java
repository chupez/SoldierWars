package entity;

import java.awt.image.BufferedImage;

public class Entity {

	public int x, y;
	public int speed;
	
	public BufferedImage stand_left, run_left1, run_left2, run_left3, run_left4, run_left5, run_left6, 
				stand_right, run_right1, run_right2, run_right3, run_right4, run_right5, run_right6,
				look_up_right, look_up_left, prune_right, prune_left;
	public String direction;
	
	public int spriteCounter = 0;
	public int spriteNum = 1;
}
