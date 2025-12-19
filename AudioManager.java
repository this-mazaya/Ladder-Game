import javax.sound.sampled.*;
import java.io.File;
import java.util.HashMap;

public class AudioManager {
    private static AudioManager instance;
    private HashMap<String, Clip> clips;
    private Clip backgroundMusic;
    
    private AudioManager() {
        clips = new HashMap<>();
        loadSounds();
    }
    
    public static AudioManager getInstance() {
        if (instance == null) {
            instance = new AudioManager();
        }
        return instance;
    }
    
    private void loadSounds() {
        // Load sound files - YOU NEED TO ADD THESE FILES TO YOUR PROJECT
        // Place .wav files in a "sounds" folder in your project directory
        
        try {
            // Background music (loop)
            loadClip("default", "sounds/default.wav");
            
            // Sound effects
            loadClip("roll", "sounds/roll.wav");          // When rolling dice
            loadClip("move", "sounds/move.wav");          // When moving to next position
            loadClip("boo", "sounds/boo.wav");            // When getting red dice
            loadClip("yay", "sounds/yay.wav");            // When finding shortcut
            loadClip("celebrate", "sounds/celebrate.wav"); // When winning
            
        } catch (Exception e) {
            System.out.println("Note: Audio files not found. Place .wav files in 'sounds' folder.");
            System.out.println("Required files: default.wav, roll.wav, move.wav, boo.wav, yay.wav, celebrate.wav");
        }
    }
    
    private void loadClip(String name, String filepath) {
        try {
            File audioFile = new File(filepath);
            if (audioFile.exists()) {
                AudioInputStream audioStream = AudioSystem.getAudioInputStream(audioFile);
                Clip clip = AudioSystem.getClip();
                clip.open(audioStream);
                clips.put(name, clip);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    public void playSound(String soundName) {
        Clip clip = clips.get(soundName);
        if (clip != null) {
            clip.setFramePosition(0); // Rewind to beginning
            clip.start();
        }
    }
    
    public void playBackgroundMusic(String soundName) {
        stopBackgroundMusic();
        backgroundMusic = clips.get(soundName);
        if (backgroundMusic != null) {
            backgroundMusic.setFramePosition(0);
            backgroundMusic.loop(Clip.LOOP_CONTINUOUSLY);
        }
    }
    
    public void stopBackgroundMusic() {
        if (backgroundMusic != null && backgroundMusic.isRunning()) {
            backgroundMusic.stop();
        }
    }
    
    public void stopAllSounds() {
        for (Clip clip : clips.values()) {
            if (clip != null && clip.isRunning()) {
                clip.stop();
            }
        }
    }
}