package cs.mimicry.mimicryfrontend.gameEngine;

public class GameLoop implements Runnable{

    private Thread gameThread;
    private GamePanel gamePanel;
    private volatile boolean running = false;

    public GameLoop(GamePanel gamePanel){
        this.gamePanel = gamePanel;
        gameThread = new Thread(this);
    }

    @Override
    public void run() {
        long lastDelta = System.nanoTime();
        long nanosec = 1_000_000_000; //1 sec in nano seconds

        while(running){
            long nowDelta = System.nanoTime();
            long timeSinceLastDelta = nowDelta - lastDelta;
            double delta = (double) timeSinceLastDelta / nanosec;

            try {
                gamePanel.update(delta);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
            gamePanel.render();

            lastDelta = nowDelta;
        }
    }

    public void startGameLoop(){
        running = true;
        gameThread.start();
    }

    public void stopGameLoop(){
        running = false;
        try {
            gameThread.join(1000); // Wait up to 1 second for thread to finish
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }
}