package utils;

public class Constants {
	
	public static class Directions {
		
		public static final int LEFT = 0;
		public static final int UP_D = 1;
		public static final int RIGHT = 2;
		public static final int DOWN_D = 3;
		
	}

	public static class PlayerConstants {
		
		public static final int GUNNING = 0;
		public static final int RUNNING = 1;
		public static final int IDLE = 2;
		public static final int UP = 3;
		public static final int DOWN = 4;
		public static final int GUNNING_UP = 5;
		public static final int GUNNING_DOWN = 6;
		public static final int JUMP = 7;
		
		public static int GetSpriteAmount(int player_action) {
			
			switch(player_action) {
			
			case GUNNING: 
			case RUNNING:
			case GUNNING_UP:
			case GUNNING_DOWN:
				return 6;
			case JUMP:
				return 4;
			case IDLE:
			case UP:
			case DOWN:
				return 2;
			default:
				return 1;				
			
			}
		}
		
	}
	
}
