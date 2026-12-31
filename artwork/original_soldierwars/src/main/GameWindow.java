package main;

import javax.swing.JFrame;

public class GameWindow extends JFrame{

	private static final long serialVersionUID = 1L;

	public GameWindow(GamePanel gamePanel) {
		
		JFrame jframe = new JFrame();
		
		jframe.setTitle("Soldier Wars");
		jframe.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		jframe.add(gamePanel);
		jframe.setResizable(false);
		jframe.pack();
		jframe.setVisible(true);
		jframe.setLocationRelativeTo(null);
	}
}
