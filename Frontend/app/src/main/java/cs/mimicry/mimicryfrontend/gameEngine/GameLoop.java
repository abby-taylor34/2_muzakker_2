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

        long lastDelta = System.nanoTime();
        long nanosec = 1_000_000_000; //1 sec in nano seconds
        while(true){

            long nowDelta = System.nanoTime();
            long timeSinceLastDelta = nowDelta - lastDelta;
            double delta = (double) timeSinceLastDelta / nanosec;
            //System.out.println(delta);
            gamePanel.update(delta);
            gamePanel.render();

            lastDelta = nowDelta;
        }

    }

    public void startGameLoop(){
        gameThread.start();
    }
}
