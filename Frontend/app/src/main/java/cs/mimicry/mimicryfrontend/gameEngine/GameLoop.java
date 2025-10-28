package cs.mimicry.mimicryfrontend.gameEngine;

public class GameLoop implements Runnable{

    private Thread gameThread;
    private GamePanel gamePanel;

    public GameLoop(GamePanel gamePanel){
        this.gamePanel = gamePanel;
        gameThread = new Thread(this);
    }
    @Override
    public void run() {

        long lastDelta = System.nanoTime(); //Here is where we set the lastDelta
        long nanosec = 1_000_000_000; //1 sec in nano seconds
        while(true){

            long nowDelta = System.nanoTime(); //Getting the initial time
            double timeSinceLastDelta = nowDelta - lastDelta; //More time has passed so nowDelta is larger
            double delta = timeSinceLastDelta / nanosec;

            gamePanel.update(delta);
            gamePanel.render();

            lastDelta = nowDelta; //Here is so we can continue looping
        }

    }

    public void startGameLoop(){
        gameThread.start();
    }
}
