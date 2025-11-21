package cs.mimicry.mimicryfrontend.gameEngine;

public class GameLoop implements Runnable{

    private Thread gameThread;
    private GamePanel gamePanel;

    /**
     * Creation of the GameLoop object
     * @param gamePanel
     */
    public GameLoop(GamePanel gamePanel){
        this.gamePanel = gamePanel;
        gameThread = new Thread(this);
    }

    /**
     * Allows the system to run at 60FPS
     */
    @Override
    public void run() {

        long lastDelta = System.nanoTime();
        long nanosec = 1_000_000_000; //1 sec in nano seconds
        while(true){

            long nowDelta = System.nanoTime();
            long timeSinceLastDelta = nowDelta - lastDelta;
            double delta = (double)timeSinceLastDelta / nanosec;
            gamePanel.update(delta);
            gamePanel.render();

            lastDelta = nowDelta;
        }

    }

    /**
     * Starts the thread which the game will be ran on
     */
    public void startGameLoop(){
        gameThread.start();
    }
}
