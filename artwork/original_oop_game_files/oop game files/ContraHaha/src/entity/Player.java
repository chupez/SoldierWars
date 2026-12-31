package entity;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.IOException;

import javax.imageio.ImageIO;

import main.GamePanel;
import main.KeyHandler;

public class Player extends Entity{

	GamePanel gp;
	KeyHandler keyH;
	
	public Player(GamePanel gp, KeyHandler keyH) {
		
		this.gp = gp;
		this.keyH = keyH;
		
		setDefaultValues();
		getPlayerImage();
	}
	
	public void setDefaultValues() {
		
		x = 100;
		y = 400;
		speed = 2;
		direction = "right";
	}
	
	public void getPlayerImage() {
		
		try {
			
			stand_right = ImageIO.read(getClass().getResourceAsStream("/player/standing right.png"));
			run_right1 = ImageIO.read(getClass().getResourceAsStream("/player/running right-1.png.png"));
			run_right2 = ImageIO.read(getClass().getResourceAsStream("/player/running right-2.png.png"));
			run_right3 = ImageIO.read(getClass().getResourceAsStream("/player/running right-3.png.png"));
			run_right4 = ImageIO.read(getClass().getResourceAsStream("/player/running right-4.png.png"));
			run_right5 = ImageIO.read(getClass().getResourceAsStream("/player/running right-5.png.png"));
			run_right6 = ImageIO.read(getClass().getResourceAsStream("/player/running right-6.png.png"));
			stand_left = ImageIO.read(getClass().getResourceAsStream("/player/standing left.png"));
			run_left1 = ImageIO.read(getClass().getResourceAsStream("/player/running left-1.png.png"));
			run_left2 = ImageIO.read(getClass().getResourceAsStream("/player/running left-2.png.png"));
			run_left3 = ImageIO.read(getClass().getResourceAsStream("/player/running left-3.png.png"));
			run_left4 = ImageIO.read(getClass().getResourceAsStream("/player/running left-4.png.png"));
			run_left5 = ImageIO.read(getClass().getResourceAsStream("/player/running left-5.png.png"));
			run_left6 = ImageIO.read(getClass().getResourceAsStream("/player/running left-6.png.png"));
			look_up_right = ImageIO.read(getClass().getResourceAsStream("/player/looking up(right).png"));
			look_up_left = ImageIO.read(getClass().getResourceAsStream("/player/looking up(left).png"));
			prune_right = ImageIO.read(getClass().getResourceAsStream("/player/prune (right)-1.png.png"));
			prune_left = ImageIO.read(getClass().getResourceAsStream("/player/prune (left)-1.png.png"));
			
		}catch(IOException e) {
			e.printStackTrace();
		}
	}
	public void update() {
	    boolean isMoving = keyH.upPressed || keyH.downPressed || keyH.leftPressed || keyH.rightPressed;

	    if (isMoving) {
	        if (keyH.upPressed) {
	            if (direction.equals("left")) {
	                direction = "up-left";
	            } 
	            if (direction.equals("right")) {
	                direction = "up-right";
	            }
	        } else if (keyH.downPressed) {
	            if (direction.equals("left")) {
	                direction = "down-left";
	            } 
	            if (direction.equals("right")) {
	                direction = "down-right";
	            }
	        } else if (keyH.leftPressed) {
	            direction = "left";
	            x -= speed;
	        } else if (keyH.rightPressed) {
	            direction = "right";
	            x += speed;
	        }

	        spriteCounter++;

	        if (spriteCounter > 12) {
	            spriteNum++;
	            if (spriteNum > 7) {
	                spriteNum = 2;
	            }
	            spriteCounter = 0;
	        }

	        if (x >= gp.screenWidth) {
	            x = -gp.tileSize;
	        } else if (x <= -gp.tileSize) {
	            x = gp.screenWidth;
	        }
	    } else {
	        if (direction.equals("up-right")) {
	            direction = "right";
	        }
	        if  (direction.equals("up-left")) {
	            direction = "left";
	        }
	        if (direction.equals("down-right")) {
	            direction = "right";
	        }
	        if  (direction.equals("down-left")) {
	            direction = "left";
	        }
	        spriteNum = 1;
	        spriteCounter = 0;
	    }
	}


	public void draw(Graphics2D g2) {
		
		
		BufferedImage image = null;
		
		switch(direction) {
		case "right":
			if(spriteNum == 1) {
				image = stand_right;
			}
			if(spriteNum == 2) {
				image = run_right1;
			}
			if(spriteNum == 3) {
				image = run_right2;
			}
			if(spriteNum == 4) {
				image = run_right3;
			}
			if(spriteNum == 5) {
				image = run_right4;
			}
			if(spriteNum == 6) {
				image = run_right5;
			}
			if(spriteNum == 7) {
				image = run_right6;
			}
			break;
		case "left":
			if(spriteNum == 1) {
				image = stand_left;
			}
			if(spriteNum == 2) {
				image = run_left1;
			}
			if(spriteNum == 3) {
				image = run_left2;
			}
			if(spriteNum == 4) {
				image = run_left3;
			}
			if(spriteNum == 5) {
				image = run_left4;
			}
			if(spriteNum == 6) {
				image = run_left5;
			}
			if(spriteNum == 7) {
				image = run_left6;
			}
			break;
		case "up-right":
			image = look_up_right;
			break;
		case "up-left":
			image = look_up_left;
			break;
		case "down-right":
		 	image = prune_right;
		 	break;
		 case "down-left":
			 	image = prune_left;
			 	break;
		 case "stand":
             if (spriteNum == 2) {
                 if (direction.equals("right")) {
                     image = stand_right;
                 } else if (direction.equals("left")) {
                     image = stand_left;
                 }
             }
             break;
		}
		 if (image != null) {
		        g2.drawImage(image, x, y, gp.tileSize, gp.tileSize, null);
		    }
	}
}
